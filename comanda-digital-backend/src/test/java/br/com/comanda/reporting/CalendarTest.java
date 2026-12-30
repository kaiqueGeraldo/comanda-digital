package br.com.comanda.reporting;

import br.com.comanda.tenant.BusinessCalendar;
import br.com.comanda.shared.ApiFailure;
import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CalendarTest {
    @Test void boundaries() {
        var calendar=new BusinessCalendar(ZoneId.of("America/New_York"),LocalTime.of(5,0));
        for (String time:List.of("07:00:00","09:59:59.999999"))
            assertEquals("2026-12-31",calendar.day(Instant.parse("2027-01-01T"+time+"Z")).toString());
        var at=Instant.parse("2027-01-01T10:00:00Z");
        assertEquals("2027-01-01",calendar.day(at).toString());
        var week=ReportQuery.parse("summary","period=WEEK").context(at,calendar);
        assertEquals("05:00",week.businessDayStart());
        assertEquals("05:03",ReportQuery.parse("summary",null)
                .context(at,new BusinessCalendar(calendar.zone(),LocalTime.of(5,3,10))).businessDayStart());
        assertEquals("2026-12-28",week.startDate().toString());
        assertEquals("2027-01-04",week.endDateExclusive().toString());
        var midnight=new BusinessCalendar(ZoneOffset.UTC,LocalTime.MIDNIGHT);
        assertEquals("2024-02-29",midnight.day(Instant.parse("2024-02-29T00:00:00Z")).toString());
        var dst=new BusinessCalendar(calendar.zone(),LocalTime.of(2,30));
        for (String time:List.of("05:30","06:30"))
            assertEquals("2026-10-31",dst.day(Instant.parse("2026-11-01T"+time+":00Z")).toString());
        assertEquals("2026-03-08",dst.day(Instant.parse("2026-03-08T07:00:00Z")).toString());
        assertEquals("5.01",ReportSnapshot.ticket(new BigDecimal("10.01"),2));
        assertEquals("0.00",ReportSnapshot.ticket(BigDecimal.ZERO,0));
        assertEquals("9007199254740993.01",ReportSnapshot.ticket(new BigDecimal("9007199254740993.01"),1));
        for(String raw:List.of("date=2026-02-30","date=2025-02-29","date=9999-12-31","date=0000-01-01",
                "period=DAY&","period=DAY&&page=0","page","%70age=1&page=1","page=-1","size=101",
                "period=%ZX","page=21474837","status=OPEN","tenantId=x","serviceType=table"))
            assertThrows(ApiFailure.class,()->ReportQuery.parse("orders",raw).context(at,calendar),raw);
    }
}
