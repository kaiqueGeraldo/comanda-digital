package br.com.comanda.reporting;

import br.com.comanda.tenant.BusinessCalendar;
import java.time.*;
import java.util.*;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class Reports {
    private final NamedParameterJdbcTemplate db;

    public Reports(NamedParameterJdbcTemplate db) { this.db=db; }

    @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public Object read(UUID tenant,String view,ReportQuery query) {
        var context=db.queryForObject("""
                select clock_timestamp(),timezone,business_day_start from tenant t
                join tenant_settings s on s.tenant_id=t.id where t.id=:tenant
                """,Map.of("tenant",tenant),(rs,n)->query.context(rs.getTimestamp(1).toInstant(),
                new BusinessCalendar(ZoneId.of(rs.getString(2)),rs.getObject(3,LocalTime.class))));
        var report=new ReportSnapshot(db,tenant,context,query);
        return switch(view) {
            case "summary" -> report.summary();
            case "products" -> report.products();
            case "orders" -> report.orders();
            case "shifts" -> report.shifts();
            case "cancellations" -> report.decisions();
            default -> throw ReportQuery.invalid();
        };
    }
}
