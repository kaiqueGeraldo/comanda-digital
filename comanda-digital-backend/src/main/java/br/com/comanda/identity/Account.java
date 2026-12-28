package br.com.comanda.identity;

import br.com.comanda.tenant.Tenant;
import jakarta.persistence.*;
import java.util.UUID;

@Entity
@Table(name = "user_account")
public class Account {
    @Id UUID id;
    String name;
    String email;
    String passwordHash;
    String role;
    boolean active;
    boolean mustChangePassword;
    long authVersion;
    long version;
    @ManyToOne(fetch = FetchType.LAZY) Tenant tenant;

    @Transient java.time.Instant expiresAt;
    public void checkExpiry() {
        if (expiresAt == null || !expiresAt.isAfter(java.time.Instant.now()))
            throw br.com.comanda.shared.ApiFailure.revoked();
    }

    public UUID id() { return id; }
    public UUID tenantId() { return tenant.id(); }
    public String role() { return role; }

    boolean enabled() {
        return active && (tenant == null || tenant.active());
    }

    Identity identity() {
        return new Identity(id, name, email, role, tenant == null ? null : tenant.id(), tenant == null ? null : tenant.displayName(), mustChangePassword);
    }
}

record Identity(UUID id, String name, String email, String role, UUID tenantId, String tenantName, boolean mustChangePassword) {}
