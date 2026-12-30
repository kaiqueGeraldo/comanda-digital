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
record Payments(Commands commands,Orders orders,Register register,org.springframework.jdbc.core.JdbcTemplate db,
                br.com.comanda.audit.Audit audit,org.springframework.context.ApplicationEventPublisher events) {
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

    record Installment(Long version,UUID shiftId,String method,String receivedAmount,Boolean applyServiceFee,
                       String expectedServiceFeePercentage,Boolean overridePendingProduction,String overrideReason) {}

    @PostMapping(value="/orders/{id}/payments",consumes="application/json")
    Object pay(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Installment.class);
        var p=request.body();
        var legacy=new Payment(p.version,p.method,p.receivedAmount,p.overridePendingProduction,p.overrideReason);
        legacy.validate(actor.role());
        UUID target=StoreInput.uuid(id);
        if ((p.applyServiceFee==null)!=(p.expectedServiceFeePercentage==null)) throw ApiFailure.invalid("applyServiceFee");
        if (p.shiftId==null) {
            if (p.applyServiceFee!=null) throw ApiFailure.invalid("shiftId");
            if (actor.role().equals("WAITER")) throw ApiFailure.denied();
            return commands.run(actor,"CONFIRM_PAYMENT",target,new br.com.comanda.shared.Idempotency.Request<>(request.key(),legacy),
                    201,c->{throw new ApiFailure(409,"PAYMENT_CONTEXT_REQUIRED","Atualize a estação para receber.");});
        }
        if ("0.00".equals(p.receivedAmount)) throw ApiFailure.invalid("receivedAmount");
        if (p.applyServiceFee!=null) StoreInput.decimal(p.expectedServiceFeePercentage,true);
        return commands.run(actor,"CONFIRM_PAYMENT",target,request,201,c->confirm(c,target,p,actor),()->{
            if (actor.role().equals("WAITER")) register.settings(actor.tenantId()).authorize(actor);
        });
    }

    private Object confirm(Commands.Context ctx,UUID target,Installment p,Account actor) {
        UUID tenant=ctx.tenant(),id=UUID.randomUUID();
        var shift=register.find(tenant,p.shiftId," for share");
        var order=shift==null?null:orders.acquire(ctx,target,true);
        var settings=register.settings(tenant);
        settings.authorize(actor);
        if (shift==null || order==null) throw ApiFailure.missing();
        shift.requireOpen();
        Quantities.requireUnpaused(db,tenant,target);
        orders.validate(order,p.version);
        var subtotal=orders.subtotal(tenant,target);
        if (subtotal.signum()==0) throw Commands.invalidState();
        var fee=orders.fee(ctx,target);
        if (fee==null) {
            if (p.applyServiceFee==null) throw new ApiFailure(409,"SERVICE_FEE_DECISION_REQUIRED","Escolha o serviço.");
            if (settings.rate().compareTo(new BigDecimal(p.expectedServiceFeePercentage))!=0)
                throw new ApiFailure(409,"SERVICE_FEE_CHANGED","O percentual de serviço mudou.");
            fee=new Orders.ServiceFee(p.applyServiceFee,settings.rate(),
                    p.applyServiceFee?Settlement.fee(subtotal,settings.rate()):Settlement.ZERO);
        } else if (p.applyServiceFee!=null) throw new ApiFailure(409,"SERVICE_FEE_FROZEN","Serviço já definido.");
        var total=subtotal.add(fee.amount());
        var paid=db.queryForObject("""
                select coalesce(sum(applied_amount),0.00) from payment where tenant_id=? and order_id=? and status='CONFIRMED'
                """,BigDecimal.class,tenant,target);
        var received=new BigDecimal(p.receivedAmount);
        var portion=Settlement.split(total.subtract(paid),received,p.method);
        boolean end=portion.balance().signum()==0;
        var pending=end && order.table()!=null?orders.pending(ctx,target,subtotal):List.<UUID>of();
        if (p.overrideReason!=null && pending.isEmpty())
            throw new ApiFailure(409,"OVERRIDE_NOT_APPLICABLE","Não há exceção aplicável.");
        if (!pending.isEmpty() && p.overrideReason==null)
            throw new ApiFailure(409,"PRODUCTION_PENDING","Aguarde o preparo dos itens da mesa.");
        var at=register.now(shift);
        var date=settings.date(at);
        db.update("""
                insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,
                change_amount,shift_id,confirmed_at,operational_date) values (?,?,?,?,?,?,?,?,?,?,?)
                """,id,tenant,target,ctx.actor(),p.method,received,portion.applied(),portion.change(),p.shiftId,at,date);
        if (!pending.isEmpty()) audit.record(ctx.audit(),tenant,"CUSTOMER_ORDER",target,"CLOSING_OVERRIDDEN",
                Map.of("pendingItemIds",pending,"paymentId",id),p.overrideReason);
        var changes=new HashMap<String,Object>();
        changes.putAll(Map.of("orderId",target,"shiftId",p.shiftId,"operationalDate",date,"method",p.method,
                "receivedAmount",p.receivedAmount,"appliedAmount",portion.applied().toPlainString(),
                "changeAmount",portion.change().toPlainString(),"remainingBalance",portion.balance().toPlainString()));
        changes.putAll(Map.of("serviceFeeApplied",fee.applied(),"serviceFeePercentage",fee.percentage().toPlainString(),
                "serviceFeeAmount",fee.amount().toPlainString()));
        var result=order.state(end?"CLOSED":"CLOSING",order.version()+1);
        result.putAll(changes);
        changes.put("status",Map.of("before",order.status(),"after",result.get("status")));
        changes.put("version",Map.of("before",order.version(),"after",result.get("version")));
        audit.record(ctx.audit(),tenant,"PAYMENT",id,"PAYMENT_CONFIRMED",changes);
        events.publishEvent(br.com.comanda.shared.Signal.order(tenant,"PAYMENT_CONFIRMED",target));
        orders.settle(ctx,order,fee,end,at,settings.calendar());
        result.putAll(Map.of("paymentId",id,"confirmedAt",at.toInstant(),"paymentStatus","CONFIRMED",
                "receivedBy",ctx.actor(),"subtotal",subtotal.toPlainString(),"total",total.toPlainString(),
                "paidAmount",paid.add(portion.applied()).toPlainString()));
        return result;
    }
}
