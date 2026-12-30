package br.com.comanda.ordering;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.shared.*;
import br.com.comanda.tenant.StoreCommands;
import java.util.*;
import java.util.function.Function;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public record Commands(StoreCommands store, Idempotency keys) {
    public record Context(UUID tenant, Audit.Command audit) {
        public UUID actor() { return audit.actor(); }
    }

    public Object run(Account actor,String operation,UUID target,Idempotency.Request<?> request,int status,
                      Function<Context,?> work) {
        return run(actor,operation,target,request,status,work,()->{});
    }

    public Object run(Account actor,String operation,UUID target,Idempotency.Request<?> request,int status,
                      Function<Context,?> work,Runnable replay) {
        var reservation=keys.prepare(actor.tenantId(),actor.id(),operation,target,request);
        var ctx=new Context(actor.tenantId(),new Audit.Command(actor.id(),actor.role(),UUID.randomUUID()));
        try {
            return store.write(actor,null,() -> {
                actor.checkExpiry();
                return keys.execute(reservation,actor::checkExpiry,status,() -> work.apply(ctx),replay);
            },true);
        } catch (DataIntegrityViolationException e) {
            if (e.getMostSpecificCause() instanceof PSQLException pg && "23505".equals(pg.getSQLState())
                    && pg.getServerErrorMessage()!=null) {
                String name=pg.getServerErrorMessage().getConstraint();
                if ("uq_pending_cancellation".equals(name)) throw Quantities.paused();
                if ("uq_active_table_order".equals(name)) throw Orders.alreadyOpen();
                if ("uq_open_shift".equals(name)) throw new ApiFailure(409,"SHIFT_ALREADY_OPEN","Já existe um turno aberto.");
            }
            throw e;
        }
    }

    public static void revision(Long value) {
        if (value==null || value<0 || value>9007199254740991L) throw ApiFailure.invalid("version");
    }

    public static ApiFailure invalidState() {
        return new ApiFailure(409,"INVALID_TRANSITION","A situação atual não permite esta ação.");
    }
}
