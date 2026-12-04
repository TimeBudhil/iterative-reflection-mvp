# 08: Student error copy

**What to build:** Run the error-copy poison-`detail` sweep on every student page and the intake and password failure tests, fix every page that leaks raw JSON, a stack or the backend's `detail` test-first, and extend the sweep to any student page or status it skips.

**Blocked by:** None (can start immediately)

**Covers:** N5.2 [student pages]

**Status:** `🟡` in progress (branch `phase/frontend-02-student-loop-t08`)

- [ ] N5.2's criterion holds: injected 400/401/403/404/409/429/5xx responses with a poison `detail` show written status copy on every student page, never raw JSON, a stack or the `detail`
- [ ] Per-field 400 errors on the reflection, intake and password forms show under their inputs
