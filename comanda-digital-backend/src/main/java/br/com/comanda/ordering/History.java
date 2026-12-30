package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
class History {
    private final NamedParameterJdbcTemplate db;
    private final tools.jackson.databind.ObjectMapper mapper;

    History(NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) {
        this.db=db;
        this.mapper=mapper;
    }

    private static final String TRANSFER="""
            select h.id as "transferId",h.order_id as "orderId",h.order_version as "orderVersion",
            h.from_table_id as "fromTableId",h.to_table_id as "toTableId",h.from_label as "fromLabel",
            h.to_label as "toLabel",h.transferred_by as "transferredBy",a.name as "transferredByName",
            h.transferred_at as "transferredAt",h.reason from table_transfer h
            join user_account a on a.tenant_id=h.tenant_id and a.id=h.transferred_by where h.tenant_id=:tenant
            """;
    private static final String REQUEST="""
            select r.id as "requestId",r.order_item_id as "itemId",r.quantity,r.reason,r.status,
            r.delivered_exception as "deliveredException",r.requested_by as "requestedBy",a.name as "requestedByName",
            r.requested_at as "requestedAt",r.decided_by as "decidedBy",d.name as "decidedByName",
            r.decided_at as "decidedAt",r.decision_reason as "decisionReason",r.version
            """;
    private static final String AUTHORS="""
            join user_account a on a.tenant_id=r.tenant_id and a.id=r.requested_by
            left join user_account d on d.tenant_id=r.tenant_id and d.id=r.decided_by
            """;
    private static final String CHAIN="""
            join order_item i on i.tenant_id=r.tenant_id and i.id=r.order_item_id
            join order_batch b on b.tenant_id=i.tenant_id and b.id=i.batch_id
            """;

    static void attach(Listing page,Map<String,Object> order) {
        order.put("transfers",page.rows(TRANSFER+" and h.order_id=:id order by h.order_version"));
        order.put("cancellations",page.rows(REQUEST+" from cancellation_request r "+AUTHORS+CHAIN+
                " where r.tenant_id=:tenant and b.order_id=:id order by r.requested_at,r.id"));
    }

    Map<String,Object> entry(UUID tenant,UUID id,boolean transfer) {
        return new Listing(db,Map.of("tenant",tenant,"id",id),0,1).rows(transfer?TRANSFER+" and h.id=:id":
                REQUEST+" from cancellation_request r "+AUTHORS+" where r.tenant_id=:tenant and r.id=:id").getFirst();
    }

    @GetMapping("/cancellations")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object panel(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"bucket");
        boolean pending=switch((String)page.params().getOrDefault("bucket","PENDING")) {
            case "PENDING" -> true;
            case "HISTORY" -> false;
            default -> throw ApiFailure.invalid("bucket");
        };
        String from=" from cancellation_request r where r.tenant_id=:tenant and "+
                (pending?"r.status='REQUESTED'":"r.status in ('APPROVED','REJECTED')");
        String order=pending?" order by r.requested_at,r.id":" order by r.decided_at desc,r.id desc";
        var rows=page.rows("with entries as materialized (select r.*"+from+order+" limit :size offset :offset), "+"""
                lines as materialized (
                  select i.tenant_id,i.id,b.order_id,i.version,i.product_name_snapshot,i.production_status,i.notes,
                  """+Quantities.PIZZA+"""
                  i.quantity,q.valid,c.cancelled
                  from (select distinct tenant_id,order_item_id from entries) r
                  """+CHAIN+Quantities.JOIN+") "+REQUEST+"""
                ,o.id as "orderId",o.number,o.service_type as "serviceType",t.label as "tableLabel",
                o.customer_label as "customerLabel",o.version as "orderVersion",i.version as "itemVersion",
                i.product_name_snapshot as "productName",i.production_status as "productionStatus",i.notes,
                i."itemType",i.pizza,i.quantity as original,i.valid as "validQuantity",i.cancelled as "cancelledQuantity"
                from entries r
                """+AUTHORS+"""
                join lines i on i.tenant_id=r.tenant_id and i.id=r.order_item_id
                join customer_order o on o.tenant_id=i.tenant_id and o.id=i.order_id
                left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id
                """+order);
        for (var row:rows) {
            var request=new LinkedHashMap<String,Object>();
            for (var key:List.of("requestId","itemId","quantity","reason","status","deliveredException","requestedBy",
                    "requestedByName","requestedAt","decidedBy","decidedByName","decidedAt","decisionReason","version"))
                request.put(key,row.remove(key));
            row.put("request",request);
            row.put("quantity",row.remove("original"));
            row.remove("pizza",null);
            row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v));
        }
        return page.page(rows,db.queryForObject("select count(*)"+from,page.params(),Long.class));
    }
}
