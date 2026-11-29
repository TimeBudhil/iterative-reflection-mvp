# Iterative Reflection Frontend: Glossary

_Last updated: 2026-11-29_

## Terms

| Term | Meaning | Avoid |
|---|---|---|
| Admin activity | The `/admin/audit` tab listing theme changes and counselor create/(de)activate (R13.9) | |
| Career | A catalog entry the student explores one at a time; content comes from the backend | job |
| Color slot | One of the 15 named colors (`background`, `primary`, `highlight`, …) components use instead of raw values (N6.5) | color token |
| Counselor views | The `/admin/audit` tab listing counselor reads of student detail (R10.6) | audit (alone) |
| Demo account | A dev-only seeded backend account, password `demo`, used by e2e (N6.2) | test user |
| Exhausted state | The feed's "You've explored every career." screen when the backend returns no card (R3.4) | seen it all |
| Experience | A career's pages, shown one at a time at `/student/careers/[id]` (R4) | lesson |
| Feed card | The one career card on `/student/feed`, stable until reflected on or abandoned (R3) | |
| Highlight | The single accent slot, fill only, never text; text in that hue uses `highlight-text` (D32) | |
| Intake | The interests form at `/student/intake`, offered after the 3rd reflection (R7) | interests form |
| Intake prompt | The feed modal offering the intake while `intakePromptDue` is true (R3.5) | |
| Join code | A counselor's code students enter to link; shown and rotated on `/counselor/students` (R9.1) | invite code |
| Link | A student's consent letting a counselor see their progress; managed in My counselors (R8.4) | |
| My Journey | The student's `/student/journey` page: Saved careers plus progress stats (R6) | dashboard |
| Portal | A role's area under its prefix (`/student`, `/counselor`, `/admin`) with its own sidebar and guard (R11.1) | |
| Preset | One admin-selectable palette (`grove`, `harbor`, `plum`, `slate`) filling every color slot (R13.1) | theme colors |
| Rehearsal | The root `deploy/` docker-compose run of the prod setup on `https://localhost` (R12) | staging |
| Retry panel | The error panel for 5xx/network errors, showing the `X-Request-Id` (R11.6) | |
| Review mode | The experience view for an already-reflected career: free navigation, Edit reflection, no Abandon (R4.5) | |
| Role guard | The client-side redirect in each portal layout that keeps a role on its own prefix (R2.2) | middleware |
| Role home | Each role's landing page: `/student/feed`, `/counselor/students`, `/admin/metrics` (R2.1) | |
| Saved | My Journey's default filter: careers with a YES or MAYBE verdict (R6.3) | bookmarked |
| Smoke test | `pnpm e2e:smoke`, the cross-role flow run against the rehearsal on three engines (R12.5) | |
| Status copy | The written message per backend status a page can get; backend `detail` is never shown (N5.2) | |
| Theme hint | The `ir-theme` `localStorage` value applied before first paint, then overwritten by the server (D42) | |
| Token check | `tokens.test.ts`: asserts AA pairs per preset and bans raw colors in source (N6.5) | |
| Verdict | A reflection's YES / MAYBE / NO answer, styled by one shared verdict mapping (R6.6) | rating |
| Wordmark | The "Iterative Reflection" text logo in `primary` atop each portal and the sign-in form | logo |
