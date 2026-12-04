# Iterative Reflection Frontend: Requirements

_Last updated: 2026-12-04_

## Summary

**Problem:** The Spring Boot API for the career-discovery loop is done, but there's nothing a student, counselor or admin can actually use. Students need a web app to work through one career at a time and reflect on it. Counselors need a read-only view of the students linked to them. Admins need a way to onboard counselors and track pilot success.
**Users:** High-school students (13+), mostly on school Chromebooks or laptops. Counselors and one admin, on desktop.
**Success looks like:** A student can go from sign-up through 3 reflections, the intake prompt, and seeing YES/MAYBE careers in My Journey, with no help and no dead ends. A counselor can see that student's detail. An admin can create that counselor and read the pilot metrics. All three are covered by Playwright e2e tests against the dev backend. Release 2 (R14–R24): a new student lands on Explore, unlocks the reflection feed after 10 swipes, and can compare reflected careers; ≥60% of students reach the unlock and ≥30% of students with ≥3 reflections open a comparison (backend success line).
**Constraints:** Solo developer, no deadline. Runs locally, and is deploy-ready: a Node `standalone` build plus a local docker-compose rehearsal of prod (R12). Next.js 16 App Router + React 19 + TypeScript, Tailwind + shadcn/ui, TanStack Query. The backend is unfrozen for release 2 (D46): new endpoints come from its R12–R18. Phases 02/03 are verified before any release 2 work starts (D49). Production is AWS behind CloudFront ([B-R18]) within ≤ $20/month ([B-N6.4]). Desktop-first for every portal. IDs like [B-R4.7] point to `../iterative-reflection-backend/docs/REQUIREMENTS.md`. Visual identity: curious, supportive, grounded. Minimal: color is an accent, never the main event, and no palette may resemble a specific company's brand. Update 2 success: the admin switches to `harbor`, and a student's next page load (sign-in included) is harbor with no Grove flash, every preset passes AA, and the brand check is recorded.

**Status tags:** `⬜` new · `🟡` partial · `🔵` built, not verified · `✅` verified.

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

### R3: Student Career Feed (`/student/feed`) `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R3.1 | Shows exactly one career card from `GET /api/feed/next` | The card shows the title, summary, tags (as chips) and "~N min". No other careers are listed or browsable | `🟡` |
| R3.2 | Start / Continue | The feed card carries both `lastPage` and `lastViewedPage`, so the label comes from the card alone, with no extra fetch. The button reads "Start" when there's no progress yet, and "Continue (page n of m)" otherwise. Viewing a page refreshes the feed, so the label is never stale. It opens `/student/careers/[id]` | `🟡` |
| R3.3 | The card is stable | Refreshing or signing out and back in shows the same card until it's reflected on or abandoned (backend [B-R4.1]) | `🟡` |
| R3.4 | Exhausted state | `{career: null, exhausted: true}` shows "You've explored every career." with a link to My Journey, not an error | `🟡` |
| R3.5 | Intake prompt modal | When `/api/me` returns `intakePromptDue: true` on the feed, a modal offers "Fill it in" (→ `/student/intake`) and "Not now" (`POST /api/intake/dismiss`). After either choice the modal doesn't come back on reload | `🟡` |
| R3.6 | Progress | While the student has fewer than 3 reflections, the card shows a progress bar and "n of 3 reflections" toward unlocking the intake, and the line goes away after the 3rd. Once n > 0 the feed shows "n career(s) explored" (n = reflections; hidden at 0). There is no "of N" total yet: no endpoint exposes the career count | `🟡` |
| R3.7 | Locked feed before the unlock | While `GET /api/feed/next` returns `locked: true` [B-R12.6], the feed shows "n of 10 swipes to unlock reflection" with a progress bar and a link to Explore, and no card | `⬜` |

### R4: Career experience (`/student/careers/[id]`) `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R4.1 | Renders one page at a time from `GET /api/careers/{id}/experience`, with Previous/Next and a "Page n of m" indicator | Every block type renders: TEXT (paragraphs), VIDEO_EMBED and AUDIO_EMBED (sandboxed `iframe`), IMAGE_URL (`img` with alt text), EXTERNAL_LINK (opens in a new tab with `rel="noopener noreferrer"`) | `🟡` |
| R4.2 | Progress is saved per page | Showing page n calls `POST /api/careers/{id}/pages/{n}/viewed`. Reopening the career resumes at `lastViewedPage` | `🟡` |
| R4.3 | Reflection unlocks on the last page | The "Reflect on this career" button appears only on page `lastPage` and goes to `/student/careers/[id]/reflect` | `🟡` |
| R4.4 | Abandon | From page 1 on, an "This isn't for me" button opens a confirm dialog. Confirming calls `POST /api/careers/{id}/abandon` (204), then returns to `/student/feed`, where a new card appears | `🟡` |
| R4.5 | Review mode for reflected careers | The experience response doesn't say whether a career is reflected on, so the page checks `GET /api/students/me/reflections` (shared TanStack Query cache) for its `careerId`. A reflected career shows every page with free navigation and no Abandon button, plus an "Edit reflection" button on every page. This works from My Journey and from a bookmarked URL alike | `🟡` |
| R4.6 | Blocked careers | A 409 or 404 (the career isn't the in-progress card, isn't reflected on, or is retired) shows "This career isn't available right now." with a link to the feed | `🟡` |
| R4.7 | Experience progress bar | A bar under the page header fills in proportion to "Page n of m" (n/m), on Next, Previous and in review mode. It has `role="progressbar"` with the current page and total, and the text indicator stays | `🟡` |

### R5: Reflection form (`/student/careers/[id]/reflect`) `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R5.1 | One scrolling form built from `GET /api/reflection-questions` | Each active question shows its prompt, a 1–10 segmented control (min/max taken from the API) and its optional open prompt as a collapsible textarea (≤1000 chars, with a live counter). The final "Would I genuinely enjoy this?" verdict is YES / MAYBE / NO | `🟡` |
| R5.2 | Client and server validation | Submit is disabled until every scale and the verdict are set. Any 400 per-field errors show next to the matching question | `🟡` |
| R5.3 | Submit a new reflection | `POST /api/careers/{id}/reflection` succeeds, then `/api/me` is refetched and the student goes to `/student/feed` (where R3.5 can show the intake modal) | `🟡` |
| R5.4 | Edit an existing reflection | There's no single-reflection GET. When the career's entry exists in `GET /api/students/me/reflections`, the form is prefilled from its `answers` and `verdict` and saves with `PUT`. Success returns to My Journey | `🟡` |
| R5.5 | No double submit | The submit button is disabled while the request is pending, and a client-side lock blocks a second send. A double-click sends exactly one request. (The backend can't catch duplicates: a repeated POST returns its in-progress 409, not "already reflected") | `🟡` |
| R5.6 | Stale or locked states | A 409 because the last page wasn't viewed sends the student back to the experience. Any other 409 on submit shows "not open for reflection" with a link to the feed. A 409 from a concurrent `PUT` (the backend's optimistic lock; requests carry no version, so stale tabs can't be detected) shows "Someone saved this reflection at the same time. Reload and try again." and refetches the reflection | `🟡` |
| R5.7 | Filled scale and verdict control | The 1–10 scale fills segments 1 to n in `primary` and leaves the rest empty (native radios, so keyboard and form state are unchanged). The verdict control picks its selected color from the shared verdict mapping (R6.6) | `🟡` |

### R6: My Journey (`/student/journey`): Saved Careers + Progress `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R6.1 | My Journey's Reflections tab gets its data only from `GET /api/students/me/reflections` | The page fetches every page at `size=100` and computes everything client-side. The Reflections tab calls no other endpoint (the Insights tab, R15, has its own) (other pages, e.g. R4.5 and R5.4, may reuse the same query) | `🟡` |
| R6.2 | Progress stat strip | Shows the number of careers reflected on, YES / MAYBE / NO counts, and the average score per dimension. The numbers match the reflection list exactly | `🟡` |
| R6.3 | "Saved" list = YES + MAYBE by default | Filter tabs are Saved (YES+MAYBE, default), YES, MAYBE, NO and All. Each row shows the career title, verdict badge and last-updated date, newest first | `🟡` |
| R6.4 | Rows open the career | Clicking a row opens `/student/careers/[id]` in review mode (R4.5). Each row also has an "Edit reflection" action | `🟡` |
| R6.5 | Empty state | With 0 reflections: "Reflect on your first career to see your journey here." with a link to the feed | `🟡` |
| R6.6 | Verdict colors and bar | One shared mapping styles every verdict chip, bar and badge: YES `positive`, MAYBE a `highlight` tint chip (painted over an opaque `surface`), NO neutral `muted` (red is reserved for destructive actions and Denied). The stat strip adds a horizontal bar with segment widths proportional to the YES / MAYBE / NO counts, with an accessible label listing them. The counts stay as text. One verdict kind renders a single full-width segment, and 0 reflections shows no bar | `🟡` |

### R7: Intake (`/student/intake`) `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R7.1 | Form built from `GET /api/intake/questions` | TAGS questions render as multi-select chips grouped by tag category. TEXT questions render as textareas. Adding a question in the DB shows up without frontend changes | `🟡` |
| R7.2 | New vs edit | When `GET /api/intake` returns 200, the form is prefilled and saves with `PUT`. On 404 it's empty and saves with `POST`. Success shows a toast and goes to the feed (new) or Settings (edit) | `🟡` |
| R7.3 | Not yet available | With fewer than 3 reflections (409 on submit), the page shows "The intake opens after your 3rd reflection." instead of the form | `🟡` |

### R8: Student Settings (`/student/settings`) `🔵`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R8.1 | One page with anchored cards: Profile, Password, My counselors, Interests | Each card can be reached by its `#anchor` | `🔵` |
| R8.2 | Change the display name | `PATCH /api/me` updates the name, and the user menu shows the new name without a reload. Email is shown read-only | `🔵` |
| R8.3 | Change the password | The form has current, new (≥12) and confirm fields. Mismatched new/confirm is blocked client-side. A wrong current password (400) shows on that field. On success: a toast, and the user stays signed in | `🔵` |
| R8.4 | List counselor links | Shows each link's counselor name, linked date, and an "Inactive" badge when `counselorActive: false` | `🔵` |
| R8.5 | Link a counselor by code | `POST /api/students/me/counselors`: 201 adds it to the list. 404 shows "Code not found." 409 shows "You're already linked to this counselor." 429 shows "Too many attempts. Try again in 15 minutes." | `🔵` |
| R8.6 | Revoke a link | A confirm dialog ("<name> will no longer see your reflections") calls `DELETE …/{id}`, and the row disappears | `🔵` |
| R8.7 | Interests card | Shows "Completed" or "Not filled in" (from `GET /api/intake` returning 200 or 404) and a button to `/student/intake` | `🔵` |

### R9: Counselor portal `🔵`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R9.1 | Join-code card on `/counselor/students` | Shows the code from `GET /api/counselor/me` and a Copy button that puts it on the clipboard and confirms with a toast | `🔵` |
| R9.2 | Rotate the join code | "Rotate" opens a confirm dialog ("The old code stops working. Linked students stay linked."). `POST /api/counselor/me/join-code/rotate` swaps in the new code | `🔵` |
| R9.3 | Linked-students table | From `GET /api/counselor/students`, paginated (20 per page, page controls). Columns: name, seen, reflected, abandoned, YES/MAYBE/NO, intake ✓, last active (relative time). Sorted by last active as the API returns it | `🔵` |
| R9.4 | Empty state | With 0 students: "No students yet. Share your join code above." | `🔵` |
| R9.5 | Student detail `/counselor/students/[id]` | Read-only sections: top 5 interests (tag + category), reflections (career, verdict, score per dimension, open answers, date), abandoned careers (career, last page reached, count) and intake answers. The page has no inputs that change student data. A 403 shows "This student hasn't shared their progress with you." | `🔵` |
| R9.6 | Counselor Settings | `/counselor/settings` reuses the Profile and Password cards from R8.2–R8.3 | `🔵` |

### R10: Admin portal `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R10.1 | Pilot metrics `/admin/metrics` | Tiles for total students, % with ≥3 reflections and % intake completed, plus a YES/MAYBE/NO bar chart, all from `GET /api/admin/pilot-metrics`. A note says demo accounts are excluded | `🔵` |
| R10.2 | Signup date filter | From/To date inputs send `from`/`to`. Clearing them returns to all-time. The filter is kept in the URL query | `🔵` |
| R10.3 | Counselor list `/admin/counselors` | Paginated table: name, email, join code, Active/Inactive badge, linked-student count | `🔵` |
| R10.4 | Create a counselor | A dialog with email, display name and temporary password (≥12) sends `POST /api/admin/counselors`. On 201 the new row appears and a notice says "Share this temporary password with the counselor. They must change it on first sign-in." 400/409 errors show per field | `🔵` |
| R10.5 | Deactivate / reactivate | A row action with a confirm dialog sends `PATCH /api/admin/counselors/{id} {active}`. The badge updates. The deactivate confirm warns that the counselor is signed out immediately | `🔵` |
| R10.6 | Audit log `/admin/audit` | Paginated table, newest first: counselor **name** (resolved from the admin counselor list, falling back to `#id`), student `#id`, an Allowed/Denied badge and the timestamp in local time. A student-id filter input sends `?studentId=` | `🔵` |
| R10.7 | Admin Settings | `/admin/settings` reuses the Profile and Password cards | `🔵` |
| R10.8 | Unlock-rate tile | `/admin/metrics` adds a "% unlocked Explore" tile from [B-R9.7], under the same date filter as R10.2 | `⬜` |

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


### R14: Explore (`/student/explore`) (release 2) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R14.1 | Explore is the student home (D47) | Sign-in, signup and `/` land a student on `/student/explore`, before and after the unlock. Once the deck is exhausted, the home becomes `/student/feed`. "Explore" is the first sidebar item | `⬜` |
| R14.2 | One explore card at a time from `GET /api/explore/next` [B-R12.2] | The card shows the title, hook, tags, "~N min", at most one video or image (sandboxed per N2.4) and up to 2 links (new tab, `rel="noopener noreferrer"`). No list of careers is shown | `⬜` |
| R14.3 | Swipe by gesture, button or key (D53) | Dragging right or the "Interested" button or → sends INTERESTED. Dragging left or "Not for me" or ← sends NOT_FOR_ME [B-R12.3]. The next card appears after the 204. Buttons are disabled while a swipe is pending, so one action sends one request | `⬜` |
| R14.4 | Undo the last swipe | An "Undo" button after a swipe calls `DELETE /api/explore/swipes/last` [B-R12.5] and brings that card back. It's hidden after an undo until the next swipe | `⬜` |
| R14.5 | Unlock progress | Until `exploreUnlocked`, Explore always shows "n of 10 swipes to unlock reflection" with a progress bar. The 10th swipe shows a one-time notice "Reflection unlocked" with a link to the feed | `⬜` |
| R14.6 | Empty deck | `{card: null, exhausted: true}` shows "You've seen every explore card." with a link to the feed, not an error | `⬜` |

### R15: Insights tab in My Journey (release 2) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R15.1 | My Journey gets Reflections and Insights tabs, kept in the URL (`?tab=insights`) | Reflections is the default and is today's page, unchanged. Insights loads `GET /api/students/me/insights` [B-R13.1] only when opened | `⬜` |
| R15.2 | Insights content (D51) | Top 5 interests as chips grouped by category, abandoned careers (title, last page reached) and the per-dimension average by month as a small chart with a table equivalent. No affinity numbers are shown anywhere. With 0 reflections it shows the R6.5 empty state | `⬜` |

### R16: Career comparison (`/student/compare`) (release 2) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R16.1 | Pick careers to compare in My Journey (D52) | Each reflection row has a checkbox. "Compare" is enabled with 2 or 3 ticked, disabled otherwise, and a 4th box can't be ticked. It opens `/student/compare?ids=a,b[,c]` | `⬜` |
| R16.2 | Side-by-side columns from [B-R14.1] | One column per career: title, verdict badge (R6.6), summary, tags, duration, then one row per dimension with each score and the highest score in that row marked (text plus a non-color marker), then the open answers per dimension | `⬜` |
| R16.3 | Grouped bar chart | One group per dimension, one bar per career, with a legend and an accessible table equivalent. Plain CSS/SVG, no chart library (N2.6) | `⬜` |
| R16.4 | Invalid selections | A 400 or 409 (wrong count, or a career not reflected on) shows "These careers can't be compared." with a link back to My Journey | `⬜` |

### R17: Celebration and reflection history (release 2) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R17.1 | Celebratory exhausted state | The R3.4 screen also shows total reflections, the YES/MAYBE/NO bar (R6.6), the top 3 YES careers (highest average score) and a "Compare" link that opens R16 with those careers. With fewer than 2 YES, the Compare link is hidden | `⬜` |
| R17.2 | "See earlier versions" drawer | In review mode (R4.5) a drawer lists earlier versions from `GET /api/careers/{id}/reflection/versions`, newest first, each with date, verdict and scores, read-only. With one version the button is hidden | `⬜` |

### R18: Guides (`/student/guides`) (release 2) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R18.1 | Guide list | A "Guides" sidebar item opens a list from `GET /api/guides` [B-R15.2] with title and summary. Available before the unlock | `⬜` |
| R18.2 | Guide pages | `/student/guides/[slug]` renders the pages with the R4.1 block renderer, Previous/Next and "Page n of m". An unknown slug shows the 404 page | `⬜` |

### R19: Student privacy: who viewed, consent and export (release 2) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R19.1 | "Who viewed my data" card in Settings | A `#access` card lists rows from `GET /api/students/me/access-log` [B-R16.1]: counselor name, Allowed/Denied badge and local time, paginated. With none: "No counselor has viewed your data yet." | `⬜` |
| R19.2 | Consent screen before linking | Entering a code (Settings, R8.5) first calls `GET /api/counselors/preview?code=` [B-R16.2] and shows "<name> will see:" with the list: reflections with scores and open answers, abandoned careers, top interests and intake answers. Only "Link" sends the POST. At signup the same text shows under the code field before submit. 404 and 429 use the R8.5 copy | `⬜` |
| R19.3 | Download my data | A `#data` card has "Download my data", which saves the [B-R16.3] JSON as `iterative-reflection-export-<date>.json` | `⬜` |

### R20: Counselor export (release 2) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R20.1 | Download a linked student's data | The student detail page (R9.5) has "Download data", which saves the [B-R16.4] JSON. A 403 shows the R9.5 copy | `⬜` |

### R21: Admin students and deletion (`/admin/students`) (release 2) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R21.1 | Student list | A "Students" sidebar item opens a paginated table from `GET /api/admin/students` [B-R17.1]: name, email, signup date and status (Active, or "Pending deletion: n days left"). A search input sends `?q=` (debounced) and is kept in the URL | `⬜` |
| R21.2 | Deactivate for deletion | A row action opens a confirm dialog ("<name> is signed out now and permanently deleted in 30 days. You can restore them until then.") and calls the deactivate endpoint [B-R17.2]. The status updates without a reload | `⬜` |
| R21.3 | Restore | Pending rows have "Restore", with a confirm dialog, calling [B-R17.3]. A 404 (already purged) shows "This student has already been deleted." and refetches | `⬜` |
| R21.4 | Activity labels | The R13.9 activity tab shows "Deactivated student #id", "Restored student #id" and "Deleted student #id (automatic)" for the new actions [B-R17.5] | `⬜` |

### R22: Contact, privacy and terms pages (release 2) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R22.1 | `/privacy` page, versioned (D50) | Shows `NEXT_PUBLIC_PRIVACY_VERSION`, with placeholder text marked "Draft — not legal text" until the real policy is written (O4) | `⬜` |
| R22.2 | `/contact` page | Shows `NEXT_PUBLIC_CONTACT_EMAIL` as a `mailto:` link and says account deletion and password help go through it. No form | `⬜` |
| R22.3 | One consent checkbox for both | The signup checkbox reads "I agree to the Terms and Privacy Policy" with both links, and the payload adds `acceptedPrivacyVersion = NEXT_PUBLIC_PRIVACY_VERSION` [B-R1.14] | `⬜` |
| R22.4 | Footer links | `/signin`, `/terms`, `/privacy`, `/contact` and every portal show footer links to Terms, Privacy and Contact | `⬜` |

### R23: Dark mode (release 2) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R23.1 | Every preset has a dark variant (D48) | `globals.css` defines all 15 slots for each preset under a `.dark` variant. The token check fails if any dark preset is missing a slot. No component changes | `⬜` |
| R23.2 | Light / Dark / System toggle | The user menu has a three-way control, System by default, following `prefers-color-scheme` live. The choice is stored in `localStorage` (`ir-color-mode`) only, never sent to the backend | `⬜` |
| R23.3 | No flash of the wrong mode | The R13.3 head script also applies the stored mode before first paint. Playwright: with Dark stored, a reload has the dark class at DOMContentLoaded. If `localStorage` throws, System is used with no error | `⬜` |

### R24: Deploy behind CloudFront (release 2, last phase) `⬜`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| R24.1 | The frontend runs behind the [B-R18.2] CloudFront origin | The production build is served on the runtime picked for O3, through the same CloudFront distribution as `/api`. `pnpm e2e:smoke` (R12.5) passes against the CloudFront URL | `⬜` |

## Stretch

- **S1:** _Retired 2026-12-04: promoted to In-Scope as R17.2._
- **S2:** _Retired 2026-12-04: promoted to In-Scope as R17.1._
- **S3:** _Retired 2026-12-04: promoted to In-Scope as R23._
- **S4: "Forgot password?" help**: a link on sign-in explaining that students should ask their counselor and counselors should ask the admin. _Why stretch:_ there's no reset API (backend X5, S2), so this can only be a help message.
- **S5: Backfilled admin activity**: show "Created counselor" rows for counselors created before update 2, from the backend backfill [B-S6]. _Why stretch:_ the tab starting empty is fine for a pilot.
- **S6: Phase 2 assignments**: research-a-professional and interview assignments, with counselor visibility [B-S7]. _Why stretch:_ wanted after release 2.
- **S7: Counselor notes and nudges**: private notes or career suggestions on the student detail page [B-S8]. _Why stretch:_ breaks the read-only counselor portal, needs a decision first.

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

## Non-functional

### N1: Performance `🔵`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N1.1 | Fast first load | Lighthouse desktop performance ≥90 on `/signin` and `/student/feed` (production `standalone` build) | `🔵` |
| N1.2 | Fast in-app navigation | Client-side navigation between portal pages renders the new page (skeleton or content) in <500 ms against the local dev backend | `🔵` |

### N2: Security & privacy `✅`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N2.1 | No credentials or tokens in JS-readable storage | Nothing auth-related goes in `localStorage`/`sessionStorage`. The session stays in the backend's HttpOnly cookie. Only the CSRF cookie is read by JS | `✅` |
| N2.2 | CSRF header on every state-changing call | A Vitest test asserts that the client adds `X-XSRF-TOKEN` to POST/PUT/PATCH/DELETE. Playwright flows succeed with CSRF enabled on the backend | `✅` |
| N2.3 | Guards are UX, not security | The backend enforces every permission. The frontend never hides data it received; it just doesn't request what the role can't see | `✅` |
| N2.4 | Safe embeds and links | Embed iframes use `sandbox` with only the permissions players need (`allow-scripts allow-same-origin allow-presentation`). External links use `rel="noopener noreferrer"`. A CSP set in `next.config.ts` `headers()` (same in dev and prod) contains `frame-src` limited to the 8 hosts in the backend's `career.embed-hosts`, `object-src 'none'`, `base-uri 'self'`, `form-action 'self'` and `frame-ancestors 'none'`. It has no `script-src`, because per-request nonces would make every page dynamic; N2.6 covers scripts | `✅` |
| N2.5 | Open-redirect safe `next` | `/signin?next=https://evil.com` and `next=//evil.com` both land on the role's home | `✅` |
| N2.6 | No third-party scripts | The production build loads no scripts or fonts from third-party origins (fonts are self-hosted from the bundled `geist` package; the metrics chart is plain CSS, with no chart library) | `✅` |

### N3: Accessibility `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N3.1 | WCAG 2.1 AA basics | `@axe-core/playwright` reports zero serious or critical violations on every page in the Page map | `🔵` |
| N3.2 | Keyboard operable | Each role's e2e happy path (N6.2) also passes with keyboard only (Tab/Enter/Space/arrow keys), including the 1–10 scale and dialogs. Focus is visible and trapped inside open dialogs | `🔵` |
| N3.3 | Labelled inputs and errors | Every input has a label. Field errors are tied to their input via `aria-describedby` and announced | `🔵` |
| N3.4 | Color contrast, every preset | For each of the four presets, the slot pairs that carry text (foreground, primary-foreground, highlight-text, positive-foreground, destructive-foreground, muted-foreground on their grounds, and the MAYBE chip tint) meet 4.5:1, enforced by the token check (N6.5). `highlight` is fill-only and never text. The axe scan (N3.1) also runs `/signin`, `/student/feed` and `/admin/settings` under each preset | `🔵` |
| N3.5 | Theme card is accessible | The R13.5 radios are keyboard operable (arrow keys move, Space selects) and each one's accessible name is the preset name. Swatches and mock cards are `aria-hidden`. Save success/failure toasts are announced, and focus stays on Save | `🔵` |
| N3.6 | Explore works without gestures | Every swipe has a button and an arrow-key equivalent (R14.3). With `prefers-reduced-motion` the card changes with no slide or fling animation. The axe scan (N3.1) covers `/student/explore` | `⬜` |
| N3.7 | Charts have text equivalents | The comparison chart (R16.3) and the insights chart (R15.2) each have a table with the same numbers, reachable by screen readers | `⬜` |
| N3.8 | Dark presets pass AA | The token check (N6.5) asserts the N3.4 text/ground pairs at 4.5:1 for every preset's dark variant, and the axe scan runs `/student/explore` and `/student/journey` in dark mode | `⬜` |

### N4: Compatibility `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N4.1 | Browsers | Last 2 versions of Chrome, Edge, Firefox and Safari. Playwright runs on Chromium, Firefox and WebKit (WebKit needs HTTPS for the prod `Secure` cookie, see R12.4) | `🔵` |
| N4.2 | Screen sizes | Designed for ≥1280 px. At 1024 px and 768 px wide, no horizontal page scroll and every action still works (below 1280 px the sidebar collapses into a top bar with a "Menu" button) | `🔵` |
| N4.3 | Explore on touch | At 768 px in Playwright's touch emulation, a horizontal drag past a threshold swipes the card, and a vertical scroll doesn't | `⬜` |

### N5: Usability `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N5.1 | A student finishes the core loop unaided | From a fresh signup, the student reaches a submitted reflection with at most these clicks on top of reading pages: Start → Next × pages → Reflect → Submit | `🔵` |
| N5.2 | Consistent error copy | Every backend status a page can receive (400/401/403/404/409/429/5xx) has written copy (R1–R10). A raw JSON or stack text never shows, and neither does the backend's free-text `detail`. The one exception is per-field `errors[]` messages, which show under their inputs as R1.5 requires | `🔵` |
| N5.3 | No brand look-alikes | Before R13 merges, HISTORY.md records, for each preset, its `primary` + `highlight` pair, the nearest well-known brands that use a similar pairing, and why it isn't a look-alike. Drafted by Claude, signed off by the developer (draft recorded in HISTORY.md under D40–D45, "N5.3 brand check"; developer sign-off pending) | `🟡` brand check drafted; developer sign-off pending |
| N5.4 | Zero-click start | After signup the student is on Explore and can swipe with no extra click. The unlock progress (R14.5) is visible without scrolling at 1280 px | `⬜` |

### N6: Maintainability `🟡`

| ID | Requirement | Acceptance criterion | Status |
|----|-------------|----------------------|--------|
| N6.1 | Unit/component tests | Vitest + Testing Library cover the API client (CSRF, problem+json parsing, 401 handling), the R6 stat computation and the reflection form validation. `pnpm test` is green | `✅` |
| N6.2 | E2E happy path per role | Playwright, against `./mvnw spring-boot:run` (dev) with the demo accounts (password `demo`). Every run signs up with a unique `e2e+<timestamp>@…` email, and `pnpm e2e:reset` deletes `../iterative-reflection-backend/data` for a clean start. Includes one flow from a clean browser with no cookies (CSRF bootstrap, R11.3): a student signs up, reflects ×3, handles the intake modal, sees My Journey. A counselor views the student's detail. An admin creates a counselor, and that counselor's first sign-in forces a password change | `🔵` |
| N6.3 | CI | A frontend job in the root `.github/workflows/ci.yml` (Node 24, pnpm through corepack) runs `pnpm lint`, `pnpm typecheck` and `pnpm test` on every push and PR. E2E and smoke run locally (they need the backend) | `🔵` |
| N6.4 | Config by env | Public values are fixed at build time: `NEXT_PUBLIC_TERMS_VERSION` (default `2026-11-18`). `BACKEND_URL` (default `http://localhost:8080`) is only used by the dev rewrite. The production server needs no runtime env vars, and nothing is hard-coded per environment | `✅` |
| N6.5 | Color-slot rule and token check | Components and pages use only named color slots (`background`, `surface`, `foreground`, `muted`, `muted-foreground`, `border`, `primary`, `primary-foreground`, `highlight`, `highlight-text`, `positive`, `positive-foreground`, `destructive`, `destructive-foreground`, `ring`) and never raw values. Raw values live only in `globals.css`. A Vitest token check (`src/lib/theme/tokens.test.ts`) reads the slot values per preset, asserts WCAG AA on the text/ground pairs, and fails on hex, `rgb()`, `oklch()`, `hsl()` or Tailwind palette classes in source | `✅` |
| N6.6 | Theme e2e | Against the dev stack: the admin selects `harbor`, saves, sees the toast, `<html data-theme="harbor">` and the "Last changed" line, and the activity tab lists the change. A fresh signed-out context then opens `/signin` with `data-theme="harbor"`. The test resets the theme to `grove` afterwards | `🔵` |
| N6.7 | Release 2 e2e | The N6.2 student flow becomes: signup → Explore × 10 (one undo) → unlock → reflect × 3 → intake → My Journey → Compare. Separate flows cover the counselor export, the admin deactivate/restore, guides and dark mode. Every new page is in the axe scan | `⬜` |

_Skipped areas:_ reliability/availability (the frontend is a stateless, client-rendered Node server, so uptime belongs to hosting and the backend), scalability (300-student pilot, and the backend is the bottleneck), cost (the budget is backend N6.4, which covers the whole stack), data retention (the frontend stores no data, only the backend does).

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

## Open Questions

- **O1:** What are the real terms (R1.7)? A placeholder ships with `NEXT_PUBLIC_TERMS_VERSION=2026-11-18`: must be written, and the version bumped, before any school uses the app
- **O3:** Which runtime serves the Next frontend behind CloudFront (OpenNext on Lambda or another)? Decided in the deploy phase (R24, backend O2)
- **O4:** The real privacy-policy text and version, and the real contact address (R22.1, R22.2): must be settled before any school uses the app, like O1
