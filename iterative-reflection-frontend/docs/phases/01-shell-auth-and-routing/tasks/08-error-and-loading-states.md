# 08: Unexpected 403, loading and error states

**What to build:** Verify, with route interception against the dev backend, that an unexpected 403 refetches `/api/me` and re-runs the guards, redirecting when the role or `mustChangePassword` changed and otherwise showing "You don't have access to this." with a home link (D7); that a slow data page shows a skeleton; and that a 5xx or network failure shows the retry panel with the `X-Request-Id`, whose Try again refetches. Fix the owning code where a check fails.

**Blocked by:** 02

**Covers:** R2.7, R11.6

**Status:** `🟡` in progress (branch `phase/frontend-01-shell-auth-and-routing-t08`)

- [x] R2.7's criterion holds: an intercepted unexpected 403 with nothing changed shows the no-access panel with a link home.
- [x] R2.7: after a role or `mustChangePassword` change, an unexpected 403 re-runs the guards and redirects.
- [x] R11.6's criterion holds: a slowed data page shows a skeleton while loading.
- [x] R11.6: an intercepted 5xx and a network failure each show the retry panel with the request ID, and Try again refetches.

Gap: R11.6 says "every data page", but most data pages are built in phases 02 and 03; this task checks the shell-level behaviour on the pages that exist, and those phases recheck their own pages.
