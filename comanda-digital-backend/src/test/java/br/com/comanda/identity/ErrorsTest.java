package br.com.comanda.identity;

import br.com.comanda.shared.Errors;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(OutputCaptureExtension.class)
class ErrorsTest {
    @Test void separatesFailuresWithoutLoggingExceptionMessages(CapturedOutput output) {
        String sensitive = UUID.randomUUID().toString();
        var unavailable = Errors.serverFailure(new DataAccessResourceFailureException(sensitive));
        var integrity = Errors.serverFailure(new org.springframework.dao.DataIntegrityViolationException(sensitive));
        assertFalse(integrity.getBody().toString().contains(sensitive));
        var internal = Errors.serverFailure(new IllegalStateException(sensitive));
        assertEquals(503, unavailable.getStatusCode().value());
        assertEquals("UNAVAILABLE", unavailable.getBody().code());
        assertEquals(500, internal.getStatusCode().value());
        assertEquals("INTERNAL_ERROR", internal.getBody().code());
        assertTrue(output.getAll().contains("ERROR"));
        assertTrue(output.getAll().contains("IllegalStateException"));
        assertFalse(output.getAll().contains(sensitive));
    }
}
