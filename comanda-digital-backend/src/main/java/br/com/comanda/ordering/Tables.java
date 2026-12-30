package br.com.comanda.ordering;

import br.com.comanda.shared.ApiFailure;
import br.com.comanda.tenant.*;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.web.bind.annotation.*;

import static br.com.comanda.tenant.StoreInput.*;

@RestController
@RequestMapping("/store/tables")
class Tables extends StoreCollection<Tables.Create,Tables.Update> {
    record Create(@NotNull String label, @NotNull @Positive Integer capacity) {}
    record Update(@NotNull String label, @NotNull @Positive Integer capacity, @NotNull @PositiveOrZero @Max(9007199254740991L) Long version) implements Edit {}

    private final org.springframework.context.ApplicationEventPublisher events;

    Tables(StoreCommands commands, org.springframework.context.ApplicationEventPublisher events) {
        super(commands,"dining_table","r.label,r.capacity,r.created_at as \"createdAt\",r.updated_at as \"updatedAt\"",
                "","label","TABLE","label","capacity","active","version");
        this.events=events;
    }

    protected void validateCreate(Create input) { text(input.label,"label",50); }
    protected void validateUpdate(Update input) { text(input.label,"label",50); }

    protected void transition(UUID tenant, UUID id, boolean active, Map<String,Object> current) {
        if (!active && Orders.hasActiveOrder(commands.jdbc(),tenant,id))
            throw new ApiFailure(409,"TABLE_IN_USE","Encerre a comanda antes de desativar a mesa.");
        super.transition(tenant,id,active,current);
        signal(tenant,active?"TABLE_ACTIVATED":"TABLE_DEACTIVATED",id);
    }

    protected void insert(UUID tenant, UUID id, Create input, String ignored) {
        commands.jdbc().update("insert into dining_table (tenant_id,id,label,capacity) values (?,?,?,?)",
                tenant,id,input.label,input.capacity);
        signal(tenant,"TABLE_CREATED",id);
    }

    protected boolean unchanged(Update input, Map<String,Object> row) {
        return input.label.equals(row.get("label")) && input.capacity.equals(row.get("capacity"));
    }

    protected void update(UUID tenant, UUID id, Update input, Map<String,Object> current) {
        commands.jdbc().update("""
                update dining_table set label=?,capacity=?,version=version+1,updated_at=clock_timestamp()
                where tenant_id=? and id=?
                """,input.label,input.capacity,tenant,id);
        if (!input.label.equals(current.get("label"))) {
            signal(tenant,"TABLE_LABEL_CHANGED",id);
            if (commands.jdbc().queryForObject("""
                    select exists(select 1 from customer_order o
                    join order_batch b on b.tenant_id=o.tenant_id and b.order_id=o.id
                    join order_item i on i.tenant_id=b.tenant_id and i.batch_id=b.id
                    """+Quantities.JOIN+"""
                    where q.valid>0 and o.tenant_id=? and o.table_id=? and i.production_status in ('PENDING','IN_PROGRESS'))
                    """,Boolean.class,tenant,id)) signal(tenant,"QUEUE_LABEL_CHANGED",null);
        } else if (Boolean.TRUE.equals(current.get("active"))) signal(tenant,"TABLE_UPDATED",id);
    }

    private void signal(UUID tenant,String type,UUID id) {
        events.publishEvent(br.com.comanda.shared.Signal.table(tenant,type,id));
    }
}
