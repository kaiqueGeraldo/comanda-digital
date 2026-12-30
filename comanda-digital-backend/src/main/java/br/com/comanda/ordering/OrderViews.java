package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreInput;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
public class OrderViews {
    private final NamedParameterJdbcTemplate db;
    private final tools.jackson.databind.ObjectMapper mapper;
    OrderViews(NamedParameterJdbcTemplate db,tools.jackson.databind.ObjectMapper mapper) { this.db=db; this.mapper=mapper; }

    @GetMapping("/orders/tables")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object tables(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"state");
        String state="case when o.id is null then 'FREE' when o.status='OPEN' then 'OCCUPIED' else 'CLOSING' end";
        return page.list("select t.id as \"tableId\",t.label,t.capacity,o.id as \"orderId\",o.number,"+state+" as state ","""
                from dining_table t left join customer_order o on t.tenant_id=o.tenant_id and t.id=o.table_id
                and o.service_type='TABLE' and o.status in ('OPEN','CLOSING') where t.tenant_id=:tenant and t.active
                """+page.filter("state","FREE|OCCUPIED|CLOSING",state),"t.label,t.id");
    }

    private static final String SUMMARY="""
            select o.id as "orderId",o.number,o.status,o.version,o.opened_at as "openedAt",
            o.service_type as "serviceType",t.label as "tableLabel",o.customer_label as "customerLabel"
            """;
    private static final String TABLE=" left join dining_table t on t.tenant_id=o.tenant_id and t.id=o.table_id ";

    @GetMapping("/orders")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object list(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"serviceType","status");
        String from=" from customer_order where tenant_id=:tenant and status in ('OPEN','CLOSING')"+
                page.filter("serviceType","TABLE|COUNTER","service_type")+page.filter("status","OPEN|CLOSING","status");
        return page.result("with orders as materialized (select *"+from+
                " order by opened_at,id limit :size offset :offset) "+SUMMARY+"""
                ,cast(coalesce(sum(i.unit_price_snapshot*q.valid),0.00) as text) as subtotal,bool_or(c.requested>0) as "hasPendingCancellation" from orders o
                """+TABLE+"""
                left join order_batch b on b.tenant_id=o.tenant_id and b.order_id=o.id
                left join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+"""
                group by o.id,o.number,o.status,o.version,o.opened_at,o.service_type,t.label,o.customer_label
                order by o.opened_at,o.id
                """,from);
    }

    public Map<String,Object> consumption(Account actor,String id,MultiValueMap<String,String> query) {
        StoreInput.noQuery(query);
        var page=Listing.parse(db,actor.tenantId(),query);
        page.params().put("id",StoreInput.uuid(id));
        var order=page.rows(SUMMARY+",o.table_id as \"tableId\",o.service_fee_applied as \"serviceFeeApplied\",cast(o.service_fee_percentage_snapshot as text) as \"serviceFeePercentage\",cast(coalesce(o.service_fee_amount_snapshot,0.00) as text) as \"serviceFeeAmount\" from customer_order o"+TABLE+"where o.tenant_id=:tenant and o.id=:id")
                .stream().findFirst().orElseThrow(ApiFailure::missing);
        var rows=page.rows("""
                select b.id as "batchId",b.sent_at as "sentAt",i.id as "itemId",i.product_name_snapshot as "productName",
                i.item_type as "itemType",
                case when i.item_type='PIZZA' then cast(json_build_object('sizeName',i.size_name_snapshot,
                    'pricingRule',i.pricing_rule_snapshot,'basePrice',cast(i.base_price_snapshot as text),
                    'addonsPrice',cast(i.addons_price_snapshot as text),
                    'flavors',(select json_agg(json_build_object('name',f.flavor_name_snapshot,
                        'fractionNumerator',f.fraction_numerator,'fractionDenominator',f.fraction_denominator,'price',cast(f.flavor_price_snapshot as text))
                        order by f.position) from order_item_flavor f where f.tenant_id=i.tenant_id and f.order_item_id=i.id),
                    'options',coalesce((select json_agg(json_build_object('kind',a.option_kind_snapshot,'name',a.option_name_snapshot,'price',cast(a.option_price_snapshot as text))
                        order by a.position) from order_item_addon a where a.tenant_id=i.tenant_id and a.order_item_id=i.id),'[]'))
                    as text) end as pizza,
                """+Quantities.FIELDS+"""
                cast(i.unit_price_snapshot*q.valid as text) as "validTotalPrice",i.quantity,i.notes,i.destination_snapshot as destination,cast(i.unit_price_snapshot as text) as "unitPrice",
                cast(i.total_price_snapshot as text) as "totalPrice",i.production_status as "productionStatus",i.version
                from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                """+Quantities.JOIN+"""
                where b.tenant_id=:tenant and b.order_id=:id order by b.sent_at,b.id,i.id
                """);
        rows.forEach(row->row.computeIfPresent("pizza",(k,v)->mapper.readTree((String)v)));
        rows.forEach(row->row.remove("pizza",null));
        rows.forEach(Quantities::project);
        order.put("hasPendingCancellation",rows.stream().anyMatch(r->r.get("pendingCancellation")!=null));
        History.attach(page,order);
        order.put("items",rows);
        order.put("subtotal",rows.stream().map(row->new BigDecimal((String)row.get("validTotalPrice")))
                .reduce(new BigDecimal("0.00"),BigDecimal::add).toPlainString());
        return order;
    }
}
