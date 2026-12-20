# Spring Boot Kafka Microservices (Sample / Demo)

> Honest framing: personal sample/demo project by Lohitha Vedururi, written to demonstrate patterns I use in Java backend work. It contains **no employer code, data, or proprietary logic** and is not a production system.

Event-driven orders service built with **Java 21 + Spring Boot + Apache Kafka**, focused on the parts that matter in real systems: idempotent consumers, dead-letter handling, and cache-aside reads.

## Tech stack
- Java 21, Spring Boot 3.3, Spring Kafka, Spring Data JPA, Spring Cache
- Apache Kafka, PostgreSQL, Redis
- Docker / Docker Compose, Maven
- JUnit 5 + Mockito (unit tests); Testcontainers dependencies included for integration tests

## Architecture
```
POST /api/orders
      |
OrderController -> OrderService -> PostgreSQL (orders)
      |                 |
      |                 +-> OrderEventProducer --order-events--> Kafka
      |                                                            |
      |                                             OrderEventConsumer (idempotent)
      |                                               |  dedupe by event_id
      |                                               |  processed_events + orders (one TX)
      |                                               +-- retry w/ backoff --> order-events-dlq
GET /api/orders/{id} -> OrderService -> Redis cache-aside -> PostgreSQL
```

## Features / patterns demonstrated
- **Idempotent consumer:** each event has a stable `eventId`; `processed_events` is written in the same DB transaction as the business change, so Kafka redeliveries are safe no-ops (`OrderEventConsumer`, tested in `OrderEventConsumerTest`).
- **Dead-letter queue:** exponential-backoff retries, then `DeadLetterPublishingRecoverer` routes poison messages to `order-events-dlq` with error headers (`KafkaConfig`).
- **Manual offset commits:** offsets are acknowledged only after successful processing (at-least-once, no exactly-once claims).
- **Producer reliability:** `acks=all`, idempotent producer, orderId as message key for per-order ordering (`OrderEventProducer`).
- **Redis cache-aside:** `@Cacheable` reads with TTLs and JSON serialization (`RedisCacheConfig`, `OrderService`).
- **Clean layering:** `api` (REST + validation + DTOs) -> `service` -> `repository` / `domain` (JPA entities), `event` (versioned record), `kafka`, `config`.

## Project structure
```
src/main/java/com/lohitha/orders/
  OrdersApplication.java
  api/OrderController.java
  service/OrderService.java
  kafka/OrderEventProducer.java, OrderEventConsumer.java
  config/KafkaConfig.java, RedisCacheConfig.java
  domain/Order.java, ProcessedEvent.java
  repository/OrderRepository.java, ProcessedEventRepository.java
  event/OrderCreatedEvent.java
src/test/java/com/lohitha/orders/  (consumer + service unit tests)
docker-compose.yml  (Kafka, PostgreSQL, Redis)
Dockerfile          (multi-stage build)
```

## How to run
Prerequisites: JDK 21, Maven, Docker.

```bash
docker compose up -d          # Kafka :9092, PostgreSQL :5432, Redis :6379
mvn spring-boot:run           # service on http://localhost:8080
```

Create an order (publishes an `OrderCreatedEvent` to Kafka):
```bash
curl -X POST http://localhost:8080/api/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerId":"customer-1","amount":49.99}'
```

Fetch it back (served through the Redis cache after the first read):
```bash
curl http://localhost:8080/api/orders/{id}
curl http://localhost:8080/actuator/health
```

Run tests:
```bash
mvn test
```

Try the failure paths: publish the same event twice and watch the consumer log a duplicate skip; publish a malformed event and watch it land in `order-events-dlq` after retries.

## Roadmap
- [ ] Transactional outbox for DB + event atomicity
- [ ] Testcontainers integration tests (Kafka + PostgreSQL + Redis)
- [ ] DLQ replay endpoint/tooling
- [ ] GitHub Actions CI
- [ ] Angular/React front end

## Author
Lohitha Vedururi — Java Full Stack Developer (6+ years), Cedar Rapids, Iowa.
LinkedIn: https://www.linkedin.com/in/lohitha-vedururi-javadeveloper
