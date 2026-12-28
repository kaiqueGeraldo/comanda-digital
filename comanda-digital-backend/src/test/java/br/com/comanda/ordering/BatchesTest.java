package br.com.comanda.ordering;

import java.math.BigDecimal;
import java.util.UUID;
import br.com.comanda.shared.ApiFailure;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BatchesTest {
    @Test void exactCentsAndLimit() {
        for (String price:new String[]{"0.01","999999999999.99"}) {
            var line=new Batches.Line(UUID.randomUUID(),999,price,null);
            assertEquals(new BigDecimal(price).multiply(BigDecimal.valueOf(999)),Batches.total(line,new BigDecimal(price)));
            assertThrows(ApiFailure.class,()->Batches.total(line,BigDecimal.TEN));
        }
        var max=new BigDecimal("999999999999999999.99");
        assertEquals(max,Batches.accumulate(max.subtract(BigDecimal.ONE),BigDecimal.ONE));
        assertThrows(ApiFailure.class,()->Batches.accumulate(max,new BigDecimal("0.01")));
    }
}
