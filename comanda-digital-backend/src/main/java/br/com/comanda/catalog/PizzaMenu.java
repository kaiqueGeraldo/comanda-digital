package br.com.comanda.catalog;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
class PizzaMenu {
    private final NamedParameterJdbcTemplate db;
    private final PizzaRule rules;
    PizzaMenu(NamedParameterJdbcTemplate db,PizzaRule rules) { this.db=db; this.rules=rules; }

    record Size(UUID sizeId,String name,int maxFlavors) {}
    record Price(UUID sizeId,String price) {}
    record Flavor(UUID flavorId,String name,List<Price> prices) {}
    record Option(UUID optionId,String kind,String name,List<Price> prices) {}
    record Pizza(UUID productId,String name,String destination,List<Size> sizes,List<Flavor> flavors,List<Option> options) {}

    @GetMapping("/orders/pizzas")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object menu(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        if (query.size()!=1 || !query.containsKey("ids") || query.get("ids").size()!=1) throw ApiFailure.invalid("ids");
        var ids=new HashSet<UUID>();
        for (String value:query.getFirst("ids").split(",",-1))
            if (!ids.add(StoreInput.uuid(value,"ids")) || ids.size()>50) throw ApiFailure.invalid("ids");
        var params=new HashMap<String,Object>();
        params.put("tenant",actor.tenantId());
        params.put("ids",ids);
        String rule=rules.read(actor.tenantId(),false);
        var products=new LinkedHashMap<UUID,Pizza>();
        var sizes=new HashSet<UUID>();
        for (var row:db.queryForList("""
                select p.id,p.name,p.destination,s.id as size,s.name as label,s.max_flavors
                from product p join category c on c.tenant_id=p.tenant_id and c.id=p.category_id
                join pizza_size s on s.tenant_id=p.tenant_id and s.product_id=p.id
                where p.tenant_id=:tenant and p.id in (:ids) and p.active and c.active and s.active
                  and exists (select 1 from pizza_flavor_price g join pizza_flavor f
                    on f.tenant_id=g.tenant_id and f.id=g.flavor_id
                    where g.tenant_id=s.tenant_id and g.product_id=p.id and g.pizza_size_id=s.id and f.active and g.active)
                order by p.name,p.id,s.name,s.id
                """,params)) {
            var product=products.computeIfAbsent((UUID)row.get("id"),id->new Pizza(id,(String)row.get("name"),
                    (String)row.get("destination"),new ArrayList<>(),new ArrayList<>(),new ArrayList<>()));
            UUID size=(UUID)row.get("size");
            sizes.add(size);
            product.sizes.add(new Size(size,(String)row.get("label"),(int)row.get("max_flavors")));
        }
        if (!sizes.isEmpty()) {
            params.put("sizes",sizes.toArray(UUID[]::new));
            components(params,products,true);
            components(params,products,false);
        }
        return Map.of("pizzaPricingRule",rule,"items",products.values());
    }

    private void components(Map<String,Object> params,Map<UUID,Pizza> products,boolean flavors) {
        String key=flavors?"flavor":"option";
        String root=flavors?"pizza_flavor":"addon_option";
        var prices=new HashMap<UUID,List<Price>>();
        db.query("""
                select r.product_id,r.id,r.name,%s g.pizza_size_id,g.price
                from %s r join pizza_%s_price g on g.tenant_id=r.tenant_id and g.%s_id=r.id
                where r.tenant_id=:tenant and r.product_id in (:ids) and g.pizza_size_id=any(:sizes)
                  and r.active and g.active order by r.name,r.id,g.pizza_size_id
                """.formatted(flavors?"":"r.kind,",root,key,key),params,rs->{
            var product=products.get(rs.getObject("product_id",UUID.class));
            UUID id=rs.getObject("id",UUID.class);
            var list=prices.get(id);
            if (list==null) {
                list=new ArrayList<>();
                prices.put(id,list);
                if (flavors) product.flavors.add(new Flavor(id,rs.getString("name"),list));
                else product.options.add(new Option(id,rs.getString("kind"),rs.getString("name"),list));
            }
            list.add(new Price(rs.getObject("pizza_size_id",UUID.class),rs.getString("price")));
        });
    }
}
