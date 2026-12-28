package br.com.comanda.tenant;

import br.com.comanda.shared.ApiFailure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StorePolicyTest {
    @Test void roles() {
        for (String role:new String[]{"OWNER","ADMIN","MANAGER"}) {
            assertFalse(Team.allowed("MANAGER",role));
            assertEquals(role.equals("MANAGER"),Team.allowed("OWNER",role));
        }
        assertTrue(Team.allowed("MANAGER","KITCHEN"));
    }

    @Test void limits() {
        StoreInput.text("🍕".repeat(50),"label",50);
        assertThrows(ApiFailure.class,()->StoreInput.text("🍕".repeat(51),"label",50));
        assertThrows(ApiFailure.class,()->StoreInput.decimal("1.001",false));
        assertThrows(ApiFailure.class,()->StoreInput.decimal("0.00",false));
        assertEquals(0,StoreInput.decimal("0.00",true).signum());
        assertThrows(ApiFailure.class,()->StoreCommands.check(1,0));
    }
}
