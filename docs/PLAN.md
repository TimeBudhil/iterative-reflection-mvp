# Iterative Reflection Frontend: Plan

Ordered phases of R-ids from [REQUIREMENTS.md](REQUIREMENTS.md). No task text here; tasks live in `phases/NN-slug/tasks/`.

_Last updated: 2026-12-09_

## Phases

| # | Phase | R-ids | N-ids checked here | Blocked by | Status |
|---|---|---|---|---|---|
| 01 | Shell, auth and routing | R1, R2, R11 | N2, N6.1, N6.4 | none | `✅` |
| 02 | Student loop | R3, R4, R5, R6, R7, R8 | N1, N3.1, N3.2, N3.3, N4, N5.1, N5.2 | 01 | `🔵` |
| 05 | MVP and update 2 (built before the pack) | R25.1–R25.13, R26, R27, R28, R29, R30, R31.1, R31.2, R31.3, R31.4, R32, R33.1–R33.6, R34, R35 | N8.1–N8.7, N9.1–N9.4, N10.1, N10.2, N10.3, N10.4, N11, N12.2, N12.3, N13, N14 | none | `✅` |
| 06 | Verification close-out | R31.5 | N7.1, N7.2, N10.5, N12.1 | 05 | `✅` |
| 07 | Explore swipe deck and unlock | R36, R33.7 | N7.3 | none | `✅` |
| 13 | Release 2 end to end | R3.7, R9, R10.8, R13.1–R13.9, R14, R15, R16, R17, R18, R19, R20, R21.1, R22, R23, R25.14, R37, R38, R39, R40, R41.1, R43.1–R43.3 | N3.4, N3.5, N3.6, N3.7, N3.8, N4.3, N5.3, N5.4, N6.5, N6.6, N7.4, N8.9 | none | `✅` |
| 15 | Refinement | R10.1–R10.7, R21.2–R21.4, R41.2–R41.5, R43.4, R43.5, plus the UI upgrade R-ids the prototypes add | N6.7, N8.8, N9.5 | 13 | `🟡` |
| 14 | AWS refactor and deployment | R12, R13.10, R24, R42 | N6.2, N6.3, N12.4 | 15 | `⬜` |

**Parallel:** 02 (only task 11, the three-engines run, left to verify) can run alongside the others. 15 (Refinement) runs after 13, and 14 is last and waits on 15; 15 sits before 14 in order though its number is higher (2026-12-09). Numbers 03, 04, 08, 10, 11 and 12 are retired: 03, 08 and 10 were merged into 13, and 04, 11 and 12 into 14 (2026-12-09).

## 02: Student loop

- **Closes:** R3 (career feed), R4 (career experience), R5 (reflection form), R6 (My Journey), R7 (intake), R8 (student settings). Also checks N1 (performance), N3.1–N3.3 (accessibility basics), N4 (browsers and screen sizes), N5.1 (student finishes the core loop unaided) and N5.2 (consistent error copy).
- **Why here:** it needs the shell and guards from 01. It's the core loop the pilot measures, so its checks come before the deploy close-out.
- **Done when:** a student goes from sign-up through 3 reflections and the intake to My Journey with no help, every R3–R8 acceptance check passes, and the Lighthouse and accessibility checks pass.
- **Phase doc:** [phases/02-student-loop/phase.md](phases/02-student-loop/phase.md)

## 13: Release 2 end to end

- **Closes:** frontend R3.7 (locked feed), R9 (counselor portal), R10 (admin portal, incl. unlock-rate tile), R13.1–R13.9 (theme presets), R14 (Explore as student home), R15 (Insights tab), R16 (career comparison), R17 (celebration and reflection history), R18 (guides), R19 (who viewed, consent, download my data), R20 (counselor export), R21 (admin students and deletion), R22 (contact, privacy, terms pages), R23 (dark mode); backend R25.14 (privacy version at signup), R37 (self-insight), R38 (comparison), R39 (seeded guides), R40 (access log, consent preview, exports), R41 (admin deletion, restore, daily purge); R43 (content quality pass).
- **Why here:** the user's goal (2026-12-09): a working end-to-end app where every backend feature is built and wired into the frontend, so each feature's endpoint and screen land together. Explore and the unlock (07) are done. The content pass (R43, D102) comes last in the phase: it checks the explore cards and guides built here and must leave existing swipes and reflections intact. The user dropped D49's wait on 02, so this runs alongside 02's last check. R22 ships placeholder privacy text until O4 is settled. The R41.4 purge runs as a plain job here; its schedule is R42.4 (14).
- **Done when:** against the dev backend, a new student signs up, lands on Explore, swipes 10 cards, reflects, sees Insights, compares 3 careers, reads a guide and downloads an export holding only their own data; a linked counselor downloads an audit-logged export with no swipes; the admin deactivates and restores a student, and the purge is idempotent (N9.5); the theme works in light and dark on every preset (N3.4, N3.8); every acceptance check of this phase's R-ids passes, the release 2 e2e (N6.7) is green, and the link check reports zero dead links.
- **Phase doc:** not written yet

## 15: Refinement

- **Closes:** the phase 13 work that failed or couldn't be checked in the by-hand e2e run (2026-12-09): R10.1–R10.7 (admin portal: metrics show no data, the date filter doesn't work and needs a default), R21.2–R21.4 and R41.2–R41.5 (deactivating a student fails with "couldn't deactivate account"; restore and the purge label untested), R43.4 (hook sign-off) and R43.5 with N6.7, N8.8, N9.5 (release 2 acceptance). Also the upgraded UI from two prototyping rounds, mobile first, then desktop, whose R-ids are added by `amend` when the prototypes settle, and the desktop swipe animation (R14.3, N3.6: works on touch, weak on desktop).
- **Why here:** the e2e run showed the app mostly works, so 13 closes with what passed, and the failures, the untested items and the new look land together before the deploy. 14 needs final code and UI (D96).
- **Done when:** the admin metrics, the date filter (with its default), deactivate, restore and the purge label pass by hand; the upgraded UI matches the approved mobile and desktop prototypes; desktop swiping animates smoothly; the hooks are signed off; and the release 2 acceptance (task 25) passes.
- **Before the phase doc:** `/budhilthijm-skills:prototype` for the mobile UI, then for the desktop UI; then `amend` the new UI rows and run `to-phase-doc 15`. Carried tasks are already in `phases/15-refinement/tasks/` (06, 16, 17, 18, 23, 25, keeping their numbers).
- **Phase doc:** not written yet

## 14: AWS refactor and deployment

- **Closes:** R42 (backend on Lambda with SnapStart, one origin behind CloudFront, sessions and rate limits across instances, the R41.4 purge on a schedule, smoke test on the deployed stack); R12 (production build, deploy folder, nginx front door, local HTTPS rehearsal); R13.10 (carried-over CI, rehearsal and smoke run, D119); R24 (the frontend behind the CloudFront origin). Also checks N6.2 (e2e happy path per role), N6.3 (CI) and N12.4 (hosting budget).
- **Why here:** the user merged the AWS refactor and both deployments into one phase (2026-12-09). It needs final code, content and UI from 13 and 15 (D96). Waits on O3/O6 (frontend runtime behind CloudFront, the same question asked twice) and O7 (session and rate-limit store, blocks R42.3), both decided here.
- **Done when:** the root CI run is green, the e2e happy path passes for each role, the scheduled purge runs, sessions and rate limits hold across two instances, `pnpm e2e:smoke` passes against the CloudFront URL, and the first full month's cost is ≤ $20.
- **Phase doc:** not written yet

## Not planned

S4 ("Forgot password?" help), S5 (backfilled admin activity), S6 and S15 (phase 2 assignments), S7 and S16 (counselor notes and nudges), S10 (manual password reset), S13 (Testcontainers Postgres test) and S14 (backfilled `COUNSELOR_CREATED` rows) are waiting. Each needs an `amend` that promotes it to In-Scope. S13 is the likeliest, alongside 14; S5 and S14 go together; S6/S15 come after release 2; S7/S16 first need a decision on the read-only counselor rule (R32.4).
