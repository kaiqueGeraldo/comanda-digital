package br.com.comanda.shared;

import org.springframework.boot.availability.ApplicationAvailability;
import org.springframework.boot.availability.ReadinessState;
import org.springframework.http.ResponseEntity;
import javax.sql.DataSource;
import java.sql.SQLException;
import org.springframework.web.bind.annotation.*;

@RestController
record Health(ApplicationAvailability availability, DataSource source) {
    @GetMapping("/health")
    ResponseEntity<Void> health() {
        if (availability.getReadinessState() != ReadinessState.ACCEPTING_TRAFFIC) {
            return ResponseEntity.status(503).build();
        }
        try (var connection=source.getConnection()) {
            if (connection.isValid(1)) return ResponseEntity.ok().build();
        } catch (SQLException unavailable) {
            // A sonda não deve expor detalhes do banco.
        }
        return ResponseEntity.status(503).build();
    }
}
