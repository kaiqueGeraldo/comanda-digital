package br.com.comanda.tenant;

import br.com.comanda.identity.Account;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.LocalTime;
import java.util.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/settings")
record Settings(StoreCommands commands,org.springframework.context.ApplicationEventPublisher events) {
    record Update(@NotNull String serviceFeePercentage, @NotNull @Pattern(regexp="HIGHEST_PRICE|AVERAGE_PRICE") String pizzaPricingRule,
                  @NotNull Boolean allowWaiterCloseOrder, @NotNull @Pattern(regexp="([01][0-9]|2[0-3]):[0-5][0-9]") String businessDayStart,
                  @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) {}

    private Map<String,Object> read(UUID tenant, boolean lock) {
        return commands.jdbc().queryForMap("""
                select t.display_name as "displayName",t.timezone,s.service_fee_percentage::text as "serviceFeePercentage",
                s.pizza_pricing_rule as "pizzaPricingRule",s.allow_waiter_close_order as "allowWaiterCloseOrder",
                to_char(s.business_day_start,'HH24:MI') as "businessDayStart",s.version
                from tenant_settings s join tenant t on t.id=s.tenant_id where s.tenant_id=?
                """+(lock?" for update of s":""),tenant);
    }

    @GetMapping
    Object get(@AuthenticationPrincipal Account actor, @RequestParam Map<String,String> query) {
        noQuery(query);
        return read(actor.tenantId(),false);
    }

    @PutMapping(consumes="application/json")
    Object save(@AuthenticationPrincipal Account actor, @Valid @RequestBody Update input, @RequestParam Map<String,String> query) {
        noQuery(query);
        var fee=decimal(input.serviceFeePercentage,true);
        UUID tenant=actor.tenantId();
        return commands.write(actor,null,() -> {
            var row=read(tenant,true);
            StoreCommands.check((long)row.get("version"),input.version);
            if (input.serviceFeePercentage.equals(row.get("serviceFeePercentage"))
                    && input.pizzaPricingRule.equals(row.get("pizzaPricingRule"))
                    && input.businessDayStart.equals(row.get("businessDayStart"))
                    && input.allowWaiterCloseOrder.equals(row.get("allowWaiterCloseOrder"))) return row;
            commands.jdbc().update("""
                    update tenant_settings set service_fee_percentage=?,pizza_pricing_rule=?,allow_waiter_close_order=?,
                    business_day_start=?,version=version+1 where tenant_id=?
                    """,fee,input.pizzaPricingRule,input.allowWaiterCloseOrder,LocalTime.parse(input.businessDayStart),tenant);
            var after=read(tenant,false);
            commands.event(actor,"TENANT_SETTINGS",tenant,"SETTINGS_UPDATED",row,after,
                    "serviceFeePercentage","pizzaPricingRule","allowWaiterCloseOrder","businessDayStart","version");
            if (!input.serviceFeePercentage.equals(row.get("serviceFeePercentage"))
                    || !input.allowWaiterCloseOrder.equals(row.get("allowWaiterCloseOrder")))
                events.publishEvent(br.com.comanda.shared.Signal.order(tenant,"CHECKOUT_SETTINGS_CHANGED",null));
            return after;
        });
    }
}
