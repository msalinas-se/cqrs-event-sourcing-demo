package com.example.cqrs.command.model;

import jakarta.validation.constraints.NotBlank;

public record CloseAccountCommand(
        @NotBlank String accountId,
        @NotBlank String reason
) {}
