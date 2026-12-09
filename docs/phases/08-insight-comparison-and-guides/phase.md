# Phase 08: Insight, comparison and guides

_Written 2026-12-04 · closes R37, R38, R39 · checks none · decisions D71, D84, D103, D104, D105, D106, D107 · blocked by: none · parallel with: 03 · status `⬜`_

## Problem Statement

A student's data already shapes the feed, but the student can't see it. They can't see which tags they lean towards, which careers they dropped, or how their scores move over time. To weigh two or three careers they've reflected on, they have to open each reflection one at a time. And there's nowhere in the app to learn the next practical steps, such as setting up LinkedIn or asking a professional for an informational interview.

## Solution

Two new student read views and one new content area. `GET /api/students/me/insights` returns the student's top interests, abandoned careers and score trends, built from affinity, abandons and reflections that already exist. `GET /api/students/me/compare?careerIds=` returns 2–3 reflected careers side by side. Both live in a new table-less `insight` module (D103). A new `guide` module owns seeded, read-only guides in pages of content blocks. They're validated at migrate time with the same block rules as careers (D106), and any student can read them through `GET /api/guides` and `GET /api/guides/{slug}`.

## User Stories

1. As a student, I want to see my top interests, so that I understand what the feed thinks I lean towards (R37.1).
2. As a student, I want my top interests as tag names with their category and no scores, so that I don't read a number as a grade (R37.1).
3. As a student, I want at most 5 top interests, highest affinity first, ties broken by tag id, so that the list is short and stable between requests (R37.1, D104).
4. As a student, I want tags I scored negatively left out of my top interests, so that the list shows only real interests (D104).
5. As a new student with no affinity yet, I want an empty top-interests list, not an error (R37.1, D104).
6. As a student, I want intake interests to count towards my top interests, so that they show before my first reflection (R37.1, R30.4).
7. As a student, I want to see the careers I abandoned with their title, the last page I reached and how many times I abandoned each, so that I can spot what I gave up on (R37.1).
8. As a student, I want a career I abandoned and later reflected on to stay in my abandoned list, so that it matches what my counselor sees (D104).
9. As a student, I want my abandoned list ordered most recent first, the way the counselor view orders it (D104).
10. As a student who never abandoned, I want an empty abandoned list (R37.1).
11. As a student, I want the average score for each reflection dimension, by calendar month, so that I can see how my ratings change (R37.1).
12. As a student, I want each reflection to count once, at its current version, in the UTC month it was last updated, so that an edit moves it to the month of the edit (D104).
13. As a student, I want a dimension grouped by its question key across question versions, so that rewording a question doesn't split its trend (D104, R29.1).
14. As a student, I want trend months in ascending order with unrounded averages, so that the frontend can chart and format them (D104).
15. As a student with no reflections, I want an empty trend list (R37.1).
16. As a student, I want insights to only ever show my own data, so that no other student's tags, abandons or scores leak to me (R37.1).
17. As a counselor or admin, I get 403 on the student's insights endpoint, since it's a student route (D84).
18. As a signed-out visitor, I get 401 on insights, compare and guides (D84).
19. As a student, I want to compare 2 or 3 careers I've reflected on side by side, so that I can weigh them (R38.1).
20. As a student, I want each compared career to show its title, summary, tags, duration, verdict, the current score per dimension and my open answers (R38.1).
21. As a student, I want careers returned in the order I picked them (D105).
22. As a student, I can pass `careerIds` comma-separated or as a repeated parameter (D105).
23. As a student, passing fewer than 2 or more than 3 ids returns 400 (R38.1).
24. As a student, repeated ids count once, so `1,1` is fewer than 2 and returns 400 (D105).
25. As a student, a missing or non-numeric `careerIds` returns 400 (D105).
26. As a student, any id I haven't reflected on returns 409, including an unknown career id (R38.1).
27. As a student, a malformed request returns 400 even if it also names a career I haven't reflected on, because the 400 checks come first (D105).
28. As a student, I can still compare a career I reflected on that has since been retired (D105).
29. As a student, I can never compare another student's reflection: an id only they reflected on returns 409 for me (R38.1).
30. As a student, I want to list the guides with slug, title and summary, in the seeded display order (R39.2, D106).
31. As a student, I want to open a guide by slug and read its pages of content blocks, in the same block shape as a career experience (R39.2, D106).
32. As a student, I get 404 for an unknown slug (R39.2).
33. As a student who hasn't unlocked the feed yet, I can still read guides (R39.2).
34. As a student, reading a guide stores nothing about me (R39.2).
35. As the project owner, I want at least three guides seeded (LinkedIn basics, talking to a professional, informational interviews) (R39.1).
36. As the project owner, I want a guide with a non-allowlisted embed host, an http URL, a malformed block, a bad slug, a blank title or summary, no pages, a page gap or an empty page to fail migration, and so stop startup (R39.1, D106).
37. As the project owner, I want guides to change only through migrations, with no create, update or delete endpoint (R39.1).
38. As a developer, I want restarts not to duplicate guide rows (R39.1).

## Implementation Decisions

- **Modules:** insights and comparison are a new `insight` module with no tables. It depends only on the public APIs of `feed` (affinity, abandoned careers), `reflection` (current reflections with answers) and `career` (career summaries and tags). Guides are a new `guide` module that owns its tables and depends on `career` only for the content-block rules. Both use the layered packages of D71 and pass the modularity check (D103, D106).
- **Public API growth:** `insight` reuses what already exists: top affinities by tag, the abandoned-career list the counselor view uses, a student's reflections at their current version with question keys, and career lookup with tags. Where a call doesn't exist yet, it's added to the owning module's public interface. `insight` never reads another module's tables (D103).
- **Insights response:** three lists: top interests (tag name and category, at most 5, affinity > 0 only, highest first, ties by tag id); abandoned careers (title, `lastViewedPage`, abandon count, most recent first, every abandon row); trends (one entry per UTC calendar month of a reflection's `updatedAt`, ascending, each with the per-question-key average of the current version's scores, unrounded). Scores never appear in top interests (R37.1, D104).
- **Compare request:** `careerIds` binds both the comma-separated and the repeated form. Ids are de-duplicated, keeping first occurrence. A missing parameter, a non-numeric id, or fewer than 2 or more than 3 distinct ids returns 400 through the existing problem-details handling. Only then is each id checked against the student's reflected careers, and any miss returns 409 (R38.1, D105).
- **Compare response:** one entry per career in request order: title, summary, tags, estimated duration, verdict and, per dimension of the current version, the question key, prompt, score and open answer (null when blank). Retired careers that were reflected on are included (D105).
- **Guide storage:** guide, page and block tables in the `guide` module. A guide has a unique slug, title, summary and display order. Pages are numbered from 1 and blocks are ordered within a page, using the R27.2 block types. Rows arrive only through Flyway seed migrations (R39.1, D106).
- **Guide validation:** `career` exposes its content-block rules (type, body or url, https without credentials, embed host on `career.embed-hosts`) as public API, using the same implementation as the catalog check. `guide` runs its own after-migrate check that applies those rules plus: slug is lowercase words joined by hyphens, title and summary are non-blank, the guide has at least one page, pages run 1..n without gaps, and each page has at least one block. Any problem fails migration and so startup, as with R27.3 (D106).
- **Guide endpoints:** `GET /api/guides` returns slug, title and summary in display order, unpaged. `GET /api/guides/{slug}` returns the guide with its pages and blocks, in the same block shape as `GET /api/careers/{id}/experience`. An unknown slug returns 404. No write route exists, no unlock check runs, and nothing is stored on read (R39.2, D106).
- **Security:** all four routes are STUDENT-only under deny by default, with no `SecurityConfig` change. The student id always comes from the session, never from the request (D84, R37.1).
- **Migrations:** this phase's migrations (guide tables, then the guide seed) are numbered V40_n. Before the branch merges, check they sort above every version on `main` and renumber them if not. Seeds are idempotent across restarts because Flyway runs each once (D107).

## Testing Decisions

- **Seam:** the HTTP API, through the existing `HttpIntegrationTest` base: the full context on H2 with Flyway, a real student session, and assertions only on status codes and bodies. It catches wiring, security, module reads and serialization. It misses month bucketing across odd clock edges, which a unit test on the pure grouping covers with a fixed `Clock`. Guide validation is checked a second time at the domain seam, the pure validator over an in-memory guide snapshot, like `CatalogValidationTest`. Module boundaries are checked by the existing modularity test.
- **Fixtures:** test students created through signup or the base helpers. Reflections are made through the existing reflection test support (view all pages, submit, edit), with the `Clock` overridden to place `updatedAt` in chosen months. Abandons go through the existing feed test support, and intake through the intake test support. Guides come from the real V40 seed. Invalid guides are built in memory for the validator test only.
- **Checks:**
  - R37.1: a student with intake, reflections and abandons gets top interests (≤5, no scores, negatives excluded, ties by tag id), abandoned careers with title, `lastViewedPage` and count, and monthly per-dimension averages where an edit moves a reflection to the edit's month.
  - R37.1: a second student's data in the same database never appears.
  - R37.1: a fresh student gets three empty lists.
  - R37.1: a counselor gets 403 and anonymous gets 401.
  - R38.1: 2 and 3 reflected careers come back in request order with every listed field, comma and repeated forms both work, and a retired reflected career is included.
  - R38.1: 1 id, 4 ids, `1,1`, a missing parameter and a non-numeric id each return 400. A malformed request that also names an unreflected id returns 400.
  - R38.1: an unreflected, unknown or other-student-only id returns 409.
  - R39.1: the seed has ≥3 guides with the named topics, each with a slug, title, summary and ordered pages. The validator rejects a non-allowlisted embed, an http URL, a TEXT block with a url, a bad slug, a blank title, no pages, a page gap and an empty page. Restart doesn't duplicate rows. The route inventory shows no POST, PUT, PATCH or DELETE under `/api/guides`.
  - R39.2: the list returns slug, title and summary in display order, and a slug returns pages with typed blocks in order. An unknown slug returns 404. A locked student (no swipes, no reflection) can read guides. No table row changes on read.
- **Acceptance for the phase:** a seeded student gets their insights, compares 3 reflected careers and reads a guide by slug, while another student's insight and compare data is never returned to them.
- **Prior art:** `CareerExperienceHttpTest` (block shape and order), `CatalogValidationTest` and `SeedContentTest` (migrate-time validation and seed checks), `ReflectionHttpTest` and `ReflectionEditHttpTest` with `ReflectionTestSupport` (reflection fixtures), `AbandonHttpTest` and `AffinityHttpTest` with `FeedTestSupport`, `OwnershipMatrixHttpTest` (cross-student isolation), `RouteInventoryHttpTest` (no write routes, deny by default), `ModularityTest`.

## Out of Scope

- Swipes, Explore and the unlock itself: phase 07 (R36). Guides only have to ignore the unlock.
- Showing insights, comparisons or guides to counselors or in pilot metrics: not asked by R37–R39.
- Insights or guides in the student export: phase 09 (R40).
- Checking guide links by hand and improving guide content: phase 10 (R43).
- Guide reading progress, bookmarks or authoring endpoints: excluded by R39.1 and R39.2.
- Recomputing affinity, or weighting it by verdict: X35, X36.
- The frontend screens for these views: the frontend's own plan.

## Further Notes

- Phase 07 is written and built in parallel and will add its own migrations. Agree the version ranges when both branches are open, and apply the D107 merge-time check to whichever merges second.
- Affinity used for top interests includes intake boosts, reflections and abandon penalties. Once phase 07 lands, it also includes swipe nudges (D91). Insights don't need a change for that.
