package com.example.cqrs.query.handler;

import com.example.cqrs.domain.event.DomainEvent;
import com.example.cqrs.eventstore.EventStore;
import com.example.cqrs.projection.AccountProjectionService;
import com.example.cqrs.projection.model.AccountView;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * QUERY side: handles all read operations.
 *
 * - getAccount()     → served from Redis (fast, O(1))
 * - getEventHistory() → reads raw events from PostgreSQL (audit trail)
 *
 * Completely isolated from the command side — could run in a separate service.
 */
@Service
@RequiredArgsConstructor
public class AccountQueryHandler {

    private final AccountProjectionService projectionService;
    private final EventStore eventStore;

    public AccountView getAccount(String accountId) {
        return projectionService.find(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));
    }

    public List<DomainEvent> getEventHistory(String accountId) {
        List<DomainEvent> events = eventStore.loadEvents(accountId);
        if (events.isEmpty()) {
            throw new IllegalArgumentException("Account not found: " + accountId);
        }
        return events;
    }
}
