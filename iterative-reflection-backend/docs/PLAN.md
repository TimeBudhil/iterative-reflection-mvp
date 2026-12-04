# Iterative Reflection Backend: Plan

Ordered phases of R-ids from [REQUIREMENTS.md](REQUIREMENTS.md). No task text here; tasks live in `phases/NN-slug/tasks/`.

_Last updated: 2026-12-04_

## Phases

| # | Phase | R-ids | N-ids checked here | Blocked by | Status |
|---|---|---|---|---|---|
| 01 | MVP and update 2 (built before the pack) | R1.1–R1.13, R2, R3, R4, R5, R6, R7.1, R7.2, R7.3, R7.4, R8, R9.1–R9.6, R10, R11 | N2.1–N2.7, N3.1–N3.4, N4.1, N4.2, N4.3, N4.4, N5, N6.2, N6.3, N7, N8 | none | `✅` |
| 02 | Verification close-out | R7.5 | N1.1, N1.2, N4.5, N6.1 | 01 | `✅` |
| 03 | Explore swipe deck and unlock | R12, R9.7 | N1.3 | none | `🟡` |
| 04 | Insight, comparison and guides | R13, R14, R15 | none | none | `⬜` |
| 05 | Student privacy and export | R1.14, R16 | N1.4, N2.9 | 03 | `⬜` |
| 06 | Admin-run account deletion | R17 | N2.8, N3.5 | 03, 05 | `⬜` |
| 07 | Content quality pass | R19 | none | 03, 04, 05, 06 | `⬜` |
| 08 | AWS Lambda deployment | R18 | N6.4 | 06, 07 | `⬜` |

**Parallel:** 03 and 04 can start at once; 05 can start when 03 is done, alongside 04. 06 needs 03 and 05; 07 needs all four feature phases; 08 is last.

## 03: Explore swipe deck and unlock

- **Closes:** R12 (explore cards, `GET /api/explore/next`, swipe with affinity nudge, re-swipe, undo, 10-swipe feed unlock, swipe privacy); R9.7 (Explore unlock rate in pilot metrics).
- **Why here:** release 2's core feature, needing only the built catalog, feed and affinity. Swipes are data that the export (05), the purge (06) and the content pass (07) all build on. R9.7 extends the frozen phase 01's R9 but reads the R12.6 unlock, so it lands here.
- **Done when:** a seeded student swipes 10 cards, `GET /api/feed/next` turns from `locked: true` to serving a career, and the N1.3 swipe latency check passes.
- **Phase doc:** [phases/03-explore-swipe-deck-and-unlock/phase.md](phases/03-explore-swipe-deck-and-unlock/phase.md)

## 04: Insight, comparison and guides

- **Closes:** R13 (student self-insight endpoint); R14 (side-by-side comparison of 2–3 reflected careers); R15 (seeded read-only guides in a new `guide` module).
- **Why here:** student read views over data that already exists (affinity, reflections, abandons), plus static guides. They need no other release 2 phase, so they run parallel with 03. Guides must exist before 07 link-checks them.
- **Done when:** a seeded student gets their insights, compares 3 reflected careers and reads a guide by slug, with another student's data never returned.
- **Phase doc:** [phases/04-insight-comparison-and-guides/phase.md](phases/04-insight-comparison-and-guides/phase.md)

## 05: Student privacy and export

- **Closes:** R1.14 (privacy-policy version recorded at signup); R16 (student access log, consent preview before linking, student export, linked-counselor export).
- **Why here:** the export holds swipes (R16.3) and leaves them out for counselors (R16.4, D41), so it waits for 03. R1.14 extends the frozen phase 01's R1; it joins the other privacy work here.
- **Done when:** two seeded students each download an export holding only their own data (N2.9), a linked counselor's export has no swipes and is audit-logged, and the N1.4 export latency check passes.
- **Phase doc:** not written yet

## 06: Admin-run account deletion

- **Closes:** R17 (admin student list, deactivate for 30 days, restore, daily purge job, deletion entries in the activity log).
- **Why here:** the purge must hard-delete every student table, swipes (03) and the privacy fields (05) included, so it comes after both. N2.8 checks every release 2 field once they all exist. The schedule that triggers the purge on Lambda is R18.4 (08).
- **Done when:** a deactivated student is restored intact within the window, and past `purgeAt` the job removes every row of theirs except anonymized audit rows, twice in a row with nothing extra purged (N3.5).
- **Phase doc:** not written yet

## 07: Content quality pass

- **Closes:** R19 (link and embed check, ≥40 balanced careers, richer experiences, explore cards for a 30-second decision, migration-only content changes).
- **Why here:** D44 puts it after the release 2 features: it checks and grows explore cards (03) and guides (04), and must leave existing swipes and reflections intact.
- **Done when:** the link-check script reports zero dead or non-allowlisted links, the catalog meets the R19.2/R19.3 counts, and the dev H2 migrates with data in place.
- **Phase doc:** not written yet

## 08: AWS Lambda deployment

- **Closes:** R18 (backend on Lambda with SnapStart, one CloudFront origin, cross-instance sessions and rate limits, scheduled purge, deployed smoke test).
- **Why here:** D38 makes the Lambda move the last phase of release 2, after the features are built and verified; it schedules 06's purge (R18.4). Waits on O2 (frontend runtime, R18.2) and O3 (session and rate-limit store, blocks R18.3), both decided in this phase.
- **Done when:** the frontend `pnpm e2e:smoke` flow passes against the CloudFront URL, and the first full month's cost is ≤ $20 (N6.4).
- **Phase doc:** not written yet

## Not planned

S2 (manual password reset), S5 (Testcontainers Postgres test), S6 (backfilled `COUNSELOR_CREATED` rows), S7 (phase 2 assignments) and S8 (counselor notes and nudges) are waiting. Each needs an `amend` that promotes it to In-Scope; S5 is the likeliest, alongside the R18 deploy; S6 is paired with frontend S5; S7 comes after release 2; S8 first needs a decision on the read-only counselor rule (R8.4).
