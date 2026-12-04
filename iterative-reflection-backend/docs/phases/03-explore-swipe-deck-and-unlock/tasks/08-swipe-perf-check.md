# 08: Perf check for the explore routes

**What to build:** Extend the hand-run perf check to drive `GET /api/explore/next`, the swipe and the undo, with perf rows for each so the route scan no longer reports MISSING ROW. The perf seed of 300 students × 20 reflections gains swipes per student, leaving their decks unexhausted. Run it and record the result.

**Blocked by:** 06

**Covers:** N1.3

**Status:** `🟡` in progress (branch `phase/backend-03-explore-swipe-deck-and-unlock-t08`)

- [x] The route scan finds a perf row for every explore route, with no MISSING ROW
- [x] N1.3's criterion holds: the swipe and `GET /api/explore/next` p95 are under 100 ms under the N1.1 dataset
- [x] Every other route stays under 300 ms p95 (N1.1), and `GET /api/feed/next` stays under 100 ms (N1.2) with the lock check in place
