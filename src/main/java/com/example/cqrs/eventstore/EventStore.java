package com.example.cqrs.eventstore;

import com.example.cqrs.domain.event.*;
import com.example.cqrs.eventstore.entity.StoredEvent;
import com.example.cqrs.eventstore.repository.EventStoreRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * The Event Store — the heart of Event Sourcing.
 *
 * Serializes domain events to JSON and persists them.
 * Deserializes stored events back into domain objects for aggregate reconstitution.
 *
 * Think of it as an append-only ledger: events are NEVER updated or deleted.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class EventStore {

    private final EventStoreRepository repository;
    private final ObjectMapper objectMapper;

    public void saveEvents(String aggregateId, List<DomainEvent> events) {
        events.forEach(event -> {
            try {
                String payload = objectMapper.writeValueAsString(event);
                StoredEvent stored = new StoredEvent(
                        event.getEventId(),
                        aggregateId,
                        event.getEventType(),
                        payload,
                        event.getVersion(),
                        event.getOccurredOn()
                );
                repository.save(stored);
                log.debug("Stored event [{}] v{} for aggregate {}", event.getEventType(), event.getVersion(), aggregateId);
            } catch (Exception e) {
                throw new RuntimeException("Failed to serialize event: " + event.getEventType(), e);
            }
        });
    }

    public List<DomainEvent> loadEvents(String aggregateId) {
        return repository.findByAggregateIdOrderByVersionAsc(aggregateId)
                .stream()
                .map(this::deserialize)
                .toList();
    }

    public boolean exists(String aggregateId) {
        return repository.existsByAggregateId(aggregateId);
    }

    private DomainEvent deserialize(StoredEvent stored) {
        try {
            return switch (stored.getEventType()) {
                case "ACCOUNT_OPENED"  -> objectMapper.readValue(stored.getPayload(), AccountOpenedEvent.class);
                case "MONEY_DEPOSITED" -> objectMapper.readValue(stored.getPayload(), MoneyDepositedEvent.class);
                case "MONEY_WITHDRAWN" -> objectMapper.readValue(stored.getPayload(), MoneyWithdrawnEvent.class);
                case "ACCOUNT_CLOSED"  -> objectMapper.readValue(stored.getPayload(), AccountClosedEvent.class);
                default -> throw new IllegalArgumentException("Unknown event type: " + stored.getEventType());
            };
        } catch (Exception e) {
            throw new RuntimeException("Failed to deserialize event: " + stored.getEventType(), e);
        }
    }
}
