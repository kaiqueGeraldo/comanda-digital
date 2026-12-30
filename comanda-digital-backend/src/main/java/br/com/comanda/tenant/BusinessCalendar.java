package br.com.comanda.tenant;

import java.time.*;

public record BusinessCalendar(ZoneId zone, LocalTime cut) {
    public LocalDate day(Instant at) {
        var local=at.atZone(zone);
        return local.toLocalDate().minusDays(local.toLocalTime().isBefore(cut)?1:0);
    }
}
