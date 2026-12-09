# Iterative Reflection Frontend: Glossary

_Last updated: 2026-12-09_

## Terms

| Term | Meaning | Avoid |
|---|---|---|
| Admin activity | The `/admin/audit` tab listing theme changes and counselor create/(de)activate (R13.9) | |
| Career | A catalog entry: title, 3–5 sentence summary, tags, 5–10 min duration and ordered pages; the student explores one at a time (R27.1) | job |
| Color mode | Light, Dark or System, stored per browser; separate from the admin's preset (R23) | theme |
| Color slot | One of the 15 named colors (`background`, `primary`, `highlight`, …) components use instead of raw values (N6.5) | color token |
| Comparison | `/student/compare`: two or three of a student's reflected careers side by side (R16, R38.1) |  |
| Consent screen | What a counselor will see, shown before a link is made (R19.2) | |
| Counselor views | The `/admin/audit` tab listing counselor reads of student detail (R10.6) | audit (alone) |
| Demo account | A dev-only seeded account, password `demo`, used by e2e and left out of pilot metrics (N6.2, R34.1) | test user |
| Exhausted state | The feed's "You've explored every career." screen when the backend returns no card (R3.4) | seen it all |
| Experience | A career's ordered pages, worked through one at a time at `/student/careers/[id]` before reflecting (R4) | lesson |
| Explore card | A career's short seeded preview on Explore: hook, ≤1 media, ≤2 links (R14.2, R36.1) | short card |
| Explore | `/student/explore`, the student home: a swipe deck of explore cards, separate from the feed (R14, R36) | quick look, swipe mode |
| Feed card | The one in-progress career the feed serves at `/student/feed`, stored per student until reflected on or abandoned (R3, R28.1) | in-progress card |
| Guide | Seeded read-only how-to pages at `/student/guides`, e.g. LinkedIn basics (R18, R39) | article |
| Highlight | The single accent slot, fill only, never text; text in that hue uses `highlight-text` (D32) | |
| Insights | A student's own top interests, abandoned careers and score trends, shown as My Journey's second tab (R15, R37.1) | self-insight |
| Intake prompt | The feed modal offering the intake, shown while the `intakePromptDue` flag on `GET /api/me` is true (R3.5, R31.1) |  |
| Intake | The optional form at `/student/intake`, offered after the 3rd reflection: interests from the taxonomy plus free-text questions (R7, R31) | interests form, onboarding survey |
| Join code | A counselor's unique 6–8 char code a student enters to link; shown and rotated on `/counselor/students` (R9.1, R26.1) | invite code |
| Link | A student-consented connection giving a counselor read access to their progress; revocable in My counselors, kept when the counselor is deactivated (R8.4, R26) |  |
| My Journey | The student's `/student/journey` page: Saved careers plus progress stats (R6) | dashboard |
| Pending deletion | A deactivated student's status inside the 30-day restore window (R21, R41.2) | soft-deleted |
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
| Swipe | A student's INTERESTED or NOT_FOR_ME answer on an explore card, given by drag, button or arrow key (R14.3, R36.3) | like, vote |
| Theme hint | The `ir-theme` `localStorage` value applied before first paint, then overwritten by the server (D42) | |
| Token check | `tokens.test.ts`: asserts AA pairs per preset and bans raw colors in source (N6.5) | |
| Unlock | The one-time, permanent switch at 10 swipes that opens the feed to a student (R14.5, R36.6) |  |
| Verdict | A reflection's required YES / MAYBE / NO answer to "Would I genuinely enjoy this?", styled by one shared verdict mapping (R6.6, R29.5) | rating |
| Who viewed my data | The Settings card listing counselor views of the student (R19.1) | access log |
| Wordmark | The "Iterative Reflection" text logo in `primary` atop each portal and the sign-in form | logo |
| Abandon | A student drops an opened career without reflecting; applies the abandon penalty and clears the feed card (R28.7) | skip |
| Access log | The student-facing view of audit rows about them: who viewed their data and when (R40.1) | who-viewed log |
| Admin activity log | Best-effort log of admin actions: theme changes and counselor create/deactivate/reactivate (R35.6) | audit log |
| Admin | The one role that manages counselors, reads pilot metrics and the logs, and sets the theme | operator (that's whoever runs the server) |
| Affinity | A student's per-tag score, the sum of its contributions; ranks the feed (R30) | interest score |
| Audit log | Rows recording every counselor read of a student's detail, allowed or denied (R32.6) | activity log |
| Bootstrap admin | The first admin, created once at startup from `ADMIN_EMAIL`/`ADMIN_PASSWORD` (R33.1) | |
| Cluster | A tag category grouping careers by field, e.g. "Skilled Trades (Trade School)" (D70) | |
| Consent preview | The counselor name shown for a code before the student confirms the link (R40.2) | |
| Content block | One typed item on a page: TEXT, VIDEO_EMBED, AUDIO_EMBED, IMAGE_URL or EXTERNAL_LINK (R27.2) | |
| Contribution | One affinity row per (student, tag, source) with a delta; replaced, never added to, on edit | |
| Counselor | A role with read-only access to the students who linked to them (R32) | |
| Deleted-student placeholder | What an audit row shows for a student after the purge: no id link, no name (R41.4) | |
| Exhausted | The feed state with no career left to serve: `{career: null, exhausted: true}` (R28.6) | |
| Exploration slot | The every-Nth feed pick made at random instead of by affinity (R28.4); not related to Explore | |
| Export | The JSON file of one student's data, for the student or a linked counselor (R40.3, R40.4) | |
| Nudge | The small ±affinity change one swipe applies to a career's tags (R36.3) | |
| Page | One screen of an experience, holding ordered content blocks | step |
| Pilot metrics | Admin counts: students, % with ≥3 reflections, % intake done, verdict split, excluding demo accounts (R33.5) | |
| Purge | The daily job that hard-deletes students past `purgeAt` (R41.4) | |
| Reflection | A student's 1–10 scale answers, optional open answers and verdict on one career; versioned on edit (R29) | review |
| Resurface | An abandoned career coming back once the unseen pool is empty (R28.8) | |
| Setting | One app-wide value stored by the `settings` module behind its own typed service (R35.4) | |
| Student | The self-signed-up role (13+) who works through the feed | user |
| Tag | A label from the taxonomy attached to careers and chosen as intake interests | |
| Taxonomy | The controlled set of tag categories and tags, approved by the project owner (R27.5) | |
| Temporary password | The admin-set password a new counselor must change on first sign-in (R25.10, R33.2) | |
| Theme preset | One of `grove`, `harbor`, `plum`, `slate`; the backend stores only its id (R35.9) | theme colors |
