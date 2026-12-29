package br.com.comanda.ordering;

import br.com.comanda.catalog.Sales;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreInput;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import br.com.comanda.catalog.PizzaPricing.Choice;
import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.stereotype.Service;

@Service
record Batches(Orders orders, Sales sales,org.springframework.jdbc.core.JdbcTemplate db) {
    record Line(UUID productId,Integer quantity,String expectedUnitPrice,String notes,
                @JsonInclude(JsonInclude.Include.NON_NULL) Choice pizza) {
        Line(UUID id,Integer quantity,String price,String notes) { this(id,quantity,price,notes,null); }
    }
    record Batch(Long version,List<Line> items) {
        void validate() {
            Commands.revision(version);
            if (items==null || items.isEmpty() || items.size()>50) throw ApiFailure.invalid("items");
            for (var line:items) {
                if (line.productId==null || line.quantity==null || line.quantity<1 || line.quantity>999 ||
                        line.expectedUnitPrice==null) throw ApiFailure.invalid("items");
                if (line.pizza==null) StoreInput.decimal(line.expectedUnitPrice,false);
                else {
                    line.pizza.validate();
                    if (!line.expectedUnitPrice.matches("(0|[1-9][0-9]{0,13})[.][0-9]{2}") ||
                            line.expectedUnitPrice.equals("0.00") ||
                            new BigDecimal(line.expectedUnitPrice).compareTo(new BigDecimal("21999999999999.78"))>0)
                        throw ApiFailure.invalid("expectedUnitPrice");
                }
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
        var products=sales.lock(tenant,batch.items.stream().map(l->new Sales.Request(l.productId,l.pizza)).toList());
        var lines=new ArrayList<br.com.comanda.shared.Signal.Line>();
        var ids=new ArrayList<UUID>();
        var rows=new ArrayList<Object[]>();
        var flavors=new ArrayList<Object[]>();
        var options=new ArrayList<Object[]>();
        var amount=BigDecimal.ZERO;
        for (var line:batch.items) {
            var resolved=products.get(ids.size());
            var product=resolved.product();
            var pizza=resolved.quote();
            var price=pizza==null?product.price():pizza.unit();
            if (pizza!=null && !pizza.rule().equals(line.pizza.expectedPricingRule()))
                throw new ApiFailure(409,"PRICE_CHANGED","A regra mudou. Confira a pizza.");
            var value=total(line,price);
            amount=amount.add(value);
            UUID item=UUID.randomUUID();
            ids.add(item);
            lines.add(new br.com.comanda.shared.Signal.Line(item,product.destination()));
            rows.add(new Object[]{tenant,item,id,line.productId,product.variant(),product.name(),price,
                    line.quantity,value,product.destination(),line.notes,pizza==null?"SIMPLE":"PIZZA",
                    pizza==null?null:line.pizza.sizeId(),pizza==null?null:pizza.sizeName(),pizza==null?null:pizza.rule(),
                    pizza==null?price:pizza.base(),pizza==null?BigDecimal.ZERO:pizza.extras(),
                    pizza==null?0:pizza.flavors().size(),pizza==null?0:pizza.options().size()});
            if (pizza!=null) {
                int position=0;
                for (var part:pizza.flavors()) flavors.add(new Object[]{tenant,item,line.productId,part.id(),part.name(),
                        part.price(),pizza.flavors().size(),++position});
                position=0;
                for (var part:pizza.options()) options.add(new Object[]{tenant,item,line.productId,part.id(),part.name(),
                        part.price(),part.kind(),pizza.options().size(),++position});
            }
        }
        var subtotal=accumulate(orders.subtotal(tenant,target),amount);

        var sent=db.queryForObject("""
                insert into order_batch(tenant_id,id,order_id,sent_by) values (?,?,?,?) returning sent_at
                """,Timestamp.class,tenant,id,target,ctx.actor()).toInstant();
        db.batchUpdate("""
                insert into order_item(tenant_id,id,batch_id,product_id,product_variant_id,product_name_snapshot,
                  unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot,notes,item_type,
                  pizza_size_id,size_name_snapshot,pricing_rule_snapshot,base_price_snapshot,addons_price_snapshot,flavor_count,option_count)
                values (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)
                """,rows);
        if (!flavors.isEmpty()) db.batchUpdate("""
                insert into order_item_flavor(tenant_id,order_item_id,product_id,flavor_id,flavor_name_snapshot,
                  flavor_price_snapshot,fraction_numerator,fraction_denominator,position) values (?,?,?,?,?,?,1,?,?)
                """,flavors);
        if (!options.isEmpty()) db.batchUpdate("""
                insert into order_item_addon(tenant_id,order_item_id,product_id,option_id,option_name_snapshot,
                  option_price_snapshot,option_kind_snapshot,option_count,position) values (?,?,?,?,?,?,?,?,?)
                """,options);
        db.update("update customer_order set version=version+1 where tenant_id=? and id=?",tenant,target);
        orders.audit().record(ctx.audit(),tenant,"ORDER_BATCH",id,"BATCH_SENT",Map.of("orderId",target,
                "lineCount",rows.size(),"total",amount.toPlainString(),"version",Map.of("before",batch.version,"after",batch.version+1)));
        orders.events().publishEvent(br.com.comanda.shared.Signal.batch(tenant,target,id,sent,lines));
        var result=order.state("OPEN",batch.version+1);
        result.putAll(Map.of("batchId",id,"itemIds",ids,"sentAt",sent,"subtotal",subtotal.toPlainString()));
        return result;
    }
}
