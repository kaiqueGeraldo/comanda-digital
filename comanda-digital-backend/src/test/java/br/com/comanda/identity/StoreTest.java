package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpMethod;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

class StoreTest extends ApiFixture {
    @Autowired Tokens tokens;
    UUID a,b,ownerId,managerId;
    String owner,manager,other;
    final String password=UUID.randomUUID().toString();
    static final String TEAM="/store/team", TABLE="/store/tables", CAT="/store/categories",
            PRODUCT="/store/products", SETTINGS="/store/settings";
    static final List<String> ROOTS=List.of(TEAM,TABLE,CAT,PRODUCT);

    UUID store() {
        UUID id=UUID.randomUUID();
        sql.update("insert into tenant(id,name,display_name,slug,active,timezone) values (?,'A','Loja',?,true,'America/Manaus')",id,id.toString());
        sql.update("insert into tenant_settings(tenant_id) values (?)",id);
        return id;
    }

    UUID account(UUID tenant,String role) {
        UUID id=UUID.randomUUID();
        sql.update("""
                insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                values (?,?, 'Ana',?, 'unused',?,true,false)
                """,id,tenant,id+"@example.test",role);
        return id;
    }

    String token(UUID id) {
        return "Bearer "+tokens.issue(accounts.findById(id).orElseThrow()).token();
    }

    @BeforeEach void setup() {
        a=store();
        b=store();
        owner=token(ownerId=account(a,"OWNER"));
        manager=token(managerId=account(a,"MANAGER"));
        other=token(account(b,"OWNER"));
    }

    JsonNode call(String method,String path,String bearer,Object body,int expected) throws Exception {
        var req=request(HttpMethod.valueOf(method),path).header("X-Tenant-Id",b);
        if (bearer!=null) req.header("Authorization",bearer);
        if (body!=null) req.contentType("application/json").content(body instanceof String s?s:json.writeValueAsString(body));
        var result=mvc.perform(req).andReturn().getResponse();
        assertEquals(expected,result.getStatus(),method+" "+path);
        String text=result.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertFalse(text.contains(password)||text.contains("passwordHash")||text.contains("authVersion"));
        return json.readTree(text);
    }

    JsonNode read(String path) throws Exception { return call("GET",path,owner,null,200); }
    String add(String path,Object data) throws Exception {
        return call("POST",path,owner,data,201).get("id").asString();
    }
    Map<String,Object> state(boolean active,int version) { return Map.of("version",version,"active",active); }
    Map<String,Object> settings(String fee,String time,int version) {
        return Map.of("serviceFeePercentage",fee,"pizzaPricingRule",version==0?"AVERAGE_PRICE":"HIGHEST_PRICE",
                "businessDayStart",time,"allowWaiterCloseOrder",version==0,"version",version);
    }
    Map<String,Object> product(String category,String price) {
        return new HashMap<>(Map.of("categoryId",category,"name","Suco","destination","BAR","price",price));
    }
    Map<String,Object> member(String email,String role) {
        return new HashMap<>(Map.of("name","Ana","role",role,"email",email,"temporaryPassword",password));
    }

    @Test void settingsAndStrictTokens() throws Exception {
        assertEquals("05:00",read(SETTINGS).get("businessDayStart").asString());
        assertEquals(read(SETTINGS),call("GET",SETTINGS,manager,null,200));
        call("PUT",SETTINGS,manager,settings("0.00","00:00",0),403);
        for (var body:List.of(settings("0.00","00:00",0),settings("100.00","23:59",1))) {
            var result=call("PUT",SETTINGS,owner,body,200);
            assertEquals(body.get("businessDayStart"),result.get("businessDayStart").asString());
            assertEquals(body.get("serviceFeePercentage"),result.get("serviceFeePercentage").asString());
        }
        for (var body:List.of(settings("100.01","05:00",2),settings("1.00","24:00",2),settings("1.00","05:00:00",2)))
            call("PUT",SETTINGS,owner,body,400);
        String valid=json.writeValueAsString(settings("1.00","05:00",2));
        for (String bad:List.of(valid+" {}",valid.replace("{","{\"version\":2,"),valid.replace("{","{\"displayName\":\"X\","),
                valid.replace(":2",":2.0"),valid.replace(":2",":-1"),valid.replace("\"1.00\"","1.00"),
                valid.replace("\"HIGHEST_PRICE\"","1"),valid.replace("false","\"false\""),valid.replace("false","null")))
            call("PUT",SETTINGS,owner,bad,400);
        call("GET",TABLE+"?page=0&page=0",owner,null,400);
        assertEquals(0,sql.queryForObject("select version from tenant where id=?",Integer.class,a));
        sql.update("update tenant set display_name='Nova' where id=?",a);
        assertEquals("Nova",read(SETTINGS).get("displayName").asString());
    }

    @Test void teamPermissionsAuditAndRevocation(CapturedOutput logs) throws Exception {
        read(TEAM+"/"+ownerId);
        call("GET",TEAM+"/"+managerId,manager,null,403);
        for (UUID id:List.of(managerId,ownerId,account(a,"OWNER"))) {
            call("PATCH",TEAM+"/"+id+"/status",manager,state(false,9),403);
            if (!id.equals(managerId)) call("PATCH",TEAM+"/"+id+"/status",owner,state(false,0),403);
        }
        for (String role:List.of("ADMIN","OWNER","MANAGER"))
            call("POST",TEAM,manager,member("a@example.test",role),403);
        String address=UUID.randomUUID()+"@example.test";
        String id=add(TEAM,member(address,"MANAGER"));
        String next=UUID.randomUUID().toString();
        change(login(address,password,200),password,next,204);
        String one=login(address,next,200), two=login(address,next,200);
        for (String role:List.of("WAITER","KITCHEN","CASHIER")) {
            var created=call("POST",TEAM,one,member(UUID.randomUUID()+"@example.test",role),201);
            var edit=Map.of("name","Ana","email",created.get("email").asString(),"role","MANAGER","version",0);
            call("PUT",TEAM+"/"+created.get("id").asString(),one,edit,403);
        }
        assertEquals(3,call("GET",TEAM,manager,null,200).get("totalElements").asInt());
        String updated=UUID.randomUUID()+"@example.test";
        var edit=Map.of("name","Bia","email",updated,"role","WAITER","version",0);
        call("PUT",TEAM+"/"+id,owner,edit,200);
        refused(one);
        refused(two);
        var account=accounts.findByEmail(updated).orElseThrow();
        assertEquals(2,account.authVersion);
        var actions=sql.queryForList("select changes::text from audit_event where target_id=? order by action",String.class,account.id);
        assertEquals(2,actions.size());
        assertEquals(json.valueToTree(Map.of("role","MANAGER","active",true,"version",0)),json.readTree(actions.getFirst()));
        var changes=json.readTree(actions.getLast());
        assertEquals(4,changes.size());
        assertTrue(changes.get("nameChanged").asBoolean() && changes.get("emailChanged").asBoolean());
        assertFalse(actions.toString().contains(password)||logs.getAll().contains(password));
        one=login(updated,next,200);
        two=login(updated,next,200);
        call("PATCH",TEAM+"/"+id+"/status",manager,state(false,1),200);
        call("PATCH",TEAM+"/"+id+"/status",manager,state(true,2),200);
        refused(one);
        refused(two);
    }

    @Test void revokedManagerTakesPrecedenceOverMissingEarlierTarget() throws Exception {
        UUID missing=new UUID(0,0);
        assertTrue(missing.toString().compareTo(managerId.toString())<0);
        String path=TEAM+"/"+missing+"/status";
        call("PATCH",path,manager,state(false,0),404);
        queue("user_account",managerId,
                ()->call("PATCH",TEAM+"/"+managerId+"/status",owner,state(false,0),200),
                ()->{
                    var result=call("PATCH",path,manager,state(false,0),401);
                    assertEquals("INVALID_SESSION",result.get("code").asString());
                    return null;
                });
    }

    @Test void invalidInputPrecedesRevisionAndPolicy() throws Exception {
        String path=TABLE+"/"+add(TABLE,Map.of("label","A","capacity",2));
        call("PATCH",path+"/status",owner,state(false,0),200);
        var error=call("PUT",path,owner,Map.of("label","   ","capacity",3,"version",0),400);
        assertEquals("VALIDATION_ERROR",error.get("code").asString());
        assertTrue(error.get("fields").has("label"));
        var invalid=member("test@example.test","MANAGER");
        invalid.put("temporaryPassword","short");
        assertTrue(call("POST",TEAM,manager,invalid,400).get("fields").has("temporaryPassword"));
        invalid.put("temporaryPassword",password);
        invalid.put("name","   ");
        assertTrue(call("POST",TEAM,manager,invalid,400).get("fields").has("name"));
    }

    @Test void productValidationPrecedesLookup() throws Exception {
        var error=call("POST",PRODUCT,owner,product("invalido","1.00"),400);
        assertTrue(error.get("fields").has("categoryId"));
        assertTrue(call("GET",PRODUCT+"?categoryId=invalido",owner,null,400).get("fields").has("categoryId"));
        var invalid=product(UUID.randomUUID().toString(),"1.00");
        invalid.put("name","   ");
        assertTrue(call("POST",PRODUCT,owner,invalid,400).get("fields").has("name"));
        var edit=product(UUID.randomUUID().toString(),"0.001");
        edit.put("version",0);
        assertTrue(call("PUT",PRODUCT+"/"+UUID.randomUUID(),owner,edit,400).get("fields").has("price"));
    }

    @Test void malformedFiltersPrecedeCategoryLookupInEitherOrder() throws Exception {
        var foreign=call("POST",CAT,other,Map.of("name","B"),201);
        String filter="categoryId="+foreign.get("id").asString();
        call("GET",PRODUCT+"?"+filter,owner,null,404);
        for (String bad:List.of("extra=1","page=-1","size=0","active=1","page=1&page=2")) {
            call("GET",PRODUCT+"?"+filter+"&"+bad,owner,null,400);
            call("GET",PRODUCT+"?"+bad+"&"+filter,owner,null,400);
        }
    }

    @Test void managerCanChangeOperationalRoleButCannotReadOwner() throws Exception {
        call("GET",TEAM+"/"+ownerId,manager,null,403);
        UUID staff=account(a,"WAITER");
        var edit=Map.of("name","Ana","email",staff+"@example.test","role","CASHIER","version",0);
        call("PUT",TEAM+"/"+staff,manager,edit,200);
        assertEquals("CASHIER",call("GET",TEAM+"/"+staff,manager,null,200).get("role").asString());
    }

    @Test void emailOnlyChangeRevokesBothSessions() throws Exception {
        UUID staff=account(a,"WAITER");
        String one=token(staff), two=token(staff);
        call("GET","/auth/me",one,null,200);
        call("GET","/auth/me",two,null,200);
        String address=UUID.randomUUID()+"@example.test";
        var edit=Map.of("name","Ana","email",address,"role","WAITER","version",0);
        call("PUT",TEAM+"/"+staff,manager,edit,200);
        assertEquals(1,accounts.findByEmail(address).orElseThrow().authVersion);
        refused(one);
        refused(two);
    }

    @Test void catalogAndTables() throws Exception {
        var table=Map.of("label","A","capacity",2);
        String path=TABLE+"/"+add(TABLE,table);
        add(TABLE,Map.of("label","01","capacity",2));
        add(TABLE,Map.of("label","1","capacity",2));
        assertEquals("01",read(TABLE).get("items").get(0).get("label").asString());
        call("PATCH",path+"/status",manager,state(false,0),200);
        call("POST",TABLE,owner,Map.of("label","a","capacity",3),409);
        call("POST",TABLE,other,table,201);
        String cat=add(CAT,Map.of("name","Bebidas"));
        call("POST",CAT,owner,Map.of("name","bebidas"),409);
        for (String price:List.of("0.00","1.001","1000000000000.00","1,00","01.00"))
            call("POST",PRODUCT,owner,product(cat,price),400);
        String id=add(PRODUCT,product(cat,"0.01"));
        UUID key=UUID.fromString(id);
        var variant=sql.queryForObject("select id from product_variant where product_id=?",UUID.class,key);
        String revision="select version from product_variant where id=?";
        assertEquals(0L,sql.queryForObject(revision,Long.class,variant));
        String item=PRODUCT+"/"+id;
        var edit=product(cat,"999999999999.99");
        edit.put("version",0);
        call("PUT",item,manager,edit,200);
        assertEquals(variant,sql.queryForObject("select id from product_variant where product_id=?",UUID.class,key));
        assertEquals(1L,sql.queryForObject(revision,Long.class,variant));
        assertEquals("999999999999.99",read(PRODUCT+"?categoryId="+cat).get("items").get(0).get("price").asString());
        var version=read(item).get("version");
        call("PATCH",CAT+"/"+cat+"/status",owner,state(false,0),200);
        var unavailable=read(item);
        assertEquals(version,unavailable.get("version"));
        assertFalse(unavailable.get("available").asBoolean());
        assertTrue(read(item).get("active").asBoolean());
        call("POST",PRODUCT,owner,product(cat,"1.00"),409);
        call("PATCH",item+"/status",owner,state(false,1),200);
        assertEquals("STALE_VERSION",call("PATCH",item+"/status",owner,state(true,1),409).get("code").asString());
        assertEquals("CATEGORY_INACTIVE",call("PATCH",item+"/status",owner,state(true,2),409).get("code").asString());
        call("PATCH",CAT+"/"+cat+"/status",owner,state(true,1),200);
        assertFalse(read(item).get("available").asBoolean());
        call("PATCH",item+"/status",owner,state(true,2),200);
        assertTrue(read(item).get("available").asBoolean());
        for (String statement:List.of("update product_variant set tenant_id='"+b+"'","update product_variant set price=0",
                "update product set destination='X'","update product set type='PIZZA'","update category set tenant_id=null",
                "update dining_table set capacity=0","insert into product_variant(id,tenant_id,product_id,price) select gen_random_uuid(),tenant_id,product_id,1 from product_variant",
                "update product_variant set product_id=gen_random_uuid()"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
    }
    @Test void routeMatrixAndIsolation() throws Exception {
        var admin=accounts.findByEmail(email).orElseThrow();
        UUID pending=account(a,"OWNER");
        sql.update("update user_account set must_change_password=true where id=?",pending);
        sql.update("update user_account set must_change_password=false where id=?",admin.id);
        try {
            var denied=List.of(token(admin.id),token(account(a,"WAITER")),token(account(a,"KITCHEN")),token(account(a,"CASHIER")));
            Map<String,List<String>> routes=new LinkedHashMap<>();
            routes.put(SETTINGS,List.of("GET","PUT"));
            for (String root:ROOTS) {
                String path=root+"/"+UUID.randomUUID();
                routes.put(root,List.of("GET","POST"));
                routes.put(path,List.of("GET","PUT"));
                routes.put(path+"/status",List.of("PATCH"));
            }
            String forced=token(pending);
            for (var entry:routes.entrySet()) for (String method:entry.getValue()) {
                String path=entry.getKey();
                call(method,path,null,"{}",401);
                assertEquals("PASSWORD_CHANGE_REQUIRED",call(method,path,forced,"{}",403).get("code").asString());
                for (String bearer:denied) call(method,path,bearer,"{}",403);
            }
        } finally {
            sql.update("update user_account set must_change_password=? where id=?",admin.mustChangePassword,admin.id);
        }
        String second=token(account(b,"MANAGER"));
        for (boolean left:List.of(true,false)) {
            String local=left?owner:other;
            String foreign=left?other:owner;
            var users=List.of(local,left?manager:second);
            String cat=call("POST",CAT,foreign,Map.of("name","C"),201).get("id").asString();
            for (String actor:users) {
                call("GET",PRODUCT+"?categoryId="+cat,actor,null,404);
                call("POST",PRODUCT,actor,product(cat,"1.00"),404);
            }
            for (String root:ROOTS) {
                var input=new HashMap<String,Object>();
                switch (root) {
                    case TEAM -> input.putAll(Map.of("name","M","role","MANAGER","email","m@example.test"));
                    case TABLE -> input.putAll(Map.of("label","01","capacity",1));
                    case CAT -> input.put("name","C");
                    case PRODUCT -> input.putAll(product(cat,"1.00"));
                }
                String id=root.equals(TEAM)?account(left?b:a,"OWNER").toString():
                        root.equals(CAT)?cat:call("POST",root,foreign,input,201).get("id").asString();
                input.put("version",8);
                for (String actor:users) {
                    String path=root+"/"+id;
                    call("GET",path,actor,null,404);
                    call("PUT",path,actor,input,404);
                    call("PATCH",path+"/status",actor,state(false,8),404);
                    for (var item:call("GET",root,actor,null,200).get("items")) assertNotEquals(id,item.get("id").asString());
                }
            }
        }
    }

    void waiting(int count) {
        long deadline=System.nanoTime()+TimeUnit.SECONDS.toNanos(12);
        while (sql.queryForObject("""
                select count(*) from pg_stat_activity where datname=current_database()
                and wait_event_type='Lock' and cardinality(pg_blocking_pids(pid))>0
                """,Integer.class)<count) {
            if (System.nanoTime()>deadline) fail("Fila de locks não observada");
        }
    }

    void queue(String table, UUID id, Callable<?> first, Callable<?> second) throws Exception {
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var connection=dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try (var statement=connection.prepareStatement("select 1 from "+table+" where "+
                    (table.equals("tenant_settings")?"tenant_id":"id")+"=? for update")) {
                statement.setObject(1,id);
                assertTrue(statement.executeQuery().next());
                long start=System.nanoTime();
                var one=pool.submit(first);
                waiting(1);
                var two=pool.submit(second);
                waiting(2);
                long release=System.nanoTime();
                connection.rollback();
                one.get(10,TimeUnit.SECONDS);
                two.get(10,TimeUnit.SECONDS);
                System.out.printf("CD003 %s queue_ms=%d finish_ms=%d%n",table,(release-start)/1000000,(System.nanoTime()-release)/1000000);
            }
        }
    }

    @Test @Timeout(60) void optimisticRaces() throws Exception {
        String cat=add(CAT,Map.of("name","C"));
        UUID staff=account(a,"WAITER");
        for (String root:List.of(TABLE,TEAM,PRODUCT,CAT,SETTINGS)) {
            String table=switch(root) {
                case TABLE -> "dining_table";
                case TEAM -> "user_account";
                case CAT -> "category";
                case PRODUCT -> "product";
                default -> "tenant_settings";
            };
            UUID id=switch(root) {
                case TABLE -> UUID.fromString(add(TABLE,Map.of("label","A","capacity",1)));
                case TEAM -> staff;
                case CAT -> UUID.fromString(cat);
                case PRODUCT -> UUID.fromString(add(PRODUCT,product(cat,"1.00")));
                default -> a;
            };
            var edit=new HashMap<String,Object>();
            switch(root) {
                case TEAM -> edit.putAll(Map.of("email",staff+"@example.test","role","WAITER","name","Bia"));
                case TABLE -> edit.putAll(Map.of("label","B","capacity",2));
                case CAT -> edit.put("name","D");
                case PRODUCT -> edit.putAll(product(cat,"2.00"));
                default -> edit.putAll(settings("0.00","00:00",0));
            }
            edit.put("version",0);
            boolean settings=root.equals(SETTINGS);
            String path=settings?root:root+"/"+id;
            String count="select count(*) from audit_event where target_id=?";
            int before=sql.queryForObject(count,Integer.class,id);
            queue(table,id,()->call("PUT",path,owner,edit,200),()->{
                var response=settings?call("PUT",path,owner,settings("1.00","01:00",0),409):
                        call("PATCH",path+"/status",manager,state(false,0),409);
                assertEquals("STALE_VERSION",response.get("code").asString());
                return null;
            });
            call("PUT",path,owner,edit,409);
            edit.put("version",1);
            assertEquals(1,call("PUT",path,owner,edit,200).get("version").asInt());
            if (!settings) assertEquals("INVALID_TRANSITION",call("PATCH",path+"/status",owner,state(true,1),409).get("code").asString());
            assertEquals(before+1,sql.queryForObject(count,Integer.class,id));
        }
    }

    @Test void categoryAndActorRaces() throws Exception {
        for (boolean first:List.of(true,false)) {
            String cat=add(CAT,Map.of("name","C"+first));
            Callable<?> create=()->call("POST",PRODUCT,manager,product(cat,"1.00"),first?201:409);
            Callable<?> deactivate=()->call("PATCH",CAT+"/"+cat+"/status",owner,state(false,0),200);
            queue("category",UUID.fromString(cat),first?create:deactivate,first?deactivate:create);
            var items=read(PRODUCT+"?categoryId="+cat).get("items");
            assertEquals(first?1:0,items.size());
            if (first) assertFalse(items.get(0).get("available").asBoolean());
        }
        UUID staff=account(a,"WAITER");
        queue("user_account",staff,()->call("PUT",TEAM+"/"+staff,owner,
                Map.of("name","Ana","email",staff+"@example.test","role","MANAGER","version",0),200),
                ()->call("PATCH",TEAM+"/"+staff+"/status",manager,state(false,0),403));
        queue("user_account",managerId,()->call("PATCH",TEAM+"/"+managerId+"/status",owner,state(false,0),200),
                ()->call("POST",TABLE,manager,Map.of("label","A","capacity",1),401));
        assertEquals(0,read(TABLE).get("totalElements").asInt());
    }

    @Test void rollbackAndEmailRace() throws Exception {
        String address=UUID.randomUUID()+"@example.test";
        try (var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            var gate=new CyclicBarrier(2);
            var attempts=List.of(owner,other).stream().map(bearer->pool.submit(()->{
                gate.await();
                return mvc.perform(post(TEAM).header("Authorization",bearer).contentType("application/json")
                        .content(json.writeValueAsString(member(bearer.equals(owner)?address:" "+address.toUpperCase(Locale.ROOT)+" ","WAITER"))))
                        .andReturn().getResponse().getStatus();
            })).toList();
            assertEquals(Set.of(201,409),Set.of(attempts.getFirst().get(),attempts.getLast().get()));
        }
        String cat=add(CAT,Map.of("name","A"));
        String id=add(PRODUCT,product(cat,"1.00"));
        sql.execute("alter table audit_event add constraint fail_event check (tenant_id<>'"+a+"') not valid");
        try {
            call("PATCH",TEAM+"/"+managerId+"/status",owner,state(false,0),503);
            var edit=product(cat,"2.00");
            edit.put("version",0);
            call("PUT",PRODUCT+"/"+id,owner,edit,503);
            var create=product(cat,"2.00");
            create.put("name","Novo");
            call("POST",PRODUCT,owner,create,503);
        } finally { sql.execute("alter table audit_event drop constraint fail_event"); }
        assertEquals(1,sql.queryForObject("select count(*) from product where tenant_id=?",Integer.class,a));
        assertEquals("1.00",read(PRODUCT+"/"+id).get("price").asString());
        call("GET",SETTINGS,manager,null,200);
    }

    @Test @Timeout(90) void plansAndProgress() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        String cat=add(CAT,Map.of("name","C"));
        sql.update("""
                insert into product(id,tenant_id,category_id,name,type,destination)
                select gen_random_uuid(),?,?,'P'||i,'SIMPLE','BAR' from generate_series(1,10000) i
                """,a,UUID.fromString(cat));
        sql.update("""
                insert into product_variant(id,tenant_id,product_id,price)
                select gen_random_uuid(),tenant_id,id,1 from product where tenant_id=?
                """,a);
        sql.update("insert into category(id,tenant_id,name) select gen_random_uuid(),?,'C'||i from generate_series(1,100) i",a);
        sql.update("insert into dining_table(id,tenant_id,label,capacity) select gen_random_uuid(),?,'T'||i,2 from generate_series(1,100) i",a);
        sql.update("""
                insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                select gen_random_uuid(),?,'Team',i||'@volume.test','unused','WAITER',true,false from generate_series(1,100) i
                """,a);
        sql.execute("analyze product;analyze product_variant;analyze category");
        for (String root:ROOTS) for (int size:List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            var result=read(root+"?size="+size);
            assertEquals(size,result.get("items").size());
            int calls=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where query ilike 'select %'
                    and query not like '%pg_stat_statements%'
                    """,Integer.class);
            System.out.printf("CD003 %s n=%d size=%d calls=%d%n",root,result.get("totalElements").asInt(),size,calls);
            assertEquals(3,calls);
        }
        String from="""
                from product r join category c on (c.tenant_id,c.id)=(r.tenant_id,r.category_id)
                join product_variant v on (v.tenant_id,v.product_id)=(r.tenant_id,r.id) where r.tenant_id=?
                """;
        for (String suffix:List.of(" order by r.name,r.id limit 100"," order by r.name,r.id limit 100 offset 9900","")) {
            String select=suffix.isEmpty()?"count(*) ":"r.*,c.name,c.active,v.price::text ";
            sql.queryForList("explain (analyze,buffers) select "+select+from+suffix,String.class,a)
                    .forEach(line->System.out.println("CD003 PLAN "+line));
        }
        String locked=add(TABLE,Map.of("label","A","capacity",1));
        String free=add(TABLE,Map.of("label","B","capacity",1));
        try (var pool=Executors.newVirtualThreadPerTaskExecutor();var blocker=dataSource.getConnection()) {
            blocker.setAutoCommit(false);
            try (var statement=blocker.prepareStatement("select 1 from dining_table where id=? for update")) {
                statement.setObject(1,UUID.fromString(locked));
                statement.execute();
                var blocked=pool.submit(()->call("PATCH",TABLE+"/"+locked+"/status",owner,state(false,0),200));
                waiting(1);
                long start=System.nanoTime();
                pool.submit(()->call("PATCH",TABLE+"/"+free+"/status",owner,state(false,0),200)).get(5,TimeUnit.SECONDS);
                pool.submit(()->call("POST",TABLE,other,Map.of("label","A","capacity",1),201)).get(5,TimeUnit.SECONDS);
                System.out.println("CD003 independent_ms="+(System.nanoTime()-start)/1000000);
                assertFalse(blocked.isDone());
                blocker.rollback();
                blocked.get();
            }
        }
    }
    @Test @Timeout(60) void globalAndSessionRaces() throws Exception {
        var admin=accounts.findByEmail(email).orElseThrow();
        sql.update("update user_account set must_change_password=false where id=?",admin.id);
        try {
            String global=token(admin.id);
            for (boolean createFirst:List.of(true,false)) {
                UUID tenant=store();
                String local=token(account(tenant,"OWNER"));
                String address=UUID.randomUUID()+"@example.test";
                Callable<?> create=()->call("POST",TEAM,local,member(address,"WAITER"),createFirst?201:401);
                Callable<?> disable=()->call("PATCH","/admin/tenants/"+tenant+"/status",global,state(false,0),200);
                queue("tenant",tenant,createFirst?create:disable,createFirst?disable:create);
                var added=accounts.findByEmail(address);
                assertEquals(createFirst,added.isPresent());
                added.ifPresent(user->assertEquals(1,user.authVersion));
                refused(local);
            }
        } finally {
            sql.update("update user_account set must_change_password=? where id=?",admin.mustChangePassword,admin.id);
        }
        String hash=encoder.encode(password);
        for (boolean sessionFirst:List.of(true,false)) for (boolean rotate:List.of(true,false)) {
            UUID staff=account(a,"WAITER");
            sql.update("update user_account set password_hash=? where id=?",hash,staff);
            String user=token(staff);
            String next=UUID.randomUUID().toString();
            Callable<?> session=()->{
                var req=post(rotate?"/auth/change-password":"/auth/logout").header("Authorization",user);
                if (rotate) req.contentType("application/json").content(json.writeValueAsString(
                        Map.of("currentPassword",password,"newPassword",next)));
                assertEquals(sessionFirst?204:401,mvc.perform(req).andReturn().getResponse().getStatus());
                return null;
            };
            Callable<?> promote=()->call("PUT",TEAM+"/"+staff,owner,Map.of("name","Ana","email",staff+"@example.test",
                    "role","CASHIER","version",0),200);
            queue("user_account",staff,sessionFirst?session:promote,sessionFirst?promote:session);
            var current=accounts.findById(staff).orElseThrow();
            assertEquals(sessionFirst?2:1,current.authVersion);
            assertEquals(1,current.version);
            assertEquals("CASHIER",current.role);
            assertTrue(encoder.matches(rotate && sessionFirst?next:password,current.passwordHash));
        }
    }

    @Test void allActionsAndCategoryPrecedence() throws Exception {
        String cat=add(CAT,Map.of("name","Geral"));
        String inactive=add(CAT,Map.of("name","Antiga"));
        call("PATCH",CAT+"/"+inactive+"/status",owner,state(false,0),200);
        String product=add(PRODUCT,product(cat,"1.00"));
        var move=product(inactive,"1.00");
        move.put("version",1);
        String path=PRODUCT+"/"+product;
        assertEquals("STALE_VERSION",call("PUT",path,owner,move,409).get("code").asString());
        move.put("categoryId",UUID.randomUUID().toString());
        call("PUT",path,owner,move,404);
        move.put("version",0);
        move.put("categoryId",inactive);
        assertEquals("CATEGORY_INACTIVE",call("PUT",path,owner,move,409).get("code").asString());
        move.put("categoryId",cat);
        move.put("price","2.00");
        move.put("name","SUCO");
        call("PUT",path,owner,move,200);
        String table=add(TABLE,Map.of("label","X","capacity",1));
        call("PUT",TABLE+"/"+table,owner,Map.of("label","Y","capacity",2,"version",0),200);
        call("PUT",CAT+"/"+cat,owner,Map.of("name","Bebidas","version",0),200);
        String address=UUID.randomUUID()+"@example.test";
        String staff=add(TEAM,member(address,"KITCHEN"));
        call("PUT",TEAM+"/"+staff,owner,Map.of("name","Bia","email",address,"role","KITCHEN","version",0),200);
        assertEquals(0,accounts.findByEmail(address).orElseThrow().authVersion);
        call("PUT",SETTINGS,owner,settings("0.00","00:00",0),200);
        for (String item:List.of(path,TABLE+"/"+table,CAT+"/"+cat,TEAM+"/"+staff)) {
            call("PATCH",item+"/status",owner,state(false,1),200);
            if (item.equals(path)) assertEquals("PRODUCT_CONFLICT",call("POST",PRODUCT,owner,product(cat,"1.00"),409).get("code").asString());
            call("PATCH",item+"/status",owner,state(true,2),200);
        }
        var actions=sql.queryForList("""
                select distinct action from audit_event where tenant_id=? and actor_id=? and actor_role='OWNER'
                and reason is null and jsonb_exists(changes,'version')
                """,String.class,a,ownerId);
        assertEquals(17,actions.size());
        for (String prefix:List.of("TEAM_MEMBER","TABLE","CATEGORY","PRODUCT"))
            for (String suffix:List.of("CREATED","UPDATED","ACTIVATED","DEACTIVATED"))
                assertTrue(actions.contains(prefix+"_"+suffix));
        assertTrue(actions.contains("SETTINGS_UPDATED"));
    }
}
