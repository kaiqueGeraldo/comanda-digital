package br.com.comanda.catalog;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreInput;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;

@RestController
record Menu(NamedParameterJdbcTemplate db) {
    @GetMapping("/orders/categories")
    Object categories(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        return Listing.parse(db,actor.tenantId(),query).list("select id,name ","from category where tenant_id=:tenant and active","name,id");
    }

    @GetMapping("/orders/products")
    Object products(@AuthenticationPrincipal Account actor,@RequestParam MultiValueMap<String,String> query) {
        if (query.containsKey("ids") && !query.containsKey("size")) {
            query=new LinkedMultiValueMap<>(query);
            query.set("size","50");
        }
        var page=Listing.parse(db,actor.tenantId(),query,"categoryId","ids");
        var params=page.params();
        if (params.containsKey("categoryId"))
            params.put("categoryId",StoreInput.uuid((String)params.get("categoryId"),"categoryId"));
        if (params.containsKey("ids")) {
            var ids=new HashSet<UUID>();
            for (String id:params.get("ids").toString().split(",",-1))
                if (!ids.add(StoreInput.uuid(id,"ids")) || ids.size()>50) throw ApiFailure.invalid("ids");
            params.put("ids",ids);
        }
        String select="""
                select p.id,p.category_id as "categoryId",p.name,p.type,p.destination,cast(v.price as text) as price
                """;
        String from="""
                from product p join category c on c.tenant_id=p.tenant_id and c.id=p.category_id
                left join product_variant v on v.tenant_id=p.tenant_id and v.product_id=p.id
                where p.tenant_id=:tenant and p.active and c.active and (v.id is not null or exists (
                    select 1 from pizza_size s join pizza_flavor_price g on g.tenant_id=s.tenant_id and g.pizza_size_id=s.id
                    join pizza_flavor f on f.tenant_id=g.tenant_id and f.id=g.flavor_id
                    where s.tenant_id=p.tenant_id and s.product_id=p.id and s.active and f.active and g.active))
                """;
        if (params.containsKey("categoryId")) {
            if (db.queryForList("select id from category where tenant_id=:tenant and id=:categoryId",params).isEmpty())
                throw ApiFailure.missing();
            from+=" and p.category_id=:categoryId";
        }
        if (!params.containsKey("ids")) return page.list(select,from,"p.name,p.id");
        var rows=page.rows(select+from+" and p.id in (:ids) order by p.name,p.id");
        return page.page(rows.stream().skip((int)params.get("offset")).limit(page.size()).toList(),rows.size());
    }
}
