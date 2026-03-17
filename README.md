# Day 2 — CQRS + Event Sourcing Demo

> **Stack:** Java 21 · Spring Boot 3.2 · PostgreSQL · Redis · Lombok

A banking account system that demonstrates **CQRS** (Command Query Responsibility Segregation) and **Event Sourcing** patterns. Every balance change is an immutable event — state is never stored, only reconstructed.

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────────────────┐
│                          REST API                               │
│                     AccountController                           │
└───────────────┬─────────────────────────┬───────────────────────┘
                │                         │
         COMMANDS (Write)           QUERIES (Read)
                │                         │
┌───────────────▼──────────┐   ┌──────────▼────────────────────┐
│   AccountCommandHandler  │   │     AccountQueryHandler        │
│                          │   │                                │
│  1. Load events          │   │  getAccount()  ──► Redis       │
│  2. Reconstitute         │   │  getHistory()  ──► PostgreSQL  │
│  3. Execute command       │   └────────────────────────────────┘
│  4. Save new events      │
│  5. Update projection    │
└────────┬─────────────────┘
         │
┌────────▼──────────────────────────────────────────────────────┐
│                       Event Store                             │
│              (PostgreSQL — append only)                       │
│                                                               │
│  id | aggregate_id | event_type      | payload | version     │
│   1 | acc-abc      | ACCOUNT_OPENED  | {...}   | 1           │
│   2 | acc-abc      | MONEY_DEPOSITED | {...}   | 2           │
│   3 | acc-abc      | MONEY_WITHDRAWN | {...}   | 3           │
└────────────────────────────────────────────────────────────────┘
         │
┌────────▼──────────────────────────────────────────────────────┐
│                  Read Projection (Redis)                       │
│                                                               │
│  account:{id} → { balance, owner, currency, version, ... }   │
└────────────────────────────────────────────────────────────────┘
```

---

## Key Concepts

| Concept | Description | Where |
|---|---|---|
| **Domain Event** | Immutable fact that something happened | `domain/event/` |
| **Aggregate** | Reconstructs state by replaying events | `domain/aggregate/AccountAggregate` |
| **Event Store** | Append-only log of all events | `eventstore/EventStore` |
| **Command Handler** | Handles writes, emits events | `command/handler/` |
| **Projection** | Denormalized read model in Redis | `projection/` |
| **Query Handler** | Serves reads from Redis | `query/handler/` |

---

## Project Structure

```
src/main/java/com/example/cqrs/
├── domain/
│   ├── aggregate/
│   │   └── AccountAggregate.java       ← Aggregate root (event sourced)
│   └── event/
│       ├── DomainEvent.java            ← Base event class
│       ├── AccountOpenedEvent.java
│       ├── MoneyDepositedEvent.java
│       ├── MoneyWithdrawnEvent.java
│       └── AccountClosedEvent.java
├── command/
│   ├── model/                          ← Command records (write DTOs)
│   └── handler/
│       └── AccountCommandHandler.java  ← Orchestrates write flow
├── query/
│   └── handler/
│       └── AccountQueryHandler.java    ← Serves reads from Redis
├── eventstore/
│   ├── EventStore.java                 ← Serialize/persist/load events
│   ├── entity/StoredEvent.java         ← JPA entity (event_store table)
│   └── repository/EventStoreRepository.java
├── projection/
│   ├── model/AccountView.java          ← Redis read model
│   └── AccountProjectionService.java  ← Updates Redis after commands
├── api/
│   ├── AccountController.java          ← REST endpoints
│   └── GlobalExceptionHandler.java
└── config/
    └── RedisConfig.java
```

---

## Running Locally

### Prerequisites
- Java 21
- Docker (for PostgreSQL + Redis)

### Start dependencies
```bash
docker run -d --name postgres -e POSTGRES_DB=cqrs_bank -e POSTGRES_PASSWORD=postgres -p 5432:5432 postgres:16
docker run -d --name redis -p 6379:6379 redis:7
```

### Run the app
```bash
./mvnw spring-boot:run
```

---

## API Examples

### Open an account
```bash
curl -s -X POST http://localhost:8080/api/accounts \
  -H "Content-Type: application/json" \
  -d '{"ownerId":"u-1","ownerName":"Mario Salinas","initialBalance":1000.00,"currency":"USD"}'
# → {"accountId":"abc-123"}
```

### Deposit money
```bash
curl -s -X POST http://localhost:8080/api/accounts/abc-123/deposit \
  -H "Content-Type: application/json" \
  -d '{"amount":500.00,"description":"Salary"}'
```

### Withdraw money
```bash
curl -s -X POST http://localhost:8080/api/accounts/abc-123/withdraw \
  -H "Content-Type: application/json" \
  -d '{"amount":200.00,"description":"Rent"}'
```

### Query account (from Redis)
```bash
curl -s http://localhost:8080/api/accounts/abc-123
# → {"accountId":"abc-123","ownerName":"Mario Salinas","balance":1300.00,...}
```

### Full event history (audit trail)
```bash
curl -s http://localhost:8080/api/accounts/abc-123/events
# → [{eventType: "ACCOUNT_OPENED"}, {eventType: "MONEY_DEPOSITED"}, ...]
```

### Close account
```bash
curl -s -X DELETE http://localhost:8080/api/accounts/abc-123 \
  -H "Content-Type: application/json" \
  -d '{"reason":"Customer request"}'
```

---

## Why CQRS + Event Sourcing?

- **Full audit trail** — every state change is recorded forever
- **Time travel** — replay events up to any point in time
- **Scalability** — reads and writes scale independently
- **Resilience** — Redis projection can be rebuilt from events at any time
- **Fintech-ready** — immutable ledger is a requirement in financial systems

---

*Part of a daily architecture series — [Day 1: Hexagonal Architecture](https://github.com/msalinas-se/hexagonal-architecture-demo)*
