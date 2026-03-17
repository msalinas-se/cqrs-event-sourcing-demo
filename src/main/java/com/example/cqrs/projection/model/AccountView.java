package com.example.cqrs.projection.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Read model (projection) stored in Redis.
 * Denormalized and optimized for queries — completely separate from the write model.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountView implements Serializable {

    private String accountId;
    private String ownerId;
    private String ownerName;
    private BigDecimal balance;
    private String currency;
    private boolean closed;
    private long version;
}
