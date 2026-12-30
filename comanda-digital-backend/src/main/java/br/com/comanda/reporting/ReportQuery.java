package br.com.comanda.reporting;

import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.BusinessCalendar;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

record ReportQuery(String period,LocalDate date,int page,int size,String status,String serviceType) {
    private static final DateTimeFormatter CUT=DateTimeFormatter.ofPattern("HH:mm",Locale.ROOT);

    record Context(String period,LocalDate date,LocalDate today,LocalDate startDate,LocalDate endDateExclusive,
                   Instant queriedAt,String timezone,String businessDayStart) {}

    static ApiFailure invalid() {
        return new ApiFailure(400,"VALIDATION_ERROR","Confira os parâmetros do relatório.");
    }

    static ReportQuery parse(String view,String raw) {
        var allowed=new HashSet<>(Set.of("date","period"));
        if (!view.equals("summary")) allowed.addAll(Set.of("page","size"));
        if (view.equals("orders")) allowed.addAll(Set.of("status","serviceType"));
        var values=new HashMap<String,String>();
        try {
            if (raw!=null) for (String pair:raw.split("&",-1)) {
                String[] parts=pair.split("=",2);
                if (parts.length!=2) throw invalid();
                String key=URLDecoder.decode(parts[0],StandardCharsets.UTF_8);
                String value=URLDecoder.decode(parts[1],StandardCharsets.UTF_8);
                if (!allowed.remove(key) || value.isBlank()) throw invalid();
                values.put(key,value);
            }
            String period=values.getOrDefault("period","DAY"),date=values.get("date");
            String status=values.get("status"),service=values.get("serviceType");
            if (!period.matches("DAY|WEEK|MONTH|YEAR") || date!=null && !date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")
                    || status!=null && !status.matches("CLOSED|CANCELLED") || service!=null && !service.matches("TABLE|COUNTER"))
                throw invalid();
            return new ReportQuery(period,date==null?null:LocalDate.parse(date),
                    number(values.getOrDefault("page","0"),0,21474836),
                    number(values.getOrDefault("size","20"),1,100),status,service);
        } catch (IllegalArgumentException | DateTimeException ex) { throw invalid(); }
    }

    private static int number(String text,int min,int max) {
        if (!text.matches("[0-9]+")) throw invalid();
        int n=Integer.parseInt(text);
        if (n<min || n>max) throw invalid();
        return n;
    }

    Context context(Instant at,BusinessCalendar calendar) {
        LocalDate today=calendar.day(at),anchor=date==null?today:date;
        LocalDate start=switch(period) {
            case "WEEK" -> anchor.with(DayOfWeek.MONDAY);
            case "MONTH" -> anchor.withDayOfMonth(1);
            case "YEAR" -> anchor.withDayOfYear(1);
            default -> anchor;
        };
        LocalDate end=switch(period) {
            case "WEEK" -> start.plusWeeks(1);
            case "MONTH" -> start.plusMonths(1);
            case "YEAR" -> start.plusYears(1);
            default -> start.plusDays(1);
        };
        if (start.getYear()<1 || end.getYear()>9999) throw invalid();
        return new Context(period,anchor,today,start,end,at,calendar.zone().getId(),calendar.cut().format(CUT));
    }
}
