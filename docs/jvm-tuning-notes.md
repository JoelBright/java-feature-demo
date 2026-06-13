# JVM Tuning Notes

## Where JVM pressure comes from in this project

- `order-service` is the primary tuning target because it combines request concurrency, `CompletableFuture`, payment retries, JPA writes, and outbox publishing.
- `inventory-service` is the next candidate because optimistic locking under contention increases retry pressure and database round trips.
- `notification-service` and `analytics-service` are usually lighter, but Kafka backlogs can grow heap usage if consumers slow down.

## Good starting JVM options

For local interview demos:

```bash
-Xms512m
-Xmx1024m
-XX:+UseG1GC
-XX:MaxGCPauseMillis=200
-XX:+HeapDumpOnOutOfMemoryError
-XX:HeapDumpPath=./heapdumps
-Xlog:gc*:file=./logs/gc.log:time,uptime,level,tags
```

For heavier load-test runs on `order-service`:

```bash
-Xms1g
-Xmx2g
-XX:+UseG1GC
-XX:MaxGCPauseMillis=150
-XX:InitiatingHeapOccupancyPercent=30
-XX:+ParallelRefProcEnabled
-Xlog:gc*:file=./logs/order-service-gc.log:time,uptime,level,tags
```

## Why G1GC fits here

- The project is a mix of web requests, short-lived DTOs, JPA entities, JSON serialization, and Kafka payload creation.
- G1GC is a practical default for latency-sensitive Spring services with moderate heap sizes.
- It gives a solid story for balancing throughput and pause times without overcomplicating the interview narrative.

## What to watch during load tests

- Throughput: requests per second through the gateway and order-service.
- Latency: average and p95 for `POST /api/v1/orders`.
- Error rate: `409` from inventory contention, `503` from payment circuit protection, and Kafka-induced outbox lag.
- GC behavior: pause times, allocation rate, old-gen growth, and full GC frequency.
- Thread pressure: worker thread saturation from the fixed order executor and blocked Kafka publish retries.

## Interview-ready bottleneck stories

### 1. Thread pool saturation

- Symptom: latency rises before CPU is fully utilized.
- Cause: `CompletableFuture` work piles up behind the fixed thread pool in `order-service`.
- Discussion: increase pool size carefully, measure queueing, and separate CPU-bound vs IO-bound tasks if needed.

### 2. Database contention

- Symptom: higher response times and more `409 CONFLICT` responses during flash-sale tests.
- Cause: optimistic locking retries and frequent writes on hot inventory rows.
- Discussion: shard hot products, reduce transaction scope, or move reservation strategies closer to inventory service boundaries.

### 3. Outbox backlog

- Symptom: orders succeed but notification and analytics lag behind.
- Cause: Kafka outage or slow broker acknowledgment path.
- Discussion: inspect `outbox_events`, track pending/failed rows, and explain eventual consistency instead of pretending the system is synchronous.

### 4. Heap growth

- Symptom: memory climbs during long runs, GC pause time increases, and throughput drops.
- Cause: retained collections, growing in-memory projections, or slow consumers holding records longer than expected.
- Discussion: use heap dumps, look for dominant retainers, and validate object lifetime assumptions.

## Practical commands

Run `order-service` with explicit JVM settings:

```bash
set JAVA_TOOL_OPTIONS=-Xms1g -Xmx2g -XX:+UseG1GC -XX:MaxGCPauseMillis=150 -XX:+HeapDumpOnOutOfMemoryError -Xlog:gc*:file=./logs/order-service-gc.log:time,uptime,level,tags
mvn -pl order-service spring-boot:run
```

Generate pressure with k6:

```bash
k6 run load-tests/order-steady.js
k6 run load-tests/flash-sale.js
```

## How to explain results in interviews

- Start with the workload pattern: steady traffic, flash sale, or failure mode.
- State the observed symptom in latency, error rate, or throughput.
- Tie it to one subsystem: executor, database, Kafka, or heap.
- End with a concrete fix and the tradeoff it introduces.
