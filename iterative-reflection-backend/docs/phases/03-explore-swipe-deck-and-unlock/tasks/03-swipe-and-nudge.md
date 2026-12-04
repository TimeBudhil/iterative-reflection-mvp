# 03: Swipe with affinity nudge and re-swipe

**What to build:** Add `POST /api/explore/{careerId}/swipe {direction: INTERESTED | NOT_FOR_ME}`, STUDENT-only, returning 204. It stores one swipe row per (student, career) and, in the same transaction, writes a swipe affinity source through the feed's single affinity writer so each of the career's tags moves by `±affinity.swipe-nudge` (new property, default 0.1, beside the existing affinity properties, D2, D33). A re-swipe overwrites the row and replaces the career's contribution instead of adding to it (D34), and marks that career as the one the next undo removes in the student's explore state row (D51). Swiped careers leave the deck but stay unseen for the feed; swipes don't move the feed's exploration-slot counter. Errors follow D53: 404 for unknown or retired careers, then 409 for reflected or abandoned ones, 400 for a missing or unknown direction.

**Blocked by:** 02

**Covers:** R12.3, R12.4, R12.2 [swiped careers leave the deck]

**Status:** `🟡` in progress (branch `phase/backend-03-explore-swipe-deck-and-unlock-t03`)

- [x] INTERESTED moves each of the career's tags +0.1 and NOT_FOR_ME −0.1, read through the affinity the feed ranks by; with `affinity.swipe-nudge` overridden the nudge follows the property
- [x] R12.4's criterion holds: INTERESTED then NOT_FOR_ME leaves each tag at −0.1 from that career, and the same direction twice leaves it at +0.1
- [x] A swiped career no longer appears in `GET /api/explore/next`, and the feed still serves it as unseen
- [x] A forced failure during the swipe leaves neither the swipe nor the nudge
- [x] An unknown or retired career returns 404, a reflected or abandoned career returns 409, and a missing or unknown direction returns 400 (D53)
- [x] A counselor and an admin get 403, an anonymous request gets 401, and the route-inventory test lists the route as STUDENT-only
