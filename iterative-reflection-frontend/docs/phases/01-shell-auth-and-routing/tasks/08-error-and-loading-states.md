# 08: Unexpected 403, loading and error states

**What to build:** Verify, with route interception against the dev backend, that an unexpected 403 refetches `/api/me` and re-runs the guards, redirecting when the role or `mustChangePassword` changed and otherwise showing "You don't have access to this." with a home link (D7); that a slow data page shows a skeleton; and that a 5xx shows the retry panel with the `X-Request-Id` and a network failure shows it with a couldn't-reach-the-server message (no response, so no ID), whose Try again refetches. Fix the owning code where a check fails.

**Blocked by:** 02

**Covers:** R2.7, R11.6

**Status:** `✅` verified (branch `phase/frontend-01-shell-auth-and-routing`)

- [x] R2.7's criterion holds: an intercepted unexpected 403 with nothing changed shows the no-access panel with a link home.
- [x] R2.7: after a role or `mustChangePassword` change, an unexpected 403 re-runs the guards and redirects.
- [x] R11.6's criterion holds: a slowed data page shows a skeleton while loading.
- [x] R11.6: an intercepted 5xx shows the retry panel with the request ID; a network failure shows it with the couldn't-reach-the-server message and no ID; Try again refetches in both.

Gap: R11.6 says "every data page", but most data pages are built in phases 02 and 03; this task checks the shell-level behaviour on the pages that exist, and those phases recheck their own pages.
