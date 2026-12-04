# Iterative Reflection Frontend: Glossary

_Last updated: 2026-12-04_

## Terms

| Term | Meaning | Avoid |
|---|---|---|
| Admin activity | The `/admin/audit` tab listing theme changes and counselor create/(de)activate (R13.9) | |
| Career | A catalog entry the student explores one at a time; content comes from the backend | job |
| Color mode | Light, Dark or System, stored per browser; separate from the admin's preset (R23) | theme |
| Color slot | One of the 15 named colors (`background`, `primary`, `highlight`, …) components use instead of raw values (N6.5) | color token |
| Comparison | `/student/compare`: 2–3 reflected careers side by side (R16) | |
| Consent screen | What a counselor will see, shown before a link is made (R19.2) | |
| Counselor views | The `/admin/audit` tab listing counselor reads of student detail (R10.6) | audit (alone) |
| Demo account | A dev-only seeded backend account, password `demo`, used by e2e (N6.2) | test user |
| Exhausted state | The feed's "You've explored every career." screen when the backend returns no card (R3.4) | seen it all |
| Experience | A career's pages, shown one at a time at `/student/careers/[id]` (R4) | lesson |
| Explore card | One career's short preview on Explore: hook, ≤1 media, ≤2 links (R14.2) | short card |
| Explore | `/student/explore`, the student home: swipe through explore cards (R14) | quick look, swipe mode |
| Feed card | The one career card on `/student/feed`, stable until reflected on or abandoned (R3) | |
| Guide | Read-only how-to pages at `/student/guides` (R18) | article |
| Highlight | The single accent slot, fill only, never text; text in that hue uses `highlight-text` (D32) | |
| Insights | My Journey's second tab: top interests, abandoned careers, score trends (R15) | self-insight |
| Intake prompt | The feed modal offering the intake while `intakePromptDue` is true (R3.5) | |
| Intake | The interests form at `/student/intake`, offered after the 3rd reflection (R7) | interests form |
| Join code | A counselor's code students enter to link; shown and rotated on `/counselor/students` (R9.1) | invite code |
| Link | A student's consent letting a counselor see their progress; managed in My counselors (R8.4) | |
| My Journey | The student's `/student/journey` page: Saved careers plus progress stats (R6) | dashboard |
| Pending deletion | A deactivated student's status in the 30-day restore window (R21) | soft-deleted |
| Portal | A role's area under its prefix (`/student`, `/counselor`, `/admin`) with its own sidebar and guard (R11.1) | |
| Preset | One admin-selectable palette (`grove`, `harbor`, `plum`, `slate`) filling every color slot (R13.1) | theme colors |
| Rehearsal | The root `deploy/` docker-compose run of the prod setup on `https://localhost` (R12) | staging |
| Retry panel | The error panel for 5xx/network errors, showing the `X-Request-Id` (R11.6) | |
| Review mode | The experience view for an already-reflected career: free navigation, Edit reflection, no Abandon (R4.5) | |
| Role guard | The client-side redirect in each portal layout that keeps a role on its own prefix (R2.2) | middleware |
| Role home | Each role's landing page: `/student/explore`, `/counselor/students`, `/admin/metrics` (R2.1) | |
| Saved | My Journey's default filter: careers with a YES or MAYBE verdict (R6.3) | bookmarked |
| Smoke test | `pnpm e2e:smoke`, the cross-role flow run against the rehearsal on three engines (R12.5) | |
| Status copy | The written message per backend status a page can get; backend `detail` is never shown (N5.2) | |
| Swipe | Interested or Not for me on an explore card, by drag, button or arrow key (R14.3) | like, vote |
| Theme hint | The `ir-theme` `localStorage` value applied before first paint, then overwritten by the server (D42) | |
| Token check | `tokens.test.ts`: asserts AA pairs per preset and bans raw colors in source (N6.5) | |
| Unlock | The one-time switch at 10 swipes that opens the feed (R14.5) | |
| Verdict | A reflection's YES / MAYBE / NO answer, styled by one shared verdict mapping (R6.6) | rating |
| Who viewed my data | The Settings card listing counselor views of the student (R19.1) | access log |
| Wordmark | The "Iterative Reflection" text logo in `primary` atop each portal and the sign-in form | logo |
