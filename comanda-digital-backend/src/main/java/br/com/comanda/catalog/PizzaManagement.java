package br.com.comanda.catalog;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.*;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.*;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/products/{product}/{resource:sizes|flavors|options}")
class PizzaManagement {
    private final StoreCommands commands;
    private final NamedParameterJdbcTemplate db;
    PizzaManagement(StoreCommands commands,NamedParameterJdbcTemplate db) {
        this.commands=commands;
        this.db=db;
    }

    enum Root {
        SIZE("pizza_size",",max_flavors as \"maxFlavors\""),
        FLAVOR("pizza_flavor",""), OPTION("addon_option",",kind");
        final String table,extra,key,grid;
        Root(String table,String extra) {
            this.table=table;
            this.extra=extra;
            key=name().toLowerCase(Locale.ROOT);
            grid="pizza_"+key+"_price";
        }
    }
    record Cell(String sizeId,String price,Boolean unavailable) {}
    record Input(String name,Integer maxFlavors,String kind,List<Cell> prices,Long version) {
        Map<UUID,String> validate(Root root,boolean create) {
            if (name==null || create!=(version==null) || !create && (version<0 || version>9007199254740991L))
                throw ApiFailure.invalid("request");
            text(name,"name",150);
            if ((root==Root.SIZE)!=(maxFlavors!=null) || maxFlavors!=null && (maxFlavors<1 || maxFlavors>4))
                throw ApiFailure.invalid("maxFlavors");
            if ((root==Root.OPTION && create)!=(kind!=null) || kind!=null && !kind.matches("CRUST|ADDON"))
                throw ApiFailure.invalid("kind");
            var changes=new TreeMap<UUID,String>(Comparator.comparing(UUID::toString));
            if ((root==Root.SIZE)!=(prices==null) || prices!=null && prices.size()>100) throw ApiFailure.invalid("prices");
            if (prices!=null) for (var cell:prices) {
                if (cell.sizeId==null || (cell.price==null)==(cell.unavailable==null)
                        || cell.unavailable!=null && (create || !cell.unavailable)) throw ApiFailure.invalid("prices");
                UUID size=uuid(cell.sizeId,"sizeId");
                if (changes.containsKey(size)) throw ApiFailure.invalid("prices");
                if (cell.price!=null && !(root==Root.OPTION && cell.price.equals("0.00"))) decimal(cell.price,false);
                changes.put(size,cell.price);
            }
            return changes;
        }
    }

    record Scope(Root root,UUID tenant,UUID product) {
        Map<String,Object> params() { return new HashMap<>(Map.of("tenant",tenant,"product",product)); }
    }
    private static Scope scope(Account actor,Map<String,String> path) {
        UUID product=uuid(path.get("product"));
        return new Scope(Root.valueOf(path.get("resource").replaceFirst("s$","").toUpperCase(Locale.ROOT)),actor.tenantId(),product);
    }

    private void requireParent(Scope scope,boolean lock) {
        if (db.queryForList("select id from product where tenant_id=:tenant and id=:product and type='PIZZA'"+
                (lock?" for update":""),scope.params()).isEmpty()) throw ApiFailure.missing();
    }
    private static final String WHERE=" where tenant_id=:tenant and product_id=:product";
    private String select(Root root) {
        return """
                select id,name,active,version,product_id as "productId",created_at as "createdAt",updated_at as "updatedAt"
                """+root.extra+" from "+root.table+WHERE;
    }
    record Price(UUID sizeId,String price) {}
    private void prices(Scope s,List<Map<String,Object>> rows) {
        if (s.root==Root.SIZE || rows.isEmpty()) return;
        var byId=new HashMap<UUID,List<Price>>();
        for (var row:rows) {
            var list=new ArrayList<Price>();
            byId.put((UUID)row.get("id"),list);
            row.put("prices",list);
        }
        var params=s.params();
        params.put("ids",byId.keySet());
        String key=s.root.key+"_id";
        for (var row:db.queryForList("select "+key+",pizza_size_id,cast(price as text) as price from "+s.root.grid+
                WHERE+" and active and "+key+" in (:ids) order by pizza_size_id",params))
            byId.get(row.get(key)).add(new Price((UUID)row.get("pizza_size_id"),(String)row.get("price")));
    }
    private Map<String,Object> one(Scope s,UUID id,boolean lock) {
        var params=s.params();
        params.put("id",id);
        var rows=new Listing(db,params,0,1).rows(select(s.root)+" and id=:id"+(lock?" for update":""));
        if (rows.isEmpty()) throw ApiFailure.missing();
        prices(s,rows);
        return rows.getFirst();
    }

    @GetMapping
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object list(@AuthenticationPrincipal Account actor,@PathVariable Map<String,String> path,
                       @RequestParam MultiValueMap<String,String> query) {
        var page=Listing.parse(db,actor.tenantId(),query,"active");
        var s=scope(actor,path);
        requireParent(s,false);
        page.params().put("product",s.product);
        String filter=page.filter("active","true|false","cast(active as text)");
        var rows=page.rows(select(s.root)+filter+" order by name,id limit :size offset :offset");
        prices(s,rows);
        return page.page(rows,db.queryForObject("select count(*) from "+s.root.table+WHERE+filter,page.params(),Long.class));
    }
    @GetMapping("/{id}")
    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object detail(@AuthenticationPrincipal Account actor,@PathVariable Map<String,String> path,
                         @RequestParam Map<String,String> query) {
        noQuery(query);
        var s=scope(actor,path);
        UUID id=uuid(path.get("id"));
        requireParent(s,false);
        return one(s,id,false);
    }

    @PostMapping(consumes="application/json")
    @ResponseStatus(HttpStatus.CREATED)
    Object create(@AuthenticationPrincipal Account actor,@PathVariable Map<String,String> path,
                  @RequestParam Map<String,String> query,@RequestBody Input input) {
        noQuery(query);
        return save(actor,path,input,null);
    }
    @PutMapping(value="/{id}",consumes="application/json")
    Object edit(@AuthenticationPrincipal Account actor,@PathVariable Map<String,String> path,
                @RequestParam Map<String,String> query,@RequestBody Input input) {
        noQuery(query);
        return save(actor,path,input,null);
    }
    @PatchMapping(value="/{id}/status",consumes="application/json")
    Object status(@AuthenticationPrincipal Account actor,@PathVariable Map<String,String> path,
                  @RequestParam Map<String,String> query,@RequestBody @Valid StoreCollection.Status status) {
        noQuery(query);
        return save(actor,path,null,status);
    }

    private Object save(Account actor,Map<String,String> path,Input input,StoreCollection.Status status) {
        boolean create=!path.containsKey("id");
        UUID id=create?UUID.randomUUID():uuid(path.get("id"));
        var s=scope(actor,path);
        Root root=s.root;
        var cells=input==null?new HashMap<UUID,String>():input.validate(root,create);
        return commands.write(actor,null,()->{
            requireParent(s,true);
            var p=s.params();
            p.put("id",id);
            if (!cells.isEmpty()) {
                p.put("sizes",cells.keySet());
                if (db.queryForList("select id from pizza_size"+WHERE+" and id in (:sizes) order by id for share",p)
                        .size()!=cells.size()) throw ApiFailure.missing();
            }
            Map<String,Object> before=create?Map.of():one(s,id,true);
            if (!create) StoreCommands.check((Long)before.get("version"),status==null?input.version:status.version());
            var old=new HashMap<UUID,String>();
            if (before.get("prices") instanceof List<?> prices)
                for (var value:prices) { var price=(Price)value; old.put(price.sizeId,price.price); }
            cells.entrySet().removeIf(e->Objects.equals(old.get(e.getKey()),e.getValue()));
            String action;
            String update="update "+root.table+" set version=version+1,updated_at=clock_timestamp(),";
            if (status!=null) {
                if (status.active().equals(before.get("active")))
                    throw new ApiFailure(409,"INVALID_TRANSITION","Cadastro já está nessa situação.");
                p.put("active",status.active());
                db.update(update+"active=:active"+WHERE+" and id=:id",p);
                action=status.active()?"ACTIVATED":"DEACTIVATED";
            } else {
                p.put("name",input.name);
                p.put("max",input.maxFlavors);
                p.put("kind",input.kind);
                if (create) {
                    String extra=switch(root) { case SIZE -> ",max_flavors"; case OPTION -> ",kind"; default -> ""; };
                    String value=switch(root) { case SIZE -> ",:max"; case OPTION -> ",:kind"; default -> ""; };
                    db.update("insert into "+root.table+"(tenant_id,product_id,id,name"+extra+
                            ") values (:tenant,:product,:id,:name"+value+")",p);
                    action="CREATED";
                } else {
                    if (cells.isEmpty() && input.name.equals(before.get("name")) &&
                            Objects.equals(input.maxFlavors,before.get("maxFlavors"))) return before;
                    db.update(update+"name=:name"+(root==Root.SIZE?",max_flavors=:max":"")+WHERE+" and id=:id",p);
                    action="UPDATED";
                }
            }
            var diff=new LinkedHashMap<String,Object>();
            if (!cells.isEmpty()) apply(s,id,cells,old,diff);
            var after=one(s,id,false);
            for (String field:List.of("productId","name","kind","maxFlavors","version","active"))
                if (!Objects.equals(before.get(field),after.get(field)))
                    diff.put(field,create?after.get(field):Map.of("before",before.get(field),"after",after.get(field)));
            String type=root.table.toUpperCase(Locale.ROOT);
            commands.audit().record(new Audit.Command(actor.id(),actor.role(),UUID.randomUUID()),s.tenant,type,id,type+"_"+action,diff);
            return after;
        });
    }
    record Change(UUID sizeId,String before,String after) {}
    private void apply(Scope s,UUID id,Map<UUID,String> cells,Map<UUID,String> old,Map<String,Object> diff) {
        var changes=new ArrayList<Change>();
        var rows=new ArrayList<Object[]>();
        cells.forEach((size,value)->{
            changes.add(new Change(size,old.get(size),value));
            rows.add(new Object[]{s.tenant,s.product,id,size,new BigDecimal(value==null?old.get(size):value),value!=null});
        });
        diff.put("prices",changes);
        String key=s.root.key+"_id";
        commands.jdbc().batchUpdate("insert into "+s.root.grid+"(tenant_id,product_id,"+key+
                ",pizza_size_id,price,active) values (?,?,?,?,?,?) on conflict (tenant_id,"+key+
                ",pizza_size_id) do update set active=excluded.active,price=excluded.price",rows);
    }
}
