# Session Maintenance Process

This file defines the standard cleanup and summarization process to run at the end of a meaningful work session.

## Goal

Keep project context easy to resume by updating:

- current status and pending work
- implementation learnings
- project-specific reference details
- a visible summary log in `README.md`

## When to run this process

Run this process when one of the following is true:

- a major feature was added
- a debugging milestone was reached
- tests were stabilized or coverage changed materially
- a session is ending and the next session will need context

## Standard process

1. Clean up temporary reasoning and confirm the current project state.
2. Update `docs/session-handoff-summary.md`.
3. Update `docs/session-learnings.md`.
4. Update `docs/project-reference.md` if architecture, infrastructure, test strategy, or demo hooks changed.
5. Update `README.md`:
   - keep the `Session Docs` links current
   - append a new entry to the `Summarization Log`
6. Verify all referenced files and paths still exist.

## Required standards for `session-handoff-summary.md`

- Clearly separate:
  - completed work
  - pending work
  - known blockers
  - recommended next steps
- Capture the highest-priority unfinished technical issue first.
- Include the most useful commands for the next session when applicable.

## Required standards for `session-learnings.md`

- Every new learning should include in-project references when possible.
- Prefer concrete references to:
  - modules
  - services
  - docs
  - config files
  - tests
- If a learning came from a failure, describe:
  - what failed
  - where it failed
  - what fix direction was chosen

Examples of acceptable reference styles:

- `order-service/src/test/java/...`
- `monitoring/prometheus/prometheus.yml`
- `docs/jvm-tuning-notes.md`

## Required standards for `project-reference.md`

- Keep it factual and stable.
- Avoid session-specific debugging chatter unless it is an active hotspot worth preserving.
- Update it when any of these change:
  - module responsibilities
  - infrastructure stack
  - testing layers
  - interview/demo hooks

## Required standards for the README summarization log

Each log entry should contain:

- date
- short title
- short outcome summary
- links to the updated session docs when useful

## Recommended README log format

```md
- `YYYY-MM-DD`: Short title. Brief summary of what changed and what remains. See `docs/session-handoff-summary.md`.
```

## End-of-session checklist

- `docs/session-handoff-summary.md` updated
- `docs/session-learnings.md` updated with in-project references where needed
- `docs/project-reference.md` updated if system facts changed
- `README.md` updated with a new summarization log entry
- major blockers stated plainly
- next session starting point made obvious
