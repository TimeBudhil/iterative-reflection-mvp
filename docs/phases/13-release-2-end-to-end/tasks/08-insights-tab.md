# 08: Insights tab

**What to build:** A new `insight` module with no tables (D103) serves a student's own insights: top interests, abandoned careers and monthly score trends, shaped by D104. My Journey gets Reflections and Insights tabs kept in the URL; Insights loads only when opened and shows the interests as chips, the abandons, and a small chart with a table equivalent, never an affinity number (D51).

**Blocked by:** None (can start immediately)

**Covers:** R37.1, R15.1, R15.2, N3.7 [insights chart]

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end`)

- [x] HTTP test: R37.1's criterion holds: top interests (≤5, affinity > 0, ties by tag id, no scores), every abandon with title, last page and count, and monthly averages where an edit moves a reflection to its month
- [x] HTTP test: another student's data never appears; a fresh student gets three empty lists; a counselor gets 403 and anonymous gets 401
- [x] Unit test with a fixed clock: month bucketing at month and year edges in UTC
- [ ] R15.1's criterion holds by hand: Reflections is the default and unchanged, `?tab=insights` opens Insights, and the insights request fires only then
- [ ] R15.2 and N3.7 [insights] hold by hand: chips by category, abandons, the chart with a table screen readers reach, no affinity numbers, and the R6.5 empty state at 0 reflections
- [x] Backend tests, Vitest (display grouping), typecheck and lint pass

_Unverified:_ the two by-hand screen checks (R15.1 tabs and request timing; R15.2 and N3.7 chips, abandons, chart, table, empty state) need a local deployment checked in a browser, and no Playwright spec is allowed (D114), so they could not run here.
