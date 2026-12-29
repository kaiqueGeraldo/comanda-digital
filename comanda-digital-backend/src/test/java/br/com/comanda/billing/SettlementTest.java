package br.com.comanda.billing;

import java.math.BigDecimal;
import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static br.com.comanda.billing.Settlement.*;

class SettlementTest {
    @Test void dates() {
        var zone=ZoneId.of("America/New_York");
        var cut=LocalTime.of(5,0);
        assertEquals(LocalDate.of(2025,12,31),day(Instant.parse("2026-01-01T09:59:00Z"),zone,cut));
        assertEquals(LocalDate.of(2026,1,1),day(Instant.parse("2026-01-01T10:00:00Z"),zone,cut));
        for (int h:new int[]{5,6}) assertEquals(LocalDate.of(2026,10,31),
                day(Instant.parse("2026-11-01T0"+h+":30:00Z"),zone,cut));
    }
    @Test void portions() {
        var max=new BigDecimal("999999999999999999.99");
        assertEquals(ZERO,fee(max,ZERO));
        assertEquals("0.01",fee(new BigDecimal("0.05"),BigDecimal.TEN).toPlainString());
        assertEquals(max,split(max.add(fee(max,new BigDecimal("100"))),max,"PIX").balance());
        assertEquals("0.01",split(new BigDecimal("0.01"),new BigDecimal("0.02"),"CASH").change().toPlainString());
        for (String method:new String[]{"DEBIT_CARD","CREDIT_CARD","PIX"})
            assertThrows(br.com.comanda.shared.ApiFailure.class,()->split(BigDecimal.ONE,BigDecimal.TEN,method));
        assertThrows(br.com.comanda.shared.ApiFailure.class,()->checked(BigDecimal.TEN.pow(29).setScale(2)));
    }
}
