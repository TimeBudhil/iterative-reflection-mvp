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

**Parallel:** 02 (only its Firefox run left) and 03 can run at the same time; 04 is last and also waits on the backend's 07–09 (content, AWS refactor, deployment).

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

## Not planned

S1 (reflection version history), S2 ("seen it all" screen), S3 (dark mode), S4 ("Forgot password?" help) and S5 (backfilled admin activity) are waiting. Each needs an `amend` that promotes it to In-Scope; S5 also needs backend S6 first.
