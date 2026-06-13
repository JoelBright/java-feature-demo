# Session Handoff Summary

This file is intended to help a new session restart quickly with the right context, the current project state, and the highest-value next steps.

## Update template

Use these headings for future updates:

```md
## Project status
## What has been completed
## What is currently pending
## Known blockers
## Recommended next-session execution order
## Useful commands for the next session
## Important caution for the next session
```

## Project status

The repository is an interview-focused Java 21 + Spring Boot 3 microservices project centered on a distributed order processing platform. It has already moved beyond a starter and now contains persistence, messaging, resilience, observability, tracing, contract tests, and Testcontainers-based integration coverage.

The project is in a strong intermediate state:

- The core architecture is built.
- Most interview-worthy features are implemented.
- Documentation has been expanded meaningfully.
- Some Docker-backed integration tests still need to be made fully green before coverage numbers can be trusted.

## What has been completed

### Platform structure

- Created a multi-module Maven parent project.
- Added these modules:
  - `api-gateway`
  - `auth-service`
  - `common`
  - `product-service`
  - `inventory-service`
  - `order-service`
  - `notification-service`
  - `analytics-service`

### Core business capabilities

- Built the distributed order processing storyline described in the README.
- Added user/auth starter endpoints in `auth-service`.
- Added product CRUD and search/filter-oriented behavior in `product-service`.
- Added order placement and orchestration in `order-service`.
- Added inventory reservation flow in `inventory-service`.
- Added notification event consumption in `notification-service`.
- Added analytics event consumption and in-memory aggregation in `analytics-service`.

### Persistence and transaction design

- Added PostgreSQL-backed persistence to `order-service`.
- Added PostgreSQL-backed persistence to `inventory-service`.
- Added JPA entities, repositories, and schema initialization.
- Added optimistic locking with `@Version` in inventory to support oversell-prevention discussions.
- Added persisted order aggregates and line items to replace transient-only flow logic.

### Concurrency and asynchronous processing

- Implemented `CompletableFuture`-based parallel validation in `order-service`.
- Added a concurrency-focused inventory reservation design.
- Created a concrete optimistic-locking scenario for interview discussion.
- Preserved strong interview talking points around race conditions and overselling prevention.

### Distributed systems patterns

- Added Kafka-based event flow.
- Added the outbox pattern in `order-service`.
- Ensured order write and outbox write occur in the same transaction.
- Added a scheduled outbox publisher.
- Added downstream consumers in:
  - `notification-service`
  - `analytics-service`
- Expanded the shared event contract for `ORDER_CREATED`.

### Reliability

- Added Resilience4j retry and circuit breaker support.
- Wrapped payment processing with retry/circuit breaker behavior.
- Wrapped Kafka publishing/outbox delivery with retry/circuit breaker behavior.
- Added deterministic demo scenarios for payment failure behavior using special `customerId` values.

### Performance and scalability support

- Added Redis caching in `product-service`.
- Added hot-product caching and filtered query caching.
- Added cache invalidation behavior for product updates.
- Added k6 load-testing scripts.
- Added JVM tuning notes tailored to this project.

### Observability

- Added Spring Boot Actuator exposure for core services.
- Added Prometheus scraping configuration.
- Added Grafana provisioning and a starter dashboard.
- Added distributed tracing through Micrometer tracing with OpenTelemetry bridge support.
- Added Zipkin to local infrastructure for trace visualization.

### Testing

- Added Testcontainers-based integration tests for:
  - Redis-backed product caching
  - PostgreSQL-backed optimistic locking
  - PostgreSQL + Kafka outbox flow
- Added gateway contract tests for route definitions.
- Added JSON schema-based contract tests for Kafka `ORDER_CREATED` payloads.
- Added JaCoCo reporting at the Maven parent level.

### Documentation

- Expanded `README.md` with architecture, capabilities, observability, tracing, testing, and extension guidance.
- Added JVM notes under `docs/jvm-tuning-notes.md`.
- Added load-test documentation under `load-tests/README.md`.

## What is currently pending

### Highest-priority pending work

The next session should first finish getting all Docker-backed tests to pass consistently. This is the most important unfinished item because coverage analysis is not yet trustworthy until the container-based integration tests complete successfully.

### Known active test issues

#### 1. `inventory-service` Docker-backed PostgreSQL test

Problem discovered:

- PostgreSQL rejected the timezone value `Asia/Calcutta` during test startup.
- The failure appeared in the Testcontainers-backed integration test for optimistic locking.

What has already been done:

- The integration test was updated to force UTC at the JVM level.
- Additional hardening was started so the datasource/JPA layer can also be pinned to UTC.

What still needs verification:

- Re-run the `inventory-service` integration test after the UTC hardening.
- Confirm the Testcontainers-backed PostgreSQL test now passes end-to-end.

#### 2. `order-service` Docker-backed Kafka outbox test

Problem discovered:

- The Kafka consumer in the integration test used `KafkaTestUtils.consumerProps(...)` in a way that produced an invalid config mapping.
- The observed error was:
  - `Invalid value PLAINTEXT://localhost:... for configuration enable.auto.commit`

What still needs to be done:

- Replace the helper-based consumer config with explicit Kafka consumer properties.
- Re-run the `order-service` integration test.
- Confirm the outbox event is published and consumed successfully.

#### 3. Full Docker-backed suite rerun

After the two fixes above:

- Run `mvn test`
- Run `mvn verify`
- Confirm all Testcontainers tests are green.

### Coverage analysis

Coverage work is pending final verification because:

- Earlier runs had very low reported coverage when Docker was unavailable.
- Later runs improved some module coverage, especially in `product-service`.
- The overall numbers are still incomplete because `inventory-service` and `order-service` Docker-backed tests were not both green in the same full run.

What the next session should do:

- First get the Docker-backed tests fully passing.
- Then regenerate JaCoCo with `mvn verify`.
- Then analyze:
  - overall line coverage
  - per-module line coverage
  - branch coverage
  - weakly covered critical services

### Optional but high-value follow-up work

Once the Docker-backed tests are green and coverage is reliable, the next useful improvements would be:

- Add more non-container unit tests for `order-service`.
- Add more unit coverage for `inventory-service`.
- Add consumer-driven HTTP contract tests.
- Add mutation testing for order and inventory logic.
- Add CI workflows that publish test and coverage reports.
- Add Kubernetes manifests or Helm charts.

## Known blockers

- `inventory-service` Docker-backed PostgreSQL test still needs final verification after the UTC hardening changes.
- `order-service` Docker-backed Kafka outbox test still needs its consumer configuration changed from helper-based setup to explicit properties.
- Full JaCoCo coverage analysis should wait until the Docker-backed suite is green in one complete run.

## Recommended next-session execution order

1. Finish the `inventory-service` timezone/testcontainer fix and verify the test.
2. Fix the `order-service` Kafka consumer config in the integration test and verify the test.
3. Run the full Docker-backed test suite.
4. Generate fresh JaCoCo reports.
5. Summarize true overall coverage and identify the next best coverage gaps.

## Useful commands for the next session

```bash
mvn -q -pl inventory-service -am test
mvn -q -pl order-service -am test
mvn -q test
mvn -q verify
docker version
```

## Important caution for the next session

Do not treat the earlier low coverage numbers as final project quality indicators. They were heavily distorted by Docker availability and later by failing integration tests that stopped Maven before all modules could contribute coverage.
