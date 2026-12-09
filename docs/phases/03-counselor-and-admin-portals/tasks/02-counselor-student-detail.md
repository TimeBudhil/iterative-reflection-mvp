# 02: Counselor student detail

**What to build:** Verify `/counselor/students/[id]` end to end: a student row opens the detail with its four read-only sections (top 5 interests, reflections, abandoned careers, intake answers), the page has no inputs that change student data, a student with no activity shows an empty state in each section, a 403 shows the "hasn't shared" copy (D7), and a 5xx shows the retry panel. Run the existing counselor-student-detail spec and the student-detail Vitest model tests against students seeded through the API, write any missing check, and fix the page where a check fails (D58).

**Blocked by:** None (can start immediately)

**Covers:** R9.5

**Status:** `⬜` ready

- [ ] R9.5's criterion holds: a linked student's row opens the detail showing top 5 interests (tag and category), reflections (career, verdict, score per dimension, open answers, date), abandoned careers (career, last page reached, count) and intake answers.
- [ ] The detail page's main area has no input, form or button that changes student data.
- [ ] A seeded student with no activity shows an empty state in every section, not a blank or an error.
- [ ] A 403 on the detail shows "This student hasn't shared their progress with you."
- [ ] A 5xx on the detail shows the retry panel with the request id, never the backend's raw text.
- [ ] On a reset dev backend, the counselor-student-detail spec and the student-detail model tests pass.
