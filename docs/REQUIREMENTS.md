# Iterative Reflection Frontend: Requirements

_Last updated: 2026-12-25_

## Summary

**Problem:** The Spring Boot API for the career-discovery loop is done, but there's nothing a student, counselor or admin can actually use. Students need a web app to work through one career at a time and reflect on it. Counselors need a read-only view of the students linked to them. Admins need a way to onboard counselors and track pilot success.
**Users:** High-school students (13+), mostly on school Chromebooks or laptops. Counselors and one admin, on desktop.
**Success looks like:** A student can go from sign-up through 3 reflections, the intake prompt, and seeing YES/MAYBE careers in My Journey, with no help and no dead ends. A counselor can see that student's detail. An admin can create that counselor and read the pilot metrics. All three are covered by Playwright e2e tests against the dev backend. Release 2 (R14–R24): a new student lands on Explore, unlocks the reflection feed after 10 swipes, and can compare reflected careers; ≥60% of students reach the unlock and ≥30% of students with ≥3 reflections open a comparison (backend success line).
**Constraints:** Solo developer, no deadline. Runs locally, and is deploy-ready: a Node `standalone` build plus a local docker-compose rehearsal of prod (R12). Next.js 16 App Router + React 19 + TypeScript, Tailwind + shadcn/ui, TanStack Query. The backend is unfrozen for release 2 (D46): new endpoints come from its R12–R18. Phases 02/03 are verified before any release 2 work starts (D49). Production is AWS behind CloudFront ([B-R18]) within ≤ $20/month ([B-N6.4]). Desktop-first for every portal. IDs like [B-R4.7] point to `../iterative-reflection-backend/docs/REQUIREMENTS.md`. Visual identity: curious, supportive, grounded. Minimal: color is an accent, never the main event, and no palette may resemble a specific company's brand. Update 2 success: the admin switches to `harbor`, and a student's next page load (sign-in included) is harbor with no Grove flash, every preset passes AA, and the brand check is recorded.

**Status tags:** `⬜` new · `🟡` partial · `🔵` built, not verified · `✅` verified.

**Problem:** Students don't know what careers fit them, and school counselors (≈1:328 ratio) can't give individualized guidance. Students need a self-directed way to test careers against their own interests, values and lifestyle, and counselors need a summary of that self-discovery so they can step in with real opportunities.
**Users:** High-school students (13+) who work through immersive career "experiences" on their own and reflect on each one. Before that they swipe through short Explore cards, which unlock the reflection feed (R36). Counselors get a read-only view of the students who linked to them. A minimal admin manages counselor accounts and student account deletions.
**Success looks like:** In a pilot of 15–300 students, ≥60% of signed-up students reflect on ≥3 careers and ≥20% complete the intake form (measured by R33.5). Each student narrows down at least one career at a time with a Yes/Maybe/No verdict. Release 2 (R36–R42): ≥60% of signed-up students reach the 10-swipe unlock (R33.7), and ≥30% of students with ≥3 reflections open a comparison at least once.
**Constraints:** No deadline. Backend only: a REST API consumed by the Next.js frontend in `../iterative-reflection-frontend`. Unfrozen for release 2 (D90): new capabilities R36–R42 are added freely, and existing behaviour changes only through these rows. Spring Boot modular monolith (Spring Modulith) with Spring Security. Runs locally on H2 with seed data. Production is AWS Lambda behind CloudFront (D96, R42), re-architected only after the release 2 features are built and verified, within ≤ $20/month (N12.4).

## In-Scope

### R1: Sign in / Sign up page (`/signin`) `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R1.1 | One route with two tabs, Sign in and Sign up. `?mode=signup` opens the Sign up tab | `/signin?mode=signup` loads with Sign up selected. Switching tabs updates the URL without a full reload | `✅` |
| R1.2 | Sign in with email + password for every role | Valid demo credentials (`POST /api/auth/signin`) land the user on their role's home (R2.1). A 401 shows the single generic message "Email or password is incorrect." with no hint about which one | `✅` |
| R1.3 | Sign-in throttling is surfaced | A 429 shows "Too many attempts. Try again in 15 minutes." and the submit button stays enabled | `✅` |
| R1.4 | Sign up with email, password, display name, birthdate, terms checkbox and an optional counselor code | A valid submit gets 201 from `POST /api/auth/signup`, then the app **automatically signs in** with the same credentials (signup doesn't start a session) and lands on `/student/explore` (R14) | `🟡` lands on `/student/feed`; Explore not built |
| R1.5 | Signup validation mirrors the backend and shows its per-field errors inline | The password field shows a "12+ characters" hint. An 11-char password is blocked client-side. Every `errors[]` field in a 400 problem+json response shows under its own input | `✅` |
| R1.6 | Signup error cases have clear copy | Under 13 (a 400 with only `detail`, no `errors[]`; it is also checked client-side): "You must be 13 or older to use this app." under birthdate. Existing email (409): "An account with this email already exists." Unknown counselor code (404): error shown on the code field, the rest of the form keeps its values, and no account is created | `✅` |
| R1.7 | Terms consent | The checkbox links to `/terms`, which shows the current `NEXT_PUBLIC_TERMS_VERSION`. Until real terms are written, the page holds placeholder text clearly marked "Draft — not legal text". Submit stays disabled until the box is ticked. The payload sends `acceptedTermsVersion = NEXT_PUBLIC_TERMS_VERSION` | `✅` |
| R1.8 | A signed-in user visiting `/signin` is redirected | With a valid session, `/signin` redirects to the role's home | `✅` |

### R2: Routing, guards & session handling `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R2.1 | Root and role homes | `/` redirects based on `GET /api/me`: 401 → `/signin`, STUDENT → `/student/explore` (D47), COUNSELOR → `/counselor/students`, ADMIN → `/admin/metrics` | `🟡` STUDENT still goes to `/student/feed`; Explore not built |
| R2.2 | Role guards per prefix | Guards run client-side in each role layout from the `/api/me` query (no Next middleware). A student opening `/admin/counselors` or `/counselor/students` is redirected to `/student/feed`, and likewise for every role/prefix pair. Only a skeleton renders until the role is confirmed, so no protected page content flashes before the redirect | `✅` |
| R2.3 | Expired session or 401 mid-use | Any 401 from the API on a protected page (a role prefix or `/change-password`) redirects to `/signin?next=<current path>` with the notice "Your session expired. Please sign in again." Open pages (`/signin`, `/terms`, the 404 page) never redirect on a 401. After sign-in the user returns to `next`, but only if it's a same-site path under their own role prefix. `mustChangePassword` (R2.4) takes priority over `next` | `✅` |
| R2.4 | Forced password change | While `/api/me` has `mustChangePassword: true`, every route except `/change-password` and sign-out redirects to `/change-password`. A successful `PUT /api/me/password` sends the user to their role's home | `✅` |
| R2.5 | Sign out | The user menu's "Sign out" calls `POST /api/auth/signout`, clears the query cache and goes to `/signin`. The browser Back button doesn't show cached protected data | `✅` |
| R2.6 | Unknown routes | Any unmatched path renders a 404 page with a link to the user's home | `✅` |
| R2.7 | Unexpected 403 | A 403 not covered by page copy (e.g. R9.5) refetches `/api/me` and re-runs the guards, so a changed role or `mustChangePassword` redirects. If nothing changed, the page shows "You don't have access to this." with a link home | `✅` |

### R3: Student Career Feed (`/student/feed`) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R3.1 | Shows exactly one career card from `GET /api/feed/next` | The card shows the title, summary, tags (as chips) and "~N min". No other careers are listed or browsable | `✅` |
| R3.2 | Start / Continue | The feed card carries both `lastPage` and `lastViewedPage`, so the label comes from the card alone, with no extra fetch. The button reads "Start" when there's no progress yet, and "Continue (page n of m)" otherwise. Viewing a page refreshes the feed, so the label is never stale. It opens `/student/careers/[id]` | `✅` |
| R3.3 | The card is stable | Refreshing or signing out and back in shows the same card until it's reflected on or abandoned (backend [B-R4.1]) | `✅` |
| R3.4 | Exhausted state | `{career: null, exhausted: true}` shows "You've explored every career." with a link to My Journey, not an error | `✅` |
| R3.5 | Intake prompt modal | When `/api/me` returns `intakePromptDue: true` on the feed, a modal offers "Fill it in" (→ `/student/intake`) and "Not now" (`POST /api/intake/dismiss`). After either choice the modal doesn't come back on reload | `✅` |
| R3.6 | Progress | While the student has fewer than 3 reflections, the card shows a progress bar and "n of 3 reflections" toward unlocking the intake, and the line goes away after the 3rd. Once n > 0 the feed shows "n career(s) explored" (n = reflections; hidden at 0). There is no "of N" total yet: no endpoint exposes the career count | `✅` |
| R3.7 | Locked feed before the unlock | While `GET /api/feed/next` returns `locked: true` [B-R12.6], the feed shows "n of 10 swipes to unlock reflection" with a progress bar and a link to Explore, and no card | `✅` |

### R4: Career experience (`/student/careers/[id]`) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R4.1 | Renders one page at a time from `GET /api/careers/{id}/experience`, with Previous/Next and a "Page n of m" indicator | Every block type renders: TEXT (paragraphs), VIDEO_EMBED and AUDIO_EMBED (sandboxed `iframe`), IMAGE_URL (`img` with alt text), EXTERNAL_LINK (opens in a new tab with `rel="noopener noreferrer"`) | `✅` |
| R4.2 | Progress is saved per page | Showing page n calls `POST /api/careers/{id}/pages/{n}/viewed`. Reopening the career resumes at `lastViewedPage` | `✅` |
| R4.3 | Reflection unlocks on the last page | The "Reflect on this career" button appears only on page `lastPage` and goes to `/student/careers/[id]/reflect` | `✅` |
| R4.4 | Abandon | From page 1 on, an "This isn't for me" button opens a confirm dialog. Confirming calls `POST /api/careers/{id}/abandon` (204), then returns to `/student/feed`, where a new card appears | `✅` |
| R4.5 | Review mode for reflected careers | The experience response doesn't say whether a career is reflected on, so the page checks `GET /api/students/me/reflections` (shared TanStack Query cache) for its `careerId`. A reflected career shows every page with free navigation and no Abandon button, plus an "Edit reflection" button on every page. This works from My Journey and from a bookmarked URL alike | `✅` |
| R4.6 | Blocked careers | A 409 or 404 (the career isn't the in-progress card, isn't reflected on, or is retired) shows "This career isn't available right now." with a link to the feed | `✅` |
| R4.7 | Experience progress bar | A bar under the page header fills in proportion to "Page n of m" (n/m), on Next, Previous and in review mode. It has `role="progressbar"` with the current page and total, and the text indicator stays | `✅` |

### R5: Reflection form (`/student/careers/[id]/reflect`) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R5.1 | One scrolling form built from `GET /api/reflection-questions` | Each active question shows its prompt, a 1–10 segmented control (min/max taken from the API) and its optional open prompt as a collapsible textarea (≤1000 chars, with a live counter). The final "Would I genuinely enjoy this?" verdict is YES / MAYBE / NO | `✅` |
| R5.2 | Client and server validation | Submit is disabled until every scale and the verdict are set. Any 400 per-field errors show next to the matching question | `✅` |
| R5.3 | Submit a new reflection | `POST /api/careers/{id}/reflection` succeeds, then `/api/me` is refetched and the student goes to `/student/feed` (where R3.5 can show the intake modal) | `✅` |
| R5.4 | Edit an existing reflection | There's no single-reflection GET. When the career's entry exists in `GET /api/students/me/reflections`, the form is prefilled from its `answers` and `verdict` and saves with `PUT`. Success returns to My Journey | `✅` |
| R5.5 | No double submit | The submit button is disabled while the request is pending, and a client-side lock blocks a second send. A double-click sends exactly one request. (The backend can't catch duplicates: a repeated POST returns its in-progress 409, not "already reflected") | `✅` |
| R5.6 | Stale or locked states | A 409 because the last page wasn't viewed sends the student back to the experience. Any other 409 on submit shows "not open for reflection" with a link to the feed. A 409 from a concurrent `PUT` (the backend's optimistic lock; requests carry no version, so stale tabs can't be detected) shows "Someone saved this reflection at the same time. Reload and try again." and refetches the reflection | `✅` |
| R5.7 | Filled scale and verdict control | The 1–10 scale fills segments 1 to n in `primary` and leaves the rest empty (native radios, so keyboard and form state are unchanged). The verdict control picks its selected color from the shared verdict mapping (R6.6) | `✅` |

### R6: My Journey (`/student/journey`): Saved Careers + Progress `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R6.1 | My Journey's Reflections tab gets its data only from `GET /api/students/me/reflections` | The page fetches every page at `size=100` and computes everything client-side. The Reflections tab calls no other endpoint (the Insights tab, R15, has its own) (other pages, e.g. R4.5 and R5.4, may reuse the same query) | `✅` |
| R6.2 | Progress stat strip | Shows the number of careers reflected on, YES / MAYBE / NO counts, and the average score per dimension. The numbers match the reflection list exactly | `✅` |
| R6.3 | "Saved" list = YES + MAYBE by default | Filter tabs are Saved (YES+MAYBE, default), YES, MAYBE, NO and All. Each row shows the career title, verdict badge and last-updated date, newest first | `✅` |
| R6.4 | Rows open the career | Clicking a row opens `/student/careers/[id]` in review mode (R4.5). Each row also has an "Edit reflection" action | `✅` |
| R6.5 | Empty state | With 0 reflections: "Reflect on your first career to see your journey here." with a link to the feed | `✅` |
| R6.6 | Verdict colors and bar | One shared mapping styles every verdict chip, bar and badge: YES `positive`, MAYBE a `highlight` tint chip (painted over an opaque `surface`), NO neutral `muted` (red is reserved for destructive actions and Denied). The stat strip adds a horizontal bar with segment widths proportional to the YES / MAYBE / NO counts, with an accessible label listing them. The counts stay as text. One verdict kind renders a single full-width segment, and 0 reflections shows no bar | `✅` |

### R7: Intake (`/student/intake`) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R7.1 | Form built from `GET /api/intake/questions` | TAGS questions render as multi-select chips grouped by tag category. TEXT questions render as textareas. Adding a question in the DB shows up without frontend changes | `✅` |
| R7.2 | New vs edit | When `GET /api/intake` returns 200, the form is prefilled and saves with `PUT`. On 404 it's empty and saves with `POST`. Success shows a toast and goes to the feed (new) or Settings (edit) | `✅` |
| R7.3 | Not yet available | With fewer than 3 reflections (409 on submit), the page shows "The intake opens after your 3rd reflection." instead of the form | `✅` |

### R8: Student Settings (`/student/settings`) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R8.1 | One page with anchored cards: Profile, Password, My counselors, Interests | Each card can be reached by its `#anchor` | `✅` |
| R8.2 | Change the display name | `PATCH /api/me` updates the name, and the user menu shows the new name without a reload. Email is shown read-only | `✅` |
| R8.3 | Change the password | The form has current, new (≥12) and confirm fields. Mismatched new/confirm is blocked client-side. A wrong current password (400) shows on that field. On success: a toast, and the user stays signed in | `✅` |
| R8.4 | List counselor links | Shows each link's counselor name, linked date, and an "Inactive" badge when `counselorActive: false` | `✅` |
| R8.5 | Link a counselor by code | `POST /api/students/me/counselors`: 201 adds it to the list. 404 shows "Code not found." 409 shows "You're already linked to this counselor." 429 shows "Too many attempts. Try again in 15 minutes." | `✅` |
| R8.6 | Revoke a link | A confirm dialog ("<name> will no longer see your reflections") calls `DELETE …/{id}`, and the row disappears | `✅` |
| R8.7 | Interests card | Shows "Completed" or "Not filled in" (from `GET /api/intake` returning 200 or 404) and a button to `/student/intake` | `✅` |

### R9: Counselor portal `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R9.1 | Join-code card on `/counselor/students` | Shows the code from `GET /api/counselor/me` and a Copy button that puts it on the clipboard and confirms with a toast | `✅` |
| R9.2 | Rotate the join code | "Rotate" opens a confirm dialog ("The old code stops working. Linked students stay linked."). `POST /api/counselor/me/join-code/rotate` swaps in the new code | `✅` |
| R9.3 | Linked-students table | From `GET /api/counselor/students`, paginated (20 per page, page controls). Columns: name, seen, reflected, abandoned, YES/MAYBE/NO, intake ✓, last active (relative time). Sorted by last active as the API returns it | `✅` |
| R9.4 | Empty state | With 0 students: "No students yet. Share your join code above." | `✅` |
| R9.5 | Student detail `/counselor/students/[id]` | Read-only sections: top 5 interests (tag + category), reflections (career, verdict, score per dimension, open answers, date), abandoned careers (career, last page reached, count) and intake answers. The page has no inputs that change student data. A 403 shows "This student hasn't shared their progress with you." | `✅` |
| R9.6 | Counselor Settings | `/counselor/settings` reuses the Profile and Password cards from R8.2–R8.3 | `✅` |

### R10: Admin portal `🔵`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R10.1 | Pilot metrics `/admin/metrics` | Tiles for total students, % with ≥3 reflections and % intake completed, plus a YES/MAYBE/NO bar chart, all from `GET /api/admin/pilot-metrics`. A note says demo accounts are excluded | `🔵` |
| R10.2 | Signup date filter | From/To date inputs send `from`/`to`. Clearing them returns to all-time. The filter is kept in the URL query | `🔵` |
| R10.3 | Counselor list `/admin/counselors` | Paginated table: name, email, join code, Active/Inactive badge, linked-student count | `🔵` |
| R10.4 | Create a counselor | A dialog with email, display name and temporary password (≥12) sends `POST /api/admin/counselors`. On 201 the new row appears and a notice says "Share this temporary password with the counselor. They must change it on first sign-in." 400/409 errors show per field | `🔵` |
| R10.5 | Deactivate / reactivate | A row action with a confirm dialog sends `PATCH /api/admin/counselors/{id} {active}`. The badge updates. The deactivate confirm warns that the counselor is signed out immediately | `🔵` |
| R10.6 | Audit log `/admin/audit` | Paginated table, newest first: counselor **name** (resolved from the admin counselor list, falling back to `#id`), student `#id`, an Allowed/Denied badge and the timestamp in local time. A student-id filter input sends `?studentId=` | `🔵` |
| R10.7 | Admin Settings | `/admin/settings` reuses the Profile and Password cards | `🔵` |
| R10.8 | Unlock-rate tile | `/admin/metrics` adds a "% unlocked Explore" tile from [B-R9.7], under the same date filter as R10.2 | `✅` |

### R11: Shared shell & API client `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R11.1 | Portal layout | Each role prefix has a left sidebar with its nav items (see Page map), the active item highlighted, and a user menu (display name, Settings, Sign out) | `✅` |
| R11.2 | Same-origin API | In dev, `next.config.ts` rewrites `/api/*` to `BACKEND_URL` (default `http://localhost:8080`). In compose/prod, nginx sends `/api/*` straight to Spring and everything else to Next, so the rewrite isn't used (Next fixes rewrite destinations at build time, and an extra hop would hide the client IP from the login limiter). Either way the browser only ever sees one origin. The backend's CORS check only accepts `Origin: http://localhost:5173` in dev (`app.frontend-origin`), so `pnpm dev` runs on port 5173. In prod, nginx forwards `Host`, `X-Forwarded-Proto` and `X-Forwarded-For`, and the backend gets `APP_FRONTEND_ORIGIN=https://localhost` | `✅` |
| R11.3 | One typed fetch client | Every request goes through `src/lib/api`, which sends `credentials: 'include'`, copies the `XSRF-TOKEN` cookie into the `X-XSRF-TOKEN` header on POST/PUT/PATCH/DELETE, and parses problem+json into `{status, detail, fieldErrors, requestId}`. Sign-in, sign-out and password change clear the `XSRF-TOKEN` cookie instead of rotating it, so before any mutation where the cookie is missing, the client runs `GET /api/me` to get it back. A CSRF 403 looks the same as a role denial, so after a 403 the client refetches the token and retries once, but only if the token changed | `✅` |
| R11.4 | Generated API types | `pnpm gen:api` runs openapi-typescript against the **dev** backend's `/v3/api-docs` (OpenAPI is off in prod) and writes `src/lib/api/schema.d.ts`, which is committed. `pnpm typecheck` fails if a call doesn't match the schema | `✅` |
| R11.5 | Server state through TanStack Query | Lists use one reusable paginated-table component (page/size and page metadata). Mutations invalidate the queries they affect, so no manual reload is needed after any action | `✅` |
| R11.6 | Loading and error states | Every data page shows a skeleton while loading. An unexpected error shows a retry panel: on a 5xx it shows the `X-Request-Id` value from the response for support; on a network failure (no response, so no ID) it says the server couldn't be reached and shows no ID | `✅` |

### R12: Deployment & local prod rehearsal `🔵`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R12.1 | Production build | `next.config.ts` sets `output: 'standalone'`. `pnpm build` produces a server that runs with `node server.js` on Node 24 LTS. A `node:24-alpine` image runs it, and needs no runtime env vars | `🔵` |
| R12.2 | Deploy folder at the repo root | A root `deploy/` folder holds the compose file, nginx config, `.env.example` and a README. Nothing in `../iterative-reflection-backend` changes | `🔵` |
| R12.3 | Backend image without a Dockerfile | The backend image is built with `./mvnw spring-boot:build-image` (buildpacks). Compose runs it with `SPRING_PROFILES_ACTIVE=prod` against a Postgres service, with `ADMIN_EMAIL`/`ADMIN_PASSWORD` from `.env`. Careers come from Flyway, so the rehearsal has content | `🔵` |
| R12.4 | nginx front door | nginx serves `https://localhost` with a mkcert certificate (git-ignored, setup step in the README). It sends `/api/*` to Spring and `/*` to Next, and sets `X-Forwarded-For` and `X-Forwarded-Proto` as the backend README requires | `🔵` |
| R12.5 | Smoke test against the rehearsal | `pnpm e2e:smoke` against `https://localhost`: the bootstrap admin signs in and sees metrics, creates a counselor, the counselor's first sign-in forces a password change, a student signs up with the counselor's code and sees a feed card. It runs on Chromium, Firefox and WebKit | `🔵` |

### R13: Admin-selectable theme presets (update 2) `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R13.1 | Four presets fill the same slots | `grove` (default: `:root`, also `[data-theme="grove"]`), `harbor` (cool, steady), `plum` (soft, creative) and `slate` (neutral) each define all 15 slots from N6.5 in `globals.css`. The token check's `PRESETS` list has all four and fails if any preset is missing a slot. No component changes per preset | `✅` |
| R13.2 | The theme applies to every page | A theme query on `GET /api/settings/theme` [B-R11.1], mounted in the root providers, sets `data-theme` on `<html>` on every page, including `/signin`, `/terms` and `/change-password`. It is fetched once per full page load (no focus refetch, no polling). Students and counselors have no theme control | `✅` |
| R13.3 | No flash of the wrong theme | An inline `<head>` script applies the last theme id from `localStorage` before first paint, and the server value then overwrites both the attribute and the stored hint. Playwright check: with `harbor` saved and the theme request delayed, a reload has `data-theme="harbor"` at DOMContentLoaded | `✅` |
| R13.4 | Fallbacks | If the theme request fails, returns an unknown id, or `localStorage` throws, the app uses `grove` and shows no error, toast or retry panel | `✅` |
| R13.5 | App theme card on `/admin/settings` | A card after Password: a native radio group with one option per preset showing its name, swatches and a mini mock card (a feed card with a `primary` Start button, YES/MAYBE/NO chips and a progress bar) drawn in that preset via a scoped `data-theme`. The saved preset is preselected from `GET /api/admin/settings/theme` [B-R11.3]. Selecting a radio changes only the mock cards, not the page | `✅` |
| R13.6 | Saving the theme | Save is disabled while the selection equals the saved preset and while a save is pending. Save sends `PUT /api/admin/settings/theme` [B-R11.2]. On 200: a success toast, `<html data-theme>` and the stored hint update immediately with no reload, and R13.7's line updates. On an error: an error toast (N5.2 copy), the radio reverts to the saved preset, and the page theme doesn't change | `✅` |
| R13.7 | "Last changed" line | The card shows "Last changed by <display name> on <date>" (local time) from B-R11.3. With no saved theme (`updatedAt` null), the line is hidden | `✅` |
| R13.8 | Change propagation | Other users get the new theme on their next full page load. An already-open tab keeps its theme until reloaded. There is no live push | `✅` |
| R13.9 | Admin activity tab on `/admin/audit` | `/admin/audit` gets two tabs: "Counselor views" (R10.6, unchanged) and "Admin activity", kept in the URL as `?tab=activity`. The activity tab is a paginated table (20 per page, newest first) from `GET /api/admin/activity` [B-R11.8] with When (local time), Admin, Action and Details (e.g. "Theme: Grove → Harbor", "Created counselor jane@school.org", "Deactivated counselor …"). With no rows it shows "No admin activity yet." | `✅` |
| R13.10 | Carried-over verification | Ships in the same PR: tickets 01, 05 and 22 are verified. A GitHub Actions run of the root CI is green (N6.3). Following the deploy README, `https://localhost` serves the app on Postgres (R12.3, R12.4). `pnpm e2e:smoke` passes on Chromium, Firefox and WebKit (R12.5). The ticket checkboxes are ticked, and anything that had to change is noted in HISTORY.md | `🟡` written, never run; pending the developer (CI, compose rehearsal and HTTPS smoke could not be run in the build environment) |


### R14: Explore (`/student/explore`) (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R14.1 | Explore is the student home (D47) | Sign-in, signup and `/` land a student on `/student/explore`, before and after the unlock. Once the deck is exhausted, the home becomes `/student/feed`. "Explore" is the first sidebar item | `✅` |
| R14.2 | One explore card at a time from `GET /api/explore/next` [B-R12.2] | The card shows the title, hook, tags, "~N min", at most one video or image (sandboxed per N2.4) and up to 2 links (new tab, `rel="noopener noreferrer"`). No list of careers is shown | `✅` |
| R14.3 | Swipe by gesture, button or key (D53) | Dragging right or the "Interested" button or → sends INTERESTED. Dragging left or "Not for me" or ← sends NOT_FOR_ME [B-R12.3]. The next card appears after the 204. Buttons are disabled while a swipe is pending, so one action sends one request | `✅` |
| R14.4 | Undo the last swipe | An "Undo" button after a swipe calls `DELETE /api/explore/swipes/last` [B-R12.5] and brings that card back. It's hidden after an undo until the next swipe | `✅` |
| R14.5 | Unlock progress | Until `exploreUnlocked`, Explore always shows "n of 10 swipes to unlock reflection" with a progress bar. The 10th swipe shows a one-time notice "Reflection unlocked" with a link to the feed | `✅` |
| R14.6 | Empty deck | `{card: null, exhausted: true}` shows "You've seen every explore card." with a link to the feed, not an error | `✅` |

### R15: Insights tab in My Journey (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R15.1 | My Journey gets Reflections and Insights tabs, kept in the URL (`?tab=insights`) | Reflections is the default and is today's page, unchanged. Insights loads `GET /api/students/me/insights` [B-R13.1] only when opened | `✅` |
| R15.2 | Insights content (D51) | Top 5 interests as chips grouped by category, abandoned careers (title, last page reached) and the per-dimension average by month as a small chart with a table equivalent. No affinity numbers are shown anywhere. With 0 reflections it shows the R6.5 empty state | `✅` |

### R16: Career comparison (`/student/compare`) (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R16.1 | Pick careers to compare in My Journey (D52) | Each reflection row has a checkbox. "Compare" is enabled with 2 or 3 ticked, disabled otherwise, and a 4th box can't be ticked. It opens `/student/compare?ids=a,b[,c]` | `✅` |
| R16.2 | Side-by-side columns from [B-R14.1] | One column per career: title, verdict badge (R6.6), summary, tags, duration, then one row per dimension with each score and the highest score in that row marked (text plus a non-color marker), then the open answers per dimension | `✅` |
| R16.3 | Grouped bar chart | One group per dimension, one bar per career, with a legend and an accessible table equivalent. Plain CSS/SVG, no chart library (N2.6) | `✅` |
| R16.4 | Invalid selections | A 400 or 409 (wrong count, or a career not reflected on) shows "These careers can't be compared." with a link back to My Journey | `✅` |

### R17: Celebration and reflection history (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R17.1 | Celebratory exhausted state | The R3.4 screen also shows total reflections, the YES/MAYBE/NO bar (R6.6), the top 3 YES careers (highest average score) and a "Compare" link that opens R16 with those careers. With fewer than 2 YES, the Compare link is hidden | `✅` |
| R17.2 | "See earlier versions" drawer | In review mode (R4.5) a drawer lists earlier versions from `GET /api/careers/{id}/reflection/versions`, newest first, each with date, verdict and scores, read-only. With one version the button is hidden | `✅` |

### R18: Guides (`/student/guides`) (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R18.1 | Guide list | A "Guides" sidebar item opens a list from `GET /api/guides` [B-R15.2] with title and summary. Available before the unlock | `✅` |
| R18.2 | Guide pages | `/student/guides/[slug]` renders the pages with the R4.1 block renderer, Previous/Next and "Page n of m". An unknown slug shows the 404 page | `✅` |

### R19: Student privacy: who viewed, consent and export (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R19.1 | "Who viewed my data" card in Settings | A `#access` card lists rows from `GET /api/students/me/access-log` [B-R16.1]: counselor name, Allowed/Denied badge and local time, paginated. With none: "No counselor has viewed your data yet." | `✅` |
| R19.2 | Consent screen before linking | Entering a code (Settings, R8.5) first calls `GET /api/counselors/preview?code=` [B-R16.2] and shows "<name> will see:" with the list: reflections with scores and open answers, abandoned careers, top interests and intake answers. Only "Link" sends the POST. At signup the same text shows under the code field before submit. 404 and 429 use the R8.5 copy | `✅` |
| R19.3 | Download my data | A `#data` card has "Download my data", which saves the [B-R16.3] JSON as `iterative-reflection-export-<date>.json` | `✅` |

### R20: Counselor export (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R20.1 | Download a linked student's data | The student detail page (R9.5) has "Download data", which saves the [B-R16.4] JSON. A 403 shows the R9.5 copy | `✅` |

### R21: Admin students and deletion (`/admin/students`) (release 2) `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R21.1 | Student list | A "Students" sidebar item opens a paginated table from `GET /api/admin/students` [B-R17.1]: name, email, signup date and status (Active, or "Pending deletion: n days left"). A search input sends `?q=` (debounced) and is kept in the URL | `✅` |
| R21.2 | Deactivate for deletion | A row action opens a confirm dialog ("<name> is signed out now and permanently deleted in 30 days. You can restore them until then.") and calls the deactivate endpoint [B-R17.2]. The status updates without a reload | `⬜` |
| R21.3 | Restore | Pending rows have "Restore", with a confirm dialog, calling [B-R17.3]. A 404 (already purged) shows "This student has already been deleted." and refetches | `🔵` |
| R21.4 | Activity labels | The R13.9 activity tab shows "Deactivated student #id", "Restored student #id" and "Deleted student #id (automatic)" for the new actions [B-R17.5] | `⬜` |

### R22: Contact, privacy and terms pages (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R22.1 | `/privacy` page, versioned (D50) | Shows `NEXT_PUBLIC_PRIVACY_VERSION`, with placeholder text marked "Draft — not legal text" until the real policy is written (O4) | `✅` |
| R22.2 | `/contact` page | Shows `NEXT_PUBLIC_CONTACT_EMAIL` as a `mailto:` link and says account deletion and password help go through it. No form | `✅` |
| R22.3 | One consent checkbox for both | The signup checkbox reads "I agree to the Terms and Privacy Policy" with both links, and the payload adds `acceptedPrivacyVersion = NEXT_PUBLIC_PRIVACY_VERSION` [B-R1.14] | `✅` |
| R22.4 | Footer links | `/signin`, `/terms`, `/privacy`, `/contact` and every portal show footer links to Terms, Privacy and Contact | `✅` |

### R23: Dark mode (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R23.1 | Every preset has a dark variant (D48) | `globals.css` defines all 15 slots for each preset under a `.dark` variant. The token check fails if any dark preset is missing a slot. No component changes | `✅` |
| R23.2 | Light / Dark / System toggle | The user menu has a three-way control, System by default, following `prefers-color-scheme` live. The choice is stored in `localStorage` (`ir-color-mode`) only, never sent to the backend | `✅` |
| R23.3 | No flash of the wrong mode | The R13.3 head script also applies the stored mode before first paint. Playwright: with Dark stored, a reload has the dark class at DOMContentLoaded. If `localStorage` throws, System is used with no error | `✅` |

### R24: Deploy behind CloudFront (release 2, last phase) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R24.1 | The frontend runs behind the [B-R18.2] CloudFront origin | The production build is served on the runtime picked for O3, through the same CloudFront distribution as `/api`. `pnpm e2e:smoke` (R12.5) passes against the CloudFront URL | `⬜` |

### R25: Accounts & authentication `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R25.1 | Student self-signup with email, password, display name, birthdate, `acceptedTermsVersion` and an optional `counselorCode` (R26.2) | `POST /api/auth/signup` returns 201 and creates a STUDENT user | `✅` |
| R25.2 | Block signup for users under 13 | A birthdate making the user <13 returns 400 and creates no user | `✅` |
| R25.12 | Terms acceptance is recorded at signup | A signup without `acceptedTermsVersion` returns 400. The accepted version and a UTC timestamp are stored on the user. Existing users are not forced to re-accept when the version changes (X37) | `✅` |
| R25.13 | The birthdate is not persisted | After the R25.2 check, only an `ageVerifiedAt` timestamp is stored. No birthdate column exists in the schema | `✅` |
| R25.3 | Password policy: ≥12 chars, BCrypt-hashed | A password of 11 chars returns 400. The DB stores a BCrypt hash, never plaintext | `✅` |
| R25.4 | Email is unique (case-insensitive) | Signing up with an existing email (any case) returns 409 | `✅` |
| R25.5 | Sign in with email + password creates a server-side session | `POST /api/auth/signin` returns 200 and sets an HttpOnly, Secure, SameSite cookie. A wrong password returns 401 with a generic message | `✅` |
| R25.6 | Sign out invalidates the session | After `POST /api/auth/signout`, reusing the old cookie returns 401 | `✅` |
| R25.7 | Current-user endpoint | `GET /api/me` returns id, email, display name, role and `intakePromptDue` (see R31.1). Returns 401 when anonymous | `✅` |
| R25.8 | Roles: STUDENT, COUNSELOR, ADMIN; signup can only create STUDENT | A signup payload that includes a role field still yields a STUDENT | `✅` |
| R25.9 | Any signed-in user can change their own password | `PUT /api/me/password {currentPassword, newPassword}` returns 204. A wrong current password returns 400. The new password follows R25.3. The session ID rotates | `✅` |
| R25.10 | Forced password change on a temporary password | A user flagged `mustChangePassword` (counselors created by R33.2) gets 403 on every endpoint except `GET /api/me`, `PUT /api/me/password` and `POST /api/auth/signout`. A successful change clears the flag | `✅` |
| R25.11 | A student can change their display name | `PATCH /api/me {displayName}` returns 200. Other fields in the payload (email, role) are ignored. Changing the email is out of scope (X39) | `✅` |
| R25.14 | Privacy-policy acceptance is recorded at signup (D95) | A signup without `acceptedPrivacyVersion` returns 400. The accepted version and a UTC timestamp are stored on the user, alongside the R25.12 terms version. Existing users aren't forced to accept (X37) | `✅` |

### R26: Counselor linking (student-consented access) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R26.1 | Each counselor has a unique, short join code | Every counselor record has a unique code of 6–8 chars with no ambiguous chars (0/O, 1/I) | `✅` |
| R26.2 | A student can link to a counselor by entering the code at signup or later | `POST /api/students/me/counselors {code}` returns 201, and the student then appears in that counselor's list. At signup, an invalid `counselorCode` returns 404 and creates no account (signup and linking happen in one transaction) | `✅` |
| R26.3 | Invalid code is rejected | An unknown code returns 404. Linking the same counselor twice returns 409 | `✅` |
| R26.4 | A student can see and revoke their counselor links | `GET` lists the links. After `DELETE /api/students/me/counselors/{id}`, that counselor gets 403 on the student | `✅` |
| R26.5 | A student may link to multiple counselors | Linking a second counselor's code returns 201, and both counselors see the student. Seed data links each demo student to exactly one counselor | `✅` |
| R26.6 | Link attempts are rate-limited | The 11th failed link attempt by the same student within 15 min returns 429 | `✅` |
| R26.7 | A counselor can rotate their join code | `POST /api/counselor/me/join-code/rotate` returns the new code. The old code then returns 404 on linking. Existing links are unaffected | `✅` |
| R26.8 | A linked counselor sees the student's full history | A counselor linked after the student's reflections and intake were submitted still sees all of them. After a revoke and relink, access is fully restored | `✅` |
| R26.9 | Links to deactivated counselors (R33.4) grant no access but are kept | The student's link list shows the link with `counselorActive: false`. Linking with a deactivated counselor's code returns 404. Reactivating the counselor restores the existing links | `✅` |

### R27: Career catalog & multimedia experience `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R27.1 | A career has a title, a 3–5 sentence appealing summary, tags, an estimated duration (5–10 min) and ordered pages | Seeded careers expose all fields via the API. Summary and duration are validated on load | `✅` |
| R27.2 | A page contains ordered content blocks: TEXT, VIDEO_EMBED, AUDIO_EMBED, IMAGE_URL, EXTERNAL_LINK | `GET /api/careers/{id}/experience` returns pages with typed blocks in order | `✅` |
| R27.3 | Embed URLs are restricted to an allowlist of hosts (e.g. YouTube, Vimeo, SoundCloud, Spotify) | Loading a block with a non-allowlisted host fails validation and the app refuses to seed it | `✅` |
| R27.4 | Page progress is tracked per student | `POST /api/careers/{id}/pages/{n}/viewed` records progress. Re-opening the experience returns `lastViewedPage` | `✅` |
| R27.5 | Tags come from a controlled taxonomy (e.g. cluster, work style, environment). The seed agent drafts the taxonomy along with the career content, and you approve it before the seed migration is committed | A tag not in the taxonomy can't be attached to a career | `✅` |
| R27.6 | Career content is read-only via the API | No create/update/delete career endpoints exist. Content arrives only through Flyway seed migrations (R34) | `✅` |
| R27.7 | Careers can be retired | A career with `active = false` is never served by the feed. Existing reflections, abandons and counselor views of it stay intact | `✅` |
| R27.8 | Page progress survives content changes | If a migration lowers a career's page count below a student's `lastViewedPage`, the experience returns `lastViewedPage` clamped to the new last page | `✅` |

### R28: Career feed `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R28.1 | `GET /api/feed/next` returns the student's in-progress career if one exists, otherwise the next ranked unseen career. A career becomes in progress as soon as the feed serves it, and the served card is stored per student | With an unreflected career served, repeated calls (including after sign-out/in) return that same career, so the exploration slot can't be re-rolled by refreshing | `✅` |
| R28.2 | A student can't start a new career until the current one is reflected on or abandoned (R28.7) | Requesting or starting a different career while one is in progress returns 409 | `✅` |
| R28.3 | Reflected careers never reappear in the feed | After reflecting on all but one career, the feed returns only the remaining one | `✅` |
| R28.4 | Ranking is by summed tag affinity (R30), with an exploration slot. The ratio is configurable (`feed.exploration-every`, default 5) | By default, 4 of every 5 cards are the highest-affinity unseen career, and the 5th is a random unseen career. Tests use a fixed random seed to make this deterministic. The slot position is computed as (reflections + abandons) mod `feed.exploration-every`, with no extra stored counter. Ties in affinity are broken by the catalog's default order | `✅` |
| R28.5 | Cold start uses the catalog's default order | A new student with no reflections or intake gets careers in the seeded default order (exploration slot still applies) | `✅` |
| R28.6 | Exhausted feed returns an empty state | When no active career is left to serve (see R28.8), the response is 200 with `{career: null, exhausted: true}` | `✅` |
| R28.7 | A student can abandon an opened career without reflecting | `POST /api/careers/{id}/abandon` returns 204 once `lastViewedPage ≥ 1`, and returns 409 before any page is viewed (no skipping from the summary card). It clears the in-progress card and applies the R30.7 penalty | `✅` |
| R28.8 | Abandoned careers come back after the unseen pool runs out | Ranked and exploration picks skip abandoned careers while unseen ones remain. Once none are unseen, abandoned careers are served (by affinity) before `exhausted: true` is returned | `✅` |

### R29: Reflection `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R29.1 | The reflection question set is global and stored in the DB. Each question has a 1–10 scale and an optional open-ended prompt. Questions are versioned | Seeded with ≥5 dimensions: genuine interest, values alignment, lifestyle fit, everyday responsibilities, sacrifices/trade-offs (e.g. "What sacrifices would I have to make?"). Rewording creates a new version, and old answers keep their original version | `✅` |
| R29.2 | `GET /api/reflection-questions` returns the active set | Returns the active questions in order with their scale and prompt text | `✅` |
| R29.3 | A reflection unlocks only after the last page of the experience was viewed | Submitting before the last page is viewed returns 409 | `✅` |
| R29.4 | Every scale answer is required and must be an integer 1–10. Open answers are optional, ≤1000 chars | A missing scale, a 0 or 11, or text over 1000 chars returns 400 with a per-field message | `✅` |
| R29.5 | A final verdict "Would I genuinely enjoy this?" with the answers YES / MAYBE / NO is required | Submitting without a verdict returns 400 | `✅` |
| R29.6 | One reflection per student per career. It's editable, and edits keep the history (latest wins) | Editing updates the current answers. Earlier versions stay queryable with timestamps. An edit is answered against the currently active question set (R29.1), even if the original used an older version | `✅` |
| R29.7 | A student can list their own reflections | `GET /api/students/me/reflections` returns career, verdict, scores, open answers and timestamps | `✅` |

### R30: Tag affinity (feed tuning) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R30.1 | Each student has a per-tag affinity score | Stored per (student, tag). Starts at 0 | `✅` |
| R30.2 | A reflection contributes `delta = (mean of scale answers − 5.5) / 4.5` (range −1..+1) to every tag on that career | All 10s gives +1.0 per tag, all 1s gives −1.0, all 5.5 gives 0. The mean covers whatever scale answers that reflection version contains, with no normalization across question-set versions. The verdict doesn't affect the delta (X36). Covered by unit tests | `✅` |
| R30.3 | Editing a reflection replaces its earlier contribution (no double counting) | Changing from all 10s to all 1s moves each tag from +1.0 to −1.0, not to 0 | `✅` |
| R30.4 | Intake interests seed affinity: +0.5 for each selected interest tag | After intake with 2 interest tags, those 2 tags are at +0.5 | `✅` |
| R30.6 | Affinity weights are configurable properties (`affinity.neutral-score` default 5.5, `affinity.scale` default 4.5, `affinity.intake-boost` default 0.5) | Changing a property in config changes the computed delta, verified by a test with overridden properties | `✅` |
| R30.5 | Saving a reflection and updating affinity happen in one transaction | A forced failure in the affinity update leaves no reflection saved | `✅` |
| R30.7 | Abandoning a career applies a configurable penalty | Each tag on the abandoned career moves by `affinity.abandon-penalty` (default −0.5), in the same transaction as the abandon. Covered by a test with an overridden property | `✅` |
| R30.8 | Affinity isn't recomputed when a career's tags change | A migration that changes a career's tags leaves existing affinity scores untouched. Recomputing them is a later phase (X35) | `✅` |

### R31: Intake form `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R31.1 | The intake is offered after the student's 3rd reflection | `GET /api/me` returns `intakePromptDue: true` with ≥3 reflections, no intake and no dismissal. `POST /api/intake` returns 409 with <3 reflections. Abandons (R28.7) don't count toward the 3 | `✅` |
| R31.2 | Intake questions are DB-defined: interests (multi-select from the tag taxonomy), favorite subjects, free-text goals, "Why are you using this app?", "What do you expect from it?" | `GET /api/intake/questions` returns the seeded set. You can add questions without code changes | `✅` |
| R31.3 | The intake is optional. The student can dismiss the prompt | After `POST /api/intake/dismiss`, `intakePromptDue` is false, and the intake can still be submitted later | `✅` |
| R31.4 | The intake is editable after submission | `PUT /api/intake` updates the answers and re-applies the R30.4 interest seeding (replacing the previous seeding, not adding to it) | `✅` |
| R31.5 | A student can read their own intake | `GET /api/intake` returns 200 with the current answers, or 404 when none was submitted | `✅` |

### R32: Counselor dashboard (read-only) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R32.1 | List of linked students with progress summary | `GET /api/counselor/students` returns, per student: careers seen, reflected, abandoned, YES/MAYBE/NO counts, intake completed (bool), last active timestamp. Last active = the latest page view, reflection, abandon or intake action (signing in doesn't count). The list is paginated per N14.1 and sorted by last active, newest first | `✅` |
| R32.2 | Student detail view | `GET /api/counselor/students/{id}` returns all reflections (scores, open answers, verdict), abandoned careers with their `lastViewedPage`, top 5 tag affinities and intake answers | `✅` |
| R32.3 | A counselor can only see students linked to them | Requesting an unlinked student returns 403, and the list never includes unlinked students | `✅` |
| R32.4 | Counselor access is read-only | No counselor endpoint changes student data. A security test asserts that every counselor route is GET, except the explicit allowlist: join-code rotation (R26.7) and the user's own password change (R25.9) | `✅` |
| R32.5 | A counselor can see their own join code | `GET /api/counselor/me` returns the profile and join code | `✅` |
| R32.6 | Counselor reads of student detail are audit-logged | Every `GET /api/counselor/students/{id}` writes an audit row (counselor, student, UTC timestamp), including on 403. Students can't see audit rows (X40) | `✅` |

### R33: Admin `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R33.1 | A bootstrap admin is created from config/env on first start | With `ADMIN_EMAIL`/`ADMIN_PASSWORD` set, startup creates the admin once. Restarting doesn't duplicate it. Startup fails if `ADMIN_PASSWORD` doesn't meet R25.3. The env password is trusted (no forced change) | `✅` |
| R33.2 | The admin creates counselor accounts with a temporary password | `POST /api/admin/counselors {email, displayName, temporaryPassword}` returns 201 with a counselor that has a join code and `mustChangePassword: true` (R25.10). A non-admin gets 403 | `✅` |
| R33.3 | The admin lists counselors | `GET /api/admin/counselors` returns each counselor's email, display name, join code, active flag and linked-student count, paginated per N14.1 | `✅` |
| R33.4 | The admin can deactivate and reactivate a counselor (no hard delete) | `PATCH /api/admin/counselors/{id} {active:false}` invalidates the counselor's sessions. Their sign-in then returns the generic 401, and their links grant no access (R26.9). `{active:true}` restores sign-in and existing links | `✅` |
| R33.5 | Pilot-metrics endpoint | `GET /api/admin/pilot-metrics` returns total students, % with ≥3 reflections, % intake completed and the YES/MAYBE/NO distribution. It counts only active STUDENT accounts not flagged `demo`, all-time by default, with optional `from`/`to` filters on signup date | `✅` |
| R33.6 | The admin can view the counselor audit log | `GET /api/admin/audit?studentId=` returns the R32.6 rows, newest first, paginated per N14.1. Rows are kept indefinitely (retention policy: X38) | `✅` |
| R33.7 | Pilot metrics report the Explore unlock rate | `GET /api/admin/pilot-metrics` also returns the % of counted students who are unlocked (R36.6), under the same filters as R33.5 | `✅` |

### R34: Local dev environment & seed data `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R34.1 | The `dev` profile runs on H2 with Flyway migrations and seed data | `./mvnw spring-boot:run` starts with the schema and seed in place, plus demo accounts (1 admin, 1 counselor, 2 students, each student linked to that one counselor). Seeded accounts are flagged `demo` | `✅` |
| R34.2 | Seed career content is generated by an agent after the Career module is built, so it matches the real schema/endpoints | A seed migration with ≥20 careers covering ≥5 clusters, each with a 3–5 sentence summary, ≥3 pages, ≥1 media embed and ≥2 taxonomy tags, passes R27 validation | `✅` |
| R34.3 | Seed migrations are idempotent / run once | Restarting the app doesn't duplicate any seed rows | `✅` |
| R34.4 | The same migrations run on Postgres (the later `prod` profile) | Migrations use only SQL portable between H2 (PostgreSQL mode) and Postgres | `✅` |

### R35: Settings module and admin activity log (update 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R35.1 | Anyone can read the app theme | `GET /api/settings/theme` returns `{presetId}` without authentication (it's needed on `/signin`), with `Cache-Control: no-cache`. With nothing saved it returns `grove`. It never returns who changed it or when. Only GET is `permitAll` | `✅` |
| R35.2 | Only an admin can change the theme | `PUT /api/admin/settings/theme {presetId}` returns 200 with `{presetId, updatedAt, updatedByName}`. An id outside `grove`, `harbor`, `plum`, `slate` returns 400 with a field error. A non-admin gets 403. CSRF applies (N8.3). Saving the current value returns 200 but publishes no event, writes no activity row and leaves `updatedAt` unchanged | `✅` |
| R35.3 | Admin view of the theme | `GET /api/admin/settings/theme` returns `{presetId, updatedAt, updatedByName}`, with `updatedAt`/`updatedByName` null when nothing has been saved. Served by `admin`, which combines `ThemeSettings` with the display name from `identity`. A non-admin gets 403 | `✅` |
| R35.4 | Generic storage, typed access | One `app_settings` table (`key` primary key, `value_json`, `updated_by`, `updated_at` in UTC), created by a Flyway migration that's portable per R34.4. The persistence class is in `settings.internal`. A public `ThemeSettings` service validates the preset id and reads/writes through it. No other module touches the table | `✅` |
| R35.5 | Changes publish an event | Every save that changes the value publishes a `SettingChanged` event (key, old value, new value, admin id, timestamp). An `@ApplicationModuleTest` asserts it's published on a change and not on a same-value save | `✅` |
| R35.6 | Admin activity log, owned by `admin` | An `admin_activity` table in `admin.internal` (id, admin id, action, detail JSON, `created_at` UTC; portable per R34.4). Actions: `THEME_CHANGED` (from a listener on `SettingChanged`, detail old → new), `COUNSELOR_CREATED`, `COUNSELOR_DEACTIVATED` and `COUNSELOR_REACTIVATED` (written in the admin counselor flow, detail = counselor email; a PATCH that doesn't change `active` logs nothing). `settings` has no dependency on `admin` (N10.1). Separate from the counselor-view audit log (R32.6) | `✅` |
| R35.7 | The log is best-effort | A failed activity write never fails the action that caused it: the theme save or counselor action still commits and returns its normal status, and the failure is logged at WARN with the request ID. The theme row is written after commit. A test forces the insert to fail and asserts the action stuck. (A deliberate exception to the same-transaction listener rule of `ReflectionSaved`/`IntakeSaved`) | `✅` |
| R35.8 | The admin reads the activity log | `GET /api/admin/activity` returns rows `{createdAt, adminName, action, detail}`, newest first, paginated per N14.1. A non-admin gets 403 | `✅` |
| R35.9 | The backend stores only the preset id | No colors are stored or returned. Palettes live in the frontend | `✅` |

### R36: Explore (swipe deck) and the reflection unlock (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R36.1 | Every active career has a seeded explore card (D97) | Each card has a 1–2 sentence hook, at most one VIDEO_EMBED or IMAGE_URL block (allowlisted per R27.3) and at most 2 EXTERNAL_LINK blocks. A card breaking any of these fails validation and the app refuses to seed it. The R34.2 seed gives every seeded career a card | `✅` |
| R36.2 | `GET /api/explore/next` serves the next card | Returns the card plus the career's title, tags and duration for the highest-affinity career the student hasn't swiped, reflected on or abandoned (R28.4 ranking, no exploration slot; ties in catalog order). With none left it returns 200 `{card: null, exhausted: true}` | `✅` |
| R36.3 | A swipe records a direction and nudges affinity (D91) | `POST /api/explore/{careerId}/swipe {direction: INTERESTED \| NOT_FOR_ME}` returns 204 and moves each of the career's tags by `+affinity.swipe-nudge` or `−affinity.swipe-nudge` (default 0.1), in the same transaction as the swipe. The career stays unseen for the feed. A test with an overridden property covers it | `✅` |
| R36.4 | Swiping again replaces the earlier nudge (D92) | Swiping a career INTERESTED, then NOT_FOR_ME, leaves each tag at −0.1 from that career, not 0 or −0.2 | `✅` |
| R36.5 | Undo the last swipe (D92) | `DELETE /api/explore/swipes/last` returns 204, removes the student's most recent swipe and its nudge, and the career comes back to the deck. A second undo in a row returns 409 | `✅` |
| R36.6 | 10 swipes unlock the reflection feed, permanently (D98) | `GET /api/me` returns `swipeCount` and `exploreUnlocked`. A student is unlocked once they reach 10 swipes, or if they have ≥1 reflection or abandon. Once unlocked they stay unlocked, even after an undo. Before unlock, `GET /api/feed/next` returns 200 `{career: null, locked: true, swipeCount, required: 10}`, and starting a career returns 409 | `✅` |
| R36.7 | Swipes stay private to the student (D100) | No counselor endpoint and no pilot metric except R33.7 returns swipes. Swipes appear only in the student's own export (R40.3) | `✅` |

### R37: Student self-insight (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R37.1 | `GET /api/students/me/insights` returns the student's own insight data | Returns the top 5 tags by affinity (tag + category, no scores), abandoned careers (title, `lastViewedPage`, abandon count) and the per-dimension average score by calendar month of the reflection's `updatedAt`. Another student's data is never returned | `✅` |

### R38: Career comparison (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R38.1 | `GET /api/students/me/compare?careerIds=` returns 2–3 reflected careers side by side | For each career: title, summary, tags, duration, verdict, the current score per dimension and the open answers. Fewer than 2 or more than 3 ids returns 400. Any id the student hasn't reflected on returns 409 | `✅` |

### R39: Guides (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R39.1 | Guides are seeded read-only content in a `guide` module | A Flyway seed adds ≥3 guides (LinkedIn basics, talking to a professional, informational interviews), each with a slug, title, summary and ordered pages of R27.2 content blocks, validated like R27.3. No create/update/delete endpoints exist | `✅` |
| R39.2 | Any student can read the guides | `GET /api/guides` lists slug, title and summary. `GET /api/guides/{slug}` returns the pages. An unknown slug returns 404. Guides aren't gated by the unlock, and no progress is tracked | `✅` |

### R40: Student privacy: access log, consent preview and export (release 2) `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R40.1 | A student can see who viewed their data | `GET /api/students/me/access-log` returns the R32.6 rows about the student: counselor display name, outcome (allowed/denied) and UTC timestamp, newest first, paginated per N14.1 | `✅` |
| R40.2 | Consent preview before linking | `GET /api/counselors/preview?code=` returns the counselor's display name for a valid, active code, so the frontend can show the consent screen. An unknown or deactivated code returns 404 and counts toward the R26.6 rate limit | `✅` |
| R40.3 | A student downloads their own data | `GET /api/students/me/export` returns one JSON file (`Content-Disposition: attachment`) with profile (no password hash), counselor links, every reflection with its version history, intake, swipes, abandons and page progress | `✅` |
| R40.4 | A linked counselor downloads a student's export (D99) | `GET /api/counselor/students/{id}/export` returns the R40.3 file minus swipes for a linked, active counselor. It writes an R32.6 audit row, including on 403 for an unlinked student. It's a GET, so R32.4 still holds | `✅` |

### R41: Account deletion, run by the admin (release 2) `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R41.1 | The admin lists students (D93) | `GET /api/admin/students?q=` returns display name, email, signup date, status (`ACTIVE` / `PENDING_DELETION`) and `purgeAt`, paginated per N14.1. `q` matches name or email case-insensitively. A non-admin gets 403 | `✅` |
| R41.2 | The admin deactivates a student for deletion (D94) | `POST /api/admin/students/{id}/deactivate` sets `PENDING_DELETION` with `purgeAt` = now + 30 days. The student's sessions end and sign-in returns the generic 401. The student drops out of counselor lists, counselor detail returns 403, and pilot metrics no longer count them | `⬜` |
| R41.3 | The admin restores a student within the window | `POST /api/admin/students/{id}/restore` before `purgeAt` returns the student to `ACTIVE` with every row intact. After the purge it returns 404 | `🔵` |
| R41.4 | A daily job purges students past `purgeAt` | The job hard-deletes the user, reflections and their history, affinity, intake, swipes, abandons, page progress and links. Counselor-view audit rows stay, with the student replaced by a "deleted student" placeholder (no id link, no name). This is the one exception to N9.3 | `🔵` |
| R41.5 | Deletion actions go into the admin activity log | `STUDENT_DEACTIVATED`, `STUDENT_RESTORED` (by the admin) and `STUDENT_PURGED` (by the job, attributed to the system) are written per R35.6/R35.7, with the student id only, never the email or name | `⬜` |

### R42: AWS Lambda deployment (release 2, last phase) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R42.1 | The backend runs on AWS Lambda (D96) | The `prod` build deploys as a Lambda function with SnapStart. A cold request to `/actuator/health` answers in < 5 s, and warm requests meet N7.1 | `⬜` |
| R42.2 | One origin behind CloudFront | CloudFront serves the frontend and sends `/api/*` to the backend, so the browser sees one HTTPS origin and cookies stay same-site. The frontend runtime behind it is decided in this phase (O6) | `⬜` |
| R42.3 | Sessions and rate limits work across instances | The 6th failed sign-in within 15 min returns 429 even when attempts land on different Lambda instances, and a session created on one instance works on another. Where that state lives is decided in this phase (O7) | `⬜` |
| R42.4 | The R41.4 purge runs on a schedule | An EventBridge (or equivalent) daily schedule triggers the purge, and a run's result is logged per N11.2 | `⬜` |
| R42.5 | Smoke test passes against the deployed stack | The frontend `pnpm e2e:smoke` flow (frontend R36.5) passes against the CloudFront URL | `⬜` |

### R43: Content quality pass (after the release 2 features) `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R43.1 | Every external link and embed in the seed is checked (D85) | A link-check script run over all careers, explore cards and guides reports zero dead links or non-allowlisted hosts. The 27 bls.gov links written from memory are each opened and corrected | `✅` |
| R43.2 | A larger, balanced catalog | ≥40 active careers, with ≥3 in each of the 9 clusters (D70), each with a seeded explore card (R36.1) | `✅` |
| R43.3 | Richer experiences | Every career has ≥4 pages and ≥2 media embeds, and at least one page covers a day in the job and one covers the path into it (education, cost, time) | `✅` |
| R43.4 | Explore cards that make a 30-second decision possible | Every hook names what the person actually does all day, in ≤ 2 sentences and ≤ 40 words, with no salary or prestige framing alone. Checked by hand against a written checklist, signed off by the project owner | `🔵` |
| R43.5 | Content changes stay safe for existing students | New and changed content arrives through new Flyway migrations only (R27.6). Existing reflections, swipes and page progress survive (R27.7, R27.8), shown by migrating the dev H2 with data in place | `⬜` |

## Stretch

- **S1:** _Retired 2026-12-04: promoted to In-Scope as R17.2._
- **S2:** _Retired 2026-12-04: promoted to In-Scope as R17.1._
- **S3:** _Retired 2026-12-04: promoted to In-Scope as R23._
- **S4: "Forgot password?" help**: a link on sign-in explaining that students should ask their counselor and counselors should ask the admin. _Why stretch:_ there's no reset API (backend X5, S2), so this can only be a help message.
- **S5: Backfilled admin activity**: show "Created counselor" rows for counselors created before update 2, from the backend backfill [B-S6]. _Why stretch:_ the tab starting empty is fine for a pilot.
- **S6: Phase 2 assignments**: research-a-professional and interview assignments, with counselor visibility [B-S7]. _Why stretch:_ wanted after release 2.
- **S7: Counselor notes and nudges**: private notes or career suggestions on the student detail page [B-S8]. _Why stretch:_ breaks the read-only counselor portal, needs a decision first.
- **S9:** _Retired 2026-12-04: promoted to In-Scope as R39._
- **S10: Password reset (manual)**: an admin endpoint to reset a user's password. _Why stretch:_ there's no email in the MVP, and it's only needed if pilot users get locked out.
- **S11:** _Retired 2026-12-04: promoted to In-Scope as R40.3 (export) and R41 (admin-run deletion)._
- **S12:** _Retired 2026-12-04: promoted to In-Scope as R37._
- **S13: Testcontainers Postgres test**: run the integration suite against real Postgres. _Why stretch:_ a safety net for the later EC2 move.
- **S14: Backfill `COUNSELOR_CREATED` activity rows**: a one-off migration adds rows for counselors that existed before R35.6, attributed to the bootstrap admin at the counselor's creation time. _Why stretch:_ the log starting empty is fine for a pilot, and the attribution is a guess.
- **S15: Phase 2 assignments**: research-a-professional, interview assignments, reflect & iterate, plus "assignments in progress" on the counselor dashboard (was X22, X24). _Why stretch:_ wanted after release 2, but the Explore, comparison and privacy work comes first.
- **S16: Counselor notes and nudges**: a counselor keeps private notes on a student or suggests a career. _Why stretch:_ it breaks the read-only counselor rule (R32.4), so it needs its own decision first.

## Out-of-Scope

- **X1:** _Retired 2026-12-04: the backend is unfrozen for release 2 (D46)._
- **X2: Real "save/bookmark" for careers**: no endpoint. Saved = YES/MAYBE reflections (R6.3). Browser-only bookmarks were rejected because they don't follow the student across devices.
- **X3:** _Retired 2026-12-04: promoted to In-Scope as R15._
- **X4: Third-party analytics / tracking**: conflicts with the backend's minors' data minimization (B-N2.8).
- **X5: PWA / offline support**: the pilot runs online on school devices.
- **X6: Marketing landing page**: `/` only redirects (R2.1). Students arrive through a counselor or a direct link.
- **X7: Mobile-first design**: desktop-first everywhere. Mobile only has to stay usable (N4.2).
- **X8: Reflection/intake draft autosave**: not chosen as stretch. Forms are short.
- **X9: Counselor student search/filter**: not chosen as stretch. Pilot counselors have ≤300 students and the list is sorted by activity.
- **X10:** _Retired 2026-12-04: account deletion and data export are now R21 and R19.3/R20; email change moves to X21; admin password reset stays backend S2 with frontend S4._
- **X11: Content management UI**: content arrives through Flyway migrations (backend X4).
- **X12: Internationalization**: the pilot is English only (backend X11).
- **X13:** _Retired 2026-12-04: guides promoted to In-Scope as R18; assignments moved to Stretch as S6._
- **X14: Per-user theme choice**: one admin-chosen theme keeps a shared identity (R13.2).
- **X15: Free-form theme colors**: admins pick from contrast-checked presets only (R13.1), so unreadable or brand-copying palettes can't be entered.
- **X16: Live theme push (websockets/SSE) or theme refetching**: the theme changes rarely; next full load is enough (R13.8).
- **X17: Per-school or per-counselor themes**: one pilot, one admin, one theme.
- **X18: More than four presets**: not now. Adding one later is data plus a token-check entry, not code.
- **X19: Admin activity export, retention, or other admin actions**: the log holds theme changes and counselor create/(de)activate only. Retention is decided with the FERPA review (backend X17); sign-ins and profile/password changes aren't logged.
- **X20: New fonts**: Geist only; weight and size carry the hierarchy.
- **X21: Email change**: no API, and it needs email verification (backend X5, X18).
- **X22:** _Retired 2026-12-04: moved to Stretch as S15._
- **X23: Phase 3 counselor-required workflows**: skill analysis, resume creation, internship/shadowing search, counselor guidance/approval. _Later phase:_ needs a full counselor workflow.
- **X24:** _Retired 2026-12-04: moved to Stretch as S15._
- **X25: Admin UI for content management**: _Later phase:_ the seed agent and Flyway migrations cover content for now.
- **X26: Email (verification, password-reset links, notifications)**: _Later phase:_ avoids provider cost/setup in the MVP.
- **X27: Connecting students to real professionals**: _Later phase:_ the long-term vision, built once the content model is proven.
- **X28: Native mobile app**: _Later phase:_ the Next.js web frontend comes first.
- **X29: Payments / subscriptions**: _Later phase:_ not needed for a pilot.
- **X30: Media upload / self-hosted media**: _Later phase:_ the MVP uses external embeds only, at $0 cost.
- **X31: AI-generated content / ML recommendations**: _Later phase:_ rule-based tag affinity is enough for MVP data volumes.
- **X32: Internationalization**: _Later phase:_ the pilot is English only.
- **X33:** _Retired 2026-12-04: replaced by R42 (AWS Lambda behind CloudFront, D96)._
- **X34: Frontend (Next.js + React)**: _Later phase:_ built separately against this API's OpenAPI contract.
- **X35: Recomputing affinity when career tags change**: _Later phase:_ easier once semantic embeddings replace the tag model (see R30.8).
- **X36: Verdict-weighted affinity**: _Later phase:_ verdicts are stored now, so the weighting can be tuned from pilot data.
- **X37: Forced re-acceptance of new terms versions**: _Later phase:_ the MVP only records the accepted version (R25.12).
- **X38: Audit-log retention policy**: _Later phase:_ decide alongside the FERPA / district data review before a real school pilot. Covers the R35.6 admin activity log too, as do exports of either log.
- **X39: Email change**: _Later phase:_ needs email verification (X26).
- **X40:** _Retired 2026-12-04: promoted to In-Scope as R40.1._
- **X41: Storing theme colors, per-user or per-school themes**: _Not planned:_ the backend stores one app-wide preset id (R35.9).
- **X42: Logging other admin actions**: _Not planned for now:_ sign-ins and profile/password changes aren't logged. The R35.6 action list can grow later.

## Non-functional

### N1: Performance `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N1.1 | Fast first load | Lighthouse desktop performance ≥90 on `/signin` and `/student/feed` (production `standalone` build) | `✅` |
| N1.2 | Fast in-app navigation | Client-side navigation between portal pages renders the new page (skeleton or content) in <500 ms against the local dev backend | `✅` |

### N2: Security & privacy `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N2.1 | No credentials or tokens in JS-readable storage | Nothing auth-related goes in `localStorage`/`sessionStorage`. The session stays in the backend's HttpOnly cookie. Only the CSRF cookie is read by JS | `✅` |
| N2.2 | CSRF header on every state-changing call | A Vitest test asserts that the client adds `X-XSRF-TOKEN` to POST/PUT/PATCH/DELETE. Playwright flows succeed with CSRF enabled on the backend | `✅` |
| N2.3 | Guards are UX, not security | The backend enforces every permission. The frontend never hides data it received; it just doesn't request what the role can't see | `✅` |
| N2.4 | Safe embeds and links | Embed iframes use `sandbox` with only the permissions players need (`allow-scripts allow-same-origin allow-presentation`). External links use `rel="noopener noreferrer"`. A CSP set in `next.config.ts` `headers()` (same in dev and prod) contains `frame-src` limited to the 8 hosts in the backend's `career.embed-hosts`, `object-src 'none'`, `base-uri 'self'`, `form-action 'self'` and `frame-ancestors 'none'`. It has no `script-src`, because per-request nonces would make every page dynamic; N2.6 covers scripts | `✅` |
| N2.5 | Open-redirect safe `next` | `/signin?next=https://evil.com` and `next=//evil.com` both land on the role's home | `✅` |
| N2.6 | No third-party scripts | The production build loads no scripts or fonts from third-party origins (fonts are self-hosted from the bundled `geist` package; the metrics chart is plain CSS, with no chart library) | `✅` |

### N3: Accessibility `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N3.1 | WCAG 2.1 AA basics | `@axe-core/playwright` reports zero serious or critical violations on every page in the Page map | `✅` |
| N3.2 | Keyboard operable | Each role's e2e happy path (N6.2) also passes with keyboard only (Tab/Enter/Space/arrow keys), including the 1–10 scale and dialogs. Focus is visible and trapped inside open dialogs | `✅` |
| N3.3 | Labelled inputs and errors | Every input has a label. Field errors are tied to their input via `aria-describedby` and announced | `✅` |
| N3.4 | Color contrast, every preset | For each of the four presets, the slot pairs that carry text (foreground, primary-foreground, highlight-text, positive-foreground, destructive-foreground, muted-foreground on their grounds, and the MAYBE chip tint) meet 4.5:1, enforced by the token check (N6.5). `highlight` is fill-only and never text. The axe scan (N3.1) also runs `/signin`, `/student/feed` and `/admin/settings` under each preset | `✅` |
| N3.5 | Theme card is accessible | The R13.5 radios are keyboard operable (arrow keys move, Space selects) and each one's accessible name is the preset name. Swatches and mock cards are `aria-hidden`. Save success/failure toasts are announced, and focus stays on Save | `✅` |
| N3.6 | Explore works without gestures | Every swipe has a button and an arrow-key equivalent (R14.3). With `prefers-reduced-motion` the card changes with no slide or fling animation. The axe scan (N3.1) covers `/student/explore` | `✅` |
| N3.7 | Charts have text equivalents | The comparison chart (R16.3) and the insights chart (R15.2) each have a table with the same numbers, reachable by screen readers | `✅` |
| N3.8 | Dark presets pass AA | The token check (N6.5) asserts the N3.4 text/ground pairs at 4.5:1 for every preset's dark variant, and the axe scan runs `/student/explore` and `/student/journey` in dark mode | `✅` |

### N4: Compatibility `🔵`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N4.1 | Browsers | Last 2 versions of Chrome, Edge, Firefox and Safari. Playwright runs on Chromium, Firefox and WebKit (WebKit needs HTTPS for the prod `Secure` cookie, see R12.4) | `🔵` |
| N4.2 | Screen sizes | Designed for ≥1280 px. At 1024 px and 768 px wide, no horizontal page scroll and every action still works (below 1280 px the sidebar collapses into a top bar with a "Menu" button) | `✅` |
| N4.3 | Explore on touch | At 768 px in Playwright's touch emulation, a horizontal drag past a threshold swipes the card, and a vertical scroll doesn't | `✅` |

### N5: Usability `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N5.1 | A student finishes the core loop unaided | From a fresh signup, the student reaches a submitted reflection with at most these clicks on top of reading pages: Start → Next × pages → Reflect → Submit | `✅` |
| N5.2 | Consistent error copy | Every backend status a page can receive (400/401/403/404/409/429/5xx) has written copy (R1–R10). A raw JSON or stack text never shows, and neither does the backend's free-text `detail`. The one exception is per-field `errors[]` messages, which show under their inputs as R1.5 requires | `✅` |
| N5.3 | No brand look-alikes | Before R13 merges, HISTORY.md records, for each preset, its `primary` + `highlight` pair, the nearest well-known brands that use a similar pairing, and why it isn't a look-alike. Drafted by Claude, signed off by the developer (draft recorded in HISTORY.md under D40–D45, "N5.3 brand check"; developer sign-off pending) | `✅` |
| N5.4 | Zero-click start | After signup the student is on Explore and can swipe with no extra click. The unlock progress (R14.5) is visible without scrolling at 1280 px | `✅` |

### N6: Maintainability `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N6.1 | Unit/component tests | Vitest + Testing Library cover the API client (CSRF, problem+json parsing, 401 handling), the R6 stat computation and the reflection form validation. `pnpm test` is green | `✅` |
| N6.2 | E2E happy path per role | Playwright, against `./mvnw spring-boot:run` (dev) with the demo accounts (password `demo`). Every run signs up with a unique `e2e+<timestamp>@…` email, and `pnpm e2e:reset` deletes `../iterative-reflection-backend/data` for a clean start. Includes one flow from a clean browser with no cookies (CSRF bootstrap, R11.3): a student signs up, reflects ×3, handles the intake modal, sees My Journey. A counselor views the student's detail. An admin creates a counselor, and that counselor's first sign-in forces a password change | `🔵` |
| N6.3 | CI | A frontend job in the root `.github/workflows/ci.yml` (Node 24, pnpm through corepack) runs `pnpm lint`, `pnpm typecheck` and `pnpm test` on every push and PR. E2E and smoke run locally (they need the backend) | `🔵` |
| N6.4 | Config by env | Public values are fixed at build time: `NEXT_PUBLIC_TERMS_VERSION` (default `2026-11-18`). `BACKEND_URL` (default `http://localhost:8080`) is only used by the dev rewrite. The production server needs no runtime env vars, and nothing is hard-coded per environment | `✅` |
| N6.5 | Color-slot rule and token check | Components and pages use only named color slots (`background`, `surface`, `foreground`, `muted`, `muted-foreground`, `border`, `primary`, `primary-foreground`, `highlight`, `highlight-text`, `positive`, `positive-foreground`, `destructive`, `destructive-foreground`, `ring`) and never raw values. Raw values live only in `globals.css`. A Vitest token check (`src/lib/theme/tokens.test.ts`) reads the slot values per preset, asserts WCAG AA on the text/ground pairs, and fails on hex, `rgb()`, `oklch()`, `hsl()` or Tailwind palette classes in source | `✅` |
| N6.6 | Theme e2e | Against the dev stack: the admin selects `harbor`, saves, sees the toast, `<html data-theme="harbor">` and the "Last changed" line, and the activity tab lists the change. A fresh signed-out context then opens `/signin` with `data-theme="harbor"`. The test resets the theme to `grove` afterwards | `✅` |
| N6.7 | Release 2 e2e | The N6.2 student flow becomes: signup → Explore × 10 (one undo) → unlock → reflect × 3 → intake → My Journey → Compare. Separate flows cover the counselor export, the admin deactivate/restore, guides and dark mode. Every new page is in the axe scan | `⬜` |

_Skipped areas:_ reliability/availability (the frontend is a stateless, client-rendered Node server, so uptime belongs to hosting and the backend), scalability (300-student pilot, and the backend is the bottleneck), cost (the budget is backend N6.4, which covers the whole stack), data retention (the frontend stores no data, only the backend does).

### N7: Performance `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N7.1 | API latency | p95 < 300 ms for every endpoint, measured locally with seed data plus a synthetic load of 300 students × 20 reflections | `✅` |
| N7.2 | Feed query latency | `GET /api/feed/next` p95 < 100 ms under the N7.1 dataset | `✅` |
| N7.3 | Swipe latency | `POST /api/explore/{careerId}/swipe` and `GET /api/explore/next` p95 < 100 ms under the N7.1 dataset | `✅` |
| N7.4 | Export latency | `GET /api/students/me/export` for a student with 30 reflections (with history) and 27 swipes returns in < 2 s | `✅` |

### N8: Security & privacy `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N8.1 | Session auth via Spring Security, with sessions stored server-side in Spring Session JDBC | The cookie is HttpOnly, Secure (prod) and SameSite=Lax. The session ID rotates on login (prevents session fixation). A session survives an app restart. The session tables come from Flyway migrations that are portable per R34.4 | `✅` |
| N8.2 | Session timeouts | Idle 30 min and absolute 12 h. Expired sessions return 401 | `✅` |
| N8.3 | CSRF protection on state-changing requests | A POST/PUT/DELETE without a valid CSRF token returns 403 | `✅` |
| N8.4 | CORS restricted to the configured frontend origin | A request from any other origin is blocked by CORS. The origin comes from config | `✅` |
| N8.5 | Login rate limiting | The 6th failed attempt within 15 min for the same account or IP returns 429. Rate-limit counters (here and R26.6) are kept in memory and may reset on restart | `✅` |
| N8.6 | Role- and ownership-based authorization on every endpoint | Tests cover: a student can't read another student's data, a counselor gets 403 on unlinked students, and non-admins get 403 on `/api/admin/**` | `✅` |
| N8.7 | Error responses don't leak internals | No stack traces or SQL in any response body | `✅` |
| N8.8 | Minors' data minimization | Only the fields in R25–R33, R35–R41 are stored (R35 holds no student data). Release 2 adds swipes (student, career, direction, UTC timestamp) and `acceptedPrivacyVersion`. The birthdate is used only for the age gate and never persisted (R25.13). No third-party tracking | `🟡` release 2 fields not yet checked |
| N8.9 | Exports hold only their own student's data | A test exports two seeded students (R40.3, R40.4) and asserts neither file contains the other's id, email, reflections or swipes, and no file contains a password hash | `✅` |

### N9: Reliability `🔵`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N9.1 | Consistent error format | Every error is RFC 7807 `application/problem+json`. Validation errors list each failing field | `✅` |
| N9.2 | No partial writes on multi-step operations | Reflection + affinity (R30.5) and intake + seeding (R31.4) are transactional, and tests force a failure to prove the rollback | `✅` |
| N9.3 | Reflection history is never hard-deleted, except by the account purge | Edits create new versions, and no endpoint deletes reflection history. The only path that removes it is the R41.4 purge of a whole account | `✅` |
| N9.4 | Concurrent edits don't double-count | Reflections and affinity rows use optimistic locking (`@Version`), so a stale edit returns 409. A unique (student, career) constraint means a double-submitted reflection can't create two reflections. A test fires two concurrent submits and asserts that only one counts toward affinity | `✅` |
| N9.5 | The purge is idempotent and self-healing | Running the R41.4 job twice purges nothing extra. A run that fails part-way leaves no half-deleted student (one transaction per student), and the next daily run purges what was missed | `🔵` |

### N10: Maintainability & extensibility `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N10.1 | Modular monolith boundaries enforced | The `ApplicationModules.of(MvpApplication.class).verify()` test passes. Modules: identity, counselor, career, feed, reflection, intake, admin, settings and platform (shared web/security plumbing), with later ones (guide, assignment) added without touching the existing internals. `settings` depends on no other feature module | `✅` |
| N10.2 | Cross-module communication only via public APIs or application events | The Modulith verify test catches any access to another module's `internal` package | `✅` |
| N10.3 | Integration tests per module | Each module has ≥1 `@ApplicationModuleTest`. `./mvnw verify` is green | `✅` |
| N10.4 | API contract published for the frontend | springdoc serves `/v3/api-docs` and Swagger UI in `dev`, and every endpoint has request/response schemas | `✅` |
| N10.5 | Continuous integration | A GitHub Actions workflow runs `./mvnw verify` on Java 25 for every push and PR, and a failing build blocks the merge | `✅` |

### N11: Operability `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N11.1 | Health and metrics | `/actuator/health` is public. `/actuator/prometheus` and the other actuator endpoints require ADMIN (or aren't exposed in prod) | `✅` |
| N11.2 | Structured logs with a request ID | Every log line is JSON with a `requestId`, and the request ID is returned in an `X-Request-Id` response header | `✅` |
| N11.3 | Pilot metrics exported to Prometheus | `/actuator/prometheus` exposes gauges matching R33.5 (student count, % ≥3 reflections, % intake completed) | `✅` |

### N12: Cost & portability `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N12.1 | Runs on a single small instance | The app starts and passes N7 with `-Xmx512m`, so it fits a t4g.small-class EC2 instance (2 GB) | `✅` |
| N12.2 | No paid third-party services in this phase | The dependency list has no paid SaaS. Media is external embeds | `✅` |
| N12.3 | Profile-based DB switch | The `dev` profile uses H2. The `prod` profile reads Postgres connection settings from env vars, with no code changes | `✅` |
| N12.4 | Hosting stays within budget (D101) | The deployed stack (R42: CloudFront, frontend, backend, datastore, schedule) costs ≤ $20/month at pilot load (300 students), shown by the AWS cost explorer for the first full month | `⬜` |

### N13: Data `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N13.1 | Seed data is idempotent | See R34.3 | `✅` |
| N13.2 | Timestamps are stored in UTC | Every timestamp column is `TIMESTAMP WITH TIME ZONE`, or an Instant serialized as ISO-8601 UTC | `✅` |

### N14: API conventions `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N14.1 | List endpoints are paginated | Every list endpoint accepts `page`/`size` (default 20, max 100, larger values clamped) and returns page metadata. This covers R26.4, R29.6 history, R29.7, R32.1, R33.3, R33.6 and R35.8 | `✅` |
| N14.2 | List endpoints have a defined default sort | Reflections sort by `updatedAt`, newest first. Counselor students sort by last active, newest first (R32.1). The audit log and the admin activity log (R35.8) sort newest first | `✅` |

_Skipped areas:_ backups and uptime (move to the R42 deploy phase), accessibility and browser compatibility (backend only, so they belong to the Next.js frontend), usability (frontend concern; the API supports it through clear errors and `intakePromptDue`), i18n (the pilot is English only, X32), scalability beyond the pilot (a single instance covers 300 students; revisit in the EC2 phase).

## Decisions

- **D1:** Review mode comes from the reflections list (R4.5): the experience response has no "reflected" flag.
- **D2:** Edit prefill reuses the reflections list (R5.4): there's no single-reflection GET, and `ReflectionView` already carries the answers and verdict.
- **D3:** _Retired 2026-11-29: replaced by D27._
- **D4:** Concurrent-edit copy (R5.6): the backend's 409 is an optimistic-lock collision.
- **D5:** _Retired 2026-11-29: replaced by D21._
- **D6:** Client-side guards, no middleware (R2.2): middleware would need a backend call per navigation.
- **D7:** Unexpected 403s re-run the guards (R2.7): N5.2 needed copy for every status, and only R9.5 covered 403.
- **D8:** Placeholder terms (R1.7): version `2026-11-18`, marked as a draft.
- **D9:** "Deployable" means deploy-ready plus a local rehearsal (R12): the backend has no deploy setup yet, so a real host waits for its EC2 phase.
- **D10:** Node `standalone`, not static export (R12.1): static export can't use `headers()` (CSP) or plain `[id]` dynamic routes.
- **D11:** nginx splits `/api` in prod, the Next rewrite is dev-only (R11.2): Next fixes rewrites at build time, and the extra hop would hide client IPs from the backend's login limiter.
- **D12:** Public config is build-time (N6.4): `NEXT_PUBLIC_TERMS_VERSION` is written into the bundle.
- **D13:** HTTPS in the rehearsal via mkcert (R12.4): the prod session cookie is `Secure`, and WebKit doesn't accept that on `http://localhost`.
- **D14:** Backend image via buildpacks (R12.3): keeps `../iterative-reflection-backend` frozen, with no Dockerfile added there.
- **D15:** Smoke test against the rehearsal (R12.5): dev demo accounts don't exist in prod, so N6.2 can't run there.
- **D16:** Scoped CSP without nonces (N2.4): a strict `script-src` needs per-request nonces, which would make every page dynamic.
- **D17:** Node 24 LTS (R12.1, N6.3).
- **D18:** E2E data hygiene (N6.2): unique emails per run plus `pnpm e2e:reset`, because dev H2 is file-based and keeps data.
- **D19:** Generated schema is committed (R11.4): OpenAPI is only on in dev.
- **D20:** Repo layout: the frontend lives in the root repo as a sibling of `iterative-reflection-backend/`, on `spec/frontend`, with its own job in the root CI workflow.
- **D21:** CSRF behaviour, verified on the running backend (R11.3): `XSRF-TOKEN` is issued on any GET that loads the token, including the anonymous 401 from `GET /api/me`; a POST never issues it.
- **D22:** A CSRF 403 is identical to a role-denial 403
- **D23:** Sign-in/sign-up 401s don't fire `onUnauthorized`: there it means wrong credentials, not an expired session.
- **D24:** CORS forces the dev port (R11.2): the backend only accepts `Origin: http://localhost:5173` (`app.frontend-origin`); anything else gets a text/plain 403 "Invalid CORS request" through the dev rewrite.
- **D25:** Client built on `openapi-fetch`
- **D26:** `vitest.config.ts` renamed to `.mts` (ESM in a CommonJS package).
- **D27:** No parallel experience fetch (diverges from R3.2): the real `GET /api/feed/next` card already carries `lastViewedPage` (and the generated schema has it), so "Start" / "Continue (page n of m)" is computed from the card alone (`src/lib/feed/model.ts`).
- **D28:** "n" is `lastViewedPage`: Continue shows how many pages are already viewed, out of `lastPage`.
- **D29:** Palette and slots: Grove is `background #edefeb`, `surface #ffffff`, `foreground #121511`, `primary #315c3b` (+ white text), `highlight #e5c96b`, `highlight-text #7f6716`, `positive #d6e4e8` (+ `#315c3b` text) (primary and highlight revised in update 2; update 1 shipped `#163300` / `#f08952` / `#a25a0e`), neutral `muted`/`muted-foreground`, and `destructive` red (`#e7000b`) with `destructive-foreground` `#ffffff`.
- **D30:** Lime dropped as a leading color: forest green with lime is a well-known fintech brand's signature.
- **D31:** NO isn't red: a NO verdict is a legitimate, useful answer ("not for me"), not an error.
- **D32:** `highlight` is fill-only: the highlight (update 1 `#f08952` about 2.5:1 on white; now gold `#e5c96b`, about 1.6:1) is, below the 3:1 bar for meaningful graphics and far below 4.5:1 for text.
- **D33:** MAYBE chip is a real tint, painted over an opaque surface: a translucent `highlight` tint fails AA over the page `background` (10% gives 4.21:1) but passes over white (10% gives 4.81:1).
- **D34:** Selected verdict is marked without color alone: in single-select segmented controls the selected option gets a 2px `foreground` outline and a check icon on top of its verdict fill (selected NO is only `muted`, about 1.1:1 on the page, so the fill alone was not enough).
- **D35:** `destructive-foreground` slot: destructive buttons used `primary-foreground`, which only works while the two happen to match.
- **D36:** Review-mode page jumper: the current page button is `outline` with a heavier `foreground` border and `aria-current="page"`, not primary-filled, so "Edit reflection" is the screen's one primary button.
- **D37:** One verdict type: `src/lib/verdict.ts` exports `VERDICTS`, `Verdict`, `VerdictCounts` and `isVerdict`; `verdictStyle` takes a `Verdict`, and `VerdictBadge` renders nothing for unknown values instead of falling back to NO.
- **D38:** ProgressBar takes a fraction: the bar fill comes from the model's `progress` / `fraction`; `value` and `max` are only the ARIA numbers.
- **D39:** Explored count has no total: no endpoint exposes the number of careers, and the backend is frozen. "n careers explored" counts reflections (abandons are invisible to students) and is hidden at 0.
- **D40:** Four value sets, same 15 slots: all share `surface #ffffff` and `destructive #e7000b` / `destructive-foreground #ffffff`.
- **D41:** Theme loading: `GET /api/settings/theme` is fetched once per full page load (`staleTime`/`gcTime` infinite, no retry, no focus or reconnect refetch, no polling).
- **D42:** `localStorage` hint (`ir-theme`): an inline head script (`THEME_HEAD_SCRIPT`) applies the last-seen id before first paint; the server answer then overwrites attribute and hint.
- **D43:** Fallback to grove: a failed request, an unknown id or a missing value resolves to `grove` with no toast, error or retry panel.
- **D44:** Saves apply immediately: on a successful save the admin's page updates with no reload (attribute, hint and both theme queries).
- **D45:** Denied badge is a solid fill (found in close-out): the Denied outcome badge used `bg-destructive/10 text-destructive`, which failed color contrast on `/admin/audit` (destructive text on a faint tint over the tinted page background).
- **D46:** Backend unfrozen for release 2 (backend D32): missing data comes from new endpoints instead of client-side workarounds.
- **D47:** Explore is the student home and the front of the funnel: 10 swipes unlock the reflection feed for good, and Explore stays home after the unlock (R14.1, R3.7).
- **D48:** Dark mode follows the system by default, with a Light / Dark / System toggle stored only in `localStorage` (R23).
- **D49:** Phases 02 and 03 (R3–R10, built but unverified) are verified before any release 2 work starts.
- **D50:** Terms, privacy and contact are static, versioned pages; one signup checkbox accepts terms and privacy; contact is an email link from build-time config, no form (R22).
- **D51:** Self-insight is a My Journey tab and never shows raw affinity numbers (R15).
- **D52:** Comparison takes 2–3 reflected careers only, picked in My Journey (R16).
- **D53:** Swipe has button and arrow-key equivalents to the gesture (R14.3, N3.6).
- **D54:** Lighthouse (N1.1) is run by hand on the production standalone build, with the cookie-attach method for signed-in pages, and the scores are recorded in HISTORY; no Lighthouse dependency or script is added.
- **D55:** In phase 02 the student-loop e2e specs run on Chromium, Firefox and WebKit against the dev backend (N4.1); the axe, keyboard and layout checks (N3.1, N3.2, N4.2) run on Chromium only.
- **D56:** Phase 03 verifies R10.1–R10.7 only; R10.8 (release 2) waits for a release 2 phase, so R10 stays `🟡` until it lands (R10, D49).
- **D57:** Phase 03 re-runs the existing axe sweep and keyboard-only paths for the counselor and admin pages and fixes any failure there; the N3.1/N3.2 tags are moved by phase 02, which lists them (R9, R10, D49).
- **D58:** A gap found while verifying is fixed in code to match its R row; the row is amended only when the dev backend's real behaviour makes the criterion impossible (R9, R10, D49).
- **D59:** Multiple counselors per student: allowed (R26.5).
- **D60:** Exploration ratio and affinity weights: configurable properties (R28.4, R30.6).
- **D61:** Tag taxonomy: drafted by the seed agent and approved by the project owner (R27.5).
- **D62:** FERPA / district data agreements: assumed not required for now.
- **D63:** Success criteria lowered (2026-11-18): ≥60% reflect on ≥3 careers (was ≥5), ≥20% complete intake (was ≥30%).
- **D64:** Abandon instead of forced reflection (R28.7, R28.8): only after opening the experience.
- **D65:** Feed card stored when served (R28.1): stops refreshes from re-rolling the exploration slot.
- **D66:** Affinity is score-only and isn't recomputed when tags change: both deferred (X35 semantic embeddings, X36 verdict weighting).
- **D67:** Counselors get full history, reads are audit-logged (R26.8, R32.6): student-visible log and retention policy deferred (X38, X40).
- **D68:** Birthdate not stored (R25.13): only `ageVerifiedAt`, for minors' data minimization.
- **D69:** Sessions in Spring Session JDBC (N8.1): restarts don't log users out.
- **D70:** Taxonomy approved with a trade-school cluster (R27.5): 9 clusters including "Skilled Trades (Trade School)" (Electrician, Welder, Plumber), with Education Path kept. 31 tags, 27 careers.
- **D71:** Layered packages inside each module: `internal.{domain, repository, services, integration, controller, dto}`, with dependencies flowing controller → services → repository → domain.
- **D72:** Thin career service kept: `CareerService` only passes calls through.
- **D73:** Editing or viewing the history of an unreflected career returns 409, not 404: this follows from the "one career at a time" rule (R28.2).
- **D74:** Abandon only applies to the in-progress card: a second tap returns 409 instead of making the career final.
- **D75:** Re-abandon is final: abandoning a resurfaced career removes it for good and applies the penalty again (penalty × 2).
- **D76:** `GET /api/intake` added (beyond the spec): returns the student's current intake so the frontend can pre-fill the edit form.
- **D77:** Intake threshold configurable (beyond the spec): `intake.min-reflections`, default 3 (R31.1).
- **D78:** No default profile: the app refuses to start without one.
- **D79:** Dev uses file-based H2 (`./data/`, git-ignored): dev sessions survive a restart.
- **D80:** Prod trusts forwarded headers (`FORWARD_HEADERS_STRATEGY`, default `native`): the per-IP login limit sees the real client address.
- **D81:** Password change signs out the user's other sessions: the current session is kept and rotated.
- **D82:** Demo accounts use password `demo`: dev only, flagged `demo` and left out of pilot metrics.
- **D83:** Pilot-metrics endpoint is computed fresh, while the Prometheus gauges are cached: `pilot.metrics.cache-ttl`, default 30 s.
- **D84:** Deny by default: any new route is STUDENT-only until it's opened explicitly in `SecurityConfig`.
- **D85:** Seed content to check by hand: the 27 bls.gov links were written from memory.
- **D86:** Admin activity log is best-effort and written after commit (update 2): `AdminActivity` swallows a failed insert and logs it at WARN with the request ID.
- **D87:** `admin` module's first table (update 2): `admin_activity` (V20_1) is the first table owned by `admin`, which until now only orchestrated other modules.
- **D88:** N7.1 "every endpoint" means every endpoint: the perf check is extended to drive the 14 endpoints it doesn't measure today (update 2's admin activity and theme settings, plus the remaining writes) before the N7 run counts (phase 06).
- **D89:** N10.5's "blocks the merge" is enforced by a required status check on `main` naming the backend `verify` job, and proved once by a throwaway PR with a deliberately failing test that GitHub refuses to merge, closed unmerged (phase 06).
- **D90:** Backend unfrozen for release 2: new capabilities R36–R42 are added freely instead of a scoped "update 3".
- **D91:** A swipe is a small, configurable affinity nudge (`affinity.swipe-nudge`, ±0.1 per tag); the career stays unseen for the feed (R36.3).
- **D92:** The Explore deck holds careers not swiped, reflected on or abandoned; one undo; a re-swipe replaces the earlier nudge (R36.2, R36.4, R36.5).
- **D93:** Only the admin deletes accounts; students ask through the contact page (R41.1).
- **D94:** Deletion is deactivate for 30 days (restorable), then a hard delete; counselor-view audit rows are kept, anonymized (R41.2–R41.4).
- **D95:** Signup records an accepted privacy-policy version next to the terms version (R25.14); the pages themselves are static in the frontend.
- **D96:** Production moves from EC2 to AWS Lambda behind CloudFront, as the last phase of release 2, after the features are built and verified (R42).
- **D97:** Explore cards are their own seeded content per career, not derived from page 1 (R36.1).
- **D98:** The reflection feed unlocks permanently at 10 swipes; students with a reflection or abandon count as unlocked (R36.6).
- **D99:** A linked counselor can download a student's export, audit-logged; the admin can't (R40.4).
- **D100:** Swipes are visible only to the student and their export; counselors and pilot metrics don't see them, except the R33.7 unlock rate (R36.7).
- **D101:** Hosting budget: ≤ $20/month for the deployed stack (N12.4).
- **D102:** A content quality pass (R43) follows the release 2 features, to improve both Explore and the reflection feed through better seed content.
- **D103:** Insights and comparison live in a new `insight` module with no tables, reading only the feed, reflection and career public APIs (R37.1, R38.1).
- **D104:** Insights: top tags are those with affinity > 0 only (up to 5, ties by tag id); abandoned careers are every abandon row, as the counselor view lists them; score trends use each reflection's current version, grouped by question key and the UTC calendar month of `updatedAt`, unrounded (R37.1).
- **D105:** Compare takes `careerIds` comma-separated or repeated; duplicates count once, non-numeric ids return 400, the 400 checks run before the 409 check, careers come back in request order and a reflected career that is now retired is still compared (R38.1).
- **D106:** Guides have their own tables in the `guide` module with a seeded display order; career exposes its content-block rules as public API and guide's own after-migrate check applies them plus slug, title, summary and page rules; guide pages use the experience's block shape (R39.1, R39.2).
- **D107:** Phase 08's Flyway migrations are numbered V40_n; before its branch merges, they must sort above every version already on `main`, or are renumbered (R39.1).
- **D108:** Explore's swipes, deck, unlock and feed lock live in the `feed` module; explore card content lives in the `career` module, in its own tables, checked by the catalog's after-migrate validation and read through `CareerCatalog` (R36.1–R36.6).
- **D109:** Each student has one explore state row holding the unlock time (set in the swipe transaction that reaches 10 swiped careers) and the career the next undo removes (cleared by an undo); `swipeCount` is the number of careers the student currently has a swipe on, so a re-swipe doesn't add one and an undo takes one away (R36.4–R36.6).
- **D110:** A student holding an in-progress feed card counts as unlocked, alongside a reflection or abandon, so no career started before release 2 is stranded (R36.6, R33.7).
- **D111:** Swipe and undo errors: an unknown or retired career returns 404; a reflected or abandoned career returns 409; a missing or unknown direction returns 400; re-swiping an already swiped career is allowed (D92); undo with nothing to undo returns 409 (R36.3, R36.5).
- **D112:** Response shapes: `GET /api/explore/next` returns `{card: {careerId, title, tags, estimatedMinutes, hook, blocks}, exhausted: false}`, with the card's blocks in the experience's block shape; `GET /api/feed/next` always carries `locked` (false once unlocked); `GET /api/me` gives non-students `swipeCount: 0` and `exploreUnlocked: false`; pilot metrics add `studentsExploreUnlocked` and `percentExploreUnlocked` (R36.2, R36.6, R33.7).
- **D113:** Phase 07's Flyway migrations are numbered V30_n; before its branch merges, they must sort above every version already on `main`, or are renumbered (R36.1, R36.3).
- **D114:** Phase 13's frontend screens are verified by hand by the developer, end to end on a local deployment; the phase writes no new Playwright specs. Backend checks run through the HTTP integration tests and pure frontend logic through Vitest (N6.7, N3.6, N3.8, N4.3).
- **D115:** Phase 13's Flyway migrations are numbered V40_n for the release 2 features and V41_n for the R43 content pass; before its branch merges they must sort above every version already on `main`, or are renumbered (replaces D107, whose phase 08 merged into 13; R39.1, R43.5).
- **D116:** Both exports are fetched through the typed client and saved from a blob as `iterative-reflection-export-<date>.json`, so a 403 shows page copy instead of a raw response (R19.3, R20.1).
- **D117:** In phase 13 the R41.4 purge is a job that can be called but has no schedule; phase 14 schedules it (R42.4).
- **D118:** The Explore drag is hand-written with Pointer Events, no gesture library: a horizontal drag past 25% of the card's width swipes, and vertical movement scrolls the page (`touch-action: pan-y`) (R14.3, N4.3).
- **D119:** R13.10 (the carried-over CI, rehearsal and three-engine smoke run) moves to phase 14, with the deployment work it needs (R13.10, R12).
- **D120:** The R43.1 link check is a JUnit test, tagged so CI skips it and run by hand, that reads every career, explore card and guide block after Flyway migrates, checks the embed allowlist and opens each URL (R43.1, D85).
- **D121:** Exports and the access log live in a new `privacy` module with no tables, reading only other modules' public APIs (identity, counselor links and audit rows, reflection with history, intake, feed swipes, abandons and page progress) (R40.1, R40.3, R40.4).
- **D122:** The purge runs in the `admin` module. For each student, in one transaction, it calls a delete-student-data operation on each owning module's public API, has counselor anonymize that student's audit rows, then deletes the user in identity (R41.4, N9.5).
- **D123:** The mobile UI follows prototype variant P3 "Pearl Native": glass only where iOS adds it, a flat Pearl background, grouped white rows, plain filled buttons and large-title type. The Explore swipe animation is "Fade & shrink"; the other animations are undecided.
- **D124:** The mobile version has the student portal only. The counselor and admin portals are not part of it.
- **D125:** The mobile app is built in React Native, for iOS and Android from one codebase (X28, D123, D124).
- **D126:** On Android the mobile app follows prototype variant P3A "Android Material": the Pearl colors on Material conventions, with no glass anywhere. On iOS it stays P3 (D123, D125).
- **D127:** The web app follows prototype variant W3 "Pearl Reader" in all three portals: top navigation, one centred column, large titles, few boxes, one reflection question per step, in the Pearl and Graphite colors shared with mobile (D123).

## Open Questions

- **O1:** What are the real terms (R1.7)? A placeholder ships with `NEXT_PUBLIC_TERMS_VERSION=2026-11-18`: must be written, and the version bumped, before any school uses the app
- **O3:** Which runtime serves the Next frontend behind CloudFront (OpenNext on Lambda or another)? Decided in the deploy phase (R24, backend O2)
- **O4:** The real privacy-policy text and version, and the real contact address (R22.1, R22.2): must be settled before any school uses the app, like O1
- **O6:** Which runtime serves the Next frontend behind CloudFront (OpenNext on Lambda or another)? Decided in the R42 deploy phase
- **O7:** Where do sessions and rate-limit counters live on Lambda (leaning DynamoDB; alternative: serverless Postgres)? Decided in the R42 deploy phase; blocks R42.3
