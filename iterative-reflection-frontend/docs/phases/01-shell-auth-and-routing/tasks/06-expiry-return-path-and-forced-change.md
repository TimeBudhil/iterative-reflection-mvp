# 06: Session expiry, return path and forced password change

**What to build:** Verify the session-recovery paths against the dev backend: a 401 mid-use sends the user to `/signin?next=<path>` with the session-expired notice and returns them there after sign-in, an unsafe `next` (off-site or another role's prefix) lands on the role home instead, a sign-in 401 is treated as wrong credentials and not as expiry (D23), and a temporary-password user is held at `/change-password` until a successful change, which lands on the role home and beats `next`. Fix the owning code where a check fails.

**Blocked by:** 02

**Covers:** R2.3, R2.4, N2.5 [Playwright part]

**Status:** `🟡` in progress (branch `phase/frontend-01-shell-auth-and-routing-t06`)

- [x] R2.3's criterion holds: an expired session mid-use goes to `/signin?next=<path>` with "Your session expired. Please sign in again." and returns to that path after sign-in.
- [x] R2.3: a 401 on sign-in shows the wrong-credentials copy, not the expiry notice.
- [x] N2.5's criterion holds: `next=https://evil.com`, `next=//evil.com` and a `next` under another role's prefix each land on the role home.
- [x] R2.4's criterion holds: a temporary-password user is redirected to `/change-password` from every other route until a successful change, which lands on the role home.
- [x] R2.4: with both `mustChangePassword` and a `next` set, the user goes to `/change-password` first.
