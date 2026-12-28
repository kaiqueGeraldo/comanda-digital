package br.com.comanda.identity;

import jakarta.validation.constraints.*;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public record OwnerAccounts(JdbcTemplate jdbc, PasswordEncoder encoder) {
    public record Input(@NotBlank String name, @NotBlank @Email @Size(max=254) String email,
                        @NotNull String temporaryPassword) {
        public Input { email = Passwords.normalize(email); }
        @Override public String toString() { return "OwnerInput"; }
    }

    public boolean valid(Input owner) {
        return Passwords.valid(owner.temporaryPassword());
    }

    public String hash(Input owner) {
        return encoder.encode(owner.temporaryPassword());
    }

    public UUID create(UUID tenant, Input owner, String hash) {
        UUID id = UUID.randomUUID();
        jdbc.update("""
            insert into user_account (id,tenant_id,name,email,password_hash,role,active,must_change_password)
            values (?,?,?,?,?,'OWNER',true,true)
            """, id, tenant, owner.name(), owner.email(), hash);
        return id;
    }

    public int revokeAll(UUID tenant) {
        return jdbc.update("update user_account set auth_version=auth_version+1 where tenant_id=?", tenant);
    }
}
