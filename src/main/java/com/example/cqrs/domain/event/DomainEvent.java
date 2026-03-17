package com.example.cqrs.domain.event;

import java.time.Instant;
import java.util.UUID;

/**
 * Base class for all domain events.
 * Every state change in the system is represented as an immutable event.
 */
public abstract class DomainEvent {

    private final String eventId;
    private final String aggregateId;
    private final String eventType;
    private final Instant occurredOn;
    private final long version;

    protected DomainEvent(String aggregateId, String eventType, long version) {
        this.eventId = UUID.randomUUID().toString();
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.occurredOn = Instant.now();
        this.version = version;
    }

    public String getEventId()     { return eventId; }
    public String getAggregateId() { return aggregateId; }
    public String getEventType()   { return eventType; }
    public Instant getOccurredOn() { return occurredOn; }
    public long getVersion()       { return version; }
}
