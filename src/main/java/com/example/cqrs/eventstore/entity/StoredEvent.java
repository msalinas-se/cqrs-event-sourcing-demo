package com.example.cqrs.eventstore.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * JPA entity representing a single persisted domain event.
 * The event payload is stored as JSON for flexibility.
 * This table IS the source of truth — no other state is stored.
 */
@Entity
@Table(name = "event_store", indexes = {
        @Index(name = "idx_aggregate_id", columnList = "aggregateId"),
        @Index(name = "idx_aggregate_version", columnList = "aggregateId, version", unique = true)
})
@Getter
@NoArgsConstructor
public class StoredEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String eventId;

    @Column(nullable = false)
    private String aggregateId;

    @Column(nullable = false)
    private String eventType;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(nullable = false)
    private long version;

    @Column(nullable = false)
    private Instant occurredOn;

    public StoredEvent(String eventId, String aggregateId, String eventType,
                       String payload, long version, Instant occurredOn) {
        this.eventId = eventId;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.payload = payload;
        this.version = version;
        this.occurredOn = occurredOn;
    }
}
