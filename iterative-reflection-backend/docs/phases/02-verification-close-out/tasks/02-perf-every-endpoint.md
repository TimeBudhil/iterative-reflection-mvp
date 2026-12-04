# 02: Perf check drives every endpoint

**What to build:** Extend the run-by-hand perf check so it drives every endpoint the API serves (D30): the 14 it doesn't measure today, listed in the phase doc (admin activity log, admin and public theme settings, signup, password change, profile edit, link and unlink, join-code rotate, counselor create and deactivate/reactivate, intake edit and dismiss). Each is called by a role allowed to call it, expecting its status, and labelled like the existing rows (method plus route). Destructive calls are ordered so the reads that follow still have enough linked students, active counselors and signed-in sessions; the password change runs on its own sessions because it signs out the user's other sessions (D23). The perf check stays out of `./mvnw verify` and CI. This task makes the check complete and runnable; the recorded N1 run is task 03.

**Blocked by:** None (can start immediately)

**Covers:** N1.1 [perf check drives every endpoint, D30]

**Status:** `✅` verified (branch `phase/backend-02-verification-close-out`)

- [x] Every route the app's controllers expose appears as at least one row in the perf table (compare the route list against the table)
- [x] Each new row's requests return only the status(es) the check expects for that call; any other status fails the run with a non-zero exit
- [x] The password-change row uses sessions no later step depends on, and every read after the write phase still returns its expected status
- [x] Two back-to-back runs of the perf script both complete, each starting from a fresh database
- [x] The run still starts the app with an explicit profile (D20, dev profile with demo accounts per D24) and `-Xmx512m`
- [x] The perf README's "What it does" list names the new endpoints

Evidence (review fixes): two back-to-back runs on this branch, each from a fresh database (`PORT=18110 perf/run-perf.sh`),
2026-12-03: commit `961ef54` PASS (exit 0, worst p95 113.6 ms, worst feed p95 5.6 ms); commit `bf8d275` PASS (exit 0,
worst p95 114.0 ms, worst feed p95 5.3 ms). Route scan hardened and covered by `java perf/PerfCheck.java --self-test`.
