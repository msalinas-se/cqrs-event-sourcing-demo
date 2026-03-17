package com.example.cqrs.command.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record WithdrawMoneyCommand(
        @NotBlank String accountId,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotBlank String description
) {}
