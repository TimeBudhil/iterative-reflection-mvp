# Iterative Reflection Backend: Glossary

_Last updated: 2026-11-29_

## Terms

| Term | Meaning | Avoid |
|---|---|---|
| Abandon | A student drops an opened career without reflecting; applies the abandon penalty and clears the feed card (R4.7) | skip |
| Admin | The one role that manages counselors, reads pilot metrics and the logs, and sets the theme | operator (that's whoever runs the server) |
| Admin activity log | Best-effort log of admin actions: theme changes and counselor create/deactivate/reactivate (R11.6) | audit log |
| Affinity | A student's per-tag score, the sum of its contributions; ranks the feed (R6) | interest score |
| Audit log | Rows recording every counselor read of a student's detail, allowed or denied (R8.6) | activity log |
| Bootstrap admin | The first admin, created once at startup from `ADMIN_EMAIL`/`ADMIN_PASSWORD` (R9.1) | |
| Career | A catalog entry: title, 3–5 sentence summary, tags, 5–10 min duration and ordered pages (R3.1) | job |
| Cluster | A tag category grouping careers by field, e.g. "Skilled Trades (Trade School)" (D12) | |
| Content block | One typed item on a page: TEXT, VIDEO_EMBED, AUDIO_EMBED, IMAGE_URL or EXTERNAL_LINK (R3.2) | |
| Contribution | One affinity row per (student, tag, source) with a delta; replaced, never added to, on edit | |
| Counselor | A role with read-only access to the students who linked to them (R8) | |
| Demo account | A dev-only seeded account, password `demo`, left out of pilot metrics (R10.1) | test user |
| Exhausted | The feed state with no career left to serve: `{career: null, exhausted: true}` (R4.6) | |
| Experience | A career's ordered sequence of pages a student works through before reflecting | lesson |
| Exploration slot | The every-Nth feed pick made at random instead of by affinity (R4.4) | |
| Feed card | The one in-progress career the feed serves and stores per student until it's reflected on or abandoned (R4.1) | in-progress card |
| Intake | The optional form offered after the 3rd reflection: interests from the taxonomy plus free-text questions (R7) | onboarding survey |
| Intake prompt | The `intakePromptDue` flag on `GET /api/me` telling the frontend to offer the intake (R7.1) | |
| Join code | A counselor's unique 6–8 char code a student enters to link (R2.1) | invite code |
| Link | A student-consented connection giving a counselor read access; revocable, kept when the counselor is deactivated (R2) | |
| Page | One screen of an experience, holding ordered content blocks | step |
| Pilot metrics | Admin counts: students, % with ≥3 reflections, % intake done, verdict split, excluding demo accounts (R9.5) | |
| Reflection | A student's 1–10 scale answers, optional open answers and verdict on one career; versioned on edit (R5) | review |
| Resurface | An abandoned career coming back once the unseen pool is empty (R4.8) | |
| Setting | One app-wide value stored by the `settings` module behind its own typed service (R11.4) | |
| Student | The self-signed-up role (13+) who works through the feed | user |
| Tag | A label from the taxonomy attached to careers and chosen as intake interests | |
| Taxonomy | The controlled set of tag categories and tags, approved by the project owner (R3.5) | |
| Temporary password | The admin-set password a new counselor must change on first sign-in (R1.10, R9.2) | |
| Theme preset | One of `grove`, `harbor`, `plum`, `slate`; the backend stores only its id (R11.9) | theme colors |
| Verdict | The required YES / MAYBE / NO answer to "Would I genuinely enjoy this?" (R5.5) | rating |
