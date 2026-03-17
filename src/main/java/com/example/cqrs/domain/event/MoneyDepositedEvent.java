package com.example.cqrs.domain.event;

import java.math.BigDecimal;

/**
 * Fired when money is deposited into an account.
 */
public class MoneyDepositedEvent extends DomainEvent {

    private final BigDecimal amount;
    private final String description;

    public MoneyDepositedEvent(String accountId, BigDecimal amount, String description, long version) {
        super(accountId, "MONEY_DEPOSITED", version);
        this.amount = amount;
        this.description = description;
    }

    public BigDecimal getAmount()   { return amount; }
    public String getDescription()  { return description; }
}
