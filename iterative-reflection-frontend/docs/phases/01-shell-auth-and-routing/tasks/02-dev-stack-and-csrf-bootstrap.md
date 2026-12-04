# 02: Dev stack and CSRF bootstrap

**What to build:** Prove the frontend talks to the dev backend the way every later flow assumes: `pnpm dev` on port 5173 reaches the backend through the same-origin `/api` rewrite (D11, D24), and a clean browser with no cookies gets its CSRF token from the anonymous `GET /api/me` and can sign in and sign up with CSRF enabled on the backend (D21). Fix the rewrite, the dev port or the client's priming if they fail. The e2e data rules apply: unique `e2e+<timestamp>@…` signups and `pnpm e2e:reset` for a clean database (D18).

**Blocked by:** None (can start immediately)

**Covers:** R11.2, R11.3 [clean-browser Playwright bootstrap], N2.2 [Playwright flows succeed with CSRF on]

**Status:** `🟡` in progress (branch `phase/frontend-01-shell-auth-and-routing-t02`)

- [ ] R11.2's criterion holds: from `pnpm dev` on 5173, `GET /api/me` reaches the dev backend through the rewrite with no CORS rejection.
- [ ] R11.3: from a clean browser with no cookies, a demo account signs in on the first try.
- [ ] R11.3: from a clean browser with no cookies, a unique-email signup succeeds and the auto sign-in after it succeeds.
- [ ] N2.2: the backend runs with CSRF enabled for these flows, and the first mutation after sign-in does not fail on a missing token.
