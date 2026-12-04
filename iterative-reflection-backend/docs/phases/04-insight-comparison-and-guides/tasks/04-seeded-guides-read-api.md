# 04: Seeded guides and the read API

**What to build:** Create the `guide` module with its own guide, page and block tables and a Flyway seed of at least three guides (LinkedIn basics, talking to a professional, informational interviews), each with a unique slug, title, summary, display order and pages of R3.2 content blocks. Add `GET /api/guides` (slug, title and summary in display order, unpaged) and `GET /api/guides/{slug}` (the guide with its pages and blocks, in the same block shape as the career experience endpoint; unknown slug returns 404). Both are STUDENT-only by deny by default, run no unlock check, store nothing on read, and no write route exists. Migrations are numbered V40_n (D49).

**Blocked by:** None (can start immediately)

**Covers:** R15.1 [tables, seed, no write endpoints], R15.2

**Status:** `⬜` ready

- [ ] The seed holds at least three guides covering LinkedIn basics, talking to a professional and informational interviews, each with a slug, title, summary and ordered pages, and a restart adds no duplicate rows (R15.1)
- [ ] `GET /api/guides` returns slug, title and summary for every guide in display order (R15.2)
- [ ] `GET /api/guides/{slug}` returns pages in order with typed blocks in order, in the career experience's block shape, and an unknown slug returns 404 (R15.2, D48)
- [ ] A locked student (no swipes, no reflection) can read both routes, and no table row changes on read (R15.2)
- [ ] The route inventory shows no POST, PUT, PATCH or DELETE under `/api/guides`, a counselor gets 403 and an anonymous request gets 401 (R15.1, D26)
- [ ] The modularity test passes, and the guide migrations are numbered V40_n and sort above every version on `main` (D49)
