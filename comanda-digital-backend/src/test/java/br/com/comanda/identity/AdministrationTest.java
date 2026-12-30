package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AdministrationTest extends ApiFixture {
    static final String ROOT = "/admin/tenants";
    static final String SUMMARY = "/admin/summary";
    static final String temporary = UUID.randomUUID().toString();
    static final String permanent = UUID.randomUUID().toString();
    @Autowired Tokens tokens;
    String admin;
    UUID actor;

    @BeforeEach void prepare() {
        var global = accounts.findByEmail(email).orElseThrow();
        actor = global.id;
        sql.update("update user_account set must_change_password=false where id=?",actor);
        admin = token(actor);
    }

    @AfterEach void restore() {
        sql.update("update user_account set must_change_password=true where id=?",actor);
    }

    String token(UUID id) {
        return "Bearer " + tokens.issue(accounts.findById(id).orElseThrow()).token();
    }

    Map<String,Object> details(String slug) {
        return new HashMap<>(Map.of("name","Restaurante","displayName","Loja "+slug.strip(),"slug",slug,"timezone","America/Manaus"));
    }

    Map<String,Object> create(String slug, String address) {
        var data = details(slug);
        data.put("owner",Map.of("name","Ana","email",address,"temporaryPassword",temporary));
        return data;
    }

    MockHttpServletRequestBuilder requestFor(String method, String path, String token, Object body) {
        var request = request(HttpMethod.valueOf(method),path);
        if (token != null) request.header("Authorization",token);
        if (body != null) request.contentType("application/json").content(json.writeValueAsString(body));
        return request;
    }

    JsonNode call(String method,String path,String token,Object body,int expected) throws Exception {
        var result = mvc.perform(requestFor(method,path,token,body)).andReturn().getResponse();
        assertEquals(expected,result.getStatus(),method+" "+path);
        String text = result.getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertFalse(text.contains(temporary) || text.contains("$2a$") || text.contains(admin.substring(7)));
        return json.readTree(text);
    }

    UUID add(String slug) throws Exception {
        var result = call("POST",ROOT,admin,create(slug,slug+"@example.test"),201);
        assertEquals(9,result.size());
        assertEquals(result.get("createdAt"),result.get("updatedAt"));
        assertEquals(0,result.get("version").asLong());
        return UUID.fromString(result.get("id").asString());
    }

    Map<String,Object> status(boolean active,long version) {
        return Map.of("active",active,"version",version);
    }

    int count(String table) {
        return sql.queryForObject("select count(*) from "+table,Integer.class);
    }

    void totals(int total,int active) throws Exception {
        var result = call("GET",SUMMARY,admin,null,200);
        assertEquals(total,result.get("totalTenants").asInt());
        assertEquals(active,result.get("activeTenants").asInt());
        assertEquals(total-active,result.get("inactiveTenants").asInt());
    }

    @Test @Order(1) void lifecycleAndIsolation(CapturedOutput logs) throws Exception {
        int initial = count("tenant");
        int live = count("tenant where active");
        totals(initial,live);
        var me = call("GET","/auth/me",admin,null,200);
        assertTrue(me.get("tenantName").isNull() && me.get("tenantId").isNull());
        UUID a = add("alpha"), b = add("beta");
        totals(initial+2,live+2);
        for (String slug : List.of("alpha","beta")) {
            var owner = accounts.findByEmail(slug+"@example.test").orElseThrow();
            assertTrue(owner.active && owner.mustChangePassword && owner.authVersion==0);
            assertTrue(encoder.matches(temporary,owner.passwordHash));
            UUID id = owner.tenant.id();
            assertEquals(1,sql.queryForObject("select count(distinct correlation_id) from audit_event where tenant_id=?",Integer.class,id));
            assertEquals(2,sql.queryForObject("""
                    select count(*) from audit_event where tenant_id=? and actor_id=? and actor_role='ADMIN'
                    and target_id=tenant_id and target_type='TENANT' and occurred_at<=clock_timestamp() and reason is null
                    and (action='TENANT_CREATED' and changes->>'active'='true' or action='INITIAL_OWNER_CREATED'
                    and changes=jsonb_build_object('accountId',?::uuid,'role','OWNER'))
                    """,Integer.class,id,actor,owner.id));
            String old = login(owner.email,temporary,200);
            assertEquals("PASSWORD_CHANGE_REQUIRED",call("GET",SUMMARY,old,null,403).get("code").asString());
            change(old,temporary,permanent,204);
            refused(old);
            String session = login(owner.email,permanent,200);
            var identity = call("GET","/auth/me?tenantId="+(id.equals(a)?b:a),session,null,200);
            assertEquals(id.toString(),identity.get("tenantId").asString());
            assertEquals("Loja "+slug.strip(),identity.get("tenantName").asString());
            assertFalse(logs.getAll().contains(owner.passwordHash));
        }
        String other = login("beta@example.test",permanent,200);
        String session = login("alpha@example.test",permanent,200);
        String second = login("alpha@example.test",permanent,200);
        var edit = details("alpha");
        edit.put("version",0);
        String path = ROOT+"/"+a;
        assertEquals("TENANT_CONFLICT",
                call("PUT",path,admin,with(edit,"slug","beta"),409).get("code").asString());
        call("PUT",path,admin,edit,200);
        edit.put("displayName","Nova");
        call("PUT",path,admin,edit,200);
        assertEquals("Nova",call("GET","/auth/me",session,null,200).get("tenantName").asString());
        assertEquals("STALE_VERSION",call("PUT",path,admin,edit,409).get("code").asString());
        UUID pending = UUID.randomUUID(), disabled = UUID.randomUUID();
        for (UUID id : List.of(pending,disabled)) {
            sql.update("""
                    insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                    values (?,?,'Equipe',?,?,'WAITER',?,true)
                    """,id,a,id+"@example.test",encoder.encode(temporary),id.equals(pending));
        }
        String waiting = login(pending+"@example.test",temporary,200);
        String endpoint = path+"/status";
        assertEquals("INVALID_TRANSITION",call("PATCH",endpoint,admin,status(true,1),409).get("code").asString());
        call("PATCH",endpoint,admin,status(false,1),200);
        totals(initial+2,live+1);
        login("alpha@example.test",permanent,401);
        call("PATCH",endpoint,admin,status(true,2),200);
        totals(initial+2,live+2);
        for (String old : List.of(session,second,waiting)) {
            refused(old);
            change(old,permanent,temporary,401);
            call("POST","/auth/logout",old,null,401);
        }
        login("alpha@example.test",permanent,200);
        login(disabled+"@example.test",temporary,401);
        assertEquals(2,accounts.findByEmail("alpha@example.test").orElseThrow().authVersion);
        for (UUID id : List.of(pending,disabled)) assertEquals(1,accounts.findById(id).orElseThrow().authVersion);
        call("GET","/auth/me",other,null,200);
        assertEquals(3,sql.queryForObject("""
                select count(*) from audit_event where tenant_id=? and (
                action='TENANT_UPDATED' and changes='{"version":{"before":0,"after":1},"displayName":{"before":"Loja alpha","after":"Nova"}}'
                or action='TENANT_DEACTIVATED' and changes->>'affectedAccounts'='3' and changes#>>'{active,after}'='false'
                or action='TENANT_ACTIVATED' and changes#>>'{version,after}'='3')
                """,Integer.class,a));
        String audit = sql.queryForObject("select json_agg(e)::text from audit_event e",String.class);
        for (String value : List.of(temporary,permanent,session.substring(7),"$2a$","@example.test"))
            assertFalse(audit.contains(value) || logs.getAll().contains(value));
    }

    @Autowired org.springframework.transaction.support.TransactionTemplate tx;

    @Test void migrationAndConstraints() {
        var flyway = Flyway.configure().dataSource(dataSource).schemas("legacy").target("1").load();
        flyway.migrate();
        sql.update("insert into legacy.tenant select gen_random_uuid(),' Loja ',flag from (values(true),(false)) v(flag)");
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("2").load().migrate();
        sql.update("""
                insert into legacy.user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password,auth_version)
                select gen_random_uuid(),id,'Ana',slug||'@legacy.test','old','OWNER',active,false,7 from legacy.tenant
                """);
        sql.update("update legacy.tenant_settings set service_fee_percentage=17.25,version=4");
        sql.update("""
                insert into legacy.audit_event(id,tenant_id,actor_id,actor_role,action,target_type,target_id,correlation_id,changes)
                select gen_random_uuid(),tenant_id,id,role,'TEST','TENANT',tenant_id,gen_random_uuid(),'{}' from legacy.user_account
                """);
        String snapshot = """
                select to_jsonb(t),to_jsonb(s),to_jsonb(a),to_jsonb(u)-'version'
                from legacy.tenant t join legacy.tenant_settings s on s.tenant_id=t.id
                join legacy.user_account u on u.tenant_id=t.id join legacy.audit_event a on a.actor_id=u.id order by t.id
                """;
        var before=sql.queryForList(snapshot);
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("3").load().migrate();
        sql.execute("""
                insert into legacy.category(id,tenant_id,name) select gen_random_uuid(),id,'Bebidas' from legacy.tenant;
                insert into legacy.product(id,tenant_id,category_id,name,type,destination)
                select gen_random_uuid(),tenant_id,id,'Café','SIMPLE','BAR' from legacy.category;
                insert into legacy.product_variant(id,tenant_id,product_id,price)
                select gen_random_uuid(),tenant_id,id,6 from legacy.product
                """);
        String menu="select to_jsonb(p) as product,to_jsonb(v)-'product_type' as variant from legacy.product p join legacy.product_variant v on v.product_id=p.id order by p.id";
        var catalog=sql.queryForList(menu);
        var upgrade = Flyway.configure().dataSource(dataSource).schemas("legacy").load();
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("4").load().migrate();
        sql.execute("""
                insert into legacy.customer_order(id,tenant_id,number,service_type,customer_label,status,opened_by,
                    closed_by,closed_at,cancellation_reason)
                select gen_random_uuid(),tenant_id,lpad(n::text,9,'0'),'COUNTER','Cliente',state,id,
                    case when n>=3 then id end,case when n>=3 then clock_timestamp()+interval '1 minute' end,
                    case when n=4 then 'Desistiu' end
                from legacy.user_account cross join (values(1,'OPEN'),(2,'CLOSING'),(3,'CLOSED'),(4,'CANCELLED')) s(n,state);
                insert into legacy.order_batch(id,tenant_id,order_id,sent_by)
                select gen_random_uuid(),tenant_id,id,opened_by from legacy.customer_order where status<>'CANCELLED';
                insert into legacy.order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,
                    quantity,unit_price_snapshot,total_price_snapshot,destination_snapshot,production_status,version,
                    started_at,started_by,ready_at,ready_by,delivered_at,delivered_by)
                select gen_random_uuid(),b.tenant_id,b.id,v.product_id,v.id,'Café',2,6,12,'BAR',state,n,
                    case when n>0 then sent_at end,case when n>0 then sent_by end,
                    case when n>1 then sent_at end,case when n>1 then sent_by end,
                    case when n>2 then sent_at end,case when n>2 then sent_by end
                from legacy.order_batch b join legacy.product_variant v using(tenant_id)
                cross join (values(0,'PENDING'),(1,'IN_PROGRESS'),(2,'READY'),(3,'DELIVERED')) s(n,state);
                insert into legacy.payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount)
                select gen_random_uuid(),tenant_id,id,opened_by,'PIX',48,48 from legacy.customer_order where status='CLOSED';
                insert into legacy.idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash,response_status,response_body)
                select gen_random_uuid(),tenant_id,sent_by,'SEND_BATCH',gen_random_uuid(),sha256(id::text::bytea),201,
                    jsonb_build_object('batchId',id) from legacy.order_batch
                """);
        String history="""
                select to_jsonb(o)-array['closed_operational_date','service_fee_applied','service_fee_percentage_snapshot','service_fee_amount_snapshot'] as orders,to_jsonb(b) as batches,to_jsonb(p)-array['shift_id','operational_date'] as payment,to_jsonb(r) as reservation,
                  to_jsonb(i)-array['item_type','pizza_size_id','size_name_snapshot','pricing_rule_snapshot',
                    'base_price_snapshot','addons_price_snapshot','flavor_count','option_count'] as item
                from legacy.customer_order o left join legacy.order_batch b on b.order_id=o.id
                left join legacy.order_item i on i.batch_id=b.id left join legacy.payment p on p.order_id=o.id
                left join legacy.idempotency_record r on r.response_body->>'batchId'=b.id::text order by o.id,i.id
                """;
        var frozen=sql.queryForList(history);
        var checksums=sql.queryForList("select version,checksum from legacy.flyway_schema_history where version is not null order by version");
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("5").load().migrate();
        assertEquals(frozen,sql.queryForList(history));
        sql.update("update legacy.customer_order set status='CLOSED',closed_by=opened_by,closed_at=opened_at where number='000000001'");
        assertThrows(org.flywaydb.core.api.FlywayException.class,upgrade::migrate);
        sql.update("update legacy.customer_order set status='OPEN',closed_by=null,closed_at=null where number='000000001'");
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("6").load().migrate();
        var v6=sql.queryForList("select version,checksum from legacy.flyway_schema_history where version is not null order by version");
        sql.update("""
                insert into legacy.cash_register_shift(id,tenant_id,opened_by,opened_at,operational_date,opening_float)
                select gen_random_uuid(),tenant_id,id,now(),current_date,0 from legacy.user_account
                """);
        assertEquals(frozen,sql.queryForList(history));
        tx.executeWithoutResult(state->{
            sql.execute("set local search_path=legacy");
            sql.execute("""
                    insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,shift_id,operational_date)
                    select gen_random_uuid(),o.tenant_id,o.id,o.opened_by,'PIX',48,48,s.id,current_date
                    from customer_order o join cash_register_shift s on s.tenant_id=o.tenant_id where o.status='CLOSING';
                    update customer_order set status='CLOSED',closed_at=clock_timestamp(),closed_by=opened_by,
                    service_fee_applied=false,service_fee_percentage_snapshot=10,service_fee_amount_snapshot=0 where status='CLOSING'
                    """);
        });
        var beforeV8=sql.queryForList(history);
        Flyway.configure().dataSource(dataSource).schemas("legacy").target("7").load().migrate();
        var v7=sql.queryForList("select version,checksum from legacy.flyway_schema_history where version is not null order by version");
        sql.update("""
                insert into legacy.cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                    requested_by,requested_at,decided_by,decided_at,version)
                select gen_random_uuid(),b.tenant_id,i.id,1,'Erro','APPROVED',true,b.sent_by,b.sent_at,b.sent_by,b.sent_at,1
                from legacy.order_item i join legacy.order_batch b on b.id=i.batch_id join legacy.customer_order o on b.order_id=o.id
                where o.status='OPEN' and i.production_status='DELIVERED'
                """);
        sql.update("""
                insert into legacy.cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                    requested_by,requested_at,version)
                select gen_random_uuid(),b.tenant_id,i.id,1,'Erro','REQUESTED',false,b.sent_by,b.sent_at,0
                from legacy.order_item i join legacy.order_batch b on b.id=i.batch_id join legacy.customer_order o on b.order_id=o.id
                where o.status='OPEN' and i.production_status='PENDING'
                """);
        long ddl=System.nanoTime();
        var lsn=sql.queryForObject("select pg_current_wal_insert_lsn()::text",String.class);
        assertEquals(1,upgrade.migrate().migrationsExecuted);
        System.out.println("V8 ms="+(System.nanoTime()-ddl)/1000000+" WAL="+sql.queryForObject(
                "select pg_wal_lsn_diff(pg_current_wal_insert_lsn(),?::pg_lsn)",Long.class,lsn));
        upgrade.validate();
        assertEquals(v6,sql.queryForList("select version,checksum from legacy.flyway_schema_history where version<'7' order by version"));
        assertEquals(2,count("legacy.cash_register_shift"));
        assertEquals(0,count("legacy.table_transfer"));
        assertEquals(4,count("legacy.cancellation_request where decided_operational_date is null"));
        assertEquals(v7,sql.queryForList("select version,checksum from legacy.flyway_schema_history where version<'8' order by version"));
        assertThrows(org.springframework.dao.DataAccessException.class,()->sql.update("update legacy.customer_order set closed_operational_date=current_date where status='CLOSED'"));
        assertThrows(org.springframework.dao.DataAccessException.class,()->sql.update("update legacy.cancellation_request set decided_operational_date=current_date"));
        assertEquals(checksums,sql.queryForList("select version,checksum from legacy.flyway_schema_history where version not in ('5','6','7','8') order by version"));
        assertEquals(beforeV8,sql.queryForList(history));
        assertEquals(24,count("legacy.order_item where item_type='SIMPLE' and base_price_snapshot=6 and addons_price_snapshot=0"));
        assertEquals(0,upgrade.migrate().migrationsExecuted);
        assertEquals(before,sql.queryForList(snapshot));
        assertEquals(catalog,sql.queryForList(menu));
        assertEquals(2,count("legacy.user_account where version=0"));
        tx.executeWithoutResult(state->{
            sql.execute("set local search_path=legacy");
            var actor=sql.queryForObject("select id from user_account where active",UUID.class);
            var tenant=sql.queryForObject("select tenant_id from user_account where active",UUID.class);
            try {
                var bearer=token(actor);
                var day=sql.queryForObject("select current_date::text",String.class);
                String path="/reports/summary?date="+day;
                var initial=call("GET",path,bearer,null,200);
                var plan=sql.queryForList("""
                        explain (analyze,buffers) select
                        exists(select from customer_order where tenant_id=? and status='CLOSED' and closed_operational_date is null),
                        exists(select from customer_order where tenant_id=? and status='CANCELLED' and closed_operational_date is null),
                        exists(select from payment where tenant_id=? and operational_date is null and status='CONFIRMED'),
                        exists(select from cancellation_request where tenant_id=? and status in ('APPROVED','REJECTED') and decided_operational_date is null)
                        """,String.class,tenant,tenant,tenant,tenant);
                System.out.println("V8 legacy "+plan.getFirst()+" "+plan.get(1)+" "+plan.getLast());
                for(String flag:List.of("hasClosedOrders","hasCancelledOrders","hasConfirmedPayments","hasDecisions"))
                    assertTrue(initial.get("undated").get(flag).asBoolean());
                assertEquals("48.00",initial.at("/receipts/appliedAmount").asString());
                assertEquals("0.00",initial.at("/sales/total").asString());
                assertEquals(0,initial.at("/cancellations/approvedCount").asInt());
                sql.update("""
                        update cancellation_request set status='REJECTED',decision_reason='Manter',version=1,
                        decided_at=clock_timestamp(),decided_by=requested_by,decided_operational_date=current_date
                        where status='REQUESTED' and tenant_id=?
                        """,tenant);
                sql.update("""
                        update customer_order set status='CLOSED',closed_by=opened_by,closed_at=clock_timestamp(),
                        closed_operational_date=current_date,service_fee_applied=false,service_fee_percentage_snapshot=10,
                        service_fee_amount_snapshot=0 where status='OPEN' and tenant_id=?
                        """,tenant);
                var after=call("GET",path,bearer,null,200);
                assertEquals("42.00",after.at("/sales/subtotal").asString());
                assertEquals(1,after.at("/cancellations/rejectedCount").asInt());
            } catch(Exception ex) {throw new AssertionError(ex);}
        });
        sql.update("update legacy.tenant_settings set service_fee_percentage=10,version=0");
        assertEquals(2,count("""
                legacy.tenant t join legacy.tenant_settings s on t.id=s.tenant_id
                where t.slug='unit-'||t.id and display_name='Loja' and t.name=' Loja ' and timezone='America/Sao_Paulo'
                and t.version=0 and s.version=0 and service_fee_percentage=10 and not allow_waiter_close_order
                and business_day_start='05:00' and pizza_pricing_rule='HIGHEST_PRICE'
                """));
        for (String statement : List.of("insert into legacy.tenant_settings(tenant_id) select id from legacy.tenant",
                "insert into legacy.tenant_settings(tenant_id) values(gen_random_uuid())",
                "update legacy.tenant_settings set service_fee_percentage=101",
                "update legacy.tenant_settings set pizza_pricing_rule='OTHER'",
                "update legacy.tenant set slug='same'","update legacy.tenant set version=-1",
                "update audit_event set action='INVALID' where false","delete from audit_event where false","truncate audit_event"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
    }

    @Test void validationAndRollback(CapturedOutput logs) throws Exception {
        UUID rollback = add("rollback");
        int tenants=count("tenant"), users=count("user_account"), events=count("audit_event"), settings=count("tenant_settings");
        var data = create("new-store","new@example.test");
        for (String zone : List.of("EST","Etc/UTC","SystemV/EST5","Unknown/Zone","+03:00"))
            call("POST",ROOT,admin,with(data,"timezone",zone),400);
        for (String key : List.of("name","displayName","slug","role","active"))
            call("POST",ROOT,admin,with(data,key," invalid! "),400);
        call("POST",ROOT,admin,with(data,"name",123),400);
        for (String password : List.of("short"," ".repeat(12),"á".repeat(37)))
            call("POST",ROOT,admin,with(data,"owner",Map.of("email",email,"name","Ana","temporaryPassword",password)),400);
        call("POST",ROOT,admin,with(data,"owner",Map.of("email",email,"name","Ana","temporaryPassword",temporary,"role","ADMIN")),400);
        for (String q : List.of("page=21474837","size=0","size=101","size=1&size=2","scope=a","page=-1"))
            call("GET",ROOT+"?"+q,admin,null,400);
        String missing = ROOT+"/"+UUID.randomUUID()+"/status";
        call("PATCH",missing,admin,status(false,0),404);
        call("PATCH",ROOT+"/1-1-1-1-1/status",admin,status(false,0),400);
        for (var body : List.of(Map.of("active",false),Map.of("version",0),Map.of("version",0,"active","false"),
                Map.of("version","0","active",true),Map.of("version",0.4,"active",true),status(true,-1)))
            assertEquals("VALIDATION_ERROR",call("PATCH",missing,admin,body,400).get("code").asString());
        assertEquals("TENANT_CONFLICT",call("POST",ROOT,admin,create("admin-collision"," ADMIN@example.test "),409).get("code").asString());
        sql.execute("""
                create function fail_event() returns trigger language plpgsql as $$
                begin if new.action in ('INITIAL_OWNER_CREATED','TENANT_DEACTIVATED') then
                    raise exception 'sentinel-error' using errcode='23514'; end if; return new; end; $$;
                create trigger inject_failure before insert on audit_event for each row execute function fail_event()
                """);
        try {
            call("POST",ROOT,admin,data,503);
            call("PATCH",ROOT+"/"+rollback+"/status",admin,status(false,0),503);
            var owner = accounts.findByEmail("rollback@example.test").orElseThrow();
            assertTrue(owner.enabled());
            assertEquals(0,owner.authVersion);
            assertEquals(0L,sql.queryForObject("select version from tenant where id=?",Long.class,rollback));
        } finally {
            sql.execute("drop trigger inject_failure on audit_event");
        }
        assertEquals(tenants,count("tenant"));
        assertEquals(users,count("user_account"));
        assertEquals(settings,count("tenant_settings"));
        assertEquals(events,count("audit_event"));
        assertFalse(logs.getAll().contains("sentinel-error") || logs.getAll().contains(temporary));
    }

    Map<String,Object> with(Map<String,Object> input,String key,Object value) {
        var copy = new HashMap<>(input);
        copy.put(key,value);
        return copy;
    }

    @Test void independentSessionsAndScopedProbe() throws Exception {
        UUID a=add("scope-a"), b=add("scope-b");
        sql.update("update user_account set must_change_password=false where tenant_id in (?,?)",a,b);
        for (UUID id : List.of(a,b)) {
            UUID other = id.equals(a)?b:a;
            String address = (id.equals(a)?"scope-a":"scope-b")+"@example.test";
            String peer = token(sql.queryForObject("select id from user_account where tenant_id=?",UUID.class,other));
            String session = login(address,temporary,200);
            for (UUID target : List.of(id,other)) {
                var response = mvc.perform(get("/scoped/"+target).header("Authorization",session)
                        .header("X-Tenant-Id",other).param("tenantId",other.toString())).andReturn().getResponse();
                assertEquals(target.equals(id)?200:404,response.getStatus());
            }
            change(session,temporary,permanent,204);
            call("GET","/auth/me",peer,null,200);
            call("POST","/auth/logout",login(address,permanent,200),null,204);
            call("GET","/auth/me",peer,null,200);
        }
    }

    @Test void permissions() throws Exception {
        UUID id = add("permissions");
        UUID user = accounts.findByEmail("permissions@example.test").orElseThrow().id;
        int events = count("audit_event");
        List<String[]> routes = List.of(new String[]{"GET",SUMMARY},new String[]{"GET",ROOT},new String[]{"POST",ROOT},
                new String[]{"PUT",ROOT+"/"+id},new String[]{"PATCH",ROOT+"/"+id+"/status"},
                new String[]{"PUT",ROOT+"/"+UUID.randomUUID()},new String[]{"PATCH",ROOT+"/"+UUID.randomUUID()+"/status"});
        for (String[] route : routes) call(route[0],route[1],null,null,401);
        sql.update("update user_account set must_change_password=true where id=?",actor);
        for (String[] route : routes)
            assertEquals("PASSWORD_CHANGE_REQUIRED",call(route[0],route[1],admin,null,403).get("code").asString());
        sql.update("update user_account set must_change_password=false where id=?",actor);
        for (String role : List.of("OWNER","MANAGER","WAITER","KITCHEN","CASHIER")) {
            sql.update("update user_account set role=?,must_change_password=false where id=?",role,user);
            String bearer = token(user);
            for (String[] route : routes)
                assertEquals("FORBIDDEN",call(route[0],route[1],bearer,null,403).get("code").asString());
        }
        call("GET",ROOT+"/"+id,admin,null,403);
        call("DELETE",ROOT+"/"+id,admin,null,403);
        assertEquals(events,count("audit_event"));
    }

    int send(MockHttpServletRequestBuilder request) throws Exception {
        return mvc.perform(request).andReturn().getResponse().getStatus();
    }

    void compete(MockHttpServletRequestBuilder left,MockHttpServletRequestBuilder right,int success) throws Exception {
        var barrier = new CyclicBarrier(2);
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> { barrier.await(5,TimeUnit.SECONDS); return send(left); });
            var b = pool.submit(() -> { barrier.await(5,TimeUnit.SECONDS); return send(right); });
            assertEquals(List.of(success,409),List.of(a.get(),b.get()).stream().sorted().toList());
        }
    }

    @Test @Timeout(60) void concurrentCommands() throws Exception {
        int before=count("tenant"), users=count("user_account"), settings=count("tenant_settings"), events=count("audit_event");
        compete(requestFor("POST",ROOT,admin,create("race","one@example.test")),
                requestFor("POST",ROOT,admin,create(" RACE ","two@example.test")),201);
        compete(requestFor("POST",ROOT,admin,create("race-a"," Same@example.test ")),
                requestFor("POST",ROOT,admin,create("race-b","same@example.test")),201);
        assertEquals(before+2,count("tenant"));
        assertEquals(users+2,count("user_account"));
        assertEquals(settings+2,count("tenant_settings"));
        assertEquals(events+4,count("audit_event"));
        for (boolean both : List.of(true,false)) {
            UUID id = add("parallel-"+both);
            String path=ROOT+"/"+id;
            var patch=requestFor("PATCH",path+"/status",admin,status(false,0));
            var edit=with(details("changed"),"version",0);
            compete(patch,both ? requestFor("PATCH",path+"/status",admin,status(false,0))
                    : requestFor("PUT",path,admin,edit),200);
            assertEquals(3,sql.queryForObject("select count(*) from audit_event where tenant_id=?",Integer.class,id));
            assertEquals(1L,sql.queryForObject("select version from tenant where id=?",Long.class,id));
            assertEquals(1,count("tenant t join user_account u on u.tenant_id=t.id where t.id='"+id+
                    "' and u.auth_version=case when t.active then 0 else 1 end"));
        }
    }

    void waiting(int n) throws Exception {
        long deadline = System.nanoTime()+TimeUnit.SECONDS.toNanos(20);
        while (count("pg_stat_activity where datname=current_database() and wait_event_type='Lock' and query ilike '%update user_account%'")<n) {
            if (System.nanoTime()>deadline) fail("Escrita não chegou ao lock");
            Thread.sleep(20);
        }
    }

    @Test @Timeout(120) void sessionWritesInBothOrders() throws Exception {
        for (boolean rotate : List.of(true,false)) for (boolean first : List.of(true,false)) {
            String slug="session-"+rotate+"-"+first;
            UUID id=add(slug);
            var owner=accounts.findByEmail(slug+"@example.test").orElseThrow();
            var session=requestFor("POST",rotate?"/auth/change-password":"/auth/logout",token(owner.id),
                    rotate ? Map.of("currentPassword",temporary,"newPassword",permanent) : null);
            var deactivate=requestFor("PATCH",ROOT+"/"+id+"/status",admin,status(false,0));
            try (var pool=Executors.newFixedThreadPool(2); var blocker=dataSource.getConnection()) {
                blocker.setAutoCommit(false);
                try (var stmt=blocker.prepareStatement("select id from user_account where id=? for update")) {
                    stmt.setObject(1,owner.id);
                    stmt.execute();
                }
                try {
                    var a=pool.submit(() -> send(first?session:deactivate));
                    waiting(1);
                    var b=pool.submit(() -> send(first?deactivate:session));
                    waiting(2);
                    blocker.rollback();
                    assertEquals(first?204:200,a.get());
                    assertEquals(first?200:401,b.get());
                } finally { blocker.rollback(); }
            }
            assertEquals(first?2:1,accounts.findById(owner.id).orElseThrow().authVersion);
        }
    }

    @Test @Order(Integer.MAX_VALUE) @Timeout(60) void plansAndIsolationOfLocks() throws Exception {
        UUID a=add("volume-a"), b=add("volume-b");
        sql.execute("create extension if not exists pg_stat_statements");
        sql.update("""
                insert into tenant(id,name,active,display_name,slug,timezone)
                select gen_random_uuid(),'Volume',true,'Volume','volume-'||i,'America/Manaus' from generate_series(1,10000) i
                """);
        sql.update("insert into tenant_settings(tenant_id) select id from tenant where slug ~ '^volume-[0-9]+$'");
        sql.update("""
                insert into user_account(id,tenant_id,name,email,password_hash,role,active,must_change_password)
                select gen_random_uuid(),?,'Volume',i||'@load.test','unused','WAITER',true,false from generate_series(1,999) i
                """,a);
        sql.execute("analyze tenant; analyze user_account");
        for (int size : List.of(1,100)) {
            sql.execute("select pg_stat_statements_reset()");
            var result=call("GET",ROOT+"?size="+size,admin,null,200);
            assertEquals(size,result.get("items").size());
            int reads=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where query ilike 'select %'
                    and query not like '%pg_stat_statements%'
                    """,Integer.class);
            System.out.println("CD002 size="+size+" reads="+reads);
            assertEquals(3,reads);
        }
        assertEquals(0,call("GET",ROOT+"?page=21474836&size=100",admin,null,200).get("items").size());
        System.out.println("CD002 tenants="+count("tenant")+" accounts="+count("user_account"));
        for (String query : List.of("select count(*), count(*) filter(where active), count(*) filter(where not active) from tenant",
                "select * from tenant order by created_at desc,id limit 100 offset 0",
                "select count(*) from tenant","update user_account set auth_version=auth_version+1 where tenant_id='"+a+"'"))
            sql.queryForList("explain (analyze,buffers) "+query,String.class).forEach(line -> System.out.println("PLAN "+line));
        try (var pool=Executors.newSingleThreadExecutor(); var blocker=dataSource.getConnection()) {
            blocker.setAutoCommit(false);
            try (var stmt=blocker.prepareStatement("select id from tenant where id=? for update")) {
                stmt.setObject(1,a);
                stmt.execute();
                long start=System.nanoTime();
                var write=pool.submit(() -> call("PATCH",ROOT+"/"+b+"/status",admin,status(false,0),200));
                write.get(5,TimeUnit.SECONDS);
                System.out.println("CD002 B with A locked ms="+TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start));
            } finally { blocker.rollback(); }
        }
    }
}
