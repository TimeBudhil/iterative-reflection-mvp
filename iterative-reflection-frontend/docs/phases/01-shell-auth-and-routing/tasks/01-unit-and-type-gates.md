# 01: Unit and type gates

**What to build:** Run `pnpm test` and `pnpm typecheck` and make both green, fixing the owning code (not the check) where they fail. Confirm the Vitest suites cover what the phase's checks ask of them, and add a test only where a check has none: the API client (credentials, CSRF header on mutations only, priming when the cookie is missing, the single retry only on a changed token, problem+json parsing, sign-in/sign-up 401s not firing the session-expired handler, nothing written to web storage), the session model (guard decision for every role/prefix pair including look-alike prefixes, return-path safety, sign-in target), the signup validation model and the shared page model.

**Blocked by:** None (can start immediately)

**Covers:** N6.1, R11.4, R11.3 [Vitest part], N2.2 [Vitest part], N2.1 [Vitest part], R2.2 [guard decision unit tests], N2.5 [Vitest part], R1.5 [client-side 11-char block, Vitest part], R11.5 [page model unit tests]

**Status:** `🟡` in progress (branch `phase/frontend-01-shell-auth-and-routing-t01`)

- [x] N6.1's criterion holds: `pnpm test` is green.
- [x] R11.4's criterion holds: `pnpm typecheck` passes against the committed generated schema (D19).
- [x] R11.3 and N2.2: client tests cover credentials, the `X-XSRF-TOKEN` header on POST/PUT/PATCH/DELETE only, priming via `GET /api/me` when the cookie is missing, one retry on a changed token and none on an unchanged one (D21, D22), problem+json parsing, and no session-expired handler on sign-in/sign-up 401s (D23); all pass.
- [x] N2.1: a client test asserts nothing is written to `localStorage` or `sessionStorage` (the `ir-theme` hint is not auth-related, D42); it passes.
- [x] R2.2 and N2.5: the guard decision is tested for every role/prefix pair and look-alike prefixes, and return-path safety rejects `https://evil.com`, `//evil.com` and another role's prefix; all pass.
- [x] R1.5 and R11.5: the signup model blocks an 11-char password, and the shared page model's page/size logic is tested; both pass.
