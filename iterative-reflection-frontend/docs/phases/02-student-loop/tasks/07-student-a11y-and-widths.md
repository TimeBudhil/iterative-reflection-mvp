# 07: Student accessibility and widths

**What to build:** Run the axe sweep, the a11y-forms checks and the width sweep on every student page on Chromium (D55), fix every violation test-first at the page or shared component it comes from, and extend the sweeps to any student page they skip.

**Blocked by:** None (can start immediately)

**Covers:** N3.1 [student pages], N3.3 [student forms], N4.2 [student pages]

**Status:** `🟡` in progress (branch `phase/frontend-02-student-loop-t07`)

- [x] N3.1's criterion holds: zero serious or critical axe violations on every student page (feed, experience, review mode, reflect, My Journey, intake, Settings)
- [x] N3.3's criterion holds on the reflection, intake, password, profile and link-by-code forms: every input labelled, each field error tied by `aria-describedby` and announced
- [x] N4.2's criterion holds at 1024 px and 768 px on every student page: no horizontal page scroll and every action reachable
- [x] Below 1280 px the sidebar sits behind the "Menu" button and opens and closes from it
