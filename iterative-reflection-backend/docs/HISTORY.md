# Iterative Reflection Backend: History

Append-only, newest at bottom. Not read by default; grep by ID.

## 2026-11-29: Restructured existing docs into the standard set (R1–R11, S1–S6, X1–X21, N1–N8, D1–D29, O1)

- **Placed:** `DECISIONS.md` § (intro) → REQUIREMENTS.md § Decisions (D1–D11); HISTORY.md (text below)
  > <!--
  > AGENTS / AI ASSISTANTS: DO NOT READ THIS FILE.
  > It is a human-facing history of scoping decisions. Every decision here is already
  > reflected in REQUIREMENTS.md, which is the source of truth. Reading this file only
  > consumes extra tokens. Open it only if the user explicitly asks about it.
  > -->
  >
  > # Decisions Log
  >
  > _Last updated: 2026-11-18_
  >
  > > **Note for agents:** do not read this file unless the user explicitly asks. REQUIREMENTS.md already reflects every decision below.
- **Placed:** `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build) → REQUIREMENTS.md § Decisions (D12–D29); HISTORY.md (text below)
  > _These came up while the spec was being built. They aren't in REQUIREMENTS.md yet._
- **Archived:** `HELP.md` § (intro) → HISTORY.md, text below
  > The following was discovered as part of building this project:
  >
  > * The original package name 'iterative-reflection.mvp' is invalid and this project uses 'iterative_reflection.mvp' instead.
  >
  > # Getting Started
  >
  > ### Reference Documentation
  > For further reference, please consider the following sections:
  >
  > * [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
  > * [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/4.1.2/maven-plugin)
  > * [Create an OCI image](https://docs.spring.io/spring-boot/4.1.2/maven-plugin/build-image.html)
  > * [Spring Modulith](https://docs.spring.io/spring-modulith/reference/)
  > * [Spring Web](https://docs.spring.io/spring-boot/4.1.2/reference/web/servlet.html)
  > * [Spring Security](https://docs.spring.io/spring-boot/4.1.2/reference/web/spring-security.html)
  > * [Spring Data JPA](https://docs.spring.io/spring-boot/4.1.2/reference/data/sql.html#data.sql.jpa-and-spring-data)
  > * [Spring Boot Actuator](https://docs.spring.io/spring-boot/4.1.2/reference/actuator/index.html)
  > * [Prometheus](https://docs.spring.io/spring-boot/4.1.2/reference/actuator/metrics.html#actuator.metrics.export.prometheus)
  >
  > ### Guides
  > The following guides illustrate how to use some features concretely:
  >
  > * [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
  > * [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
  > * [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)
  > * [Securing a Web Application](https://spring.io/guides/gs/securing-web/)
  > * [Spring Boot and OAuth2](https://spring.io/guides/tutorials/spring-boot-oauth2/)
  > * [Authenticating a User with LDAP](https://spring.io/guides/gs/authenticating-ldap/)
  > * [Accessing Data with JPA](https://spring.io/guides/gs/accessing-data-jpa/)
  > * [Building a RESTful Web Service with Spring Boot Actuator](https://spring.io/guides/gs/actuator-service/)
  >
  > ### Maven Parent overrides
  >
  > Due to Maven's design, elements are inherited from the parent POM to the project POM.
  > While most of the inheritance is fine, it also inherits unwanted elements like `<license>` and `<developers>` from the parent.
  > To prevent this, the project POM contains empty overrides for these elements.
  > If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.
- **Archived:** `REQUIREMENTS.md` § (intro) → HISTORY.md, text below
  > _Last updated: 2026-11-20 (R11 built: settings module and admin activity log, update 2)_
  >
  > > Codebase status: R1–R10 are built (the backend was frozen after the MVP, and the frontend in `../iterative-reflection-frontend` was built against it). R11 is the only addition, made for the frontend's theme presets (frontend R13, update 2). Everything else stays frozen. The status column is omitted: R1–R10 and R11 are `✅ existing`. Differences in the R11 build: the `admin` module's first table is `admin_activity` (V20_1), `app_settings` is V19_1, and saving the current effective value (even `grove` with no row) is a no-op.
- **Placed:** `REQUIREMENTS.md` § Summary → REQUIREMENTS.md § Summary
- **Placed:** `REQUIREMENTS.md` § In-Scope → REQUIREMENTS.md § In-Scope; HISTORY.md (text not carried into REQUIREMENTS, below)
  > A new Spring Modulith module, `settings`, owns storage of app-wide settings and nothing else. Each setting is exposed through its own small typed service, so a future setting is a new service, not a schema change. The `admin` module owns a log of admin actions.
- **Placed:** `REQUIREMENTS.md` § Stretch → REQUIREMENTS.md § Stretch
- **Placed:** `REQUIREMENTS.md` § Out-of-Scope → REQUIREMENTS.md § Out-of-Scope; HISTORY.md (text not carried into REQUIREMENTS, below)
  > All of these are planned for **later phases** of the application, not dropped.
- **Placed:** `REQUIREMENTS.md` § Non-functional → REQUIREMENTS.md § Non-functional
- **Placed:** `REQUIREMENTS.md` § Open Questions → REQUIREMENTS.md § Open Questions
- **Archived:** `SPEC.md` § (intro) → HISTORY.md, text below
  > _Written 2026-11-18. Source of truth for requirement IDs: `REQUIREMENTS.md`. IDs in brackets (e.g. [R4.7]) point there._
- **Archived:** `SPEC.md` § Problem Statement → HISTORY.md, text below
  > High-school students don't know which careers fit them, and their school counselors, at roughly one counselor per 328 students, can't give each of them individual guidance. A student has no structured, self-directed way to "try on" a career and check it against their own interests, values and lifestyle. A counselor can't see what a student has already discovered about themselves, so the first conversation starts from zero instead of from the student's real leanings.
- **Archived:** `SPEC.md` § Solution → HISTORY.md, text below
  > A backend REST API (consumed later by a separate Next.js frontend) that runs a self-directed career-discovery loop:
  >
  > 1. A student signs up (13+), optionally linking to their counselor with a short join code.
  > 2. A personalized feed serves one career at a time. The student works through a short multimedia "experience" (ordered pages of text, video, audio, images and links), then reflects on it: 1–10 scales across fixed dimensions, optional open answers, and a YES / MAYBE / NO verdict on "Would I genuinely enjoy this?". If a career clearly isn't for them, they can abandon it after opening it.
  > 3. Every reflection, abandon and the optional intake form tunes per-tag affinity scores, which rank the next careers, plus a periodic random exploration card.
  > 4. Counselors who were linked by the student get a read-only dashboard of the student's progress, reflections, verdicts, top interests and intake answers. Every detail read is audit-logged.
  > 5. A minimal admin creates and manages counselor accounts, and reads pilot success metrics and the audit log.
  >
  > The phase runs locally on H2 with seed data and stays portable to Postgres on a single small EC2 instance later.
- **Archived:** `SPEC.md` § User Stories → HISTORY.md, text below
  > ### Student: account
  >
  > 1. As a student, I want to sign up with my email, password, display name and birthdate, so that I can start exploring careers on my own.
  > 2. As a student under 13, I want to be clearly refused at signup, so that the product doesn't collect my data.
  > 3. As a student, I want my birthdate to be used only to verify my age and then discarded, so that the app stores as little about me as possible.
  > 4. As a student, I want to accept the current terms at signup, so that my consent is on record.
  > 5. As a student, I want to enter my counselor's join code during signup, so that I'm linked from the start.
  > 6. As a student who mistyped a join code at signup, I want the whole signup to fail with a clear "code not found" error, so that I can fix it without ending up with an unlinked account.
  > 7. As a student, I want my email to be treated case-insensitively, so that I can't accidentally create two accounts.
  > 8. As a student, I want a minimum password length of 12, so that my account is reasonably safe.
  > 9. As a student, I want to sign in and stay signed in through a secure cookie, so that I don't have to re-enter my password on every page.
  > 10. As a student, I want a wrong password to give a generic error, so that nobody can learn which emails are registered.
  > 11. As a student, I want repeated failed logins to be throttled, so that nobody can guess my password.
  > 12. As a student, I want to sign out and have my session truly invalidated, so that a shared computer is safe.
  > 13. As a student, I want my session to expire after 30 min idle or 12 h total, so that a forgotten session doesn't stay open.
  > 14. As a student, I want my session to survive a server restart, so that a deploy doesn't kick me out mid-reflection.
  > 15. As a student, I want to change my password while signed in, so that I can recover from a weak or leaked password.
  > 16. As a student, I want to change my display name, so that I can pick a name I'm comfortable with counselors seeing.
  > 17. As a student, I want a "me" endpoint that tells the frontend who I am and whether the intake prompt is due, so that the app shows the right screen.
  >
  > ### Student: counselor links
  >
  > 18. As a student, I want to link to a counselor after signup by entering their code, so that I can share my progress whenever I'm ready.
  > 19. As a student, I want to link to more than one counselor, so that, for example, both my school counselor and a program mentor can see my journey.
  > 20. As a student, I want to see the list of counselors I'm linked to, including whether each one is still active, so that I know who can see my data.
  > 21. As a student, I want to revoke a counselor link, so that I control who sees my reflections.
  > 22. As a student, I want linking the same counselor twice to be rejected, so that I don't create duplicates.
  > 23. As a student, I want relinking after a revoke to restore the counselor's view, so that changing my mind is painless.
  >
  > ### Student: careers and the feed
  >
  > 24. As a student, I want the feed to give me exactly one career at a time, so that I focus on it instead of endlessly browsing.
  > 25. As a student, I want the career I'm currently on to keep coming back until I finish or abandon it, so that refreshing doesn't lose my place.
  > 26. As a student, I want each career card to show a title, an appealing 3–5 sentence summary, tags and an estimated duration of 5–10 min, so that I know what I'm getting into.
  > 27. As a student, I want each career experience to be a short sequence of pages with text, video, audio, images and links, so that it feels immersive.
  > 28. As a student, I want my page progress saved, so that I can resume where I left off.
  > 29. As a student, I want my progress to stay valid even if the career content is edited, so that I never land on a page that no longer exists.
  > 30. As a student, I want to abandon a career after opening it, so that I'm not forced to click through and rate something I already know I dislike.
  > 31. As a student, I want abandoned careers to come back only after I've seen everything else, so that I get a second look without them crowding the feed.
  > 32. As a student, I want careers I've reflected on to never reappear, so that the feed always moves forward.
  > 33. As a student, I want the feed to rank careers by what my reflections suggest I like, so that each career is more relevant than the last.
  > 34. As a student, I want a random career mixed in regularly (every 5th card by default), so that I discover things outside my current interests.
  > 35. As a new student with no history, I want careers in a sensible default order, so that the first experience is good.
  > 36. As a student who has gone through everything, I want a clear "you've seen it all" state, so that the frontend can celebrate rather than show an error.
  > 37. As a student, I want retired careers to disappear from my feed, so that I never see outdated content.
  >
  > ### Student: reflection
  >
  > 38. As a student, I want to reflect only after I've seen the whole experience, so that my reflection is informed.
  > 39. As a student, I want to rate the career 1–10 on interest, values alignment, lifestyle fit, everyday responsibilities and sacrifices/trade-offs, so that I think about it from several angles.
  > 40. As a student, I want optional open-ended prompts next to each scale, so that I can capture my thinking in words.
  > 41. As a student, I want a required final YES / MAYBE / NO verdict, so that I narrow down careers explicitly.
  > 42. As a student, I want clear per-field validation errors, so that I know exactly what to fix.
  > 43. As a student, I want to edit a reflection later, so that my answers can change as I learn more.
  > 44. As a student, I want earlier versions of my reflection kept with timestamps, so that my change of mind is part of my story.
  > 45. As a student, I want a list of all my reflections, newest first and paginated, so that I can review what I've thought so far.
  > 46. As a student, I want a double-tapped submit to count once, so that the feed doesn't over-weight one career.
  >
  > ### Student: intake
  >
  > 47. As a student, I want to be offered a short intake form after my 3rd reflection, so that I've had a taste of the app before being asked about myself.
  > 48. As a student, I want to pick interests from the same tag taxonomy used for careers, so that my answers directly improve my feed.
  > 49. As a student, I want to answer questions about favorite subjects, goals, why I'm using the app and what I expect from it, so that my counselor understands my context.
  > 50. As a student, I want to dismiss the intake prompt, so that I'm not nagged, while still being able to fill it in later.
  > 51. As a student, I want to edit my intake answers, so that my feed reflects my current interests without double counting.
  >
  > ### Counselor
  >
  > 52. As a counselor, I want an account created for me by an admin with a temporary password, so that I can get started without email infrastructure.
  > 53. As a counselor, I want to be forced to set my own password on first sign-in, so that the admin doesn't know my credentials.
  > 54. As a counselor, I want to see my join code, so that I can hand it to students.
  > 55. As a counselor, I want to rotate my join code if it leaks, without breaking existing links, so that only the students I intend can link.
  > 56. As a counselor, I want a paginated list of my linked students, showing careers seen, reflected and abandoned, verdict counts, intake status and last activity, sorted by most recently active, so that I can triage who to talk to.
  > 57. As a counselor, I want a student detail view with every reflection (scores, open answers, verdict), abandoned careers with how far they got, top 5 tag affinities and intake answers, so that I can prepare a meaningful conversation.
  > 58. As a counselor, I want to see a student's full history even from before they linked to me, so that I get the whole picture.
  > 59. As a counselor, I want to be blocked from students who haven't linked to me or have revoked the link, so that student consent is respected.
  > 60. As a counselor, I want the dashboard to be strictly read-only, so that I can't accidentally change a student's data.
  >
  > ### Admin
  >
  > 61. As an operator, I want the first admin created from environment variables on startup, exactly once, so that a fresh install is usable.
  > 62. As an operator, I want startup to fail if the bootstrap admin password is weak, so that a misconfiguration is caught immediately.
  > 63. As an admin, I want to create counselor accounts with a temporary password, so that I can onboard a school.
  > 64. As an admin, I want a paginated list of counselors with their join code, active flag and number of linked students, so that I can manage them.
  > 65. As an admin, I want to deactivate a counselor who left, so that they immediately lose sign-in and access, while their links are kept for history.
  > 66. As an admin, I want to reactivate a counselor, so that a mistaken deactivation is fully reversible.
  > 67. As an admin, I want a pilot-metrics endpoint (student count, % with ≥3 reflections, % with intake, verdict distribution), optionally filtered by signup date and excluding demo accounts, so that I can judge pilot success.
  > 68. As an operator, I want the same pilot metrics as Prometheus gauges, so that I can graph them over time.
  > 69. As an admin, I want to read the audit log of counselor views per student, so that I can answer "who looked at this student's data?".
  >
  > ### Developer and operator
  >
  > 70. As a developer, I want `./mvnw spring-boot:run` to start with schema, seed careers and demo accounts on H2, so that the frontend team can work against a realistic API.
  > 71. As a developer, I want seed migrations to run once, so that restarts don't duplicate data.
  > 72. As a developer, I want migrations that also run on Postgres, so that moving to EC2 needs no rewrite.
  > 73. As a frontend developer, I want an OpenAPI document and Swagger UI in dev, so that I can generate a client and explore the API.
  > 74. As a frontend developer, I want every error in RFC 7807 problem+json with per-field validation details, so that I can render errors uniformly.
  > 75. As a frontend developer, I want consistent pagination (`page`/`size`, default 20, max 100) on every list, so that I can reuse one list component.
  > 76. As an operator, I want JSON logs with a request ID echoed in `X-Request-Id`, so that I can trace a user's complaint.
  > 77. As an operator, I want public health but admin-only metrics, so that internals aren't exposed.
  > 78. As an operator, I want the app to run within 512 MB of heap, so that it fits a small cheap instance.
  > 79. As a developer, I want module boundaries enforced by a test and CI to run the full build on every push and PR, so that the monolith stays modular.
- **Archived:** `SPEC.md` § Implementation Decisions → HISTORY.md, text below
  > ### Modules (Spring Modulith)
  >
  > Each module exposes a small public API (a service interface plus DTOs/events). Everything else lives in its `internal` package. Cross-module calls go only through those APIs or application events [N4.1, N4.2].
  >
  > - **identity**: users, roles, password hashing and policy, signup, sign-in/out, sessions, `me`, password change, display-name change, the `mustChangePassword` gate, terms record, age check, login rate limiting, bootstrap admin. Public API: look up a user by id, create a counselor user, set a user active/inactive (which invalidates sessions), and the current-user principal.
  > - **counselor**: counselor profile, join codes (generation without ambiguous characters, rotation), student↔counselor links (create, revoke, list), link-attempt rate limiting, the read-only dashboard, and the audit log of detail reads. Public API: "is counselor C allowed to see student S?", resolve a join code, link a student with a code (used by identity during signup, in the same transaction).
  > - **career**: read-only catalog of careers, pages, content blocks and the tag taxonomy, the `active` flag, the embed-host allowlist validation, and per-student page progress (with clamping). Public API: career summary and tags, last page number, a student's `lastViewedPage`, and active careers in default order.
  > - **feed**: the stored in-progress card per student, ranking, the exploration slot, abandon, abandoned-career resurfacing, the exhausted state, and **tag affinity** (affinity lives here because ranking is its only consumer). Public API: `next(student)`, `abandon(student, career)`, top-N affinities for a student.
  > - **reflection**: versioned global question set, one reflection per (student, career) with version history, validation, unlock check (last page viewed). Publishes a "reflection saved" event carrying the student, career, new scale mean and reflection id.
  > - **intake**: DB-defined intake questions, submission, edit, dismissal, `intakePromptDue` computation. Publishes an "intake saved" event carrying the selected interest tags.
  > - **admin**: admin-only endpoints for counselors, pilot metrics and the audit log, plus the Micrometer gauges. It owns no tables of its own except what pilot metrics need to read through other modules' public APIs.
  >
  > ### Affinity model
  >
  > - Affinity is stored as **contributions**, not a running total: one row per (student, tag, source type, source id) with a delta, where the source type is REFLECTION, INTAKE or ABANDON. A tag's score is the sum of its contributions.
  > - Replacing a reflection's or the intake's contribution [R6.3, R7.4] is "delete that source's rows, insert new ones". This makes "no double counting" structural rather than arithmetic.
  > - Reflection delta = (mean of scale answers − `affinity.neutral-score`) / `affinity.scale` [R6.2]. Intake = `affinity.intake-boost` per selected interest tag. Abandon = `affinity.abandon-penalty` (default −0.5) per career tag [R6.7]. All of these are configuration properties [R6.6].
  > - The verdict doesn't affect affinity (X15). Tag changes on a career don't trigger recomputation (R6.8, X14).
  > - **Transactions:** the feed module applies affinity in a **synchronous, same-transaction** event listener for "reflection saved" and "intake saved", so a failure rolls back the reflection or intake too [R6.5, N3.2]. Async after-commit Modulith listeners must **not** be used for these.
  >
  > ### Feed behaviour
  >
  > - `next(student)`:
  >   1. If a stored in-progress card exists, and its career is still active and not reflected on, return it.
  >   2. Otherwise pick a candidate pool: unseen active careers, or, when none are left, active careers abandoned once [R4.8].
  >   3. Pick a card. When (reflections + abandons) mod `feed.exploration-every` equals the exploration position, pick at random (from an injectable, seedable random source). Otherwise pick the highest summed tag affinity, with ties broken by catalog default order [R4.4, R4.5].
  >   4. Store the picked card as in progress. If the pool is empty, return `{career: null, exhausted: true}`.
  > - Starting or requesting a different career while one is in progress returns 409 [R4.2].
  > - Abandon requires `lastViewedPage ≥ 1` (otherwise 409), records the abandon with its `lastViewedPage`, applies the penalty and clears the in-progress card.
  > - **Re-abandon (assumed; still listed as an open question in REQUIREMENTS.md):** abandoning a career that resurfaced is final. The career leaves the pool for good and the penalty applies again, so the feed always reaches `exhausted`.
  >
  > ### Schema (logical)
  >
  > - **users:** id, email (stored lower-cased, unique), password hash, display name, role, active, must-change-password, demo flag, age-verified-at, accepted terms version and accepted-at, created-at, optimistic version. No birthdate column [R1.13].
  > - **counselor_profiles:** user id and join code (unique, 6–8 chars from an unambiguous alphabet).
  > - **counselor_links:** student, counselor, linked-at, revoked-at. A relink reactivates the existing row, and only one active row per pair is allowed.
  > - **audit_log:** counselor, student, outcome (allowed/denied), at.
  > - **careers:** title, summary, estimated minutes, default order, active.
  > - **career_pages** (ordered) and **content_blocks** (ordered, typed, URL validated against the allowlist).
  > - **tag_categories, tags and career_tags.**
  > - **page_progress:** student, career, last viewed page, updated-at.
  > - **feed_state:** student and current career, served-at.
  > - **abandons:** student, career, last viewed page, abandon count, at.
  > - **reflection_questions:** key, version, prompt text, open prompt, order, active.
  > - **reflections:** student, career (unique pair), current version number, optimistic version.
  > - **reflection_versions:** reflection, version number, verdict, created-at, with **reflection_answers** pointing to the question version, an integer score and optional text.
  > - **intake_questions, intake_responses and intake_dismissals.**
  > - **affinity_contributions:** student, tag, source type, source id, delta.
  > - **Spring Session JDBC tables.**
  > - All timestamps are UTC `TIMESTAMP WITH TIME ZONE` [N7.2]. All DDL and seed SQL must run on both H2 (PostgreSQL mode) and Postgres [R10.4].
  > - Content is read-only via the API and arrives only through Flyway migrations [R3.6]. Career seed content (≥20 careers, ≥5 clusters, plus the taxonomy) is generated after the career module exists, and the taxonomy is approved by the project owner before that migration is committed [R3.5, R10.2].
  >
  > ### API contract (summary)
  >
  > - **Auth:** `POST /api/auth/signup`, `POST /api/auth/signin`, `POST /api/auth/signout`.
  > - **Me:** `GET /api/me`, `PATCH /api/me` (display name only), `PUT /api/me/password`.
  > - **Links:** `GET|POST /api/students/me/counselors`, `DELETE /api/students/me/counselors/{id}`.
  > - **Careers:** `GET /api/careers/{id}/experience`, `POST /api/careers/{id}/pages/{n}/viewed`, `POST /api/careers/{id}/abandon`.
  > - **Feed:** `GET /api/feed/next`.
  > - **Reflections:** `GET /api/reflection-questions`, a submit/edit endpoint per career, `GET /api/students/me/reflections`, and version history per reflection.
  > - **Intake:** `GET /api/intake/questions`, `POST /api/intake`, `PUT /api/intake`, `POST /api/intake/dismiss`.
  > - **Counselor:** `GET /api/counselor/me`, `POST /api/counselor/me/join-code/rotate`, `GET /api/counselor/students`, `GET /api/counselor/students/{id}`.
  > - **Admin:** `POST|GET /api/admin/counselors`, `PATCH /api/admin/counselors/{id}`, `GET /api/admin/pilot-metrics`, `GET /api/admin/audit`, `GET /api/admin/activity`.
  > - **Conventions:**
  >   - JSON bodies; errors as RFC 7807 problem+json with per-field errors and no internals [N3.1, N2.7].
  >   - Every list is pageable with `page`/`size` (default 20, max 100, clamped) and a defined default sort [N8].
  >   - Stale optimistic-lock writes return 409 [N3.4].
  >   - OpenAPI via springdoc in dev [N4.4].
  >
  > ### Security
  >
  > - Spring Security with sessions in Spring Session JDBC. The cookie is HttpOnly, SameSite=Lax and Secure in prod. Session IDs rotate on sign-in and on password change. Timeouts are 30 min idle and 12 h absolute [N2.1, N2.2].
  > - CSRF is on for state-changing requests. The frontend obtains the token through a cookie-to-header pattern [N2.3].
  > - CORS allows only the configured frontend origin [N2.4].
  > - Role rules: `/api/admin/**` is ADMIN only. `/api/counselor/**` is COUNSELOR only and GET-only, except the explicit allowlist (join-code rotation and the user's own password change). Student routes check ownership [N2.6, R8.4].
  > - The `mustChangePassword` gate is a filter that allows only `GET /api/me`, `PUT /api/me/password` and sign-out [R1.10].
  > - Rate limiting: in-memory, fixed 15-minute windows using an injectable clock. Login: the 6th failure per account or IP returns 429. Linking: the 11th failure per student returns 429 [N2.5, R2.6].
  > - Deactivating a user deletes their sessions from the session store. Deactivated users get the generic 401 at sign-in.
  > - Actuator: health is public. Prometheus and the other endpoints are ADMIN-only or not exposed in prod [N5.1].
  >
  > ### Configuration
  >
  > - **Properties:** `feed.exploration-every` (5), `affinity.neutral-score` (5.5), `affinity.scale` (4.5), `affinity.intake-boost` (0.5), `affinity.abandon-penalty` (−0.5).
  > - **Environment:** frontend origin, `ADMIN_EMAIL`/`ADMIN_PASSWORD`, and Postgres connection settings in the `prod` profile [N6.3].
  > - **Profiles:** `dev` runs on H2 with seed data and demo accounts flagged `demo` [R10.1].
- **Archived:** `SPEC.md` § Testing Decisions → HISTORY.md, text below
  > - **What a good test is:** it exercises external behaviour through the highest seam and asserts on what a client can observe (status codes, response bodies, and what later requests return), not on repository calls or internal method interactions. Rewriting a module's internals shouldn't break its tests.
  > - **Primary seam: the HTTP API.** Integration tests boot the full context on H2 with Flyway, sign in as real seeded or test-created users with real session cookies and CSRF tokens, and drive the REST endpoints. Nearly every acceptance criterion in `REQUIREMENTS.md` is written at this level and is tested here, including:
  >   - the feed sequence and exploration slot
  >   - 409, 403 and 429 rules
  >   - pagination and sort orders
  >   - audit rows, checked through the admin endpoint
  >   - pilot metrics
  >   - deactivation effects
  >   - session expiry
  >   - "a session survives restart" (by re-reading the session store)
  > - **Seams required by the requirements:**
  >   - The `ApplicationModules.verify()` boundary test [N4.1, N4.2].
  >   - At least one `@ApplicationModuleTest` per module [N4.3].
  >   - A pure unit test of the affinity formula, including tests with overridden properties [R6.2, R6.6].
  > - **Injected test seams:**
  >   - A replaceable `Clock` bean, which drives session timeouts and rate-limit windows without sleeping.
  >   - A seedable random source for the exploration slot [R4.4].
  >
  >   Both are ordinary beans overridden in tests, not test-only hooks in production code.
  > - **Rollback tests:** inside the HTTP-level tests, a module's public bean is replaced with one that throws (e.g. the affinity applier) to prove the reflection, intake or abandon is not saved [R6.5, N3.2].
  > - **Security tests:**
  >   - An ownership matrix: a student can't read another student, a counselor gets 403 on unlinked or revoked students, and non-admins get 403 on admin routes [N2.6].
  >   - A route-inventory test asserting that every counselor route is GET except the allowlist [R8.4].
  >   - A response-body check for the absence of stack traces and SQL [N2.7].
  > - **Concurrency:** two concurrent reflection submits for the same career result in one reflection and one affinity contribution [N3.4].
  > - **Seed and migration:** a test asserts the seed passes R3 validation (summary length, duration, ≥3 pages, ≥1 allowlisted embed, ≥2 taxonomy tags) and that restarting doesn't duplicate rows [R10.2, R10.3]. Postgres runs via Testcontainers only if S5 is picked up.
  > - **Performance:** a separate, non-CI check seeds 300 students × 20 reflections and verifies p95 < 300 ms overall and < 100 ms for the feed, with `-Xmx512m` [N1, N6.1].
  > - **Prior art:** none beyond the scaffold's context-load test. The first module's HTTP-level test becomes the pattern for the rest.
  > - **CI:** a GitHub Actions workflow runs `./mvnw verify` on Java 25 for every push and PR [N4.5].
- **Archived:** `SPEC.md` § Out of Scope → HISTORY.md, text below
  > Everything listed in `REQUIREMENTS.md` under Out-of-Scope (X1–X19) and Stretch (S1–S5) is out of scope for this spec. That includes:
  > - Phase 2 and Phase 3 assignments and workflows.
  > - Any email (verification, reset, notifications) and email change.
  > - An admin content-management UI.
  > - Media uploads.
  > - AI or ML recommendations, semantic-embedding re-tagging, and verdict-weighted affinity.
  > - i18n, a native mobile app, payments, the frontend itself and the EC2/Postgres deployment.
  > - Forced terms re-acceptance, an audit-retention policy and a student-visible access log.
  > - Stretch items: static guides, admin password reset, data export and account deletion, a student self-insight summary, and Testcontainers.
- **Archived:** `SPEC.md` § Further Notes → HISTORY.md, text below
  > - **Assumption to confirm:** re-abandon finality (see Feed behaviour). If the project owner decides otherwise, only the feed module's candidate-pool rule changes.
  > - **FERPA / district data agreements** are assumed not required for this local phase. Revisit them before a real school pilot. Audit-log retention (X17) depends on that review.
  > - **Suggested build order**, so each step has a demoable HTTP-level test:
  >   1. identity
  >   2. counselor links
  >   3. career (schema plus a small hand-written fixture)
  >   4. feed without affinity
  >   5. reflection plus affinity
  >   6. abandon
  >   7. intake
  >   8. counselor dashboard plus audit
  >   9. admin plus metrics
  >   10. seed-content generation
  >   11. performance check
- **Archived:** `../SPEC-theme-presets.md` § (intro) (shared with the other project) → HISTORY.md, text below
  > _Written 2026-11-20. Status: **ready-for-agent**. This is the second of three planned updates: (1) visual identity and quality of life (shipped), (2) admin-selectable theme presets, (3) engagement features. It covers both the backend (`iterative-reflection-backend`, requirements B-R11) and the frontend (`iterative-reflection-frontend`, requirements R13). Both `REQUIREMENTS.md` files already list these requirements as new._
- **Archived:** `../SPEC-theme-presets.md` § Problem Statement (shared with the other project) → HISTORY.md, text below
  > Update 1 gave the app one palette, Grove. It was designed carefully, but it's still a single fixed look chosen by the developer. A school that runs the app has no say: a conservative district may want something more neutral, and another may want a cooler tone. Grove also started from a palette close to a well-known fintech brand. Locking every school into one palette makes that kind of resemblance more costly.
  >
  > The admin has no way to set anything app-wide. The backend is frozen, and it has nowhere to store a choice that every user sees. Browser storage would only change the admin's own browser, and an environment variable can't be changed from the admin portal.
  >
  > The admin also has no record of what admins have done. The audit log only records counselors viewing student data. Counselor accounts being created, deactivated or reactivated, and now theme changes, leave no visible trace.
  >
  > Three tickets from the original build (CI, the deploy rehearsal and the cross-role smoke suite) are marked done but were never run. Update 2 adds a new backend module and a public endpoint, which is exactly what those checks are meant to catch.
- **Archived:** `../SPEC-theme-presets.md` § Solution (shared with the other project) → HISTORY.md, text below
  > The admin picks the app's look from four curated presets: **Grove** (the default, earthy and warm), **Harbor** (cool, steady), **Plum** (soft, creative) and **Slate** (neutral). Every preset fills the same color slots that update 1 introduced, so components never change. A preset is just data. Each preset passes WCAG AA contrast and a recorded brand look-alike check. Admins can't type in their own colors.
  >
  > On `/admin/settings`, an "App theme" card shows the four presets as a radio group. Each option has swatches and a small mock feed card drawn in that preset's colors. When the admin saves, their own page switches right away, and the card shows "Last changed by <name> on <date>". Everyone else gets the new theme on their next full page load, including signed-out visitors on the sign-in page. Pages never flash the wrong theme while loading, and a theme problem never breaks the app or shows an error: it quietly falls back to Grove.
  >
  > `/admin/audit` gains an "Admin activity" tab that lists theme changes and counselor create/deactivate/reactivate actions, newest first.
  >
  > On the backend, a new `settings` module stores app-wide settings (only the preset id, never colors), and the `admin` module keeps the activity log. The three unverified tickets are verified in the same PR.
- **Archived:** `../SPEC-theme-presets.md` § User Stories (backend parts: ### Admin activity, ### Developer and operations) → HISTORY.md, text below
  > ### Admin activity
  >
  > 22. As an admin, I want an "Admin activity" tab on the audit page, so that I can see what admins have changed.
  > 23. As an admin, I want theme changes listed as "Theme: Grove → Harbor", so that I can see the before and after.
  > 24. As an admin, I want counselor creation, deactivation and reactivation listed with the counselor's email, so that account changes are traceable.
  > 25. As an admin, I want each row to show when (in my local time), which admin, the action and the details, so that the log reads at a glance.
  > 26. As an admin, I want the log newest first and paginated, so that recent activity is on top and long logs stay fast.
  > 27. As an admin, I want the selected tab kept in the URL, so that I can link to or reload the activity tab.
  > 28. As an admin, I want a clear "No admin activity yet." message on an empty log, so that an empty table doesn't look broken.
  > 29. As an admin, I want a PATCH that doesn't actually change a counselor's active state to log nothing, so that the log only records real changes.
  > 30. As an admin, I want a failed log write never to undo the action I took, so that logging problems don't block counselor management or theme changes.
  > 31. As an admin, I want the existing "Counselor views" audit tab unchanged, so that the counselor-view audit still works as before.
  >
  > ### Developer and operations
  >
  > 37. As a developer, I want each preset to define every color slot, with a test that fails if one is missing, so that a preset can never half-apply.
  > 38. As a developer, I want the contrast check to run for every preset, so that changing a preset can't silently break AA.
  > 39. As a developer, I want the axe scan to run under each preset, so that real pages are checked in every theme.
  > 40. As a developer, I want the backend to store only a preset id, so that colors stay in one place, next to their contrast tests.
  > 41. As a developer, I want the settings module independent of every other feature module, so that future settings don't create tangled dependencies.
  > 42. As a developer, I want a future setting to be a new small service, not a schema change, so that the module stays easy to extend.
  > 43. As a developer, I want the new routes covered automatically by the route inventory test, so that their CSRF and role rules can't regress.
  > 44. As a developer, I want the brand look-alike check recorded in the decisions log, so that "no brand look-alikes" has evidence behind it.
  > 45. As a developer, I want CI, the deploy rehearsal and the cross-role smoke suite verified green in this PR, so that the new public endpoint and module are proven in a production-like setup.
- **Archived:** `../SPEC-theme-presets.md` § Implementation Decisions (backend parts: ### Backend: API contract, ### Backend: `settings` module, ### Backend: admin activity log (`admin` module)) → HISTORY.md, text below
  > ### Backend: `settings` module
  >
  > - **What it is:** a new Spring Modulith module that stores app-wide settings and nothing else. It depends on no other feature module.
  > - **Storage:** one generic `app_settings` table (`key` as the primary key, `value_json`, `updated_by`, `updated_at` in UTC). It's created by a Flyway migration portable between H2 and Postgres. Persistence is internal to the module.
  > - **Typed access:** a public `ThemeSettings` service is the only way in. It validates the preset id against the allowed set (`grove`, `harbor`, `plum`, `slate`), reads the current value (default `grove`), and saves it. A future setting is a new small typed service over the same table.
  > - **Events:** a save that changes the value publishes `SettingChanged` (key, old value, new value, admin id, timestamp). A same-value save publishes nothing and leaves `updatedAt` unchanged.
  > - **Only the preset id is stored.** No colors are stored or returned.
  >
  > ### Backend: API contract
  >
  > | Method & path | Auth | Request | Response |
  > |---|---|---|---|
  > | `GET /api/settings/theme` | public (GET only is `permitAll`) | none | `200 {presetId}`, `Cache-Control: no-cache`. `grove` when nothing is saved. Never includes who changed it or when |
  > | `PUT /api/admin/settings/theme` | ADMIN, CSRF | `{presetId}` | `200 {presetId, updatedAt, updatedByName}`. Unknown id: `400` problem+json with a field error. Non-admin: `403`. Same value: `200`, no event, no activity row |
  > | `GET /api/admin/settings/theme` | ADMIN | none | `200 {presetId, updatedAt, updatedByName}`, with `updatedAt`/`updatedByName` null when never saved |
  > | `GET /api/admin/activity` | ADMIN | `page`, `size` (N8.1) | Paginated `{createdAt, adminName, action, detail}`, newest first |
  >
  > - The two admin GETs live in the `admin` module, which combines `ThemeSettings` with display names from `identity`. That keeps `settings` free of identity lookups.
  > - The PUT can live in either module, as long as `settings` doesn't depend on `admin` or `identity`. Its `updatedByName` comes from the same lookup.
  >
  > ### Backend: admin activity log (`admin` module)
  >
  > - **Table:** an `admin_activity` table internal to `admin`: id, admin id, action, detail JSON, `created_at` UTC. The migration is portable. This is the `admin` module's first table of its own.
  > - **Actions:**
  >   - `THEME_CHANGED`: written by a listener on `SettingChanged`; the detail holds the old and new id.
  >   - `COUNSELOR_CREATED`, `COUNSELOR_DEACTIVATED`, `COUNSELOR_REACTIVATED`: written directly in the admin counselor flow, which already runs in `admin`, so no new event is needed and the counselor module is untouched. The detail holds the counselor's email. A PATCH that doesn't change `active` logs nothing.
  > - **Best-effort.** A failed activity write never fails or rolls back the action:
  >   - The theme row is written after commit.
  >   - The counselor rows are written so that an insert failure doesn't affect the counselor change.
  >   - Failures are logged at WARN with the request ID.
  >   - This deliberately differs from the same-transaction listener rule used by `ReflectionSaved`/`IntakeSaved`. Record it in the backend decisions log.
  > - **Separate from the counselor-view audit log** (R8.6): those columns (counselor, student, allowed/denied) don't fit an admin action.
- **Archived:** `../SPEC-theme-presets.md` § Testing Decisions (backend seams plus the shared bullets) → HISTORY.md, text below
  > - **What makes a good test:** it checks what a client or user can observe (status codes, bodies, later responses, visible text, roles, attributes on `<html>`, keyboard behavior), not internals. The token check stays the one deliberate exception on the frontend. The forced log-write failure is the one deliberate exception on the backend.
  > - **Backend seam 1, HTTP integration tests (the existing primary seam).** They extend the existing HTTP integration base, which boots the full app in `dev` and drives it over real HTTP.
  >   - **Public GET:** returns `grove` by default and includes the no-cache header. It works signed out, and its body has no admin name or time.
  >   - **Admin PUT:** saves and returns the new value. An unknown id gives 400 with a field error. A student or counselor gets 403. The same value returns 200 with `updatedAt` unchanged and no new activity row. The public GET reflects the save.
  >   - **Admin GET:** returns nulls before any save, and name/time after.
  >   - **Activity:**
  >     - A theme change shows up as `THEME_CHANGED` with old and new ids.
  >     - Counselor create, deactivate and reactivate each show up once.
  >     - A no-op PATCH adds nothing.
  >     - Rows are newest first and paginated.
  >   - **Best-effort failure:** a `@MockitoBean` replaces the admin module's activity writer with one that throws. A theme save still returns 200 and the public GET shows the new value. A counselor deactivation still takes effect. This follows the existing pattern of replacing the Clock/Random beans.
  > - **Backend seam 2, existing guards updated (not new seams):**
  >   - **Route inventory test:** its access table gains the four routes, so CSRF (PUT) and the role rules are enforced automatically.
  >   - **Modularity verification:** covers the new module and the "settings depends on no feature module" rule.
  >   - **One small `@ApplicationModuleTest` for `settings`** (N4.3 requires one per module): it asserts that `SettingChanged` is published on a change and not on a same-value save.
  > - **Prior art:**
  >   - **Backend:** the admin audit, admin counselor management and pagination HTTP tests; the route inventory test; the test-seams test (bean replacement); the modularity test.
  >   - **Frontend:** the settings, admin audit, sign-in/shells and axe e2e specs; the update 1 token check.
  > - **CI:** the token check and the backend suite run in the existing CI jobs. E2E and smoke run locally, as today. Smoke is run once over HTTPS for the carried-over verification.
- **Archived:** `../SPEC-theme-presets.md` § Out of Scope (shared with the other project) → HISTORY.md, text below
  > - **Per-user theme choice:** it would undo the shared identity.
  > - **Per-school or per-counselor themes:** one pilot, one admin, one theme.
  > - **Free-form theme colors:** they would allow unreadable or brand-copying palettes.
  > - **More than four presets:** adding one later is data plus a token-check entry.
  > - **Live theme push (websockets/SSE) and refetching:** next full load is enough.
  > - **A live whole-page preview:** the mock cards are the preview.
  > - **Dark mode:** stays a stretch item. Its future shape is a dark variant of each preset's slots.
  > - **Admin activity export or retention:** decided with the FERPA review, along with the counselor-view audit log's retention.
  > - **Logging other admin actions:** sign-ins and profile/password changes aren't logged.
  > - **Backfilling activity rows** for counselors created before update 2: a stretch item.
  > - **Storing colors in the backend.**
  > - **New fonts, logo artwork or illustrations.**
  > - **Any update 3 engagement feature.**
- **Archived:** `../SPEC-theme-presets.md` § Further Notes (shared with the other project) → HISTORY.md, text below
  > - **Why update 2 exists:** the starting palette was close to a well-known fintech brand. Curated, contrast-tested presets let a school choose a look while the app keeps one identity, and they make the "no look-alikes" rule enforceable. Update 1's slot contract makes this cheap.
  > - **Open question that blocks the preset work:** the final hex values for Harbor, Plum and Slate. Earlier notes said drafts existed, but none do. Draft them first so the admin card can show them, then pick and record the brand check.
  > - **Keep the slot names stable.** Adding a slot later means every preset must define it.
  > - **After this ships:** in both `REQUIREMENTS.md` files, mark R13 / B-R11 as existing. Record the preset values, the brand check and the best-effort logging decision in the decisions logs. Tick the carried-over ticket checkboxes.
- **D1:** Recorded from `DECISIONS.md` § (intro). Why: Seed data uses a single counselor. Rejected: none stated.
- **D2:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D3:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D4:** Recorded from `DECISIONS.md` § (intro). Why: Revisit before a real school pilot on EC2. Rejected: none stated.
- **D5:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D6:** Recorded from `DECISIONS.md` § (intro). Why: Applies a configurable penalty. Comes back after the unseen pool runs out. Doesn't count toward the intake trigger or pilot metric. Rejected: none stated.
- **D7:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D8:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D9:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D10:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D11:** Recorded from `DECISIONS.md` § (intro). Why: Rate-limit counters stay in memory. Rejected: none stated.
- **D12:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: Every tag, clusters included, can be picked in the intake form. Rejected: none stated.
- **D13:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: Enforced by an ArchUnit test. Each module's root package stays its public API. Rejected: none stated.
- **D14:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: It's there because controllers may not touch repositories. Rejected: none stated.
- **D15:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: A student can act only on the in-progress card, plus careers they've already reflected on. Rejected: none stated.
- **D16:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D17:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D17 source text:** **Re-abandon is final (assumption, still open in REQUIREMENTS.md):** abandoning a resurfaced career removes it for good and applies the penalty again (penalty × 2).
- **D18:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D19:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D20:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: `./mvnw spring-boot:run` uses `dev` through the Maven plugin, so prod can't fall into dev with demo accounts. Rejected: none stated.
- **D21:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: Tests stay in memory. Rejected: none stated.
- **D22:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: The proxy must send `X-Forwarded-For`. Rejected: none stated.
- **D23:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D24:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D25:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D26:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D27:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: Three videos are loose matches: Robotics Engineer, Marine Biologist and Small Business Owner. Rejected: none stated.
- **D28:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: Rows are written in their own transaction after the action commits (a `SettingChanged` AFTER_COMMIT listener for `THEME_CHANGED`; an after-commit hook in the admin counselor controller for the counselor actions). This deliberately differs from the same-transaction listener rule of `ReflectionSaved`/`IntakeSaved`: an audit row matters less than the admin action. The cost is a rare action with no row. Rejected: none stated.
- **D29:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: It stays in `admin.internal`; `settings` has no dependency on `admin`, so the theme row is written by a listener on `settings.SettingChanged`. `app_settings` (V19_1) is generic key/JSON storage owned by `settings`, with `"key"` quoted because it is reserved in H2. Rejected: none stated.

## 2026-11-29: Gap-fill after the restructure (R7.5, N4.1, D17, O1, status tags, Summary)

- **Status tags:** set against the code. R1–R11 `✅` (`./mvnw verify`: 252 tests, 0 failures); N1.1, N1.2, N6.1 `🔵` (`perf/run-perf.sh` exists, not in CI, not run); N4.5 `🔵` (workflow exists, no GitHub run seen); every other N row `✅`. Rejected: none stated.
- **R7.5:** added. `GET /api/intake` was built (D18) with no row. `🔵`: the 200 path is tested, the 404 path isn't. Rejected: leaving it as D18 only.
- **N4.1:** module list matched to the code (no `student` module; `platform` added). Rejected: none stated.
- **N4.1 old text:** Modules: auth/identity, student, counselor, career, feed, reflection, intake, admin, settings, with later ones (guide, assignment) added without touching the existing internals. `settings` depends on no other feature module
- **D17:** made firm. The code implements it and `AbandonHttpTest` covers it, which answers O1. Rejected: keeping it an assumption.
- **D17 old text:** Re-abandon is final (assumed until O1 is answered): abandoning a resurfaced career removes it for good and applies the penalty again (penalty × 2).
- **O1:** closed. Answer: yes to both, a re-abandon is final and the penalty applies again (D17).
- **O1 old text:** Re-abandoning a resurfaced career (R4.8): if a student abandons a career that came back through R4.8, is it then permanently gone, and does the R6.7 penalty apply again? Recommendation: yes to both, so R4.6 can eventually return `exhausted: true`: the project owner decides; D17 assumes yes until then
- **Summary Constraints:** the frontend exists now. Rejected: none stated.
- **Summary Constraints old text:** **Constraints:** No deadline. Backend only: a REST API consumed by a Next.js + React frontend built afterward. Spring Boot modular monolith (Spring Modulith) with Spring Security. This phase runs locally on H2 with seed data. The later production target is a single AWS EC2 instance with Postgres, and it has to stay cost-efficient.
- **Project name:** docs titled "Iterative Reflection Backend" to match the folder, not the README's "Iterative Reflection MVP".

## 2026-12-03: Decisions for phase 02 (D30, D31)

- **D30:** N1.1 is checked against every endpoint, so the perf check gains the 14 endpoints it doesn't drive (admin activity, admin and public theme settings, signup, password change, profile edit, link and unlink, join-code rotate, counselor create and deactivate/reactivate, intake edit and dismiss). Why: N1.1's criterion says every endpoint, and update 2 added endpoints after the last recorded perf table; made by to-phase-doc without the owner's review, following the row's wording. Rejected: counting the current endpoint set as enough (leaves update 2 unmeasured).
- **D31:** A required status check on `main` naming the backend `verify` job enforces N4.5, proved by a throwaway PR with a failing test that can't be merged, then closed. Why: a workflow alone reports failures but doesn't block a merge; made by to-phase-doc without the owner's review. Rejected: trusting reviewers to see the red check (not a block); also requiring the frontend job here (that's the frontend project's call).

## 2026-12-03: Phase 02 Verification close-out archived (R7.5)

- **R-ids closed:** R7.5
- **Decisions:** D18, D20, D23, D24, D26, D30, D31
- **Notable choices:** CI on Linux exposed a nanosecond-vs-microsecond timestamp bug (theme updatedAt changed on a no-op save); the app Clock now ticks in whole microseconds via platform.MicrosecondClock, judged in scope as forced by the failing required check; Task 04 done without gh: plain git pushes plus the GitHub web UI; ruleset 28723697 requires verify on main; throwaway PR #2 blocked, PRs #1/#2 closed unmerged, ci-check branches deleted; Perf route-coverage scan hardened (value=/path=, multiple paths, class-level prefixes) with a --self-test; README scopes 'every endpoint' to controller routes because Spring Security's POST /api/auth/signout isn't measured; N1 table re-recorded at bf8d275 (includes the Clock fix): worst API p95 114.0 ms (PUT /api/me/password), worst feed/next p95 5.3 ms, two back-to-back fresh-DB runs passed; run-perf.sh exit trap hardened to wait for the app (an app left running once could not be reproduced); Open judgement findings after the second review: SettingsModuleTest imports platform.MicrosecondClock despite settings' no-dependency note (tests unenforced); PerfCheck dead arg defaults, string-sentinel routes, duplicated parser loops, unclear text()/num() names; final MicrosecondClock refactor not yet run on GitHub CI (runs on the merge PR)
- **Branch:** phase/backend-02-verification-close-out

## 2026-12-04: Release 2 scoped with grill-requirements (R1.14, R9.7, R12–R19, N1.3, N1.4, N2.8, N2.9, N3.3, N3.5, N6.4, S1, S3, S4, S7, S8, X1, X3, X12, X19, D32–D44, O2, O3)

- **D32:** Backend unfrozen for release 2. Explore, comparison, insights, guides, export and deletion all need new endpoints and tables, so a scoped "update 3" list would have been the whole release. Rejected: a scoped update like R11 (recommended at the time), staying frozen (would limit release 2 to client-only features).
- **D33:** A swipe nudges affinity by ±`affinity.swipe-nudge` (0.1) per tag; the career stays unseen. A swipe is a weak, quick signal, so it should only reorder the deep feed slightly. Rejected: a per-career rank boost only, left-swipe hides the career like an abandon.
- **D34:** The deck holds careers not swiped, reflected on or abandoned; one undo; a re-swipe replaces its nudge. Matches the no-double-counting rule of R6.3 and forgives a mis-swipe. Rejected: every unreflected career with final swipes, a fixed daily batch.
- **D35:** Only the admin deletes accounts. The owner wants deletions controlled centrally during the pilot. Rejected: student requests with admin approval (recommended), student self-deactivation.
- **D36:** Deactivate for 30 days, then hard delete; audit rows kept with a deleted-student placeholder. A restore window guards against mistakes, while the purge keeps an honest promise to minors; the anonymized audit trail still shows counselor access happened. Rejected: soft delete only, immediate hard delete, 14 days, deleting audit rows too.
- **D37:** Signup records an accepted privacy version beside the terms version; the pages are static and versioned. Chosen with the owner's request for contact, privacy and terms pages. Rejected: a stored contact form (needs an admin inbox), privacy pages without acceptance.
- **D38:** Production moves to AWS Lambda behind CloudFront, as the last phase after the features are built and tested. The owner wants cheaper early hosting than an always-on EC2 instance. Rejected: a spike before deciding (recommended), containers that scale to zero, keeping EC2 (X12).
- **D39:** Explore cards are their own seeded content. A cut-down page 1 would read as a truncated page, not a 30-second preview. Rejected: deriving the card from existing content.
- **D40:** The feed unlocks permanently at 10 swipes; existing reflectors and abandoners count as unlocked. The owner's design: Explore is the first step, then reflection. Grandfathering avoids locking out students already in the loop. Rejected: no grandfathering, a configurable count.
- **D41:** A linked counselor can download a student's export; the admin can't. The owner wants counselors to have the data they already see in one file. It's a GET, so the read-only rule (R8.4) holds, and it's audit-logged like R8.6. Rejected: an admin download (proposed).
- **D42:** Swipes are private to the student and their export, except the aggregate unlock rate. They are a weak signal that could mislead a counselor. Rejected: showing swipe counts on the counselor dashboard.
- **D43:** Hosting budget ≤ $20/month. The owner's figure for now. Rejected: ≤ $10/month (recommended), free tier only.
- **D44:** A content quality pass (R19) follows the release 2 features. The owner wants more and better seed data to improve both Explore and the reflection feed once the mechanics exist. The numbers in R19 were proposed in this session and are open to change. Rejected: none discussed.
- **O2, O3:** opened: the frontend runtime behind CloudFront, and where sessions and rate-limit counters live on Lambda (the owner leans DynamoDB). Both are deferred to the R18 deploy phase.
- **S1 old text:** **S1: Static guides (Phase 2 preview)**: read-only guide content such as the LinkedIn/networking guide, delivered as a Guide module. _Why stretch:_ it's cheap, read-only content, but the core loop doesn't need it.
- **S3 old text:** **S3: Student data export & account deletion**: a student downloads their data as JSON and can delete their account. _Why stretch:_ good privacy hygiene, but not required for a pilot.
- **S4 old text:** **S4: Student self-insight summary**: a student sees their own top tags and their YES/MAYBE/NO history. _Why stretch:_ useful for self-awareness, but secondary to the feed + reflection loop.
- **X1 old text:** **X1: Phase 2 assignments**: research-a-professional, interview assignments, reflect & iterate. _Later phase:_ next release after the career-feed loop is proven.
- **X3 old text:** **X3: "Assignments in progress" on the counselor dashboard**: _Later phase:_ depends on X1.
- **X12 old text:** **X12: AWS EC2 deployment + Postgres**: _Later phase:_ the next phase after the MVP. This phase keeps the app Postgres-ready (R10.4, N6).
- **X19 old text:** **X19: Student-visible "who viewed my data" log**: _Later phase:_ the audit rows (R8.6) already exist, so this is just an endpoint later.
- **N2.8 old text:** | N2.8 | Minors' data minimization | Only the fields in R1–R9 and R11 are stored (R11 holds no student data). The birthdate is used only for the age gate and never persisted (R1.13). No third-party tracking | `✅` |
- **N3.3 old text:** | N3.3 | Reflection history is never hard-deleted | Edits create new versions, and no endpoint deletes reflection history | `✅` |
- **N3.3:** reworded to allow the R17.4 account purge (D36); the tag stays `✅` because the existing behaviour and its test are unchanged.
- **N2.8:** reworded to add swipes and `acceptedPrivacyVersion`; tag moves to `🟡` until the new fields are checked.

## 2026-12-04: Decisions for phase 04 (D45, D46, D47, D48, D49)

- **D45:** Insights and comparison live in a new `insight` module with no tables, reading only the feed, reflection and career public APIs (R13.1, R14.1). Both are student read views built from other modules' data; one read-only module keeps feed and reflection focused on writes and avoids a reflection → feed dependency. Rejected: insights in feed and compare in reflection; a new public read API on reflection only.
- **D46:** Insights: top tags are those with affinity > 0 only (up to 5, ties by tag id); abandoned careers are every abandon row, as the counselor view lists them; score trends use each reflection's current version, grouped by question key and the UTC calendar month of `updatedAt`, unrounded (R13.1). A tag with negative affinity isn't an interest; the abandon list stays one source of truth with the counselor view; no student timezone is stored, so UTC; the question key is stable across question versions (R5.1); the frontend formats numbers. Rejected: all top-5 tags whatever the sign; local-time months; every reflection version; rounding in the API.
- **D47:** Compare takes `careerIds` comma-separated or repeated; duplicates count once, non-numeric ids return 400, the 400 checks run before the 409 check, careers come back in request order and a reflected career that is now retired is still compared (R14.1). Spring binds both forms for free; counting distinct ids makes `1,1` the 'fewer than 2' case; request order is what the student picked; history of a retired career is still the student's own reflection. Rejected: duplicates as 409; sorting by title; dropping retired careers.
- **D48:** Guides have their own tables in the `guide` module with a seeded display order; career exposes its content-block rules as public API and guide's own after-migrate check applies them plus slug, title, summary and page rules; guide pages use the experience's block shape (R15.1, R15.2). Guide content must not leak into the career catalog or its validator internals, but must obey the same embed allowlist (`career.embed-hosts`) so R3.3 has one implementation. Rejected: guide rows inside career tables; copying the validator into guide; moving block rules to platform.
- **D49:** Phase 04's Flyway migrations are numbered V40_n; before its branch merges, they must sort above every version already on `main`, or are renumbered (R15.1). Earlier migrations were numbered by phase 01 task; new phases need their own range, and phase 03 is written in parallel, so the merge-time check stops an out-of-order version on a migrated database (dev H2, prod). Rejected: continuing at V21_n (collides with a parallel phase); enabling Flyway outOfOrder.

## 2026-12-04: Decisions for phase 03 (D50, D51, D52, D53, D54, D55)

- **D50:** Swipes, deck, unlock and feed lock go in `feed`; explore card content goes in `career`. The nudge must go through feed's single affinity writer and the feed lock needs the unlock state, so a separate module would depend on feed while feed depends on it (a cycle); card content is catalog content like pages and is validated the same way. Rejected: a new `explore` module with provider interfaces both ways; storing cards in feed.
- **D51:** One explore state row per student holds the unlock time and the undoable career; `swipeCount` counts swiped careers. Unlock is permanent even after an undo, so it can't be derived from the live count; the 409 on a second undo needs a stored marker; counting careers, not swipe events, stops re-swipes from farming the unlock. Rejected: deriving unlock from the swipe count; soft-deleting undone swipes and counting all events.
- **D52:** An in-progress feed card also counts as unlocked. Students who opened a career before release 2 but haven't reflected or abandoned would otherwise be locked out mid-career, which is what D40's grandfathering is meant to prevent. Rejected: locking them until 10 swipes.
- **D53:** Swipe errors follow the feed's conventions: 404 for unknown or retired careers, 409 for state conflicts (reflected, abandoned, nothing to undo), 400 for a bad body. Rejected: silently accepting swipes on reflected or abandoned careers; 404 for an empty undo.
- **D54:** Response shapes are fixed so the frontend's Explore phase can build against them; `locked` is always present so the client reads one field, and card blocks reuse the experience's block shape so the frontend renders them with its existing block component. Rejected: omitting `locked` when unlocked; a separate card media/link shape.
- **D55:** Phase 03's migrations are numbered V30_n, matching phase 04's V40_n (D49), with the same merge-time check against `main`. Rejected: continuing at V21_n; enabling Flyway outOfOrder.

## 2026-12-04: Phase 03 Explore swipe deck and unlock archived (R12, R9.7)

- **R-ids closed:** R12, R9.7
- **Decisions:** D2, D13, D26, D27, D30, D33, D34, D39, D40, D42, D44, D50, D51, D52, D53, D54, D55
- **Notable choices:** Swipe with a bad direction on an unknown career returns 404, not 400: D53 ranks only 404 before 409, and 400 is checked last by choice; CareerSwiped event lives in feed.internal.domain with no production listener; it exists only so a test can force the swipe transaction to fail; Explore card media and bls.gov links are copied by SQL from each career's already-seeded blocks, not re-checked by hand; UNLOCK_THRESHOLD (10) sits on FeedCard because LayeredArchitectureTest bars controllers from domain; Direction is a dto enum for the same reason; One set-based unlock rule in ExploreUnlockService serves /api/me, the feed lock and the pilot-metrics aggregate; Perf seed: 300 students unlocked with 2 swipes each; explore next and swipe p95 1.9 ms, undo 1.4 ms, feed/next 6.0 ms
- **Branch:** phase/backend-03-explore-swipe-deck-and-unlock
