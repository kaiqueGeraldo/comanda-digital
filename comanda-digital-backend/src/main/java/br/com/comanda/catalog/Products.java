package br.com.comanda.catalog;

import br.com.comanda.tenant.*;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/products")
class Products extends StoreCollection<Products.Create,Products.Update> {
    record Create(@NotNull String categoryId, @NotNull String name, @NotNull @Pattern(regexp="BAR|KITCHEN") String destination,
                  String price, @Pattern(regexp="SIMPLE|PIZZA") String type) {}
    record Update(@NotNull String categoryId, @NotNull String name, @NotNull @Pattern(regexp="BAR|KITCHEN") String destination,
                  String price, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    Products(StoreCommands commands) {
        super(commands,"product","""
                r.name,r.type,r.destination,r.created_at as "createdAt",r.updated_at as "updatedAt",
                c.id as "categoryId",c.name as "categoryName",c.active as "categoryActive",
                v.price::text as price,(r.active and c.active and (v.id is not null or exists (
                    select 1 from pizza_size s join pizza_flavor_price g on g.tenant_id=s.tenant_id and g.pizza_size_id=s.id
                    join pizza_flavor f on f.tenant_id=g.tenant_id and f.id=g.flavor_id
                    where s.tenant_id=r.tenant_id and s.product_id=r.id and s.active and f.active and g.active))) as available
                ""","""
                join category c on (c.tenant_id,c.id)=(r.tenant_id,r.category_id)
                left join product_variant v on (v.tenant_id,v.product_id)=(r.tenant_id,r.id)
                ""","name","PRODUCT","categoryId","name","type","destination","price","active","version");
    }

    protected void validateCategory(UUID tenant, UUID category) {
        if (commands.jdbc().queryForList("select id from category where tenant_id=? and id=?",
                UUID.class,tenant,category).isEmpty()) throw ApiFailure.missing();
    }

    private Map<String,Object> lock(UUID tenant, UUID category) {
        return commands.jdbc().queryForList("select name,active from category where tenant_id=? and id=? for share",
                tenant,category).stream().findFirst().orElseThrow(ApiFailure::missing);
    }

    private void requireActive(Object active) {
        if (!Boolean.TRUE.equals(active))
            throw new ApiFailure(409,"CATEGORY_INACTIVE","Escolha uma categoria ativa.");
    }

    private static void validate(String name, String price, String categoryId) {
        text(name,"name",150);
        if (price!=null) decimal(price,false);
        uuid(categoryId,"categoryId");
    }

    protected void validateCreate(Create input) {
        if ("PIZZA".equals(input.type)!=(input.price==null)) throw ApiFailure.invalid("price");
        validate(input.name,input.price,input.categoryId); }
    protected void validateUpdate(Update input) { validate(input.name,input.price,input.categoryId); }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        UUID category=UUID.fromString(input.categoryId);
        requireActive(lock(tenant,category).get("active"));
        commands.jdbc().update("""
                insert into product (tenant_id,id,category_id,name,type,destination) values (?,?,?,?,?,?)
                """,tenant,id,category,input.name,input.type==null?"SIMPLE":input.type,input.destination);
        if (input.price==null) return;
        commands.jdbc().update("insert into product_variant (tenant_id,id,product_id,price) values (?,?,?,?)",
                tenant,UUID.randomUUID(),id,new BigDecimal(input.price));
    }

    protected void references(UUID tenant, Update input, Map<String,Object> row, Boolean active) {
        if (input!=null && "PIZZA".equals(row.get("type"))!=(input.price==null)) throw ApiFailure.invalid("price");
        UUID category=input==null ? (UUID)row.get("categoryId") : UUID.fromString(input.categoryId);
        var target=lock(tenant,category);
        if (category.equals(row.get("categoryId"))) {
            row.put("categoryName",target.get("name"));
            row.put("categoryActive",target.get("active"));
            if (!(boolean)target.get("active")) row.put("available",false);
        } else {
            StoreCommands.check((long)row.get("version"),input.version);
            requireActive(target.get("active"));
        }
    }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        if (active) requireActive(current.get("categoryActive"));
        super.transition(tenant,id,active,current);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name")) && Objects.equals(input.price,row.get("price"))
                && input.destination.equals(row.get("destination")) && input.categoryId.equalsIgnoreCase(row.get("categoryId").toString());
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> row) {
        commands.jdbc().update("""
                update product set name=?,category_id=?,destination=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.name,UUID.fromString(input.categoryId),input.destination,tenant,id);
        if (!Objects.equals(input.price,row.get("price")))
            commands.jdbc().update("""
                    update product_variant set price=?,version=version+1,updated_at=clock_timestamp()
                    where tenant_id=? and product_id=?
                    """,new BigDecimal(input.price),tenant,id);
    }
}
