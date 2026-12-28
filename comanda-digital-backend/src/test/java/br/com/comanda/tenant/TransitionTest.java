package br.com.comanda.tenant;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransitionTest {
    @Test void requiresCurrentVersionAndOppositeState() {
        for (boolean active : new boolean[]{true,false}) {
            var row = new TenantService.View(null,null,null,null,null,active,2,null,null);
            row.check(2);
            row.transition(!active);
            assertEquals("STALE_VERSION", assertThrows(Failure.class, () -> row.check(1)).problem.get("code"));
            assertEquals("INVALID_TRANSITION", assertThrows(Failure.class, () -> row.transition(active)).problem.get("code"));
        }
    }
}
