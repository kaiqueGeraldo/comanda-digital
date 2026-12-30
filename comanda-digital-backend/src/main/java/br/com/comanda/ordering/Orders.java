package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.ordering.Commands.Context;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.StoreCommands;
import br.com.comanda.tenant.BusinessCalendar;
import br.com.comanda.tenant.CalendarService;
import java.sql.Timestamp;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record Orders(JdbcTemplate db, Audit audit, CalendarService calendars, org.springframework.context.ApplicationEventPublisher events) {
    public record Order(UUID id,String number,UUID table,String status,long version) {
        public String type() { return table==null?"COUNTER":"TABLE"; }
        public Map<String,Object> state(String next,long revision) {
            return new HashMap<>(Map.of("orderId",id,"number",number,"status",next,"version",revision));
        }
    }

    static ApiFailure alreadyOpen() {
        return new ApiFailure(409,"TABLE_IN_USE","Esta mesa já possui uma comanda aberta.");
    }

    static boolean hasActiveOrder(JdbcTemplate db,UUID tenant,UUID table) {
        return db.queryForObject("""
                select exists(select from customer_order where tenant_id=? and table_id=?
                and service_type='TABLE' and status in ('OPEN','CLOSING'))
                """,Boolean.class,tenant,table);
    }

    private boolean lockTable(UUID tenant,UUID table) {
        return db.queryForList("select active from dining_table where tenant_id=? and id=? for update",
                Boolean.class,tenant,table).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    Object open(Context ctx,UUID table,String label) {
        if (table!=null) {
            if (!lockTable(ctx.tenant(),table)) throw new ApiFailure(409,"TABLE_INACTIVE","Mesa inativa.");
            if (hasActiveOrder(db,ctx.tenant(),table)) throw alreadyOpen();
        }
        UUID id=UUID.randomUUID();
        for (int attempt=0;attempt<8;attempt++) {
            String number=String.valueOf(ThreadLocalRandom.current().nextInt(100000000,1000000000));
            Order order=new Order(id,number,table,"OPEN",0);
            if (!db.queryForList("""
                    insert into customer_order(id,tenant_id,number,service_type,table_id,customer_label,opened_by)
                    values (?,?,?,?,?,?,?) on conflict (tenant_id,number) do nothing returning id
                    """,UUID.class,id,ctx.tenant(),number,order.type(),table,label,ctx.actor()).isEmpty()) {
                event(ctx,order,"OPEN","ORDER_OPENED",null);
                return order.state("OPEN",0);
            }
        }
        throw new ApiFailure(503,"UNAVAILABLE","Tente novamente.");
    }

    public Order lock(Context ctx,UUID id,long version,boolean includeTable) {
        return validate(acquire(ctx,id,includeTable),version);
    }

    public Order acquire(Context ctx,UUID id,boolean includeTable) {
        UUID table=null;
        if (includeTable) {
            var rows=db.queryForList("select table_id from customer_order where tenant_id=? and id=?",UUID.class,ctx.tenant(),id);
            if (rows.isEmpty()) return null;
            table=rows.getFirst();
            if (table!=null) lockTable(ctx.tenant(),table);
        }
        Order order=db.query("""
                select number,table_id,status,version from customer_order where tenant_id=? and id=? for update
                """,(rs,n)->new Order(id,rs.getString(1),rs.getObject(2,UUID.class),rs.getString(3),rs.getLong(4)),
                ctx.tenant(),id).stream().findFirst().orElseThrow(ApiFailure::missing);
        if (includeTable && !Objects.equals(order.table,table)) throw Commands.invalidState();
        return order;
    }

    public Order validate(Order order,long version) {
        if (order==null) throw ApiFailure.missing();
        StoreCommands.check(order.version,version);
        if (!List.of("OPEN","CLOSING").contains(order.status)) throw Commands.invalidState();
        return order;
    }

    public BigDecimal subtotal(UUID tenant, UUID order) {
        return db.queryForObject("""
                select coalesce(sum(i.unit_price_snapshot*q.valid),0.00) from order_batch b
                join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+" where b.tenant_id=? and b.order_id=?",BigDecimal.class,tenant,order);
    }

    Object change(Context ctx,Order order,String next,String reason) {
        if (next.equals(order.status)) throw Commands.invalidState();
        if ("CLOSING".equals(next) && subtotal(ctx.tenant(),order.id).signum()==0) throw Commands.invalidState();
        if ("CANCELLED".equals(next) && subtotal(ctx.tenant(),order.id).signum()!=0) throw Commands.invalidState();
        if (db.queryForObject("select exists(select from payment where tenant_id=? and order_id=?)",
                Boolean.class,ctx.tenant(),order.id)) throw Commands.invalidState();
        return transition(ctx,order,next,reason);
    }

    public record ServiceFee(boolean applied,BigDecimal percentage,BigDecimal amount) {}

    public ServiceFee fee(Context ctx,UUID order) {
        return db.query("""
                select service_fee_applied,service_fee_percentage_snapshot,service_fee_amount_snapshot
                from customer_order where tenant_id=? and id=? and service_fee_applied is not null
                """,(rs,n)->new ServiceFee(rs.getBoolean(1),rs.getBigDecimal(2),rs.getBigDecimal(3)),
                ctx.tenant(),order).stream().findFirst().orElse(null);
    }

    public List<UUID> pending(Context ctx,UUID order,BigDecimal subtotal) {
        List<UUID> pending=new ArrayList<>();
        db.queryForList("""
                select i.id from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                where b.tenant_id=? and b.order_id=? order by i.id for update of i
                """,UUID.class,ctx.tenant(),order);
        var values=db.query("""
                select i.id,i.production_status,i.unit_price_snapshot*q.valid from order_item i
                join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                """+Quantities.JOIN+" where b.tenant_id=? and b.order_id=? and q.valid>0",(rs,n)->{
            if (Set.of("PENDING","IN_PROGRESS").contains(rs.getString(2))) pending.add(rs.getObject(1,UUID.class));
            return rs.getBigDecimal(3);
        },ctx.tenant(),order);
        if (values.stream().reduce(BigDecimal.ZERO,BigDecimal::add).compareTo(subtotal)!=0) throw Commands.invalidState();
        return pending;
    }

    public Map<String,Object> settle(Context ctx,Order order,ServiceFee fee,boolean end,Timestamp at,BusinessCalendar calendar) {
        Timestamp closed=end?closingTime(ctx,order,at):null;
        String next=end?"CLOSED":"CLOSING";
        db.update("""
                update customer_order set status=?,version=version+1,service_fee_applied=?,
                service_fee_percentage_snapshot=?,service_fee_amount_snapshot=?,closed_by=?,
                closed_at=?,closed_operational_date=? where tenant_id=? and id=?
                """,next,fee.applied,fee.percentage,fee.amount,end?ctx.actor():null,closed,
                end?calendar.day(closed.toInstant()):null,ctx.tenant(),order.id);
        if (end) event(ctx,order,next,"ORDER_CLOSED",null);
        return order.state(next,order.version+1);
    }

    private Timestamp closingTime(Context ctx,Order order,Timestamp confirmation) {
        return db.queryForObject("""
                select greatest(clock_timestamp(),opened_at,cast(? as timestamptz))
                from customer_order where tenant_id=? and id=?
                """,Timestamp.class,confirmation,ctx.tenant(),order.id);
    }

    private Map<String,Object> transition(Context ctx,Order order,String next,String reason) {
        boolean end=next.equals("CLOSED") || next.equals("CANCELLED");
        var calendar=end?calendars.lock(ctx.tenant()):null;
        Timestamp closed=end?closingTime(ctx,order,null):null;
        db.update("""
                update customer_order set status=?,version=version+1,cancellation_reason=?,closed_by=?,
                closed_at=?,closed_operational_date=? where tenant_id=? and id=?
                """,next,reason,end?ctx.actor():null,closed,end?calendar.day(closed.toInstant()):null,ctx.tenant(),order.id);
        event(ctx,order,next,switch(next) {
            case "OPEN" -> "ORDER_REOPENED";
            case "CLOSING" -> "BILL_REQUESTED";
            case "CANCELLED" -> "EMPTY_ORDER_CANCELLED";
            case "CLOSED" -> "ORDER_CLOSED";
            default -> throw new IllegalStateException();
        },reason);
        return order.state(next,order.version+1);
    }

    private void event(Context ctx,Order order,String next,String action,String reason) {
        var changes=new HashMap<String,Object>();
        changes.put("serviceType",order.type());
        if (order.table!=null) changes.put("tableId",order.table);
        boolean opening="ORDER_OPENED".equals(action);
        changes.put("status",opening?next:Map.of("before",order.status,"after",next));
        changes.put("version",opening?0:Map.of("before",order.version,"after",order.version+1));
        events.publishEvent(br.com.comanda.shared.Signal.order(ctx.tenant(),action,order.id));
        audit.record(ctx.audit(),ctx.tenant(),"CUSTOMER_ORDER",order.id,action,changes,reason);
    }
}
