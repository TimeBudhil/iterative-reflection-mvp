# 11: Guides

**What to build:** A new `guide` module owns guide, page and block tables with a display order, seeded by a V40 migration with at least 3 guides (D106, D115). Career exposes its content-block rules, and guide's after-migrate check applies them plus its own slug, title, summary and page rules. Two read-only student endpoints list guides and return one by slug, not gated by the unlock. The frontend adds a Guides sidebar item, the list and guide pages rendered with the experience's block renderer.

**Blocked by:** None (can start immediately)

**Covers:** R39.1, R39.2, R18.1, R18.2

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end`)

- [x] HTTP and seed tests: ≥3 guides with the named topics, each with slug, title, summary and ordered pages; a restart duplicates nothing; the route inventory shows no write routes for guides
- [x] Validation test: a non-allowlisted embed, an http URL, a TEXT block with a url, a bad slug, a blank title, no pages, a page gap and an empty page are each rejected
- [x] HTTP test: the list is in display order, a slug returns typed blocks in order, an unknown slug is 404, a locked student can read, and nothing is written on read
- [ ] R18.1's criterion holds by hand: the Guides sidebar item lists title and summary, before and after the unlock
- [ ] R18.2's criterion holds by hand: guide pages render every block type with Previous/Next and "Page n of m"; an unknown slug shows the 404 page
- [x] Backend tests, Vitest, typecheck and lint pass

_Unverified:_ R18.1 and R18.2 by-hand screen checks (Guides sidebar item, guide pages with Previous/Next and "Page n of m", 404 for an unknown slug) need a local deployment and a browser, which this run doesn't have (D114: no new Playwright specs).
