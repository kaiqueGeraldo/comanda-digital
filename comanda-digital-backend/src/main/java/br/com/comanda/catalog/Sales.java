package br.com.comanda.catalog;

import br.com.comanda.shared.ApiFailure;
import java.math.BigDecimal;
import java.util.*;
import br.com.comanda.catalog.PizzaPricing.*;
import br.com.comanda.tenant.PizzaRule;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record Sales(NamedParameterJdbcTemplate db,PizzaRule rules) {
    public record Product(String name,String destination,UUID variant,BigDecimal price) {}

    public record Request(UUID productId,Choice pizza) {}
    public record Resolved(Product product,Quote quote) {}
    private record Pair(UUID part,UUID size) {}

    public List<Resolved> lock(UUID tenant,List<Request> requests) {
        var ids=new HashSet<UUID>();
        var sizes=new HashSet<UUID>();
        var flavors=new HashSet<UUID>();
        var options=new HashSet<UUID>();
        var flavorCells=new HashSet<Pair>();
        var optionCells=new HashSet<Pair>();
        for (var request:requests) {
            ids.add(request.productId);
            var pizza=request.pizza;
            if (pizza==null) continue;
            sizes.add(pizza.sizeId());
            flavors.addAll(pizza.flavorIds());
            options.addAll(pizza.options());
            pizza.flavorIds().forEach(id->flavorCells.add(new Pair(id,pizza.sizeId())));
            pizza.options().forEach(id->optionCells.add(new Pair(id,pizza.sizeId())));
        }
        String rule=sizes.isEmpty()?null:rules.read(tenant,true);
        var params=Map.of("tenant",tenant,"ids",ids);
        var rows=db.queryForList("""
                select id,category_id,name,destination,active,type from product
                where tenant_id=:tenant and id in (:ids) order by id for share
                """,params);
        if (rows.size()!=ids.size()) throw ApiFailure.missing();
        var categories=new HashSet<UUID>();
        for (var row:rows) {
            if (!Boolean.TRUE.equals(row.get("active"))) throw unavailable();
            categories.add((UUID)row.get("category_id"));
        }
        if (db.queryForList("""
                select id from category where tenant_id=:tenant and id in (:categories) and active order by id for share
                """,Map.of("tenant",tenant,"categories",categories)).size()!=categories.size()) throw unavailable();
        var variants=new HashMap<UUID,Map<String,Object>>();
        db.queryForList("""
                select id,product_id,price from product_variant
                where tenant_id=:tenant and product_id in (:ids) order by id for share
                """,params).forEach(row->variants.put((UUID)row.get("product_id"),row));
        var products=new HashMap<UUID,Product>();
        for (var row:rows) {
            UUID id=(UUID)row.get("id");
            var variant=variants.get(id);
            if (variant==null) {
                if ("SIMPLE".equals(row.get("type"))) throw unavailable();
                products.put(id,new Product((String)row.get("name"),(String)row.get("destination"),null,null));
                continue;
            }
            products.put(id,new Product((String)row.get("name"),(String)row.get("destination"),
                    (UUID)variant.get("id"),(BigDecimal)variant.get("price")));
        }
        for (var request:requests) {
            var product=products.get(request.productId);
            if ((request.pizza==null)!=(product.variant!=null)) throw ApiFailure.invalid("pizza");
        }
        var sizeRows=roots(tenant,"pizza_size",sizes);
        var flavorRows=roots(tenant,"pizza_flavor",flavors);
        var optionRows=roots(tenant,"addon_option",options);
        var flavorPrices=prices(tenant,"flavor",flavorCells);
        var optionPrices=prices(tenant,"option",optionCells);
        var result=new ArrayList<Resolved>();
        for (var request:requests) {
            var product=products.get(request.productId);
            var choice=request.pizza;
            if (choice==null) {
                result.add(new Resolved(product,null));
                continue;
            }
            var size=local(sizeRows.get(choice.sizeId()),request.productId);
            var selected=choice.flavorIds().stream().map(id->part(request,id,null,flavorRows,flavorPrices)).toList();
            var extras=choice.options().stream().map(id->part(request,id,id.equals(choice.crustId())?"CRUST":"ADDON",
                    optionRows,optionPrices)).toList();
            result.add(new Resolved(product,PizzaPricing.calculate((String)size.get("name"),(int)size.get("max_flavors"),
                    rule,selected,extras)));
        }
        return result;
    }

    private Map<UUID,Map<String,Object>> roots(UUID tenant,String table,Set<UUID> ids) {
        var result=new HashMap<UUID,Map<String,Object>>();
        if (!ids.isEmpty()) db.queryForList("select * from "+table+
                " where tenant_id=:tenant and id in (:ids) order by id for share",Map.of("tenant",tenant,"ids",ids))
                .forEach(row->result.put((UUID)row.get("id"),row));
        if (ids.size()!=result.size()) throw ApiFailure.missing();
        return result;
    }

    private Map<Pair,BigDecimal> prices(UUID tenant,String key,Set<Pair> pairs) {
        var result=new HashMap<Pair,BigDecimal>();
        if (pairs.isEmpty()) return result;
        var values=pairs.stream().map(p->new Object[]{p.part,p.size}).toList();
        for (var row:db.queryForList("select "+key+"_id as part,pizza_size_id,price,active from pizza_"+key+
                "_price where tenant_id=:tenant and ("+key+"_id,pizza_size_id) in (:pairs) order by 1,2 for share",
                Map.of("tenant",tenant,"pairs",values)))
            if ((boolean)row.get("active"))
                result.put(new Pair((UUID)row.get("part"),(UUID)row.get("pizza_size_id")),(BigDecimal)row.get("price"));
        return result;
    }

    private static Map<String,Object> local(Map<String,Object> row,UUID product) {
        if (!product.equals(row.get("product_id"))) throw ApiFailure.missing();
        if (!(boolean)row.get("active")) throw unavailable();
        return row;
    }

    private static Part part(Request request,UUID id,String kind,Map<UUID,Map<String,Object>> rows,Map<Pair,BigDecimal> prices) {
        var row=local(rows.get(id),request.productId);
        if (!Objects.equals(kind,row.get("kind"))) throw ApiFailure.invalid("kind");
        var price=prices.get(new Pair(id,request.pizza.sizeId()));
        if (price==null) throw unavailable();
        return new Part(id,(String)row.get("name"),kind,price);
    }

    static ApiFailure unavailable() {
        return new ApiFailure(409,"PRODUCT_UNAVAILABLE","Produto indisponível. Revise a seleção.");
    }
}
