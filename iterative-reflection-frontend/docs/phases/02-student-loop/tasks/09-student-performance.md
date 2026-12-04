# 09: Student performance

**What to build:** Run the navigation-perf check across student pages against the dev backend, and measure Lighthouse desktop performance by hand on the production standalone build for `/signin` and `/student/feed`, signed-in through a Playwright Chromium session Lighthouse attaches to (D54). Fix any page that misses either bar, and record the scores in HISTORY. No Lighthouse dependency or script is added.

**Blocked by:** None (can start immediately)

**Covers:** N1.1, N1.2 [student pages]

**Status:** `🟡` in progress (branch `phase/frontend-02-student-loop-t09`)

- [ ] N1.2's criterion holds: the median time to the new page or its skeleton is under 500 ms across student pages
- [ ] N1.1's criterion holds: `/signin` scores ≥90 on the standalone build
- [ ] N1.1's criterion holds: `/student/feed` scores ≥90 on the standalone build, signed in
- [ ] Both scores and the build they came from are recorded in a HISTORY entry
