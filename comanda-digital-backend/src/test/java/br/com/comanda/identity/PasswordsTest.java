package br.com.comanda.identity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PasswordsTest {
    @Test void bcryptLimits() {
        assertTrue(Passwords.valid("😀".repeat(18)));
        assertFalse(Passwords.valid("😀".repeat(19)));
        assertFalse(Passwords.valid("abcdefgh" + Character.MIN_HIGH_SURROGATE));
        assertTrue(Passwords.valid("á".repeat(36)));
        assertFalse(Passwords.valid("á".repeat(36) + "a"));
        assertFalse(Passwords.valid("😀".repeat(7)));
        assertFalse(Passwords.valid(" ".repeat(10)));
        assertEquals("a@b.test", Passwords.normalize(" A@B.test "));
    }
}
