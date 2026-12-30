package br.com.comanda.reporting;

import java.math.*;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

final class ReportSnapshot {
    private static final List<String> METHODS=List.of("CASH","PIX","CREDIT_CARD","DEBIT_CARD");
    private static final String ORDERS="""
            from customer_order o where o.tenant_id=:tenant and o.status in ('CLOSED','CANCELLED')
            and o.closed_operational_date>=:start and o.closed_operational_date<:end
            """;
    private static final String DECISIONS="""
            from cancellation_request r where r.tenant_id=:tenant and r.status in ('APPROVED','REJECTED')
            and r.decided_operational_date>=:start and r.decided_operational_date<:end
            """;
    private static final String SHIFTS="""
            from cash_register_shift where tenant_id=:tenant and operational_date>=:start and operational_date<:end
            """;
    private static final String LIMIT=" limit :size offset :offset ";
    private static final String LINES="""
            select b.order_id,i.tenant_id,i.id,i.product_id,b.sent_at,
                   i.unit_price_snapshot,i.quantity-a.qty as valid
            from roots o join order_batch b on b.tenant_id=o.tenant_id and b.order_id=o.id
            join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
            left join lateral (
              select coalesce(sum(r.quantity),0) qty from cancellation_request r
              where r.tenant_id=i.tenant_id and r.order_item_id=i.id and r.status='APPROVED'
            ) a on true
            """;
    private static final String SUBTOTALS="""
            select order_id,sum(unit_price_snapshot*valid) subtotal,bool_or(valid<0) invalid_quantity from lines group by order_id
            """;
    private static final String RANGE=" tenant_id=:tenant and operational_date>=:start and operational_date<:end ";
    private final NamedParameterJdbcTemplate db;
    private final ReportQuery.Context context;
    private final ReportQuery query;
    private final Map<String,Object> params=new HashMap<>();

    ReportSnapshot(NamedParameterJdbcTemplate db,UUID tenant,ReportQuery.Context context,ReportQuery query) {
        this.db=db;
        this.context=context;
        this.query=query;
        params.put("tenant",tenant);
        params.put("start",context.startDate());
        params.put("end",context.endDateExclusive());
        params.put("size",query.size());
        params.put("offset",(long)query.page()*query.size());
    }

    private static long count(long n) {
        if (n<0 || n>9007199254740991L) throw new ArithmeticException();
        return n;
    }

    private static String money(BigDecimal amount) { return amount.setScale(2).toPlainString(); }

    static String ticket(BigDecimal total,long orders) {
        return orders==0?"0.00":money(total.divide(BigDecimal.valueOf(orders),2,RoundingMode.HALF_UP));
    }

    private long total(String sql) { return count(db.queryForObject(sql,params,Long.class)); }

    private Map<String,Object> page(long total,List<?> items) {
        return Map.of("context",context,"page",query.page(),"size",query.size(),"totalElements",total,"items",items);
    }

    private List<Map<String,Object>> rows(String sql) {
        var rows=db.queryForList(sql,params);
        for (var row:rows) row.replaceAll((key,value)->switch(value) {
            case BigDecimal amount -> money(amount);
            case Timestamp at -> at.toInstant();
            case java.sql.Date date -> date.toLocalDate();
            case Long n -> count(n);
            case null, default -> value;
        });
        return rows;
    }

    Object summary() {
        var sales=db.queryForMap("with roots as (select * "+ORDERS+"), lines as ("+LINES+"), amounts as ("+SUBTOTALS+"""
                )
                select count(*) filter(where status='CLOSED') n,
                  count(*) filter(where status='CLOSED' and service_type='TABLE') tables,
                  count(*) filter(where status='CANCELLED') cancelled,
                  coalesce(sum(subtotal),0) subtotal,coalesce(sum(service_fee_amount_snapshot),0) fee,
                  bool_or(invalid_quantity or status='CLOSED' and service_fee_amount_snapshot is null or
                    status='CANCELLED' and (coalesce(subtotal,0)<>0 or coalesce(service_fee_amount_snapshot,0)<>0)) invalid
                from roots left join amounts on order_id=id
                """,params);
        if (Boolean.TRUE.equals(sales.get("invalid"))) throw new IllegalStateException();
        long n=count((long)sales.get("n")),tables=(long)sales.get("tables");
        BigDecimal subtotal=(BigDecimal)sales.get("subtotal"),fee=(BigDecimal)sales.get("fee"),sum=subtotal.add(fee);
        var methods=methods(payments(false),null);
        var cancelled=rows("with decisions as (select * "+DECISIONS+"""
                )
                select count(*) filter(where status='APPROVED') "approvedCount",
                  count(distinct order_item_id) filter(where status='APPROVED') "distinctItemCount",
                  coalesce(sum(r.quantity) filter(where status='APPROVED'),0) "cancelledQuantity",
                  coalesce(sum(r.quantity*i.unit_price_snapshot) filter(where status='APPROVED'),0) "cancelledAmount",
                  count(*) filter(where delivered_exception) "deliveredExceptionCount",
                  count(*) filter(where status='REJECTED') "rejectedCount"
                from decisions r join order_item i on i.tenant_id=r.tenant_id and i.id=r.order_item_id
                """).getFirst();
        cancelled.put("cancelledOrderCount",count((long)sales.get("cancelled")));
        var undated=db.queryForMap("""
                select exists(select from customer_order where tenant_id=:tenant and status='CLOSED'
                    and closed_operational_date is null) "hasClosedOrders",
                  exists(select from customer_order where tenant_id=:tenant and status='CANCELLED'
                    and closed_operational_date is null) "hasCancelledOrders",
                  exists(select from payment where tenant_id=:tenant and status='CONFIRMED'
                    and operational_date is null) "hasConfirmedPayments",
                  exists(select from cancellation_request where tenant_id=:tenant and status in ('APPROVED','REJECTED')
                    and decided_operational_date is null) "hasDecisions"
                """,params);
        return Map.of("context",context,"undated",undated,"cancellations",cancelled,
                "sales",Map.of("closedCount",n,"tableCount",tables,"counterCount",n-tables,"subtotal",money(subtotal),
                        "serviceFeeAmount",money(fee),"total",money(sum),"averageTicket",ticket(sum,n)),
                "receipts",Map.of("methods",methods,"paymentCount",count(methods.stream().mapToLong(Method::paymentCount).sum()),
                        "appliedAmount",money(methods.stream().map(m->new BigDecimal(m.appliedAmount)).reduce(BigDecimal.ZERO,BigDecimal::add))),
                "movements",movements(false).getOrDefault(null,EMPTY));
    }

    Object products() {
        String base="with roots as (select tenant_id,id "+ORDERS+" and status='CLOSED'), lines as ("+LINES+") ";
        long total=total(base+"select case when bool_or(valid<0) then -1 else count(distinct product_id) filter(where valid>0) end from lines");
        if (total==0 || (long)query.page()*query.size()>=total) return page(total,List.of());
        var items=rows(base+"""
                , ranked as materialized (
                  select tenant_id,product_id,sum(valid)::bigint units,sum(unit_price_snapshot*valid) revenue
                  from lines where valid>0 group by tenant_id,product_id
                  order by revenue desc,units desc,product_id limit :size offset :offset
                ), last_item as materialized (
                  select distinct on (l.product_id) l.tenant_id,l.product_id,l.id
                  from lines l join ranked page on page.tenant_id=l.tenant_id and page.product_id=l.product_id
                  where l.valid>0
                  order by l.product_id,l.sent_at desc,l.id desc
                )
                select p.id "productId",snapshot.product_name_snapshot "productName",snapshot.item_type "itemType",
                       c.name "currentCategoryName",r.units "validQuantity",r.revenue
                from ranked r join product p on p.tenant_id=r.tenant_id and p.id=r.product_id
                join category c on c.tenant_id=p.tenant_id and c.id=p.category_id
                join last_item on last_item.tenant_id=r.tenant_id and last_item.product_id=r.product_id
                join order_item snapshot on snapshot.tenant_id=r.tenant_id and snapshot.id=last_item.id
                order by revenue desc,units desc,r.product_id
                """);
        return page(total,items);
    }

    Object decisions() {
        long total=total("select count(*) "+DECISIONS);
        return page(total,rows("with decisions as (select * "+DECISIONS+
                " order by decided_operational_date desc,decided_at desc,id desc"+LIMIT+"""
                )
                select r.id "requestId",o.id "orderId",o.number,i.product_name_snapshot "productName",r.quantity,r.status,
                  r.delivered_exception "deliveredException",
                  case when r.status='APPROVED' then i.unit_price_snapshot*r.quantity else 0.00 end "cancelledAmount",
                  r.requested_at "requestedAt",a.name "requestedByName",r.decided_operational_date "decidedOperationalDate",
                  r.decided_at "decidedAt",d.name "decidedByName"
                from decisions r join order_item i on i.tenant_id=r.tenant_id and i.id=r.order_item_id
                join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                join customer_order o on o.tenant_id=b.tenant_id and o.id=b.order_id
                join user_account a on a.tenant_id=r.tenant_id and a.id=r.requested_by
                join user_account d on d.tenant_id=r.tenant_id and d.id=r.decided_by
                order by r.decided_operational_date desc,r.decided_at desc,r.id desc
                """));
    }

    private void ids(List<Map<String,Object>> items,String key) {
        var ids=items.stream().map(row->(UUID)row.get(key)).toList();
        params.put("ids",ids);
    }

    Object orders() {
        String filter=ORDERS;
        if (query.status()!=null) { filter+=" and o.status=:status"; params.put("status",query.status()); }
        if (query.serviceType()!=null) { filter+=" and o.service_type=:type"; params.put("type",query.serviceType()); }
        long total=total("select count(*) "+filter);
        var items=rows("with roots as (select * "+filter+" order by closed_operational_date desc,closed_at desc,id desc"+LIMIT+"""
                )
                select o.id "orderId",o.number,o.service_type "serviceType",t.label "tableLabel",o.customer_label "customerLabel",
                  o.closed_operational_date "closedOperationalDate",o.closed_at "closedAt",o.status,
                  o.service_fee_amount_snapshot "serviceFeeAmount"
                from roots o left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id
                order by o.closed_operational_date desc,o.closed_at desc,o.id desc
                """);
        if (!items.isEmpty()) {
            ids(items,"orderId");
            Map<UUID,BigDecimal> amounts=new HashMap<>();
            db.query("with roots as (select tenant_id,id from customer_order where tenant_id=:tenant and id in (:ids)), lines as ("
                    +LINES+") "+SUBTOTALS,params,rs->{
                if (rs.getBoolean("invalid_quantity")) throw new IllegalStateException();
                amounts.put(rs.getObject(1,UUID.class),rs.getBigDecimal(2));
            });
            for (var item:items) {
                var amount=amounts.getOrDefault(item.get("orderId"),BigDecimal.ZERO);
                if ("CANCELLED".equals(item.get("status"))) {
                    item.putIfAbsent("serviceFeeAmount","0.00");
                    if (amount.signum()!=0 || !"0.00".equals(item.get("serviceFeeAmount"))) throw new IllegalStateException();
                }
                item.put("subtotal",money(amount));
                item.put("total",money(amount.add(new BigDecimal((String)item.get("serviceFeeAmount")))));
            }
        }
        return page(total,items);
    }

    private record Method(String method,long paymentCount,String appliedAmount) {}
    private record Movements(String depositAmount,String withdrawalAmount) {}
    private static final Movements EMPTY=new Movements("0.00","0.00");
    private static final String BY_SHIFT=" tenant_id=:tenant and shift_id in (:ids) ";

    private Map<UUID,Map<String,Method>> payments(boolean shifts) {
        Map<UUID,Map<String,Method>> result=new HashMap<>();
        db.query("select "+(shifts?"shift_id":"cast(null as uuid)")+",method,count(*),sum(applied_amount) from payment where "
                +(shifts?BY_SHIFT:RANGE)+" and status='CONFIRMED' group by 1,2",params,rs->{
            String method=rs.getString(2);
            result.computeIfAbsent(rs.getObject(1,UUID.class),k->new HashMap<>())
                    .put(method,new Method(method,count(rs.getLong(3)),money(rs.getBigDecimal(4))));
        });
        return result;
    }

    private List<Method> methods(Map<UUID,Map<String,Method>> all,UUID id) {
        var byMethod=all.getOrDefault(id,Map.of());
        return METHODS.stream().map(m->byMethod.getOrDefault(m,new Method(m,0,"0.00"))).toList();
    }

    private Map<UUID,Movements> movements(boolean shifts) {
        Map<UUID,Movements> result=new HashMap<>();
        db.query("select "+(shifts?"shift_id":"cast(null as uuid)")+"""
                ,coalesce(sum(amount) filter(where type='DEPOSIT'),0),coalesce(sum(amount) filter(where type='WITHDRAWAL'),0)
                from cash_register_movement where
                """+(shifts?BY_SHIFT:RANGE)+" group by 1",params,rs->{
            result.put(rs.getObject(1,UUID.class),new Movements(money(rs.getBigDecimal(2)),money(rs.getBigDecimal(3))));
        });
        return result;
    }

    Object shifts() {
        long total=total("select count(*) "+SHIFTS);
        var items=rows("with shifts as (select * "+SHIFTS+" order by operational_date desc,opened_at desc,id desc"+LIMIT+"""
                )
                select s.id "shiftId",s.operational_date "operationalDate",s.status,s.opened_at "openedAt",
                       a.name "openedByName",s.closed_at "closedAt",c.name "closedByName",s.opening_float "openingFloat"
                from shifts s join user_account a on a.tenant_id=s.tenant_id and a.id=s.opened_by
                left join user_account c on c.tenant_id=s.tenant_id and c.id=s.closed_by
                order by s.operational_date desc,s.opened_at desc,s.id desc
                """);
        if (!items.isEmpty()) {
            ids(items,"shiftId");
            var payments=payments(true);
            var movements=movements(true);
            Map<UUID,List<Map<String,Object>>> lines=new HashMap<>();
            for (var line:rows("""
                    select shift_id,method,expected_amount "expectedAmount",counted_amount "countedAmount",
                           difference_amount "differenceAmount" from shift_reconciliation where
                    """+BY_SHIFT)) {
                lines.computeIfAbsent((UUID)line.remove("shift_id"),k->new ArrayList<>()).add(line);
            }
            for (var item:items) {
                UUID id=(UUID)item.get("shiftId");
                var reconciliation=lines.getOrDefault(id,new ArrayList<>());
                reconciliation.sort(Comparator.comparingInt(l->METHODS.indexOf(l.get("method"))));
                if (reconciliation.size()!=("OPEN".equals(item.get("status"))?0:4)) throw new IllegalStateException();
                item.put("methods",methods(payments,id));
                item.put("movements",movements.getOrDefault(id,EMPTY));
                item.put("reconciliation",reconciliation);
            }
        }
        return page(total,items);
    }
}
