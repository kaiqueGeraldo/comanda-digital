package br.com.comanda.identity;

import br.com.comanda.shared.EventRegistry;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.context.ApplicationEventPublisher;

@Service
class SessionChanges {
    private final Accounts accounts;
    private final ApplicationEventPublisher events;

    SessionChanges(Accounts accounts, ApplicationEventPublisher events) {
        this.accounts = accounts;
        this.events = events;
    }

    @Transactional
    public int revoke(Account actor, String newHash) {
        int updated = newHash == null ? accounts.revokeSession(actor.id, actor.authVersion)
                : accounts.rotatePassword(actor.id, actor.authVersion, newHash);
        if (updated == 1) events.publishEvent(new EventRegistry.AccountCut(actor.id, actor.authVersion + 1));
        return updated;
    }
}
