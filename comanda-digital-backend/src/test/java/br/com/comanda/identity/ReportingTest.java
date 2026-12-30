package br.com.comanda.identity;

import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessException;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

class ReportingTest extends OrderingFixture {
    @Test void accessAndFilters() throws Exception {
        var root=open(false);
        send(owner,root+"/batches",batch(0),201);
        send(cashier,root+"/payments",pay(1),201);
        var empty=open(false);
        send(owner,empty+"/cancel",Map.of("version",0,"reason","Duplicada"),200);
        for(String view:List.of("summary","products","orders","shifts","cancellations")) {
            String path="/reports/"+view;
            for(String forbidden:List.of(waiter,cashier,kitchen))
                assertEquals("FORBIDDEN",code(call("GET",path+"?invalid=true",forbidden,null,403)));
            call("GET",path,null,null,401);
            call("POST",path,owner,null,405);
            call("GET",path+"?date=2025-02-29",manager,null,400);
            call("GET",path+"?period=DAY&period=DAY",owner,null,400);
            call("GET",path+"?tenantId="+b,manager,null,400);
            var response=mvc.perform(get(path).header("Authorization",manager)).andReturn().getResponse();
            assertEquals(200,response.getStatus(),path);
            assertTrue(response.getHeader("Cache-Control").contains("no-store"));
            var isolated=call("GET",path,other,null,200);
            if (!view.equals("summary")) {
                assertEquals(0,isolated.get("totalElements").asInt());
                assertTrue(read(path+"?page=21474836&size=100").get("items").isEmpty());
            } else assertEquals("0.00",isolated.at("/sales/total").asString());
        }
        call("GET","/reports/unknown",owner,null,404);
        call("GET","/reports/summary?page=0",owner,null,400);
        call("GET","/reports/products?serviceType=TABLE",owner,null,400);
        assertEquals("30.00",read("/reports/summary").at("/sales/total").asString());
        assertEquals("18.00",read("/reports/products?size=1").at("/items/0/revenue").asString());
        assertEquals("30.00",read("/reports/shifts").at("/items/0/methods/1/appliedAmount").asString());
        assertEquals(1,read("/reports/orders?status=CANCELLED&serviceType=COUNTER").get("totalElements").asInt());
        assertEquals(2,read("/reports/orders?page=5").get("totalElements").asInt());
        assertThrows(DataAccessException.class,()->sql.update("update customer_order set closed_operational_date=current_date where id=?",id(root)));
        var active=id(open(false));
        for(String assignment:List.of("closed_operational_date=current_date",
                "status='CLOSED',closed_by=opened_by,closed_at=now()",
                "status='CLOSED',closed_by=opened_by,closed_at=now(),closed_operational_date='infinity'"))
            assertThrows(DataAccessException.class,()->sql.update("update customer_order set "+assignment+" where id=?",active));
    }

    @Test void acrossCut() throws Exception {
        sql.update("update tenant_settings set business_day_start='05:00' where tenant_id=?",a);
        var order=id(open(true));
        sql.update("update customer_order set opened_at='2026-12-31 20:00-04' where id=?",order);
        sql.update("""
                insert into order_batch(id,tenant_id,order_id,sent_by,sent_at)
                values(?,?,?,?,'2026-12-31 21:00-04')
                """,order,a,order,ownerId);
        sql.update("""
                insert into order_item(id,tenant_id,batch_id,product_id,product_variant_id,product_name_snapshot,
                    unit_price_snapshot,quantity,total_price_snapshot,destination_snapshot,item_type,base_price_snapshot,
                    addons_price_snapshot,flavor_count,option_count)
                select ?,tenant_id,?,product_id,id,'Café',6,3,18,'BAR','SIMPLE',6,0,0,0 from product_variant where product_id=?
                """,order,order,UUID.fromString(coffee));
        sql.update("""
                insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                  requested_by,requested_at,version) values (?,?,?,1,'Erro','REQUESTED',false,?,'2026-12-31 22:00-04',0)
                """,order,a,order,ownerId);
        String decide="update cancellation_request set status='APPROVED',version=1,decided_by=requested_by,decided_at=requested_at";
        assertThrows(DataAccessException.class,()->sql.update(decide+" where id=?",order));
        assertThrows(DataAccessException.class,()->sql.update(decide+",decided_operational_date='infinity' where id=?",order));
        sql.update(decide+",decided_operational_date='2026-12-31' where id=?",order);
        assertThrows(DataAccessException.class,()->sql.update("update cancellation_request set decided_operational_date=current_date where id=?",order));
        sql.update("""
                update customer_order set status='CLOSED',service_fee_applied=true,service_fee_percentage_snapshot=10,
                service_fee_amount_snapshot=1.20,closed_by=opened_by,closed_at='2027-01-01 05:00-04',
                closed_operational_date='2027-01-01' where id=?
                """,order);
        closeShift(shift);
        sql.update("""
                insert into cash_register_shift(id,tenant_id,opened_by,opened_at,operational_date,opening_float)
                values(?,?,?,'2026-12-31 19:00-04','2026-12-31',20)
                """,order,a,managerId);
        sql.update("""
                insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,change_amount,shift_id,confirmed_at,operational_date)
                select gen_random_uuid(),tenant_id,id,opened_by,m,r,v,r-v,id,t::timestamptz,d::date from customer_order
                cross join (values ('PIX',5,5,'2027-01-01 02:00-04','2026-12-31'),('CASH',10,8.20,'2027-01-01 05:00-04','2027-01-01')) x(m,r,v,t,d)
                where id=?
                """,order);
        sql.update("""
                insert into cash_register_movement select gen_random_uuid(),tenant_id,shift_id,received_by,confirmed_at,operational_date,
                case when method='PIX' then 'DEPOSIT' else 'WITHDRAWAL' end,case when method='PIX' then 3 else 2 end,'Teste'
                from payment where order_id=?
                """,order);
        closeShift(order);
        var first=read("/reports/summary?date=2026-12-31");
        var next=read("/reports/summary?date=2027-01-01");
        assertEquals("0.00",first.at("/sales/total").asString());
        assertEquals("5.00",first.at("/receipts/appliedAmount").asString());
        assertEquals("3.00",first.at("/movements/depositAmount").asString());
        assertEquals("13.20",next.at("/sales/averageTicket").asString());
        assertEquals("1.20",next.at("/sales/serviceFeeAmount").asString());
        assertEquals("8.20",next.at("/receipts/appliedAmount").asString());
        assertEquals("2.00",next.at("/movements/withdrawalAmount").asString());
        var ranking=read("/reports/products?date=2027-01-01").at("/items/0");
        assertEquals("12.00",ranking.get("revenue").asString());
        assertEquals(2,ranking.get("validQuantity").asInt());
        var lines=read("/reports/shifts?date=2026-12-31").at("/items/0/reconciliation");
        assertEquals("-0.20",lines.at("/0/differenceAmount").asString());
        assertEquals("1.00",lines.at("/1/differenceAmount").asString());
        assertEquals("6.00",read("/reports/cancellations?date=2026-12-31").at("/items/0/cancelledAmount").asString());
    }

    void closeShift(UUID target) {
        sql.execute("""
                do $$ declare s cash_register_shift; begin
                select * into s from cash_register_shift where id='%s';
                insert into shift_reconciliation select s.tenant_id,s.id,m,e,c,c-e
                from (values ('CASH',29.20,29),('PIX',5,6),('CREDIT_CARD',0,0),('DEBIT_CARD',0,0)) x(m,e,c);
                update cash_register_shift set status='CLOSED',version=1,closed_by=opened_by,closed_at=opened_at+interval '11 hours' where id=s.id;
                end $$;
                """.formatted(target));
    }

    @Test void countAndPageShareSnapshot() throws Exception {
        String root=open(false);
        try(var blocker=dataSource.getConnection();var pool=java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor()){
            blocker.setAutoCommit(false);
            try(var statement=blocker.createStatement()){
                // A contagem usa só customer_order. A página também lê dining_table.
                statement.execute("lock table dining_table in access exclusive mode");
                var future=pool.submit(()->read("/reports/orders"));
                try {
                    waiting(1);
                    assertTrue(sql.queryForObject("""
                            select exists(select from pg_stat_activity where wait_event_type='Lock'
                            and query like '%join dining_table%' and cardinality(pg_blocking_pids(pid))>0)
                            """,Boolean.class));
                    send(owner,root+"/cancel",Map.of("version",0,"reason","Duplicada"),200);
                } finally { blocker.rollback(); }
                var page=future.get(10,java.util.concurrent.TimeUnit.SECONDS);
                assertEquals(0,page.get("totalElements").asInt());
                assertTrue(page.get("items").isEmpty());
                assertEquals(1,read("/reports/orders").get("totalElements").asInt());
            }
        }
    }

    @Test void timeoutRollsBackReservation() throws Exception {
        String root=open(false);
        var key=UUID.randomUUID();
        var body=Map.of("version",0,"reason","Duplicada");
        try(var blocker=dataSource.getConnection()){
            blocker.setAutoCommit(false);
            try(var statement=blocker.prepareStatement("select 1 from tenant_settings where tenant_id=? for update")){
                statement.setObject(1,a);
                assertTrue(statement.executeQuery().next());
                send(owner,root+"/cancel",body,503,key);
            } finally {blocker.rollback();}
        }
        assertEquals("OPEN",read(root).get("status").asString());
        send(owner,root+"/cancel",body,200,key);
        assertEquals(1,read("/reports/summary").at("/cancellations/cancelledOrderCount").asInt());
    }

    @Test void confirmationAndSettlementUseIndependentInstants() throws Exception {
        var root=open(false);
        send(waiter,root+"/batches",batch(0),201);
        // Simula relógio do servidor recuado. A abertura limita o instante do fechamento.
        sql.update("update customer_order set opened_at=clock_timestamp()+interval '2 days' where id=?",id(root));
        send(cashier,root+"/payments",pay(1),201);
        assertEquals(2,sql.queryForObject("""
                select closed_operational_date-p.operational_date from customer_order o
                join payment p on p.tenant_id=o.tenant_id and p.order_id=o.id where o.id=? and closed_at=opened_at
                """,Integer.class,id(root)));
    }

    @Test void rawQueryAndRevocation() throws Exception {
        for(String raw:List.of("page=1&","page=1&&size=2","page","page=%","page=%ff","page=0&%70age=1",
                "period=day","size=101","page=21474837","serviceType=TABLE,COUNTER","date=9999-12-31")){
            var response=mvc.perform(get("/reports/orders").header("Authorization",owner)
                    .with(request->{request.setQueryString(raw);return request;})).andReturn().getResponse();
            assertEquals(400,response.getStatus(),raw);
            assertEquals("VALIDATION_ERROR",code(json.readTree(response.getContentAsByteArray())));
            assertTrue(response.getHeader("Cache-Control").contains("no-store"));
        }
        sql.update("update user_account set must_change_password=true where id=?",managerId);
        assertEquals("PASSWORD_CHANGE_REQUIRED",code(call("GET","/reports/orders?bad=1",manager,null,403)));
        sql.update("update user_account set auth_version=auth_version+1 where id=?",managerId);
        call("GET","/reports/orders",manager,null,401);
        sql.update("update tenant set active=false where id=?",a);
        call("GET","/reports/orders",owner,null,401);
    }

    @Test void sqlBudgetsIncludeOneAuthentication() throws Exception {
        var root=open(false);
        send(waiter,root+"/batches",batch(0),201);
        send(cashier,root+"/payments",pay(1),201);
        sql.execute("create extension if not exists pg_stat_statements");
        var budgets=Map.of("summary",6,"orders",4,"products",3,"shifts",6,"cancellations",3);
        for (String view:budgets.keySet()) for(int size:List.of(1,100)) for(boolean empty:List.of(true,false)) {
            String query=empty?"date=2030-01-01":"period=YEAR";
            if (!view.equals("summary")) query+="&size="+size;
            sql.execute("select pg_stat_statements_reset()");
            read("/reports/"+view+"?"+query);
            int calls=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where (query ilike 'select %' or query ilike 'with %')
                    and query not ilike '%pg_stat_statements%'
                    """,Integer.class);
            int skipped=empty?switch(view){case "orders","products" -> 1;case "shifts" -> 3;default -> 0;}:0;
            assertEquals(budgets.get(view)+1-skipped,calls,view+" "+query);
        }
    }
}
