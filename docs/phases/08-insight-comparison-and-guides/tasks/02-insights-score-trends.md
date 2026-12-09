# 02: Score trends in insights

**What to build:** Fill the trends list of the insights response. Each of the student's reflections counts once, at its current version, in the UTC calendar month of its last update, so an edit moves it to the edit's month. For each month, in ascending order, return the average score per question key, unrounded, with a dimension grouped by question key across question versions. The month grouping is a pure function tested with a fixed clock.

**Blocked by:** 01

**Covers:** R37.1 [score trends]

**Status:** `⬜` ready

- [ ] A student with reflections in two different months gets one trend entry per month, ascending, each with the unrounded average score per question key (D104)
- [ ] Editing a reflection moves its scores out of its original month and into the month of the edit, counted once at its current version (D104)
- [ ] Answers to two versions of a question with the same key land in one dimension (D104)
- [ ] A unit test on the month grouping with a fixed clock places reflections updated just before and just after a UTC month boundary in the correct months
- [ ] A student with no reflections gets an empty trends list, and a second student's reflections never appear in it
