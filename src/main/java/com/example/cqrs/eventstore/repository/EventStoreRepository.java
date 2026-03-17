package com.example.cqrs.eventstore.repository;

import com.example.cqrs.eventstore.entity.StoredEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EventStoreRepository extends JpaRepository<StoredEvent, Long> {

    List<StoredEvent> findByAggregateIdOrderByVersionAsc(String aggregateId);

    boolean existsByAggregateId(String aggregateId);
}
