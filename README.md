# Distributed Order Processing & Inventory Platform

Interview-focused Java 21 + Spring Boot 3 microservices starter that demonstrates concurrency, asynchronous order orchestration, PostgreSQL persistence, Kafka outbox publishing, API gateway routing, and distributed-systems discussion points.

## Architecture

```mermaid
flowchart TD
    A[API Gateway] --> B[Auth Service]
    A --> C[Product Service]
    A --> D[Inventory Service]
    A --> E[Order Service]
    A --> F[Notification Service]
    A --> G[Analytics Service]

    D --> H[Parallel Validations]
    H --> I[Payment Strategy]
    H --> J[Inventory Reservation]
```

## Modules

- `api-gateway`: Spring Cloud Gateway routes for all services.
- `auth-service`: JWT-style auth starter with register, login, and current-user endpoints to discuss Spring Security integration.
- `common`: Shared API response and event contracts.
- `product-service`: Product catalog APIs with filtering, Redis-backed caching, and hot-product lookups.
- `inventory-service`: PostgreSQL-backed stock reservation with JPA and optimistic locking via `@Version`.
- `order-service`: Core interview module showing `CompletableFuture`, persisted order aggregates, transactional outbox, and Resilience4j-protected payment/Kafka flows.
- `notification-service`: Kafka consumer that simulates downstream notifications from `ORDER_CREATED` events.
- `analytics-service`: Kafka consumer that builds an in-memory metrics projection from `ORDER_CREATED` events.

## Why this is strong in interviews

- Concurrency: explain race conditions, thread pools, optimistic locking conflicts, and overselling prevention.
- Spring Boot internals: IOC, singleton beans, config classes, validation, and REST layering.
- Distributed systems: gateway routing, transactional outbox, eventual consistency discussions, Kafka consumers, and failure isolation.
- Reliability: retries, circuit breaker state transitions, fallback behavior, and degradation paths.
- Performance: parallel validation reduces end-to-end order latency and sets up good JVM/load-testing conversations.

## Order flow to demo

1. Client sends `POST /api/v1/orders`.
2. `OrderService` validates price and inventory in parallel with `CompletableFuture`.
3. Payment strategy is selected through `PaymentStrategyFactory`.
4. Orders are persisted to PostgreSQL through JPA.
5. `ORDER_CREATED` is written to an outbox table in the same transaction as the order write.
6. A scheduled publisher forwards pending outbox rows to Kafka.
7. Notification and analytics services consume the Kafka event independently.
8. `InventoryService` reserves stock with a versioned entity so concurrent updates fail fast instead of overselling.

## Example requests

### Create an order

```http
POST /api/v1/orders
Content-Type: application/json

{
  "customerId": "cust-101",
  "paymentMethod": "CARD",
  "items": [
    { "productId": "SKU-LAPTOP", "quantity": 1 },
    { "productId": "SKU-HEADPHONES", "quantity": 2 }
  ]
}
```

### Reserve inventory directly

```http
POST /api/v1/inventory/reserve
Content-Type: application/json

{
  "orderId": "ord-101",
  "productId": "SKU-LAPTOP",
  "quantity": 1
}
```

## Run locally

```bash
docker compose up -d
mvn clean package
mvn -pl api-gateway spring-boot:run
mvn -pl auth-service spring-boot:run
mvn -pl product-service spring-boot:run
mvn -pl inventory-service spring-boot:run
mvn -pl order-service spring-boot:run
mvn -pl notification-service spring-boot:run
mvn -pl analytics-service spring-boot:run
```

## PostgreSQL and optimistic locking

- `order-service` now persists `orders` and `order_items` into the `order_service` schema.
- `inventory-service` persists `inventory_items` into the `inventory_service` schema.
- `InventoryItem.version` uses `@Version` so concurrent updates become optimistic locking conflicts.
- This gives you a concrete interview story: two buyers hit the last laptop, one transaction wins, the other receives a conflict and retries.

## Kafka and outbox flow

- `order-service` now stores `ORDER_CREATED` rows in `outbox_events`.
- A scheduled publisher reads pending rows and sends them to the `order-created` Kafka topic.
- Failed publishes are marked `FAILED` and retried later by moving them back to `PENDING`.
- `notification-service` and `analytics-service` consume the same event with different consumer groups, which is a strong interview example of independent downstream reactions.

## Resilience4j flow

- Payment processing is wrapped with `@Retry` and `@CircuitBreaker`.
- Use `customerId=flaky-pay-demo` to show transient failures that succeed after retries.
- Use `customerId=fail-pay-demo` to trigger repeated failures and eventually open the payment circuit breaker.
- Outbox publishing is also wrapped with retry and circuit breaker logic, so a Kafka outage moves events to `FAILED` and later retries them safely.

## Load testing

- k6 scripts live under [load-tests/README.md](/C:/Users/hp/workspace/java-feature-demo/load-tests/README.md).
- `load-tests/order-steady.js` measures baseline latency and throughput.
- `load-tests/flash-sale.js` simulates hot-product contention.
- `load-tests/resilience-check.js` exercises retry and circuit-breaker behavior with the demo customer IDs.

## Redis caching

- `product-service` now caches `GET /api/v1/products/{id}`, filtered product queries, and `GET /api/v1/products/hot`.
- Cache entries are stored in Redis with short TTLs so you can discuss hot-read optimization, cache invalidation, and stale-data tradeoffs.
- Creating a product evicts list and hot-product caches to avoid obvious stale reads.

## Performance dashboards

- Prometheus config lives in [monitoring/prometheus/prometheus.yml](/C:/Users/hp/workspace/java-feature-demo/monitoring/prometheus/prometheus.yml).
- Grafana provisioning and the starter dashboard live under [monitoring/grafana](/C:/Users/hp/workspace/java-feature-demo/monitoring/grafana).
- `docker compose up -d` now brings up Prometheus on `http://localhost:9090` and Grafana on `http://localhost:3000`.
- Core Spring services expose `/actuator/prometheus` so you can visualize request rate, p95 latency, heap usage, 5xx rate, and GC pause trends.

## Distributed tracing

- All Spring services and the gateway now export traces through Micrometer tracing with OpenTelemetry bridge support and Zipkin export.
- `docker compose up -d` now also starts Zipkin on `http://localhost:9411`.
- With sampling set to `1.0`, every local demo request creates spans, which is ideal for interviews and debugging.
- A single `POST /api/v1/orders` request can now be followed from gateway entry through order processing and downstream event consumers in Zipkin.

## Testcontainers integration tests

- `product-service` includes a Redis-backed cache integration test.
- `inventory-service` includes a PostgreSQL optimistic-locking integration test.
- `order-service` includes a PostgreSQL + Kafka outbox integration test that verifies event publication.
- Run the full integration suite with `mvn test`.
- On machines without Docker, the Testcontainers tests are skipped automatically.

## Recommended test execution order

Use this sequence when you want the highest chance of getting a clean run locally:

```bash
docker version
mvn -q -pl inventory-service -am test
mvn -q -pl order-service -am test
mvn -q test
mvn -q verify
```

What this sequence does:

- `docker version` confirms Testcontainers can actually use Docker.
- The two targeted module runs isolate the highest-risk integration tests first.
- `mvn -q test` validates the full suite.
- `mvn -q verify` regenerates the aggregate JaCoCo report after a green run.

## Contract tests

- `api-gateway` includes route contract tests that lock route IDs and path predicates.
- `common` includes a JSON schema contract for `ORDER_CREATED` and tests that validate serialized payloads against it.
- This gives you a clean story for preventing accidental route drift and Kafka schema drift.

## JVM tuning notes

- JVM guidance for this project is documented in [docs/jvm-tuning-notes.md](/C:/Users/hp/workspace/java-feature-demo/docs/jvm-tuning-notes.md).
- The notes cover heap sizing, G1GC defaults, GC logging, executor saturation, optimistic-lock contention, and outbox backlog analysis.

## Session docs

- Session handoff summary: [docs/session-handoff-summary.md](/C:/Users/hp/workspace/java-feature-demo/docs/session-handoff-summary.md)
- Session learnings: [docs/session-learnings.md](/C:/Users/hp/workspace/java-feature-demo/docs/session-learnings.md)
- Project reference: [docs/project-reference.md](/C:/Users/hp/workspace/java-feature-demo/docs/project-reference.md)
- Session maintenance process: [docs/session-maintenance-process.md](/C:/Users/hp/workspace/java-feature-demo/docs/session-maintenance-process.md)

## Summarization log

- `2026-06-10`: Added reusable session handoff docs and a standardized maintenance process. Current state, learnings, project facts, and next-session priorities are now tracked in the `docs/` session files.

## High-value extensions

- Add consumer-driven API contracts for service-to-service HTTP calls.
- Add mutation testing for the order and inventory domain logic.
- Add CI workflows that publish coverage and test reports on every pull request.
- Add Kubernetes manifests or Helm charts for deployment-focused discussions.

## Interview talking points already represented

- `CompletableFuture` vs synchronous orchestration
- fixed thread pools and queue backpressure discussions
- JPA entity lifecycle and transactional persistence
- optimistic locking with `@Version`
- outbox pattern for reliable Kafka publishing
- retries and circuit breaker fallback strategy with Resilience4j
- consumer groups and independent downstream processing
- strategy pattern for payment methods
- streams and collectors for analytics aggregation
- gateway-based edge routing
