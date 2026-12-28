package br.com.comanda.ordering;

import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ProductionTest {
    @Test void oneSuccessorPerStageAndNoTransitionFromDelivered() {
        var path=List.of("PENDING","IN_PROGRESS","READY","DELIVERED");
        var steps=Items.Step.values();
        assertEquals(path.size()-1,steps.length);
        for (int i=0;i<steps.length;i++) {
            assertEquals(path.get(i),steps[i].from);
            assertEquals(path.get(i+1),steps[i].to);
        }
    }
}
