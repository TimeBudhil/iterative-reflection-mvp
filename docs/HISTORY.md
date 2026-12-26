# Iterative Reflection Frontend: History

Append-only, newest at bottom. Not read by default; grep by ID.

## 2026-11-29: Restructured existing docs into the standard set (R1–R13, S1–S5, X1–X20, N1–N6, D1–D45, O1–O2)

- **Archived:** `DECISIONS.md` § (intro) → HISTORY.md, text below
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
- **Placed:** `DECISIONS.md` § Gap review against the frozen backend (2026-11-18) → REQUIREMENTS.md § Decisions (D1–D20)
- **Placed:** `DECISIONS.md` § Typed API client (ticket 02, 2026-11-18) → REQUIREMENTS.md § Decisions (D21–D26)
- **Archived:** `DECISIONS.md` § Session and portal shells (ticket 03) → HISTORY.md, text below
  > - `POST /api/auth/signout` is a Spring logout filter, absent from OpenAPI, so `src/lib/api/client.ts` declares it in `ManualPaths`.
  > - The temporary `/debug/me` page is gone; the clean-browser CSRF e2e now signs in through `/signin`.
  > - Session code: pure rules in `src/lib/session/model.ts` (role home, prefix guard, nav), React in `session.tsx` (`useMe`, `useSignIn`, `useSignOut`, `RoleGuard`). Query keys live in `src/lib/query/keys.ts`. Role layouts wrap `PortalShell`.
  > - The 429 sign-in test mocks the response, because a real 429 would lock the shared demo accounts/IP for the other specs.
- **Archived:** `DECISIONS.md` § Counselor join code and students (ticket 17) → HISTORY.md, text below
  > - **Shared UI introduced here:** `PaginatedTable` (bound to `{content, page}`, 0-based page, skeleton, empty slot, retry panel), `ConfirmDialog`, `RetryPanel` (shows `X-Request-Id`), shadcn `dialog`/`table`/`sonner` (`Toaster` mounted in `providers.tsx`), `relativeTime`, `pageSummary`.
  > - **Paged queries use one client-level `querySerializer`:** the generated schema models Spring Pageable as one object param, which openapi-fetch serialises in a form the backend ignores (page 2 returned page 1). `serializeQuery` in `src/lib/api/client.ts` flattens `pageable` into `page=N&size=M` for every call, so callers just pass `params.query.pageable` and never their own serializer.
  > - **Rotate returns 200 `{joinCode}`**, and the profile query is invalidated so the new code appears.
- **Archived:** `DECISIONS.md` § Admin counselor management (ticket 19) → HISTORY.md, text below
  > - **Reusable list hook:** `useAdminCounselors(page, size)` in `src/lib/admin/counselors.ts` (pageable flattened by the client-level `serializeQuery`). Ticket 21 can call it with `size=100` and build an id-to-name map with `counselorNameMap` (`counselor-model.ts`). Mutations invalidate `queryKeys.adminCounselorsAll`.
  > - **Create dialog** swaps to a "Counselor created" state carrying the share-the-temporary-password notice; the list jumps to page 1 (newest first) so the new row is visible. 409 maps to the email field, 400 `errors[]` to their fields.
  > - **Forced-change e2e** only asserts the new counselor lands on `/change-password`; the full flow stays in `forced-password-change.spec.ts` (its sign-out assertion was loosened to accept the `?next=...&expired=1` that ticket 04 adds).
  > - **Dev gotcha:** a scratch H2 file that outlived a long pause started rejecting `users` inserts (`users_role_ck`, surfaced as a misleading 409 "email exists"); deleting the DB fixed it.
- **Archived:** `DECISIONS.md` § Settings: Profile and Password (ticket 08) → HISTORY.md, text below
  > - **One shared `SettingsPage`** (`src/components/settings/settings-page.tsx`) backs all three role pages. It renders Profile then Password, then its `children`. Later cards (student My counselors, Interests) are built on `SettingsCard id title` and passed as children in `src/app/student/settings/page.tsx`; the `id` is the `#anchor`. Anchor scrolling is done in an effect because the cards mount after `/api/me` loads.
  > - **Toasts:** `sonner`, mounted once in `src/app/providers.tsx` via `src/components/ui/sonner.tsx` (no next-themes). Use `toast.success(...)` from `"sonner"`.
  > - **Wrong current password:** the backend's 400 has no `errors[]` field for it (only `detail`), so any 400 without a `newPassword` field error is shown on the current-password field.
  > - The `PATCH /api/me` response replaces the cached `/api/me`, so the user menu updates without a reload. A password change keeps the session; the client re-primes the cleared XSRF cookie on the next mutation.
  > - E2E uses a freshly signed-up student (API signup) so demo passwords never change; counselor and admin specs only check the cards and anchors.
- **Archived:** `DECISIONS.md` § Deploy rehearsal (ticket 05) → HISTORY.md, text below
  > - **Backend image built by `deploy/build-backend.sh`, not compose:** buildpacks (`spring-boot:build-image`) is a Maven goal, so compose just runs the tagged image. `BP_JVM_VERSION=25` matches the pom. `iterative-reflection-backend/` is untouched (only the git-ignored `iterative-reflection-backend/target/` is written).
  > - **`APP_FRONTEND_ORIGIN=https://localhost` set in compose:** the prod profile leaves `app.frontend-origin` at the dev default. nginx also sends `Host $host`, `X-Forwarded-Proto` and `X-Forwarded-For $remote_addr`, otherwise the backend's CORS check 403s every mutation.
  > - **`X-Forwarded-For` is `$remote_addr`, not appended:** a client cannot spoof its address to the login limiter.
  > - **Dockerfile copies `public/` and `.next/static` by hand:** `output: 'standalone'` omits both. The builder stage runs `mkdir -p public` since the repo has no `public/` yet.
  > - **Smoke config is separate (`playwright.smoke.config.ts`, specs in `smoke/`):** so `pnpm e2e` (dev backend, demo accounts) never picks them up. It uses `ignoreHTTPSErrors` because Playwright's Firefox/WebKit ignore the system trust store holding the mkcert CA. Credentials come from `deploy/.env`.
  > - **Not run on the dev machine:** no docker/mkcert, so the compose stack and `pnpm e2e:smoke` are unverified until someone runs the README steps.
- **Placed:** `DECISIONS.md` § Feed card (ticket 09) → REQUIREMENTS.md § Decisions (D27–D28)
- **Archived:** `DECISIONS.md` § Counselor student detail (ticket 18) → HISTORY.md, text below
  > - **Reflection answers typed locally:** the generated schema types `reflections[].answers` as the intake `Answer`; the real wire shape is `{key, questionVersion, prompt, score, openText|null}`. `src/lib/counselor/student-detail.ts` declares it and maps the response to a view model, keeping API order.
  > - **403 handled in the page:** the page shows "This student hasn't shared their progress with you." itself (the backend 403s identically for unlinked, revoked, deactivated counselor and nonexistent student). `SessionEvents` still refetches `/api/me` on that 403 (a changed role still re-runs the guards) but skips the generic no-access panel for `/counselor/students/[id]`. _(Superseded: see "Code review fixes". The page now opts out with `useOwnForbiddenCopy()`, and the session module knows no routes.)_
  > - **Affinity scores are not shown:** R9.5 asks for tag + category only.
  > - **E2E seeding:** `e2e/support/seed-student.ts` builds a linked student with reflections, an abandoned career and intake through the real API (the demo students have no activity).
- **Archived:** `DECISIONS.md` § Student counselor links (ticket 16) → HISTORY.md, text below
  > - **Link errors are mapped by status, not backend text:** the backend says "Unknown join code." / "Already linked to this counselor." / "Too many failed link attempts. Try again later."; the UI shows the spec wording (R8.5) from `src/lib/counselor-links/model.ts`.
  > - **Codes are normalized client-side** (whitespace stripped, upper-cased) since the backend is case-insensitive.
  > - **List is one request with `size=100`** and the client-level pageable serializer (no pager in the card); link and revoke invalidate `queryKeys.counselorLinks`.
  > - The 429 and Inactive-badge e2e cases mock the response so the real 10-failure limiter and demo data stay untouched.
- **Archived:** `DECISIONS.md` § Experience viewer (ticket 10) → HISTORY.md, text below
  > - **Mode-driven viewer:** `src/lib/experience/model.ts` holds the pure rules (`ViewerMode = "in-progress" | "review"`, `modeFor`, `startPage`, `viewerState`). `viewerState` already exposes `showEditReflection` and `freeNavigation` (review), so tickets 11 and 14 add their buttons in the marked "mode actions" block of `src/components/experience/viewer.tsx` without restructuring.
  > - **Mode needs both queries:** the viewer waits for the experience and the reflections list (`queryKeys.reflections`, size=100) before rendering, so it never flashes the wrong mode. Review mode starts at page 1 and makes no `viewed` calls (the in-progress guard would 409 them).
  > - **Pageable on the wire:** the generated schema types `pageable` as one object, but Spring wants flat `?page=0&size=100`, which the client-level `serializeQuery` (`src/lib/api/client.ts`) now handles. Other tickets reading that list should reuse this hook and key.
  > - **Unavailable state** covers a 404/409 from the experience GET and from `viewed`.
- **Archived:** `DECISIONS.md` § Student signup and terms (ticket 06) → HISTORY.md, text below
  > - **Signup error mapping (R1.6):** the backend's under-13 400 has only `detail` (no `errors[]`) and a bad counselor code is a 404 with no field, so the form maps by status: 400+`errors[]` to fields, 400 mentioning "13" to birthdate (the `isUnder13` predicate), 404 to the code field, 409 to email. Under-13 is also checked client-side. Signup does not start a session, so the form signs in right after the 201.
- **Archived:** `DECISIONS.md` § Session expiry and error routing (ticket 04) → HISTORY.md, text below
  > - App-level 401/403 reactions live in `src/lib/session/events.tsx` (plugged into the API client hooks); the pure rule `identityChanged` is in `model.ts`.
  > - Signing out sets a short-lived flag so the cache-clear refetch 401s are not reported as an expiry. Back after sign-out lands on `/signin?next=...&expired=1` (the guard's normal 401 path); the ticket 03 e2e was relaxed to accept the query.
  > - Error copy never shows backend `detail` (problem bodies have none); 5xx/network show a retry panel with `X-Request-Id` when present.
  > - Playwright `expect` timeout raised to 15s: first-hit dev compiles on this machine exceed 5s.
- **Archived:** `DECISIONS.md` § Intake and intake prompt (ticket 15) → HISTORY.md, text below
  > - **New vs edit** is decided by `GET /api/intake`: the 404 (it has no `detail`) maps to `null` in `useIntake`, so a missing intake is data, not an error. `null` means POST and then the feed; otherwise PUT and then Settings.
  > - **PUT replaces every answer**, so `buildRequest` always sends the whole form (blank answers dropped); clearing a field in edit mode removes that answer.
  > - **409 handling:** only the "Reflect on at least 3 careers..." detail swaps the form for "The intake opens after your 3rd reflection."; the other 409 ("already submitted") shows the written `statusCopy(409)` message ("That can't be done right now."), never the backend `detail`.
  > - **Prompt modal** (`IntakePromptModal` on the feed) is driven by `intakePromptDue` from `/api/me`. Both "Not now" and "Fill it in" call `POST /api/intake/dismiss` first (R3.5: it must not return after either); Esc/overlay counts as "Not now".
  > - **Interests card** is a child of `<SettingsPage>` in `src/app/student/settings/page.tsx`, after "My counselors".
- **Archived:** `DECISIONS.md` § My Journey (ticket 13) → HISTORY.md, text below
  > - The shared `useReflectedCareers` query now walks every page at `size=100` (stops at `page.totalPages`) and returns `{ content }`. My Journey, review mode and the reflect page all use it; there is no second reflections query.
  > - Pure model in `src/lib/journey/model.ts`; `reflectionFor(careerId)` is for ticket 14. Averages are per answer `key` in first-seen order, shown to one decimal.
  > - "Edit reflection" links to `/student/careers/[id]/reflect` (ticket 14 owns prefill and PUT there).
  > - The >100 reflections pagination loop is not covered by e2e (would need 101 reflections).
- **Archived:** `DECISIONS.md` § Admin audit log (ticket 21) → HISTORY.md, text below
  > - `useAuditLog(page, studentId?)` (`src/lib/admin/audit.ts`) sends `page=N&size=20[&studentId=N]` via the client-level `serializeQuery` (the generated Pageable object param is ignored by Spring). Key: `queryKeys.adminAudit`.
  > - Counselor names come from `useAdminCounselors(0, 100)` + `counselorNameMap`; ids missing from the first 100 counselors (or while the list is unavailable) render as `#id` (`counselorLabel`).
  > - The student-ID filter is applied on submit (not per keystroke), validated client-side as a positive integer (leading `#` tolerated), and resets to page 1. Timestamps use the browser-local `toLocaleString()`.
- **Archived:** `DECISIONS.md` § Ticket 14: edit reflection → HISTORY.md, text below
  > - `/student/careers/[id]/reflect` decides create vs edit once on mount from `reflectionFor(careerId)`, so a first submit does not flip into edit mode while navigating away. Edit PUTs and returns to My Journey; the PUT 409 "changed concurrently" shows the R5.6 copy, refetches the reflections list and remounts the form (keyed by `updatedAt`) with the latest values.
- **Archived:** `DECISIONS.md` § Code review fixes → HISTORY.md, text below
  > - **Server field messages are shown, `detail` never is (R1.5):** the per-field `fieldErrors` messages from a 400 render verbatim under their inputs (profile, password, change-password, sign-up, admin counselor form). R1.5 explicitly asks for each `errors[]` field under its input, so this is accepted. The free-text `detail` is never rendered; everything else uses `statusCopy`.
  > - **Viewing a page refreshes the feed and the experience:** `useMarkViewed` invalidates `queryKeys.feed` and `queryKeys.experience(careerId)`, so "Continue (page n of m)" and the resume page are never stale.
  > - **One of each:** `useChangePassword` (session, refetches `/api/me`), `validatePasswordChange` and `mapPasswordChangeError` (`src/lib/validation/rules.ts`), `mapFieldErrors`, `EMAIL_TAKEN` and the 429 copy (`src/lib/api/error-copy.ts`), `fetchMe` (`src/lib/session/session.tsx`). Password length is counted in bytes (72) everywhere; the confirm-mismatch copy is "Passwords don't match."
  > - **Pages with their own 403 copy** call `useOwnForbiddenCopy()` (`src/lib/session/access.ts`) while mounted; the global 403 handler skips the no-access panel then. The session module knows no routes.
  > - **Backend-text matching** lives in named, unit-tested predicates in the models: `isNotYetAvailable` (intake), `isUnviewedLastPage` (reflection), `isConcurrentEdit` (reflection), `isUnder13` (signup).
  > - **E2E helpers** (`signIn`, `xsrf`/`csrfHeaders`, `signUpStudent`, `freshStudent`) live in `e2e/support/helpers.ts`. Specs use Playwright's `baseURL` and relative `/api/...` through the Next rewrite, so they run on any `NEXT_PORT`/`BACKEND_PORT`; the seeding helpers read `baseURL` from the running project.
- **Archived:** `DECISIONS.md` § Tooling skeleton (ticket 01) → HISTORY.md, text below
  > - **Fonts come from the `geist` npm package** (`geist/font/sans`, `geist/font/mono`), bundled and served from the app's origin. No Google Fonts fetch (N2.6).
  > - **`engines.node` is `>=24`, not strict:** `.nvmrc` pins 24 for CI and deploys, but local Node 25 still works.
  > - **`typecheck` runs `next typegen` first,** because `LayoutProps`/route types are generated. `start` runs the standalone `server.js`.
  > - **shadcn set up by hand** (`components.json`, `cn`, primitives copied in), not via its CLI. Regenerating a primitive with the CLI can undo local fixes (see the dialog focus fix under ticket 24).
- **Archived:** `DECISIONS.md` § Forced password change (ticket 07) and sign-in landing → HISTORY.md, text below
  > - **`mustChangePassword` takes priority over `?next=`:** `postSignInPath(me, next)` (`src/lib/session/model.ts`) sends a user on a temporary password to `/change-password` whatever `next` says. Otherwise a safe `next` is honoured, and then the role home. `landingFor(me)` is the same rule without `next`, used by `/`, signed-in `/signin` and signup's auto sign-in. Decided while merging tickets 04 and 07.
  > - While the flag is set, the guard allows only `/change-password` (and sign-out).
- **Archived:** `DECISIONS.md` § Abandon a career (ticket 11) → HISTORY.md, text below
  > - `useAbandonCareer` invalidates `queryKeys.feed` and removes the experience cache entry, so the new card shows at once. A failed abandon closes the dialog and shows the `statusCopy` text as a toast.
- **Archived:** `DECISIONS.md` § Submit a reflection (ticket 12) → HISTORY.md, text below
  > - **Double submit is blocked on the client (R5.5):** a repeated `POST` doesn't return "already reflected". It returns the in-progress guard's 409 ("Finish your current career..."). So a ref lock plus the disabled button stop the second request.
  > - **409s on submit:** the unviewed-last-page 409 (`isUnviewedLastPage`) sends the student back to the experience (R5.6). Any other 409 shows "not open for reflection" with a link to the feed.
  > - The form is one pure model (`src/lib/reflection/form.ts`) plus `ReflectionForm`, shared by create (POST) and edit (PUT, ticket 14). The 1–10 scale is a radio-based `SegmentedControl`, so arrow keys work natively.
- **Archived:** `DECISIONS.md` § Admin metrics (ticket 20) → HISTORY.md, text below
  > - **Plain CSS bar list, no chart library:** keeps third-party code out (N2.6) and is readable by screen readers as a labelled list with counts.
  > - **Date filter lives in the URL** via `router.replace` (no history entry per edit). Empty dates are left out, so clearing both returns to all-time. A ref tracks the latest range so quick successive edits don't overwrite each other.
- **Archived:** `DECISIONS.md` § Full smoke suite (ticket 22) → HISTORY.md, text below
  > - `smoke/full-flow.spec.ts` drives admin → create counselor → forced change → student signup with the join code → feed card, all through the UI.
  > - **`Secure` cookie is asserted only when the base URL is https,** so the same spec can dry-run on plain HTTP.
  > - **Not run against the rehearsal:** no docker/mkcert/Firefox on the dev machine. It passed a dry run against the dev stack (`SMOKE_BASE_URL=http://localhost:<port>`, demo admin standing in for the bootstrap admin) on Chromium and WebKit only.
- **Archived:** `DECISIONS.md` § Per-role E2E (ticket 23) → HISTORY.md, text below
  > - **Sign-in throttle and repeat runs:** the backend locks an IP out for 15 minutes after 5 failed sign-ins, and full suites trigger it. Restart the backend between full runs (or raise `identity.rate-limit.*` via dev run args). `pnpm e2e:reset` (`rm -rf ../iterative-reflection-backend/data`) wipes the dev DB. Unique `e2e+<timestamp>` emails keep runs from colliding.
- **Archived:** `DECISIONS.md` § Accessibility, keyboard and responsive (ticket 24) → HISTORY.md, text below
  > - **Sidebar collapses below 1280 px (N4.2):** `portal-shell.tsx` shows a top bar with a "Menu" button (`aria-expanded`) holding the nav and user menu, and it closes after a link is picked. 1280 was chosen because the fixed sidebar crowded the content at 1024 and 768.
  > - **Dialogs restore focus to their opener:** dialogs are opened from plain buttons, not `DialogTrigger`, so Radix had nowhere to return focus. `src/components/ui/dialog.tsx` handles `onCloseAutoFocus` to restore it. Don't overwrite it by regenerating the shadcn primitive.
  > - axe runs WCAG 2 A/AA and fails on serious/critical only. Keyboard and layout checks ran on Chromium only.
- **Archived:** `DECISIONS.md` § Performance, third-party and error copy (ticket 25) → HISTORY.md, text below
  > - **Lighthouse is measured on the production standalone build.** For signed-in pages, the session cookie is set in a Playwright Chromium and Lighthouse attaches to it (`--port`, `--disable-storage-reset`), because passing the cookie as a header didn't work.
  > - The third-party check allows cross-origin requests only from inside embed iframes (the CSP `frame-src` hosts).
  > - The error-copy sweep replaced three places that rendered raw `detail` (admin metrics, change-password, intake 409) with `statusCopy`. `e2e/error-copy.spec.ts` injects a poison `detail` on every page's requests to keep it that way.
  > - The shared `RetryPanel` (`src/components/shared/retry-panel.tsx`) is the merged version of tickets 04 and 17. Its button reads "Try again", and the sign-in form shows the request ID only for 5xx and network errors.
- **Placed:** `DECISIONS.md` § Visual identity: Grove (update 1) → REQUIREMENTS.md § Decisions (D29–D39)
- **Placed:** `DECISIONS.md` § Theme presets (update 2) → REQUIREMENTS.md § Decisions (D40–D45); HISTORY.md (text below)
  > ### N5.3 brand check
  >
  > **Draft, awaiting developer sign-off.** Drafted from general knowledge of well-known brand palettes (no live lookup), so treat the "nearest brands" column as a prompt for review rather than a legal opinion. Already avoided: plum + orange, plum + gold, charcoal + yellow, and forest green + lime.
  >
  > | Preset | `primary` + `highlight` | Nearest well-known pairings | Why it isn't a look-alike |
  > |--------|-------------------------|-----------------------------|---------------------------|
  > | grove | forest green `#315c3b` + soft gold `#e5c96b` | Green Bay Packers (dark green `#203731` + gold `#ffb612`); John Deere (green `#367c2b` + yellow `#ffde00`); Oregon Ducks (green + yellow); Wise (dark green + lime, dropped in update 1) | **Needs a look (developer's choice, 2026-11-20).** Green + gold is a well-known sports and agriculture pairing. Grove's gold is muted and used as a fill only, and the green is grayer than Deere's, so it reads as earthy rather than branded, but it is closer to the Packers than the old orange was |
  > | harbor | navy `#12344d` + teal `#3aa99f` (sand `positive`) | Corporate navy + red (Capital One, Citi); navy + bright blue (many banks and SaaS); teal-forward brands such as Xero | The accent is a muted teal on a dark steel navy, with a warm sand `positive`; no red, no bright blue, and no brand uses this trio |
  > | plum | plum `#63316b` + amber-gold `#e9b96e` (lavender `positive`) | Cadbury (purple + gold); Crown Royal (purple + gold); LSU and the Minnesota Vikings (purple + gold); Slack (aubergine `#4a154b`) | **Needs a look (developer's choice, 2026-11-20).** This is the plum + gold pairing listed above as already avoided. The plum is lighter and redder than Cadbury's purple, and the gold is a soft amber fill, not a metallic logo gold. Moving `primary` away from `#4a1f4f` also clears the Slack resemblance |
  > | slate | charcoal-slate `#2b3038` + sky blue `#6f9fd8` (sage `positive`) | GitHub (dark gray with blue links); Linear and Vercel-style dark neutrals; Facebook and X (blue alone) | The slate is a neutral and the blue is a soft, light sky blue used as a fill only. Neutral-dark plus blue is a generic pairing, not a distinctive brand mark |
  >
  > Sign-off: _pending developer._
- **Archived:** `REQUIREMENTS.md` § (intro) → HISTORY.md, text below
  > _Last updated: 2026-11-20 (R13 built: admin-selectable theme presets, update 2)_
  >
  > > Codebase status: R1–R12 are built on `spec/frontend` (tickets 01–25) and update 1 (visual identity) is merged. The compose rehearsal (R12.3–R12.5) and CI (N6.3) are written but unverified; R13.10 verifies them in the update 2 PR (still pending the developer: CI run, compose rehearsal, smoke over HTTPS). R13.1–R13.9 are built. Decisions from the gap review are logged in `DECISIONS.md`. R1–R12 work with the backend's 31 original endpoints as they are. R13 depends on the backend addition B-R11 (settings + admin activity); the backend is otherwise still frozen. IDs like [B-R4.7] point to `../iterative-reflection-backend/REQUIREMENTS.md`.
  > >
  > > **Delivery order:** update 1 (look + quality of life) is folded into R3.6, R4.7, R6.6, N3.4 and N6.5. R13 is update 2 (theme presets, with B-R11), on its own branch and PR. Update 3 (engagement) gets its own grilling session; its draft lives in `.scratch/iterative-reflection-frontend/notes/`.
- **Placed:** `REQUIREMENTS.md` § Summary → REQUIREMENTS.md § Summary
- **Archived:** `REQUIREMENTS.md` § Page map → HISTORY.md, text below
  > Every page sits under a role prefix with its own layout (sidebar + user menu) and role guard. `(public)` pages have no sidebar.
  >
  > ```
  > /                              → redirect: signed out → /signin, otherwise → the role's home
  > (public)
  >   /signin                      Sign in / Sign up tabs (?mode=signup)              R1
  >   /terms                       Static terms text (version shown)                  R1.7
  >   /change-password             Forced first-sign-in password change (any role)    R2.4
  >
  > /student                       → /student/feed
  >   /student/feed                Current career card, or the "seen it all" state    R3   ← home
  >   /student/careers/[id]        Experience: one page at a time                      R4
  >   /student/careers/[id]/reflect  Reflection form (new or edit)                     R5
  >   /student/journey             My Journey = Saved Careers + Progress               R6
  >   /student/intake              Intake form (new or edit)                           R7
  >   /student/settings            Profile · Password · My counselors · Interests      R8
  >   sidebar: Feed · My Journey · Settings
  >
  > /counselor                     → /counselor/students
  >   /counselor/students          Join-code card + linked-students table              R9   ← home
  >   /counselor/students/[id]     Read-only student detail                            R9
  >   /counselor/settings          Profile · Password                                  R9.6
  >   sidebar: Students · Settings
  >
  > /admin                         → /admin/metrics
  >   /admin/metrics               Pilot metrics                                       R10  ← home
  >   /admin/counselors            Counselor list, create, (de)activate                R10
  >   /admin/audit                 Counselor views · Admin activity (tabs)             R10.6, R13.9
  >   /admin/settings              Profile · Password · App theme                      R10.7, R13.5
  >   sidebar: Metrics · Counselors · Audit log · Settings
  > ```
- **Placed:** `REQUIREMENTS.md` § In-Scope → REQUIREMENTS.md § In-Scope; HISTORY.md (text not carried into REQUIREMENTS, below)
  > R13.1 old Status cell: `✅ existing`: values recorded in `DECISIONS.md`
  > R13.6 old Status cell: `✅ existing`: Save uses `aria-disabled` instead of `disabled`, so focus stays on it (N3.5)
  > R13.10 old Status cell: `🟡` written, never run; pending the developer (CI, compose rehearsal and HTTPS smoke could not be run in the build environment)
- **Placed:** `REQUIREMENTS.md` § Stretch → REQUIREMENTS.md § Stretch
- **Placed:** `REQUIREMENTS.md` § Out-of-Scope → REQUIREMENTS.md § Out-of-Scope
- **Placed:** `REQUIREMENTS.md` § Non-functional → REQUIREMENTS.md § Non-functional; HISTORY.md (text not carried into REQUIREMENTS, below)
  > ### Look: Grove (update 1)
  >
  > The default palette is **Grove**: a warm off-white `background` with white `surface` panels, forest green `primary` (buttons, active nav, wordmark, filled scale), a single orange `highlight` used only as a fill, and a pale blue-gray `positive` for YES and Active. Cards have no border or shadow. Each screen has at most one `primary`-filled button. The "Iterative Reflection" wordmark (semibold Geist, `primary`) sits at the top of each portal shell and above the sign-in form. Font stays Geist only. Update 2 (R13) adds three more presets that fill the same slots; Grove stays the default.
- **Placed:** `REQUIREMENTS.md` § Open Questions → REQUIREMENTS.md § Open Questions
- **Archived:** `SPEC-visual-identity.md` § (intro) → HISTORY.md, text below
  > _Written 2026-11-20. This is the first of three planned updates: (1) visual identity and quality of life, (2) admin-selectable theme presets, (3) engagement features. Updates 2 and 3 get their own specs. `REQUIREMENTS.md` describes the app as it currently is; update it once this spec ships, not before._
- **Archived:** `SPEC-visual-identity.md` § Problem Statement → HISTORY.md, text below
  > The app works, but it has no visual identity. Every screen is stock shadcn grayscale, so it reads as a generic admin template rather than a place a high-school student wants to explore careers. The few colors that do appear are Tailwind defaults chosen ad hoc: green, amber and red verdict badges, and emerald and red admin badges. A NO verdict shows in red, which makes an honest answer look like a mistake.
  >
  > Students also get little sense of progress. The experience viewer shows only "Page n of m" as text. Nothing tells a student how close they are to unlocking the interests form (after the 3rd reflection) or how many careers they've explored. The 1–10 reflection scale is a row of identical buttons, so it gives no visual sense of "how much". My Journey shows verdict counts as numbers only.
- **Archived:** `SPEC-visual-identity.md` § Solution → HISTORY.md, text below
  > Give the app a calm, minimal identity built on a small set of named color slots. The default palette is called **Grove**. Its personality is **curious, supportive, grounded**: deep forest green as the primary color, warm orange as the one highlight, and a warm off-white page with white panels. Color is an accent, never the main event, and no palette may resemble a specific company's brand.
  >
  > On top of that, add four small quality-of-life improvements that use data the app already has:
  >
  > 1. A progress bar in the career experience.
  > 2. "n of 3 reflections" progress toward unlocking the interests form, shown on the feed.
  > 3. A filled-range look for the 1–10 reflection scale.
  > 4. A proportional YES / MAYBE / NO bar on My Journey.
  >
  > The feed also shows "n careers explored".
  >
  > The only changes are visual and client-side. No backend changes, no new endpoints, no new fonts.
- **Archived:** `SPEC-visual-identity.md` § User Stories → HISTORY.md, text below
  > ### Identity and look
  >
  > 1. As a student, I want the app to have a warm, consistent look, so that it feels made for me and not like a school admin tool.
  > 2. As a student, I want color used sparingly, so that the screen feels calm and I can focus on the career content.
  > 3. As a student, I want the one important action on a screen to stand out, so that I always know what to do next.
  > 4. As a student, I want pages separated by soft background tones instead of boxes and borders, so that the interface feels light.
  > 5. As any user, I want to see the app's name at the top of the navigation and on the sign-in page, so that I know where I am.
  > 6. As any user, I want the active navigation item clearly marked in the app's primary color, so that I know which section I'm in.
  > 7. As any user, I want buttons, tabs, tables, inputs, dialogs and menus to share one look, so that the app feels like one product.
  > 8. As a counselor, I want my portal to use the same identity but with fewer accents, so that the student tables stay easy to scan.
  > 9. As an admin, I want the metrics chart and badges to use the app's palette, so that the admin portal looks like part of the same product.
  > 10. As a student on a 1024 px or 768 px screen, I want the restyled sidebar to still collapse into the top bar, so that nothing breaks on smaller laptops.
  >
  > ### Verdicts
  >
  > 11. As a student, I want my NO verdicts shown in a neutral color, not red, so that saying "no" to a career doesn't feel like failing.
  > 12. As a student, I want YES and MAYBE in distinct, friendly colors, so that I can tell my saved careers apart at a glance.
  > 13. As a student with color-vision differences, I want every verdict to show its word too, so that I never have to rely on color.
  > 14. As a counselor, I want verdicts in the student detail to use the same colors and labels as the student sees, so that we're talking about the same thing.
  > 15. As an admin, I want the YES / MAYBE / NO distribution chart to use the same verdict colors, so that it reads consistently with the student portal.
  >
  > ### Status badges
  >
  > 16. As an admin, I want Active/Inactive counselor badges and Allowed/Denied audit badges in the app palette, so that they fit the identity. Denied stays clearly marked as a problem.
  >
  > ### Progress
  >
  > 17. As a student reading a career, I want a progress bar showing how far through the pages I am, so that I know how much is left before I can reflect.
  > 18. As a student reading a career, I want the "Page n of m" text kept next to the bar, so that the exact position is still clear.
  > 19. As a student in review mode, I want the progress bar to show the page I'm on, so that free navigation still tells me where I am.
  > 20. As a new student, I want to see "n of 3 reflections until your interests form unlocks" on the feed, so that I know reflecting leads to something.
  > 21. As a student who has reflected 3 or more times, I want that progress line to disappear, so that the feed doesn't show finished goals.
  > 22. As a student, I want the feed to show how many careers I've explored, so that I feel my exploration adding up.
  > 23. As a student with no reflections yet, I want the explored count to read sensibly ("0 careers explored" or hidden), so that the feed doesn't feel discouraging. See Implementation Decisions.
  >
  > ### Reflection scale
  >
  > 24. As a student answering a 1–10 question, I want choosing a number to fill every segment up to it, so that I can see how strongly I'm answering.
  > 25. As a keyboard user, I want arrow keys to move along the scale and the fill to follow, so that the scale works without a mouse.
  > 26. As a student editing a reflection, I want my saved answers to show as filled scales when the form loads, so that I can see what I said before.
  > 27. As a student, I want the YES / MAYBE / NO verdict choice to keep its single-selection look with verdict colors, so that it's clearly a different kind of answer from the scales.
  >
  > ### My Journey
  >
  > 28. As a student, I want a bar split into YES / MAYBE / NO by proportion, with each count written on it or beside it, so that I can see at a glance where I'm leaning.
  > 29. As a student with only one kind of verdict, I want the bar to show a single segment cleanly, so that it doesn't look broken.
  > 30. As a student with no reflections, I want no bar, just the existing empty state, so that I'm not shown an empty chart.
  >
  > ### Accessibility and quality
  >
  > 31. As a low-vision user, I want all text in the new palette to meet WCAG AA contrast, so that I can read everything.
  > 32. As a screen-reader user, I want progress bars announced with their values ("Page 2 of 3", "1 of 3 reflections"), so that the progress isn't visual-only.
  > 33. As a developer, I want components to use only named color slots, so that update 2 can swap the whole palette without touching components.
  > 34. As a developer, I want a test that fails when someone adds a raw color value to a component, so that the slot rule doesn't decay.
- **Archived:** `SPEC-visual-identity.md` § Implementation Decisions → HISTORY.md, text below
  > ### Color slots (the contract for updates 1 and 2)
  >
  > - **Named slots.** The theme layer defines these slots, mapped onto the existing shadcn CSS variables so the shadcn primitives keep working: `background`, `surface`, `foreground`, `muted`, `muted-foreground`, `border`, `primary`, `primary-foreground`, `highlight`, `highlight-text`, `positive`, `positive-foreground`, `destructive`, `destructive-foreground`, `ring`.
  > - **Grove palette values** (the default; the other presets come in update 2):
  >
  >   | Slot | Value | Use |
  >   |---|---|---|
  >   | `background` | `#edefeb` | page background |
  >   | `surface` | `#ffffff` | panels, cards, inputs, dialogs |
  >   | `foreground` | `#121511` | body text |
  >   | `primary` | `#163300` | primary buttons, active nav, wordmark, selected scale segments |
  >   | `primary-foreground` | `#ffffff` | text on primary |
  >   | `highlight` | `#f08952` | fills only: progress bars, current step. Never used as text |
  >   | `highlight-text` | `#a25a0e` | orange-family text and links |
  >   | `positive` | `#D6E4E8` | YES chips, Active badges |
  >   | `positive-foreground` | `#163300` | text on positive |
  >   | `muted` / `muted-foreground` | neutral grays derived from the off-white family | NO verdict, secondary text |
  >   | `destructive` | red (`#e7000b`) | destructive actions and Denied badges only |
  >   | `destructive-foreground` | `#ffffff` | text on destructive |
  >
  > - **Usage rules:**
  >   - Every screen is `background` with `surface` panels on top.
  >   - Cards drop their default border and shadow.
  >   - Each screen has at most one `primary`-filled button. Secondary actions use outline or ghost variants.
  >   - `highlight` appears only as a fill and is always paired with text, because `#f08952` on white is about 2.5:1 and below the 3:1 WCAG 1.4.11 bar for graphics that carry meaning on their own.
  > - **Verdict colors:** YES → `positive`, MAYBE → `highlight` tint with `highlight-text` text, NO → `muted`. Red is reserved for destructive actions. A single shared verdict-style mapping is used by My Journey, the counselor student detail and the admin metrics chart, which today each hard-code their own Tailwind colors.
  > - **Status badges:**
  >   - Counselor Active uses `positive`. Inactive uses `muted`.
  >   - Audit Allowed uses `positive`. Denied uses `destructive`.
  > - **Dark mode:** none in this update. Dark mode stays a stretch item. Its future shape is a dark variant of the slots, with no component changes.
  >
  > ### Typography and wordmark
  >
  > - **Font:** Geist only, self-hosted as today. Headings get their hierarchy from weight and size, with no new font.
  > - **Wordmark:** the text "Iterative Reflection" in semibold Geist in `primary`, at the top of the sidebar/top bar and above the sign-in form. No logo image.
  >
  > ### Restyled primitives and shell
  >
  > - **Primitives:** the shared UI primitives (button, card, tabs, table, input, label, dialog, dropdown menu, skeleton, toast) are restyled against the slots. Their props and variants stay the same, so call sites don't change.
  > - **Portal shell:** the sidebar, the top bar below 1280 px and the user menu use `surface` with the active item in `primary`. The collapse behavior and the "Menu" button stay as they are.
  > - **Raw colors:** every hard-coded Tailwind palette color in pages and components is replaced by slot-based classes or the shared verdict mapping.
  >
  > ### Quality-of-life features
  >
  > - **Experience progress bar:** the viewer's page indicator becomes a bar filled to page / lastPage in `highlight`, with the existing "Page n of m" text kept next to it. It works the same in in-progress and review mode. The page-jump buttons in review mode stay as they are. The fraction comes from the existing pure experience view-state model, extended with a progress value.
  > - **Intake unlock progress (feed):**
  >   - **Where:** on the feed page, under the card.
  >   - **Content:** "n of 3 reflections until your interests form unlocks" plus a bar.
  >   - **Data:** n comes from the existing student reflections query (the one My Journey and review mode already share). The threshold of 3 is a frontend constant that mirrors the backend rule.
  >   - **When it hides:** at n ≥ 3. It also never shows while the reflections query is loading or has failed, so it never flashes wrong numbers.
  > - **Explored count (feed):** "n careers explored", where n is the number of reflections. Abandoned careers don't count, because students can't see their abandons. The line is hidden while n is 0 (the intake progress line already covers a new student) and while loading. There's no "of N" total: no endpoint exposes the career count, and adding one is deferred to update 3.
  > - **Filled 1–10 scale:**
  >   - **What changes:** the shared segmented control gets a "range" display mode. Selecting n styles segments 1..n as filled (`primary`) and the rest as empty.
  >   - **What stays:** it's still built on native radio inputs, so Tab, arrow keys, Space and the form state work as they do today.
  >   - **Verdict control:** keeps the single-selection mode with verdict colors.
  > - **Journey verdict bar:**
  >   - **Layout:** the stat strip gains one horizontal bar split into YES / MAYBE / NO, with widths proportional to the counts and in the verdict colors. Each count shows as text.
  >   - **Edge cases:** zero-count segments aren't rendered, and the whole bar is hidden with 0 reflections.
  >   - **Data:** proportions come from the existing pure journey model, extended with a distribution function.
  > - **Accessibility of bars:** progress bars use the `progressbar` role with current/max values and a text label. The verdict bar is labelled with its counts. Decorative fills are hidden from assistive tech where text already says the same thing.
  >
  > ### Not changing
  >
  > - No backend changes and no new API calls. All counts come from queries the app already makes.
  > - No routes, copy or behavior changes beyond what's listed here. Existing tests that rely on visible text keep passing because the texts stay the same.
- **Archived:** `SPEC-visual-identity.md` § Testing Decisions → HISTORY.md, text below
  > - **What makes a good test:** it checks what a user can see or do (text, roles, values, keyboard behavior), not class names or component internals. The token check below is the one exception: it's a deliberate guard on the color-slot rule.
  > - **Seam 1, Playwright e2e (main seam):** extend the existing specs against the dev backend instead of adding new files where possible.
  >   - **Feed card spec:** a fresh student sees "0 of 3 reflections…" and no explored count. After reflecting, they see "1 of 3" and "1 career explored". After the 3rd reflection the intake progress line is gone.
  >   - **Experience viewer spec:** the progress bar reports the current page and the total, on both Next and Previous, and in review mode.
  >   - **Submit/edit reflection specs:** choosing a scale value marks it as selected, arrow keys move the selection, and an edited reflection loads with its saved values selected.
  >   - **My Journey spec:** the verdict bar's labelled counts match the stat strip, and with 0 reflections there's no bar.
  >   - **Sign-in/shell spec:** the wordmark is visible on sign-in and in each portal shell.
  >   - **Existing axe scan:** it already runs on every page, so it now enforces color contrast for the Grove palette with no new test.
  > - **Seam 2, Vitest on pure models:** extend the existing model tests:
  >   - the experience view-state progress value
  >   - the journey distribution (proportions, zero-count segments, empty state)
  >   - a small feed-progress helper (intake progress and explored count, including hidden states)
  > - **Seam 3, one new token check (Vitest):** this is the only new seam. It reads the slot values from the global stylesheet and:
  >   - asserts the WCAG AA text contrast pairs for Grove: `foreground` on `background` and on `surface`, `primary-foreground` on `primary`, `highlight-text` on `background` and on `surface`, and `positive-foreground` on `positive`, all ≥ 4.5:1. `highlight-text` on `background` is about 4.53:1, so this is the pair most likely to break if the background is darkened.
  >   - fails if any component or page source contains a raw color value: a hex value, an `rgb(` or `oklch(` value, or a Tailwind palette color class such as `bg-green-100` or `text-red-900`.
  >   - is the check that update 2 extends to every preset.
  > - **Prior art:**
  >   - the existing `model.test.ts` files beside the experience, feed and journey models
  >   - the axe-based a11y e2e spec
  >   - the feed card, experience viewer, submit/edit reflection and My Journey e2e specs
  > - **CI:** the token check and the model tests run in the existing frontend CI job (lint, typecheck, test). E2E runs locally against the dev backend, as today.
- **Archived:** `SPEC-visual-identity.md` § Out of Scope → HISTORY.md, text below
  > - **Admin-selectable theme presets** (Harbor, Plum, Slate), the admin theme picker, and the backend settings module: update 2.
  > - **Engagement features:** the feed card flip/hook, the gut check, flip-card blocks, page thumbs, milestones, the post-reflection reveal, and the "of N careers" total. All of these are update 3.
  > - **Dark mode:** stays a stretch item.
  > - **Layout restructuring of pages:** the experience viewer, reflection form and tables keep their structure. Only their styling and the listed additions change.
  > - **New fonts, logo artwork or illustrations.**
  > - **Flashcards, graded knowledge checks, streaks, points, leaderboards and star ratings.** These were rejected as conflicting with the "supportive" identity.
  > - **Any backend change.**
- **Archived:** `SPEC-visual-identity.md` § Further Notes → HISTORY.md, text below
  > - **Why this palette:** forest green says growth and grounding, warm orange says curiosity and warmth, and the off-white keeps it calm. Lime-on-forest-green was dropped as a pairing because it's a well-known fintech brand's signature. Leading with orange keeps Grove distinct. Update 2 will record a brand look-alike check for every preset.
  > - **Update 2 depends on the slot list above.** Keep the slot names stable. Adding a slot later means every preset must define it.
  > - **Draft requirements for updates 2 and 3:** the requirements written for all three updates earlier in this session are saved (git-ignored) at `.scratch/iterative-reflection-frontend/notes/requirements-updates-1-3.diff`, for reference in those sessions.
  > - **After this ships:** update `REQUIREMENTS.md` (new rows for the progress features and verdict colors, and N2.6 still holds) and record the palette and slot decisions in `DECISIONS.md`.
- **Archived:** `SPEC.md` § (intro) → HISTORY.md, text below
  > _Written 2026-11-18. Source of truth for requirement IDs: `REQUIREMENTS.md`. IDs in brackets (e.g. [R4.5]) point there; [B-…] IDs point to `../iterative-reflection-backend/REQUIREMENTS.md`._
- **Archived:** `SPEC.md` § Problem Statement → HISTORY.md, text below
  > The career-discovery API in `../iterative-reflection-backend` is finished and frozen, but nobody can use it. A high-school student has no screen to sign up on, get a career card, work through its pages, reflect on it and see where they're leaning. A counselor can't see the students who linked to them, and the admin can't create counselors or read the pilot metrics. On top of that there's no way to run the whole product the way it would run in production (HTTPS, a real database, one origin), so nobody knows whether it would actually work once deployed.
- **Archived:** `SPEC.md` § Solution → HISTORY.md, text below
  > A Next.js web app with three portals (student, counselor, admin) that drives the existing 31 endpoints as they are, filling any API gaps on the client:
  >
  > 1. A student signs up (13+), is signed in automatically, and gets one career card at a time. They step through the career's pages, reflect on it with 1–10 scales and a YES / MAYBE / NO verdict, or abandon it. After 3 reflections they're asked to fill in the intake. My Journey shows their saved (YES + MAYBE) careers and progress stats.
  > 2. A counselor shares a join code, sees a table of linked students, and opens a read-only detail page for each one.
  > 3. The admin reads the pilot metrics, creates and (de)activates counselors, and reads the audit log.
  > 4. Locally it runs with `pnpm dev` next to `./mvnw spring-boot:run`. For production it builds into a Node `standalone` server, and a root `deploy/` docker-compose rehearses the prod setup on `https://localhost`: nginx, Next, the Spring backend with the prod profile, and Postgres.
- **Archived:** `SPEC.md` § User Stories → HISTORY.md, text below
  > ### Visitor and account
  >
  > 1. As a new student, I want to sign up with email, password, display name and birthdate, so that I can start exploring careers.
  > 2. As a new student, I want to be signed in automatically after signing up, so that I land straight on my first career.
  > 3. As a new student, I want a "12+ characters" hint and an early block on short passwords, so that I don't submit a form that's bound to fail.
  > 4. As a student under 13, I want a clear message saying I must be 13 or older, so that I understand why I can't sign up.
  > 5. As a student whose email is already registered, I want to be told that, so that I sign in instead.
  > 6. As a student with a counselor code, I want to enter it at signup, so that my counselor is linked from the start.
  > 7. As a student who mistyped the counselor code, I want the error on the code field and my other answers kept, so that I fix only the code.
  > 8. As a student, I want to read the terms before accepting them, and the submit button to stay disabled until I do, so that my consent is meaningful.
  > 9. As any user, I want to sign in with email and password, so that I reach my own portal.
  > 10. As any user, I want a wrong email or password to give one generic message, so that nobody learns which emails are registered.
  > 11. As any user who has been throttled, I want to be told to wait 15 minutes, so that I stop retrying in vain.
  > 12. As a signed-in user, I want `/` and `/signin` to take me to my home, so that I never see a sign-in form I don't need.
  > 13. As a user whose session expired, I want to be sent to sign-in with a notice and returned to the page I was on, so that I don't lose my place.
  > 14. As a user, I want a malicious `next` link to be ignored, so that sign-in can't redirect me to another site.
  > 15. As a counselor or admin on a temporary password, I want to be forced to change it before anything else, so that the temporary password stops working.
  > 16. As any user, I want to sign out from the user menu, so that a shared Chromebook is safe, and Back doesn't show my data.
  > 17. As any user, I want an unknown URL to show a 404 with a link home, so that I'm never stuck.
  > 18. As any user who opens another role's pages, I want to be redirected to my own home without seeing a flash of their content, so that the portals feel separate.
  > 19. As any user who hits an unexpected "access denied", I want the app to recheck my account and either redirect me or explain, so that I'm not shown a broken page.
  > 20. As a user with a placeholder terms page, I want it clearly marked as a draft, so that nobody mistakes it for legal text.
  >
  > ### Student: feed and experience
  >
  > 21. As a student, I want my feed to show exactly one career card with title, summary, tags and estimated minutes, so that I focus on one career.
  > 22. As a student, I want the button to say "Continue (page n of m)" when I've started, so that I know how far I got.
  > 23. As a student, I want the same card after a refresh or a new sign-in, so that I don't lose my place.
  > 24. As a student who has seen every career, I want a friendly "You've explored every career" message linking to My Journey, so that the end doesn't look like an error.
  > 25. As a student who has 3 reflections, I want a one-time prompt to fill in the intake, with "Not now" respected, so that I can personalize my feed when I choose.
  > 26. As a student, I want to read a career one page at a time with Previous / Next and a page indicator, so that the experience is paced.
  > 27. As a student, I want text, video, audio, images and links to all render properly, so that the experience feels rich.
  > 28. As a student, I want my page progress saved as I go, so that I resume where I left off.
  > 29. As a student, I want the reflect button only on the last page, so that I reflect after seeing everything.
  > 30. As a student, I want to say "This isn't for me" after a confirm, so that I can skip a career I already dislike and get a new card.
  > 31. As a student, I want to reopen a career I've reflected on in review mode with free navigation, so that I can revisit it without being pushed to abandon it.
  > 32. As a student, I want review mode to work from a bookmarked URL too, so that links don't break.
  > 33. As a student who opens a career that isn't available, I want a clear message and a link to the feed, so that I'm not stuck.
  >
  > ### Student: reflection
  >
  > 34. As a student, I want one scrolling form with a 1–10 scale per question and optional open answers with a character counter, so that reflecting is quick.
  > 35. As a student, I want to give a YES / MAYBE / NO verdict on "Would I genuinely enjoy this?", so that the app knows where I'm leaning.
  > 36. As a student, I want submit disabled until every scale and the verdict are set, so that I can't send an incomplete reflection.
  > 37. As a student, I want server errors shown next to the matching question, so that I know what to fix.
  > 38. As a student, I want a double-click to send only one reflection, so that I don't create duplicates.
  > 39. As a student, I want to edit an earlier reflection with my previous answers prefilled, so that I can change my mind.
  > 40. As a student who reflects before viewing the last page, I want to be sent back to the experience, so that I finish it.
  > 41. As a student whose edit collided with another save, I want to be told and given fresh data, so that I don't overwrite something blindly.
  >
  > ### Student: My Journey, intake and settings
  >
  > 42. As a student, I want My Journey to list my YES and MAYBE careers by default, newest first, so that I see my saved careers.
  > 43. As a student, I want filter tabs for YES, MAYBE, NO and All, so that I can look at any group.
  > 44. As a student, I want a stats strip with counts per verdict and my average per dimension, so that I see my patterns.
  > 45. As a student with no reflections, I want an empty state pointing to the feed, so that I know how to start.
  > 46. As a student, I want the intake to show tag questions as grouped chips and text questions as textareas, so that it's quick to fill in.
  > 47. As a student, I want to edit my intake later, prefilled, so that my interests stay current.
  > 48. As a student with fewer than 3 reflections, I want to be told the intake opens after the 3rd, so that I'm not confused by a refusal.
  > 49. As a student, I want to change my display name and see it update right away, so that I control how counselors see me.
  > 50. As a student, I want to change my password and stay signed in, so that security doesn't cost me my session.
  > 51. As a student, I want to see my linked counselors, including inactive ones, so that I know who can see my data.
  > 52. As a student, I want to link a counselor by code with clear copy for each failure, so that linking later is easy.
  > 53. As a student, I want to revoke a counselor link after a confirm naming them, so that I control who sees my reflections.
  > 54. As a student, I want Settings to show whether my intake is filled in, so that I know whether my feed is personalized.
  >
  > ### Counselor
  >
  > 55. As a counselor, I want to see and copy my join code, so that I can give it to students.
  > 56. As a counselor, I want to rotate my join code after a confirm, so that a leaked code stops working while students stay linked.
  > 57. As a counselor, I want a paginated table of linked students with their counts, intake status and last-active time, so that I see who's engaged.
  > 58. As a counselor with no students, I want an empty state telling me to share my code, so that I know the next step.
  > 59. As a counselor, I want a read-only detail page per student (top interests, reflections, abandoned careers, intake answers), so that I can prepare for our conversation.
  > 60. As a counselor whose student revoked access, I want a clear "hasn't shared their progress with you" message, so that I understand why.
  > 61. As a counselor, I want to change my name and password, so that my account is mine.
  >
  > ### Admin
  >
  > 62. As the admin, I want tiles for total students, % with ≥3 reflections and % intake completed, plus a verdict chart, so that I can judge the pilot.
  > 63. As the admin, I want a signup date filter kept in the URL, so that I can compare cohorts and share the view.
  > 64. As the admin, I want a paginated counselor list with status and linked-student counts, so that I can manage counselors.
  > 65. As the admin, I want to create a counselor with a temporary password and be reminded to share it, so that onboarding is simple.
  > 66. As the admin, I want to deactivate or reactivate a counselor after a confirm that warns of immediate sign-out, so that I can cut access safely.
  > 67. As the admin, I want an audit log with counselor names, student IDs, allowed/denied badges, local times and a student filter, so that I can check who viewed what.
  > 68. As the admin, I want to change my name and password, so that my account is mine.
  >
  > ### Everyone: quality
  >
  > 69. As any user, I want skeletons while pages load and a retry panel with a request ID on unexpected errors, so that failures are recoverable and reportable.
  > 70. As any user, I want every action to update the screen without a manual reload, so that the app feels live.
  > 71. As a keyboard or screen-reader user, I want every flow, including the 1–10 scale and dialogs, to work and announce errors, so that the app is accessible.
  > 72. As a user on a 1024 px or 768 px screen, I want no horizontal scroll and every action reachable, so that smaller laptops work.
  > 73. As a student, I want no third-party trackers, scripts or fonts, so that my data stays with the school's service.
  >
  > ### Developer and operator
  >
  > 74. As the developer, I want `pnpm dev` to work against `./mvnw spring-boot:run` with no extra setup, so that local work is quick.
  > 75. As the developer, I want API types generated from the dev backend's OpenAPI and committed, so that a contract drift breaks `pnpm typecheck`.
  > 76. As the developer, I want E2E runs that don't collide with old data and a reset script, so that tests are repeatable.
  > 77. As the developer, I want lint, typecheck and unit tests in CI on every push, so that regressions are caught early.
  > 78. As the operator, I want a `standalone` build that needs no runtime env vars, so that one image runs anywhere.
  > 79. As the operator, I want a docker-compose rehearsal with nginx, HTTPS, the prod backend profile and Postgres, so that I know the prod setup works before the EC2 phase.
  > 80. As the operator, I want a smoke test against the rehearsal on all three browser engines, so that cookies, CSRF, routing and HTTPS are proven together.
  > 81. As the operator, I want the backend image built without changing `../iterative-reflection-backend`, so that the frozen backend stays frozen.
- **Archived:** `SPEC.md` § Implementation Decisions → HISTORY.md, text below
  > ### Modules
  >
  > - **API client (deep module).** The only way the app talks to the backend. Callers ask for typed operations (based on the generated OpenAPI schema) and get back data or a single `ApiError` shape: `{status, detail, fieldErrors, requestId}`. Inside it hides: `credentials: 'include'`; copying `XSRF-TOKEN` into `X-XSRF-TOKEN` on POST/PUT/PATCH/DELETE; making sure the CSRF cookie exists before the first mutation (via `GET /api/me`); retrying once after a CSRF 403; parsing problem+json, including `errors[]` into per-field errors; reading `X-Request-Id`. It has two hooks the app layer plugs into: `onUnauthorized` (401 outside sign-in → session-expired redirect, R2.3) and `onForbidden` (unexpected 403 → refetch me and re-guard, R2.7).
  > - **Session module.** Owns the `/api/me` query and everything derived from it: role → home path, the role guard used by each portal layout (skeleton until the role is confirmed), the forced-password-change redirect, sign-out (clears the query cache), and a pure **safe-return-path** function: `(next, role) → path`. It only accepts same-site paths under the user's own role prefix, and otherwise returns the role home (R2.3, N2.5).
  > - **Query layer.** One set of query keys and hooks per resource (me, feed, experience, reflections, reflection questions, intake, counselor links, counselor dashboard, admin lists). Each mutation declares which keys it invalidates (R11.5). The reflections query (all pages at `size=100`) is shared by My Journey, review-mode detection (R4.5) and edit prefill (R5.4).
  > - **Journey model (pure).** `ReflectionView[] → {counts per verdict, average per dimension, filtered and sorted lists per tab}` (R6.2, R6.3). Also exposes `reflectionFor(careerId)` for review mode and prefill.
  > - **Reflection form model (pure).** Takes the active questions and a draft, and returns `canSubmit`, the client-side field errors, and the `SubmitRequest` payload (`answers` keyed by question key, plus `verdict`). Merges server `fieldErrors` back onto questions (R5.1, R5.2).
  > - **Experience viewer.** Renders the blocks (TEXT, VIDEO_EMBED, AUDIO_EMBED, IMAGE_URL, EXTERNAL_LINK) with sandboxed iframes and safe links. Handles paging, the "viewed" calls, resuming at `lastViewedPage`, and its mode: in-progress (abandon allowed, reflect on the last page) or review (free navigation, edit reflection).
  > - **Status-copy mapping.** Each page declares its copy per backend status (400/401/403/404/409/429/5xx), so raw backend text never shows (N5.2).
  > - **Shared UI.** shadcn/ui primitives, the portal shell (sidebar, user menu, collapsing at ≤1024 px), a paginated table bound to the backend's `{content, page: {size, number, totalElements, totalPages}}` shape, confirm dialog, skeletons, the retry panel and the 1–10 segmented control.
  > - **Deploy (root `deploy/`).** A compose file with four services: nginx, the Next `standalone` image, the backend (built with `spring-boot:build-image`, prod profile) and Postgres. Also an nginx config, `.env.example` (DB credentials, `ADMIN_EMAIL`, `ADMIN_PASSWORD`) and a README with the mkcert step.
  >
  > ### Architecture and contracts
  >
  > - Next.js 16 App Router, React 19 with the React Compiler, TypeScript, Tailwind + shadcn/ui, TanStack Query. Pages are client-rendered and have no server-side data fetching; the Node server only serves the app shell and sets headers.
  > - `output: 'standalone'`, Node 24 LTS, pnpm through corepack.
  > - **Same origin everywhere.** In dev, the Next rewrite sends `/api/*` to `BACKEND_URL` (default `http://localhost:8080`). In compose/prod, nginx sends `/api/*` to Spring (setting `X-Forwarded-For` and `X-Forwarded-Proto`) and `/*` to Next, on `https://localhost` with a mkcert certificate. The backend's CORS setting is never relied on.
  > - **Config.** `NEXT_PUBLIC_TERMS_VERSION` is fixed at build time (default `2026-11-18`). `BACKEND_URL` is only for the dev rewrite. The production server has no runtime env vars.
  > - **CSP** in `headers()`: `frame-src` limited to the backend's 8 `career.embed-hosts`, plus `object-src 'none'`, `base-uri 'self'`, `form-action 'self'` and `frame-ancestors 'none'`. No `script-src` nonces.
  > - **Auth.** The session lives only in the backend's HttpOnly cookie, which is `Secure` in prod. Nothing auth-related goes in web storage. Signup doesn't start a session, so the client signs in with the same credentials straight after a 201.
  > - **API gaps filled on the client.** The feed card lacks `lastViewedPage`, so the feed also fetches the experience (R3.2). The experience lacks a "reflected" flag, so review mode checks the reflections list (R4.5). There's no single-reflection GET, so the edit form prefills from the same list (R5.4). The concurrent-edit 409 is an optimistic-lock collision, and its copy says so (R5.6). Counselor names in the audit log come from the admin counselor list (R10.6).
  > - **Generated types.** `pnpm gen:api` reads the dev backend's `/v3/api-docs`, and its output is committed.
- **Archived:** `SPEC.md` § Testing Decisions → HISTORY.md, text below
  > **A good test** drives the public interface and checks what a user or caller observes: what's on screen, which request went out, and what error shape came back. It never checks internal state, hook calls or component structure. Tests target the highest seam that can observe the behavior.
  >
  > **Seams (three, highest first):**
  >
  > 1. **Browser against a real backend (Playwright).** This is the main seam. It's used for:
  >    - the per-role happy paths against the dev backend (N6.2), each also run keyboard-only (N3.2), with an axe scan of every page (N3.1);
  >    - one flow from a clean browser with no cookies (CSRF bootstrap);
  >    - the `e2e:smoke` suite against the compose rehearsal on Chromium, Firefox and WebKit (R12.5).
  >
  >    Dev runs use unique `e2e+<timestamp>@…` emails, and `pnpm e2e:reset` deletes `../iterative-reflection-backend/data`.
  > 2. **API client's public interface (Vitest, `fetch` stubbed).** Covers CSRF header on mutations, CSRF priming and a single retry, problem+json → `ApiError` including `fieldErrors` and `requestId`, and the 401/403 hooks firing.
  > 3. **Pure models (Vitest).** Covers journey stats and filters, the reflection form model (submit gating, payload shape, server-error merge) and the safe-return-path function (open-redirect cases).
  >
  > Components are not tested on their own: anything visual is covered by seam 1.
  >
  > **Prior art:** the frontend has no tests yet. The backend's HTTP-level black-box tests (the shared `HttpIntegrationTest` base and per-feature `*HttpTest` classes) set the style: drive the public API, assert observable results.
- **Archived:** `SPEC.md` § Out of Scope → HISTORY.md, text below
  > - Any change to `../iterative-reflection-backend` (code, config or Dockerfile). Gaps are filled on the client or cut (X1).
  > - Real save/bookmark for careers (X2), and a student view of their top interests or abandoned careers (X3).
  > - Analytics or tracking (X4), PWA/offline (X5), a marketing landing page (X6), mobile-first design (X7), draft autosave (X8), counselor student search (X9).
  > - Email change, account deletion, data export and admin password reset (X10), a content management UI (X11), i18n (X12), phase 2/3 features (X13).
  > - Deploying to a real host, and the final terms text. Both are open questions in `REQUIREMENTS.md`.
  > - A strict `script-src` CSP with nonces.
  > - E2E in CI (it needs the backend). CI runs lint, typecheck and unit tests only.
- **Archived:** `SPEC.md` § Further Notes → HISTORY.md, text below
  > - Stretch items S1–S4 (reflection version history, a celebratory "seen it all" screen, dark mode, "Forgot password?" help) come after the in-scope work.
  > - Check the CSRF cookie behavior of `csrf.spa()` against the running backend before writing the API client's priming logic: when `XSRF-TOKEN` is first issued, and whether it rotates on sign-in.
  > - The prod backend profile has no demo accounts. The compose rehearsal starts with only the bootstrap admin from `.env`, which is what the smoke test relies on.
  > - Login throttling is in memory and per IP. Through nginx the backend sees the real client IP because of `X-Forwarded-For`, so E2E sign-in failures from one machine count against one IP.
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
- **Archived:** `../SPEC-theme-presets.md` § User Stories (frontend parts: ### Accessibility, ### Admin activity, ### Choosing a theme (admin), ### Developer and operations, ### Seeing the theme (everyone)) → HISTORY.md, text below
  > ### Choosing a theme (admin)
  >
  > 1. As an admin, I want to choose the app's theme from a few curated presets, so that the app suits my school without me designing anything.
  > 2. As an admin, I want each preset to show its name, swatches and a small mock feed card in its own colors, so that I can judge how it will look on real screens before saving.
  > 3. As an admin, I want the mock card to show a primary button, YES/MAYBE/NO verdict chips and a progress bar, so that I see every kind of color the app uses.
  > 4. As an admin, I want choosing a radio to change only the mock cards and not the whole page, so that browsing presets doesn't disorient me.
  > 5. As an admin, I want the currently saved preset preselected when I open settings, so that I know what's active.
  > 6. As an admin, I want the Save button disabled until I pick a different preset, so that I can't make an accidental no-op save.
  > 7. As an admin, I want Save disabled while a save is in progress, so that I can't send it twice.
  > 8. As an admin, I want a success toast and my own page to re-theme immediately after saving, so that I know it worked without reloading.
  > 9. As an admin, I want a failed save to show an error toast and put the radio back on the saved preset, so that the card never claims a theme that isn't active.
  > 10. As an admin, I want to see "Last changed by <name> on <date>", so that I know who changed the look and when.
  > 11. As an admin, I want that line hidden when nobody has ever saved a theme, so that the card doesn't show an empty or misleading line.
  > 12. As an admin, I want only contrast-checked presets on offer, so that I can't accidentally make text unreadable for students.
  > 13. As an admin, I want presets that don't look like any well-known company's brand, so that the school's app isn't mistaken for something else.
  >
  > ### Seeing the theme (everyone)
  >
  > 14. As a student, I want the whole app in the school's chosen theme, so that it feels like one consistent product.
  > 15. As a signed-out student, I want the sign-in page already in the chosen theme, so that the identity starts at the first screen I see.
  > 16. As any user, I want `/terms` and `/change-password` in the theme too, so that no page looks out of place.
  > 17. As any user, I want pages never to flash Grove before switching to the real theme, so that loading looks clean.
  > 18. As any user, I want the app to keep working in Grove if the theme can't be loaded, so that a theme problem never blocks me.
  > 19. As any user in a private window where browser storage is blocked, I want the app to still load normally, so that storage restrictions don't break anything.
  > 20. As a student or counselor, I want no theme control in my settings, so that the shared identity stays consistent.
  > 21. As a signed-in user, I want a theme change to apply on my next full page load, so that I'm not re-themed in the middle of something.
  >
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
  > ### Accessibility
  >
  > 32. As a keyboard user, I want to move between presets with the arrow keys and select with Space, so that I can choose a theme without a mouse.
  > 33. As a screen-reader user, I want each preset announced by its name, so that I know which option I'm on.
  > 34. As a screen-reader user, I want the swatches and mock cards hidden, so that fake feed content isn't read out as real.
  > 35. As a screen-reader user, I want the save result announced while focus stays on Save, so that I know what happened without losing my place.
  > 36. As a low-vision user, I want every preset to meet WCAG AA text contrast, so that I can read the app whichever theme is chosen.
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
- **Archived:** `../SPEC-theme-presets.md` § Implementation Decisions (frontend parts: ### Admin activity tab (frontend), ### App theme card (frontend), ### Applying the theme (frontend), ### Carried-over verification, ### Presets (frontend)) → HISTORY.md, text below
  > ### Presets (frontend)
  >
  > - **Four presets, one slot contract.** `grove`, `harbor`, `plum` and `slate` each define all 15 slots from update 1: `background`, `surface`, `foreground`, `muted`, `muted-foreground`, `border`, `primary`, `primary-foreground`, `highlight`, `highlight-text`, `positive`, `positive-foreground`, `destructive`, `destructive-foreground`, `ring`.
  > - **Where the values live.** Grove stays the root default and is also addressable as `data-theme="grove"`. The other presets are `[data-theme="<id>"]` blocks in the global stylesheet, the only place raw color values may appear.
  > - **Personalities:**
  >   - **Harbor:** cool, steady (navy/teal family).
  >   - **Plum:** soft, creative (muted violet).
  >   - **Slate:** neutral, near-grayscale charcoal. The safe choice for conservative schools.
  > - **The rules stay the same for every preset:**
  >   - `highlight` is a fill only, never text.
  >   - Verdict colors come from the shared verdict mapping.
  >   - `destructive` stays a clear red.
  > - **The hex values are not decided yet.** Claude drafts a full slot set per preset that passes the contrast pairs. The developer picks the final values from the admin card's mock cards. This blocks the preset work, but not the backend or the theme plumbing.
  > - **Brand look-alike check:** recorded in the frontend decisions log before merge. For each preset it lists the `primary` + `highlight` pair, the nearest well-known brands with a similar pairing, and why the preset isn't a look-alike. Claude drafts it, and the developer signs it off.
  >
  > ### Applying the theme (frontend)
  >
  > - **A theme query in the root providers** reads the public theme endpoint and sets `data-theme` on `<html>` on every page, signed in or out. It's fetched once per full page load: no refetch on window focus, and no polling.
  > - **No flash.** A small inline script in the document head reads the last theme id from `localStorage` and sets `data-theme` before first paint. When the server value arrives, it overwrites both the attribute and the stored hint. The stored value is only a hint, never a source of truth, and it holds nothing auth-related (N2.1 still holds). The CSP has no `script-src`, so an inline first-party script is allowed.
  > - **Fallbacks.** These all mean `grove`, with no toast, no error copy and no retry panel:
  >   - a failed request;
  >   - an unknown id (the stored hint is replaced too);
  >   - `localStorage` throwing.
  > - **Propagation.** Other users see a new theme only on their next full page load. An open tab keeps its theme until reloaded.
  >
  > ### App theme card (frontend)
  >
  > - It plugs into the shared settings page as an admin-only card after Password, the same way the student's extra cards do.
  > - **Layout:** a native radio group. Each option shows the preset name (its accessible name), swatches and a mini mock feed card: a title, a primary Start button, YES/MAYBE/NO chips and a progress bar. The card has a scoped `data-theme`, so it draws in that preset while the page stays in the saved theme. Swatches and mock cards are `aria-hidden`.
  > - **Initial state:** comes from the admin theme endpoint, which also feeds the "Last changed" line.
  > - **Save:**
  >   - Disabled while the selection equals the saved preset, and while a save is pending.
  >   - On success: a toast, `<html data-theme>` and the stored hint update without a reload, and the theme queries are updated or invalidated.
  >   - On error: an error toast with the standard error copy, the radio reverts, and the page theme doesn't change. Focus stays on Save, and toasts use the existing announced toast region.
  > - **"Last changed by <display name> on <date>":** shown in local time, and hidden when `updatedAt` is null.
  >
  > ### Admin activity tab (frontend)
  >
  > - `/admin/audit` becomes two tabs: "Counselor views" (the existing log, unchanged) and "Admin activity". The tab is kept in the URL (`?tab=activity`).
  > - **Table:** the existing reusable paginated table, 20 per page, newest first.
  > - **Columns:** When (local time), Admin, Action, Details.
  > - **Details copy:**
  >   - "Theme: Grove → Harbor" (preset ids mapped to display names);
  >   - "Created counselor <email>";
  >   - "Deactivated counselor <email>";
  >   - "Reactivated counselor <email>".
  > - **Empty state:** "No admin activity yet."
  >
  > ### Carried-over verification
  >
  > These tickets ship in the same PR, and the PR doesn't merge until they're green:
  > - **Ticket 01:** a real GitHub Actions run of the root CI (frontend lint, typecheck and test, plus the backend verify).
  > - **Ticket 05:** following the deploy README, `https://localhost` serves the app on Postgres with Flyway content, and nginx sends `/api/*` to Spring with the forwarded headers.
  > - **Ticket 22:** `pnpm e2e:smoke` passes on Chromium, Firefox and WebKit.
  >
  > Afterwards, tick the ticket checkboxes and note anything that had to change in the decisions logs.
- **Archived:** `../SPEC-theme-presets.md` § Testing Decisions (frontend seams plus the shared bullets) → HISTORY.md, text below
  > - **What makes a good test:** it checks what a client or user can observe (status codes, bodies, later responses, visible text, roles, attributes on `<html>`, keyboard behavior), not internals. The token check stays the one deliberate exception on the frontend. The forced log-write failure is the one deliberate exception on the backend.
  > - **Frontend seam 1, Playwright e2e against the dev backend (the existing primary seam).** Extend the existing specs rather than adding files.
  >   - **Settings spec:**
  >     - The admin sees four presets with the saved one selected, and Save is disabled.
  >     - Selecting Harbor leaves `<html data-theme>` unchanged.
  >     - Save shows the toast, sets `data-theme="harbor"` and shows "Last changed by".
  >     - A failed save (forced by route interception) shows an error toast and reverts the radio.
  >     - Arrow keys and Space work.
  >     - Students and counselors have no theme card.
  >     - The test resets to `grove` afterwards.
  >   - **Admin audit spec:** the activity tab lists the theme change and a counselor creation, and `?tab=activity` survives a reload. The existing counselor-views assertions still pass.
  >   - **Sign-in/shell spec:**
  >     - After a save, a fresh signed-out context opens `/signin` with `data-theme="harbor"`.
  >     - No flash: with the theme request delayed, a reload already has the saved theme at DOMContentLoaded.
  >     - Fallbacks: an aborted request, an unknown id, and `localStorage` throwing (via an init script) all give `grove` with no error shown.
  >   - **Axe spec:** the existing scan also runs `/signin`, the feed and `/admin/settings` under each preset.
  > - **Frontend seam 2, the token check (existing).** Its preset list grows to all four. It already checks every AA pair, the MAYBE chip tint and the raw-color rule, and it fails if any preset is missing a slot. The Grove-values assertions stay.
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
- **D1:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: A `?mode=review` param was rejected because a bookmarked URL would lose it. Rejected: as stated in the why.
- **D2:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D3:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18), then retired: the source marks it superseded by the decision now in D27. Rejected: none stated.
- **D3 old text:** **The feed card also fetches the experience (R3.2):** the card lacks `lastViewedPage`. The GET has no side effects. _(Superseded: see "Feed card (ticket 09)", since the real card does carry `lastViewedPage`.)_
- **D4:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: Requests carry no version, so "changed in another tab" can't be promised. Rejected: none stated.
- **D5:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18), then retired: the source marks it superseded by the decision now in D21. Rejected: none stated.
- **D5 old text:** **CSRF bootstrap (R11.3):** `csrf.spa()` may not have issued `XSRF-TOKEN` before the first sign-in POST, and the token may rotate at login. The client primes it with `/api/me` and retries once on a CSRF 403. _(Superseded: see "Typed API client (ticket 02)" for the verified behaviour. The cookie is cleared, not rotated, and priming happens whenever it is missing.)_
- **D6:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: The backend enforces permissions anyway (N2.3). Rejected: none stated.
- **D7:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D8:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: Real text before any school pilot. Rejected: none stated.
- **D9:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D10:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D11:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D12:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: New terms mean new text, so a rebuild happens anyway. Rejected: none stated.
- **D13:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D14:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D15:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D16:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D17:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D18:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D19:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D20:** Recorded from `DECISIONS.md` § Gap review against the frozen backend (2026-11-18). Why: none stated. Rejected: none stated.
- **D21:** Recorded from `DECISIONS.md` § Typed API client (ticket 02, 2026-11-18). Why: Sign-in, sign-out and `PUT /api/me/password` clear the cookie instead of rotating it, so the next mutation has no token until another GET. The client therefore primes with `GET /api/me` whenever the cookie is missing before a mutation, not just the first one. Rejected: none stated.
- **D22:** Recorded from `DECISIONS.md` § Typed API client (ticket 02, 2026-11-18). Why: (`Access is denied.`). The client re-primes after a mutation 403 and retries once only if the token changed; otherwise it is a real denial and `onForbidden` fires. `onForbidden` also fires if the retry still returns 403. Rejected: none stated.
- **D23:** Recorded from `DECISIONS.md` § Typed API client (ticket 02, 2026-11-18). Why: none stated. Rejected: none stated.
- **D24:** Recorded from `DECISIONS.md` § Typed API client (ticket 02, 2026-11-18). Why: `pnpm dev` and Playwright default to port 5173. Other ports need the backend started with `--app.frontend-origin`. Rejected: none stated.
- **D25:** Recorded from `DECISIONS.md` § Typed API client (ticket 02, 2026-11-18). Why: with a custom `fetch` that holds the CSRF/error logic; errors are thrown as `ApiError` (network failure is `status: 0`). Rejected: none stated.
- **D26:** Recorded from `DECISIONS.md` § Typed API client (ticket 02, 2026-11-18). Why: none stated. Rejected: none stated.
- **D27:** Recorded from `DECISIONS.md` § Feed card (ticket 09). Why: One request, no loading flash of "Start". `queryKeys.experience(id)` is added for the career page ticket. Rejected: none stated.
- **D28:** Recorded from `DECISIONS.md` § Feed card (ticket 09). Why: none stated. Rejected: none stated.
- **D29:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: Slots: background, surface, foreground, muted, muted-foreground, border, primary, primary-foreground, highlight, highlight-text, positive, positive-foreground, destructive, destructive-foreground, ring. Components use slot names only; raw values live in `globals.css`, and `tokens.test.ts` guards both the AA pairs and the raw-color rule. Keep the slot names stable: update 2 presets must define every slot. Rejected: none stated.
- **D30:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: Leading with orange keeps Grove distinct. Rejected: none stated.
- **D31:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: It's neutral `muted`; red is kept for destructive actions and Denied. Rejected: none stated.
- **D32:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: It is used for bars and always paired with text; orange text uses `highlight-text`. Rejected: none stated.
- **D33:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: The chip therefore stacks `bg-surface` with a `highlight/10` gradient layer and a `highlight` border, so it reads about 4.8:1 wherever it sits. `tokens.test.ts` asserts highlight-text on that blended tint. (This replaces the earlier outlined-chip workaround.) The check also covers the `muted-foreground` pairs used by NO chips. Rejected: none stated.
- **D34:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: The outline is `foreground` on `background`/`surface`, asserted at 3:1 or better (WCAG 1.4.11). The outline is separate from the focus ring so both show. Rejected: none stated.
- **D35:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: A separate slot (Grove `#ffffff`) is added, with a contrast pair in the token check. Update 2 presets must define it. Rejected: none stated.
- **D36:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: none stated. Rejected: none stated.
- **D37:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: none stated. Rejected: none stated.
- **D38:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: none stated. Rejected: none stated.
- **D39:** Recorded from `DECISIONS.md` § Visual identity: Grove (update 1). Why: An "of N" total waits for update 3. Rejected: none stated.
- **D40:** Recorded from `DECISIONS.md` § Theme presets (update 2). Why: Each also passes the token check pairs and the MAYBE-chip tint check. Rejected: none stated.
  >
  >   | Preset | background | foreground | primary | highlight | highlight-text | positive (+ text) | muted / muted-foreground | border |
  >   |--------|-----------|-----------|---------|-----------|----------------|-------------------|--------------------------|--------|
  >   | grove (default) | `#edefeb` | `#121511` | `#315c3b` | `#e5c96b` | `#7f6716` | `#d6e4e8` (`#315c3b`) | `#e2e5df` / `#565c53` | `#d3d7d0` |
  >   | harbor | `#ebeff1` | `#10181d` | `#12344d` | `#3aa99f` | `#17716a` | `#efe5d2` (`#12344d`) | `#dfe5e8` / `#4f5d65` | `#ced7dc` |
  >   | plum | `#f1edf0` | `#1a1219` | `#63316b` | `#e9b96e` | `#916116` | `#e4e0ef` (`#63316b`) | `#e7e0e5` / `#5e5260` | `#dacfd7` |
  >   | slate | `#eeeff1` | `#15171a` | `#2b3038` | `#6f9fd8` | `#2f5f9a` | `#dfe8df` (`#2b3038`) | `#e2e4e7` / `#555a61` | `#d2d5da` |
  >
  >   `ring` equals `primary` in every preset; `primary-foreground` is white. Grove and Plum `primary` / `highlight` were chosen by the developer on 2026-11-20 (Grove `#315c3b` + `#e5c96b`, Plum `#63316b` + `#e9b96e`); their `highlight-text` values are the same hue darkened until they pass AA on the background, surface and MAYBE tint. The backend stores only the id, so palettes live in `globals.css` alone. The hex question in `REQUIREMENTS.md` is closed: these are the values.
- **D41:** Recorded from `DECISIONS.md` § Theme presets (update 2). Why: `applyTheme()` in `src/lib/theme/presets.ts` is the only place that sets `data-theme`. Rejected: none stated.
- **D42:** Recorded from `DECISIONS.md` § Theme presets (update 2). Why: The hint holds only a preset id, never anything auth-related, and unknown or blocked storage counts as no hint. Rejected: none stated.
- **D43:** Recorded from `DECISIONS.md` § Theme presets (update 2). Why: none stated. Rejected: none stated.
- **D44:** Recorded from `DECISIONS.md` § Theme presets (update 2). Why: Other users see it on their next full load; an open tab keeps its theme. Rejected: none stated.
- **D45:** Recorded from `DECISIONS.md` § Theme presets (update 2). Why: It now uses `bg-destructive text-destructive-foreground`, a pair the token check already asserts for all four presets. Rejected: none stated.

## 2026-11-29: Gap-fill after the restructure (N tags, Summary)

- **Status tags:** N6.1 and N6.5 `✅` (`pnpm test`: 219 passed, token check included). Every other N row that was `⬜` is `🔵`: built, with Playwright specs that weren't run this session. N5.3 stays `🟡` (brand check not signed off) and R1–R12 stay `🔵`. Rejected: running the full e2e suite now (the developer deferred it).
- **Summary Constraints:** added where `[B-…]` IDs point (`../iterative-reflection-backend/docs/REQUIREMENTS.md`), since that line was in the archived intro. Rejected: none stated.

## 2026-11-29: Restructured existing docs into the standard set (R25–R35, S9–S14, X22–X42, N7–N14, D59–D87, O5)

- **Placed:** `DECISIONS.md` § (intro) → REQUIREMENTS.md § Decisions (D59–D69); HISTORY.md (text below)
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
- **Placed:** `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build) → REQUIREMENTS.md § Decisions (D70–D87); HISTORY.md (text below)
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
  > _Last updated: 2026-11-20 (R35 built: settings module and admin activity log, update 2)_
  >
  > > Codebase status: R25–R34 are built (the backend was frozen after the MVP, and the frontend in `../iterative-reflection-frontend` was built against it). R35 is the only addition, made for the frontend's theme presets (frontend R37, update 2). Everything else stays frozen. The status column is omitted: R25–R34 and R35 are `✅ existing`. Differences in the R35 build: the `admin` module's first table is `admin_activity` (V20_1), `app_settings` is V19_1, and saving the current effective value (even `grove` with no row) is a no-op.
- **Placed:** `REQUIREMENTS.md` § Summary → REQUIREMENTS.md § Summary
- **Placed:** `REQUIREMENTS.md` § In-Scope → REQUIREMENTS.md § In-Scope; HISTORY.md (text not carried into REQUIREMENTS, below)
  > A new Spring Modulith module, `settings`, owns storage of app-wide settings and nothing else. Each setting is exposed through its own small typed service, so a future setting is a new service, not a schema change. The `admin` module owns a log of admin actions.
- **Placed:** `REQUIREMENTS.md` § Stretch → REQUIREMENTS.md § Stretch
- **Placed:** `REQUIREMENTS.md` § Out-of-Scope → REQUIREMENTS.md § Out-of-Scope; HISTORY.md (text not carried into REQUIREMENTS, below)
  > All of these are planned for **later phases** of the application, not dropped.
- **Placed:** `REQUIREMENTS.md` § Non-functional → REQUIREMENTS.md § Non-functional
- **Placed:** `REQUIREMENTS.md` § Open Questions → REQUIREMENTS.md § Open Questions
- **Archived:** `SPEC.md` § (intro) → HISTORY.md, text below
  > _Written 2026-11-18. Source of truth for requirement IDs: `REQUIREMENTS.md`. IDs in brackets (e.g. [R28.7]) point there._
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
  > Each module exposes a small public API (a service interface plus DTOs/events). Everything else lives in its `internal` package. Cross-module calls go only through those APIs or application events [N10.1, N10.2].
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
  > - Replacing a reflection's or the intake's contribution [R30.3, R31.4] is "delete that source's rows, insert new ones". This makes "no double counting" structural rather than arithmetic.
  > - Reflection delta = (mean of scale answers − `affinity.neutral-score`) / `affinity.scale` [R30.2]. Intake = `affinity.intake-boost` per selected interest tag. Abandon = `affinity.abandon-penalty` (default −0.5) per career tag [R30.7]. All of these are configuration properties [R30.6].
  > - The verdict doesn't affect affinity (X36). Tag changes on a career don't trigger recomputation (R30.8, X35).
  > - **Transactions:** the feed module applies affinity in a **synchronous, same-transaction** event listener for "reflection saved" and "intake saved", so a failure rolls back the reflection or intake too [R30.5, N9.2]. Async after-commit Modulith listeners must **not** be used for these.
  >
  > ### Feed behaviour
  >
  > - `next(student)`:
  >   1. If a stored in-progress card exists, and its career is still active and not reflected on, return it.
  >   2. Otherwise pick a candidate pool: unseen active careers, or, when none are left, active careers abandoned once [R28.8].
  >   3. Pick a card. When (reflections + abandons) mod `feed.exploration-every` equals the exploration position, pick at random (from an injectable, seedable random source). Otherwise pick the highest summed tag affinity, with ties broken by catalog default order [R28.4, R28.5].
  >   4. Store the picked card as in progress. If the pool is empty, return `{career: null, exhausted: true}`.
  > - Starting or requesting a different career while one is in progress returns 409 [R28.2].
  > - Abandon requires `lastViewedPage ≥ 1` (otherwise 409), records the abandon with its `lastViewedPage`, applies the penalty and clears the in-progress card.
  > - **Re-abandon (assumed; still listed as an open question in REQUIREMENTS.md):** abandoning a career that resurfaced is final. The career leaves the pool for good and the penalty applies again, so the feed always reaches `exhausted`.
  >
  > ### Schema (logical)
  >
  > - **users:** id, email (stored lower-cased, unique), password hash, display name, role, active, must-change-password, demo flag, age-verified-at, accepted terms version and accepted-at, created-at, optimistic version. No birthdate column [R25.13].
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
  > - All timestamps are UTC `TIMESTAMP WITH TIME ZONE` [N13.2]. All DDL and seed SQL must run on both H2 (PostgreSQL mode) and Postgres [R34.4].
  > - Content is read-only via the API and arrives only through Flyway migrations [R27.6]. Career seed content (≥20 careers, ≥5 clusters, plus the taxonomy) is generated after the career module exists, and the taxonomy is approved by the project owner before that migration is committed [R27.5, R34.2].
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
  >   - JSON bodies; errors as RFC 7807 problem+json with per-field errors and no internals [N9.1, N8.7].
  >   - Every list is pageable with `page`/`size` (default 20, max 100, clamped) and a defined default sort [N14].
  >   - Stale optimistic-lock writes return 409 [N9.4].
  >   - OpenAPI via springdoc in dev [N10.4].
  >
  > ### Security
  >
  > - Spring Security with sessions in Spring Session JDBC. The cookie is HttpOnly, SameSite=Lax and Secure in prod. Session IDs rotate on sign-in and on password change. Timeouts are 30 min idle and 12 h absolute [N8.1, N8.2].
  > - CSRF is on for state-changing requests. The frontend obtains the token through a cookie-to-header pattern [N8.3].
  > - CORS allows only the configured frontend origin [N8.4].
  > - Role rules: `/api/admin/**` is ADMIN only. `/api/counselor/**` is COUNSELOR only and GET-only, except the explicit allowlist (join-code rotation and the user's own password change). Student routes check ownership [N8.6, R32.4].
  > - The `mustChangePassword` gate is a filter that allows only `GET /api/me`, `PUT /api/me/password` and sign-out [R25.10].
  > - Rate limiting: in-memory, fixed 15-minute windows using an injectable clock. Login: the 6th failure per account or IP returns 429. Linking: the 11th failure per student returns 429 [N8.5, R26.6].
  > - Deactivating a user deletes their sessions from the session store. Deactivated users get the generic 401 at sign-in.
  > - Actuator: health is public. Prometheus and the other endpoints are ADMIN-only or not exposed in prod [N11.1].
  >
  > ### Configuration
  >
  > - **Properties:** `feed.exploration-every` (5), `affinity.neutral-score` (5.5), `affinity.scale` (4.5), `affinity.intake-boost` (0.5), `affinity.abandon-penalty` (−0.5).
  > - **Environment:** frontend origin, `ADMIN_EMAIL`/`ADMIN_PASSWORD`, and Postgres connection settings in the `prod` profile [N12.3].
  > - **Profiles:** `dev` runs on H2 with seed data and demo accounts flagged `demo` [R34.1].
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
  >   - The `ApplicationModules.verify()` boundary test [N10.1, N10.2].
  >   - At least one `@ApplicationModuleTest` per module [N10.3].
  >   - A pure unit test of the affinity formula, including tests with overridden properties [R30.2, R30.6].
  > - **Injected test seams:**
  >   - A replaceable `Clock` bean, which drives session timeouts and rate-limit windows without sleeping.
  >   - A seedable random source for the exploration slot [R28.4].
  >
  >   Both are ordinary beans overridden in tests, not test-only hooks in production code.
  > - **Rollback tests:** inside the HTTP-level tests, a module's public bean is replaced with one that throws (e.g. the affinity applier) to prove the reflection, intake or abandon is not saved [R30.5, N9.2].
  > - **Security tests:**
  >   - An ownership matrix: a student can't read another student, a counselor gets 403 on unlinked or revoked students, and non-admins get 403 on admin routes [N8.6].
  >   - A route-inventory test asserting that every counselor route is GET except the allowlist [R32.4].
  >   - A response-body check for the absence of stack traces and SQL [N8.7].
  > - **Concurrency:** two concurrent reflection submits for the same career result in one reflection and one affinity contribution [N9.4].
  > - **Seed and migration:** a test asserts the seed passes R27 validation (summary length, duration, ≥3 pages, ≥1 allowlisted embed, ≥2 taxonomy tags) and that restarting doesn't duplicate rows [R34.2, R34.3]. Postgres runs via Testcontainers only if S13 is picked up.
  > - **Performance:** a separate, non-CI check seeds 300 students × 20 reflections and verifies p95 < 300 ms overall and < 100 ms for the feed, with `-Xmx512m` [N7, N12.1].
  > - **Prior art:** none beyond the scaffold's context-load test. The first module's HTTP-level test becomes the pattern for the rest.
  > - **CI:** a GitHub Actions workflow runs `./mvnw verify` on Java 25 for every push and PR [N10.5].
- **Archived:** `SPEC.md` § Out of Scope → HISTORY.md, text below
  > Everything listed in `REQUIREMENTS.md` under Out-of-Scope (X22–X40) and Stretch (S9–S13) is out of scope for this spec. That includes:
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
  > - **FERPA / district data agreements** are assumed not required for this local phase. Revisit them before a real school pilot. Audit-log retention (X38) depends on that review.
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
  > _Written 2026-11-20. Status: **ready-for-agent**. This is the second of three planned updates: (1) visual identity and quality of life (shipped), (2) admin-selectable theme presets, (3) engagement features. It covers both the backend (`iterative-reflection-backend`, requirements B-R35) and the frontend (`iterative-reflection-frontend`, requirements R37). Both `REQUIREMENTS.md` files already list these requirements as new._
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
  > | `GET /api/admin/activity` | ADMIN | `page`, `size` (N14.1) | Paginated `{createdAt, adminName, action, detail}`, newest first |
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
  > - **Separate from the counselor-view audit log** (R32.6): those columns (counselor, student, allowed/denied) don't fit an admin action.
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
  >   - **One small `@ApplicationModuleTest` for `settings`** (N10.3 requires one per module): it asserts that `SettingChanged` is published on a change and not on a same-value save.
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
  > - **After this ships:** in both `REQUIREMENTS.md` files, mark R37 / B-R35 as existing. Record the preset values, the brand check and the best-effort logging decision in the decisions logs. Tick the carried-over ticket checkboxes.
- **D59:** Recorded from `DECISIONS.md` § (intro). Why: Seed data uses a single counselor. Rejected: none stated.
- **D60:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D61:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D62:** Recorded from `DECISIONS.md` § (intro). Why: Revisit before a real school pilot on EC2. Rejected: none stated.
- **D63:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D64:** Recorded from `DECISIONS.md` § (intro). Why: Applies a configurable penalty. Comes back after the unseen pool runs out. Doesn't count toward the intake trigger or pilot metric. Rejected: none stated.
- **D65:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D66:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D67:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D68:** Recorded from `DECISIONS.md` § (intro). Why: none stated. Rejected: none stated.
- **D69:** Recorded from `DECISIONS.md` § (intro). Why: Rate-limit counters stay in memory. Rejected: none stated.
- **D70:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: Every tag, clusters included, can be picked in the intake form. Rejected: none stated.
- **D71:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: Enforced by an ArchUnit test. Each module's root package stays its public API. Rejected: none stated.
- **D72:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: It's there because controllers may not touch repositories. Rejected: none stated.
- **D73:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: A student can act only on the in-progress card, plus careers they've already reflected on. Rejected: none stated.
- **D74:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D75:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D75 source text:** **Re-abandon is final (assumption, still open in REQUIREMENTS.md):** abandoning a resurfaced career removes it for good and applies the penalty again (penalty × 2).
- **D76:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D77:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D78:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: `./mvnw spring-boot:run` uses `dev` through the Maven plugin, so prod can't fall into dev with demo accounts. Rejected: none stated.
- **D79:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: Tests stay in memory. Rejected: none stated.
- **D80:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: The proxy must send `X-Forwarded-For`. Rejected: none stated.
- **D81:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D82:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D83:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D84:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: none stated. Rejected: none stated.
- **D85:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: Three videos are loose matches: Robotics Engineer, Marine Biologist and Small Business Owner. Rejected: none stated.
- **D86:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: Rows are written in their own transaction after the action commits (a `SettingChanged` AFTER_COMMIT listener for `THEME_CHANGED`; an after-commit hook in the admin counselor controller for the counselor actions). This deliberately differs from the same-transaction listener rule of `ReflectionSaved`/`IntakeSaved`: an audit row matters less than the admin action. The cost is a rare action with no row. Rejected: none stated.
- **D87:** Recorded from `DECISIONS.md` § Implementation decisions (2026-11-18, `spec/mvp` build). Why: It stays in `admin.internal`; `settings` has no dependency on `admin`, so the theme row is written by a listener on `settings.SettingChanged`. `app_settings` (V19_1) is generic key/JSON storage owned by `settings`, with `"key"` quoted because it is reserved in H2. Rejected: none stated.

## 2026-11-29: Gap-fill after the restructure (R31.5, N10.1, D75, O5, status tags, Summary)

- **Status tags:** set against the code. R25–R35 `✅` (`./mvnw verify`: 252 tests, 0 failures); N7.1, N7.2, N12.1 `🔵` (`perf/run-perf.sh` exists, not in CI, not run); N10.5 `🔵` (workflow exists, no GitHub run seen); every other N row `✅`. Rejected: none stated.
- **R31.5:** added. `GET /api/intake` was built (D76) with no row. `🔵`: the 200 path is tested, the 404 path isn't. Rejected: leaving it as D76 only.
- **N10.1:** module list matched to the code (no `student` module; `platform` added). Rejected: none stated.
- **N10.1 old text:** Modules: auth/identity, student, counselor, career, feed, reflection, intake, admin, settings, with later ones (guide, assignment) added without touching the existing internals. `settings` depends on no other feature module
- **D75:** made firm. The code implements it and `AbandonHttpTest` covers it, which answers O5. Rejected: keeping it an assumption.
- **D75 old text:** Re-abandon is final (assumed until O5 is answered): abandoning a resurfaced career removes it for good and applies the penalty again (penalty × 2).
- **O5:** closed. Answer: yes to both, a re-abandon is final and the penalty applies again (D75).
- **O5 old text:** Re-abandoning a resurfaced career (R28.8): if a student abandons a career that came back through R28.8, is it then permanently gone, and does the R30.7 penalty apply again? Recommendation: yes to both, so R28.6 can eventually return `exhausted: true`: the project owner decides; D75 assumes yes until then
- **Summary Constraints:** the frontend exists now. Rejected: none stated.
- **Summary Constraints old text:** **Constraints:** No deadline. Backend only: a REST API consumed by a Next.js + React frontend built afterward. Spring Boot modular monolith (Spring Modulith) with Spring Security. This phase runs locally on H2 with seed data. The later production target is a single AWS EC2 instance with Postgres, and it has to stay cost-efficient.
- **Project name:** docs titled "Iterative Reflection Backend" to match the folder, not the README's "Iterative Reflection MVP".

## 2026-12-03: Amended R11.6 (R11.6)

- **R11.6:** now: Loading and error states | criterion: Every data page shows a skeleton while loading. An unexpected error shows a retry panel: on a 5xx it shows the `X-Request-Id` value from the response for support; on a network failure (no response, so no ID) it says the server couldn't be reached and shows no ID. A network failure has no response, so no X-Request-Id exists to show; the built panel and its test already show a couldn't-reach-the-server message instead (found in phase 01 task 08).
- **R11.6 old text:** Loading and error states | criterion: Every data page shows a skeleton while loading. An unexpected error (5xx or network) shows a retry panel with the `X-Request-Id` value from the response for support

## 2026-12-03: Amended R2.3 (R2.3)

- **R2.3:** now: Expired session or 401 mid-use | criterion: Any 401 from the API on a protected page (a role prefix or `/change-password`) redirects to `/signin?next=<current path>` with the notice "Your session expired. Please sign in again." Open pages (`/signin`, `/terms`, the 404 page) never redirect on a 401. After sign-in the user returns to `next`, but only if it's a same-site path under their own role prefix. `mustChangePassword` (R2.4) takes priority over `next`. Open pages such as the 404 and /terms must not bounce signed-out visitors to sign-in with a session-expired notice; the 404 flashed and was replaced (found and fixed in phase 01 task 05).
- **R2.3 old text:** Expired session or 401 mid-use | criterion: Any 401 from the API (except on `/signin`) redirects to `/signin?next=<current path>` with the notice "Your session expired. Please sign in again." After sign-in the user returns to `next`, but only if it's a same-site path under their own role prefix. `mustChangePassword` (R2.4) takes priority over `next`

## 2026-12-03: Phase 01 Shell, auth and routing archived (R1, R2, R11)

- **R-ids closed:** R1, R2, R11
- **Decisions:** D6, D7, D8, D11, D12, D16, D18, D19, D21, D22, D23, D24, D25, D42
- **Notable choices:** Playwright checks ran on isolated per-worktree stacks (backend 81NN, Next 52NN, worktree-local H2) so tasks could run in parallel; R11.2 was rechecked on 5173 against the default backend in the review-fix pass; The 401 session-expired redirect skips open pages via isProtectedPath/underPrefix (task 05 bug fix; R2.3 amended to match); The N6.4 standalone-boot e2e skips unless pnpm build has run first; The CSP embed hosts are a literal in security-headers.spec with a parity test against the backend's career.embed-hosts (skipped without the backend checkout); Second review left 14 judgement findings open (test-helper duplication; standalone-boot skip; /terms and in-prefix 404 not asserted for the R2.3 open-page rule)
- **Branch:** phase/frontend-01-shell-auth-and-routing

## 2026-12-03: Decisions for phase 06 (D88, D89)

- **D88:** N7.1 is checked against every endpoint, so the perf check gains the 14 endpoints it doesn't drive (admin activity, admin and public theme settings, signup, password change, profile edit, link and unlink, join-code rotate, counselor create and deactivate/reactivate, intake edit and dismiss). Why: N7.1's criterion says every endpoint, and update 2 added endpoints after the last recorded perf table; made by to-phase-doc without the owner's review, following the row's wording. Rejected: counting the current endpoint set as enough (leaves update 2 unmeasured).
- **D89:** A required status check on `main` naming the backend `verify` job enforces N10.5, proved by a throwaway PR with a failing test that can't be merged, then closed. Why: a workflow alone reports failures but doesn't block a merge; made by to-phase-doc without the owner's review. Rejected: trusting reviewers to see the red check (not a block); also requiring the frontend job here (that's the frontend project's call).

## 2026-12-03: Phase 06 Verification close-out archived (R31.5)

- **R-ids closed:** R31.5
- **Decisions:** D76, D78, D81, D82, D84, D88, D89
- **Notable choices:** CI on Linux exposed a nanosecond-vs-microsecond timestamp bug (theme updatedAt changed on a no-op save); the app Clock now ticks in whole microseconds via platform.MicrosecondClock, judged in scope as forced by the failing required check; Task 04 done without gh: plain git pushes plus the GitHub web UI; ruleset 28723697 requires verify on main; throwaway PR #2 blocked, PRs #1/#2 closed unmerged, ci-check branches deleted; Perf route-coverage scan hardened (value=/path=, multiple paths, class-level prefixes) with a --self-test; README scopes 'every endpoint' to controller routes because Spring Security's POST /api/auth/signout isn't measured; N7 table re-recorded at bf8d275 (includes the Clock fix): worst API p95 114.0 ms (PUT /api/me/password), worst feed/next p95 5.3 ms, two back-to-back fresh-DB runs passed; run-perf.sh exit trap hardened to wait for the app (an app left running once could not be reproduced); Open judgement findings after the second review: SettingsModuleTest imports platform.MicrosecondClock despite settings' no-dependency note (tests unenforced); PerfCheck dead arg defaults, string-sentinel routes, duplicated parser loops, unclear text()/num() names; final MicrosecondClock refactor not yet run on GitHub CI (runs on the merge PR)
- **Branch:** phase/backend-02-verification-close-out

## 2026-12-04: Release 2 scoped with grill-requirements (R1.4, R2.1, R3.7, R6.1, R10.8, R14–R24, N3.6–N3.8, N4.3, N5.4, N6.7, S1–S3, S6, S7, X1, X3, X10, X13, X21, D46–D53, O2, O3, O4)

- **D46:** The backend is unfrozen for release 2 (backend D32). The release's features need new endpoints. Rejected: a scoped update, staying frozen.
- **D47:** Explore is the student home: 10 swipes unlock the feed for good, and Explore stays home afterwards. The owner wants a fast, low-commitment first step before the deeper reflection loop. Rejected: the feed as home after the unlock, the feed as home while a career is in progress.
- **D48:** Dark mode follows the system by default, with a Light/Dark/System toggle stored in `localStorage` only. A per-device preference needs no backend and doesn't conflict with the admin preset (X14). Rejected: system only, an admin-wide switch.
- **D49:** Phases 02 and 03 are verified before any release 2 work. Explore changes the feed and the student home, so building on unverified pages would break their tests mid-build. Rejected: verifying in parallel, folding verification into the new phases.
- **D50:** Terms, privacy and contact are static versioned pages, one checkbox, contact by email link. There's no email backend for a form. Rejected: a contact form with an admin inbox, privacy without acceptance.
- **D51:** Insights is a My Journey tab with no raw affinity numbers. A number like −0.7 is unhelpful to a student, and a tab keeps the nav small. Rejected: a separate `/student/insights` page.
- **D52:** Comparison is 2–3 reflected careers picked in My Journey. Only reflected careers have scores to compare. The owner chose scores, open answers, career facts and a chart. Rejected: comparing unreflected or swiped-only careers.
- **D53:** Swipe has button and arrow-key equivalents. Gesture-only input fails keyboard users and N3.2. Rejected: none.
- **O2 closed:** production is AWS behind CloudFront (backend D38); which runtime serves Next stays open as O3.
- **O3, O4:** opened: the frontend runtime behind CloudFront, and the real privacy text and contact address.
- **S1 old text:** **S1: Reflection version history**: a "See earlier versions" drawer on reviewed careers using `GET /api/careers/{id}/reflection/versions`. _Why stretch:_ the API exists, but the student loop works without it.
- **S2 old text:** **S2: Celebratory "seen it all" screen**: a summary of verdicts plus some celebration instead of the plain R3.4 empty state. _Why stretch:_ polish.
- **S3 old text:** **S3: Dark mode**: follow the system theme, as a `.dark` variant of each R13 preset's slots (no component changes). _Why stretch:_ not chosen as out, but not needed for the pilot.
- **X1 old text:** **X1: Backend changes beyond B-R11**: the `../iterative-reflection-backend` API is otherwise frozen. Other gaps (saved careers, student stats) are derived on the client or cut.
- **X3 old text:** **X3: Student view of top interests and abandoned careers**: only the counselor API exposes them. Needs a backend change (backend S4).
- **X10 old text:** **X10: Email change, account deletion, data export, admin password reset**: no API (backend X18, S2, S3).
- **X13 old text:** **X13: Phase 2/3 features (assignments, guides)**: later backend phases (backend X1–X3, S1).
- **R1.4 old text:** | R1.4 | Sign up with email, password, display name, birthdate, terms checkbox and an optional counselor code | A valid submit gets 201 from `POST /api/auth/signup`, then the app **automatically signs in** with the same credentials (signup doesn't start a session) and lands on `/student/feed` | `✅` |
- **R2.1 old text:** | R2.1 | Root and role homes | `/` redirects based on `GET /api/me`: 401 → `/signin`, STUDENT → `/student/feed`, COUNSELOR → `/counselor/students`, ADMIN → `/admin/metrics` | `✅` |
- **R6.1 old text:** | R6.1 | My Journey's data comes only from `GET /api/students/me/reflections` | The page fetches every page at `size=100` and computes everything client-side. My Journey calls no other endpoint (other pages, e.g. R4.5 and R5.4, may reuse the same query) | `🔵` |
- **O2 old text:** **O2:** Which production host: the same EC2 behind nginx, or another Node host? Either way `/api` must stay same-origin and served over HTTPS: picked with the backend's EC2 phase

## 2026-12-04: Decisions for phase 02 (D54, D55)

- **D54:** Lighthouse (N1.1) is a manual run on the standalone build, scores recorded in HISTORY. It's a one-off measurement for a pilot, the method is already known (cookie set in Playwright Chromium, Lighthouse attached with `--port`, `--disable-storage-reset`), and scores vary between machines, so a scripted gate would be flaky and CI doesn't run e2e anyway. Rejected: adding Lighthouse as a dev dependency with a scripted check.
- **D55:** The student-loop e2e specs run on all three Playwright engines against the dev backend in phase 02. N4.1 is checked here, and the dev session cookie isn't `Secure`, so WebKit works without HTTPS; axe, keyboard and layout checks are engine-independent enough to stay on Chromium, as they did when built. Rejected: Chromium only, leaving the other engines to phase 04's smoke run (it covers one flow, not every student page).

## 2026-12-04: Decisions for phase 03 (D56, D57, D58)

- **D56:** Phase 03 verifies R10.1–R10.7; R10.8 waits for release 2. R10.8 was added to R10 when release 2 was scoped and needs a new backend field ([B-R9.7]), and D49 puts verification before any release 2 work. Rejected: building R10.8 in phase 03, moving R10.8 to its own capability.
- **D57:** Phase 03 runs the axe sweep and keyboard-only paths for its own pages and fixes failures, but phase 02 moves the N3.1/N3.2 tags. The specs already cover every role, and splitting one N row's tag between two phases would make its roll-up ambiguous. Rejected: phase 03 owning N3.1/N3.2 for portal pages, skipping accessibility checks in phase 03.
- **D58:** Verification gaps are fixed in code, not by rewriting the requirement, unless the dev backend makes the criterion impossible (then amend). The rows are the spec the pilot was scoped against. Rejected: amending rows to match the built code, logging gaps for later.

## 2026-12-04: Phase 02 task 09 student performance measured (N1.1, N1.2)

- **N1.2:** `e2e/navigation-perf.spec.ts` against the dev backend (port 8209): student navigation samples 266, 28, 332, 31 ms, median 266 ms (budget 500 ms).
- **N1.1:** Lighthouse 12.8.2 desktop preset, performance category, on the production standalone build (`BACKEND_URL=http://localhost:8209 pnpm build`, served with `PORT=5309 pnpm start`, `.next/static` copied into `.next/standalone/.next/static`). `/signin` scored 100 (FCP 0.2 s, LCP 0.7 s, TBT 0 ms, CLS 0.005). `/student/feed`, signed in as `student1@demo.example` through a Playwright Chromium session Lighthouse attached to (`--port`, `--disable-storage-reset`), scored 100 (FCP 0.2 s, LCP 0.3 s, TBT 0 ms, CLS 0). No page needed a fix.
- **Method note:** the Playwright script must spawn Lighthouse asynchronously. A blocking `execFileSync` starves the Playwright-owned browser and Lighthouse hangs at 0% CPU.

## 2026-12-04: Release 2 scoped with grill-requirements (R25.14, R33.7, R36–R43, N7.3, N7.4, N8.8, N8.9, N9.3, N9.5, N12.4, S9, S11, S12, S15, S16, X22, X24, X33, X40, D90–D102, O6, O7)

- **D90:** Backend unfrozen for release 2. Explore, comparison, insights, guides, export and deletion all need new endpoints and tables, so a scoped "update 3" list would have been the whole release. Rejected: a scoped update like R35 (recommended at the time), staying frozen (would limit release 2 to client-only features).
- **D91:** A swipe nudges affinity by ±`affinity.swipe-nudge` (0.1) per tag; the career stays unseen. A swipe is a weak, quick signal, so it should only reorder the deep feed slightly. Rejected: a per-career rank boost only, left-swipe hides the career like an abandon.
- **D92:** The deck holds careers not swiped, reflected on or abandoned; one undo; a re-swipe replaces its nudge. Matches the no-double-counting rule of R30.3 and forgives a mis-swipe. Rejected: every unreflected career with final swipes, a fixed daily batch.
- **D93:** Only the admin deletes accounts. The owner wants deletions controlled centrally during the pilot. Rejected: student requests with admin approval (recommended), student self-deactivation.
- **D94:** Deactivate for 30 days, then hard delete; audit rows kept with a deleted-student placeholder. A restore window guards against mistakes, while the purge keeps an honest promise to minors; the anonymized audit trail still shows counselor access happened. Rejected: soft delete only, immediate hard delete, 14 days, deleting audit rows too.
- **D95:** Signup records an accepted privacy version beside the terms version; the pages are static and versioned. Chosen with the owner's request for contact, privacy and terms pages. Rejected: a stored contact form (needs an admin inbox), privacy pages without acceptance.
- **D96:** Production moves to AWS Lambda behind CloudFront, as the last phase after the features are built and tested. The owner wants cheaper early hosting than an always-on EC2 instance. Rejected: a spike before deciding (recommended), containers that scale to zero, keeping EC2 (X33).
- **D97:** Explore cards are their own seeded content. A cut-down page 1 would read as a truncated page, not a 30-second preview. Rejected: deriving the card from existing content.
- **D98:** The feed unlocks permanently at 10 swipes; existing reflectors and abandoners count as unlocked. The owner's design: Explore is the first step, then reflection. Grandfathering avoids locking out students already in the loop. Rejected: no grandfathering, a configurable count.
- **D99:** A linked counselor can download a student's export; the admin can't. The owner wants counselors to have the data they already see in one file. It's a GET, so the read-only rule (R32.4) holds, and it's audit-logged like R32.6. Rejected: an admin download (proposed).
- **D100:** Swipes are private to the student and their export, except the aggregate unlock rate. They are a weak signal that could mislead a counselor. Rejected: showing swipe counts on the counselor dashboard.
- **D101:** Hosting budget ≤ $20/month. The owner's figure for now. Rejected: ≤ $10/month (recommended), free tier only.
- **D102:** A content quality pass (R43) follows the release 2 features. The owner wants more and better seed data to improve both Explore and the reflection feed once the mechanics exist. The numbers in R43 were proposed in this session and are open to change. Rejected: none discussed.
- **O6, O7:** opened: the frontend runtime behind CloudFront, and where sessions and rate-limit counters live on Lambda (the owner leans DynamoDB). Both are deferred to the R42 deploy phase.
- **S9 old text:** **S9: Static guides (Phase 2 preview)**: read-only guide content such as the LinkedIn/networking guide, delivered as a Guide module. _Why stretch:_ it's cheap, read-only content, but the core loop doesn't need it.
- **S11 old text:** **S11: Student data export & account deletion**: a student downloads their data as JSON and can delete their account. _Why stretch:_ good privacy hygiene, but not required for a pilot.
- **S12 old text:** **S12: Student self-insight summary**: a student sees their own top tags and their YES/MAYBE/NO history. _Why stretch:_ useful for self-awareness, but secondary to the feed + reflection loop.
- **X22 old text:** **X22: Phase 2 assignments**: research-a-professional, interview assignments, reflect & iterate. _Later phase:_ next release after the career-feed loop is proven.
- **X24 old text:** **X24: "Assignments in progress" on the counselor dashboard**: _Later phase:_ depends on X22.
- **X33 old text:** **X33: AWS EC2 deployment + Postgres**: _Later phase:_ the next phase after the MVP. This phase keeps the app Postgres-ready (R34.4, N12).
- **X40 old text:** **X40: Student-visible "who viewed my data" log**: _Later phase:_ the audit rows (R32.6) already exist, so this is just an endpoint later.
- **N8.8 old text:** | N8.8 | Minors' data minimization | Only the fields in R25–R33 and R35 are stored (R35 holds no student data). The birthdate is used only for the age gate and never persisted (R25.13). No third-party tracking | `✅` |
- **N9.3 old text:** | N9.3 | Reflection history is never hard-deleted | Edits create new versions, and no endpoint deletes reflection history | `✅` |
- **N9.3:** reworded to allow the R41.4 account purge (D94); the tag stays `✅` because the existing behaviour and its test are unchanged.
- **N8.8:** reworded to add swipes and `acceptedPrivacyVersion`; tag moves to `🟡` until the new fields are checked.

## 2026-12-04: Decisions for phase 08 (D103, D104, D105, D106, D107)

- **D103:** Insights and comparison live in a new `insight` module with no tables, reading only the feed, reflection and career public APIs (R37.1, R38.1). Both are student read views built from other modules' data; one read-only module keeps feed and reflection focused on writes and avoids a reflection → feed dependency. Rejected: insights in feed and compare in reflection; a new public read API on reflection only.
- **D104:** Insights: top tags are those with affinity > 0 only (up to 5, ties by tag id); abandoned careers are every abandon row, as the counselor view lists them; score trends use each reflection's current version, grouped by question key and the UTC calendar month of `updatedAt`, unrounded (R37.1). A tag with negative affinity isn't an interest; the abandon list stays one source of truth with the counselor view; no student timezone is stored, so UTC; the question key is stable across question versions (R29.1); the frontend formats numbers. Rejected: all top-5 tags whatever the sign; local-time months; every reflection version; rounding in the API.
- **D105:** Compare takes `careerIds` comma-separated or repeated; duplicates count once, non-numeric ids return 400, the 400 checks run before the 409 check, careers come back in request order and a reflected career that is now retired is still compared (R38.1). Spring binds both forms for free; counting distinct ids makes `1,1` the 'fewer than 2' case; request order is what the student picked; history of a retired career is still the student's own reflection. Rejected: duplicates as 409; sorting by title; dropping retired careers.
- **D106:** Guides have their own tables in the `guide` module with a seeded display order; career exposes its content-block rules as public API and guide's own after-migrate check applies them plus slug, title, summary and page rules; guide pages use the experience's block shape (R39.1, R39.2). Guide content must not leak into the career catalog or its validator internals, but must obey the same embed allowlist (`career.embed-hosts`) so R27.3 has one implementation. Rejected: guide rows inside career tables; copying the validator into guide; moving block rules to platform.
- **D107:** Phase 08's Flyway migrations are numbered V40_n; before its branch merges, they must sort above every version already on `main`, or are renumbered (R39.1). Earlier migrations were numbered by phase 05 task; new phases need their own range, and phase 07 is written in parallel, so the merge-time check stops an out-of-order version on a migrated database (dev H2, prod). Rejected: continuing at V21_n (collides with a parallel phase); enabling Flyway outOfOrder.

## 2026-12-04: Decisions for phase 07 (D108, D109, D110, D111, D112, D113)

- **D108:** Swipes, deck, unlock and feed lock go in `feed`; explore card content goes in `career`. The nudge must go through feed's single affinity writer and the feed lock needs the unlock state, so a separate module would depend on feed while feed depends on it (a cycle); card content is catalog content like pages and is validated the same way. Rejected: a new `explore` module with provider interfaces both ways; storing cards in feed.
- **D109:** One explore state row per student holds the unlock time and the undoable career; `swipeCount` counts swiped careers. Unlock is permanent even after an undo, so it can't be derived from the live count; the 409 on a second undo needs a stored marker; counting careers, not swipe events, stops re-swipes from farming the unlock. Rejected: deriving unlock from the swipe count; soft-deleting undone swipes and counting all events.
- **D110:** An in-progress feed card also counts as unlocked. Students who opened a career before release 2 but haven't reflected or abandoned would otherwise be locked out mid-career, which is what D98's grandfathering is meant to prevent. Rejected: locking them until 10 swipes.
- **D111:** Swipe errors follow the feed's conventions: 404 for unknown or retired careers, 409 for state conflicts (reflected, abandoned, nothing to undo), 400 for a bad body. Rejected: silently accepting swipes on reflected or abandoned careers; 404 for an empty undo.
- **D112:** Response shapes are fixed so the frontend's Explore phase can build against them; `locked` is always present so the client reads one field, and card blocks reuse the experience's block shape so the frontend renders them with its existing block component. Rejected: omitting `locked` when unlocked; a separate card media/link shape.
- **D113:** Phase 07's migrations are numbered V30_n, matching phase 08's V40_n (D107), with the same merge-time check against `main`. Rejected: continuing at V21_n; enabling Flyway outOfOrder.

## 2026-12-04: Phase 07 Explore swipe deck and unlock archived (R36, R33.7)

- **R-ids closed:** R36, R33.7
- **Decisions:** D60, D71, D84, D85, D88, D91, D92, D97, D98, D100, D102, D108, D109, D110, D111, D112, D113
- **Notable choices:** Swipe with a bad direction on an unknown career returns 404, not 400: D111 ranks only 404 before 409, and 400 is checked last by choice; CareerSwiped event lives in feed.internal.domain with no production listener; it exists only so a test can force the swipe transaction to fail; Explore card media and bls.gov links are copied by SQL from each career's already-seeded blocks, not re-checked by hand; UNLOCK_THRESHOLD (10) sits on FeedCard because LayeredArchitectureTest bars controllers from domain; Direction is a dto enum for the same reason; One set-based unlock rule in ExploreUnlockService serves /api/me, the feed lock and the pilot-metrics aggregate; Perf seed: 300 students unlocked with 2 swipes each; explore next and swipe p95 1.9 ms, undo 1.4 ms, feed/next 6.0 ms
- **Branch:** phase/backend-03-explore-swipe-deck-and-unlock

## 2026-12-09: merge-docs merged iterative-reflection-backend/docs into docs/ with iterative-reflection-frontend/docs, IDs renumbered (R25–R43, N7–N14, S9–S16, X22–X42, D59–D113, O5–O7, phases 05–12)

- **Kept IDs:** iterative-reflection-frontend/docs kept its IDs; iterative-reflection-backend/docs's IDs and phase numbers moved to the next free numbers above them, so the merged set has no clashing ID.
- **R25:** was R1 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.1:** was R1.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.2:** was R1.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.3:** was R1.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.4:** was R1.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.5:** was R1.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.6:** was R1.6 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.7:** was R1.7 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.8:** was R1.8 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.9:** was R1.9 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.10:** was R1.10 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.11:** was R1.11 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.12:** was R1.12 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.13:** was R1.13 in iterative-reflection-backend/docs, moved to the next free number.
- **R25.14:** was R1.14 in iterative-reflection-backend/docs, moved to the next free number.
- **R26:** was R2 in iterative-reflection-backend/docs, moved to the next free number.
- **R26.1:** was R2.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R26.2:** was R2.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R26.3:** was R2.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R26.4:** was R2.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R26.5:** was R2.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R26.6:** was R2.6 in iterative-reflection-backend/docs, moved to the next free number.
- **R26.7:** was R2.7 in iterative-reflection-backend/docs, moved to the next free number.
- **R26.8:** was R2.8 in iterative-reflection-backend/docs, moved to the next free number.
- **R26.9:** was R2.9 in iterative-reflection-backend/docs, moved to the next free number.
- **R27:** was R3 in iterative-reflection-backend/docs, moved to the next free number.
- **R27.1:** was R3.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R27.2:** was R3.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R27.3:** was R3.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R27.4:** was R3.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R27.5:** was R3.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R27.6:** was R3.6 in iterative-reflection-backend/docs, moved to the next free number.
- **R27.7:** was R3.7 in iterative-reflection-backend/docs, moved to the next free number.
- **R27.8:** was R3.8 in iterative-reflection-backend/docs, moved to the next free number.
- **R28:** was R4 in iterative-reflection-backend/docs, moved to the next free number.
- **R28.1:** was R4.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R28.2:** was R4.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R28.3:** was R4.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R28.4:** was R4.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R28.5:** was R4.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R28.6:** was R4.6 in iterative-reflection-backend/docs, moved to the next free number.
- **R28.7:** was R4.7 in iterative-reflection-backend/docs, moved to the next free number.
- **R28.8:** was R4.8 in iterative-reflection-backend/docs, moved to the next free number.
- **R29:** was R5 in iterative-reflection-backend/docs, moved to the next free number.
- **R29.1:** was R5.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R29.2:** was R5.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R29.3:** was R5.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R29.4:** was R5.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R29.5:** was R5.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R29.6:** was R5.6 in iterative-reflection-backend/docs, moved to the next free number.
- **R29.7:** was R5.7 in iterative-reflection-backend/docs, moved to the next free number.
- **R30:** was R6 in iterative-reflection-backend/docs, moved to the next free number.
- **R30.1:** was R6.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R30.2:** was R6.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R30.3:** was R6.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R30.4:** was R6.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R30.5:** was R6.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R30.6:** was R6.6 in iterative-reflection-backend/docs, moved to the next free number.
- **R30.7:** was R6.7 in iterative-reflection-backend/docs, moved to the next free number.
- **R30.8:** was R6.8 in iterative-reflection-backend/docs, moved to the next free number.
- **R31:** was R7 in iterative-reflection-backend/docs, moved to the next free number.
- **R31.1:** was R7.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R31.2:** was R7.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R31.3:** was R7.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R31.4:** was R7.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R31.5:** was R7.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R32:** was R8 in iterative-reflection-backend/docs, moved to the next free number.
- **R32.1:** was R8.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R32.2:** was R8.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R32.3:** was R8.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R32.4:** was R8.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R32.5:** was R8.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R32.6:** was R8.6 in iterative-reflection-backend/docs, moved to the next free number.
- **R33:** was R9 in iterative-reflection-backend/docs, moved to the next free number.
- **R33.1:** was R9.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R33.2:** was R9.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R33.3:** was R9.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R33.4:** was R9.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R33.5:** was R9.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R33.6:** was R9.6 in iterative-reflection-backend/docs, moved to the next free number.
- **R33.7:** was R9.7 in iterative-reflection-backend/docs, moved to the next free number.
- **R34:** was R10 in iterative-reflection-backend/docs, moved to the next free number.
- **R34.1:** was R10.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R34.2:** was R10.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R34.3:** was R10.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R34.4:** was R10.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R35:** was R11 in iterative-reflection-backend/docs, moved to the next free number.
- **R35.1:** was R11.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R35.2:** was R11.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R35.3:** was R11.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R35.4:** was R11.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R35.5:** was R11.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R35.6:** was R11.6 in iterative-reflection-backend/docs, moved to the next free number.
- **R35.7:** was R11.7 in iterative-reflection-backend/docs, moved to the next free number.
- **R35.8:** was R11.8 in iterative-reflection-backend/docs, moved to the next free number.
- **R35.9:** was R11.9 in iterative-reflection-backend/docs, moved to the next free number.
- **R36:** was R12 in iterative-reflection-backend/docs, moved to the next free number.
- **R36.1:** was R12.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R36.2:** was R12.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R36.3:** was R12.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R36.4:** was R12.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R36.5:** was R12.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R36.6:** was R12.6 in iterative-reflection-backend/docs, moved to the next free number.
- **R36.7:** was R12.7 in iterative-reflection-backend/docs, moved to the next free number.
- **R37:** was R13 in iterative-reflection-backend/docs, moved to the next free number.
- **R37.1:** was R13.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R38:** was R14 in iterative-reflection-backend/docs, moved to the next free number.
- **R38.1:** was R14.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R39:** was R15 in iterative-reflection-backend/docs, moved to the next free number.
- **R39.1:** was R15.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R39.2:** was R15.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R40:** was R16 in iterative-reflection-backend/docs, moved to the next free number.
- **R40.1:** was R16.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R40.2:** was R16.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R40.3:** was R16.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R40.4:** was R16.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R41:** was R17 in iterative-reflection-backend/docs, moved to the next free number.
- **R41.1:** was R17.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R41.2:** was R17.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R41.3:** was R17.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R41.4:** was R17.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R41.5:** was R17.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R42:** was R18 in iterative-reflection-backend/docs, moved to the next free number.
- **R42.1:** was R18.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R42.2:** was R18.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R42.3:** was R18.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R42.4:** was R18.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R42.5:** was R18.5 in iterative-reflection-backend/docs, moved to the next free number.
- **R43:** was R19 in iterative-reflection-backend/docs, moved to the next free number.
- **R43.1:** was R19.1 in iterative-reflection-backend/docs, moved to the next free number.
- **R43.2:** was R19.2 in iterative-reflection-backend/docs, moved to the next free number.
- **R43.3:** was R19.3 in iterative-reflection-backend/docs, moved to the next free number.
- **R43.4:** was R19.4 in iterative-reflection-backend/docs, moved to the next free number.
- **R43.5:** was R19.5 in iterative-reflection-backend/docs, moved to the next free number.
- **N7:** was N1 in iterative-reflection-backend/docs, moved to the next free number.
- **N7.1:** was N1.1 in iterative-reflection-backend/docs, moved to the next free number.
- **N7.2:** was N1.2 in iterative-reflection-backend/docs, moved to the next free number.
- **N7.3:** was N1.3 in iterative-reflection-backend/docs, moved to the next free number.
- **N7.4:** was N1.4 in iterative-reflection-backend/docs, moved to the next free number.
- **N8:** was N2 in iterative-reflection-backend/docs, moved to the next free number.
- **N8.1:** was N2.1 in iterative-reflection-backend/docs, moved to the next free number.
- **N8.2:** was N2.2 in iterative-reflection-backend/docs, moved to the next free number.
- **N8.3:** was N2.3 in iterative-reflection-backend/docs, moved to the next free number.
- **N8.4:** was N2.4 in iterative-reflection-backend/docs, moved to the next free number.
- **N8.5:** was N2.5 in iterative-reflection-backend/docs, moved to the next free number.
- **N8.6:** was N2.6 in iterative-reflection-backend/docs, moved to the next free number.
- **N8.7:** was N2.7 in iterative-reflection-backend/docs, moved to the next free number.
- **N8.8:** was N2.8 in iterative-reflection-backend/docs, moved to the next free number.
- **N8.9:** was N2.9 in iterative-reflection-backend/docs, moved to the next free number.
- **N9:** was N3 in iterative-reflection-backend/docs, moved to the next free number.
- **N9.1:** was N3.1 in iterative-reflection-backend/docs, moved to the next free number.
- **N9.2:** was N3.2 in iterative-reflection-backend/docs, moved to the next free number.
- **N9.3:** was N3.3 in iterative-reflection-backend/docs, moved to the next free number.
- **N9.4:** was N3.4 in iterative-reflection-backend/docs, moved to the next free number.
- **N9.5:** was N3.5 in iterative-reflection-backend/docs, moved to the next free number.
- **N10:** was N4 in iterative-reflection-backend/docs, moved to the next free number.
- **N10.1:** was N4.1 in iterative-reflection-backend/docs, moved to the next free number.
- **N10.2:** was N4.2 in iterative-reflection-backend/docs, moved to the next free number.
- **N10.3:** was N4.3 in iterative-reflection-backend/docs, moved to the next free number.
- **N10.4:** was N4.4 in iterative-reflection-backend/docs, moved to the next free number.
- **N10.5:** was N4.5 in iterative-reflection-backend/docs, moved to the next free number.
- **N11:** was N5 in iterative-reflection-backend/docs, moved to the next free number.
- **N11.1:** was N5.1 in iterative-reflection-backend/docs, moved to the next free number.
- **N11.2:** was N5.2 in iterative-reflection-backend/docs, moved to the next free number.
- **N11.3:** was N5.3 in iterative-reflection-backend/docs, moved to the next free number.
- **N12:** was N6 in iterative-reflection-backend/docs, moved to the next free number.
- **N12.1:** was N6.1 in iterative-reflection-backend/docs, moved to the next free number.
- **N12.2:** was N6.2 in iterative-reflection-backend/docs, moved to the next free number.
- **N12.3:** was N6.3 in iterative-reflection-backend/docs, moved to the next free number.
- **N12.4:** was N6.4 in iterative-reflection-backend/docs, moved to the next free number.
- **N13:** was N7 in iterative-reflection-backend/docs, moved to the next free number.
- **N13.1:** was N7.1 in iterative-reflection-backend/docs, moved to the next free number.
- **N13.2:** was N7.2 in iterative-reflection-backend/docs, moved to the next free number.
- **N14:** was N8 in iterative-reflection-backend/docs, moved to the next free number.
- **N14.1:** was N8.1 in iterative-reflection-backend/docs, moved to the next free number.
- **N14.2:** was N8.2 in iterative-reflection-backend/docs, moved to the next free number.
- **S9:** was S1 in iterative-reflection-backend/docs, moved to the next free number.
- **S10:** was S2 in iterative-reflection-backend/docs, moved to the next free number.
- **S11:** was S3 in iterative-reflection-backend/docs, moved to the next free number.
- **S12:** was S4 in iterative-reflection-backend/docs, moved to the next free number.
- **S13:** was S5 in iterative-reflection-backend/docs, moved to the next free number.
- **S14:** was S6 in iterative-reflection-backend/docs, moved to the next free number.
- **S15:** was S7 in iterative-reflection-backend/docs, moved to the next free number.
- **S16:** was S8 in iterative-reflection-backend/docs, moved to the next free number.
- **X22:** was X1 in iterative-reflection-backend/docs, moved to the next free number.
- **X23:** was X2 in iterative-reflection-backend/docs, moved to the next free number.
- **X24:** was X3 in iterative-reflection-backend/docs, moved to the next free number.
- **X25:** was X4 in iterative-reflection-backend/docs, moved to the next free number.
- **X26:** was X5 in iterative-reflection-backend/docs, moved to the next free number.
- **X27:** was X6 in iterative-reflection-backend/docs, moved to the next free number.
- **X28:** was X7 in iterative-reflection-backend/docs, moved to the next free number.
- **X29:** was X8 in iterative-reflection-backend/docs, moved to the next free number.
- **X30:** was X9 in iterative-reflection-backend/docs, moved to the next free number.
- **X31:** was X10 in iterative-reflection-backend/docs, moved to the next free number.
- **X32:** was X11 in iterative-reflection-backend/docs, moved to the next free number.
- **X33:** was X12 in iterative-reflection-backend/docs, moved to the next free number.
- **X34:** was X13 in iterative-reflection-backend/docs, moved to the next free number.
- **X35:** was X14 in iterative-reflection-backend/docs, moved to the next free number.
- **X36:** was X15 in iterative-reflection-backend/docs, moved to the next free number.
- **X37:** was X16 in iterative-reflection-backend/docs, moved to the next free number.
- **X38:** was X17 in iterative-reflection-backend/docs, moved to the next free number.
- **X39:** was X18 in iterative-reflection-backend/docs, moved to the next free number.
- **X40:** was X19 in iterative-reflection-backend/docs, moved to the next free number.
- **X41:** was X20 in iterative-reflection-backend/docs, moved to the next free number.
- **X42:** was X21 in iterative-reflection-backend/docs, moved to the next free number.
- **D59:** was D1 in iterative-reflection-backend/docs, moved to the next free number.
- **D60:** was D2 in iterative-reflection-backend/docs, moved to the next free number.
- **D61:** was D3 in iterative-reflection-backend/docs, moved to the next free number.
- **D62:** was D4 in iterative-reflection-backend/docs, moved to the next free number.
- **D63:** was D5 in iterative-reflection-backend/docs, moved to the next free number.
- **D64:** was D6 in iterative-reflection-backend/docs, moved to the next free number.
- **D65:** was D7 in iterative-reflection-backend/docs, moved to the next free number.
- **D66:** was D8 in iterative-reflection-backend/docs, moved to the next free number.
- **D67:** was D9 in iterative-reflection-backend/docs, moved to the next free number.
- **D68:** was D10 in iterative-reflection-backend/docs, moved to the next free number.
- **D69:** was D11 in iterative-reflection-backend/docs, moved to the next free number.
- **D70:** was D12 in iterative-reflection-backend/docs, moved to the next free number.
- **D71:** was D13 in iterative-reflection-backend/docs, moved to the next free number.
- **D72:** was D14 in iterative-reflection-backend/docs, moved to the next free number.
- **D73:** was D15 in iterative-reflection-backend/docs, moved to the next free number.
- **D74:** was D16 in iterative-reflection-backend/docs, moved to the next free number.
- **D75:** was D17 in iterative-reflection-backend/docs, moved to the next free number.
- **D76:** was D18 in iterative-reflection-backend/docs, moved to the next free number.
- **D77:** was D19 in iterative-reflection-backend/docs, moved to the next free number.
- **D78:** was D20 in iterative-reflection-backend/docs, moved to the next free number.
- **D79:** was D21 in iterative-reflection-backend/docs, moved to the next free number.
- **D80:** was D22 in iterative-reflection-backend/docs, moved to the next free number.
- **D81:** was D23 in iterative-reflection-backend/docs, moved to the next free number.
- **D82:** was D24 in iterative-reflection-backend/docs, moved to the next free number.
- **D83:** was D25 in iterative-reflection-backend/docs, moved to the next free number.
- **D84:** was D26 in iterative-reflection-backend/docs, moved to the next free number.
- **D85:** was D27 in iterative-reflection-backend/docs, moved to the next free number.
- **D86:** was D28 in iterative-reflection-backend/docs, moved to the next free number.
- **D87:** was D29 in iterative-reflection-backend/docs, moved to the next free number.
- **D88:** was D30 in iterative-reflection-backend/docs, moved to the next free number.
- **D89:** was D31 in iterative-reflection-backend/docs, moved to the next free number.
- **D90:** was D32 in iterative-reflection-backend/docs, moved to the next free number.
- **D91:** was D33 in iterative-reflection-backend/docs, moved to the next free number.
- **D92:** was D34 in iterative-reflection-backend/docs, moved to the next free number.
- **D93:** was D35 in iterative-reflection-backend/docs, moved to the next free number.
- **D94:** was D36 in iterative-reflection-backend/docs, moved to the next free number.
- **D95:** was D37 in iterative-reflection-backend/docs, moved to the next free number.
- **D96:** was D38 in iterative-reflection-backend/docs, moved to the next free number.
- **D97:** was D39 in iterative-reflection-backend/docs, moved to the next free number.
- **D98:** was D40 in iterative-reflection-backend/docs, moved to the next free number.
- **D99:** was D41 in iterative-reflection-backend/docs, moved to the next free number.
- **D100:** was D42 in iterative-reflection-backend/docs, moved to the next free number.
- **D101:** was D43 in iterative-reflection-backend/docs, moved to the next free number.
- **D102:** was D44 in iterative-reflection-backend/docs, moved to the next free number.
- **D103:** was D45 in iterative-reflection-backend/docs, moved to the next free number.
- **D104:** was D46 in iterative-reflection-backend/docs, moved to the next free number.
- **D105:** was D47 in iterative-reflection-backend/docs, moved to the next free number.
- **D106:** was D48 in iterative-reflection-backend/docs, moved to the next free number.
- **D107:** was D49 in iterative-reflection-backend/docs, moved to the next free number.
- **D108:** was D50 in iterative-reflection-backend/docs, moved to the next free number.
- **D109:** was D51 in iterative-reflection-backend/docs, moved to the next free number.
- **D110:** was D52 in iterative-reflection-backend/docs, moved to the next free number.
- **D111:** was D53 in iterative-reflection-backend/docs, moved to the next free number.
- **D112:** was D54 in iterative-reflection-backend/docs, moved to the next free number.
- **D113:** was D55 in iterative-reflection-backend/docs, moved to the next free number.
- **O5:** was O1 in iterative-reflection-backend/docs, moved to the next free number.
- **O6:** was O2 in iterative-reflection-backend/docs, moved to the next free number.
- **O7:** was O3 in iterative-reflection-backend/docs, moved to the next free number.
- **Phase 05:** was phase 01 in iterative-reflection-backend/docs, moved to the next free number.
- **Phase 06:** was phase 02 in iterative-reflection-backend/docs, moved to the next free number.
- **Phase 07:** was phase 03 in iterative-reflection-backend/docs, moved to the next free number.
- **Phase 08:** was phase 04 in iterative-reflection-backend/docs, moved to the next free number.
- **Phase 09:** was phase 05 in iterative-reflection-backend/docs, moved to the next free number.
- **Phase 10:** was phase 07 in iterative-reflection-backend/docs, moved to the next free number.
- **Phase 11:** was phase 08 in iterative-reflection-backend/docs, moved to the next free number.
- **Phase 12:** was phase 09 in iterative-reflection-backend/docs, moved to the next free number.

## 2026-12-09: Decisions for phase 13 (D114, D115, D116, D117, D118, D119, D120, D121, D122)

- **D114:** Phase 13's frontend screens are verified by hand on a local deployment, with no new Playwright specs. The developer chose to check the UI personally. Rejected: Playwright e2e against the dev backend for every screen, and running the D55 three-engine split.
- **D115:** Phase 13 numbers its migrations V40_n for features and V41_n for content. Phase 08, which D107 covered, was merged into 13, and the content pass is kept in its own range. Rejected: one V40_n range for everything.
- **D116:** Exports are fetched and saved from a blob. This lets a 403 show the R9.5 copy in the page. Rejected: a plain link, where an error lands on a raw response page.
- **D117:** The purge has no schedule in phase 13. Scheduling belongs to the Lambda move (R42.4). Rejected: a Spring `@Scheduled` cron in the meantime.
- **D118:** The drag gesture uses hand-written Pointer Events. This adds no dependency. Rejected: a gesture library.
- **D119:** R13.10 moves to phase 14. Its CI, rehearsal and smoke runs belong with the deployment work. Rejected: running the rehearsal at the end of phase 13.
- **D120:** The link check is a tagged JUnit test run by hand. It checks the content as migrated and reuses the allowlist config. Rejected: a standalone script that parses the seed SQL.
- **D121:** Exports and the access log go in a new `privacy` module. This follows D103's insight pattern and keeps `identity` from depending on most other modules. Rejected: assembling the export in `identity`.
- **D122:** The purge calls each owning module's public delete operation from `admin`, inside one transaction per student. Direct calls make the order and the single transaction explicit (N9.5). Rejected: a synchronous `StudentPurging` event with a listener per module.

## 2026-12-09: R43.4 hook checklist (phase 13 task 23)

Drafted for the project owner's sign-off. A hook passes only if all six hold:

1. It is at most 2 sentences and at most 40 words.
2. It starts with "You" and names the work itself, with no opening question and no "imagine" prompt.
3. It names at least two concrete things the person does in a typical day (verb plus object).
4. It has no salary, pay or prestige framing, and no "dream job" claims.
5. It uses plain words a 15-year-old knows, with no jargon.
6. It makes no promise about the job that the experience pages don't back up.

Applied: V41_30 rewrites all 41 hooks to meet it; `SeedContentTest` checks items 1, 2 and 4 on every seed hook. Items 3, 5 and 6 are by hand. Sign-off: pending, left for the project owner.

## 2026-12-09: Phase 13 by-hand e2e run, and phase 15 Refinement added

The developer ran the app locally from `main` and checked phase 13 by hand (D114).

- **Passed:** 01 (Explore lands first), 02 (swiping works on touch; the desktop animation is weak, so it moves to refinement), 03 (undo and the n-of-10 bar), 05 (counselor portal), 07 (privacy, contact, footer, signup checkbox), 08 (Insights), 09 (Compare), 10 (celebration and earlier versions), 11 (guides), 12 (counselor code at signup, consent, access log), 13 (student export), 14 (counselor export), 15 (admin student list), 19 (dark mode), 20 (themes; "passes mostly") and 24 (bls.gov links; "passes mostly").
- **Failed:** 06, where R10.1's admin metrics show no data and R10.2's From/To filter doesn't work and should have a default range (deactivating and reactivating a counselor works). 16, where R21.2 deactivating a student shows "couldn't deactivate account, please try again".
- **Not tested:** 17 (nothing triggers the purge, and the "Deleted student #id (automatic)" label was never built), 18 (needs 16), 23 (hook sign-off) and 25 (acceptance).

The developer chose to close phase 13 with what passed and add **phase 15: Refinement** between 13 and 14. The failed and untested tasks (06, 16, 17, 18, 23, 25) move into it with their numbers, along with the desktop swipe animation and an upgraded UI. Before 15's phase doc there are two prototyping rounds, mobile first, then desktop. 14 now waits on 15. Rejected: keeping 13 open until the failures were fixed.

## 2026-12-25: Prototype visual-identity settled D123 and D124 (D123, D124)

- **D123:** the mobile look is P3 "Pearl Native", with "Fade & shrink" for the Explore swipe. The developer liked Liquid Glass in the Pearl palette, asked for versions with glass used only as far as a standard newer iOS app does, and picked the most restrained one. Page, verdict, celebration, list and tab animations stay open. Rejected: Futuristic EdTech, Editorial Journal, Minimalist and Maximalist (first round); P1 Original, P2 Standard, P4 Soft and P5 Mono (second round); the Fling, 3D flip and no-animation swipes. Prototype: `iterative-reflection-mobile-frontend/prototypes/visual-identity/` (gitignored; `./run.sh P3`).
- **D124:** the mobile version covers the student portal only. The developer said that is all it needs. Rejected: carrying over the counselor and admin portals, which the prototype also mocked up.

## 2026-12-25: The mobile app will be React Native (D125)

- **D125:** the mobile app is React Native. The developer wants one cross-platform app. The SwiftUI prototype only settled the look (D123). X28 still keeps building the app in a later phase. Rejected: a SwiftUI app, which runs on Apple devices only, and treating the mobile web pages as the mobile version.

## 2026-12-25: Prototype visual-identity settled the Android look (D126)

- **D126:** Android gets P3A "Android Material". The developer needs a version without liquid glass for Android users and picked the one that follows Android's own conventions. Rejected: P3B "Android Matched", the P3 layout with solid bars in place of glass. Prototype: `iterative-reflection-mobile-frontend/prototypes/visual-identity/` (gitignored; `./run.sh P3A`), previewed only in the iPhone simulator.

## 2026-12-25: Prototype web-identity settled the web look (D127)

- **D127:** the web look is W3 "Pearl Reader", picked by the developer after comparing four layouts in the Pearl colors chosen for mobile. No reason was given. Rejected: W1 "Pearl Sidebar", W2 "Pearl Split" and W4 "Pearl Overview". It differs from R11.1 and N4.2 (left sidebar) and from R13.1 and D29 (theme presets), which are not amended yet. Prototype: `iterative-reflection-frontend/src/prototypes/web-identity/` (gitignored; `pnpm dev`, then `/prototype/web-identity?variant=W3`).
