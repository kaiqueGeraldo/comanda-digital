package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.Commands.Context;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.*;
import jakarta.servlet.http.HttpServletRequest;
import java.time.Instant;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
record Adjustments(Commands commands,Orders orders,JdbcTemplate db,History history) {
    record Transfer(Long version,UUID fromTableId,UUID toTableId,String expectedFromLabel,String expectedToLabel,String reason) {}
    record Request(UUID orderId,Long orderVersion,Long itemVersion,Integer quantity,String reason,Boolean deliveredException) {}
    record Decision(UUID orderId,UUID itemId,Long orderVersion,Long itemVersion,Long version,String decision,String decisionReason) {}

    private <T> Idempotency.Request<T> read(HttpServletRequest http,Class<T> type) {
        var input=commands.keys().read(http,type);
        if (input.key().version()!=4 || input.key().variant()!=2) throw ApiFailure.invalid("request");
        return input;
    }

    @PostMapping(value="/orders/{id}/transfers",consumes="application/json")
    Object transfer(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var input=read(http,Transfer.class);
        var t=input.body();
        var target=StoreInput.uuid(id);
        Commands.revision(t.version);
        if (t.fromTableId==null || t.toTableId==null || t.fromTableId.equals(t.toTableId)
                || t.expectedFromLabel==null || t.expectedToLabel==null) throw ApiFailure.invalid("request");
        StoreInput.text(t.expectedFromLabel,"expectedFromLabel",50);
        StoreInput.text(t.expectedToLabel,"expectedToLabel",50);
        if (t.reason!=null) StoreInput.text(t.reason,"reason",250);
        return commands.run(actor,"TRANSFER_TABLE",target,input,201,c->move(c,target,t));
    }

    private Object move(Context c,UUID target,Transfer t) {
        UUID tenant=c.tenant(),id=UUID.randomUUID();
        record Table(UUID id,String label,boolean active) {}
        var pair=db.query("""
                select id,label,active from dining_table where tenant_id=? and id in (?,?) order by id for update
                """,(rs,n)->new Table(rs.getObject(1,UUID.class),rs.getString(2),rs.getBoolean(3)),
                tenant,t.fromTableId,t.toTableId);
        if (pair.size()!=2) throw ApiFailure.missing();
        var from=pair.getFirst().id.equals(t.fromTableId)?pair.getFirst():pair.getLast();
        var to=pair.getFirst()==from?pair.getLast():pair.getFirst();
        var order=orders.acquire(c,target,false);
        if (!from.id.equals(order.table()) || !"OPEN".equals(order.status())) throw Commands.invalidState();
        StoreCommands.check(order.version(),t.version);
        if (!from.label.equals(t.expectedFromLabel) || !to.label.equals(t.expectedToLabel))
            throw new ApiFailure(409,"STALE_VERSION","Confira os nomes das mesas novamente.");
        if (!to.active) throw new ApiFailure(409,"TABLE_INACTIVE","Mesa inativa.");
        if (Orders.hasActiveOrder(db,tenant,to.id)) throw Orders.alreadyOpen();
        db.update("update customer_order set table_id=?,version=version+1 where tenant_id=? and id=?",to.id,tenant,target);
        db.update("""
                insert into table_transfer(id,tenant_id,order_id,order_version,from_table_id,to_table_id,
                from_label,to_label,transferred_by,transferred_at,reason) values (?,?,?,?,?,?,?,?,?,clock_timestamp(),?)
                """,id,tenant,target,t.version+1,from.id,to.id,from.label,to.label,c.actor(),t.reason);
        orders.audit().record(c.audit(),tenant,"CUSTOMER_ORDER",target,"TABLE_TRANSFERRED",
                Map.of("transferId",id,"fromTableId",from.id,"toTableId",to.id,"version",increment(t.version)),t.reason);
        orders.events().publishEvent(Signal.order(tenant,"TABLE_TRANSFERRED",target));
        if (db.queryForObject("""
                select exists(select from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+" where b.tenant_id=? and b.order_id=? and q.valid>0 and i.production_status in ('PENDING','IN_PROGRESS'))",
                Boolean.class,tenant,target))
            orders.events().publishEvent(Signal.table(tenant,"QUEUE_LABEL_CHANGED",null));
        return history.entry(tenant,id,true);
    }

    @PostMapping(value="/orders/items/{id}/cancellations",consumes="application/json")
    Object request(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var input=read(http,Request.class);
        var r=input.body();
        var item=StoreInput.uuid(id);
        Commands.revision(r.orderVersion);
        Commands.revision(r.itemVersion);
        if (r.orderId==null || r.deliveredException==null || r.quantity==null || r.quantity<1 || r.quantity>999
                || r.reason==null) throw ApiFailure.invalid("request");
        StoreInput.text(r.reason,"reason",250);
        if (r.deliveredException && actor.role().equals("WAITER")) throw ApiFailure.denied();
        return commands.run(actor,"REQUEST_CANCELLATION",item,input,201,c->{
            var order=orders.acquire(c,r.orderId,false);
            var calendar=r.deliveredException?orders.calendars().lock(c.tenant()):null;
            var line=lockItem(c,order,item);
            if (line.delivered() && actor.role().equals("WAITER")) throw ApiFailure.denied();
            eligible(c,line);
            if (line.delivered()!=r.deliveredException) throw Commands.invalidState();
            var balance=Quantities.read(db,c.tenant(),item);
            if (balance.requested()>0) throw Quantities.paused();
            line.check(r.orderVersion,r.itemVersion);
            if (r.quantity>balance.valid()) throw Commands.invalidState();
            UUID request=UUID.randomUUID();
            String status=r.deliveredException?"APPROVED":"REQUESTED";
            var at=db.queryForObject("select clock_timestamp()",java.sql.Timestamp.class);
            db.update("""
                    insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                    requested_by,requested_at,decided_by,decided_at,version,decided_operational_date)
                    values (?,?,?,?,?,?,?,?,?,?,?,?,?)
                    """,request,c.tenant(),item,r.quantity,r.reason,status,r.deliveredException,c.actor(),
                    at,r.deliveredException?c.actor():null,r.deliveredException?at:null,r.deliveredException?1:0,
                    r.deliveredException?calendar.day(at.toInstant()):null);
            return finish(c,line,balance,request,r.quantity,status,r.reason);
        });
    }

    @PostMapping(value="/cancellations/{id}/decision",consumes="application/json")
    Object decide(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var input=read(http,Decision.class);
        var d=input.body();
        var target=StoreInput.uuid(id);
        Commands.revision(d.orderVersion);
        Commands.revision(d.itemVersion);
        Commands.revision(d.version);
        if (d.orderId==null || d.itemId==null || d.decision==null || !d.decision.matches("APPROVE|REJECT")
                || d.decision.equals("REJECT")!=(d.decisionReason!=null)) throw ApiFailure.invalid("decision");
        if (d.decisionReason!=null) StoreInput.text(d.decisionReason,"decisionReason",250);
        return commands.run(actor,"DECIDE_CANCELLATION",target,input,200,c->{
            var order=orders.acquire(c,d.orderId,false);
            var calendar=orders.calendars().lock(c.tenant());
            var line=lockItem(c,order,d.itemId);
            var row=db.queryForList("""
                    select quantity,status,version from cancellation_request where tenant_id=? and order_item_id=? and id=? for update
                    """,c.tenant(),d.itemId,target).stream().findFirst().orElseThrow(ApiFailure::missing);
            eligible(c,line);
            if (!"REQUESTED".equals(row.get("status")) || line.delivered()) throw Commands.invalidState();
            line.check(d.orderVersion,d.itemVersion);
            StoreCommands.check((long)row.get("version"),d.version);
            var balance=Quantities.read(db,c.tenant(),d.itemId);
            if (balance.requested()!=(int)row.get("quantity")) throw new IllegalStateException();
            String status=d.decision.equals("APPROVE")?"APPROVED":"REJECTED";
            var at=db.queryForObject("""
                    select greatest(clock_timestamp(),requested_at) from cancellation_request where tenant_id=? and id=?
                    """,java.sql.Timestamp.class,c.tenant(),target);
            db.update("""
                    update cancellation_request set status=?,decided_by=?,decision_reason=?,
                    decided_at=?,decided_operational_date=?,version=1 where tenant_id=? and id=?
                    """,status,c.actor(),d.decisionReason,at,calendar.day(at.toInstant()),c.tenant(),target);
            return finish(c,line,balance,target,balance.requested(),status,d.decisionReason);
        });
    }

    private record Line(Orders.Order order,UUID item,String stage,String destination,long version) {
        boolean delivered() { return stage.equals("DELIVERED"); }
        void check(long root,long revision) {
            StoreCommands.check(order.version(),root);
            StoreCommands.check(version,revision);
        }
    }

    private Line lockItem(Context c,Orders.Order order,UUID item) {
        return db.query("""
                select i.production_status,i.destination_snapshot,i.version from order_item i
                join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                where i.tenant_id=? and i.id=? and b.order_id=? for update of i
                """,(rs,n)->new Line(order,item,rs.getString(1),rs.getString(2),rs.getLong(3)),
                c.tenant(),item,order.id()).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    private void eligible(Context c,Line line) {
        if (!Set.of("OPEN","CLOSING").contains(line.order.status())) throw Commands.invalidState();
        if (db.queryForObject("select exists(select from payment where tenant_id=? and order_id=? and status='CONFIRMED')",
                Boolean.class,c.tenant(),line.order.id()))
            throw new ApiFailure(409,"ORDER_HAS_PAYMENTS","Já há pagamento confirmado nesta comanda.");
    }

    private static Map<String,Long> increment(long before) { return Map.of("before",before,"after",before+1); }

    private Object finish(Context c,Line line,Quantities before,UUID request,int quantity,String status,String reason) {
        var after=new Quantities(before.original(),before.cancelled()+("APPROVED".equals(status)?quantity:0),
                "REQUESTED".equals(status)?quantity:0);
        UUID tenant=c.tenant(),root=line.order.id();
        db.update("update customer_order set version=version+1 where tenant_id=? and id=?",tenant,root);
        db.update("update order_item set version=version+1 where tenant_id=? and id=?",tenant,line.item);
        String action="CANCELLATION_"+status;
        var changes=new HashMap<String,Object>(Map.of("orderId",root,"itemId",line.item,"quantity",quantity,
                "productionStatus",line.stage,"deliveredException",line.delivered(),"status",status,
                "orderVersion",increment(line.order.version()),"itemVersion",increment(line.version)));
        if (!status.equals("REQUESTED")) {
            changes.put("validQuantity",Map.of("before",before.valid(),"after",after.valid()));
            changes.put("version",line.delivered()?1:increment(0));
            if (!line.delivered()) changes.put("status",Map.of("before","REQUESTED","after",status));
        }
        orders.audit().record(c.audit(),tenant,"CANCELLATION_REQUEST",request,action,changes,reason);
        var row=history.entry(tenant,request,false);
        orders.events().publishEvent(Signal.item(tenant,action,root,line.item,line.destination,
                (Instant)row.get(status.equals("REQUESTED")?"requestedAt":"decidedAt")));
        return Map.of("orderId",root,"orderVersion",line.order.version()+1,"itemVersion",line.version+1,
                "validQuantity",after.valid(),"cancelledQuantity",after.cancelled(),"request",row);
    }
}
