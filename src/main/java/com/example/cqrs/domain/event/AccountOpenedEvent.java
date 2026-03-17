package com.example.cqrs.domain.event;

import java.math.BigDecimal;

/**
 * Fired when a new bank account is opened.
 */
public class AccountOpenedEvent extends DomainEvent {

    private final String ownerId;
    private final String ownerName;
    private final BigDecimal initialBalance;
    private final String currency;

    public AccountOpenedEvent(String accountId, String ownerId, String ownerName,
                               BigDecimal initialBalance, String currency, long version) {
        super(accountId, "ACCOUNT_OPENED", version);
        this.ownerId = ownerId;
        this.ownerName = ownerName;
        this.initialBalance = initialBalance;
        this.currency = currency;
    }

    public String getOwnerId()          { return ownerId; }
    public String getOwnerName()        { return ownerName; }
    public BigDecimal getInitialBalance() { return initialBalance; }
    public String getCurrency()         { return currency; }
}
