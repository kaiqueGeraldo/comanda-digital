package br.com.comanda.ordering;

import br.com.comanda.shared.ApiFailure;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;

public record Quantities(int original,int cancelled,int requested) {
    public Quantities {
        if (cancelled<0 || cancelled>original || requested<0 || requested>original-cancelled)
            throw new IllegalStateException("Invalid cancellation balance");
    }

    public int valid() { return original-cancelled; }

    public static ApiFailure paused() {
        return new ApiFailure(409,"CANCELLATION_PENDING","Aguarde a decisão do cancelamento.");
    }

    // Uma linha por item, mesmo quando ainda não há histórico.
    public static final String PIZZA="""
                i.item_type as "itemType",
                case when i.item_type='PIZZA' then cast(json_build_object('sizeName',i.size_name_snapshot,
                    'flavors',(select json_agg(json_build_object('name',f.flavor_name_snapshot,
                        'fractionNumerator',f.fraction_numerator,'fractionDenominator',f.fraction_denominator)
                        order by f.position) from order_item_flavor f where f.tenant_id=i.tenant_id and f.order_item_id=i.id),
                    'options',coalesce((select json_agg(json_build_object('kind',a.option_kind_snapshot,'name',a.option_name_snapshot)
                        order by a.position) from order_item_addon a where a.tenant_id=i.tenant_id and a.order_item_id=i.id),'[]'))
                    as text) end as pizza,
                """;
    public static final String JOIN="""
            cross join lateral (
              select coalesce(sum(r.quantity) filter(where r.status='APPROVED'),0)::integer cancelled,
                     coalesce(max(r.quantity) filter(where r.status='REQUESTED'),0) requested
              from cancellation_request r where r.tenant_id=i.tenant_id and r.order_item_id=i.id
              and r.status in ('APPROVED','REQUESTED')
            ) c
            cross join lateral (select i.quantity-c.cancelled as valid) q
            """;
    public static final String FIELDS="""
            q.valid as "validQuantity",c.cancelled as "cancelledQuantity",c.requested,
            """;

    public static void project(Map<String,Object> row) {
        var quantities=new Quantities((int)row.get("quantity"),(int)row.get("cancelledQuantity"),(int)row.remove("requested"));
        row.put("pendingCancellation",quantities.requested==0?null:Map.of("quantity",quantities.requested));
    }

    static Quantities read(JdbcTemplate db,UUID tenant,UUID item) {
        return db.queryForObject("select i.quantity,c.cancelled,c.requested from order_item i "+JOIN+
                " where i.tenant_id=? and i.id=?",(rs,n)->new Quantities(rs.getInt(1),rs.getInt(2),rs.getInt(3)),tenant,item);
    }

    public static void requireUnpaused(JdbcTemplate db,UUID tenant,UUID order) {
        if (db.queryForObject("""
                select exists(select from order_batch b join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                join cancellation_request r on r.tenant_id=i.tenant_id and r.order_item_id=i.id
                where b.tenant_id=? and b.order_id=? and r.status='REQUESTED')
                """,Boolean.class,tenant,order)) throw paused();
    }
}
