# 06: Verify admin portal

**What to build:** Check every admin portal row from the pre-release-2 scope by hand against the dev backend, under D56–D58: pilot metrics and the date filter, the counselor list, create, deactivate/reactivate, the audit log and Settings. Gaps are fixed in code (D58), and the admin pages' axe sweep and keyboard paths are re-run (D57).

**Blocked by:** None (can start immediately)

**Covers:** R10.1, R10.2, R10.3, R10.4, R10.5, R10.6, R10.7

**Status:** `⬜` ready

_Found in the e2e run (2026-12-09, moved from phase 13):_ R10.1 fails: the metrics page shows no data. R10.2 fails: the From/To filter does not work, and it should have a default range. R10.5 deactivate/reactivate passes.

- [ ] R10.1 and R10.2's criteria hold by hand: the tiles and verdict chart match the metrics endpoint, and the From/To filter is kept in the URL and clears to all-time
- [ ] R10.3 and R10.4's criteria hold by hand: the paginated counselor list, and create with the temporary-password notice and per-field 400/409 errors
- [ ] R10.5's criterion holds by hand: deactivate and reactivate confirm, warn about sign-out and update the badge
- [ ] R10.6 and R10.7's criteria hold by hand: the audit log resolves counselor names, filters by student id, and admin Settings works
- [ ] The admin pages pass the existing axe sweep and keyboard-only paths (D57)
- [ ] Every gap found is fixed and noted in HISTORY, and the existing Playwright suite passes
