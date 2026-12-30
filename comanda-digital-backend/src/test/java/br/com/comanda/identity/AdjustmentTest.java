package br.com.comanda.identity;

import br.com.comanda.ordering.Quantities;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.boot.test.system.CapturedOutput;
import java.util.concurrent.Callable;
import org.junit.jupiter.api.*;
import org.springframework.dao.DataAccessException;
import tools.jackson.databind.JsonNode;
import static org.junit.jupiter.api.Assertions.*;

class AdjustmentTest extends OrderingFixture {
    String line(String order,int quantity) throws Exception {
        return send(waiter,order+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",quantity))),201)
                .get("itemIds").get(0).asString();
    }
    String cancel(String item) { return ROOT+"/items/"+item+"/cancellations"; }
    Map<String,Object> request(String order,int version,int itemVersion,int quantity) {
        return new HashMap<>(Map.of("orderId",id(order),"orderVersion",version,"itemVersion",itemVersion,
                "reason","Erro de digitação","quantity",quantity,"deliveredException",false));
    }
    Map<String,Object> decision(String order,String item,int version,int itemVersion,boolean approve) {
        var d=new HashMap<String,Object>(Map.of("orderId",id(order),"itemId",item,"orderVersion",version,
                "itemVersion",itemVersion,"version",0,"decision",approve?"APPROVE":"REJECT"));
        if (!approve) d.put("decisionReason","Manter");
        return d;
    }
    String path(JsonNode result) {
        return "/cancellations/"+result.get("request").get("requestId").asString()+"/decision";
    }
    Map<String,Object> move(String from,String to,String label,String next,int v) {
        return Map.of("version",v,"fromTableId",from,"toTableId",to,"expectedFromLabel",label,"expectedToLabel",next);
    }
    String destination() throws Exception { return add(TABLE,Map.of("label","12","capacity",4)); }

    private Object pizzaBatch() throws Exception {
        String product=add(PRODUCT,Map.of("categoryId",cat,"type","PIZZA","destination","KITCHEN","name","Pizza"));
        String root=PRODUCT+"/"+product;
        String size=add(root+"/sizes",Map.of("name","Grande","maxFlavors",2));
        String flavor=add(root+"/flavors",Map.of("name","Calabresa","prices",List.of(Map.of("sizeId",size,"price","50.00"))));
        String addon=add(root+"/options",Map.of("name","Bacon","kind","ADDON","prices",List.of(Map.of("sizeId",size,"price","4.00"))));
        var choice=Map.of("sizeId",size,"flavorIds",List.of(flavor),"addonIds",List.of(addon),"expectedPricingRule","HIGHEST_PRICE");
        return Map.of("version",0,"items",List.of(Map.of("productId",product,"quantity",3,"pizza",choice,
                "expectedUnitPrice","54.00","notes","Sem cebola")));
    }

    private void assertOperational(JsonNode node) {
        if (node.isObject()) {
            for (String field:node.propertyNames()) {
                assertFalse(field.matches("(?i).*(price|pricing|subtotal|total|payment|amount|balance|fee|reason|author|actor|by|byName|userId|cost|discount).*"),field);
                assertOperational(node.get(field));
            }
        } else if (node.isArray()) node.forEach(this::assertOperational);
    }

    @Test void pizzaBatchWinsTransferAndKeepsSnapshotsAfterTwoApprovals() throws Exception {
        String order=open(true),to=destination();
        var batch=pizzaBatch();
        queue("customer_order",id(order),()->send(manager,order+"/batches",batch,201),
                ()->send(waiter,order+"/transfers",move(table,to,"01","12",0),409));
        assertEquals(0,count("table_transfer"));
        var original=read(order).get("items").get(0);
        var unit=new BigDecimal(original.get("unitPrice").asString());
        assertEquals(new BigDecimal("54.00"),unit);
        String item=original.get("itemId").asString();
        for(int n=1;n<=2;n++) {
            int version=2*n-1;
            var result=send(waiter,cancel(item),request(order,version,version-1,n),201);
            var panel=read("/cancellations").get("items").get(0);
            assertEquals("PIZZA",panel.get("itemType").asString());
            assertEquals("Sem cebola",panel.get("notes").asString());
            var pizza=panel.get("pizza");
            assertEquals("Calabresa",pizza.get("flavors").get(0).get("name").asString());
            assertEquals("Bacon",pizza.get("options").get(0).get("name").asString());
            assertOperational(pizza);
            var card=read("/kitchen/items").get("items").get(0);
            assertOperational(card);
            assertEquals(pizza,card.get("pizza"));
            send(manager,path(result),decision(order,item,version+1,version,true),200);
            var detail=read(order);
            var line=detail.get("items").get(0);
            int remaining=n==1?2:0;
            assertEquals(remaining,line.get("validQuantity").asInt());
            assertEquals(original.get("pizza"),line.get("pizza"));
            assertEquals("162.00",line.get("totalPrice").asString());
            assertEquals(unit.multiply(BigDecimal.valueOf(remaining)).toPlainString(),line.get("validTotalPrice").asString());
            assertEquals(line.get("validTotalPrice"),detail.get("subtotal"));
        }
        assertEquals(0,read("/kitchen/items").get("totalElements").asInt());
    }

    @Test void decisionInvalidatesWaitingPaymentBeforeShiftCloses() throws Exception {
        String order=open(false),item=line(order,3);
        var pending=send(waiter,cancel(item),request(order,1,0,1),201);
        String register="/cash-register/shifts/"+shift;
        var totals=read(register).get("totals");
        var close=Map.of("version",0,"expectedTotals",totals,"countedAmounts",totals.get("expectedAmounts"));
        // A parcela retém SHARE no turno enquanto espera a raiz atrás da decisão.
        queue("customer_order",id(order),
                ()->send(manager,path(pending),decision(order,item,2,1,true),200),
                ()->{ assertEquals("STALE_VERSION",code(send(cashier,order+"/payments",installment(2,"PIX","18.00"),409))); return null; },
                ()->send(owner,register+"/close",close,200));
        assertEquals(0,count("payment"));
        assertEquals("12.00",read(order).get("subtotal").asString());
        assertEquals("CLOSED",read(register).get("shift").get("status").asString());
        assertEquals("SHIFT_CLOSED",code(send(cashier,order+"/payments",installment(3,"PIX","12.00"),409)));
    }

    @Test void auditAndOperationalPrivacy(CapturedOutput output) throws Exception {
        String order=open(true),to=destination();
        String item=send(waiter,order+"/batches",pizzaBatch(),201).get("itemIds").get(0).asString();
        String transferReason="move-"+UUID.randomUUID(),reason="request-"+UUID.randomUUID(),refusal="reject-"+UUID.randomUUID();
        var transfer=new HashMap<>(move(table,to,"01","12",1));
        transfer.put("reason",transferReason);
        send(owner,order+"/transfers",transfer,201);
        var body=request(order,2,0,1);
        body.put("reason",reason);
        var pending=send(waiter,cancel(item),body,201);
        assertOperational(call("GET","/kitchen/items",kitchen,null,200).get("items").get(0));
        var rejection=decision(order,item,3,1,false);
        rejection.put("decisionReason",refusal);
        send(manager,path(pending),rejection,200);
        send(kitchen,advance(item),Map.of("version",2,"productionStatus","IN_PROGRESS"),200);
        send(kitchen,advance(item),stage(3),200);
        body=request(order,4,4,1);
        body.put("reason",reason);
        pending=send(waiter,cancel(item),body,201);
        var ready=call("GET",ROOT+"/ready-items",waiter,null,200).get("items").get(0);
        assertOperational(ready);
        assertEquals(1,ready.get("pendingCancellation").get("quantity").asInt());
        send(manager,path(pending),decision(order,item,5,5,true),200);
        var rows=sql.queryForList("""
                select action,reason,changes::text as changes from audit_event where tenant_id=?
                and action in ('TABLE_TRANSFERRED','CANCELLATION_REQUESTED','CANCELLATION_REJECTED','CANCELLATION_APPROVED')
                """,a);
        var actions=rows.stream().map(r->r.get("action")).toList();
        assertEquals(5,actions.size());
        assertEquals(2,Collections.frequency(actions,"CANCELLATION_REQUESTED"));
        assertTrue(actions.containsAll(List.of("TABLE_TRANSFERRED","CANCELLATION_REJECTED","CANCELLATION_APPROVED")));
        for(var row:rows) {
            String expected=switch((String)row.get("action")) {
                case "TABLE_TRANSFERRED" -> transferReason;
                case "CANCELLATION_REQUESTED" -> reason;
                case "CANCELLATION_REJECTED" -> refusal;
                default -> null;
            };
            assertEquals(expected,row.get("reason"));
            String changes=(String)row.get("changes");
            assertFalse(changes.toLowerCase(Locale.ROOT).contains("reason"));
            for(String value:List.of(reason,refusal,transferReason)) {
                assertFalse(changes.contains(value));
                assertFalse(output.getAll().contains(value));
            }
        }
    }

    @Test void historicalLoad() throws Exception {
        String order=open(false);
        sql.execute("create extension if not exists pg_stat_statements");
        for(int n=0;n<22;n++) send(waiter,order+"/batches",Map.of("version",n,
                "items",Collections.nCopies(50,line(coffee,"6.00",1))),201);
        sql.update("""
                insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                  requested_by,requested_at,version)
                select gen_random_uuid(),tenant_id,id,1,'Erro','REQUESTED',false,?,now(),0 from order_item where tenant_id=?
                """,managerId,a);
        sql.update("""
                update cancellation_request set status='APPROVED',version=1,decided_by=?,decided_at=clock_timestamp(),decided_operational_date=current_date
                where tenant_id=? and id in (select id from cancellation_request where tenant_id=? limit 1000)
                """,managerId,a,a);
        sql.execute("analyze cancellation_request");
        sql.execute("analyze order_item");
        for(String route:List.of("/kitchen/items","/cancellations","/cancellations?bucket=HISTORY")) {
            for(int size:List.of(1,100)) {
                String url=route+(route.contains("?")?"&":"?")+"size="+size;
                sql.execute("select pg_stat_statements_reset()");
                var page=read(url);
                assertEquals(size,page.get("items").size());
                int calls=sql.queryForObject("""
                        select sum(calls) from pg_stat_statements where (query ilike 'select %' or query ilike 'with %')
                        and query not ilike '%pg_stat_statements%'
                        """,Integer.class);
                assertEquals(3,calls);
                long[] times=new long[20];
                for(int i=0;i<times.length;i++) {
                    long start=System.nanoTime();
                    read(url);
                    times[i]=(System.nanoTime()-start)/1000;
                }
                Arrays.sort(times);
                System.out.printf("CD008 %s calls=%d bytes=%d p95_us=%d%n",url,calls,json.writeValueAsBytes(page).length,times[18]);
            }
        }
        for (String query:List.of("select count(*) from order_item i "+Quantities.JOIN+
                " where i.tenant_id=? and i.production_status in ('PENDING','IN_PROGRESS') and q.valid>0",
                "select id from cancellation_request where tenant_id=? and status='REQUESTED' order by requested_at,id limit 100",
                "select id from cancellation_request where tenant_id=? and status in ('APPROVED','REJECTED') order by decided_at desc,id desc limit 100")) {
            System.out.println("CD008 plan "+query.replace('\n',' '));
            sql.queryForList("explain (analyze,buffers) "+query,String.class,a)
                    .forEach(s->System.out.println("CD008 "+s.replace(a.toString(),"<tenant>")));
        }
    }

    @Test void reference() throws Exception {
        String order=open(true),item=line(order,3),to=destination();
        var key=UUID.randomUUID();
        var transfer=move(table,to,"01","12",1);
        send(kitchen,order+"/transfers",transfer,403);
        send(other,order+"/transfers",transfer,404);
        send(waiter,order+"/transfers",move(table,table,"01","01",1),400);
        send(waiter,order+"/transfers",move(table,to,"X","12",1),409);
        var moved=send(owner,order+"/transfers",transfer,201,key);
        assertEquals("Ana",moved.get("transferredByName").asString());
        open(true);
        send(kitchen,advance(item),stage(0),200);
        var body=request(order,2,1,1);
        var result=send(waiter,cancel(item),body,201,key);
        assertEquals("CANCELLATION_PENDING",code(send(kitchen,advance(item),stage(1),409)));
        assertEquals("CANCELLATION_PENDING",code(send(manager,order+"/payments",override(2),409)));
        var card=read("/kitchen/items").get("items").get(0);
        assertEquals("12",card.get("tableLabel").asString());
        assertEquals(1,card.get("pendingCancellation").get("quantity").asInt());
        assertEquals("18.00",read(order).get("subtotal").asString());
        assertFalse(read(order).get("canReceive").asBoolean());
        var panel=read("/cancellations").get("items").get(0);
        assertEquals(result.get("request"),panel.get("request"));
        assertFalse(panel.has("pizza"));
        var approve=decision(order,item,3,2,true);
        var approved=send(manager,path(result),approve,200,key);
        assertEquals(2,approved.get("validQuantity").asInt());
        assertEquals("12.00",read(ROOT).get("items").get(0).get("subtotal").asString());
        send(kitchen,advance(item),stage(3),200);
        send(cashier,order+"/payments",installment(4,"PIX","12.00"),201);
        assertEquals(result,send(waiter,cancel(item),body,201,key));
        assertEquals(approved,send(manager,path(result),approve,200,key));
        assertEquals(moved,send(owner,order+"/transfers",transfer,201,key));
        sql.update("update user_account set active=false where id=?",ownerId);
        var detail=call("GET",order,cashier,null,200);
        assertEquals(moved,detail.get("transfers").get(0));
        assertEquals("18.00",detail.get("items").get(0).get("totalPrice").asString());
        assertEquals("12.00",detail.get("subtotal").asString());
        assertEquals(1,count("cancellation_request"));
        assertEquals(1,count("table_transfer"));
    }

    @Test void validationAndHistory() throws Exception {
        String order=open(false),item=line(order,999),path=cancel(item);
        var body=request(order,1,0,998);
        for (String role:List.of(cashier,kitchen)) send(role,path,body,403);
        for (String role:List.of(cashier,kitchen,waiter)) call("GET","/cancellations",role,null,403);
        for (String suffix:List.of("?bucket=x","?page=0&page=1","?size=101","?extra=x"))
            call("GET","/cancellations"+suffix,manager,null,400);
        send(other,path,body,404);
        send(waiter,path,body,400,new UUID(0,0));
        for (String reason:List.of(" x","x ","x\ny","x".repeat(251))) {
            var bad=new HashMap<>(body);
            bad.put("reason",reason);
            send(waiter,path,bad,400);
        }
        var result=send(owner,path,body,201);
        send(waiter,path,body,409);
        String insert="""
                insert into cancellation_request(id,tenant_id,order_item_id,quantity,reason,status,delivered_exception,
                  requested_by,requested_at,version) values(gen_random_uuid(),?,?,?,?,'REQUESTED',false,?,now(),0)
                """;
        assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),1,"x",managerId));
        for (String assignment:List.of("quantity=1","reason='Novo'","requested_at=clock_timestamp()","status='APPROVED'",
                "status='REJECTED',version=1,decided_at=now(),decided_by=requested_by",
                "status='APPROVED',version=1,decided_at=requested_at-interval '1 day',decided_by=requested_by"))
            assertThrows(DataAccessException.class,()->sql.update("update cancellation_request set "+assignment+" where tenant_id=?",a));
        send(manager,path(result),decision(order,item,2,1,false),200);
        for (int n:List.of(0,1000))
            assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),n,"x",managerId));
        for (String reason:List.of(""," x","x ","x\ny"))
            assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),1,reason,managerId));
        UUID alien=account(b,"OWNER");
        assertThrows(DataAccessException.class,()->sql.update(insert,a,UUID.fromString(item),1,"x",alien));
        for (String statement:List.of("update cancellation_request set status=status","update table_transfer set reason=null",
                "delete from table_transfer","truncate table_transfer","delete from cancellation_request","truncate cancellation_request"))
            assertThrows(DataAccessException.class,()->sql.execute(statement));
        for(int n=0;n<2;n++) {
            int v=3+n*2;
            var r=send(waiter,path,request(order,v,v-1,n==0?998:1),201);
            send(manager,path(r),decision(order,item,v+1,v,true),200);
        }
        assertEquals(0,read("/kitchen/items").get("totalElements").asInt());
        assertEquals(3,read("/cancellations?bucket=HISTORY").get("totalElements").asInt());
        send(waiter,order+"/closing",rev(7),409);
        send(cashier,order+"/payments",pay(7),409);
        send(waiter,order+"/cancel",Map.of("version",7,"reason","Sem consumo"),200);
    }

    @Test void transferRaces() throws Exception {
        String order=open(true),to=destination(),path=order+"/transfers";
        var body=move(table,to,"01","12",0);
        String second=ROOT+"/"+send(owner,ROOT,Map.of("serviceType","TABLE","tableId",to),201).get("orderId").asString();
        queue("dining_table",UUID.fromString(Collections.min(List.of(table,to))),
                ()->send(owner,path,body,409),()->send(waiter,second+"/transfers",move(to,table,"12","01",0),409));
        send(owner,second+"/cancel",Map.of("version",0,"reason","Livre"),200);
        queue("dining_table",UUID.fromString(table),()->send(waiter,path,body,201),
                ()->assertTransition(send(owner,order+"/cancel",Map.of("version",0,"reason","Corrida"),409)));
        assertEquals(1,count("table_transfer"));
        assertEquals(to,read(order).get("tableId").asString());
    }

    String assertTransition(JsonNode error) {
        assertEquals("INVALID_TRANSITION",code(error));
        return code(error);
    }

    @Test void twoReservationsAndClosing() throws Exception {
        String order=open(true);
        var ids=send(waiter,order+"/batches",batch(0),201).get("itemIds");
        String first=ids.get(0).asString(),second=ids.get(1).asString();
        var r1=send(waiter,cancel(first),request(order,1,0,2),201);
        var r2=send(waiter,cancel(second),request(order,2,0,1),201);
        send(waiter,order+"/closing",rev(3),200);
        for(int v=4;v<=5;v++) {
            assertEquals("CANCELLATION_PENDING",code(send(manager,order+"/payments",override(v),409)));
            send(owner,path(v==4?r1:r2),decision(order,v==4?first:second,v,1,true),200);
        }
        assertEquals("CLOSING",read(order).get("status").asString());
        assertEquals("0.00",read(order).get("subtotal").asString());
        send(manager,order+"/cancel",Map.of("version",6,"reason","Sem consumo"),200);
        open(true);
    }

    @Test void destinationAndImmutableLabels() throws Exception {
        String order=open(true),to=destination(),from=add(TABLE,Map.of("label","11","capacity",2));
        String otherOrder=ROOT+"/"+send(manager,ROOT,Map.of("serviceType","TABLE","tableId",from),201).get("orderId").asString();
        queue("dining_table",UUID.fromString(to),
                ()->send(waiter,order+"/transfers",move(table,to,"01","12",0),201),
                ()->send(manager,otherOrder+"/transfers",move(from,to,"11","12",0),409));
        call("PUT",TABLE+"/"+to,manager,Map.of("label","13","capacity",4,"version",0),200);
        var detail=read(order);
        assertEquals("13",detail.get("tableLabel").asString());
        assertEquals("12",detail.get("transfers").get(0).get("toLabel").asString());
        call("PATCH",TABLE+"/"+table+"/status",manager,state(false,0),200);
        assertEquals("TABLE_INACTIVE",code(send(waiter,order+"/transfers",move(to,table,"13","01",1),409)));
        String counter=open(false);
        assertTransition(send(waiter,counter+"/transfers",move(from,to,"11","13",0),409));
    }

    @Test void concurrentRequestsAndOldAdvance() throws Exception {
        String order=open(false),item=line(order,3);
        var body=request(order,1,0,1);
        queue("customer_order",id(order),()->send(waiter,cancel(item),body,201),()->send(manager,cancel(item),body,409));
        var row=read("/cancellations").get("items").get(0);
        queue("order_item",UUID.fromString(item),()->send(manager,path(row),decision(order,item,2,1,false),200),
                ()->send(kitchen,advance(item),stage(0),409));
        send(kitchen,advance(item),Map.of("version",2,"productionStatus","IN_PROGRESS"),200);
        var r=send(waiter,cancel(item),request(order,3,3,1),201);
        queue("customer_order",id(order),()->send(manager,path(r),decision(order,item,4,4,true),200),
                ()->send(cashier,order+"/payments",installment(4,"PIX","12.00"),409));
        assertEquals(0,count("payment"));
    }

    @Test void transferAgainstTableWriters() throws Exception {
        String order=open(true),to=destination();
        var command=move(table,to,"01","12",0);
        queue("dining_table",UUID.fromString(to),
                ()->send(waiter,order+"/transfers",command,201),
                ()->send(manager,ROOT,Map.of("serviceType","TABLE","tableId",to),409),
                ()->call("PATCH",TABLE+"/"+to+"/status",owner,state(false,0),409),
                ()->call("PUT",TABLE+"/"+to,manager,Map.of("version",0,"label","13","capacity",4),200));
        assertEquals("13",read(order).get("tableLabel").asString());
        assertEquals(1,count("customer_order"));
    }

    @Test void transferAgainstCheckoutAndBill() throws Exception {
        String order=open(true),to=destination();
        send(waiter,order+"/batches",batch(0),201);
        queue("dining_table",UUID.fromString(table),
                ()->send(waiter,order+"/transfers",move(table,to,"01","12",1),201),
                ()->assertTransition(send(cashier,order+"/closing",rev(1),409)),
                ()->assertTransition(send(manager,order+"/payments",override(1),409)));
        assertEquals(0,count("payment"));
        assertEquals("OPEN",read(order).get("status").asString());
    }

    @Test void zeroedPreparationIsNotAnOverride() throws Exception {
        String order=open(true);
        var items=send(waiter,order+"/batches",batch(0),201).get("itemIds");
        String first=items.get(0).asString(),second=items.get(1).asString();
        var r=send(waiter,cancel(first),request(order,1,0,2),201);
        send(manager,path(r),decision(order,first,2,1,true),200);
        send(kitchen,advance(second),stage(0),200);
        send(kitchen,advance(second),stage(1),200);
        send(cashier,order+"/payments",installment(3,"PIX","18.00"),201);
        assertEquals(0,sql.queryForObject("select count(*) from audit_event where tenant_id=? and action='CLOSING_OVERRIDDEN'",Integer.class,a));
        assertEquals("CLOSED",read(order).get("status").asString());
    }

    @Test void productionRaces() throws Exception {
        for (boolean ready:List.of(false,true)) for (boolean pauseFirst:List.of(false,true)) {
            String order=open(false),item=line(order,3);
            if (ready) {
                send(kitchen,advance(item),stage(0),200);
                send(kitchen,advance(item),stage(1),200);
            }
            int version=ready?2:0;
            Callable<?> pause=()->send(waiter,cancel(item),request(order,1,version,1),
                    pauseFirst?201:ready?403:409);
            Callable<?> progress=()->ready?send(waiter,ROOT+"/items/"+item+"/deliver",rev(2),pauseFirst?409:200)
                    :send(kitchen,advance(item),stage(0),pauseFirst?409:200);
            queue("order_item",UUID.fromString(item),pauseFirst?pause:progress,pauseFirst?progress:pause);
            if (!pauseFirst&&ready) {
                var exceptional=request(order,1,3,2);
                send(manager,cancel(item),exceptional,409);
                exceptional.put("deliveredException",true);
                send(waiter,cancel(item),exceptional,403);
                var approved=send(manager,cancel(item),exceptional,201);
                assertEquals(1,approved.get("validQuantity").asInt());
                send(cashier,order+"/payments",installment(2,"PIX","6.00"),201);
                send(waiter,cancel(item),request(order,1,3,1),403);
            }
        }
    }

    @Test void paymentAndDecisionRaces() throws Exception {
        for(boolean first:List.of(false,true)) {
            String order=open(false),item=line(order,3);
            Callable<?> pause=()->send(waiter,cancel(item),request(order,1,0,1),first?201:409);
            Callable<?> payment=()->send(cashier,order+"/payments",installment(1,"PIX","1.00"),first?409:201);
            queue("customer_order",id(order),first?pause:payment,first?payment:pause);
            if (!first) {
                assertEquals("ORDER_HAS_PAYMENTS",code(send(manager,cancel(item),request(order,2,0,1),409)));
                continue;
            }
            String path="/cancellations/"+read("/cancellations").get("items").get(0).get("request").get("requestId").asString()+"/decision";
            queue("customer_order",id(order),()->send(manager,path,decision(order,item,2,1,true),200),
                    ()->send(owner,path,decision(order,item,2,1,false),409));
            assertEquals("12.00",read(order).get("subtotal").asString());
        }
    }

    @Test void intentIncludesTargetAndEveryField() throws Exception {
        String order=open(true),item=line(order,3),to=destination();
        var transfer=move(table,to,"01","12",1);
        var original=sendAndVary(order+"/transfers",transfer,201);
        assertEquals(2,original.get("orderVersion").asInt());
        var result=sendAndVary(cancel(item),request(order,2,0,1),201);
        var rejection=decision(order,item,3,1,false);
        sendAndVary(path(result),rejection,200);
        sql.update("update user_account set active=false,auth_version=auth_version+1 where id=?",managerId);
        send(manager,order+"/transfers",transfer,401,replayKeys.get(order+"/transfers"));
        send(manager,cancel(item),request(order,2,0,1),401,replayKeys.get(cancel(item)));
        send(manager,path(result),rejection,401,replayKeys.get(path(result)));
        assertEquals(1,count("table_transfer"));
        assertEquals(1,count("cancellation_request"));
    }

    private final Map<String,UUID> replayKeys=new HashMap<>();

    JsonNode sendAndVary(String path,Map<String,Object> body,int status) throws Exception {
        UUID key=UUID.randomUUID();
        replayKeys.put(path,key);
        var original=send(manager,path,body,status,key);
        var fields=new HashSet<>(body.keySet());
        if (path.endsWith("/transfers")) fields.add("reason");
        for (String field:fields) {
            var changed=new HashMap<>(body);
            if (field.equals("decision")) {
                changed.put("decision","APPROVE");
                changed.remove("decisionReason");
            } else if (field.endsWith("Id")) changed.put(field,UUID.randomUUID());
            else if (field.equals("deliveredException")) changed.put(field,true);
            else if (body.get(field) instanceof Integer value) changed.put(field,value+1);
            else changed.put(field,"Outro");
            assertEquals("IDEMPOTENCY_CONFLICT",code(send(manager,path,changed,409,key)),field);
        }
        String otherPath=path.replaceFirst("[a-f0-9-]{36}",UUID.randomUUID().toString());
        assertEquals("IDEMPOTENCY_CONFLICT",code(send(manager,otherPath,body,409,key)));
        assertEquals(original,send(manager,path,body,status,key));
        return original;
    }

    @Test void rollbackAndReplay() throws Exception {
        String order=open(true),item=line(order,1),to=destination();
        retry(order+"/transfers",move(table,to,"01","12",1),201);
        retry(cancel(item),request(order,2,0,1),201);
        var row=read("/cancellations").get("items").get(0);
        retry(path(row),decision(order,item,3,1,true),200);
        assertEquals(4,read(order).get("version").asInt());
    }

    void retry(String path,Object body,int status) throws Exception {
        var key=UUID.randomUUID();
        for (String table:List.of("audit_event","idempotency_record")) {
            int events=count("audit_event"),keys=count("idempotency_record");
            String check=table.equals("audit_event")?"false":"response_status is null";
            sql.execute("alter table "+table+" add constraint fail_write check ("+check+") not valid");
            try { send(manager,path,body,503,key); }
            finally { sql.execute("alter table "+table+" drop constraint fail_write"); }
            assertEquals(events,count("audit_event"));
            assertEquals(keys,count("idempotency_record"));
        }
        queue("user_account",managerId,()->send(manager,path,body,status,key),()->send(manager,path,body,status,key));
        send(manager,path,body,status,key);
    }

    @Test void reportingByProductAndDecision() throws Exception {
        String pizza=open(false);
        send(waiter,pizza+"/batches",pizzaBatch(),201);
        String item=read(pizza).at("/items/0/itemId").asString();
        for(int n=0;n<3;n++) {
            var request=send(waiter,cancel(item),request(pizza,1+2*n,2*n,1),201);
            send(manager,path(request),decision(pizza,item,2+2*n,1+2*n,n!=2),200);
        }
        send(cashier,pizza+"/payments",installment(7,"PIX","27.00"),201);
        var second=installment(8,"PIX","27.00");
        second.remove("applyServiceFee");
        second.remove("expectedServiceFeePercentage");
        send(cashier,pizza+"/payments",second,201);
        String otherCategory=add(CAT,Map.of("name","Outra"));
        String same=add(PRODUCT,Map.of("categoryId",otherCategory,"name","Café","price","6.00","destination","BAR"));
        String tableOrder=open(true);
        line(tableOrder,2);
        sql.update("update product set name='Café novo' where id=?",UUID.fromString(coffee));
        send(waiter,tableOrder+"/batches",Map.of("version",1,"items",List.of(line(coffee,"6.00",1),line(same,"6.00",1))),201);
        var payment=installment(2,"CASH","24.00");
        payment.putAll(Map.of("overridePendingProduction",true,"overrideReason","Viagem"));
        send(manager,tableOrder+"/payments",payment,201);
        sql.update("update category set active=false,name='Desativada' where id=?",UUID.fromString(otherCategory));
        String partial=open(false);
        line(partial,2);
        send(cashier,partial+"/payments",installment(1,"PIX","6.00"),201);
        String active=open(false),paused=line(active,1);
        send(waiter,cancel(paused),request(active,1,0,1),201);
        String empty=open(false);
        send(waiter,empty+"/cancel",Map.of("version",0,"reason","Erro"),200);
        String zero=open(false),delivered=line(zero,1);
        send(kitchen,advance(delivered),stage(0),200);
        send(kitchen,advance(delivered),stage(1),200);
        send(waiter,ROOT+"/items/"+delivered+"/deliver",rev(2),200);
        var exception=request(zero,1,3,1);
        exception.put("deliveredException",true);
        send(manager,cancel(delivered),exception,201);
        send(manager,zero+"/cancel",Map.of("version",2,"reason","Sem consumo"),200);
        for(int i=0;i<2;i++) send(cashier,"/cash-register/shifts/"+shift+"/movements",
                Map.of("type","DEPOSIT","amount","5.00","reason","Troco"),201);
        var report=read("/reports/summary");
        assertEquals("78.00",report.at("/sales/subtotal").asString());
        assertEquals(1,report.at("/sales/tableCount").asInt());
        assertEquals(1,report.at("/sales/counterCount").asInt());
        assertEquals("84.00",report.at("/receipts/appliedAmount").asString());
        assertEquals("10.00",report.at("/movements/depositAmount").asString());
        var totals=report.get("cancellations");
        assertEquals(3,totals.get("approvedCount").asInt());
        assertEquals(2,totals.get("distinctItemCount").asInt());
        assertEquals(1,totals.get("deliveredExceptionCount").asInt());
        assertEquals(1,totals.get("rejectedCount").asInt());
        assertEquals(2,totals.get("cancelledOrderCount").asInt());
        assertEquals(4,read("/reports/cancellations").get("totalElements").asInt());
        var products=read("/reports/products").get("items");
        assertEquals(3,products.size());
        assertEquals("PIZZA",products.at("/0/itemType").asString());
        assertEquals("Café novo",products.at("/1/productName").asString());
        assertEquals("Desativada",products.at("/2/currentCategoryName").asString());
        BigDecimal sum=BigDecimal.ZERO;
        for(var row:products) sum=sum.add(new BigDecimal(row.get("revenue").asString()));
        assertEquals("78.00",sum.toPlainString());
    }

    @Test void calendarWritersSerializeBothWays() throws Exception {
        var global=accounts.findByEmail(email).orElseThrow().id;
        sql.update("update user_account set must_change_password=false where id=?",global);
        try {
            var admin=token(global);
            call("GET","/reports/summary?invalid=1",admin,null,403);
            for(boolean zone:List.of(false,true)) {
                int version=0;
                for(boolean editFirst:List.of(true,false)) for(String command:List.of("payment","empty","decision","exception")) {
                    String order=open(false);
                    var key=UUID.randomUUID();
                    Callable<?> write;
                    if (command.equals("empty")) {
                        write=()->send(owner,order+"/cancel",Map.of("version",0,"reason","Erro"),200,key);
                    } else {
                        String item=line(order,2);
                        if (command.equals("payment")) {
                            write=()->send(cashier,order+"/payments",installment(1,"PIX","12.00"),201,key);
                        } else if (command.equals("decision")) {
                            var request=send(waiter,cancel(item),request(order,1,0,1),201);
                            write=()->send(manager,path(request),decision(order,item,2,1,false),200,key);
                        } else {
                            send(kitchen,advance(item),stage(0),200);
                            send(kitchen,advance(item),stage(1),200);
                            send(waiter,ROOT+"/items/"+item+"/deliver",rev(2),200);
                            var request=request(order,1,3,1);
                            request.put("deliveredException",true);
                            write=()->send(manager,cancel(item),request,201,key);
                        }
                    }
                    int v=version++;
                    String timezone=v%2==0?"America/Sao_Paulo":"America/Manaus";
                    Callable<?> edit=zone?()->call("PUT","/admin/tenants/"+a,admin,Map.of("name","Restaurante",
                            "displayName","Loja","slug","loja-"+a,"timezone",timezone,"version",v),200):
                            ()->call("PUT",SETTINGS,owner,settings("10.00",v%2==0?"23:59":"00:00",v),200);
                    queue(zone?"tenant":"tenant_settings",a,editFirst?edit:write,editFirst?write:edit);
                    String sqlDay=command.equals("payment")||command.equals("empty")?
                        "select closed_operational_date from customer_order where id=?":
                        "select decided_operational_date from cancellation_request r join order_item i on i.id=r.order_item_id join order_batch b on b.id=i.batch_id where b.order_id=?";
                    var frozen=sql.queryForObject(sqlDay,java.time.LocalDate.class,id(order));
                    assertNotNull(frozen);
                    write.call();
                    assertEquals(frozen,sql.queryForObject(sqlDay,java.time.LocalDate.class,id(order)));
                }
            }
        } finally {
            sql.update("update user_account set must_change_password=true where id=?",global);
        }
    }
}
