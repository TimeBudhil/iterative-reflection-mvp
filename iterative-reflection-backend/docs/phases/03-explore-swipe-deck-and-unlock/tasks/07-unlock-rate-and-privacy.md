# 07: Unlock rate in pilot metrics and swipe privacy

**What to build:** `GET /api/admin/pilot-metrics` reports `studentsExploreUnlocked` and `percentExploreUnlocked`, from one aggregate read that `feed` offers: the unlocked students within the cohort `PilotMetricsService` already builds (demo excluded, `from`/`to` signup filters applied), rounded like the other percentages (D54). No counselor DTO or query gains swipe data, and the admin module reads only the aggregate count (D42).

**Blocked by:** 05

**Covers:** R9.7, R12.7

**Status:** `🟡` in progress (branch `phase/backend-03-explore-swipe-deck-and-unlock-t07`)

- [x] With a mix of locked, swipe-unlocked and grandfathered students plus an unlocked demo student, the endpoint reports the right count and percent (R9.7's criterion holds)
- [x] With `from`/`to` set, the count and percent cover only students who signed up in the window
- [x] After a linked student swipes, the counselor's student list and student detail contain no swipe data (R12.7's criterion holds)
- [x] The data-minimisation and route-inventory tests pass, with the explore routes STUDENT-only
- [x] The modularity test passes, with `admin` reading only a count from `feed`
