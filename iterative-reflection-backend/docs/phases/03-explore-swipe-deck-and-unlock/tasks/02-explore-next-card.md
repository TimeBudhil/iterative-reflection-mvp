# 02: Next explore card endpoint

**What to build:** Add `GET /api/explore/next` in the `feed` module (D50), STUDENT-only (D26). It returns `{card: {careerId, title, tags, estimatedMinutes, hook, blocks}, exhausted: false}` for the student's highest-affinity active career they haven't reflected on or abandoned, ranked by summed tag affinity like the feed, ties in catalog order, never an exploration pick (D54). Blocks use the experience's block shape. The feed's in-progress card is not excluded. With no career left it returns 200 `{card: null, exhausted: true}`. Swipe exclusion arrives with the swipe in task 03.

**Blocked by:** 01

**Covers:** R12.2 [ranking, card shape, reflected and abandoned careers excluded, exhausted state]

**Status:** `🟡` in progress (branch `phase/backend-03-explore-swipe-deck-and-unlock-t02`)

- [x] A fresh student gets the catalog's first career, with title, tags, estimated minutes, hook and blocks in the experience's block shape (D54)
- [x] After the student's affinity changes, the top-affinity career comes first, and ties go to catalog order
- [x] With a fixed random seed and enough picks to cross the feed's exploration interval, no pick departs from affinity order
- [x] Reflected and abandoned careers never appear; once none is left the response is 200 `{card: null, exhausted: true}`
- [x] A counselor and an admin get 403, an anonymous request gets 401, and the route-inventory test lists the route as STUDENT-only
