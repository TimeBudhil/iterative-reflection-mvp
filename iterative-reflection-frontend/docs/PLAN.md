# Iterative Reflection Frontend: Plan

Ordered phases of R-ids from [REQUIREMENTS.md](REQUIREMENTS.md). No task text here; tasks live in `phases/NN-slug/tasks/`.

_Last updated: 2026-12-04_

## Phases

| # | Phase | R-ids | N-ids checked here | Blocked by | Status |
|---|---|---|---|---|---|
| 01 | Shell, auth and routing | R1, R2, R11 | N2, N6.1, N6.4 | none | `✅` |
| 02 | Student loop | R3, R4, R5, R6, R7, R8 | N1, N3.1, N3.2, N3.3, N4, N5.1, N5.2 | 01 | `🟡` |
| 03 | Counselor and admin portals | R9, R10 | none | 01 | `⬜` |
| 04 | Deploy and theme close-out | R12, R13 | N3.4, N3.5, N5.3, N6.2, N6.3, N6.5, N6.6 | 02, 03 | `⬜` |

**Parallel:** 02 and 03 can run at the same time once 01 is done.

## 02: Student loop

- **Closes:** R3 (career feed), R4 (career experience), R5 (reflection form), R6 (My Journey), R7 (intake), R8 (student settings). Also checks N1 (performance), N3.1–N3.3 (accessibility basics), N4 (browsers and screen sizes), N5.1 (student finishes the core loop unaided) and N5.2 (consistent error copy).
- **Why here:** it needs the shell and guards from 01. It's the core loop the pilot measures, so its checks come before the deploy close-out.
- **Done when:** a student goes from sign-up through 3 reflections and the intake to My Journey with no help, every R3–R8 acceptance check passes, and the Lighthouse and accessibility checks pass.
- **Phase doc:** [phases/02-student-loop/phase.md](phases/02-student-loop/phase.md)

## 03: Counselor and admin portals

- **Closes:** R9 (counselor portal: join code, linked students, student detail, settings), R10 (admin portal: metrics, counselors, audit log, settings).
- **Why here:** it needs only 01's shell and guards, so it runs in parallel with 02.
- **Done when:** every R9 and R10 acceptance check passes against the dev backend.
- **Phase doc:** [phases/03-counselor-and-admin-portals/phase.md](phases/03-counselor-and-admin-portals/phase.md)

## 04: Deploy and theme close-out

- **Closes:** R12 (production build, deploy folder, nginx front door, HTTPS rehearsal smoke test), R13 (admin-selectable theme presets, including R13.10's carried-over verification). Also checks N3.4 and N3.5 (contrast for every preset, accessible theme card), N5.3 (brand check sign-off), N6.2 (e2e happy path per role), N6.3 (CI), N6.5 (color-slot rule) and N6.6 (theme e2e).
- **Why here:** it's the end-to-end work: the per-role e2e, the CI run and the smoke test cover every page from 01–03. O2 (prod host) doesn't block it, because R12 is a local rehearsal (D9).
- **Done when:** the root CI run is green, `https://localhost` serves the app on Postgres, `pnpm e2e:smoke` passes on Chromium, Firefox and WebKit, the e2e happy path passes for each role, and the developer has signed off the N5.3 brand check in HISTORY.
- **Phase doc:** not written yet

## Not planned

S1 (reflection version history), S2 ("seen it all" screen), S3 (dark mode), S4 ("Forgot password?" help) and S5 (backfilled admin activity) are waiting. Each needs an `amend` that promotes it to In-Scope; S5 also needs backend S6 first.
