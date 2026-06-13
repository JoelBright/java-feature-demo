# Project Reference

This file is a project-specific quick reference for architecture, modules, infrastructure, testing, and important interview/demo details.

## Project identity

- Project name: `Distributed Order Processing & Inventory Platform`
- Primary purpose: interview-focused Java + Spring Boot backend showcase
- Java version: `21`
- Spring Boot generation: `3.x`
- Build tool: `Maven`

## Top-level modules

- `api-gateway`
- `auth-service`
- `common`
- `product-service`
- `inventory-service`
- `order-service`
- `notification-service`
- `analytics-service`

## Core architecture

### Request path

- External requests enter through `api-gateway`.
- Gateway routes traffic to the internal services.
- `order-service` orchestrates the highest-value business flow.
- Kafka is used for downstream asynchronous reactions.

### Main runtime story

1. Client creates an order.
2. `order-service` validates product/inventory information in parallel.
3. Payment is processed through a strategy-based flow.
4. Order data is persisted to PostgreSQL.
5. An `ORDER_CREATED` outbox row is written in the same transaction.
6. A scheduler publishes pending outbox rows to Kafka.
7. `notification-service` consumes the event.
8. `analytics-service` consumes the event independently.
9. `inventory-service` enforces safe stock updates with optimistic locking.

## Major technologies in use

### Data and caching

- PostgreSQL
- Redis

### Messaging

- Kafka

### Observability

- Spring Boot Actuator
- Micrometer
- Prometheus
- Grafana
- Micrometer tracing bridge
- Zipkin

### Reliability

- Resilience4j

### Testing

- JUnit 5
- Spring Boot Test
- Testcontainers
- JaCoCo

## Module reference

### `api-gateway`

Purpose:

- entry point for routed HTTP traffic
- route contract coverage

Key value:

- demonstrates gateway-based edge routing
- supports route drift prevention through tests

### `auth-service`

Purpose:

- starter authentication and user endpoints

Key value:

- supports discussion around Spring Security and auth layering

### `common`

Purpose:

- shared API/event contracts

Key value:

- avoids duplicated event definitions
- hosts Kafka event schema contract tests

### `product-service`

Purpose:

- product APIs and caching

Key value:

- Redis-backed caching story
- filtered queries
- hot-product discussion
- performance-focused demonstrations

### `inventory-service`

Purpose:

- stock management and reservation

Key value:

- best module for concurrency correctness and overselling-prevention discussion
- optimistic locking with `@Version`

### `order-service`

Purpose:

- central orchestration service

Key value:

- strongest interview module
- `CompletableFuture`
- persistence
- outbox pattern
- Resilience4j
- payment strategy
- Kafka publish flow

### `notification-service`

Purpose:

- downstream event-driven notification simulation

Key value:

- consumer group and event reaction discussion

### `analytics-service`

Purpose:

- downstream metrics projection from Kafka events

Key value:

- stream/aggregation discussion
- decoupled read-model thinking

## Local infrastructure

Defined primarily through `docker-compose.yml`.

Expected local infrastructure includes:

- PostgreSQL
- Redis
- Kafka
- Prometheus
- Grafana
- Zipkin

## Important docs and assets

- Main overview: `README.md`
- JVM notes: `docs/jvm-tuning-notes.md`
- Load-test notes: `load-tests/README.md`
- Prometheus config: `monitoring/prometheus/prometheus.yml`
- Grafana assets: `monitoring/grafana/...`
- Canonical execution plan: `docs/next-steps-plan.md`

## Key interview-ready features already implemented

- parallel validation with `CompletableFuture`
- persisted order and inventory flows
- optimistic locking
- transactional outbox
- Kafka consumers
- retry and circuit breaker behavior
- Redis caching
- load-test scripts
- JVM tuning notes
- Prometheus + Grafana metrics
- distributed tracing with Zipkin
- Testcontainers integration tests
- route contract tests
- Kafka schema contract tests

## Known testing status

Current testing picture:

- Contract tests exist and run.
- `inventory-service` already has fast service, mapper, and entity tests plus the optimistic-locking integration test.
- `order-service` still only has the outbox integration test, so its fast unit coverage remains the main gap.
- `product-service` Redis-backed integration testing has already shown positive results.

## Planning source of truth

- Keep `docs/next-steps-plan.md` as the primary execution plan.
- Use this file for quick architecture and testing reference, not for task ordering.

## Known debugging hotspots

### PostgreSQL timezone issue

- Environment timezone `Asia/Calcutta` caused PostgreSQL rejection during integration test startup.
- UTC hardening is the current fix direction.

### Kafka consumer config issue in `order-service` integration test

- A helper-generated consumer property map was misconfigured.
- The safer fix is explicit Kafka consumer configuration.

## Suggested next steps

1. Follow `docs/next-steps-plan.md` for the current execution order.
2. Focus first on `order-service` fast tests and the next coverage refresh.
3. Use this file as a quick reference, not as the planning source of truth.

## Demo hooks that are useful in interviews

- Use `customerId=flaky-pay-demo` to show retry success behavior.
- Use `customerId=fail-pay-demo` to show circuit breaker opening behavior.
- Use product hot paths to discuss Redis cache hits and invalidation.
- Use order creation to demonstrate tracing in Zipkin and metrics in Prometheus/Grafana.
