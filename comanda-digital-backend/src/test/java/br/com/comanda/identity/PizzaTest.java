package br.com.comanda.identity;

import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.dao.DataAccessException;
import static org.junit.jupiter.api.Assertions.*;

class PizzaTest extends OrderingFixture {
    String pizza,root,size,first,second,crust,extra,menu;
    Object price(String price) { return Map.of("sizeId",size,"price",price); }
    Object flavor(String name,Object... prices) { return Map.of("name",name,"prices",List.of(prices)); }
    @BeforeEach void catalog() throws Exception {
        pizza=add(PRODUCT,Map.of("categoryId",cat,"type","PIZZA","destination","KITCHEN","name","Pizza"));
        root=PRODUCT+"/"+pizza;
        size=add(root+"/sizes",Map.of("name","Grande","maxFlavors",4));
        first=add(root+"/flavors",flavor("Calabresa",price("50.00")));
        second=add(root+"/flavors",flavor("Portuguesa",price("60.00")));
        crust=add(root+"/options",Map.of("name","Catupiry","kind","CRUST","prices",List.of(price("8.00"))));
        extra=add(root+"/options",Map.of("name","Bacon","kind","ADDON","prices",List.of(price("4.00"))));
        menu="/orders/pizzas?ids="+pizza;
    }
    Object mixed(String rule,String unit) {
        var choice=Map.of("sizeId",size,"flavorIds",List.of(first,second),"crustId",crust,
                "addonIds",List.of(extra),"expectedPricingRule",rule);
        return Map.of("version",0,"items",List.of(line(coffee,"6.00",2),
                Map.of("productId",pizza,"quantity",2,"pizza",choice,"expectedUnitPrice",unit,"notes","Sem cebola")));
    }
    @Test void populatedV6() throws Exception {
        var order=open(true);
        send(waiter,order+"/batches",mixed("HIGHEST_PRICE","72.00"),201);
        org.flywaydb.core.Flyway.configure().dataSource(dataSource).schemas("pizza6").target("6").load().migrate();
        sql.update("insert into pizza6.tenant select * from public.tenant where id=?",a);
        for(String name:List.of("tenant_settings","user_account","dining_table","category","product","product_variant",
                "pizza_size","pizza_flavor","pizza_flavor_price","addon_option","pizza_option_price","customer_order",
                "order_batch","order_item","order_item_flavor","order_item_addon","cash_register_shift","idempotency_record"))
            if (name.equals("customer_order")) {
                sql.update("""
                        insert into pizza6.customer_order(id,tenant_id,number,service_type,table_id,customer_label,status,
                            version,opened_by,opened_at,closed_by,closed_at,cancellation_reason,service_fee_applied,
                            service_fee_percentage_snapshot,service_fee_amount_snapshot)
                        select id,tenant_id,number,service_type,table_id,customer_label,status,version,opened_by,opened_at,
                            closed_by,closed_at,cancellation_reason,service_fee_applied,service_fee_percentage_snapshot,
                            service_fee_amount_snapshot from public.customer_order where tenant_id=?
                        """,a);
            } else sql.update("insert into pizza6."+name+" select * from public."+name+" where tenant_id=?",a);
        String snapshot="""
                select (select jsonb_agg(to_jsonb(i) order by id) from pizza6.order_item i) lines,
                (select jsonb_agg(to_jsonb(r) order by id) from pizza6.idempotency_record r) replay,
                (select sum(unit_price_snapshot*quantity) from pizza6.order_item) subtotal,
                (select count(*) from pizza6.cash_register_shift) shifts
                """;
        var before=sql.queryForMap(snapshot);
        var migration=org.flywaydb.core.Flyway.configure().dataSource(dataSource).schemas("pizza6").load();
        assertEquals(2,migration.migrate().migrationsExecuted);
        migration.validate();
        assertEquals(before,sql.queryForMap(snapshot));
        assertEquals("156.00",before.get("subtotal").toString());
    }

    @Test void transferVersusPizza() throws Exception {
        String order=open(true),to=add(TABLE,Map.of("label","12","capacity",4));
        queue("customer_order",id(order),
                ()->send(waiter,order+"/transfers",Map.of("version",0,"fromTableId",table,"toTableId",to,
                        "expectedFromLabel","01","expectedToLabel","12"),201),
                ()->send(manager,order+"/batches",mixed("HIGHEST_PRICE","72.00"),409));
        assertEquals(0,count("order_batch"));
    }

    @Test void cancellationComposition() throws Exception {
        var order=open(false);
        send(waiter,order+"/batches",mixed("HIGHEST_PRICE","72.00"),201);
        var item=read("/kitchen/items?destination=KITCHEN").get("items").get(0);
        var itemId=item.get("itemId").asString();
        var result=send(waiter,ROOT+"/items/"+itemId+"/cancellations",Map.of("orderId",id(order),
                "orderVersion",1,"itemVersion",0,"quantity",1,"deliveredException",false,"reason","Duplicado"),201);
        var row=read("/cancellations").get("items").get(0);
        assertEquals(item.get("pizza"),row.get("pizza"));
        assertEquals("Sem cebola",row.get("notes").asString());
        assertFalse(row.toString().toLowerCase().contains("price"));
        send(manager,"/cancellations/"+result.get("request").get("requestId").asString()+"/decision",
                Map.of("orderId",id(order),"itemId",itemId,"orderVersion",2,"itemVersion",1,"version",0,"decision","APPROVE"),200);
        assertEquals("84.00",read(order).get("subtotal").asString());
    }

    record OldLine(UUID productId,Integer quantity,String expectedUnitPrice,String notes) {}
    record OldBatch(Long version,List<OldLine> items) {}
    record OldPayload(String operation,UUID target,Object body) {}

    @Test void legacyReplay() throws Exception {
        var order=open(false);
        var target=id(order);
        for (String note:Arrays.asList(null,"Sem açúcar")) {
            var key=UUID.randomUUID();
            var old=new OldPayload("SEND_BATCH",target,new OldBatch(0L,List.of(new OldLine(UUID.fromString(coffee),1,"6.00",note))));
            var hash=java.security.MessageDigest.getInstance("SHA-256").digest(json.writeValueAsBytes(old));
            var response=Map.of("orderId",target.toString(),"subtotal","6.00","version",1);
            sql.update("""
                    insert into idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash,response_status,response_body)
                    values(gen_random_uuid(),?,?,'SEND_BATCH',?,?,201,?::jsonb)
                    """,a,waiterId,key,hash,json.writeValueAsString(response));
            var item=new HashMap<String,Object>(Map.of("productId",coffee,"quantity",1,"expectedUnitPrice","6.00"));
            if (note!=null) item.put("notes",note);
            assertEquals(json.readTree(json.writeValueAsString(response)),send(waiter,order+"/batches",
                    Map.of("version",0,"items",List.of(item)),201,key));
        }
        assertEquals(0,count("order_batch"));
    }

    @Test void mixedAndFrozen() throws Exception {
        var order=open(true);
        var body=mixed("HIGHEST_PRICE","72.00");
        var key=UUID.randomUUID();
        var result=send(waiter,order+"/batches",body,201,key);
        assertEquals("156.00",result.get("subtotal").asString());
        call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200);
        assertEquals(result,send(waiter,order+"/batches",body,201,key));
        assertEquals("IDEMPOTENCY_CONFLICT",code(send(waiter,order+"/batches",mixed("AVERAGE_PRICE","67.00"),409,key)));
        var next=open(false);
        assertEquals("PRICE_CHANGED",code(send(waiter,next+"/batches",body,409)));
        assertEquals("146.00",send(waiter,next+"/batches",mixed("AVERAGE_PRICE","67.00"),201).get("subtotal").asString());
        call("PATCH",root+"/flavors/"+first+"/status",manager,state(false,0),200);
        var detail=read(order).toString();
        assertTrue(detail.contains("Calabresa")&&detail.contains("144.00")&&detail.contains("HIGHEST_PRICE"));
        var cards=call("GET","/kitchen/items",kitchen,null,200).toString();
        assertTrue(cards.contains("Bacon")&&!cards.toLowerCase().contains("price")&&!cards.contains("pricingRule"));
        var item=result.get("itemIds").get(1).asString();
        send(kitchen,advance(item),stage(0),200);
        send(kitchen,advance(item),stage(1),200);
        assertTrue(read("/orders/ready-items").toString().contains("Calabresa"));
        send(waiter,"/orders/items/"+item+"/deliver",rev(2),200);
        for (String statement:List.of("update order_item set flavor_count=1","update order_item set size_name_snapshot='A'",
                "delete from order_item_flavor","update order_item_addon set position=2","truncate order_item_addon",
                "update product set type='SIMPLE' where id='"+pizza+"'"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
    }
    @Test void partialAndIsolation() throws Exception {
        assertEquals(2,read(menu).get("items").get(0).get("flavors").size());
        assertEquals(0,call("GET",menu,other,null,200).get("items").size());
        call("GET",menu+"&size=1",waiter,null,400);
        call("GET","/orders/pizzas",waiter,null,400);
        call("GET",menu,cashier,null,403);
        call("GET",root+"/options",waiter,null,403);
        call("GET",root+"/options",other,null,404);
        String path=root+"/flavors/"+first;
        var edit=new HashMap<String,Object>(Map.of("name","Calabresa","version",0));
        edit.put("prices",List.of(Map.of("sizeId",UUID.randomUUID(),"unavailable",true)));
        call("PUT",path,owner,edit,404);
        edit.put("prices",List.of(Map.of("sizeId",size,"unavailable",true)));
        call("PUT",path,owner,edit,200);
        edit.put("version",1);
        int events=count("audit_event");
        assertEquals(1,call("PUT",path,manager,edit,200).get("version").asInt());
        assertEquals(events,count("audit_event"));
        edit.put("prices",List.of(price("50.00")));
        assertEquals(2,call("PUT",path,manager,edit,200).get("version").asInt());
        assertEquals(events+1,count("audit_event"));
        call("PUT",path,owner,edit,409);
        call("POST",root+"/flavors",owner,flavor("calabresa"),409);
        call("POST",root+"/flavors",owner,flavor("Zero",price("0.00")),400);
        call("POST",root+"/options",owner,Map.of("kind","ADDON","name","Molho","prices",List.of(price("0.00"))),201);
        var order=open(false);
        var text=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00"));
        for (String id:List.of(first,extra)) send(waiter,order+"/batches",text.replace(id,"1-2-3-4-5"),400);
        send(waiter,order+"/batches",text.replace(first,second),400);
        send(waiter,order+"/batches",text.replace(extra,crust),400);
        send(waiter,order+"/batches",text.replace(first,UUID.randomUUID().toString()),404);
        assertEquals(0,count("order_batch"));
    }
    @Test void rollbackAfterChildrenAndParallelReplay() throws Exception {
        String path=open(false)+"/batches";
        var body=mixed("HIGHEST_PRICE","72.00");
        UUID key=UUID.randomUUID();
        int audit=count("audit_event"),records=count("idempotency_record");
        for (String target:List.of("audit_event","idempotency_record")) {
            String condition=target.equals("audit_event")?"action<>'BATCH_SENT'":"response_status is null";
            sql.execute("alter table "+target+" add constraint reject_pizza check ("+condition+") not valid");
            try { send(waiter,path,body,503,key); }
            finally { sql.execute("alter table "+target+" drop constraint reject_pizza"); }
            for (String table:List.of("order_batch","order_item","order_item_flavor","order_item_addon")) assertEquals(0,count(table));
            assertEquals(records,count("idempotency_record"));
            assertEquals(audit,count("audit_event"));
        }
        queue("product",UUID.fromString(pizza),()->send(waiter,path,body,201,key),()->send(waiter,path,body,201,key));
        assertEquals(1,count("order_batch"));
        assertEquals(2,count("order_item_flavor"));
        assertEquals(audit+1,count("audit_event"));
        var raw=json.writeValueAsString(body);
        for (String value:List.of(first,second,size,crust,extra,"Sem cebola","72.00","HIGHEST_PRICE"))
            assertEquals("IDEMPOTENCY_CONFLICT",code(send(waiter,path,raw.replace(value,switch(value) {
                case "Sem cebola" -> "Sem sal";
                case "72.00" -> "73.00";
                case "HIGHEST_PRICE" -> "AVERAGE_PRICE";
                default -> UUID.randomUUID().toString();
            }),409,key)));
        send(waiter,path,raw.replace(first,"temp").replace(second,first).replace("temp",second),409,key);
        queue("user_account",waiterId,()->sql.update("update user_account set auth_version=auth_version+1 where id=?",waiterId),
                ()->send(waiter,path,body,401,key));
    }

    @Test void shapeAndGradeIntegrity() throws Exception {
        var product=Map.of("name","Massa","destination","BAR","categoryId",cat,"version",0);
        call("PUT",PRODUCT+"/"+coffee,manager,product,400);
        var withPrice=new HashMap<String,Object>(product);
        withPrice.put("price","1.00");
        call("PUT",root,owner,withPrice,400);
        assertFalse(call("PUT",root,owner,product,200).has("price"));
        for (int limit:List.of(0,5))
            call("POST",root+"/sizes",manager,Map.of("name","A","maxFlavors",limit),400);
        var sibling=add(PRODUCT,Map.of("name","Outra","categoryId",cat,"destination","KITCHEN","type","PIZZA"));
        var otherSize=add(PRODUCT+"/"+sibling+"/sizes",Map.of("name","Grande","maxFlavors",1));
        call("POST",root+"/flavors",owner,flavor("B",Map.of("sizeId",otherSize,"price","1.00")),404);
        call("POST",root+"/flavors",owner,"{\"name\":\"B\",\"prices\":[{\"price\":null}]}",400);
        call("POST",root+"/flavors",owner," ".repeat(16385)+"{}",413);
        for (String statement:List.of(
                "update pizza_size set tenant_id=null where id='"+size+"'",
                "update pizza_size set product_id='"+sibling+"' where id='"+size+"'",
                "update addon_option set kind='ADDON' where id='"+crust+"'",
                "update pizza_flavor_price set pizza_size_id='"+otherSize+"' where flavor_id='"+first+"'",
                "update pizza_flavor_price set price=0 where flavor_id='"+first+"'",
                "insert into product_variant(id,tenant_id,product_id,price) values(gen_random_uuid(),'"+a+"','"+pizza+"',1)"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
        var order=open(false);
        var raw=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00"));
        send(waiter,order+"/batches",raw.replace(size,otherSize),404);
        send(waiter,order+"/batches",raw.replace(pizza,coffee),400);
        send(waiter,order+"/batches",raw.replace(crust,"temp").replace(extra,crust).replace("temp",extra),400);
        assertEquals(0,count("order_batch"));
    }

    @Test void everySnapshotIsFrozen() throws Exception {
        send(waiter,open(false)+"/batches",mixed("HIGHEST_PRICE","72.00"),201);
        for (String assignment:List.of("item_type='SIMPLE'","pizza_size_id=null","size_name_snapshot='X'",
                "pricing_rule_snapshot='AVERAGE_PRICE'","base_price_snapshot=59,addons_price_snapshot=13",
                "flavor_count=3","option_count=3","product_name_snapshot='X'","notes=null","destination_snapshot='BAR'",
                "unit_price_snapshot=70,total_price_snapshot=140,addons_price_snapshot=10")) {
            assertThrows(DataAccessException.class,()->sql.update("update order_item set "+assignment+
                    " where tenant_id=? and item_type='PIZZA'",a));
        }
        for (String table:List.of("order_item_flavor","order_item_addon"))
            for (String statement:List.of("truncate "+table,"delete from "+table+" where false",
                    "update "+table+" set position=2 where false"))
                assertThrows(DataAccessException.class,()->sql.execute(statement));
    }

    @Test void sameUnitDifferentRuleAndMaximum() throws Exception {
        var path=open(false)+"/batches";
        var body=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00")).replace("\""+first+"\",","");
        call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200);
        assertEquals("PRICE_CHANGED",code(send(waiter,path,body,409)));
        send(waiter,path,body.replace("HIGHEST_PRICE","AVERAGE_PRICE"),201);
        var next=open(false)+"/batches";
        queue("product",UUID.fromString(pizza),()->call("PUT",root+"/sizes/"+size,manager,
                Map.of("name","Grande","maxFlavors",1,"version",0),200),
                ()->send(waiter,next,mixed("AVERAGE_PRICE","67.00"),409));
        assertEquals("PRODUCT_UNAVAILABLE",code(send(waiter,next,mixed("AVERAGE_PRICE","67.00"),409)));
    }

    private int reads() {
        return sql.queryForObject("""
                select sum(calls) from pg_stat_statements where query ilike 'select %'
                and query not like '%pg_stat_statements%'
                """,Integer.class);
    }

    @Test void dense() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        sql.update("""
                insert into product(tenant_id,id,category_id,name,type,destination)
                select ?,gen_random_uuid(),?,'Pizza '||n,'PIZZA','KITCHEN' from generate_series(1,50) n
                """,a,UUID.fromString(cat));
        for (String part:List.of("pizza_size","pizza_flavor","addon_option")) {
            boolean sizeRoot=part.equals("pizza_size"), option=part.equals("addon_option");
            sql.update("insert into "+part+"(tenant_id,id,product_id,name"+(sizeRoot?",max_flavors":option?",kind":"")+
                    ") select tenant_id,gen_random_uuid(),id,'Nome '||n"+(sizeRoot?",4":option?",case when n=1 then 'CRUST' else 'ADDON' end":"")+
                    " from product cross join generate_series(1,"+(sizeRoot?4:option?21:100)+") n where tenant_id=? and name like 'Pizza %'",a);
            if (!sizeRoot) {
                String key=option?"option":"flavor";
                sql.update("insert into pizza_"+key+"_price(tenant_id,product_id,"+key+"_id,pizza_size_id,price) "+
                        "select s.tenant_id,s.product_id,c.id,s.id,1 from pizza_size s join "+part+
                        " c using(tenant_id,product_id) where s.tenant_id=? and s.name like 'Nome %'",a);
            }
        }
        sql.execute("analyze pizza_size; analyze pizza_flavor_price; analyze pizza_option_price");
        var ids=sql.queryForList("select id from product where tenant_id=? and name like 'Pizza %'",String.class,a);
        var items=new ArrayList<Object>();
        int previous=0;
        for (int n:List.of(1,50)) {
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            var result=read("/orders/pizzas?ids="+String.join(",",ids.subList(0,n)));
            int calls=reads();
            assertEquals(5,calls);
            assertEquals(n,result.get("items").size());
            System.out.printf("CD006 grid n=%d reads=%d us=%d bytes=%d heap=%d%n",n,calls,(System.nanoTime()-start)/1000,
                    json.writeValueAsBytes(result).length,Runtime.getRuntime().totalMemory()-Runtime.getRuntime().freeMemory());
            items.clear();
            for (var product:result.get("items")) {
                var flavors=new ArrayList<String>();
                for (var flavor:product.get("flavors")) if (flavors.size()<4) flavors.add(flavor.get("flavorId").asString());
                var options=new ArrayList<String>();
                String crustId="";
                for (var option:product.get("options")) {
                    if (option.get("kind").asString().equals("CRUST")) crustId=option.get("optionId").asString();
                    else options.add(option.get("optionId").asString());
                }
                items.add(Map.of("productId",product.get("productId").asString(),"quantity",1,"expectedUnitPrice","22.00",
                        "notes","A".repeat(250),"pizza",Map.of("sizeId",product.get("sizes").get(0).get("sizeId").asString(),
                        "flavorIds",flavors,"addonIds",options,"crustId",crustId,"expectedPricingRule","HIGHEST_PRICE")));
            }
            var order=open(false);
            var body=Map.of("version",0,"items",items);
            sql.execute("select pg_stat_statements_reset()");
            start=System.nanoTime();
            var sent=send(waiter,order+"/batches",body,201);
            calls=reads();
            System.out.printf("CD006 batch n=%d reads=%d us=%d bytes=%d%n",n,calls,(System.nanoTime()-start)/1000,json.writeValueAsBytes(body).length);
            assertEquals(n*22+".00",sent.get("subtotal").asString());
            if (n==1) previous=calls;
            else assertEquals(previous,calls);
        }
        for (int n:List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            var page=read(PRODUCT+"/"+ids.getFirst()+"/flavors?size="+n);
            int calls=reads();
            assertEquals(n,page.get("items").size());
            assertEquals(5,calls);
            System.out.printf("CD006 management n=%d reads=%d%n",n,calls);
        }
        for (String query:List.of("select id from pizza_flavor where tenant_id=? and product_id=? order by name,id limit 100",
                "select pizza_size_id from pizza_flavor_price where tenant_id=? and product_id=? and active"))
            sql.queryForList("explain (analyze,buffers) "+query,String.class,a,UUID.fromString(ids.getFirst()))
                    .forEach(line->System.out.println("CD006 PLAN "+line));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings={"category","product","size","flavor","option","price","remove","max"})
    void bothWinners(String change) throws Exception {
        var path=switch(change) {
            case "category" -> CAT+"/"+cat;
            case "product" -> root;
            case "size","max" -> root+"/sizes/"+size;
            case "option" -> root+"/options/"+extra;
            default -> root+"/flavors/"+second;
        };
        boolean category=change.equals("category");
        String lock=category?"category":"product";
        UUID target=UUID.fromString(category?cat:pizza);
        var sale=mixed("HIGHEST_PRICE","72.00");
        String firstOrder=open(false), secondOrder=open(false);
        for (int pass=0;pass<2;pass++) {
            int version=pass*2;
            boolean saleFirst=pass==0;
            String order=saleFirst?firstOrder:secondOrder;
            java.util.concurrent.Callable<?> edit=()->changeCatalog(path,change,version,false);
            java.util.concurrent.Callable<?> send=()->send(waiter,order+"/batches",sale,saleFirst?201:409);
            queue(lock,target,saleFirst?send:edit,saleFirst?edit:send);
            assertEquals("156.00",read(firstOrder).get("subtotal").asString());
            assertEquals("0.00",read(secondOrder).get("subtotal").asString());
            assertEquals(1,count("order_batch"));
            changeCatalog(path,change,version+1,true);
        }
        if (change.equals("remove")) {
            changeCatalog(path,change,4,false);
            queue(lock,target,()->changeCatalog(path,change,5,true),()->send(waiter,secondOrder+"/batches",sale,201));
            assertEquals(2,count("order_batch"));
        }
    }

    private Object changeCatalog(String path,String change,int version,boolean restore) throws Exception {
        if (change.equals("max")) return call("PUT",path,manager,Map.of("name","Grande","maxFlavors",restore?4:1,"version",version),200);
        if (change.equals("price")||change.equals("remove")) {
            Object cell=!restore&&change.equals("remove")?Map.of("sizeId",size,"unavailable",true):price(restore?"60.00":"65.00");
            return call("PUT",path,manager,Map.of("name","Portuguesa","prices",List.of(cell),"version",version),200);
        }
        return call("PATCH",path+"/status",manager,state(restore,version),200);
    }

    @Test void managersAndAudit() throws Exception {
        for (String path:List.of(root,root+"/sizes/"+size,root+"/flavors/"+first,root+"/options/"+extra)) {
            var edit=new HashMap<String,Object>(Map.of("version",0,"name","Editado"));
            if (path.equals(root)) edit.putAll(Map.of("categoryId",cat,"destination","KITCHEN"));
            else if (path.contains("sizes")) edit.put("maxFlavors",2);
            else edit.put("prices",List.of(price("9.00")));
            int events=count("audit_event");
            queue("product",UUID.fromString(pizza),()->call("PUT",path,manager,edit,200),
                    ()->call("PATCH",path+"/status",owner,state(false,0),409));
            assertEquals(events+1,count("audit_event"));
            edit.put("version",1);
            call("PUT",path,manager,edit,200);
            call("PATCH",path+"/status",manager,state(true,1),409);
            assertEquals(events+1,count("audit_event"));
        }
    }

    @Test void validationBeforeParentVersionAndComponents() throws Exception {
        String foreignCategory=call("POST",CAT,other,Map.of("name","Outra loja"),201).get("id").asString();
        String foreign=call("POST",PRODUCT,other,Map.of("categoryId",foreignCategory,"type","PIZZA",
                "destination","KITCHEN","name","Outra pizza"),201).get("id").asString();
        for (String product:List.of(foreign,coffee)) {
            String path=PRODUCT+"/"+product+"/sizes";
            for (var body:List.of(Map.of("name","   ","maxFlavors",5),Map.of("name","Grande","maxFlavors",5)))
                assertEquals("VALIDATION_ERROR",code(call("POST",path,owner,body,400)));
        }
        String path=root+"/flavors/"+first;
        call("PATCH",path+"/status",owner,state(false,0),200);
        assertEquals("VALIDATION_ERROR",code(call("PUT",path,owner,Map.of("name","   ","version",0,"prices",List.of()),400)));
        var invalid=json.writeValueAsString(mixed("HIGHEST_PRICE","72.00")).replace(pizza,coffee).replace(size,UUID.randomUUID().toString());
        assertEquals("VALIDATION_ERROR",code(send(waiter,open(false)+"/batches",invalid,400)));
        assertEquals(0,count("order_batch"));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans={true,false})
    void newCellAgainstSale(boolean saleFirst) throws Exception {
        String small=add(root+"/sizes",Map.of("name","Pequena","maxFlavors",1));
        var cell=Map.of("sizeId",small,"price","35.00");
        var edit=Map.of("name","Calabresa","version",0,"prices",List.of(cell));
        var choice=Map.of("sizeId",small,"flavorIds",List.of(first),"addonIds",List.of(),"expectedPricingRule","HIGHEST_PRICE");
        var item=Map.of("productId",pizza,"quantity",1,"expectedUnitPrice","35.00","pizza",choice);
        var body=Map.of("version",0,"items",List.of(item));
        String order=open(false),path=root+"/flavors/"+first;
        UUID key=UUID.randomUUID();
        java.util.concurrent.Callable<?> insert=()->call("PUT",path,manager,edit,200);
        java.util.concurrent.Callable<?> sale=()->{
            var response=send(waiter,order+"/batches",body,saleFirst?409:201,key);
            if (saleFirst) assertEquals("PRODUCT_UNAVAILABLE",code(response));
            return response;
        };
        queue("product",UUID.fromString(pizza),saleFirst?sale:insert,saleFirst?insert:sale);
        assertEquals(saleFirst?0:1,count("order_batch"));
        assertEquals(2,read(path).get("prices").size());
        assertEquals("35.00",send(waiter,order+"/batches",body,201,key).get("subtotal").asString());
        assertEquals(1,count("order_item_flavor"));
        assertTrue(read(order).toString().contains("Pequena"));
    }

    @Test void ruleChangeBetweenSalesOnDifferentOrders() throws Exception {
        String before=open(false),after=open(false);
        var old=mixed("HIGHEST_PRICE","72.00");
        queue("tenant_settings",a,
                ()->send(waiter,before+"/batches",old,201),
                ()->call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200),
                ()->assertPriceChanged(after,old));
        assertEquals("0.00",read(after).get("subtotal").asString());
        send(waiter,after+"/batches",mixed("AVERAGE_PRICE","67.00"),201);
        var frozen=read(before);
        assertEquals("156.00",frozen.get("subtotal").asString());
        assertTrue(frozen.toString().contains("HIGHEST_PRICE"));
        var current=read(after);
        assertEquals("146.00",current.get("subtotal").asString());
        assertTrue(current.toString().contains("AVERAGE_PRICE"));
        assertEquals(2,count("order_batch"));
    }

    private String assertPriceChanged(String order,Object body) throws Exception {
        String error=code(send(waiter,order+"/batches",body,409));
        assertEquals("PRICE_CHANGED",error);
        return error;
    }

    @Test void writers() throws Exception {
        var order=open(false);
        queue("tenant_settings",a,()->call("PUT",SETTINGS,owner,settings("0.00","05:00",0),200),
                ()->send(waiter,order+"/batches",mixed("HIGHEST_PRICE","72.00"),409));
        queue("product",UUID.fromString(pizza),()->send(waiter,order+"/batches",mixed("AVERAGE_PRICE","67.00"),201),
                ()->call("PATCH",root+"/sizes/"+size+"/status",manager,state(false,0),200));
        assertEquals(0,read(menu).get("items").size());
        queue("product",UUID.fromString(pizza),()->call("PATCH",root+"/options/"+extra+"/status",manager,state(false,0),200),
                ()->call("PATCH",root+"/options/"+extra+"/status",owner,state(false,0),409));
    }
}
