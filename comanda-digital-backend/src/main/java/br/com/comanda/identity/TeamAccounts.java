package br.com.comanda.identity;

import br.com.comanda.shared.ApiFailure;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public record TeamAccounts(JdbcTemplate jdbc, PasswordEncoder encoder, org.springframework.context.ApplicationEventPublisher events) {
    public static String normalize(String email) { return Passwords.normalize(email); }

    public static void validatePassword(String value) {
        if (!Passwords.valid(value)) throw ApiFailure.invalid("temporaryPassword");
    }

    public String hash(String value) {
        return encoder.encode(value);
    }

    public void lock(Account actor, UUID target) {
        // Ordem de bytes do PostgreSQL, não a comparação de longs com sinal de UUID.
        boolean first = target != null && target.toString().compareTo(actor.id.toString()) < 0;
        boolean found = !first || lockTarget(actor.tenantId(),target);
        lockActive(actor.tenantId(),actor.id,actor.role,actor.authVersion);
        if (!first && target != null && !target.equals(actor.id)) found = lockTarget(actor.tenantId(),target);
        if (!found) throw ApiFailure.missing();
    }

    void lockActive(UUID tenant, UUID id, String role, long version) {
        if (jdbc.queryForList("""
                select id from user_account where tenant_id=? and id=? and active and not must_change_password
                and role=? and auth_version=? for share
                """, UUID.class, tenant,id,role,version).isEmpty())
            throw ApiFailure.revoked();
    }

    private boolean lockTarget(UUID tenant, UUID id) {
        return !jdbc.queryForList("select id from user_account where tenant_id=? and id=? for update",
                UUID.class,tenant,id).isEmpty();
    }

    public void create(UUID tenant, UUID id, String name, String email, String role, String hash) {
        jdbc.update("""
                insert into user_account (tenant_id,id,name,email,role,password_hash,active,must_change_password)
                values (?,?,?,?,?,?,true,true)
                """,tenant,id,name,email,role,hash);
    }

    public void edit(UUID tenant, UUID id, String name, String email, String role) {
        long version=jdbc.queryForObject("""
                update user_account set name=?, email=?, role=?, version=version+1,
                auth_version=auth_version+case when email<>? or role<>? then 1 else 0 end
                where tenant_id=? and id=? returning auth_version
                """,Long.class,name,email,role,email,role,tenant,id);
        events.publishEvent(new br.com.comanda.shared.EventRegistry.AccountCut(id,version));
    }

    public void status(UUID tenant, UUID id, boolean active) {
        long version=jdbc.queryForObject("""
                update user_account set active=?, version=version+1, auth_version=auth_version+?
                where tenant_id=? and id=? returning auth_version
                """,Long.class,active,active?0:1,tenant,id);
        events.publishEvent(new br.com.comanda.shared.EventRegistry.AccountCut(id,version));
    }
}
