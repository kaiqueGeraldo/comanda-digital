package br.com.comanda.ordering;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuantitiesTest {
    @Test void reservationsRemainBillable() {
        for (int original:new int[]{1,3,999}) {
            assertEquals(original,new Quantities(original,0,original).valid());
            assertEquals(1,new Quantities(original,original-1,1).valid());
            assertEquals(0,new Quantities(original,original,0).valid());
            assertThrows(IllegalStateException.class,()->new Quantities(original,original,1));
            assertThrows(IllegalStateException.class,()->new Quantities(original,original+1,0));
        }
    }
}
