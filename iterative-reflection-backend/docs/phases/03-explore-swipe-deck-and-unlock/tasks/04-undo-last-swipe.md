# 04: Undo the last swipe

**What to build:** Add `DELETE /api/explore/swipes/last`, STUDENT-only, returning 204. It removes the career named in the student's explore state row, along with its swipe row and its nudge, then clears the marker (D51). With no marker (no swipe yet, or a second undo in a row) it returns 409 (D53). If the undone swipe had replaced an earlier one, the career is left with no swipe; the earlier direction isn't restored (D34). The next swipe sets the marker again.

**Blocked by:** 03

**Covers:** R12.5

**Status:** `🟡` in progress (branch `phase/backend-03-explore-swipe-deck-and-unlock-t04`)

- [x] Undo returns 204, the career is back in `GET /api/explore/next`, and its nudge is gone from the student's affinity
- [x] R12.5's criterion holds: a second undo in a row returns 409
- [x] Undo before any swipe returns 409 (D53)
- [x] After an undo, a fresh swipe makes undo available again, and undoing a re-swipe leaves the career with no swipe and no nudge (D34)
- [x] A counselor and an admin get 403, an anonymous request gets 401, and the route-inventory test lists the route as STUDENT-only
