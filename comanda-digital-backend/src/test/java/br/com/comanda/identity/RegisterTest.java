package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import org.postgresql.util.PSQLException;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataAccessException;
import static org.junit.jupiter.api.Assertions.*;

class RegisterTest extends OrderingFixture {
    static final String ROOT_SHIFT="/cash-register/shifts";
    String path() { return ROOT_SHIFT+"/"+shift; }
    Object counts(String cash,String pix) {
        return Map.of("CASH",cash,"PIX",pix,"CREDIT_CARD","0.00","DEBIT_CARD","0.00");
    }
    Object close(Object totals) {
        return Map.of("version",0,"expectedTotals",totals,"countedAmounts",counts("180.00","60.00"));
    }

    @Test void reconciliationAndReplay() throws Exception {
        var order=open(false);
        send(waiter,order+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",26))),201);
        var first=installment(1,"PIX","60.00");
        first.put("applyServiceFee",true);
        assertTrue(call("GET",order,waiter,null,200).get("activeShiftId").isNull());
        send(waiter,order+"/payments",first,403);
        sql.update("update tenant_settings set allow_waiter_close_order=true where tenant_id=?",a);
        UUID key=UUID.randomUUID();
        var partial=send(waiter,order+"/payments",first,201,key);
        assertEquals("111.60",partial.get("remainingBalance").asString());
        assertEquals(waiterId.toString(),partial.get("receivedBy").asString());
        send(waiter,order+"/reopen",rev(2),409);
        sql.update("update tenant_settings set allow_waiter_close_order=false,service_fee_percentage=0 where tenant_id=?",a);
        send(waiter,order+"/payments",first,403,key);
        var cash=Map.of("method","CASH","receivedAmount","120.00","shiftId",shift,"version",2);
        var receipt=send(cashier,order+"/payments",cash,201,key);
        assertEquals("8.40",receipt.get("changeAmount").asString());
        assertEquals("171.60",read(order).get("paidAmount").asString());
        var stale=close(read(path()).get("totals"));
        for (String type:List.of("DEPOSIT","WITHDRAWAL")) {
            var move=Map.of("type",type,"amount",type.equals("DEPOSIT")?"20.00":"50.00","reason","Reserva");
            var movement=send(cashier,path()+"/movements",move,201,key);
            assertEquals(movement,send(cashier,path()+"/movements",move,201,key));
            key=UUID.randomUUID();
        }
        assertEquals("RECONCILIATION_CHANGED",code(send(owner,path()+"/close",stale,409)));
        var totals=read(path()).get("totals");
        assertEquals("181.60",totals.get("expectedAmounts").get("CASH").asString());
        var report=send(owner,path()+"/close",close(totals),200,key);
        assertEquals(report,send(owner,path()+"/close",close(totals),200,key));
        assertEquals(report,read(path()));
        assertEquals("-1.60",report.get("reconciliation").get(0).get("differenceAmount").asString());
        assertEquals("SHIFT_CLOSED",code(send(owner,path()+"/close",close(totals),409)));
        var opening=Map.of("openingFloat","0.00");
        var next=send(owner,ROOT_SHIFT,opening,201,key);
        assertEquals(next,send(owner,ROOT_SHIFT,opening,201,key));
        assertEquals("SHIFT_ALREADY_OPEN",code(send(cashier,ROOT_SHIFT,opening,409)));
        assertEquals(report,read(path()));
    }

    @Test void guards() throws Exception {
        for (String token:List.of(waiter,kitchen)) call("GET",path(),token,null,403);
        call("GET",path(),other,null,404);
        var invalidFloat=assertThrows(DataAccessException.class,()->sql.update("""
                insert into cash_register_shift(id,tenant_id,opened_by,opened_at,operational_date,opening_float)
                values(gen_random_uuid(),?,?,now(),current_date,'NaN')
                """,a,ownerId));
        assertConstraint(invalidFloat,"ck_float");
        var invalidCount=assertThrows(DataAccessException.class,()->sql.update("""
                insert into shift_reconciliation values(?,?,'CASH',0,'NaN','NaN')
                """,a,shift));
        assertConstraint(invalidCount,"ck_counted");
        for (var bad:List.of("NaN","Infinity","-Infinity","0")) assertThrows(DataAccessException.class,()->sql.update("""
                insert into cash_register_movement(id,tenant_id,shift_id,created_by,amount,type,reason,occurred_at,operational_date)
                values(gen_random_uuid(),?,?,?,?::numeric, 'DEPOSIT','Teste',now(),current_date)
                """,a,shift,managerId,bad));
        assertThrows(DataAccessException.class,()->sql.update("update cash_register_shift set status='CLOSED',closed_by=opened_by,closed_at=opened_at,version=1 where id=?",shift));
        assertThrows(DataAccessException.class,()->sql.update("insert into shift_reconciliation values(?,?,'CASH',0,0,0)",a,shift));
        for (var table:List.of("shift_reconciliation","cash_register_movement","cash_register_shift")) {
            assertThrows(DataAccessException.class,()->sql.execute("delete from "+table+" where false"));
            assertThrows(DataAccessException.class,()->sql.execute("truncate "+table+" cascade"));
        }
    }

    private void assertConstraint(DataAccessException error,String name) {
        var pg=assertInstanceOf(PSQLException.class,error.getMostSpecificCause());
        assertEquals("23514",pg.getSQLState());
        assertEquals(name,pg.getServerErrorMessage().getConstraint());
    }

    private static final String LEGACY_PAYMENT="""
            insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount)
            values(gen_random_uuid(),?,?,?,'PIX',30,30)
            """;

    // DDL restrita à transação de teste, revertida pelo Spring. A guarda de turno
    // executaria antes dos CHECKs e ocultaria a restrição sob teste.
    @Test @Transactional void newPaymentRequiresShift() throws Exception {
        String order=open(false);
        sql.execute("alter table payment disable trigger check_open");
        sql.execute("alter table payment drop constraint ck_payment_date");
        assertConstraint(assertThrows(DataAccessException.class,
                ()->sql.update(LEGACY_PAYMENT,a,id(order),ownerId)),"ck_payment_shift");
    }

    @Test @Transactional void historicalPaymentOutsideShift() throws Exception {
        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        sql.execute("alter table payment disable trigger check_open");
        sql.execute("alter table payment drop constraint ck_payment_date, drop constraint ck_payment_shift");
        sql.execute("alter table customer_order drop constraint ck_order_closed_day");
        sql.update(LEGACY_PAYMENT,a,id(order),ownerId);
        sql.update("update customer_order set status='CLOSED',closed_by=?,closed_at=clock_timestamp() where id=?",ownerId,id(order));
        var detail=read(order);
        var summary=read("/reports/summary");
        assertTrue(summary.at("/undated/hasClosedOrders").asBoolean());
        assertTrue(summary.at("/undated/hasConfirmedPayments").asBoolean());
        assertEquals("0.00",summary.at("/receipts/appliedAmount").asString());
        assertFalse(call("GET","/reports/summary",other,null,200).at("/undated/hasClosedOrders").asBoolean());
        var payment=detail.get("payments").get(0);
        assertTrue(payment.get("shiftId").isNull());
        assertTrue(payment.get("operationalDate").isNull());
        assertTrue(detail.get("serviceFeeApplied").isNull());
        assertTrue(detail.get("serviceFeePercentage").isNull());
        assertEquals("30.00",detail.get("paidAmount").asString());
        assertEquals("0.00",detail.get("remainingBalance").asString());
        var totals=read(path()).get("totals");
        assertEquals(0,totals.get("paymentCount").asInt());
        assertEquals("0.00",totals.get("expectedAmounts").get("PIX").asString());
    }

    @Test void pendingTableAllowsPartialWithoutOverride() throws Exception {
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        sql.update("update tenant_settings set allow_waiter_close_order=true where tenant_id=?",a);
        var partial=installment(1,"PIX","10.00");
        partial.putAll(Map.of("overridePendingProduction",true,"overrideReason","Viagem"));
        for (String actor:List.of(owner,manager))
            assertEquals("OVERRIDE_NOT_APPLICABLE",code(send(actor,order+"/payments",partial,409)));
        var result=send(waiter,order+"/payments",installment(1,"PIX","10.00"),201);
        assertEquals("CLOSING",result.get("status").asString());
        assertEquals("20.00",result.get("remainingBalance").asString());
        assertThrows(DataAccessException.class,()->sql.update(
                "update customer_order set service_fee_applied=true where id=?",id(order)));
    }

    @Test void publicValidationFields() throws Exception {
        assertTrue(send(owner,ROOT_SHIFT,Map.of("openingFloat","-1.00"),400).get("fields").has("openingFloat"));
        assertTrue(send(owner,path()+"/movements",Map.of("type","DEPOSIT","amount","0.00","reason","Teste"),400)
                .get("fields").has("amount"));
        var totals=json.readTree(read(path()).get("totals").toString()).deepCopy();
        var bad=Map.of("version",0,"expectedTotals",totals,"countedAmounts",counts("-0.00","0.00"));
        assertTrue(send(owner,path()+"/close",bad,400).get("fields").has("countedAmounts"));
        var invalid=totals.toString().replace("\"100.00\"","\"-0.00\"");
        assertTrue(send(owner,path()+"/close",close(json.readTree(invalid)),400).get("fields").has("expectedTotals"));
    }

    @Test void competingOpenings() throws Exception {
        send(owner,path()+"/close",close(read(path()).get("totals")),200);
        var outcomes=new ConcurrentLinkedQueue<String>();
        Callable<Void> openShift=()->{
            var request=org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post(ROOT_SHIFT)
                    .header("Authorization",cashier).header("Idempotency-Key",UUID.randomUUID())
                    .contentType("application/json").content("{\"openingFloat\":\"0.00\"}");
            var response=mvc.perform(request).andReturn().getResponse();
            var body=json.readTree(response.getContentAsByteArray());
            outcomes.add(response.getStatus()+" "+(response.getStatus()==201?body.get("status").asString():code(body)));
            return null;
        };
        queue("tenant",a,openShift,openShift);
        assertEquals(List.of("201 OPEN","409 SHIFT_ALREADY_OPEN"),outcomes.stream().sorted().toList());
    }

    @Test void independentPaymentsShareShift() throws Exception {
        String first=open(false),second=open(false);
        for(String order:List.of(first,second)) send(waiter,order+"/batches",batch(0),201);
        try(var pool=Executors.newVirtualThreadPerTaskExecutor();var gate=dataSource.getConnection()) {
            gate.setAutoCommit(false);
            try(var lock=gate.prepareStatement("select id from customer_order where id=? for update")) {
                lock.setObject(1,id(first));
                assertTrue(lock.executeQuery().next());
                var blocked=pool.submit(()->send(cashier,first+"/payments",pay(1),201));
                try {
                    waiting(1);
                    pool.submit(()->send(manager,second+"/payments",pay(1),201)).get(5,TimeUnit.SECONDS);
                    assertFalse(blocked.isDone());
                    assertEquals(1,count("payment"));
                } finally { gate.rollback(); }
                blocked.get(5,TimeUnit.SECONDS);
            }
        }
        assertEquals(2,read(path()).get("totals").get("paymentCount").asInt());
    }

    @Test void compensatedMovementsAndRollback() throws Exception {
        var before=read(path()).get("totals");
        for(String type:List.of("DEPOSIT","WITHDRAWAL"))
            send(cashier,path()+"/movements",Map.of("type",type,"amount","10.00","reason","Teste"),201);
        var totals=read(path()).get("totals");
        assertEquals(before.get("expectedAmounts"),totals.get("expectedAmounts"));
        assertEquals("RECONCILIATION_CHANGED",code(send(owner,path()+"/close",close(before),409)));
        var key=UUID.randomUUID();
        int records=count("idempotency_record"),events=count("audit_event");
        for(String table:List.of("audit_event","idempotency_record")) {
            var check=table.equals("audit_event")?"action<>'SHIFT_CLOSED'":"response_status is null";
            sql.execute("alter table "+table+" add constraint reject_close check ("+check+") not valid");
            try { send(owner,path()+"/close",close(totals),503,key); }
            finally { sql.execute("alter table "+table+" drop constraint reject_close"); }
            assertEquals("OPEN",read(path()).get("shift").get("status").asString());
            assertEquals(0,count("shift_reconciliation"));
            assertEquals(records,count("idempotency_record"));
            assertEquals(events,count("audit_event"));
        }
        send(owner,path()+"/close",close(totals),200,key);
        assertEquals(4,count("shift_reconciliation"));
    }

    @Test void pizzaAndPaymentRace() throws Exception {
        String product=add(PRODUCT,Map.of("categoryId",cat,"type","PIZZA","destination","KITCHEN","name","Pizza"));
        String size=add(PRODUCT+"/"+product+"/sizes",Map.of("name","Grande","maxFlavors",1));
        String flavor=add(PRODUCT+"/"+product+"/flavors",Map.of("name","Calabresa",
                "prices",List.of(Map.of("sizeId",size,"price","50.00"))));
        var choice=Map.of("sizeId",size,"flavorIds",List.of(flavor),"addonIds",List.of(),"expectedPricingRule","HIGHEST_PRICE");
        var pizza=Map.of("version",1,"items",List.of(Map.of("productId",product,"quantity",1,
                "expectedUnitPrice","50.00","pizza",choice)));
        for(boolean batchWins:List.of(true,false)) {
            String order=open(false);
            send(waiter,order+"/batches",batch(0),201);
            Callable<?> batch=()->send(waiter,order+"/batches",pizza,batchWins?201:409);
            Callable<?> payment=()->send(cashier,order+"/payments",pay(1),batchWins?409:201);
            queue("customer_order",id(order),batchWins?batch:payment,batchWins?payment:batch);
            var detail=read(order);
            assertEquals(batchWins?"80.00":"30.00",detail.get("subtotal").asString());
            assertEquals(batchWins?"OPEN":"CLOSED",detail.get("status").asString());
        }
    }

    @Test void settingsAndBatchLocks() throws Exception {
        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        queue("tenant_settings",a,()->call("PUT",SETTINGS,owner,settings("11.00","05:00",0),200),
                ()->send(cashier,order+"/payments",pay(1),409));
        var body=pay(1);
        body.put("expectedServiceFeePercentage","11.00");
        queue("customer_order",id(order),()->send(cashier,order+"/payments",body,201),
                ()->send(waiter,order+"/batches",batch(1),409));
        assertEquals("CLOSED",read(order).get("status").asString());
    }

    @Test void legacyOnlyReplays() throws Exception {
        String order=open(false);
        for(boolean override:List.of(true,false)) {
            var body=new LinkedHashMap<String,Object>();
            body.put("version",1);
            body.put("method","PIX");
            body.put("receivedAmount","30.00");
            if (override) {
                body.put("overridePendingProduction",true);
                body.put("overrideReason","Viagem");
            }
            var key=UUID.randomUUID();
            assertEquals("PAYMENT_CONTEXT_REQUIRED",code(send(manager,order+"/payments",body,409,key)));
            var original=new LinkedHashMap<>(body);
            if (!override) {
                original.put("overridePendingProduction",null);
                original.put("overrideReason",null);
            }
            String payload="{\"operation\":\"CONFIRM_PAYMENT\",\"target\":\""+id(order)+"\",\"body\":"+json.writeValueAsString(original)+"}";
            sql.update("""
                    insert into idempotency_record(id,tenant_id,actor_id,operation,idempotency_key,request_hash,response_status,response_body)
                    values(gen_random_uuid(),?,?,'CONFIRM_PAYMENT',?,sha256(convert_to(?,'UTF8')),201,'{"status":"CLOSED"}')
                    """,a,managerId,key,payload);
            assertEquals("CLOSED",send(manager,order+"/payments",body,201,key).get("status").asString());
        }
        assertEquals(0,count("payment"));
    }

    @Test void shiftSerialization() throws Exception {
        var movement=Map.of("type","WITHDRAWAL","amount","110.00","reason","Retirada");
        var before=close(read(path()).get("totals"));
        queue("cash_register_shift",shift,()->send(cashier,path()+"/movements",movement,201),
                ()->send(manager,path()+"/close",before,409));
        var after=read(path()).get("totals");
        assertEquals("-10.00",after.get("expectedAmounts").get("CASH").asString());
        queue("cash_register_shift",shift,()->send(owner,path()+"/close",close(after),200),
                ()->send(cashier,path()+"/movements",movement,409));
        assertEquals(4,count("shift_reconciliation"));
        assertEquals(1,count("cash_register_movement"));
    }

    @Test void fourMethodsAcrossShifts() throws Exception {
        var order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        String path=order+"/payments";
        var first=installment(1,"CREDIT_CARD","0.01");
        send(cashier,path,first,201);
        assertEquals("SERVICE_FEE_FROZEN",code(send(owner,path,pay(2),409)));
        var oldShift=shift;
        var initial=read(path()).get("totals");
        send(owner,path()+"/close",close(initial),200);
        shift=UUID.fromString(send(manager,ROOT_SHIFT,Map.of("openingFloat","0.00"),201).get("shiftId").asString());
        assertEquals("SHIFT_CLOSED",code(send(owner,path,Map.of("version",2,"shiftId",oldShift,
                "method","CASH","receivedAmount","1.00"),409)));
        int v=2;
        for(String method:List.of("DEBIT_CARD","PIX","CASH")) {
            var result=send(manager,path,Map.of("version",v,"method",method,"shiftId",shift,
                    "receivedAmount",method.equals("CASH")?"30.00":"1.00"),201);
            assertEquals(++v,result.get("version").asInt());
        }
        assertEquals(4,read(order).get("payments").size());
        assertEquals("CLOSED",read(order).get("status").asString());
        assertEquals("27.99",read(path()).get("totals").get("cashAppliedAmount").asString());
        assertThrows(DataAccessException.class,()->sql.update("update customer_order set status='OPEN',closed_by=null,closed_at=null where id=?",id(order)));
    }

    private int selectCount(String route) throws Exception {
        sql.execute("select pg_stat_statements_reset()");
        read(route);
        int count=sql.queryForObject("""
                select sum(calls) from pg_stat_statements where query ilike 'select %'
                and query not ilike '%pg_stat_statements%'
                """,Integer.class);
        System.out.printf("CD007 %s selects=%d%n",route.startsWith(ROOT_SHIFT)?"report":"detail",count);
        assertTrue(count>0 && count<=(route.startsWith(ROOT_SHIFT)?5:7));
        return count;
    }

    @Test void plans() throws Exception {
        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        sql.execute("create extension if not exists pg_stat_statements");
        int detailQueries=selectCount(order),reportQueries=selectCount(path());
        sql.update("""
                insert into payment(id,tenant_id,order_id,received_by,method,received_amount,applied_amount,shift_id,operational_date)
                select gen_random_uuid(),?,?,?,'PIX',0.01,0.01,?,current_date from generate_series(1,100)
                """,a,id(order),managerId,shift);
        sql.update("""
                insert into cash_register_movement(id,tenant_id,shift_id,created_by,amount,type,reason,occurred_at,operational_date)
                select gen_random_uuid(),?,?,?,1,'DEPOSIT','Teste',now(),current_date from generate_series(1,10000)
                """,a,shift,managerId);
        sql.execute("analyze payment");
        sql.execute("analyze cash_register_movement");
        assertEquals(detailQueries,selectCount(order));
        assertEquals(reportQueries,selectCount(path()));
        for (String query:List.of("select * from payment where tenant_id=? and order_id=? order by confirmed_at,id",
                "select type,count(*),sum(amount) from cash_register_movement where tenant_id=? and shift_id=? group by type")) {
            var plan=sql.queryForList("explain (analyze,buffers) "+query,String.class,a,query.contains("payment")?id(order):shift);
            plan.stream().filter(l->!l.contains("Cond:")&&!l.contains("Filter:")).forEach(l->System.out.println("CD007 "+l));
        }
        assertEquals(100,read(order).get("payments").size());
        assertEquals(10000,read(path()).get("totals").get("movementCount").asInt());
    }
}
