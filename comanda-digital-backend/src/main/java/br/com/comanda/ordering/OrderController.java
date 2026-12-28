package br.com.comanda.ordering;

import br.com.comanda.identity.Account;
import br.com.comanda.shared.ApiFailure;
import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping(value="/orders",consumes="application/json")
record OrderController(Commands commands,Orders orders,Batches batches) {
    record Open(String serviceType, UUID tableId, String customerLabel) {}
    public record Revision(Long version) {}
    record Cancel(Long version,String reason) {}

    @PostMapping
    Object open(@AuthenticationPrincipal Account actor,HttpServletRequest http) {
        var request=commands.keys().read(http,Open.class);
        var body=request.body();
        if ("TABLE".equals(body.serviceType) && body.tableId!=null && body.customerLabel==null ||
                "COUNTER".equals(body.serviceType) && body.tableId==null && body.customerLabel!=null) {
            if (body.customerLabel!=null) text(body.customerLabel,"customerLabel",80);
            return commands.run(actor,"OPEN_ORDER",null,request,201,c->orders.open(c,body.tableId,body.customerLabel));
        }
        throw ApiFailure.invalid("serviceType");
    }

    @PostMapping("/{id}/batches")
    Object send(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        UUID target=uuid(id);
        var request=commands.keys().read(http,Batches.Batch.class);
        request.body().validate();
        return commands.run(actor,"SEND_BATCH",target,request,201,c->batches.send(c,target,request.body()));
    }

    @PostMapping("/{id}/{action:closing|reopen}")
    Object change(@AuthenticationPrincipal Account actor,@PathVariable String id,@PathVariable String action,HttpServletRequest http) {
        UUID target=uuid(id);
        var request=commands.keys().read(http,Revision.class);
        Commands.revision(request.body().version);
        boolean closing=action.equals("closing");
        return commands.run(actor,closing?"REQUEST_BILL":"REOPEN_ORDER",target,request,200,
                c->orders.change(c,orders.lock(c,target,request.body().version,true),closing?"CLOSING":"OPEN",null));
    }

    @PostMapping("/{id}/cancel")
    Object cancel(@AuthenticationPrincipal Account actor,@PathVariable String id,HttpServletRequest http) {
        UUID target=uuid(id);
        var request=commands.keys().read(http,Cancel.class);
        var body=request.body();
        Commands.revision(body.version);
        if (body.reason==null) throw ApiFailure.invalid("reason");
        text(body.reason,"reason",250);
        return commands.run(actor,"CANCEL_EMPTY_ORDER",target,request,200,
                c->orders.change(c,orders.lock(c,target,body.version,true),"CANCELLED",body.reason));
    }
}
