package br.com.comanda.billing;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.OrderViews;
import br.com.comanda.shared.Listing;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
class Balances {
    private final OrderViews views;
    private final NamedParameterJdbcTemplate db;

    Balances(OrderViews views,NamedParameterJdbcTemplate db) {
        this.views=views;
        this.db=db;
    }

    @GetMapping("/orders/{id}")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object detail(@AuthenticationPrincipal Account actor,@PathVariable String id,@RequestParam MultiValueMap<String,String> query) {
        var order=views.consumption(actor,id,query);
        var page=Listing.parse(db,actor.tenantId(),query);
        page.params().put("id",order.get("orderId"));
        var payments=page.rows("""
                select id as "paymentId",shift_id as "shiftId",cast(operational_date as text) as "operationalDate",
                received_by as "receivedBy",confirmed_at as "confirmedAt",status as "paymentStatus",method,
                cast(received_amount as text) as "receivedAmount",cast(applied_amount as text) as "appliedAmount",
                cast(change_amount as text) as "changeAmount" from payment
                where tenant_id=:tenant and order_id=:id order by confirmed_at,id
                """);
        var context=page.rows("""
                select cast(service_fee_percentage as text) rate,allow_waiter_close_order allowed,s.id
                from tenant_settings t left join cash_register_shift s on s.tenant_id=t.tenant_id and s.status='OPEN'
                where t.tenant_id=:tenant
                """).getFirst();
        boolean active=Set.of("OPEN","CLOSING").contains(order.get("status"));
        if (active && payments.isEmpty()) order.put("serviceFeePercentage",context.get("rate"));
        var shift=actor.role().equals("WAITER") && !Boolean.TRUE.equals(context.get("allowed"))?null:context.get("id");
        var total=new BigDecimal((String)order.get("subtotal")).add(new BigDecimal((String)order.get("serviceFeeAmount")));
        var paid=payments.stream().map(p->new BigDecimal((String)p.get("appliedAmount"))).reduce(Settlement.ZERO,BigDecimal::add);
        order.put("activeShiftId",shift);
        order.put("canReceive",active && !Boolean.TRUE.equals(order.get("hasPendingCancellation")) && shift!=null && total.compareTo(paid)>0);
        order.put("payments",payments);
        order.put("total",total.toPlainString());
        order.put("paidAmount",paid.toPlainString());
        order.put("remainingBalance",total.subtract(paid).toPlainString());
        return order;
    }
}
