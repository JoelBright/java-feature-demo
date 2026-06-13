# Next Steps Plan

This is the canonical working plan for the repository. Keep this file current and use it as the single source of truth for priorities, progress, and upcoming work.

## Current state

- `inventory-service` already has fast tests for the service, mapper, and entity layers, plus the PostgreSQL optimistic-locking integration test.
- `order-service` is the main remaining fast-test gap because it still only has the outbox integration test.
- Contract tests already exist for gateway routes and the shared `ORDER_CREATED` event schema.
- The README, session docs, and project reference should stay aligned with this file.

## Immediate priorities

1. Add fast unit coverage for `order-service`.
2. Re-run the module and full-suite tests after any `order-service` change.
3. Refresh JaCoCo coverage from a clean green build.
4. Keep the demo-oriented docs aligned with the implemented feature set.

## Execution areas

### Test depth

- Focus first on `order-service` business logic, orchestration branches, outbox transitions, and resilience paths.
- Keep `inventory-service` coverage strong for concurrency and reservation edge cases.
- Add boundary protections only when they materially reduce drift risk.

### Demo readiness

- Keep a repeatable demo checklist in the docs.
- Validate one happy path, one failure path, and one observability path before interview use.
- Prefer short, deterministic demo scripts over ad hoc manual steps.

### Engineering polish

- Add CI coverage/report publishing when the suite is stable.
- Consider mutation testing for `order-service` and `inventory-service` once the fast-test layer is broader.
- Add deployment-oriented artifacts only after the testing and demo story is stable.

## Progress tracker

Update this table whenever a task meaningfully changes state.

| ID | Item | Area | Status | Last Updated | Notes |
| --- | --- | --- | --- | --- | --- |
| 1 | Add fast unit coverage for `order-service` | Test depth | In Progress | 2026-06-13 | Main fast-test gap; focus on orchestration, outbox transitions, and resilience branches |
| 2 | Refresh aggregate coverage from a clean green run | Test depth | Not Started | 2026-06-13 | Re-run `mvn test` and `mvn verify` after `order-service` changes |
| 3 | Keep inventory fast coverage aligned with concurrency risks | Test depth | Completed | 2026-06-13 | Service, mapper, and entity coverage already exist, plus optimistic-locking integration coverage |
| 4 | Maintain gateway and event contract coverage | Test depth | Completed | 2026-06-13 | Route contract tests and `ORDER_CREATED` schema contract tests already exist |
| 5 | Maintain a repeatable demo checklist | Demo readiness | Not Started | 2026-06-13 | Keep startup order, requests, outputs, and fallback paths documented |
| 6 | Add lightweight demo smoke validation | Demo readiness | Not Started | 2026-06-13 | Validate happy path, failure path, and observability path |
| 7 | Add CI coverage and report publishing | Engineering polish | Not Started | 2026-06-13 | Publish reports on pull requests once the suite is stable |
| 8 | Add mutation testing for core business logic | Engineering polish | Not Started | 2026-06-13 | Start with `order-service` and `inventory-service` |
| 9 | Add deployment-oriented artifacts | Engineering polish | Not Started | 2026-06-13 | Kubernetes manifests or Helm charts after the rest is stable |