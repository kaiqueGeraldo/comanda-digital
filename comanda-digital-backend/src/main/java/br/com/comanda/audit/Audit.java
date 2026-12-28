package br.com.comanda.audit;

import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public record Audit(JdbcTemplate jdbc, ObjectMapper mapper) {
    public record Command(UUID actor, String role, UUID correlation) {}

    public void tenant(Command command, UUID target, String action, Map<String, ?> changes) {
        record(command, target, "TENANT", target, action, changes);
    }

    public void record(Command command, UUID tenant, String type, UUID target, String action, Map<String, ?> changes) {
        record(command,tenant,type,target,action,changes,null);
    }

    public void record(Command command, UUID tenant, String type, UUID target, String action, Map<String, ?> changes, String reason) {
        jdbc.update("""
            insert into audit_event (id,tenant_id,actor_id,actor_role,action,target_type,target_id,correlation_id,changes,reason)
            values (?,?,?,?,?,?,?,?,?::jsonb,?)
            """, UUID.randomUUID(), tenant, command.actor(), command.role(), action, type, target,
                command.correlation(), mapper.writeValueAsString(changes), reason);
    }
}
