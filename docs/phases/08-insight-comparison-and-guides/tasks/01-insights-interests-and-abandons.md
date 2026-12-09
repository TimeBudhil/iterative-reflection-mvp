# 01: Insights endpoint with top interests and abandoned careers

**What to build:** Create the table-less `insight` module and `GET /api/students/me/insights`, returning the signed-in student's top interests and abandoned careers, with an empty trends list for now. Top interests are at most 5 tags with affinity above zero, highest first, ties by tag id, shown as tag name and category with no score; intake boosts count. Abandoned careers are every abandon row the counselor view lists (title, last viewed page, abandon count), most recent first, including careers later reflected on. Data comes only through the feed and career public APIs, and the student id only from the session.

**Blocked by:** None (can start immediately)

**Covers:** R37.1 [top interests and abandoned careers]

**Status:** `⬜` ready

- [ ] A student with intake interests, reflections and abandons gets at most 5 top interests as tag name and category, highest affinity first, ties by tag id, with no score field and no tag scored at or below zero (D104)
- [ ] The abandoned list shows title, `lastViewedPage` and abandon count per career, most recent first, and keeps a career the student abandoned and later reflected on (D104)
- [ ] A fresh student gets 200 with three empty lists
- [ ] A second student's tags and abandons in the same database never appear in the first student's response (R37.1's criterion holds: another student's data is never returned)
- [ ] A counselor and an admin get 403, and an anonymous request gets 401
- [ ] The modularity test passes with `insight` reading only other modules' public APIs (D103)
