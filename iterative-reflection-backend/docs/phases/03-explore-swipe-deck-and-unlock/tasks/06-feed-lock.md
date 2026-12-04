# 06: Lock the reflection feed until unlock

**What to build:** Before picking or returning a card, `GET /api/feed/next` answers a locked student with 200 `{career: null, locked: true, swipeCount, required: 10}`, and every other response carries `locked: false` next to the career or the exhausted state (D54). A locked student never gets a stored feed card, so starting a career answers 409 through the existing in-progress guard. Existing feed, reflection, intake and counselor tests whose students use the feed get unlocked through test support (for example by giving them swipes or a feed card), so the suite stays green.

**Blocked by:** 05

**Covers:** R12.6 [locked feed and start returns 409]

**Status:** `🟡` in progress (branch `phase/backend-03-explore-swipe-deck-and-unlock-t06`)

- [ ] A locked student gets 200 `{career: null, locked: true, swipeCount, required: 10}` from `GET /api/feed/next`, with `swipeCount` matching `GET /api/me`
- [ ] A locked student starting any career gets 409
- [ ] An unlocked student's feed response carries `locked: false`, both with a career and in the exhausted state (D54)
- [ ] Phase acceptance: a seeded student swipes 10 cards over HTTP and `GET /api/feed/next` turns from `locked: true` to serving a career
- [ ] A grandfathered student (reflection, abandon or stored feed card) is served by the feed at 0 swipes (D52)
- [ ] The whole existing test suite passes
