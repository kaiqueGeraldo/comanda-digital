package br.com.comanda.tenant;

import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record PizzaRule(JdbcTemplate db) {
    public String read(UUID tenant,boolean lock) {
        return db.queryForObject("select pizza_pricing_rule from tenant_settings where tenant_id=?"+
                (lock?" for share":""),String.class,tenant);
    }
}
