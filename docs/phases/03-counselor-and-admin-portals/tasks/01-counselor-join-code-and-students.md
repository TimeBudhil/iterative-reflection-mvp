# 01: Counselor join code and students table

**What to build:** Verify the demo counselor's `/counselor/students` page end to end against the dev backend: the join code card (Copy and Rotate with its confirm dialog), the linked-students table with its seven columns, API order, relative last-active times and 20-per-page controls, the zero-students empty state, and the retry panel on a server error. Run the existing counselor-students spec and the pagination Vitest model tests, write any check that is missing, and fix the page wherever a check fails so it matches its R row (D58). The rotate check changes the demo counselor's join code, so checks read the code from the page.

**Blocked by:** None (can start immediately)

**Covers:** R9.1, R9.2, R9.3, R9.4

**Status:** `⬜` ready

- [ ] R9.1's criterion holds: Copy puts the shown join code on the clipboard and the "Join code copied" toast appears.
- [ ] R9.2's criterion holds: Rotate opens the confirm with "The old code stops working. Linked students stay linked."; Cancel keeps the old code; confirming shows a new code at once and the linked students are still listed.
- [ ] R9.3's criterion holds: the table shows name, seen, reflected, abandoned, YES/MAYBE/NO, intake ✓ and relative last active, in the order the API returns, and page controls move 20 rows at a time.
- [ ] R9.4's criterion holds: a counselor with zero linked students sees "No students yet. Share your join code above."
- [ ] A 5xx on the students page shows the retry panel with the request id, never the backend's raw text.
- [ ] On a reset dev backend, the counselor-students spec and the pagination model tests pass.
