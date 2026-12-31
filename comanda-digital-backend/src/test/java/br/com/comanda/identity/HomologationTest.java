package br.com.comanda.identity;

import java.util.*;
import java.util.concurrent.*;
import java.time.*;
import java.time.temporal.IsoFields;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.system.CapturedOutput;
import static org.junit.jupiter.api.Assertions.*;

@Timeout(180)
class HomologationTest extends OrderingFixture {
    @Override boolean seedShift() { return false; }

    record Store(UUID tenant,String first,String second,String cook,String till,String supervisor,
                 UUID register,String product,List<String> tables) {}

    Store prepare(UUID tenant,String admin) throws Exception {
        String category=call("POST",CAT,admin,Map.of("name","Bebidas"),201).get("id").asString();
        String product=call("POST",PRODUCT,admin,product(category,"6.00"),201).get("id").asString();
        List<String> tables=new ArrayList<>();
        for(int i=1;i<=12;i++) tables.add(call("POST",TABLE,admin,Map.of("label","T"+i,"capacity",4),201).get("id").asString());
        String till=token(account(tenant,"CASHIER"));
        UUID register=UUID.fromString(send(till,"/cash-register/shifts",
                Map.of("openingFloat","100.00"),201).get("shiftId").asString());
        return new Store(tenant,token(account(tenant,"WAITER")),token(account(tenant,"WAITER")),
                token(account(tenant,"KITCHEN")),till,token(account(tenant,"MANAGER")),register,product,tables);
    }

    String root(Store s,int i) throws Exception {
        return ROOT+"/"+send(i%2==0?s.first:s.second,ROOT,i<10?
                Map.of("serviceType","TABLE","tableId",s.tables.get(i)):COUNTER,201).get("orderId").asString();
    }

    Object drink(Store s) { return Map.of("version",0,"items",List.of(line(s.product,"6.00",1))); }
    void cycle(Store s,String order,String actor) throws Exception {
        String item=send(actor,order+"/batches",drink(s),201).at("/itemIds/0").asString();
        send(s.cook,advance(item),stage(0),200);
        send(s.cook,advance(item),stage(1),200);
        var charge=installment(1,"PIX","6.00");
        charge.put("shiftId",s.register);
        send(s.till,order+"/payments",charge,201);
    }

    long deadlocks() {
        return sql.queryForObject("select deadlocks from pg_stat_database where datname=current_database()",Long.class);
    }

    @Test void overlappingStores() throws Exception {
        long before=deadlocks();
        var stores=List.of(prepare(a,owner),prepare(b,other));
        try(var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            for(int round=1;round<=3;round++) {
                var barrier=new CyclicBarrier(6);
                var tasks=new ArrayList<Future<long[]>>();
                for(var s:stores) for(int role=0;role<3;role++) {
                    int lane=role;
                    tasks.add(pool.submit(()->{
                        barrier.await(10,TimeUnit.SECONDS);
                        long start=System.nanoTime();
                        for(int i=0;i<6;i++) {
                            if(lane==2) call("GET","/reports/summary",s.supervisor,null,200);
                            else cycle(s,root(s,2*i+lane),lane==0?s.first:s.second);
                        }
                        return new long[]{start,System.nanoTime()};
                    }));
                }
                long latest=0,earliest=Long.MAX_VALUE;
                for(var f:tasks) {
                    var interval=f.get(60,TimeUnit.SECONDS);
                    latest=Math.max(latest,interval[0]);
                    earliest=Math.min(earliest,interval[1]);
                }
                assertTrue(earliest>latest);
                for(var s:stores) assertEquals(round*7200,sql.queryForObject(
                        "select sum(applied_amount)*100 from payment where tenant_id=?",Integer.class,s.tenant));
                System.out.printf("round=%d overlap_ms=%d per_store=12 orders,24 advances,12 payments,6 reports%n",round,(earliest-latest)/1000000);
            }
            for(var s:stores) {
                var peer=stores.get(s==stores.getFirst()?1:0);
                String held=root(s,10),local=root(s,11),remote=root(peer,10);
                call("GET",held,peer.supervisor,null,404);
                try(var c=dataSource.getConnection()) {
                    c.setAutoCommit(false);
                    try(var q=c.prepareStatement("select id from customer_order where id=? for update")) {
                        q.setObject(1,id(held));
                        assertTrue(q.executeQuery().next());
                        var blocked=pool.submit(()->send(s.first,held+"/batches",drink(s),201));
                        waiting(1);
                        send(s.second,local+"/batches",drink(s),201);
                        cycle(peer,remote,peer.first);
                        assertFalse(blocked.isDone());
                        c.rollback();
                        blocked.get(10,TimeUnit.SECONDS);
                    }
                }
            }
        }
        assertEquals(before,deadlocks());
    }

    @Test void competingDestinations() throws Exception {
        long baseline=deadlocks();
        var s=prepare(a,owner);
        for(int round=0;round<2;round++) {
            int offset=3*round;
            String first=root(s,offset),second=root(s,offset+1);
            String destination=s.tables.get(offset+2);
            var one=Map.of("version",0,"fromTableId",s.tables.get(offset),"toTableId",destination,
                    "expectedFromLabel","T"+(offset+1),"expectedToLabel","T"+(offset+3));
            var two=Map.of("version",0,"fromTableId",s.tables.get(offset+1),"toTableId",destination,
                    "expectedFromLabel","T"+(offset+2),"expectedToLabel","T"+(offset+3));
            boolean openingWins=round==0;
            Callable<?> open=()->send(s.supervisor,ROOT,Map.of("serviceType","TABLE","tableId",destination),openingWins?201:409);
            Callable<?> left=()->send(s.first,first+"/transfers",one,409);
            Callable<?> right=()->send(s.second,second+"/transfers",two,openingWins?409:201);
            queue("dining_table",UUID.fromString(destination),openingWins?open:right,left,openingWins?right:open);
            assertEquals(1,sql.queryForObject("select count(*) from customer_order where table_id=? and status='OPEN'",
                    Integer.class,UUID.fromString(destination)));
            assertEquals(s.tables.get(offset),read(first).get("tableId").asString());
            assertEquals(openingWins?s.tables.get(offset+1):destination,read(second).get("tableId").asString());
            assertEquals(round,count("table_transfer"));
        }
        assertEquals(baseline,deadlocks());
    }

    @Test void settlementVersusClose() throws Exception {
        long baseline=deadlocks();
        for(boolean paymentFirst:List.of(false,true)) {
            var register=send(cashier,"/cash-register/shifts",Map.of("openingFloat","100.00"),201);
            shift=UUID.fromString(register.get("shiftId").asString());
            String path="/cash-register/shifts/"+shift;
            String order=open(false);
            send(waiter,order+"/batches",batch(0),201);
            var totals=read(path).get("totals");
            var body=Map.of("version",0,"expectedTotals",totals,"countedAmounts",totals.get("expectedAmounts"));
            Callable<?> close=()->{
                var result=send(manager,path+"/close",body,paymentFirst?409:200);
                if(paymentFirst) assertEquals("RECONCILIATION_CHANGED",code(result));
                return result;
            };
            Callable<?> payment=()->{
                var result=send(cashier,order+"/payments",pay(1),paymentFirst?201:409);
                if(!paymentFirst) assertEquals("SHIFT_CLOSED",code(result));
                return result;
            };
            queue("cash_register_shift",shift,paymentFirst?payment:close,paymentFirst?close:payment);
            assertEquals(paymentFirst?"CLOSED":"OPEN",read(order).get("status").asString());
            assertEquals(paymentFirst?1:0,count("payment"));
            assertEquals(4,count("shift_reconciliation"));
        }
        assertEquals(baseline,deadlocks());
    }

    @Test void timeoutAndReplay(CapturedOutput logs) throws Exception {
        var order=open(false);
        var key=UUID.randomUUID();
        var marker="CD10-"+UUID.randomUUID();
        var body=Map.of("version",0,"items",List.of(Map.of("productId",coffee,"quantity",1,
                "expectedUnitPrice","6.00","notes",marker)));
        var path=order+"/batches";
        try(var c=dataSource.getConnection();var q=c.prepareStatement("select id from customer_order where id=? for update")) {
            c.setAutoCommit(false);
            q.setObject(1,id(order));
            assertTrue(q.executeQuery().next());
            long start=System.nanoTime();
            assertEquals("UNAVAILABLE",code(send(waiter,path,body,503,key)));
            assertTrue(System.nanoTime()-start>=7_000_000_000L);
            c.rollback();
        }
        assertEquals(0,count("order_batch"));
        assertEquals(0,sql.queryForObject("select count(*) from idempotency_record where idempotency_key=?",Integer.class,key));
        assertEquals(send(waiter,path,body,201,key),send(waiter,path,body,201,key));
        assertEquals(1,count("order_batch"));
        for(String value:List.of(marker,waiter,secret,password)) assertFalse(logs.getAll().contains(value));
    }

    LocalDateTime now() {
        return sql.queryForObject("select clock_timestamp() at time zone 'America/Manaus'",LocalDateTime.class);
    }

    @Test void minuteBoundary() throws Exception {

        String order=open(false);
        send(waiter,order+"/batches",batch(0),201);
        var cut=now().plusSeconds(91).withSecond(0).withNano(0);
        sql.update("update tenant_settings set business_day_start=? where tenant_id=?",cut.toLocalTime(),a);
        sql.update("insert into cash_register_shift(id,tenant_id,opened_by,opened_at,opening_float,operational_date) values(?,?,?,clock_timestamp(),100,?)",shift,a,managerId,cut.toLocalDate().minusDays(1));
        send(cashier,order+"/payments",installment(1,"PIX","10.00"),201);
        assertTrue(now().isBefore(cut));
        while(now().isBefore(cut)) Thread.sleep(250);
        send(cashier,order+"/payments",Map.of("version",2,"method","CASH","receivedAmount","20.00","shiftId",shift),201);
        var next=cut.toLocalDate();
        var d=next.minusDays(1);
        check("?date="+d,"0.00","10.00");
        check("?date="+next,"30.00","20.00");
        if(d.getYear()==next.getYear()) {
            String period=d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)==next.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
                    ?"WEEK":d.getMonth()==next.getMonth()?"MONTH":"YEAR";
            check("?period="+period+"&date="+d,"30.00","30.00");
        }
    }

    void check(String filter,String sales,String receipts) throws Exception {
        var summary=read("/reports/summary"+filter);
        assertEquals(sales,summary.at("/sales/total").asString());
        assertEquals(receipts,summary.at("/receipts/appliedAmount").asString());
        for(String report:List.of("products","orders","shifts","cancellations")) {
            int expected=switch(report) {
                case "products" -> sales.equals("0.00")?0:2;
                case "orders" -> sales.equals("0.00")?0:1;
                case "shifts" -> receipts.equals("20.00")?0:1;
                default -> 0;
            };
            assertEquals(expected,read("/reports/"+report+filter).get("totalElements").asInt(),report);
        }
    }
}
