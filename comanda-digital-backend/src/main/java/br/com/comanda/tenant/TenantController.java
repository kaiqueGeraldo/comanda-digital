package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import br.com.comanda.identity.OwnerAccounts.Input;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import br.com.comanda.audit.Audit.Command;
import java.util.*;
import org.springframework.http.ResponseEntity;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

@RestController
@RequestMapping("/admin")
record TenantController(TenantService service) {
    private Command command(Account actor) {
        return new Command(actor.id(), actor.role(), UUID.randomUUID());
    }

    record Create(@NotNull String name, @NotNull String displayName, @NotNull String slug,
                  @NotNull String timezone, @NotNull @Valid Input owner) {}
    record Edit(@NotNull String name, @NotNull String displayName, @NotNull String slug,
                @NotNull String timezone, @NotNull @PositiveOrZero Long version) {}
    record Status(@NotNull Boolean active, @NotNull @PositiveOrZero Long version) {}

    private UUID id(String value) {
        if (!value.matches("(?i)[a-f0-9]{8}(-[a-f0-9]{4}){3}-[a-f0-9]{12}")) throw Failure.invalid("id");
        return UUID.fromString(value);
    }

    private int number(MultiValueMap<String,String> query, String key, int fallback, int min, int max) {
        if (!query.containsKey(key)) return fallback;
        String value = query.getFirst(key);
        if (query.get(key).size() != 1 || value == null || !value.matches("[0-9]{1,8}")) throw Failure.invalid(key);
        int number = Integer.parseInt(value);
        if (number < min || number > max) throw Failure.invalid(key);
        return number;
    }

    private void noQuery(Map<String,?> query) {
        if (!query.isEmpty()) throw Failure.invalid("query");
    }

    @GetMapping("/summary")
    Object summary(@RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        return service.summary();
    }

    @GetMapping("/tenants")
    Object list(@RequestParam MultiValueMap<String,String> query) {
        if (!Set.of("page","size").containsAll(query.keySet())) throw Failure.invalid("query");
        return service.list(number(query,"page",0,0,Integer.MAX_VALUE / 100), number(query,"size",20,1,100));
    }

    @PostMapping("/tenants")
    ResponseEntity<?> create(@AuthenticationPrincipal Account actor, @Valid @RequestBody Create body,
                             @RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        TenantDetails.validateName(body.owner.name(), "owner.name");
        var details = new TenantDetails(body.name, body.displayName, body.slug, body.timezone);
        return ResponseEntity.status(201).body(service.create(command(actor), details, body.owner));
    }

    @PutMapping("/tenants/{id}")
    Object edit(@AuthenticationPrincipal Account actor, @PathVariable String id, @Valid @RequestBody Edit body,
                @RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        return service.edit(command(actor), id(id), body.version,
                new TenantDetails(body.name, body.displayName, body.slug, body.timezone));
    }

    @PatchMapping("/tenants/{id}/status")
    Object status(@AuthenticationPrincipal Account actor, @PathVariable String id, @Valid @RequestBody Status body,
                  @RequestParam MultiValueMap<String,String> query) {
        noQuery(query);
        return service.status(command(actor), id(id), body.version, body.active);
    }

    @ExceptionHandler(Failure.class)
    ResponseEntity<?> failure(Failure failure) {
        return ResponseEntity.status(failure.status).body(failure.problem);
    }
}
