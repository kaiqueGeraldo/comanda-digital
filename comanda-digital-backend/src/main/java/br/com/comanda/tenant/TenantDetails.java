package br.com.comanda.tenant;

import java.time.ZoneId;
import java.util.Locale;
import java.util.Set;

record TenantDetails(String name, String displayName, String slug, String timezone) {
    private static final Set<String> ZONES = ZoneId.getAvailableZoneIds();

    TenantDetails {
        validateName(name, "name");
        validateName(displayName, "displayName");
        slug = slug.strip().toLowerCase(Locale.ROOT);
        if (slug.length() > 63 || !slug.matches("[a-z0-9]+(-[a-z0-9]+)*")) throw Failure.invalid("slug");
        if (timezone.length() > 100 || !timezone.contains("/") || timezone.startsWith("Etc/")
                || timezone.startsWith("SystemV/") || !ZONES.contains(timezone)) throw Failure.invalid("timezone");
    }

    static void validateName(String value, String field) {
        if (!value.matches("(?U)\\S(?:.*\\S)?") || value.codePointCount(0, value.length()) > 150
                || value.codePoints().anyMatch(c -> Character.isISOControl(c) || Character.getType(c) == Character.SURROGATE))
            throw Failure.invalid(field);
    }
}
