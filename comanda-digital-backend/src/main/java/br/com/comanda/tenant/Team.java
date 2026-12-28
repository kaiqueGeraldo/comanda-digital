package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import br.com.comanda.identity.TeamAccounts;
import br.com.comanda.shared.ApiFailure;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/team")
class Team extends StoreCollection<Team.Create,Team.Update> {
    private final TeamAccounts accounts;
    private static final String ROLES="ADMIN|OWNER|MANAGER|WAITER|CASHIER|KITCHEN";

    record Create(@NotNull String name, @NotBlank @Email @Size(max=254) String email,
                  @NotNull @Pattern(regexp=ROLES) String role, @NotNull String temporaryPassword) {
        Create { email=TeamAccounts.normalize(email); }
        @Override public String toString() { return "Create"; }
    }
    record Update(@NotNull String name, @NotBlank @Email @Size(max=254) String email,
                  @NotNull @Pattern(regexp=ROLES) String role, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {
        Update { email=TeamAccounts.normalize(email); }
    }

    Team(StoreCommands commands, TeamAccounts accounts) {
        super(commands,"user_account","r.name,r.email,r.role","","name","TEAM_MEMBER","name","email","role","active","version");
        this.accounts=accounts;
    }

    static boolean allowed(String actor, String role) {
        return switch (role) {
            case "WAITER","KITCHEN","CASHIER" -> actor.equals("OWNER") || actor.equals("MANAGER");
            case "MANAGER" -> actor.equals("OWNER");
            default -> false;
        };
    }

    protected UUID accountTarget(UUID id) { return id; }

    protected String scope(Account actor) {
        return actor.role().equals("OWNER") ? "" : " and r.role in ('WAITER','CASHIER','KITCHEN')";
    }

    protected void visible(Account actor, Map<String,Object> row) {
        if (!actor.role().equals("OWNER") && !allowed(actor.role(),(String)row.get("role"))) throw ApiFailure.denied();
    }

    protected void authorize(Account actor, Map<String,Object> row, Update input) {
        if (actor.id().equals(row.get("id")) || !allowed(actor.role(),(String)row.get("role"))
                || input!=null && !allowed(actor.role(),input.role)) throw ApiFailure.denied();
    }

    protected void validateCreate(Create input) {
        text(input.name,"name",150);
        TeamAccounts.validatePassword(input.temporaryPassword);
    }

    protected void validateUpdate(Update input) { text(input.name,"name",150); }

    protected String prepare(Account actor, Create input) {
        if (!allowed(actor.role(),input.role)) throw ApiFailure.denied();
        return accounts.hash(input.temporaryPassword);
    }

    protected void insert(UUID tenant, UUID id, Create input, String hash) {
        accounts.create(tenant,id,input.name,input.email,input.role,hash);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.name.equals(row.get("name")) && input.email.equals(row.get("email")) && input.role.equals(row.get("role"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        accounts.edit(tenant,id,input.name,input.email,input.role);
    }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        accounts.status(tenant,id,active);
    }
}
