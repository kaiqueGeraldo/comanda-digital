package br.com.comanda.billing;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.*;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreInput;
import jakarta.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
record Payments(Commands commands,Orders orders) {
    record Payment(Long version,String method,String receivedAmount,Boolean overridePendingProduction,String overrideReason) {
        void validate(String role) {
            Commands.revision(version);
            if (method==null || !method.matches("CASH|PIX|CREDIT_CARD|DEBIT_CARD")) throw ApiFailure.invalid("method");
            if (receivedAmount==null || !receivedAmount.matches("(0|[1-9][0-9]{0,17})[.][0-9]{2}"))
                throw ApiFailure.invalid("receivedAmount");
            if (overridePendingProduction!=null || overrideReason!=null) {
                if (!Boolean.TRUE.equals(overridePendingProduction) || overrideReason==null)
                    throw ApiFailure.invalid("overrideReason");
                StoreInput.text(overrideReason,"overrideReason",250);
                if (!role.equals("OWNER") && !role.equals("MANAGER")) throw ApiFailure.denied();
            }
        }
    }

    @PostMapping(value="/orders/{id}/payments",consumes="application/json")
    Object pay(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Payment.class);
        var payment=request.body();
        payment.validate(actor.role());
        UUID target=StoreInput.uuid(id);
        return commands.run(actor,"CONFIRM_PAYMENT",target,request,201,c->confirm(c,target,payment));
    }

    private Object confirm(Commands.Context ctx,UUID target,Payment payment) {
        var order=orders.lock(ctx,target,payment.version,true);
        UUID tenant=ctx.tenant(), id=UUID.randomUUID();
        var db=orders.db();
        List<UUID> pending=new ArrayList<>();
        BigDecimal subtotal;
        if (order.table()==null) {
            subtotal=orders.subtotal(tenant,target);
        } else {
            var values=db.query("""
                    select i.id,i.production_status,i.total_price_snapshot from order_item i
                    join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                    where b.tenant_id=? and b.order_id=? order by i.id for update of i
                    """,(rs,n)->{
                if (Set.of("PENDING","IN_PROGRESS").contains(rs.getString(2))) pending.add(rs.getObject(1,UUID.class));
                return rs.getBigDecimal(3);
            },tenant,target);
            subtotal=values.stream().reduce(BigDecimal.ZERO,BigDecimal::add);
        }
        if (subtotal.signum()==0 || subtotal.compareTo(new BigDecimal(payment.receivedAmount))!=0)
            throw new ApiFailure(409,"AMOUNT_MISMATCH","Confira o valor integral da comanda.");
        if (payment.overrideReason!=null && pending.isEmpty())
            throw new ApiFailure(409,"OVERRIDE_NOT_APPLICABLE","Não há exceção aplicável.");
        if (!pending.isEmpty() && payment.overrideReason==null)
            throw new ApiFailure(409,"PRODUCTION_PENDING","Aguarde o preparo dos itens da mesa.");
        var at=db.queryForObject("""
                insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount)
                values (?,?,?,?,?,?,?) returning confirmed_at
                """,Timestamp.class,id,tenant,target,ctx.actor(),payment.method,subtotal,subtotal).toInstant();
        if (!pending.isEmpty()) orders.audit().record(ctx.audit(),tenant,"CUSTOMER_ORDER",target,"CLOSING_OVERRIDDEN",
                Map.of("pendingItemIds",pending),payment.overrideReason);
        var amounts=Map.of("method",payment.method,"receivedAmount",payment.receivedAmount,
                "appliedAmount",payment.receivedAmount,"changeAmount","0.00");
        var changes=new HashMap<String,Object>(amounts);
        changes.put("orderId",target);
        orders.events().publishEvent(br.com.comanda.shared.Signal.order(tenant,"PAYMENT_CONFIRMED",target));
        orders.audit().record(ctx.audit(),tenant,"PAYMENT",id,"PAYMENT_CONFIRMED",changes);
        var result=orders.close(ctx,order);
        result.putAll(amounts);
        result.putAll(Map.of("paymentId",id,"confirmedAt",at,"paymentStatus","CONFIRMED"));
        return result;
    }
}
