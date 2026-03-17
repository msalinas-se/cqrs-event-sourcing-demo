package com.example.cqrs.domain.event;

import java.math.BigDecimal;

/**
 * Fired when money is withdrawn from an account.
 */
public class MoneyWithdrawnEvent extends DomainEvent {

    private final BigDecimal amount;
    private final String description;

    public MoneyWithdrawnEvent(String accountId, BigDecimal amount, String description, long version) {
        super(accountId, "MONEY_WITHDRAWN", version);
        this.amount = amount;
        this.description = description;
    }

    public BigDecimal getAmount()   { return amount; }
    public String getDescription()  { return description; }
}
