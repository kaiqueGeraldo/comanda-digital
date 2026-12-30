package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.*;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public record Items(Commands commands,JdbcTemplate db,Audit audit,org.springframework.context.ApplicationEventPublisher events) {
    public enum Step {
        START("PENDING","IN_PROGRESS","started","b.sent_at","ITEM_STARTED"),
        READY("IN_PROGRESS","READY","ready","i.started_at","ITEM_READY"),
        DELIVER("READY","DELIVERED","delivered","i.ready_at","ITEM_DELIVERED");

        final String from,to,column,previous,event;
        Step(String from,String to,String column,String previous,String event) {
            this.from=from; this.to=to; this.column=column; this.previous=previous; this.event=event;
        }
    }

    @PostMapping(value="/orders/items/{id}/deliver",consumes="application/json")
    Object deliver(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,OrderController.Revision.class);
        UUID target=StoreInput.uuid(id);
        Commands.revision(request.body().version());
        return commands.run(actor,"DELIVER_ITEM",target,request,200,c->advance(c,target,request.body().version(),Step.DELIVER));
    }

    public Object advance(Commands.Context ctx,UUID id,long version,Step step) {
        if (db.queryForList("select id from order_item where tenant_id=? and id=? for update",
                UUID.class,ctx.tenant(),id).isEmpty()) throw ApiFailure.missing();
        var quantities=Quantities.read(db,ctx.tenant(),id);
        if (quantities.requested()>0) throw Quantities.paused();
        if (quantities.valid()==0) throw Commands.invalidState();
        var rows=db.queryForList("""
                update order_item i set production_status=?,version=version+1,
                %1$s_by=?,%1$s_at=greatest(clock_timestamp(),%2$s)
                from order_batch b where b.id=i.batch_id and b.tenant_id=i.tenant_id
                and i.tenant_id=? and i.id=? and i.version=? and i.production_status=?
                returning b.order_id,i.destination_snapshot,i.batch_id,i.%1$s_at as changed
                """.formatted(step.column,step.previous),step.to,ctx.actor(),ctx.tenant(),id,version,step.from);
        if (rows.isEmpty()) {
            long current=db.queryForList("select version from order_item where tenant_id=? and id=?",
                    Long.class,ctx.tenant(),id).stream().findFirst().orElseThrow(ApiFailure::missing);
            StoreCommands.check(current,version);
            throw Commands.invalidState();
        }
        var row=rows.getFirst();
        events.publishEvent(br.com.comanda.shared.Signal.item(ctx.tenant(),step.event,(UUID)row.get("order_id"),
                id,(String)row.get("destination_snapshot"),((Timestamp)row.get("changed")).toInstant()));
        audit.record(ctx.audit(),ctx.tenant(),"ORDER_ITEM",id,step.event,Map.of("batchId",row.get("batch_id"),
                "productionStatus",Map.of("before",step.from,"after",step.to),"version",Map.of("before",version,"after",version+1)));
        return Map.of("itemId",id,"productionStatus",step.to,"version",version+1,"changedAt",((Timestamp)row.get("changed")).toInstant());
    }
}
