# 05: Role guards, portal shell and 404

**What to build:** Verify, in the browser against the dev backend, that each portal's role guard keeps every role on its own prefix with only a skeleton shown until the role is confirmed (D6), that each portal shows its sidebar and user menu, and that an unmatched path shows the 404 page with a link to the user's role home. Fix the owning code where a check fails.

**Blocked by:** 02

**Covers:** R2.2 [browser redirect and no-flash part], R2.6, R11.1

**Status:** `🟡` in progress (branch `phase/frontend-01-shell-auth-and-routing-t05`)

- [ ] R2.2's criterion holds: for every role/prefix mismatch, the user is redirected to their role home and no protected page content renders before the redirect.
- [ ] R11.1's criterion holds: each role's sidebar lists its Page map items with exactly one active item.
- [ ] R11.1: the user menu shows the display name, Settings and Sign out for each role.
- [ ] R2.6's criterion holds: an unmatched path shows the 404 page with a link to the user's role home, signed in and signed out.
