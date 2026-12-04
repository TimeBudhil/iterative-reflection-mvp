# 05: Swipe count and unlock on GET /api/me

**What to build:** `GET /api/me` gains `swipeCount` (careers the student currently has a swipe on) and `exploreUnlocked`. `feed` supplies both through a new provider interface in `identity`, the same pattern as the intake prompt flag; non-students get 0 and false (D54). The unlock time is set once, in the swipe transaction that brings the swiped-career count to 10, and never cleared (D40, D51). A student with at least one reflection or abandon, or a stored feed card, also counts as unlocked, checked on read, not backfilled (D52). The threshold is a fixed 10.

**Blocked by:** 04

**Covers:** R12.6 [swipeCount, exploreUnlocked and the unlock rules]

**Status:** `🟡` in progress (branch `phase/backend-03-explore-swipe-deck-and-unlock-t05`)

- [ ] `swipeCount` counts up with each newly swiped career; a re-swipe doesn't raise it and an undo lowers it by one (D51)
- [ ] The 10th swiped career sets `exploreUnlocked: true`, and an undo after that keeps it true
- [ ] A student with one reflection, one with one abandon, and one with a stored feed card each show `exploreUnlocked: true` at 0 swipes (D52)
- [ ] A counselor and an admin get `swipeCount: 0` and `exploreUnlocked: false` (D54)
- [ ] The modularity test passes, with `identity` depending only on its own provider interface
