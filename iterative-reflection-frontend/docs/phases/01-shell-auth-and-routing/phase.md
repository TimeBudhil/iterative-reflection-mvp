# Phase 01: Shell, auth and routing

_Written 2026-12-03 · closes R1, R2, R11 · checks N2, N6.1, N6.4 · decisions D6, D7, D8, D11, D12, D16, D18, D19, D21, D22, D23, D24, D25, D42 · blocked by: none · parallel with: none · status `✅`_

## Problem Statement

Sign-in, sign-up, the role guards, session handling, the portal shell and the typed API client are all built (every R1, R2 and R11 row is `🔵`), but none of it has been verified against the dev backend. Every portal page in phases 02 and 03 runs inside this shell, this client and these guards, so until they are proven a student, counselor or admin could hit a broken sign-in, a guard that flashes protected content, a lost CSRF token after sign-in, or a session expiry that strands them, and every later phase would be verified on an unproven base.

## Solution

Run, and where needed fix or complete, the acceptance checks for R1, R2 and R11 and the N2, N6.1 and N6.4 bars against the dev backend: the Vitest suites for the API client and the session, signup and validation models, plus the Playwright flows for sign-in, sign-up, guards, session expiry, forced password change, the CSRF bootstrap from a clean browser, the CSP header and third-party loading. Each row moves from `🔵` to `✅` only when its check runs and passes. A failing check is fixed in the code that owns the behaviour, not by weakening the check.

## User Stories

1. As a visitor, I want `/signin` to show Sign in and Sign up tabs, with `?mode=signup` opening Sign up and tab switches updating the URL without a reload, so that I can share a direct sign-up link (R1.1).
2. As any role, I want to sign in with my email and password and land on my role home, so that I start where my work is (R1.2, R2.1).
3. As a visitor who mistyped, I want a 401 to show only "Email or password is incorrect.", so that the page gives no hint about which one was wrong (R1.2).
4. As a visitor who hit the login limiter, I want a 429 to show "Too many attempts. Try again in 15 minutes." with the button still enabled, so that I know why and when to retry (R1.3).
5. As a new student, I want a valid sign-up to sign me in automatically and land me on `/student/feed`, so that I don't have to type my credentials twice (R1.4).
6. As a new student, I want the "12+ characters" hint and an 11-char password blocked before submit, so that I don't wait on a round trip to learn the rule (R1.5).
7. As a new student, I want each `errors[]` field of a 400 problem+json shown under its own input, so that I can fix exactly what the backend rejected (R1.5).
8. As a student under 13, I want "You must be 13 or older to use this app." under birthdate, both client-side and from the backend's field-less 400, so that the reason is clear (R1.6).
9. As a visitor whose email is taken, I want the 409 copy "An account with this email already exists.", so that I know to sign in instead (R1.6).
10. As a new student with a wrong counselor code, I want the 404 shown on the code field, my other values kept and no account created, so that I can correct just the code (R1.6).
11. As a new student, I want the terms checkbox to link to `/terms`, showing the build's terms version and a clear "Draft — not legal text" mark, with submit disabled until I tick it and the payload carrying that version, so that my consent is recorded against a known version (R1.7, D8, D12).
12. As a signed-in user, I want `/signin` and `/` to send me to my role home, so that I never see the form while signed in (R1.8, R2.1).
13. As a signed-out visitor, I want `/` to send me to `/signin` (R2.1).
14. As any role, I want every other portal's prefix to redirect me to my own role home, with only a skeleton shown until my role is confirmed, so that no protected content flashes (R2.2, D6).
15. As a user whose session expired mid-use, I want any 401 on a protected page (a role prefix or `/change-password`) to send me to `/signin?next=<path>` with "Your session expired. Please sign in again." and return me to that path after signing in, so that I don't lose my place (R2.3).
16. As a user, I want a `next` that points off-site (`https://evil.com`, `//evil.com`) or under another role's prefix to land me on my role home instead, so that a crafted link can't redirect me elsewhere (R2.3, N2.5).
17. As a user on a temporary password, I want every route except `/change-password` and sign-out to send me to `/change-password`, taking priority over `next`, and a successful change to send me to my role home (R2.3, R2.4).
18. As any role, I want "Sign out" in the user menu to end the session, clear cached data and go to `/signin`, with Back not showing protected data (R2.5).
19. As any user, I want an unmatched path to show a 404 page with a link to my home (R2.6).
20. As a user who gets an unexpected 403, I want the app to re-check who I am and redirect if my role or `mustChangePassword` changed, else show "You don't have access to this." with a link home (R2.7, D7).
21. As any role, I want a portal with a left sidebar of my nav items, the active one highlighted, and a user menu with my display name, Settings and Sign out (R11.1).
22. As a developer, I want `pnpm dev` on port 5173 to reach the backend through the same-origin `/api` rewrite, so that the backend's CORS check accepts it (R11.2, D11, D24).
23. As any user, I want every request to carry my session cookie and every mutation the CSRF header, with the token re-primed by `GET /api/me` whenever sign-in, sign-out or a password change has cleared it, so that my first action after any of them doesn't fail (R11.3, D21, N2.2).
24. As any user, I want a CSRF 403 retried once only when the token changed, and a real denial left alone, so that a stale token heals itself without masking a role denial (R11.3, D22).
25. As a user, I want a 401 on sign-in or sign-up treated as wrong credentials, not an expired session (R2.3, D23).
26. As a developer, I want `pnpm typecheck` to fail when a call doesn't match the committed generated schema, so that backend drift shows up at build time (R11.4, D19).
27. As a user, I want lists paged through one shared table and mutations to refresh what they affect, so that I never reload by hand (R11.5).
28. As a user, I want a skeleton while a data page loads and a retry panel on a 5xx or network failure, with the `X-Request-Id` on a 5xx (a network failure has no response, so it says the server couldn't be reached instead), so that I can retry or quote the ID to support (R11.6).
29. As a user, I want nothing auth-related in web storage, only the HttpOnly session cookie and the JS-readable CSRF cookie (N2.1).
30. As a user, I want the backend to stay the only enforcer of permissions, with the frontend just not requesting what my role can't see (N2.3).
31. As a user, I want a CSP on every page that limits framing and embeds, and sandboxed embeds with safe external links, so that a bad embed can't reach my session (N2.4, D16).
32. As a user, I want no scripts, fonts or styles loaded from third-party origins (N2.6).
33. As a developer, I want `pnpm test` green over the API client, session, signup and validation models (N6.1).
34. As an operator, I want public config fixed at build time and the production server to need no runtime env vars (N6.4, D12).

## Implementation Decisions

- **Scope of work:** verification first. The code exists; this phase runs each acceptance check, fixes what fails, adds a check only where an acceptance criterion has none, and updates statuses honestly.
- **Guards:** client-side in each portal layout from the `/api/me` query, no Next middleware (D6). The guard decision, return-path safety, sign-in target and nav per role stay pure functions in the session model, so they're unit-testable without a browser.
- **Unexpected 403:** refetches `/api/me` and re-runs the guards; the no-access panel shows only when nothing changed (D7).
- **API client:** built on `openapi-fetch` (D25) over the committed generated schema (D19). CSRF follows the verified backend behaviour: the token is issued on any GET that loads it, including the anonymous 401 from `/api/me`, never on a POST, and is cleared (not rotated) by sign-in, sign-out and password change (D21). A CSRF 403 is indistinguishable from a role denial, so the single retry depends on the token having changed (D22). Sign-in and sign-up 401s don't fire the session-expired handler (D23).
- **Same origin:** the Next `/api` rewrite is dev-only, aimed at `BACKEND_URL`; prod splits `/api` at nginx (D11). Dev runs on port 5173 because of the backend's CORS check (D24).
- **Config:** `NEXT_PUBLIC_TERMS_VERSION` is written into the bundle at build time, default `2026-11-18` (D12); `/terms` shows placeholder text marked as a draft (D8). Real terms are O1 and don't block this phase.
- **CSP:** set in the Next config headers, same in dev and prod, scoped with no `script-src` (D16); its `frame-src` list must match the backend's embed hosts.
- **Web storage:** the theme hint (`ir-theme`) is the only `localStorage` value and is not auth-related (D42), so it doesn't break N2.1.
- **E2E data:** every run signs up with a unique email, and `pnpm e2e:reset` gives a clean dev database (D18).

## Testing Decisions

- **Seam:** two seams. (1) Vitest at the public functions of the API client (with an injected fetch and cookie jar) and the session, signup, validation and error-copy models: catches CSRF priming and retry, problem+json parsing, 401/403 routing, guard and return-path logic, and validation; misses real cookies, the rewrite and rendering. (2) Playwright in a real browser against `pnpm dev` on 5173 and the dev backend (`./mvnw spring-boot:run`) with CSRF on: catches the full sign-in, sign-up, guard, expiry and CSRF bootstrap flows, headers and network origins; slower and needs the backend. `pnpm typecheck` is the static gate for R11.4.
- **Fixtures:** the dev backend's demo accounts (password `demo`), unique `e2e+<timestamp>@…` signups per run, `pnpm e2e:reset` for a clean start (D18); route interception in Playwright for statuses the backend can't be made to return on demand (429, 5xx, network failure, unexpected 403).
- **Checks:**
  - R1.1: Playwright opens `/signin?mode=signup` with Sign up selected; switching tabs changes the URL with no full reload.
  - R1.2: each demo role signs in and lands on its role home; a wrong password shows only the generic message.
  - R1.3: an intercepted 429 shows the throttle copy and the submit button stays enabled.
  - R1.4: a clean-browser signup gets 201, auto-signs in and lands on `/student/feed`.
  - R1.5: the hint shows and an 11-char password is blocked client-side (Vitest and Playwright); a 400 `errors[]` maps each field under its input.
  - R1.6: under-13 copy from both the client check and the backend's field-less 400; 409 copy; 404 on the code field with values kept and no account created.
  - R1.7: `/terms` shows the version and the draft mark; submit disabled until ticked; the payload carries `acceptedTermsVersion` equal to the build's version.
  - R1.8: a signed-in user opening `/signin` lands on their role home.
  - R2.1: `/` redirects for signed-out, STUDENT, COUNSELOR and ADMIN.
  - R2.2: every role/prefix mismatch redirects to the role home with no protected content rendered before the redirect; the guard decision is unit-tested for every pair and look-alike prefixes.
  - R2.3: an expired session goes to `/signin?next=<path>` with the notice and returns there after sign-in; a sign-in 401 is not treated as expiry.
  - R2.4: a temporary-password user is held at `/change-password` until a successful change, which lands on the role home; `mustChangePassword` beats `next`.
  - R2.5: Sign out lands on `/signin` and Back shows no portal or protected data.
  - R2.6: an unmatched path shows the 404 page with a home link.
  - R2.7: an unexpected 403 with nothing changed shows the no-access panel; after a role change it re-runs the guards and redirects.
  - R11.1: each role's sidebar lists its Page map items with exactly one active item; the user menu shows the display name, Settings and Sign out.
  - R11.2: `GET /api/me` reaches the backend through the rewrite from port 5173.
  - R11.3: Vitest covers credentials, the header on mutations only, priming when the cookie is missing, the single retry on a changed token, no retry on an unchanged one, and problem+json parsing; Playwright signs in from a clean browser with no cookies.
  - R11.4: `pnpm typecheck` passes against the committed schema.
  - R11.5: the shared paginated table's page model is unit-tested; a mutation in a shell-level flow (profile or password) shows its result without reload.
  - R11.6: a slow data page shows a skeleton; an intercepted 5xx shows the retry panel with the request ID, a network failure shows it with the couldn't-reach-the-server message and no ID, and Try again refetches in both.
  - N2.1: Vitest asserts the client writes nothing to web storage; a Playwright pass over sign-in and sign-out finds no auth value in `localStorage` or `sessionStorage`.
  - N2.2: the Vitest CSRF-header test passes and every Playwright flow above succeeds with CSRF on.
  - N2.3: review check: no page hides data it received, and no portal requests endpoints outside its role.
  - N2.4: the CSP header holds the five required directives and no `script-src`; the experience-viewer flow asserts iframe `sandbox` and `rel="noopener noreferrer"`.
  - N2.5: `next=https://evil.com` and `next=//evil.com` land on the role home (Playwright and Vitest).
  - N2.6: public and per-role pages load no third-party scripts, fonts or styles.
  - N6.1: `pnpm test` is green.
  - N6.4: the only env reads are `NEXT_PUBLIC_TERMS_VERSION` (inlined at build) and `BACKEND_URL` (dev rewrite only); the standalone server starts with no env vars set.
- **Acceptance for the phase:** against the dev backend, every check above passes, `pnpm test` and `pnpm typecheck` are green, and the clean-browser CSRF bootstrap flow signs in and signs up; then R1, R2 and R11 roll up to `✅`.
- **Prior art:** the Vitest suites for the API client, error copy, session, signup and validation models; the Playwright specs for sign-in shells, signup and terms, session expiry and errors, forced password change, the API client bootstrap, the rewrite, the CSP skeleton, third-party loading and the experience viewer.

## Out of Scope

- The student feed, experience, reflection, journey, intake and settings flows beyond the shell: phase 02.
- Counselor and admin portal pages beyond the sidebar and guard: phase 03.
- The per-role e2e happy path (N6.2), CI (N6.3), the compose rehearsal and smoke test (R12), and the theme (R13, N6.5, N6.6): phase 04.
- Accessibility and status-copy bars (N3, N5): phases 02 and 04.
- Real terms text: O1, before any school uses the app.

## Further Notes

- N2.4's embed sandbox and link checks run in the experience viewer, which phase 02 owns; this phase only needs the existing assertion to pass, not new viewer work.
- N6.1 is already `✅`; it's rechecked here because this phase's fixes may touch the client and session models.
