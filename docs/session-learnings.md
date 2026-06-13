# Session Learnings

This file captures the main implementation lessons, debugging notes, and practical reminders discovered while building and testing the project.

## Update template

Use this format when adding a new learning:

```md
## Learning title

What happened:

- ...

Why it matters:

- ...

In-project references:

- `module-or-file-path`
- `module-or-file-path`

Recommended future behavior:

- ...
```

## Technical learnings

### 1. Testcontainers coverage is only useful when Docker-backed tests actually run

- The project already includes meaningful integration tests, but they contribute nothing when Docker is unavailable.
- Earlier low JaCoCo coverage numbers were mostly an environment artifact, not proof that the code lacks tests.
- A new session should always verify Docker availability before treating coverage reports as meaningful.

Practical reminder:

```bash
docker version
```

If only the Docker client is visible and the server is unavailable, the Testcontainers-backed tests will skip or fail before producing representative coverage.

### 2. Windows timezone defaults can break PostgreSQL-backed tests

- The environment timezone was `Asia/Calcutta`.
- PostgreSQL rejected that value during a Testcontainers-backed test startup sequence.
- For integration tests, it is safer to force UTC explicitly rather than rely on the machine default timezone.

Recommended pattern:

- Force UTC in the test JVM early.
- Also push UTC through datasource and Hibernate/JPA properties where possible.

### 3. Helper APIs in test libraries can be version-sensitive

- The `order-service` Kafka integration test used `KafkaTestUtils.consumerProps(...)`.
- The chosen call shape produced a broken consumer configuration where the bootstrap server value ended up being interpreted as `enable.auto.commit`.
- This is a good example of why explicit Kafka consumer configuration is often safer in integration tests.

Recommendation:

- Prefer explicit `ConsumerConfig` property maps when the test needs to be stable across framework versions.

### 4. Partial Maven success can hide real project health

- `product-service` integration coverage improved once Redis-backed tests actually ran.
- But Maven later failed in downstream modules, so the overall project still looked weaker than it really is.
- Per-module success is useful, but end-to-end green builds are what make aggregate coverage trustworthy.

### 5. The current plan should be the single source of truth

- `inventory-service` already has fast tests for the service, mapper, and entity layers, plus the optimistic-locking integration test.
- `order-service` is still the main fast-test gap because it only has the outbox integration test.
- `docs/next-steps-plan.md` should drive the current execution order, while the other docs stay aligned with it.

### 6. Interview-focused projects benefit from practical failure stories

- The project is now strong not just because it includes features, but because it includes realistic failure modes:
  - optimistic locking conflict
  - retryable payment failure
  - circuit breaker opening
  - Kafka publish resilience
  - caching tradeoffs
  - eventual consistency
- These stories are often more valuable in interviews than raw feature count.

## Architecture learnings

### 1. `order-service` is the anchor module

- The project’s strongest interview narrative lives in `order-service`.
- It ties together concurrency, persistence, outbox pattern, resilience, Kafka, and downstream observability.
- If there is limited time in a future session, improving `order-service` tests and documentation has the highest ROI.

### 2. `inventory-service` is the best place to explain concurrency correctness

- Optimistic locking is already a concrete and credible overselling-prevention story.
- This service gives a good bridge into transaction isolation, locking strategies, and retry behavior.

### 3. `product-service` is now the best performance/caching showcase

- Redis caching is already wired in.
- This service supports practical discussions around hot reads, TTL, invalidation, and read-heavy traffic.
- It is also one of the easiest services to demonstrate measurable improvements with load tests.

## Testing learnings

### 1. The test suite has multiple layers now

The project includes:

- unit-style and Spring context tests
- Testcontainers integration tests
- gateway contract tests
- Kafka schema contract tests

This is useful because it creates an interview-ready testing story:

- fast correctness tests
- integration realism
- contract drift prevention

### 2. Contract tests are low-noise, high-value protection

- Route contract tests in `api-gateway` are a good lightweight guard against accidental config drift.
- JSON schema tests in `common` are a good lightweight guard against event shape drift.
- These are especially valuable in microservices projects because they protect integration boundaries.

### 3. Coverage should be interpreted by service criticality, not only raw percentage

- `order-service` and `inventory-service` matter more than some other modules because they contain the most business-critical logic.
- A future session should prioritize test depth in these services even if total percentage increases more slowly.

## Process learnings

### 1. The README evolved into a product pitch, not just setup instructions

- The README now communicates architecture, reliability, performance, tracing, and testing.
- That is valuable for both interview presentation and portfolio review.

### 2. Dedicated session handoff docs are worth maintaining

- The project is now large enough that a single README is not enough to preserve momentum between sessions.
- Keeping separate files for:
  - handoff status
  - learnings
  - project reference
  makes future work much smoother.

## Suggested habits for future sessions

- Check Docker first when working on integration tests.
- Run targeted module tests before full-suite runs when debugging container-backed failures.
- Prefer explicit test configuration over clever helper overloads when reliability matters.
- Update the handoff docs after major milestones or debugging sessions.
- Keep `docs/next-steps-plan.md` as the canonical plan.
