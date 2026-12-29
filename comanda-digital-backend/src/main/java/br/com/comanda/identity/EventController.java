package br.com.comanda.identity;

import br.com.comanda.shared.*;
import br.com.comanda.shared.EventRegistry.*;
import br.com.comanda.shared.Signal.Channel;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;

@RestController
record EventController(EventRegistry registry, JdbcTemplate jdbc, TransactionTemplate tx, TeamAccounts accounts) {
    private static Set<Channel> channels(String role) {
        return switch(role) {
            case "MANAGER","OWNER" -> Set.of(Channel.values());
            case "WAITER" -> Set.of(Channel.S);
            case "KITCHEN" -> Set.of(Channel.K);
            case "CASHIER" -> Set.of(Channel.C);
            default -> throw ApiFailure.denied();
        };
    }

    private void lock(Access access) {
        jdbc.execute("set local lock_timeout='7s'");
        if (jdbc.queryForList("select id from tenant where id=? and active for share",UUID.class,access.tenant()).isEmpty()
                || !channels(access.role()).equals(access.channels())) throw ApiFailure.revoked();
        accounts.lockActive(access.tenant(),access.actor(),access.role(),access.version());
    }

    @PostMapping("/events/tickets")
    @ResponseStatus(HttpStatus.CREATED)
    Ticket issue(@AuthenticationPrincipal Account user, HttpServletRequest req) throws IOException {
        if (req.getQueryString()!=null || req.getContentLengthLong()>0 || req.getInputStream().read()!=-1
                || req.getHeader("Idempotency-Key")!=null) throw ApiFailure.invalid("request");
        var access=new Access(user.tenantId(),user.id,user.role,user.authVersion,user.expiresAt,channels(user.role));
        return tx.execute(status->{
            lock(access);
            return registry.issue(access);
        });
    }

    @GetMapping("/events/stream")
    void stream(HttpServletRequest request,HttpServletResponse response) {
        var query=request.getQueryString();
        if (query==null || query.isEmpty()) throw ApiFailure.revoked();
        if (query.equals("ticket")) throw ApiFailure.revoked();
        if (!query.startsWith("ticket=") || query.contains("&")) throw ApiFailure.invalid("query");
        var entry=registry.consume(query.substring(7));
        tx.executeWithoutResult(status->{
            lock(entry.access());
            registry.reserve(entry);
        });
        registry.activate(entry,request,response);
    }
}
