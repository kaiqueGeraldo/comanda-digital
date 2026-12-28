package br.com.comanda.identity;

import com.auth0.jwt.JWT;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TokensTest {
    @Test void validatesUtf8BytesAndWhitespace() {
        String key = "é".repeat(16);
        for (String invalid : new String[]{"x".repeat(31), " " + key, key + " ", key + "\t"}) {
            assertThrows(IllegalStateException.class, () -> new Tokens(invalid, 12, null));
        }
        assertDoesNotThrow(() -> new Tokens(key, 12, null));
        assertThrows(IllegalStateException.class, () -> new Tokens(key, 0, null));
    }

    @Test void expiryUsesConfiguredHours() {
        var tokens = new Tokens(UUID.randomUUID().toString(), 3, null);
        var admin = new Account();
        admin.id = UUID.randomUUID();
        admin.role = "ADMIN";
        long start = Instant.now().getEpochSecond();
        var result = tokens.issue(admin);
        assertEquals(result.expiresAt(), JWT.decode(result.token()).getExpiresAtAsInstant().getEpochSecond());
        assertTrue(result.expiresAt() >= start + 10800);
        assertTrue(result.expiresAt() <= Instant.now().getEpochSecond() + 10800);
    }
}
