package br.com.comanda.ordering;

import br.com.comanda.catalog.Sales;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreInput;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
record Batches(Orders orders, Sales sales) {
    record Line(UUID productId,Integer quantity,String expectedUnitPrice,String notes) {}
    record Batch(Long version,List<Line> items) {
        void validate() {
            Commands.revision(version);
            if (items==null || items.isEmpty() || items.size()>50) throw ApiFailure.invalid("items");
            for (var line:items) {
                if (line.productId==null || line.quantity==null || line.quantity<1 || line.quantity>999 ||
                        line.expectedUnitPrice==null) throw ApiFailure.invalid("items");
                StoreInput.decimal(line.expectedUnitPrice,false);
                if (line.notes!=null) StoreInput.text(line.notes,"notes",250);
            }
        }
    }

    static BigDecimal total(Line line,BigDecimal price) {
        if (!price.toPlainString().equals(line.expectedUnitPrice))
            throw new ApiFailure(409,"PRICE_CHANGED","O preço mudou. Revise os valores.");
        return price.multiply(BigDecimal.valueOf(line.quantity));
    }

    static BigDecimal accumulate(BigDecimal subtotal,BigDecimal batch) {
        var sum=subtotal.add(batch);
        if (sum.compareTo(new BigDecimal("999999999999999999.99"))>0)
            throw new ApiFailure(409,"ORDER_LIMIT_EXCEEDED","Limite da comanda excedido.");
        return sum;
    }

    Object send(Commands.Context ctx,UUID target,Batch batch) {
        UUID tenant=ctx.tenant(), id=UUID.randomUUID();
        var order=orders.lock(ctx,target,batch.version,false);
        if (!order.status().equals("OPEN")) throw Commands.invalidState();
        var products=sales.lock(tenant,batch.items.stream().map(Line::productId).collect(Collectors.toSet()));
        var lines=new ArrayList<br.com.comanda.shared.Signal.Line>();
        var ids=new ArrayList<UUID>();
        var rows=new ArrayList<Object[]>();
        var amount=BigDecimal.ZERO;
        for (var line:batch.items) {
            var product=products.get(line.productId);
            var value=total(line,product.price());
            amount=amount.add(value);
            UUID item=UUID.randomUUID();
            ids.add(item);
            lines.add(new br.com.comanda.shared.Signal.Line(item,product.destination()));
            rows.add(new Object[]{tenant,item,id,line.productId,product.variant(),product.name(),product.price(),
                    line.quantity,value,product.destination(),line.notes});
        }
        var subtotal=accumulate(orders.subtotal(tenant,target),amount);
        var db=orders.db();
        var sent=db.queryForObject("""
                insert into order_batch(tenant_id,id,order_id,sent_by) values (?,?,?,?) returning sent_at
                """,Timestamp.class,tenant,id,target,ctx.actor()).toInstant();
        db.batchUpdate("""
                insert into order_item(tenant_id,id,batch_id,product_id,product_variant_id,product_name_snapshot,
                  unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot,notes)
                values (?,?,?,?,?,?,?,?,?,?,?)
                """,rows);
        db.update("update customer_order set version=version+1 where tenant_id=? and id=?",tenant,target);
        orders.audit().record(ctx.audit(),tenant,"ORDER_BATCH",id,"BATCH_SENT",Map.of("orderId",target,
                "lineCount",rows.size(),"total",amount.toPlainString(),"version",Map.of("before",batch.version,"after",batch.version+1)));
        orders.events().publishEvent(br.com.comanda.shared.Signal.batch(tenant,target,id,sent,lines));
        var result=order.state("OPEN",batch.version+1);
        result.putAll(Map.of("batchId",id,"itemIds",ids,"sentAt",sent,"subtotal",subtotal.toPlainString()));
        return result;
    }
}
