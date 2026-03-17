package com.example.cqrs.domain.event;

/**
 * Fired when an account is closed.
 */
public class AccountClosedEvent extends DomainEvent {

    private final String reason;

    public AccountClosedEvent(String accountId, String reason, long version) {
        super(accountId, "ACCOUNT_CLOSED", version);
        this.reason = reason;
    }

    public String getReason() { return reason; }
}
