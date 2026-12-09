# 03: Admin pilot metrics and date filter

**What to build:** Verify `/admin/metrics` as the demo admin: the three tiles, the YES/MAYBE/NO bar chart and the demo-exclusion note all render from the pilot-metrics endpoint, and the From/To signup-date filter sends `from`/`to`, lives in the URL query, survives a reload and clears back to all-time. Run the existing admin-metrics spec and the metrics Vitest model tests, write any missing check, and fix the page where a check fails (D58). The unlock-rate tile (R10.8) is release 2 and is not built or checked here (D56).

**Blocked by:** None (can start immediately)

**Covers:** R10.1, R10.2

**Status:** `⬜` ready

- [ ] R10.1's criterion holds: tiles for total students, % with ≥3 reflections and % intake completed, and the YES/MAYBE/NO bar chart, show the pilot-metrics endpoint's values.
- [ ] The note saying demo accounts are excluded is visible.
- [ ] R10.2's criterion holds: setting From and To sends `from` and `to` and puts them in the URL query.
- [ ] Reloading the filtered URL keeps the dates and the filtered numbers; clearing the dates returns to the all-time numbers.
- [ ] On a reset dev backend, the admin-metrics spec and the metrics model tests pass.
