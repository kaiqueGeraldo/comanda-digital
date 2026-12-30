package br.com.comanda.tenant;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public record CalendarService(JdbcTemplate db) {
    public record Preferences(BusinessCalendar calendar,boolean waiter,BigDecimal rate) {}

    // A unidade já está estável. Esta leitura bloqueia apenas a preferência.
    public Preferences preferences(UUID tenant) {
        return db.queryForObject("""
                select timezone,business_day_start,allow_waiter_close_order,service_fee_percentage
                from tenant_settings s join tenant t on t.id=s.tenant_id where s.tenant_id=? for share of s
                """,(rs,n)->new Preferences(new BusinessCalendar(ZoneId.of(rs.getString(1)),rs.getObject(2,LocalTime.class)),
                rs.getBoolean(3),rs.getBigDecimal(4)),tenant);
    }

    public BusinessCalendar lock(UUID tenant) { return preferences(tenant).calendar(); }
}
