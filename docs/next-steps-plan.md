# Next Steps Plan

This document turns the previous-session handoff into a working execution plan. It is ordered to maximize two things first:

- trustworthy test coverage
- reliable, interview-ready demos

## How to use this file

- Work the phases in order unless a blocker forces a short detour.
- Update the progress table at the end whenever an item meaningfully changes state.
- Keep notes short and factual so the file stays useful across sessions.

## Phase 1: Stabilize the test foundation

Goal: make Docker-backed integration coverage trustworthy before interpreting JaCoCo numbers.

### 1. Confirm the local test environment

- Verify Docker daemon availability before running Testcontainers-backed tests.
- Confirm Maven and Java 21 are available.
- Capture any environment issues early so failing tests are not mistaken for code regressions.

Success criteria:

- `docker version` shows both client and server information.
- Maven can resolve the multi-module build.

### 2. Re-verify the `inventory-service` timezone fix

- Re-run the targeted `inventory-service` integration test.
- Confirm the PostgreSQL startup path no longer fails because of the `Asia/Calcutta` timezone value.
- If needed, keep UTC pinned at the JVM, datasource, and Hibernate layers.

Why this matters:

- This service is one of the strongest interview examples for concurrency correctness.
- Its integration coverage is required for a believable optimistic-locking story.

Success criteria:

- `InventoryOptimisticLockingIntegrationTest` passes consistently.

### 3. Fix the `order-service` Kafka integration test configuration

- Replace helper-based Kafka consumer setup with explicit `ConsumerConfig` properties if that is not already completed.
- Re-run the outbox integration test.
- Verify the published event can be consumed end to end.

Why this matters:

- `order-service` is the anchor interview module.
- This test proves the outbox pattern, Kafka publishing, and downstream readiness.

Success criteria:

- `OrderOutboxIntegrationTest` passes consistently.

## Phase 2: Make full coverage trustworthy

Goal: clean up known non-blocking test noise before treating the build as fully polished.

### 4. Remove non-blocking test shutdown warnings

Priority areas:

- duplicate `junit-platform.properties` discovery on the test classpath
- Redis reconnect warning when the Redis Testcontainer stops during test shutdown

Why this matters:

- The build is green now, but quieter logs make failures easier to spot.
- This is a good transition step before deeper coverage analysis and demo hardening.
- Reducing shutdown noise improves confidence when showcasing the project live.

Success criteria:

- Maven test logs no longer show repeated `junit-platform.properties` discovery warnings.
- The Redis integration test shuts down without the recurring reconnect warning, or the remaining behavior is intentionally documented and minimized.

## Phase 3: Make full coverage trustworthy

Goal: get one complete green run that produces reliable aggregate coverage.

### 5. Run the full test suite

- Run `mvn test` after both targeted fixes are verified.
- Run `mvn verify` to regenerate aggregate JaCoCo reports.
- Confirm no downstream module failure invalidates the parent coverage report.

Success criteria:

- Full multi-module test suite passes.
- Fresh aggregate report exists under `target/site/jacoco-aggregate/`.

### 6. Review true coverage by criticality

- Inspect overall line and branch coverage.
- Prioritize weak areas in `order-service` and `inventory-service` over easy percentage gains elsewhere.
- Separate "coverage missing because tests failed" from "coverage missing because logic is untested."

Success criteria:

- We have a short list of the highest-value uncovered business paths.

## Phase 4: Raise high-value test depth

Goal: increase confidence in the most interview-relevant logic with fast tests.

### 7. Expand `order-service` unit and slice coverage

Priority areas:

- payment strategy selection
- pricing and orchestration branches
- outbox state transitions
- publish retry and failure handling
- resilience fallback paths

Why this matters:

- This module carries the strongest concurrency, reliability, and distributed-systems narrative.

Success criteria:

- Core business logic has fast, repeatable tests beyond container-backed integration coverage.

### 8. Expand `inventory-service` non-container coverage

Priority areas:

- reservation validation edge cases
- mapper and service logic
- conflict-oriented behavior around concurrent reservations

Why this matters:

- This is the cleanest service for explaining correctness under contention.

Success criteria:

- Critical reservation behavior is covered by fast tests in addition to the PostgreSQL integration test.

### 9. Protect service boundaries further

Potential additions:

- consumer-driven HTTP contract tests
- more event contract assertions if the schema evolves
- targeted negative-path route tests in the gateway

Success criteria:

- Service boundaries are better protected against drift without slowing the suite too much.

## Phase 5: Make demos easy to run in interviews

Goal: convert implemented features into a dependable live demo sequence.

### 10. Build a repeatable demo checklist

Include:

- startup order
- seed or prerequisite data
- exact API requests
- expected outputs
- fallback options if one subsystem is unavailable

Recommended showcase flow:

1. Product lookup and cacheable reads
2. Successful order placement
3. Inventory reservation and oversell/conflict explanation
4. Retry scenario with `customerId=flaky-pay-demo`
5. Circuit-breaker scenario with `customerId=fail-pay-demo`
6. Kafka fan-out into notification and analytics
7. Trace walkthrough in Zipkin
8. Metrics/dashboard walkthrough in Grafana

Success criteria:

- A fresh session can run the demo without rediscovering commands or payloads.

### 11. Add demo smoke validation

- Sanity-check the happy path before interviews.
- Sanity-check one failure path and one observability path.
- Keep this lightweight so it is practical before a demo.

Success criteria:

- We can quickly confirm the platform is presentation-ready.

## Phase 6: Portfolio and engineering polish

Goal: improve credibility beyond local development.

### 12. Add CI coverage/report publishing

- Publish test and coverage reports on pull requests.
- Surface failures early and make the project easier to review externally.

### 12. Add mutation testing for core business logic

- Start with `order-service` and `inventory-service`.
- Use it to validate that important assertions are meaningful, not just present.

### 14. Add deployment-oriented artifacts

Potential additions:

- Kubernetes manifests
- Helm charts
- environment-specific config notes

Why this matters:

- These are strong optional interview extensions after testing and demos are stable.

## Progress Tracker

Update this table whenever work advances.

| ID | Item | Phase | Status | Last Updated | Notes |
| --- | --- | --- | --- | --- | --- |
| 1 | Verify Docker, Java, and Maven environment | Phase 1 | Completed | 2026-06-10 | Docker server available and Maven build commands runnable |
| 2 | Re-verify `inventory-service` timezone/Testcontainers fix | Phase 1 | Completed | 2026-06-10 | `mvn -q -pl inventory-service -am test` passed |
| 3 | Fix and verify `order-service` Kafka outbox integration test | Phase 1 | Completed | 2026-06-10 | Replaced brittle Kafka helper config and made the test deterministic without background scheduling |
| 4 | Remove non-blocking test shutdown warnings | Phase 2 | Completed | 2026-06-10 | Removed duplicate JUnit platform discovery and Redis shutdown reconnect noise; remaining logs are separate JVM/Testcontainers warnings |
| 5 | Run full `mvn test` and `mvn verify` successfully | Phase 3 | Completed | 2026-06-10 | Full verification build passed after order-service fix |
| 6 | Review aggregate and per-module JaCoCo coverage | Phase 3 | Completed | 2026-06-10 | Review showed `inventory-service` had the largest critical fast-test gap, while `order-service` had meaningful but still uneven service/controller coverage |
| 7 | Add high-value fast tests for `order-service` | Phase 4 | Not Started | 2026-06-10 | Focus on business logic and resilience branches |
| 8 | Add high-value fast tests for `inventory-service` | Phase 4 | In Progress | 2026-06-10 | Added fast tests for `InventoryService`, `InventoryMapper`, and `InventoryItem`; deeper controller and additional edge-case coverage can follow |
| 9 | Add additional boundary/contract protections | Phase 4 | Not Started | 2026-06-10 | HTTP contracts or expanded route/event checks |
| 10 | Create a repeatable interview demo checklist | Phase 5 | Not Started | 2026-06-10 | Include commands, payloads, and expected outcomes |
| 11 | Add lightweight demo smoke validation | Phase 5 | Not Started | 2026-06-10 | Validate happy path, failure path, observability path |
| 12 | Add CI coverage and report publishing | Phase 6 | Not Started | 2026-06-10 | Useful once tests are stable |
| 13 | Add mutation testing for critical modules | Phase 6 | Not Started | 2026-06-10 | Start with `order-service` and `inventory-service` |
| 14 | Add deployment-oriented artifacts | Phase 6 | Not Started | 2026-06-10 | Kubernetes/Helm as optional polish |
