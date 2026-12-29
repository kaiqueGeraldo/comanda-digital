package br.com.comanda.tenant;

import br.com.comanda.audit.Audit;
import br.com.comanda.identity.Account;
import br.com.comanda.identity.TeamAccounts;
import br.com.comanda.shared.ApiFailure;
import java.util.*;
import java.util.function.Supplier;
import org.postgresql.util.PSQLException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public record StoreCommands(JdbcTemplate jdbc, TransactionTemplate tx, TeamAccounts accounts, Audit audit) {
    private static final Map<String,String> CONFLICTS = Map.of("uq_account_email","ACCOUNT_CONFLICT",
            "uq_table_label","TABLE_CONFLICT","uq_category_name","CATEGORY_CONFLICT","uq_product_name","PRODUCT_CONFLICT",
            "uq_size_name","SIZE_CONFLICT","uq_flavor_name","FLAVOR_CONFLICT","uq_option_name","OPTION_CONFLICT");

    public <T> T write(Account actor, UUID accountTarget, Supplier<T> work) {
        return write(actor,accountTarget,work,false);
    }

    public <T> T write(Account actor, UUID accountTarget, Supplier<T> work, boolean boundLockWait) {
        try {
            return tx.execute(ignore -> {
                if (boundLockWait) jdbc.execute("set local lock_timeout='7s'");
                if (jdbc.queryForList("select id from tenant where id=? and active for share",
                        UUID.class,actor.tenantId()).isEmpty()) throw ApiFailure.revoked();
                accounts.lock(actor,accountTarget);
                return work.get();
            });
        } catch (DataIntegrityViolationException ex) {
            if (ex.getMostSpecificCause() instanceof PSQLException pg && "23505".equals(pg.getSQLState())
                    && pg.getServerErrorMessage()!=null && pg.getServerErrorMessage().getConstraint()!=null) {
                String code = CONFLICTS.get(pg.getServerErrorMessage().getConstraint());
                if (code!=null) throw new ApiFailure(409,code,"Não foi possível usar esses dados. Revise o cadastro.");
            }
            throw ex;
        }
    }

    public static void check(long actual, long expected) {
        if (actual!=expected) throw new ApiFailure(409,"STALE_VERSION",
                "Outra pessoa alterou este cadastro. Recarregue os dados para continuar.");
    }

    public void event(Account actor, String type, UUID id, String action, Map<String,Object> before,
                      Map<String,Object> after, String... fields) {
        var changes = new HashMap<String,Object>();
        for (String field : fields) {
            if (!after.containsKey(field)) continue;
            Object value = Objects.requireNonNull(after.get(field));
            if (value.equals(before.get(field))) continue;
            if (type.equals("USER_ACCOUNT") && (field.equals("email") || field.equals("name"))) {
                if (!before.isEmpty()) changes.put(field+"Changed",true);
            } else {
                changes.put(field, before.isEmpty() ? value : Map.of("before",before.get(field),"after",value));
            }
        }
        audit.record(new Audit.Command(actor.id(),actor.role(),UUID.randomUUID()),actor.tenantId(),type,id,action,changes);
    }
}
