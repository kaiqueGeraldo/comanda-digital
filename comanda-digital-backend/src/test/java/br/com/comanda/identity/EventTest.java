package br.com.comanda.identity;

import br.com.comanda.shared.*;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@Timeout(45)
class EventTest extends OrderingFixture {
    @Value("${local.server.port}") int port;
    @Autowired TransactionTemplate tx;
    @Autowired ApplicationEventPublisher events;
    @Autowired EventRegistry registry;
    static final String ORIGIN="http://localhost:3100";
    final HttpClient client=HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build();

    @AfterEach void cleanup() {
        client.shutdownNow();
    }

    HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create("http://127.0.0.1:"+port+"/events/"+path)).timeout(Duration.ofSeconds(8));
    }

    String ticket(String actor,int status) throws Exception {
        var result=client.send(request("tickets").header("Authorization",actor)
                .POST(HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(status,result.statusCode());
        assertTrue(result.headers().firstValue("cache-control").orElseThrow().contains("no-store"));
        if (status==429) assertEquals("5",result.headers().firstValue("Retry-After").orElseThrow());
        if (status!=201) return "";
        var body=json.readTree(result.body());
        assertEquals(2,body.size());
        assertTrue(body.get("ticket").asString().matches("[\\w-]{43}"));
        assertTrue(Instant.parse(body.get("expiresAt").asString()).isBefore(Instant.now().plusSeconds(31)));
        return body.get("ticket").asString();
    }

    HttpResponse<InputStream> get(String key,String origin) throws Exception {
        var result=client.send(request("stream?ticket="+key).header("Origin",origin).build(),HttpResponse.BodyHandlers.ofInputStream());
        assertEquals(origin.equals(ORIGIN)?Optional.of(ORIGIN):Optional.empty(),
                result.headers().firstValue("Access-Control-Allow-Origin"));
        assertTrue(result.headers().firstValue("Access-Control-Allow-Credentials").isEmpty());
        return result;
    }

    BufferedReader openStream(String actor) throws Exception {
        var response=get(ticket(actor,201),ORIGIN);
        assertEquals(200,response.statusCode());
        assertEquals("no",response.headers().firstValue("X-Accel-Buffering").orElseThrow());
        var reader=new BufferedReader(new InputStreamReader(response.body()));
        assertEquals("event: heartbeat",reader.readLine());
        assertEquals("data: {}",reader.readLine());
        assertEquals("",reader.readLine());
        return reader;
    }

    void expect(BufferedReader reader,String... types) throws Exception {
        for (String type:types) {
            assertEquals("event: change",reader.readLine());
            var change=json.readTree(reader.readLine().substring(6));
            assertEquals(type,change.get("type").asString());
            assertEquals("",reader.readLine());
            var fields=new HashSet<>(Set.of("eventId","occurredAt","type"));
            if (type.startsWith("TABLE_") && !type.equals("TABLE_TRANSFERRED")) fields.add("tableId");
            else if (!type.startsWith("SHIFT_") && !type.equals("CHECKOUT_SETTINGS_CHANGED")
                    && !type.equals("QUEUE_LABEL_CHANGED")) fields.add("orderId");
            if (type.startsWith("ITEM_") || type.startsWith("CANCELLATION_")) fields.addAll(Set.of("itemId","destination"));
            if (type.equals("ORDER_BATCH_SENT")) {
                fields.addAll(Set.of("items","batchId"));
                for (var line:change.get("items")) assertEquals(Set.of("itemId","destination"),line.propertyNames());
            }
            assertEquals(fields,change.propertyNames());
        }
    }

    @Test void cancellationCommitBarrier() throws Exception {
        String order=open(true),to=add(TABLE,Map.of("label","12","capacity",4));
        var item=send(waiter,order+"/batches",Map.of("version",0,"items",List.of(line(coffee,"6.00",1))),201)
                .get("itemIds").get(0).asString();
        var s=openStream(waiter);
        var c=openStream(cashier);
        var k=openStream(kitchen);
        var g=openStream(manager);
        var foreign=openStream(other);
        var key=UUID.randomUUID();
        var request=Map.of("orderId",id(order),"orderVersion",2,"itemVersion",0,"quantity",1,
                "reason","Interno","deliveredException",false);
        String path=ROOT+"/items/"+item+"/cancellations";
        send(waiter,order+"/transfers",Map.of("version",1,"fromTableId",table,"toTableId",to,
                "expectedFromLabel","01","expectedToLabel","12"),201);
        expect(k,"QUEUE_LABEL_CHANGED");
        for(var reader:List.of(g,s,c)) expect(reader,"TABLE_TRANSFERRED");
        expect(g,"QUEUE_LABEL_CHANGED");
        for(boolean rollback:List.of(true,false)) tx.executeWithoutResult(state->{
            try {
                send(waiter,path,request,201,key);
                for(var reader:List.of(s,c,k,g,foreign)) assertFalse(reader.ready());
                if(rollback) state.setRollbackOnly();
            } catch(Exception ex) { throw new AssertionError(ex); }
        });
        var result=send(waiter,path,request,201,key);
        send(manager,"/cancellations/"+result.get("request").get("requestId").asString()+"/decision",
                Map.of("orderId",id(order),"itemId",item,"orderVersion",3,"itemVersion",1,"version",0,
                        "decision","REJECT","decisionReason","Manter"),200);
        var next=send(waiter,path,Map.of("orderId",id(order),"orderVersion",4,"itemVersion",2,"quantity",1,
                "reason","Duplicado","deliveredException",false),201);
        send(manager,"/cancellations/"+next.get("request").get("requestId").asString()+"/decision",
                Map.of("orderId",id(order),"itemId",item,"orderVersion",5,"itemVersion",3,"version",0,"decision","APPROVE"),200);
        for(var reader:List.of(g,s,c,k)) expect(reader,"CANCELLATION_REQUESTED","CANCELLATION_REJECTED",
                "CANCELLATION_REQUESTED","CANCELLATION_APPROVED");
        assertEquals(0,read(order).get("items").get(0).get("validQuantity").asInt());
        send(waiter,order+"/transfers",Map.of("version",6,"fromTableId",to,"toTableId",table,
                "expectedFromLabel","12","expectedToLabel","01"),201);
        // O lote seguinte delimita a janela de observação em todos os canais.
        send(waiter,order+"/batches",batch(7),201);
        expect(k,"ORDER_BATCH_SENT");
        for(var reader:List.of(g,s,c)) expect(reader,"TABLE_TRANSFERRED","ORDER_BATCH_SENT");
        assertFalse(foreign.ready());
    }

    @Test void financialSignalsStayOutOfProduction() throws Exception {
        var s=openStream(waiter);
        var c=openStream(cashier);
        var k=openStream(kitchen);
        var all=openStream(manager);
        String root="/cash-register/shifts",path=root+"/"+shift;
        var movement=Map.of("type","DEPOSIT","amount","1.00","reason","Reserva");
        var key=UUID.randomUUID();
        send(cashier,path+"/movements",movement,201,key);
        send(cashier,path+"/movements",movement,201,key);
        var totals=read(path).get("totals");
        send(owner,path+"/close",Map.of("version",0,"expectedTotals",totals,"countedAmounts",totals.get("expectedAmounts")),200);
        shift=UUID.fromString(send(owner,root,Map.of("openingFloat","0.00"),201).get("shiftId").asString());
        call("PUT",SETTINGS,owner,settings("10.00","06:00",0),200);
        String order=open(true);
        send(waiter,order+"/batches",batch(0),201);
        send(waiter,order+"/payments",installment(1,"PIX","1.00"),201);
        send(waiter,open(false)+"/batches",batch(0),201);
        expect(k,"ORDER_BATCH_SENT","ORDER_BATCH_SENT");
        expect(s,"SHIFT_CLOSED","SHIFT_OPENED","CHECKOUT_SETTINGS_CHANGED","ORDER_OPENED","ORDER_BATCH_SENT",
                "PAYMENT_CONFIRMED","ORDER_OPENED","ORDER_BATCH_SENT");
        for (var stream:List.of(c,all)) expect(stream,"SHIFT_MOVEMENT_RECORDED","SHIFT_CLOSED","SHIFT_OPENED",
                "CHECKOUT_SETTINGS_CHANGED","ORDER_OPENED","ORDER_BATCH_SENT","PAYMENT_CONFIRMED","ORDER_OPENED","ORDER_BATCH_SENT");
    }

    @Test void contractAndShortJwt() throws Exception {
        for (String bad:List.of("*","https://*.example.test","https://u@host","https://host/","https://host?x","http://host:70000"))
            assertThrows(IllegalArgumentException.class,()->Security.validateOrigin(bad));
        Security.validateOrigin("http://[::1]:3100");
        for(String suffix:List.of("tickets?x","tickets")) {
            var body=suffix.equals("tickets")?HttpRequest.BodyPublishers.ofString("{}"):HttpRequest.BodyPublishers.noBody();
            var res=client.send(request(suffix).header("Authorization",owner).POST(body).build(),HttpResponse.BodyHandlers.discarding());
            assertEquals(400,res.statusCode());
        }
        var keyed=request("tickets").header("Authorization",owner).header("Idempotency-Key",UUID.randomUUID().toString())
                .POST(HttpRequest.BodyPublishers.noBody()).build();
        assertEquals(400,client.send(keyed,HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(405,client.send(request("tickets").build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(401,client.send(request("tickets").POST(HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        var user=accounts.findById(waiterId).orElseThrow();
        Instant exp=Instant.now().plusSeconds(3).truncatedTo(java.time.temporal.ChronoUnit.SECONDS);
        var signed=com.auth0.jwt.JWT.create().withIssuer("comanda-digital").withSubject(waiterId.toString())
                .withClaim("role","WAITER").withClaim("tenant_id",a.toString()).withClaim("auth_version",user.authVersion)
                .withExpiresAt(exp).sign(com.auth0.jwt.algorithms.Algorithm.HMAC256(secret));
        var stream=openStream("Bearer "+signed);
        assertNull(stream.readLine());
        assertTrue(Math.abs(Duration.between(exp,Instant.now()).toMillis())<1000);
        sql.update("update user_account set must_change_password=true where id=?",waiterId);
        var denied=client.send(request("tickets").header("Authorization",waiter)
                .POST(HttpRequest.BodyPublishers.noBody()).build(),HttpResponse.BodyHandlers.ofString());
        assertEquals(403,denied.statusCode());
        assertEquals("PASSWORD_CHANGE_REQUIRED",json.readTree(denied.body()).get("code").asString());
    }

    @Test void commitBarrierAndFailedPayments() throws Exception {
        var stream=openStream(owner);
        var release=new CountDownLatch(1);
        var staged=new CountDownLatch(1);
        try (var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            var writer=pool.submit(()->tx.executeWithoutResult(status->{
                events.publishEvent(Signal.order(a,"ORDER_OPENED",UUID.randomUUID()));
                staged.countDown();
                try { release.await(3,TimeUnit.SECONDS); }
                catch(InterruptedException ex) { throw new IllegalStateException(ex); }
            }));
            assertTrue(staged.await(3,TimeUnit.SECONDS));
            try { assertFalse(stream.ready()); } finally { release.countDown(); }
            writer.get();
        }
        expect(stream,"ORDER_OPENED");
        var path=open(true);
        send(waiter,path+"/batches",batch(0),201);
        UUID key=UUID.randomUUID();
        for(String table:List.of("audit_event","idempotency_record")) {
            String check=table.equals("audit_event")?"action<>'ORDER_CLOSED'":"response_status is null";
            sql.execute("alter table "+table+" add constraint reject_event check ("+check+") not valid");
            try { send(manager,path+"/payments",override(1),503,key); }
            finally { sql.execute("alter table "+table+" drop constraint reject_event"); }
        }
        var paid=send(manager,path+"/payments",override(1),201,key);
        assertEquals(paid,send(manager,path+"/payments",override(1),201,key));
        assertEquals(1,count("payment"));
        open(true);
        expect(stream,"ORDER_OPENED","ORDER_BATCH_SENT","PAYMENT_CONFIRMED","ORDER_CLOSED","ORDER_OPENED");
    }

    @Test void admissionBehindRevocation() throws Exception {
        String key=ticket(waiter,201);
        queue("user_account",waiterId,()->call("POST","/auth/logout",waiter,null,204),()->{
            assertEquals(401,get(key,ORIGIN).statusCode());
            return null;
        });
        var fresh=token(waiterId);
        var stream=openStream(fresh);
        tx.executeWithoutResult(status->{
            events.publishEvent(new EventRegistry.AccountCut(waiterId,100));
            status.setRollbackOnly();
        });
        send(fresh,ROOT,COUNTER,201);
        expect(stream,"ORDER_OPENED");
        call("PUT",TEAM+"/"+waiterId,owner,Map.of("email","changed@example.test","name","Ana","role","CASHIER","version",0),200);
        closed(stream);
    }


    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "logout,true,false","password,true,false","team,true,false","tenant,true,false",
            "logout,false,false","password,false,false","team,false,false","tenant,false,false",
            "logout,true,true","password,true,true","team,true,true","tenant,true,true",
            "logout,false,true","password,false,true","team,false,true","tenant,false,true"})
    void lockedAdmission(String action,boolean issue,boolean admissionFirst) throws Exception {
        var live=openStream(waiter);
        var isolated=openStream(other);
        var key=ticket(waiter,201);
        var admin=accounts.findByEmail(email).orElseThrow();
        if (action.equals("tenant")) sql.update("update user_account set must_change_password=false where id=?",admin.id);
        if (action.equals("password")) sql.update("update user_account set password_hash=? where id=?",encoder.encode(password),waiterId);
        Callable<Void> revoke=()->{
            switch (action) {
                case "logout" -> call("POST","/auth/logout",waiter,null,204);
                case "password" -> change(waiter,password,password+"x",204);
                case "team" -> call("PATCH",TEAM+"/"+waiterId+"/status",owner,state(false,0),200);
                case "tenant" -> call("PATCH","/admin/tenants/"+a+"/status",token(admin.id),state(false,0),200);
                default -> fail();
            }
            return null;
        };
        try {
            boolean unit=action.equals("tenant");
            String table=unit?"tenant":"user_account";
            UUID target=unit?a:waiterId;
            if (admissionFirst) {
                // Uma segunda trava compatível mantém a revogação na fila até a ativação HTTP.
                try (var pool=Executors.newVirtualThreadPerTaskExecutor(); var gate=dataSource.getConnection()) {
                    gate.setAutoCommit(false);
                    try (var lock=gate.prepareStatement("select id from "+table+" where id=? for share")) {
                        lock.setObject(1,target);
                        assertTrue(lock.executeQuery().next());
                    }
                    var issued=issue?ticket(waiter,201):null;
                    var admitted=issue?null:openStream(waiter);
                    var cut=pool.submit(revoke);
                    try { waiting(1); } finally { gate.rollback(); }
                    cut.get(10,TimeUnit.SECONDS);
                    if (issue) assertEquals(401,get(issued,ORIGIN).statusCode());
                    else closed(admitted);
                }
            } else {
                queue(table,target,revoke,()->{
                    if (issue) ticket(waiter,401);
                    else assertEquals(401,get(key,ORIGIN).statusCode());
                    return null;
                });
            }
            closed(live);
            assertEquals(401,get(key,ORIGIN).statusCode());
            call("POST",TABLE,other,Map.of("label","97","capacity",2),201);
            expect(isolated,"TABLE_CREATED");
            if(unit) {
                call("PATCH","/admin/tenants/"+a+"/status",token(admin.id),state(true,1),200);
                ticket(waiter,401);
                openStream(token(waiterId));
            }
        } finally {
            if(action.equals("tenant")) sql.update("update user_account set must_change_password=? where id=?",
                    admin.mustChangePassword,admin.id);
        }
    }

    @Test void queryBudgetWithSubscribers() throws Exception {
        sql.execute("create extension if not exists pg_stat_statements");
        var path=open(false);
        var readers=new ArrayList<BufferedReader>();
        for(int n:List.of(1,6)) {
            while (readers.size()<n) readers.add(openStream(kitchen));
            sql.execute("select pg_stat_statements_reset()");
            long start=System.nanoTime();
            send(waiter,path+"/batches",batch(n==1?0:1),201);
            for(var reader:readers) expect(reader,"ORDER_BATCH_SENT");
            long elapsed=(System.nanoTime()-start)/1000;
            int calls=sql.queryForObject("""
                    select sum(calls) from pg_stat_statements where query ilike 'select %'
                    and query not like '%pg_stat_statements%'
                    """,Integer.class);
            System.out.printf("CD005 streams=%d batch_reads=%d delivery_us=%d%n",n,calls,elapsed);
            assertEquals(8,calls);
        }
    }

    void preflight(String key,String origin,String method,int status) throws Exception {
        var options=request("stream?ticket="+key).header("Origin",origin)
                .header("Access-Control-Request-Method",method).method("OPTIONS",HttpRequest.BodyPublishers.noBody());
        var result=client.send(options.build(),HttpResponse.BodyHandlers.discarding());
        assertEquals(status,result.statusCode());
        if (status==204) {
            assertEquals(ORIGIN,result.headers().firstValue("Access-Control-Allow-Origin").orElseThrow());
            assertEquals("GET",result.headers().firstValue("Access-Control-Allow-Methods").orElseThrow());
        } else assertTrue(result.headers().firstValue("Access-Control-Allow-Origin").isEmpty());
    }

    @Test void raceAndCors(CapturedOutput logs) throws Exception {
        String key=ticket(owner,201);
        preflight(key,ORIGIN,"GET",204);
        preflight(key,"https://example.test","GET",403);
        preflight(key,ORIGIN,"POST",403);
        assertEquals(403,client.send(request("stream?ticket="+key).build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(401,client.send(request("stream").header("Origin",ORIGIN).build(),HttpResponse.BodyHandlers.discarding()).statusCode());
        assertEquals(403,get(key,"https://example.test").statusCode());
        assertEquals(400,get(key+"&ticket=x",ORIGIN).statusCode());
        try (var pool=Executors.newVirtualThreadPerTaskExecutor()) {
            var start=new CyclicBarrier(2);
            Callable<Integer> attempt=()->{
                start.await();
                var result=get(key,ORIGIN);
                result.body().close();
                return result.statusCode();
            };
            var one=pool.submit(attempt);
            var two=pool.submit(attempt);
            assertEquals(Set.of(200,401),Set.of(one.get(),two.get()));
        }
        assertEquals(401,get(key,ORIGIN).statusCode());
        assertFalse(logs.getAll().contains(key));
        for(int i=0;i<8;i++) ticket(manager,201);
        ticket(manager,429);
        for(int i=0;i<6;i++) openStream(cashier);
        assertEquals(429,get(ticket(cashier,201),ORIGIN).statusCode());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans={false,true})
    void catalogAndRollback(boolean reverse) throws Exception {
        if (reverse) {
            var old=a;
            a=b;
            b=old;
            var temp=owner;
            owner=other;
            other=temp;
            manager=token(managerId=account(a,"MANAGER"));
            menu();
        }
        var s=openStream(waiter);
        var k=openStream(kitchen);
        var c=openStream(cashier);
        var all=openStream(manager);
        var isolated=openStream(other);
        tx.executeWithoutResult(status->{
            events.publishEvent(Signal.order(a,"ORDER_OPENED",UUID.randomUUID()));
            status.setRollbackOnly();
        });
        String path=open(true);
        var key=UUID.randomUUID();
        var result=send(waiter,path+"/batches",batch(0),201,key);
        assertEquals(result,send(waiter,path+"/batches",batch(0),201,key));
        call("PUT",TABLE+"/"+table,owner,Map.of("label","02","capacity",3,"version",0),200);
        send(waiter,path+"/closing",rev(1),200);
        send(waiter,path+"/reopen",rev(2),200);
        send(manager,path+"/payments",override(3),201);
        String item=result.get("itemIds").get(0).asString();
        send(kitchen,advance(item),stage(0),200);
        send(kitchen,advance(item),stage(1),200);
        send(waiter,"/orders/items/"+item+"/deliver",rev(2),200);
        call("PATCH",TABLE+"/"+table+"/status",owner,state(false,1),200);
        call("PATCH",TABLE+"/"+table+"/status",owner,state(true,2),200);
        call("PUT",TABLE+"/"+table,owner,Map.of("label","02","capacity",5,"version",3),200);
        String empty=open(true);
        send(waiter,empty+"/cancel",Map.of("version",0,"reason","Erro"),200);
        add(TABLE,Map.of("label","03","capacity",2));
        call("POST",TABLE,other,Map.of("label","99","capacity",2),201);
        expect(isolated,"TABLE_CREATED");
        expect(s,"ORDER_OPENED","ORDER_BATCH_SENT","TABLE_LABEL_CHANGED","BILL_REQUESTED","ORDER_REOPENED",
                "PAYMENT_CONFIRMED","ORDER_CLOSED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED","TABLE_DEACTIVATED","TABLE_ACTIVATED",
                "TABLE_UPDATED","ORDER_OPENED","EMPTY_ORDER_CANCELLED","TABLE_CREATED");
        expect(k,"ORDER_BATCH_SENT","QUEUE_LABEL_CHANGED","ITEM_STARTED","ITEM_READY");
        expect(c,"ORDER_OPENED","ORDER_BATCH_SENT","TABLE_LABEL_CHANGED","BILL_REQUESTED","ORDER_REOPENED",
                "PAYMENT_CONFIRMED","ORDER_CLOSED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED","ORDER_OPENED","EMPTY_ORDER_CANCELLED");
        expect(all,"ORDER_OPENED","ORDER_BATCH_SENT","TABLE_LABEL_CHANGED","QUEUE_LABEL_CHANGED","BILL_REQUESTED","ORDER_REOPENED",
                "PAYMENT_CONFIRMED","ORDER_CLOSED","ITEM_STARTED","ITEM_READY","ITEM_DELIVERED","TABLE_DEACTIVATED",
                "TABLE_ACTIVATED","TABLE_UPDATED","ORDER_OPENED","EMPTY_ORDER_CANCELLED","TABLE_CREATED");
    }

    void closed(BufferedReader reader) throws Exception {
        assertNull(CompletableFuture.supplyAsync(()->{
            try { return reader.readLine(); } catch(IOException ex) { throw new UncheckedIOException(ex); }
        }).get(2,TimeUnit.SECONDS));
    }

    @Test void mixedBatchAndDisconnectedPeer(CapturedOutput output) throws Exception {
        var reader=openStream(manager);
        var disconnected=openStream(kitchen);
        disconnected.close();
        String path=open(false);
        var lines=java.util.stream.IntStream.range(0,50)
                .mapToObj(i->i%2==0?line(food,"18.00",3):line(coffee,"6.00",2)).toList();
        send(waiter,path+"/batches",Map.of("version",0,"items",lines),201);
        expect(reader,"ORDER_OPENED");
        assertEquals("event: change",reader.readLine());
        var batch=json.readTree(reader.readLine().substring(6));
        assertEquals("ORDER_BATCH_SENT",batch.get("type").asString());
        assertEquals(50,batch.get("items").size());
        assertEquals("",reader.readLine());
        var ids=new HashSet<String>();
        for (int i=0;i<50;i++) {
            var line=batch.get("items").get(i);
            assertEquals(i%2==0?"KITCHEN":"BAR",line.get("destination").asString());
            assertTrue(ids.add(line.get("itemId").asString()));
        }
        var payment=installment(1,"PIX","1650.00");
        var key=UUID.randomUUID();
        var paid=send(cashier,path+"/payments",payment,201,key);
        assertEquals(paid,send(cashier,path+"/payments",payment,201,key));
        expect(reader,"PAYMENT_CONFIRMED","ORDER_CLOSED");
        send(kitchen,advance(batch.get("items").get(0).get("itemId").asString()),stage(0),200);
        expect(reader,"ITEM_STARTED");
        assertEquals(1,count("payment"));
        assertFalse(output.getAll().contains("AuthorizationDeniedException"));
    }

    @Test void stalledTcpClient() throws Exception {
        try (var socket=new Socket()) {
            socket.setReceiveBufferSize(1024);
            socket.connect(new InetSocketAddress("127.0.0.1",port));
            socket.setSoTimeout(2500);
            var key=ticket(kitchen,201);
            socket.getOutputStream().write(("GET /events/stream?ticket="+key+" HTTP/1.1\r\nHost: localhost:"+port+
                    "\r\nOrigin: "+ORIGIN+"\r\nConnection: close\r\n\r\n").getBytes(java.nio.charset.StandardCharsets.US_ASCII));
            var lines=java.util.stream.IntStream.range(0,50).mapToObj(i->new Signal.Line(UUID.randomUUID(),"BAR")).toList();
            var batch=Signal.batch(a,UUID.randomUUID(),UUID.randomUUID(),Instant.now(),lines);
            var active=(Map<?,?>)org.springframework.test.util.ReflectionTestUtils.getField(registry,"active");
            Object target=null;
            for(int i=0;i<200 && target==null;i++) {
                Thread.sleep(10);
                synchronized(registry) {
                    for (var entry:active.entrySet())
                        if (((EventRegistry.Reservation)entry.getKey()).access().tenant().equals(a)) target=entry.getValue();
                }
            }
            assertNotNull(target);
            boolean stalled=false;
            int sent=0;
            for (;sent<5000 && !stalled;sent++) {
                registry.deliver(batch);
                Thread.sleep(2);
                synchronized(target) {
                    var task=(Future<?>)org.springframework.test.util.ReflectionTestUtils.getField(target,"stalled");
                    stalled=task!=null && !task.isDone();
                }
            }
            assertTrue(stalled);
            long start=System.nanoTime();
            var pool=(ThreadPoolExecutor)org.springframework.test.util.ReflectionTestUtils.getField(registry,"writers");
            assertEquals(0,pool.getActiveCount());
            var fast=openStream(owner);
            open(false);
            expect(fast,"ORDER_OPENED");
            while (System.nanoTime()-start<TimeUnit.SECONDS.toNanos(7)) {
                synchronized(registry) { if (!active.containsValue(target)) break; }
                Thread.sleep(20);
            }
            long elapsed=TimeUnit.NANOSECONDS.toMillis(System.nanoTime()-start);
            System.out.println("SSE frames="+sent+" stall_ms="+elapsed+" heap_bytes="+
                    java.lang.management.ManagementFactory.getMemoryMXBean().getHeapMemoryUsage().getUsed());
            assertEquals(0,((Queue<?>)org.springframework.test.util.ReflectionTestUtils.getField(target,"queue")).size());
            assertTrue(elapsed>=4800 && elapsed<6200);
            socket.getInputStream().transferTo(OutputStream.nullOutputStream());
        }
    }

    @Test void revocations() throws Exception {
        var stream=openStream(owner);
        var pending=ticket(owner,201);
        call("POST","/auth/logout",owner,null,204);
        closed(stream);
        assertEquals(401,get(pending,ORIGIN).statusCode());
        sql.update("update user_account set password_hash=? where id=?",encoder.encode(password),ownerId);
        owner=token(ownerId);
        stream=openStream(owner);
        change(owner,password,password+"a",204);
        closed(stream);
        stream=openStream(waiter);
        owner=token(ownerId);
        var member=TEAM+"/"+waiterId;
        call("PUT",member,owner,Map.of("name","Bia","role","WAITER","email",waiterId+"@example.test","version",0),200);
        open(false);
        expect(stream,"ORDER_OPENED");
        call("PUT",member,owner,Map.of("name","Bia","role","WAITER","email",UUID.randomUUID()+"@example.test","version",1),200);
        closed(stream);
        stream=openStream(token(waiterId));
        call("PATCH",member+"/status",owner,state(false,2),200);
        closed(stream);
        stream=openStream(manager);
        pending=ticket(manager,201);
        var admin=accounts.findByEmail(email).orElseThrow().id;
        boolean original=accounts.findById(admin).orElseThrow().mustChangePassword;
        sql.update("update user_account set must_change_password=false where id=?",admin);
        try {
        ticket(token(admin),403);
        call("PATCH","/admin/tenants/"+a+"/status",token(admin),state(false,0),200);
        } finally { sql.update("update user_account set must_change_password=? where id=?",original,admin); }
        closed(stream);
        assertEquals(401,get(pending,ORIGIN).statusCode());
    }
}
