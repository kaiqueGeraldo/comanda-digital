package br.com.comanda.kitchen;

import br.com.comanda.identity.Account;
import br.com.comanda.ordering.*;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreInput;
import jakarta.servlet.http.HttpServletRequest;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
class Kitchen {
    private final Commands commands;
    private final Items items;
    private final NamedParameterJdbcTemplate db;
    private final tools.jackson.databind.ObjectMapper mapper;

    Kitchen(Commands commands,Items items,NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) {
        this.commands=commands; this.items=items; this.db=db; this.mapper=mapper;
    }
    record Advance(Long version,String productionStatus) {}

    @PostMapping(value="/kitchen/items/{id}/advance",consumes="application/json")
    Object advance(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        var request=commands.keys().read(http,Advance.class);
        UUID target=StoreInput.uuid(id);
        var body=request.body();
        Commands.revision(body.version);
        var step=switch(body.productionStatus) {
            case "IN_PROGRESS" -> Items.Step.START;
            case "READY" -> Items.Step.READY;
            case null, default -> throw ApiFailure.invalid("productionStatus");
        };
        return commands.run(actor,"ADVANCE_ITEM",target,request,200,c->items.advance(c,target,body.version,step));
    }

    @GetMapping("/kitchen/items")
    @org.springframework.transaction.annotation.Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public Object queue(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"destination");
        return cards(page,"i.production_status in ('PENDING','IN_PROGRESS')"+
                page.filter("destination","BAR|KITCHEN","i.destination_snapshot"),"b.sent_at,i.id");
    }

    @GetMapping("/orders/ready-items")
    @org.springframework.transaction.annotation.Transactional(readOnly=true,isolation=org.springframework.transaction.annotation.Isolation.REPEATABLE_READ)
    public Object ready(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        return cards(Listing.parse(db,actor.tenantId(),query),"i.production_status='READY'","i.ready_at,i.id");
    }

    private Object cards(Listing page,String filter,String order) {
        String select="""
                select o.id as "orderId",o.number,o.service_type as "serviceType",t.label as "tableLabel",
                o.customer_label as "customerLabel",b.id as "batchId",i.id as "itemId",i.product_name_snapshot as "productName",
"""+Quantities.PIZZA+Quantities.FIELDS+"""
                i.quantity,i.destination_snapshot as destination,i.notes,b.sent_at as "sentAt",i.started_at as "startedAt",
                i.ready_at as "readyAt",i.production_status as "productionStatus",i.version
                """;
        String from="""
                from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                join customer_order o on o.tenant_id=b.tenant_id and o.id=b.order_id
                left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id
                """+Quantities.JOIN+"""
                where i.tenant_id=:tenant and q.valid>0 and
                """+filter;
        var rows=page.rows(select+from+" order by "+order+" limit :size offset :offset");
        rows.forEach(row->row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v)));
        rows.forEach(Quantities::project);
        rows.forEach(row->row.remove("pizza",null));
        return page.page(rows,db.queryForObject("select count(*) "+from,page.params(),Long.class));
    }
}
