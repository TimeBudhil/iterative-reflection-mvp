# 05: Verify counselor portal

**What to build:** Check every counselor portal row by hand against the dev backend, under D56–D58: the join-code card, rotate, the linked-students table and its empty state, the read-only student detail and Settings. Any gap is fixed in code to match its row; a row is amended only when the backend makes the criterion impossible (D58). The existing axe sweep and keyboard paths for the counselor pages are re-run and any failure fixed (D57).

**Blocked by:** None (can start immediately)

**Covers:** R9.1, R9.2, R9.3, R9.4, R9.5, R9.6

**Status:** `🟡` in progress (branch `phase/13-release-2-end-to-end-t05`)

- [ ] R9.1 and R9.2's criteria hold by hand: Copy puts the code on the clipboard with a toast, Rotate confirms and swaps in a new code
- [ ] R9.3 and R9.4's criteria hold by hand: the table paginates at 20 with every listed column, and 0 students shows the empty state
- [ ] R9.5's criterion holds by hand: the detail page is read-only, with every listed section, and a 403 shows the not-shared copy
- [ ] R9.6's criterion holds by hand: counselor Settings changes the name and password
- [ ] The counselor pages pass the existing axe sweep and keyboard-only paths (D57)
- [ ] Every gap found is fixed and noted in HISTORY, and the existing Playwright suite passes
