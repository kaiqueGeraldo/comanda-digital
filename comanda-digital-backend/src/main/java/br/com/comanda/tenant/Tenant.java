package br.com.comanda.tenant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.util.UUID;

@Entity
public class Tenant {
    @Id private UUID id;
    private String name;
    private String displayName;
    private String slug;
    private String timezone;
    private java.time.Instant createdAt;
    private java.time.Instant updatedAt;
    private long version;

    public String displayName() { return displayName; }
    private boolean active;

    public UUID id() { return id; }
    public boolean active() { return active; }
}
