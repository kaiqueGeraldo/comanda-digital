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
        jdbc.update("""
            insert into audit_event (id,tenant_id,actor_id,actor_role,action,target_type,target_id,correlation_id,changes)
            values (?,?,?,?,?,'TENANT',?,?,?::jsonb)
            """, UUID.randomUUID(), target, command.actor(), command.role(), action, target,
                command.correlation(), mapper.writeValueAsString(changes));
    }
}
