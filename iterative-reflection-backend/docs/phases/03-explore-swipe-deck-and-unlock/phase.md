# Phase 03: Explore swipe deck and unlock

_Written 2026-12-04 · closes R12, R9.7 · checks N1.3 · decisions D2, D13, D26, D27, D30, D33, D34, D39, D40, D42, D44, D50, D51, D52, D53, D54, D55 · blocked by: none · status `⬜`_

## Problem Statement

A new student lands straight in the reflection feed, where every career costs 5–10 minutes of pages and a reflection before the next one appears. There's no quick way to scan many careers, say "interested" or "not for me", and let that shape what the feed serves. Nothing gates the deep feed behind a first, lighter step, and the admin can't see how many students get past that step.

## Solution

Every active career gets a seeded explore card: a 1–2 sentence hook, at most one media block and at most two links, validated like the rest of the catalog. A student pulls cards one at a time from `GET /api/explore/next`, ranked by affinity, and swipes each INTERESTED or NOT_FOR_ME. A swipe nudges the career's tags by a small configurable amount; swiping the same career again replaces that nudge, and one undo takes back the last swipe. Ten swiped careers unlock the reflection feed for good; until then the feed answers `locked: true`. Students who already reflected, abandoned or hold a feed card count as unlocked. Swipes stay private to the student, and the only trace outside their account is the unlock rate in pilot metrics.

## User Stories

1. As the project owner, I want every active career to have its own seeded explore card, so that the deck has something to show for each career (R12.1, D39).
2. As the project owner, I want a card whose hook isn't 1–2 sentences to fail validation, so that the app refuses to start with it (R12.1).
3. As the project owner, I want a card with more than one VIDEO_EMBED or IMAGE_URL block, or more than 2 EXTERNAL_LINK blocks, to fail validation (R12.1).
4. As the project owner, I want a card's embed URL to pass the same host allowlist as experience blocks, so that explore cards can't embed what pages can't (R12.1, R3.3).
5. As the project owner, I want an active career with no explore card to fail validation, so that the deck never has a gap (R12.1).
6. As a student, I want `GET /api/explore/next` to give me one card with the career's title, tags and duration, so that I can judge it in a few seconds (R12.2, D54).
7. As a student, I want the deck to serve my highest-affinity career first, so that what I've told the app shapes the order (R12.2).
8. As a new student with no affinity, I want the deck in catalog order, so that cold start is predictable (R12.2).
9. As a student, I want the deck never to throw in a random exploration pick, so that each swipe sharpens the order (R12.2).
10. As a student, I want careers I've swiped, reflected on or abandoned left out of the deck, so that I never see the same card twice (R12.2, D34).
11. As a student who has swiped everything left, I want `{card: null, exhausted: true}`, so that the app can say I'm done (R12.2).
12. As a student, I want to swipe INTERESTED on a card and have its tags move by +0.1, so that the feed leans towards it (R12.3, D33).
13. As a student, I want to swipe NOT_FOR_ME and have its tags move by −0.1, so that the feed leans away from it (R12.3, D33).
14. As the operator, I want the nudge size set by `affinity.swipe-nudge` (default 0.1), so that it can be tuned without a release (R12.3, D2, D33).
15. As a student, I want a swipe and its nudge saved together or not at all, so that affinity never drifts from my swipes (R12.3).
16. As a student, I want a swiped career to stay unseen for the feed, so that a quick swipe never takes a career out of the deep feed (R12.3, D33).
17. As a student, I want to change my mind by swiping a career again, so that the new direction replaces the old nudge instead of adding to it (R12.4, D34).
18. As a student, I want a re-swipe in the same direction to change nothing, so that a double tap isn't counted twice (R12.4, D51).
19. As a student, I want to undo my last swipe, so that its nudge is removed and the card comes back to the deck (R12.5, D34).
20. As a student, I want a second undo in a row to return 409, so that undo is one step, not a history (R12.5, D51).
21. As a student who hasn't swiped yet, I want undo to return 409, so that an empty undo is a clear error (R12.5, D53).
22. As a student, I want undo available again after my next swipe, so that each fresh mis-swipe is forgivable (R12.5, D51).
23. As a student, I want swiping an unknown or retired career to return 404 (D53).
24. As a student, I want swiping a career I reflected on or abandoned to return 409, so that the deck's rules hold even for direct calls (D53).
25. As a student, I want a missing or unknown direction to return 400 (D53).
26. As a student, I want `GET /api/me` to show my `swipeCount` and `exploreUnlocked`, so that the app can show my progress to 10 (R12.6, D54).
27. As a student, I want `swipeCount` to count the careers I've swiped, so that a re-swipe doesn't add one and an undo takes one away (R12.6, D51).
28. As a student, I want my 10th swiped career to unlock the reflection feed (R12.6, D40).
29. As an unlocked student, I want to stay unlocked even if I undo below 10 swipes (R12.6, D40, D51).
30. As a student who already reflected on or abandoned a career, I want to count as unlocked without swiping (R12.6, D40).
31. As a student who opened a career before release 2 but hasn't finished it, I want to count as unlocked, so that my started career isn't stranded (D52).
32. As a locked student, I want `GET /api/feed/next` to return 200 `{career: null, locked: true, swipeCount, required: 10}`, so that the app sends me to Explore (R12.6, D54).
33. As an unlocked student, I want `GET /api/feed/next` to carry `locked: false` next to the career or the exhausted state (D54).
34. As a locked student, I want starting a career to return 409, so that the feed can't be skipped (R12.6).
35. As a counselor or admin, I want `GET /api/me` to show `swipeCount: 0` and `exploreUnlocked: false`, so that the response shape is the same for every role (D54).
36. As a student, I want no counselor endpoint to show my swipes, so that a weak signal can't mislead my counselor (R12.7, D42).
37. As a non-student, I want every explore endpoint to deny me, so that only students swipe (R12, D26).
38. As the admin, I want pilot metrics to report how many counted students are unlocked and what percent that is, so that I can see how many get through Explore (R9.7, D54).
39. As the admin, I want the unlock rate to obey the same demo exclusion and `from`/`to` signup filters as the other pilot metrics (R9.7).
40. As the operator, I want swiping and the next card to stay under 100 ms at p95 with the N1.1 dataset, so that the deck feels instant (N1.3).

## Implementation Decisions

- **Module placement:** swipes, the deck, the unlock and the feed lock live in `feed`; explore card content lives in `career` (D50). Both follow the layered packages of D13. `feed` already depends on `career`, so the deck reads cards through new `CareerCatalog` methods.
- **Explore card content:** each career's card goes in its own tables in `career`, not derived from its pages (D39). A card has a hook and ordered blocks of the existing block types, limited to VIDEO_EMBED, IMAGE_URL and EXTERNAL_LINK. The catalog's after-migrate validation is extended: hook sentence count (counted the way summaries are counted), the block-count limits, the embed allowlist, and one card per active career. A failure stops startup like any other catalog problem (R12.1).
- **Seed cards:** one migration seeds a card for each of the 27 seeded careers, written by an agent from each career's content, with hooks freshly written rather than copied from page 1 (D39). The links are checked by hand, as the existing seed's were (D27). Content quality is phase 07's job.
- **Migrations:** numbered V30_n; before the branch merges, every version must sort above the versions already on `main`, or be renumbered (D55).
- **Swipe storage:** one swipe row per (student, career) holds the direction and time; a re-swipe overwrites it (D34). Each student also has one explore state row holding the unlock time and the career the next undo removes (D51).
- **Nudge:** a new affinity source for swipes goes through the feed's single affinity writer, so a re-swipe or undo replaces or removes the career's contribution instead of adding to it, inside the swipe's transaction (R12.3, R12.4, D33). Property `affinity.swipe-nudge`, default 0.1, joins the existing affinity properties (D2). Swipes don't change the feed's exploration-slot counter, which still counts reflections and abandons.
- **Deck:** the candidates are active careers in catalog order with no swipe, reflection or abandon for the student (D34). They are ranked by summed tag affinity like the feed, with ties going to catalog order and no exploration slot (R12.2). The feed's in-progress card is not excluded, and swiping it is allowed (D33: the swipe doesn't touch the feed).
- **Swipe rules:** the order is 404 for unknown or retired careers, then 409 for reflected or abandoned ones; a missing or unknown direction is 400 (D53). A swipe on a career the student already swiped replaces it and becomes the undoable one (D34).
- **Undo:** removes the career named in the explore state row, along with its swipe row and nudge, then clears that marker. With no marker (no swipe yet, or a second undo in a row) it returns 409 (R12.5, D51, D53). If the undone swipe had replaced an earlier one, the career is left with no swipe; the earlier direction is not restored (D34).
- **Unlock:** set once in the swipe transaction that brings the student's swiped-career count to 10, and never cleared (D40, D51). A student also counts as unlocked with at least one reflection or abandon, or with an in-progress feed card (D40, D52); these are checked when read, not backfilled. The threshold is a fixed 10, not a property (D40).
- **Feed lock:** before picking or returning a card, `GET /api/feed/next` returns `{career: null, locked: true, swipeCount, required: 10}` for a locked student, and `locked: false` in every other response (D54). A locked student never gets a stored feed card, so the existing in-progress guard already answers 409 on starting any career (R12.6).
- **`GET /api/me`:** identity can't depend on feed, so feed implements a new provider interface in `identity`, the same pattern as the intake prompt flag, to supply `swipeCount` and `exploreUnlocked`. Non-students get 0 and false (D54).
- **Response shapes:** `GET /api/explore/next` returns `{card: {careerId, title, tags, estimatedMinutes, hook, blocks}, exhausted: false}`, or `{card: null, exhausted: true}`. Card blocks use the experience's block shape (D54).
- **Security:** the explore routes stay STUDENT-only under deny-by-default (D26); nothing new is opened to counselors or the admin.
- **Privacy:** no counselor DTO or query gains swipe data; the admin module reads only an aggregate unlocked-student count from feed (R12.7, D42).
- **Pilot metrics:** `PilotMetricsService` gets one aggregate read from feed, the unlocked students within the cohort it already builds (demo excluded, signup filters applied). It reports `studentsExploreUnlocked` and `percentExploreUnlocked`, rounded like the other percentages (R9.7, D54).

## Testing Decisions

- **Seam:** HTTP integration tests on the shared Spring Boot test base (real app, dev profile, H2, Flyway), asserting only status codes, bodies and what later requests return, for R12.2–R12.7 and R9.7. Pure tests of the catalog validator over an in-memory snapshot for R12.1's rules, plus the existing seed-content test over the real migrations. The hand-run perf check for N1.3. The modularity test guards D50.
- **Fixtures:** the seeded catalog (27 careers with their new cards); students created through the test base's signup and insert helpers; swipes made through the API, with direct inserts only where a test needs 10+ swipes quickly; overridden `affinity.swipe-nudge` for R12.3; the counselor and admin helpers already used by the dashboard and pilot-metrics tests. For N1.3, the perf seed of 300 students × 20 reflections gains swipes per student, leaving their decks unexhausted.
- **Checks:**
  - R12.1: the validator rejects a 0- or 3-sentence hook, 2 media blocks, 3 links, a non-allowlisted embed host and an active career without a card; the seed passes.
  - R12.2: a fresh student gets the catalog's first career with title, tags, duration, hook and blocks; after affinity changes, the top-affinity career comes first; swiped, reflected and abandoned careers never appear; swiping every career gives `{card: null, exhausted: true}`; a fixed random seed shows no exploration pick.
  - R12.3: INTERESTED moves each tag +0.1 and NOT_FOR_ME −0.1, read through the affinity the feed ranks by; with an overridden property the nudge changes; the swiped career is still served by the feed; a forced failure leaves neither swipe nor nudge.
  - R12.4: INTERESTED then NOT_FOR_ME leaves each tag at −0.1 from that career, and the same direction twice leaves it at +0.1.
  - R12.5: undo returns 204, the career is back in the deck and its nudge is gone; a second undo returns 409; undo before any swipe returns 409.
  - R12.6: `GET /api/me` counts up to 10; at 10 the feed serves a career; an undo after unlock keeps `exploreUnlocked: true`; a student with a reflection, an abandon or a stored feed card is unlocked at 0 swipes (D52); before unlock the feed returns the locked body and starting a career returns 409; re-swipes don't raise the count.
  - R12.7: a linked counselor's student list and detail contain no swipe data after the student swipes; the route-inventory test lists the explore routes as STUDENT-only.
  - D53: 404 for unknown or retired careers, 409 for reflected or abandoned careers, 400 for a bad direction.
  - R9.7: with a mix of locked, swipe-unlocked and grandfathered students, plus a demo student, the endpoint reports the right count and percent, with and without `from`/`to`.
  - N1.3: the perf check drives `GET /api/explore/next`, the swipe and the undo; the swipe and next-card p95 are under 100 ms, every other route stays under 300 ms (N1.1), and the feed stays under 100 ms (N1.2) with the new lock check.
- **Acceptance for the phase:** a seeded student swipes 10 cards over HTTP, and `GET /api/feed/next` turns from `locked: true` to serving a career; the N1.3 perf run passes.
- **Prior art:** the feed module's HTTP tests for ranking, abandon and the in-progress guard, plus their test support; the affinity HTTP and properties tests (property overrides, forced-failure rollback); the catalog validation and seed-content tests; the pilot-metrics HTTP tests; the route-inventory and data-minimisation security tests; and the perf check, extended for D30.

## Out of Scope

- Swipes in the student's export: phase 05 (R16.3).
- Deleting a student's swipes on account purge: phase 06 (R17).
- Better explore card content: phase 07 (R19, D44).
- The Explore screens, swipe gestures and locked-feed UI: the frontend's own plan.
- A Prometheus gauge for the unlock rate: R9.7 names only the endpoint.
- Swipe counts on the counselor dashboard: rejected by D42.
- A configurable unlock threshold: rejected by D40.

## Further Notes

- D52 adds a third grandfathering case, an in-progress feed card, to the two R12.6 names. If R12.6's text should name it, run `amend` on R12.6.
- The perf check's route scan fails with MISSING ROW until the explore routes get perf rows, so the perf task must land with or after the routes.
