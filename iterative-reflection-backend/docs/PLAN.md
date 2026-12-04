# Iterative Reflection Backend: Plan

Ordered phases of R-ids from [REQUIREMENTS.md](REQUIREMENTS.md). No task text here; tasks live in `phases/NN-slug/tasks/`.

_Last updated: 2026-12-03_

## Phases

| # | Phase | R-ids | N-ids checked here | Blocked by | Status |
|---|---|---|---|---|---|
| 01 | MVP and update 2 (built before the pack) | R1, R2, R3, R4, R5, R6, R7.1, R7.2, R7.3, R7.4, R8, R9, R10, R11 | N2, N3, N4.1, N4.2, N4.3, N4.4, N5, N6.2, N6.3, N7, N8 | none | `✅` |
| 02 | Verification close-out | R7.5 | N1.1, N1.2, N4.5, N6.1 | 01 | `✅` |

**Parallel:** none; 02 is the only open phase.

## Not planned

S1 (static guides), S2 (manual password reset), S3 (data export and account deletion), S4 (self-insight summary), S5 (Testcontainers Postgres test) and S6 (backfilled `COUNSELOR_CREATED` rows) are waiting. Each needs an `amend` that promotes it to In-Scope; S5 is the likeliest, together with the EC2/Postgres move, and S6 is paired with frontend S5.
