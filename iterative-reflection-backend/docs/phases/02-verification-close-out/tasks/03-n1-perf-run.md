# 03: Record the N1 perf run

**What to build:** Run the extended perf check on the N1 dataset (dev seed plus 300 students × 20 reflections) locally, with the app on `-Xmx512m` for the whole run, and replace the old table in the perf README with this run's table, its date and its commit. The old table predates update 2 and doesn't count. If a target is missed or the app dies, fix the cause (only what the failing check forces) and re-run before recording. Each row's status then moves through update-status on this evidence.

**Blocked by:** 02

**Covers:** N1.1, N1.2, N6.1

**Status:** `🟡` in progress (branch `phase/backend-02-verification-close-out-t03`)

- [ ] The perf script exits 0 on a fresh database with the default 300 students and `-Xmx512m`
- [ ] N1.1's criterion holds: every row in the table is under 300 ms p95, with no unexpected statuses
- [ ] N1.2's criterion holds: every `GET /api/feed/next` row (first pick, stored card, after reflecting, after abandoning) is under 100 ms p95
- [ ] N6.1's criterion holds: the app stayed up for the whole run and its log shows no out-of-memory error
- [ ] The perf README's Results section holds this run's table with the run date and commit, in place of the old one
