package com.example.cqrs.command.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record OpenAccountCommand(
        @NotBlank String ownerId,
        @NotBlank String ownerName,
        @NotNull @DecimalMin("0.0") BigDecimal initialBalance,
        @NotBlank String currency
) {}
