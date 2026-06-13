# Load Tests

These k6 scripts target the gateway on `http://localhost:8080` by default.

## Prerequisites

- Start PostgreSQL, Kafka, and the Spring services.
- Install [k6](https://k6.io/).

## Scripts

- `order-steady.js`: steady-state order creation traffic for baseline latency.
- `flash-sale.js`: constant arrival rate against the laptop SKU to simulate contention.
- `resilience-check.js`: exercises the Resilience4j payment retry and circuit-breaker flow.

## Commands

```bash
k6 run load-tests/order-steady.js
k6 run load-tests/flash-sale.js
k6 run load-tests/resilience-check.js
```

You can override the base target:

```bash
k6 run -e BASE_URL=http://localhost:8083 load-tests/order-steady.js
```
