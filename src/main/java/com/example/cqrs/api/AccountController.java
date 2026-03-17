package com.example.cqrs.api;

import com.example.cqrs.command.handler.AccountCommandHandler;
import com.example.cqrs.command.model.*;
import com.example.cqrs.domain.event.DomainEvent;
import com.example.cqrs.projection.model.AccountView;
import com.example.cqrs.query.handler.AccountQueryHandler;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST API — thin layer that delegates to command/query handlers.
 * Notice the asymmetry: commands return 201/202, queries return the read model.
 */
@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountCommandHandler commandHandler;
    private final AccountQueryHandler queryHandler;

    // -------------------------------------------------------------------------
    // COMMANDS (Write side)
    // -------------------------------------------------------------------------

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> openAccount(@Valid @RequestBody OpenAccountCommand cmd) {
        String accountId = commandHandler.handle(cmd);
        return Map.of("accountId", accountId);
    }

    @PostMapping("/{accountId}/deposit")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void deposit(@PathVariable String accountId,
                        @Valid @RequestBody DepositMoneyCommand cmd) {
        commandHandler.handle(new DepositMoneyCommand(accountId, cmd.amount(), cmd.description()));
    }

    @PostMapping("/{accountId}/withdraw")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void withdraw(@PathVariable String accountId,
                         @Valid @RequestBody WithdrawMoneyCommand cmd) {
        commandHandler.handle(new WithdrawMoneyCommand(accountId, cmd.amount(), cmd.description()));
    }

    @DeleteMapping("/{accountId}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void closeAccount(@PathVariable String accountId,
                              @Valid @RequestBody CloseAccountCommand cmd) {
        commandHandler.handle(new CloseAccountCommand(accountId, cmd.reason()));
    }

    // -------------------------------------------------------------------------
    // QUERIES (Read side)
    // -------------------------------------------------------------------------

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountView> getAccount(@PathVariable String accountId) {
        return ResponseEntity.ok(queryHandler.getAccount(accountId));
    }

    @GetMapping("/{accountId}/events")
    public ResponseEntity<List<DomainEvent>> getEventHistory(@PathVariable String accountId) {
        return ResponseEntity.ok(queryHandler.getEventHistory(accountId));
    }
}
