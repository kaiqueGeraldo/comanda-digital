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
record Kitchen(Commands commands,Items items,NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) {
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
    Object queue(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"destination");
        return cards(page,"i.production_status in ('PENDING','IN_PROGRESS')"+
                page.filter("destination","BAR|KITCHEN","i.destination_snapshot"),"b.sent_at,i.id");
    }

    @GetMapping("/orders/ready-items")
    Object ready(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        return cards(Listing.parse(db,actor.tenantId(),query),"i.production_status='READY'","i.ready_at,i.id");
    }

    private Object cards(Listing page,String filter,String order) {
        String select="""
                select o.id as "orderId",o.number,o.service_type as "serviceType",t.label as "tableLabel",
                o.customer_label as "customerLabel",b.id as "batchId",i.id as "itemId",i.product_name_snapshot as "productName",
                i.item_type as "itemType",
                case when i.item_type='PIZZA' then cast(json_build_object('sizeName',i.size_name_snapshot,
                    'flavors',(select json_agg(json_build_object('name',f.flavor_name_snapshot,
                        'fractionNumerator',f.fraction_numerator,'fractionDenominator',f.fraction_denominator)
                        order by f.position) from order_item_flavor f where f.tenant_id=i.tenant_id and f.order_item_id=i.id),
                    'options',coalesce((select json_agg(json_build_object('kind',a.option_kind_snapshot,'name',a.option_name_snapshot)
                        order by a.position) from order_item_addon a where a.tenant_id=i.tenant_id and a.order_item_id=i.id),'[]'))
                    as text) end as pizza,
                i.quantity,i.destination_snapshot as destination,i.notes,b.sent_at as "sentAt",i.started_at as "startedAt",
                i.ready_at as "readyAt",i.production_status as "productionStatus",i.version
                """;
        String from="""
                from order_item i join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
                join customer_order o on o.tenant_id=b.tenant_id and o.id=b.order_id
                left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id
                where i.tenant_id=:tenant and
                """+filter;
        var rows=page.rows(select+from+" order by "+order+" limit :size offset :offset");
        rows.forEach(row->row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v)));
        rows.forEach(row->row.remove("pizza",null));
        return page.page(rows,db.queryForObject("select count(*) "+from,page.params(),Long.class));
    }
}
