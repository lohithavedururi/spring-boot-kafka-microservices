# Spring Boot Kafka Microservices (Sample / Demo)

> Honest framing: this is a personal starter / sample project for learning and demonstration. It contains no employer code, data, or proprietary logic. Code is being added incrementally; this README describes the intended architecture and patterns.

Event-driven microservices sample built around **Java 21 + Spring Boot + Apache Kafka**, showing how I design reliable consumers in production-style systems.

## Stack
- Java 21, Spring Boot, Spring Kafka, Spring Data JPA
- Apache Kafka (events), PostgreSQL (system of record), Redis (cache / dedupe store)
- Docker / Docker Compose for local infrastructure
- JUnit 5, Testcontainers (planned for integration tests)

## Architecture
```
Producer service --(order-events)--> Kafka --> Consumer service
                                              |  idempotency check (event_id)
                                              |  PostgreSQL (processed_events, orders)
                                              |  Redis cache (read model)
                                              +-- failures --> retry topic --> DLQ
```

## Key patterns demonstrated
- **Idempotent consumers:** every event carries a stable `event_id`; the consumer records processed IDs in PostgreSQL (unique constraint) before/while applying changes, so redeliveries are safe no-ops.
- **Dead-letter queue (DLQ):** poison messages are retried with backoff, then routed to a DLQ topic with the original payload + error metadata for inspection and replay.
- **At-least-once delivery:** manual offset commits after successful processing; no exactly-once claims.
- **Schema discipline:** versioned event payloads, backward-compatible changes only.
- **Observability:** structured logs with correlation/event IDs, consumer lag and DLQ depth as first-class metrics.

## How to run (local)
Prerequisites: JDK 21, Docker.

```bash
docker compose up -d        # Kafka, PostgreSQL, Redis
./mvnw spring-boot:run      # start the service
```
Then publish a sample event to the `order-events` topic and watch the consumer process it; publish the same event again to see idempotent de-duplication, and a malformed event to see DLQ routing.

## Roadmap
- [ ] Producer + consumer services with the patterns above
- [ ] Testcontainers integration tests (Kafka + PostgreSQL)
- [ ] DLQ replay tooling
- [ ] CI with GitHub Actions

## Author
Lohitha Vedururi — Java Full Stack Developer. LinkedIn: https://www.linkedin.com/in/lohitha-vedururi-javadeveloper
