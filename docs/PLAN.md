# Iterative Reflection Frontend: Plan

Ordered phases of R-ids from [REQUIREMENTS.md](REQUIREMENTS.md). No task text here; tasks live in `phases/NN-slug/tasks/`.

_Last updated: 2026-12-04_

## Phases

| # | Phase | R-ids | N-ids checked here | Blocked by | Status |
|---|---|---|---|---|---|
| 01 | Shell, auth and routing | R1, R2, R11 | N2, N6.1, N6.4 | none | `✅` |
| 02 | Student loop | R3, R4, R5, R6, R7, R8 | N1, N3.1, N3.2, N3.3, N4, N5.1, N5.2 | 01 | `🔵` |
| 03 | Release 2 features | R3.7, R9, R10, R13, R14, R15, R16, R17, R18, R19, R20, R21, R22, R23 | N3.4, N3.5, N3.6, N3.7, N3.8, N4.3, N5.3, N5.4, N6.5, N6.6, N6.7 | 01 | `⬜` |
| 04 | Deployment | R12, R24 | N6.2, N6.3 | 02, 03 | `⬜` |
| 05 | MVP and update 2 (built before the pack) | R25.1–R25.13, R26, R27, R28, R29, R30, R31.1, R31.2, R31.3, R31.4, R32, R33.1–R33.6, R34, R35 | N8.1–N8.7, N9.1–N9.4, N10.1, N10.2, N10.3, N10.4, N11, N12.2, N12.3, N13, N14 | none | `✅` |
| 06 | Verification close-out | R31.5 | N7.1, N7.2, N10.5, N12.1 | 05 | `✅` |
| 07 | Explore swipe deck and unlock | R36, R33.7 | N7.3 | none | `✅` |
| 08 | Release 2 features | R25.14, R37, R38, R39, R40, R41 | N7.4, N8.8, N8.9, N9.5 | none | `⬜` |
| 10 | Content quality pass | R43 | none | 08 | `⬜` |
| 11 | AWS refactor | R42.1, R42.3, R42.4 | none | 10 | `⬜` |
| 12 | Deployment | R42.2, R42.5 | N12.4 | 11 | `⬜` |

**Parallel:** 02 (only its Firefox run left) and 03 can run at the same time; 04 is last and also waits on the backend's 07–09 (content, AWS refactor, deployment).

**Parallel:** none. 04 (all release 2 features, alongside the frontend's release 2 phase) comes next; then 07, 08 and 09 in order. 05 and 06 were folded into 04 and their numbers are retired.

## 02: Student loop

- **Closes:** R3 (career feed), R4 (career experience), R5 (reflection form), R6 (My Journey), R7 (intake), R8 (student settings). Also checks N1 (performance), N3.1–N3.3 (accessibility basics), N4 (browsers and screen sizes), N5.1 (student finishes the core loop unaided) and N5.2 (consistent error copy).
- **Why here:** it needs the shell and guards from 01. It's the core loop the pilot measures, so its checks come before the deploy close-out.
- **Done when:** a student goes from sign-up through 3 reflections and the intake to My Journey with no help, every R3–R8 acceptance check passes, and the Lighthouse and accessibility checks pass.
- **Phase doc:** [phases/02-student-loop/phase.md](phases/02-student-loop/phase.md)

## 03: Release 2 features

- **Closes:** R3.7 (locked feed message); R14 (Explore swipe deck, the student home); R15 (Insights tab); R16 (career comparison); R17 (celebration and reflection history); R18 (guides); R19 (who viewed, consent, download my data); R20 (counselor export); R21 (admin student list and deletion); R22 (contact, privacy and terms pages); R23 (dark mode). Also R9 and R10 (counselor and admin portals) and R13 (theme presets), which R20, R21 and R23 build on.
- **Why here:** the user chose to ship every release 2 feature in one phase, matching the backend's phase 04 (2026-12-04). Explore and the locked feed use backend phase 03 (done); Insights, comparison, guides, privacy, export and deletion use backend 04's endpoints, so those slices wait on them. R2.1 (Explore as home) sits in frozen phase 01; R14.1 builds it.
- **Done when:** a new student signs up, lands on Explore, swipes 10 cards and reflects (N6.7); every R3.7, R9, R10, R13–R23 acceptance check passes against the dev backend; the theme and dark-preset contrast checks pass (N3.4, N3.8).
- **Phase doc:** [phases/03-counselor-and-admin-portals/phase.md](phases/03-counselor-and-admin-portals/phase.md) (written for the old portals-only scope: re-run to-phase-doc and to-tasks)

## 04: Deployment

- **Closes:** R12 (production build, deploy folder, nginx front door, HTTPS rehearsal smoke test), R24 (the frontend behind the backend's CloudFront origin). Also checks N6.2 (e2e happy path per role) and N6.3 (CI).
- **Why here:** the end-to-end work over every page from 01–03. It deploys with the backend's 09, after its content pass (07) and AWS refactor (08). Waits on O3 (which runtime serves Next behind CloudFront), decided with the backend's deployment.
- **Done when:** the root CI run is green, the local HTTPS rehearsal and `pnpm e2e:smoke` pass on Chromium, Firefox and WebKit, the e2e happy path passes for each role, and the smoke test passes against the CloudFront URL.
- **Phase doc:** not written yet

## 08: Release 2 features

- **Closes:** R37 (student self-insight); R38 (comparison of 2–3 reflected careers); R39 (seeded read-only guides); R25.14 and R40 (privacy-policy version at signup, access log, consent preview, student and linked-counselor export); R41 (admin student list, deactivate, restore, daily purge, activity entries).
- **Why here:** the user chose to ship every release 2 feature in one phase, with the frontend building its screens alongside (2026-12-04). 03's swipes are done, so the export (R40.3, D99) and the purge (R41) can cover them; the purge also covers the privacy fields added in this phase. The Lambda schedule for the purge is R42.4 (08).
- **Done when:** a seeded student gets insights, compares 3 reflected careers, reads a guide and downloads an export holding only their own data (N8.9); a linked counselor's export has no swipes and is audit-logged; a deactivated student is restored intact, and past `purgeAt` the job removes every row of theirs except anonymized audit rows, twice in a row with nothing extra purged (N9.5); the N7.4 export latency check passes.
- **Phase doc:** [phases/08-insight-comparison-and-guides/phase.md](phases/08-insight-comparison-and-guides/phase.md) (written for the old, smaller scope: re-run to-phase-doc and to-tasks)

## 10: Content quality pass

- **Closes:** R43 (link and embed check, ≥40 balanced careers, richer experiences, explore cards for a 30-second decision, migration-only content changes).
- **Why here:** D102 puts it after the release 2 features: it checks and grows explore cards (03) and guides (04), and must leave existing swipes and reflections intact.
- **Done when:** the link-check script reports zero dead or non-allowlisted links, the catalog meets the R43.2/R43.3 counts, and the dev H2 migrates with data in place.
- **Phase doc:** not written yet

## 11: AWS refactor

- **Closes:** R42.1 (backend runs on AWS Lambda with SnapStart), R42.3 (sessions and rate limits across instances), R42.4 (the R41.4 purge on a schedule).
- **Why here:** the user split the old Lambda phase into a refactor and a deployment (2026-12-04). This is the code-side move (D96), after content is final. Waits on O7 (session and rate-limit store, blocks R42.3), decided in this phase.
- **Done when:** the app runs in a Lambda-style runtime with sessions and rate limits shared across two instances, and the scheduled purge runs the R41.4 job.
- **Phase doc:** not written yet

## 12: Deployment

- **Closes:** R42.2 (one origin behind CloudFront), R42.5 (smoke test against the deployed stack).
- **Why here:** last phase of release 2 (D96), after the refactor. Waits on O6 (frontend runtime behind CloudFront, R42.2), decided here with the frontend's deployment phase.
- **Done when:** the frontend `pnpm e2e:smoke` flow passes against the CloudFront URL, and the first full month's cost is ≤ $20 (N12.4).
- **Phase doc:** not written yet

## Not planned

S1 (reflection version history), S2 ("seen it all" screen), S3 (dark mode), S4 ("Forgot password?" help) and S5 (backfilled admin activity) are waiting. Each needs an `amend` that promotes it to In-Scope; S5 also needs backend S6 first.

S10 (manual password reset), S13 (Testcontainers Postgres test), S14 (backfilled `COUNSELOR_CREATED` rows), S15 (phase 2 assignments) and S16 (counselor notes and nudges) are waiting. Each needs an `amend` that promotes it to In-Scope; S13 is the likeliest, alongside the R42 deploy; S14 is paired with frontend S13; S15 comes after release 2; S16 first needs a decision on the read-only counselor rule (R32.4).
