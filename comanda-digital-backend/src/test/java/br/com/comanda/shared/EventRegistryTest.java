package br.com.comanda.shared;

import br.com.comanda.shared.EventRegistry.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.transaction.support.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EventRegistryTest {
    private final Instant now=Instant.parse("2026-01-01T00:00:00Z");
    private final Clock clock=mock(Clock.class);
    private final UUID tenant=UUID.randomUUID(), actor=UUID.randomUUID();
    private EventRegistry registry;

    @BeforeEach void start() {
        when(clock.instant()).thenReturn(now);
        var env=new MockEnvironment();
        for (String name:List.of("tickets","streams")) {
            env.setProperty("events."+name+".account","1");
            env.setProperty("events."+name+".tenant","2");
            env.setProperty("events."+name+".total","3");
        }
        registry=new EventRegistry(null,e->{},env,clock);
        TransactionSynchronizationManager.initSynchronization();
    }

    @AfterEach void finish() {
        TransactionSynchronizationManager.clearSynchronization();
        registry.shutdown();
    }

    Access access(UUID store, UUID id, int seconds) {
        return new Access(store,id,"WAITER",2,now.plusSeconds(seconds),Set.of(Signal.Channel.S));
    }

    @Test void failedStartReleasesReservationBeforeCommit() {
        var user=access(tenant,actor,60);
        var entry=registry.consume(registry.issue(user).ticket());
        registry.reserve(entry);
        var request=new org.springframework.mock.web.MockHttpServletRequest();
        request.setAsyncSupported(false);
        var response=new org.springframework.mock.web.MockHttpServletResponse();
        var failure=assertThrows(ApiFailure.class,()->registry.activate(entry,request,response));
        assertEquals(503,failure.status);
        assertEquals("UNAVAILABLE",failure.problem.code());
        assertFalse(response.isCommitted());
        assertNull(request.getAttribute("admittedStream"));
        assertEquals(401,assertThrows(ApiFailure.class,()->registry.activate(entry,request,response)).status);
        registry.reserve(registry.consume(registry.issue(user).ticket()));
    }

    @Test void exactDeadlinesAndSweep() {
        var user=access(tenant,actor,60);
        var ticket=registry.issue(user);
        assertEquals(now.plusSeconds(30),ticket.expiresAt());
        when(clock.instant()).thenReturn(now.plusSeconds(30));
        assertThrows(ApiFailure.class,()->registry.consume(ticket.ticket()));
        var shortTicket=registry.issue(access(tenant,actor,31));
        assertEquals(now.plusSeconds(31),shortTicket.expiresAt());
        when(clock.instant()).thenReturn(now.plusSeconds(31));
        registry.clean();
        assertDoesNotThrow(()->registry.issue(user));
    }

    @Test void quotasAndRollback() {
        var one=access(tenant,actor,60);
        var two=access(tenant,UUID.randomUUID(),60);
        var sameTenant=access(tenant,UUID.randomUUID(),60);
        var third=access(UUID.randomUUID(),UUID.randomUUID(),60);
        var fourth=access(UUID.randomUUID(),UUID.randomUUID(),60);
        for(boolean reserve:List.of(false,true)) {
            java.util.function.Consumer<Access> add=user->{
                var ticket=registry.issue(user);
                if (reserve) registry.reserve(registry.consume(ticket.ticket()));
            };
            add.accept(one);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(one)).status);
            add.accept(two);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(sameTenant)).status);
            add.accept(third);
            assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(fourth)).status);
            TransactionSynchronizationManager.getSynchronizations()
                    .forEach(sync->sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
        }
    }

    @Test void pendingRevocationCannotReinsertOrRemoveSuccessor() {
        var user=access(tenant,actor,60);
        var entry=registry.consume(registry.issue(user).ticket());
        registry.reserve(entry);
        registry.revoke(new AccountCut(actor,3));
        assertEquals(401,assertThrows(ApiFailure.class,()->registry.activate(entry,null,null)).status);
        var next=registry.issue(new Access(tenant,actor,"WAITER",3,user.expiry(),user.channels()));
        registry.revoke(new TenantCut(tenant,entry.generation()));
        registry.revoke(new AccountCut(actor,3));
        assertEquals(3,registry.consume(next.ticket()).access().version());
    }
    @Test void defaultCapacityReleasesAfterRevocation() {
        for(boolean streams:List.of(false,true)) {
            var defaults=new EventRegistry(null,e->{},new MockEnvironment(),clock);
            try {
                java.util.function.Consumer<Access> add=user->{
                    var issued=defaults.issue(user);
                    if(streams) defaults.reserve(defaults.consume(issued.ticket()));
                };
                int accountLimit=streams?6:8,tenantLimit=streams?64:256,totalLimit=streams?256:4096;
                Access first=access(tenant,actor,60);
                UUID store=tenant;
                Access current=first;
                for(int n=0;n<totalLimit;n++) {
                    if(n>0 && n%tenantLimit==0) store=UUID.randomUUID();
                    if(n>0 && n%tenantLimit%accountLimit==0) current=access(store,UUID.randomUUID(),60);
                    add.accept(current);
                    if(n+1==accountLimit) assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(first)).status);
                    if(n+1==tenantLimit) assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(access(tenant,UUID.randomUUID(),60))).status);
                }
                var overflow=access(UUID.randomUUID(),UUID.randomUUID(),60);
                assertEquals(429,assertThrows(ApiFailure.class,()->add.accept(overflow)).status);
                defaults.revoke(new AccountCut(actor,3));
                add.accept(overflow);
            } finally { defaults.shutdown(); }
        }
    }

    @Test void drainingRejectsPreviouslyReservedStream() {
        var entry=registry.consume(registry.issue(access(tenant,actor,60)).ticket());
        registry.reserve(entry);
        registry.drain();
        assertEquals(503,assertThrows(ApiFailure.class,()->registry.activate(entry,null,null)).status);
    }
}
