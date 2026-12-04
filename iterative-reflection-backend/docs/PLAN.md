# Iterative Reflection Backend: Plan

Ordered phases of R-ids from [REQUIREMENTS.md](REQUIREMENTS.md). No task text here; tasks live in `phases/NN-slug/tasks/`.

_Last updated: 2026-12-04_

## Phases

| # | Phase | R-ids | N-ids checked here | Blocked by | Status |
|---|---|---|---|---|---|
| 01 | MVP and update 2 (built before the pack) | R1.1–R1.13, R2, R3, R4, R5, R6, R7.1, R7.2, R7.3, R7.4, R8, R9.1–R9.6, R10, R11 | N2.1–N2.7, N3.1–N3.4, N4.1, N4.2, N4.3, N4.4, N5, N6.2, N6.3, N7, N8 | none | `✅` |
| 02 | Verification close-out | R7.5 | N1.1, N1.2, N4.5, N6.1 | 01 | `✅` |
| 03 | Explore swipe deck and unlock | R12, R9.7 | N1.3 | none | `✅` |
| 04 | Release 2 features | R1.14, R13, R14, R15, R16, R17 | N1.4, N2.8, N2.9, N3.5 | none | `⬜` |
| 07 | Content quality pass | R19 | none | 04 | `⬜` |
| 08 | AWS refactor | R18.1, R18.3, R18.4 | none | 07 | `⬜` |
| 09 | Deployment | R18.2, R18.5 | N6.4 | 08 | `⬜` |

**Parallel:** none. 04 (all release 2 features, alongside the frontend's release 2 phase) comes next; then 07, 08 and 09 in order. 05 and 06 were folded into 04 and their numbers are retired.

## 04: Release 2 features

- **Closes:** R13 (student self-insight); R14 (comparison of 2–3 reflected careers); R15 (seeded read-only guides); R1.14 and R16 (privacy-policy version at signup, access log, consent preview, student and linked-counselor export); R17 (admin student list, deactivate, restore, daily purge, activity entries).
- **Why here:** the user chose to ship every release 2 feature in one phase, with the frontend building its screens alongside (2026-12-04). 03's swipes are done, so the export (R16.3, D41) and the purge (R17) can cover them; the purge also covers the privacy fields added in this phase. The Lambda schedule for the purge is R18.4 (08).
- **Done when:** a seeded student gets insights, compares 3 reflected careers, reads a guide and downloads an export holding only their own data (N2.9); a linked counselor's export has no swipes and is audit-logged; a deactivated student is restored intact, and past `purgeAt` the job removes every row of theirs except anonymized audit rows, twice in a row with nothing extra purged (N3.5); the N1.4 export latency check passes.
- **Phase doc:** [phases/04-insight-comparison-and-guides/phase.md](phases/04-insight-comparison-and-guides/phase.md) (written for the old, smaller scope: re-run to-phase-doc and to-tasks)

## 07: Content quality pass

- **Closes:** R19 (link and embed check, ≥40 balanced careers, richer experiences, explore cards for a 30-second decision, migration-only content changes).
- **Why here:** D44 puts it after the release 2 features: it checks and grows explore cards (03) and guides (04), and must leave existing swipes and reflections intact.
- **Done when:** the link-check script reports zero dead or non-allowlisted links, the catalog meets the R19.2/R19.3 counts, and the dev H2 migrates with data in place.
- **Phase doc:** not written yet

## 08: AWS refactor

- **Closes:** R18.1 (backend runs on AWS Lambda with SnapStart), R18.3 (sessions and rate limits across instances), R18.4 (the R17.4 purge on a schedule).
- **Why here:** the user split the old Lambda phase into a refactor and a deployment (2026-12-04). This is the code-side move (D38), after content is final. Waits on O3 (session and rate-limit store, blocks R18.3), decided in this phase.
- **Done when:** the app runs in a Lambda-style runtime with sessions and rate limits shared across two instances, and the scheduled purge runs the R17.4 job.
- **Phase doc:** not written yet

## 09: Deployment

- **Closes:** R18.2 (one origin behind CloudFront), R18.5 (smoke test against the deployed stack).
- **Why here:** last phase of release 2 (D38), after the refactor. Waits on O2 (frontend runtime behind CloudFront, R18.2), decided here with the frontend's deployment phase.
- **Done when:** the frontend `pnpm e2e:smoke` flow passes against the CloudFront URL, and the first full month's cost is ≤ $20 (N6.4).
- **Phase doc:** not written yet

## Not planned

S2 (manual password reset), S5 (Testcontainers Postgres test), S6 (backfilled `COUNSELOR_CREATED` rows), S7 (phase 2 assignments) and S8 (counselor notes and nudges) are waiting. Each needs an `amend` that promotes it to In-Scope; S5 is the likeliest, alongside the R18 deploy; S6 is paired with frontend S5; S7 comes after release 2; S8 first needs a decision on the read-only counselor rule (R8.4).
