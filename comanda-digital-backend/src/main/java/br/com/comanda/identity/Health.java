package br.com.comanda.identity;

import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
record Health(ApplicationAvailability availability, JdbcTemplate jdbc) {
    @GetMapping("/health")
    ResponseEntity<Void> health() {
        if (availability.getReadinessState() != ReadinessState.ACCEPTING_TRAFFIC) {
            return ResponseEntity.status(503).build();
        }
        jdbc.queryForObject("select 1", Integer.class);
        return ResponseEntity.ok().build();
    }
}
