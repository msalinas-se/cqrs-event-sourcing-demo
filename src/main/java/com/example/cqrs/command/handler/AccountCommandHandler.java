package com.example.cqrs.command.handler;

import com.example.cqrs.command.model.*;
import com.example.cqrs.domain.aggregate.AccountAggregate;
import com.example.cqrs.domain.event.DomainEvent;
import com.example.cqrs.eventstore.EventStore;
import com.example.cqrs.projection.AccountProjectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * COMMAND side: handles all write operations.
 *
 * Flow:
 *   1. Load events from event store → reconstitute aggregate
 *   2. Execute command → aggregate emits new event(s)
 *   3. Persist new events to event store
 *   4. Update read projection (Redis)
 *
 * No SELECT * FROM accounts — state is rebuilt from events only.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountCommandHandler {

    private final EventStore eventStore;
    private final AccountProjectionService projectionService;

    @Transactional
    public String handle(OpenAccountCommand cmd) {
        String accountId = UUID.randomUUID().toString();
        AccountAggregate account = AccountAggregate.open(
                accountId, cmd.ownerId(), cmd.ownerName(),
                cmd.initialBalance(), cmd.currency());

        saveAndProject(account);
        log.info("Account opened: {}", accountId);
        return accountId;
    }

    @Transactional
    public void handle(DepositMoneyCommand cmd) {
        AccountAggregate account = load(cmd.accountId());
        account.deposit(cmd.amount(), cmd.description());
        saveAndProject(account);
        log.info("Deposited {} to account {}", cmd.amount(), cmd.accountId());
    }

    @Transactional
    public void handle(WithdrawMoneyCommand cmd) {
        AccountAggregate account = load(cmd.accountId());
        account.withdraw(cmd.amount(), cmd.description());
        saveAndProject(account);
        log.info("Withdrew {} from account {}", cmd.amount(), cmd.accountId());
    }

    @Transactional
    public void handle(CloseAccountCommand cmd) {
        AccountAggregate account = load(cmd.accountId());
        account.close(cmd.reason());
        saveAndProject(account);
        log.info("Account closed: {}", cmd.accountId());
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private AccountAggregate load(String accountId) {
        List<DomainEvent> events = eventStore.loadEvents(accountId);
        if (events.isEmpty()) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }
        return AccountAggregate.reconstitute(events);
    }

    private void saveAndProject(AccountAggregate account) {
        List<DomainEvent> newEvents = account.getUncommittedEvents();
        eventStore.saveEvents(account.getId(), newEvents);
        projectionService.project(account);
        account.clearUncommittedEvents();
    }
}
