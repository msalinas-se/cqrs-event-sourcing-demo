package com.example.cqrs.domain.aggregate;

import com.example.cqrs.domain.event.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * BankAccount Aggregate.
 *
 * State is never stored directly — it is always reconstructed by
 * replaying domain events from the event store (Event Sourcing pattern).
 *
 * Pending events (uncommitted) are collected here and flushed after persistence.
 */
public class AccountAggregate {

    private String id;
    private String ownerId;
    private String ownerName;
    private BigDecimal balance;
    private String currency;
    private boolean closed;
    private long version = 0;

    private final List<DomainEvent> uncommittedEvents = new ArrayList<>();

    // -------------------------------------------------------------------------
    // Factory — raises AccountOpenedEvent
    // -------------------------------------------------------------------------

    public static AccountAggregate open(String accountId, String ownerId,
                                        String ownerName, BigDecimal initialBalance,
                                        String currency) {
        AccountAggregate account = new AccountAggregate();
        account.applyAndRecord(new AccountOpenedEvent(
                accountId, ownerId, ownerName, initialBalance, currency, 1));
        return account;
    }

    // -------------------------------------------------------------------------
    // Commands — each raises one or more events
    // -------------------------------------------------------------------------

    public void deposit(BigDecimal amount, String description) {
        if (closed) throw new IllegalStateException("Cannot deposit into a closed account");
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Deposit amount must be positive");

        applyAndRecord(new MoneyDepositedEvent(id, amount, description, version + 1));
    }

    public void withdraw(BigDecimal amount, String description) {
        if (closed) throw new IllegalStateException("Cannot withdraw from a closed account");
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        if (balance.compareTo(amount) < 0)
            throw new IllegalStateException("Insufficient funds");

        applyAndRecord(new MoneyWithdrawnEvent(id, amount, description, version + 1));
    }

    public void close(String reason) {
        if (closed) throw new IllegalStateException("Account is already closed");
        applyAndRecord(new AccountClosedEvent(id, reason, version + 1));
    }

    // -------------------------------------------------------------------------
    // Event sourcing — reconstruct state by replaying events
    // -------------------------------------------------------------------------

    public static AccountAggregate reconstitute(List<DomainEvent> events) {
        AccountAggregate account = new AccountAggregate();
        events.forEach(account::apply);
        return account;
    }

    private void applyAndRecord(DomainEvent event) {
        apply(event);
        uncommittedEvents.add(event);
    }

    private void apply(DomainEvent event) {
        if (event instanceof AccountOpenedEvent e) {
            this.id = e.getAggregateId();
            this.ownerId = e.getOwnerId();
            this.ownerName = e.getOwnerName();
            this.balance = e.getInitialBalance();
            this.currency = e.getCurrency();
            this.closed = false;
        } else if (event instanceof MoneyDepositedEvent e) {
            this.balance = this.balance.add(e.getAmount());
        } else if (event instanceof MoneyWithdrawnEvent e) {
            this.balance = this.balance.subtract(e.getAmount());
        } else if (event instanceof AccountClosedEvent) {
            this.closed = true;
        }
        this.version = event.getVersion();
    }

    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    public String getId()           { return id; }
    public String getOwnerId()      { return ownerId; }
    public String getOwnerName()    { return ownerName; }
    public BigDecimal getBalance()  { return balance; }
    public String getCurrency()     { return currency; }
    public boolean isClosed()       { return closed; }
    public long getVersion()        { return version; }

    public List<DomainEvent> getUncommittedEvents() {
        return Collections.unmodifiableList(uncommittedEvents);
    }

    public void clearUncommittedEvents() {
        uncommittedEvents.clear();
    }
}
