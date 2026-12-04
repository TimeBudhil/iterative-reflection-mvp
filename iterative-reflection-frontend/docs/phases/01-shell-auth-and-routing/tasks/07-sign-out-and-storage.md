# 07: Sign out, storage and mutation refresh

**What to build:** Verify that Sign out in the user menu ends the session, clears cached data and goes to `/signin`, with Back showing no protected data; that across sign-in and sign-out nothing auth-related lands in web storage (only the HttpOnly session cookie and the JS-readable CSRF cookie; the `ir-theme` hint is allowed, D42); and that a shell-level mutation shows its result without a manual reload. Fix the owning code where a check fails.

**Blocked by:** 02

**Covers:** R2.5, N2.1 [Playwright part], R11.5 [mutation refresh in a shell-level flow]

**Status:** `🟡` in progress (branch `phase/frontend-01-shell-auth-and-routing-t07`)

- [x] R2.5's criterion holds: Sign out lands on `/signin`, and the browser Back button shows no portal or protected data.
- [x] N2.1's criterion holds: after sign-in and after sign-out, `localStorage` and `sessionStorage` hold no auth value.
- [x] R11.5: a shell-level mutation (password change or profile save) shows its result without reload.

Gap: the phase doc names "profile or password" as the shell-level mutation, but the profile page belongs to phase 02's settings work; if it isn't usable yet, the password change is the flow to check.
