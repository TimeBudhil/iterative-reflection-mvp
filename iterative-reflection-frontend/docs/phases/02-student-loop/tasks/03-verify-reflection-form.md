# 03: Verify the reflection form

**What to build:** Run the submit-reflection and edit-reflection checks, the 400 and 409 paths and the reflection form unit tests against the dev backend, fix every gap test-first at the reflect page or the reflection form model, and fill any R5.1–R5.7 acceptance criterion no check covers yet. Edit prefill comes from the shared reflections-list query (D2); a 409 on PUT is the optimistic lock (D4).

**Blocked by:** None (can start immediately)

**Covers:** R5.1, R5.2, R5.3, R5.4, R5.5, R5.6, R5.7

**Status:** `🟡` in progress (branch `phase/frontend-02-student-loop-t03`)

- [x] R5.1's and R5.2's criteria hold: the form is built from the active questions with 1–10 scales, collapsible textareas with a live counter (≤1000) and the verdict; Submit stays disabled until all are set; a 400 field error shows next to its question
- [x] R5.3's criterion holds: a new submit refetches the account state and lands on the feed
- [x] R5.4's criterion holds: an existing reflection prefills, saves with PUT and returns to My Journey
- [x] R5.5's criterion holds: a double-click on Submit sends exactly one request
- [x] R5.6's criterion holds for all three 409 cases: unviewed last page back to the experience, other submit 409 "not open for reflection" with a feed link, concurrent PUT shows the "saved at the same time" copy and refetches
- [x] R5.7's criterion holds: the scale fills 1 to n in `primary`; the selected verdict takes its mapping color plus an outline and check icon (D34, D37)
