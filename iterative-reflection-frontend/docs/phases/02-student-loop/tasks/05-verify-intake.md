# 05: Verify the intake

**What to build:** Run the intake checks (other than the feed's prompt modal, which task 01 covers) against the dev backend, fix every gap test-first at the intake page or its model, and fill any R7.1–R7.3 acceptance criterion no check covers yet.

**Blocked by:** None (can start immediately)

**Covers:** R7.1, R7.2, R7.3

**Status:** `🟡` in progress (branch `phase/frontend-02-student-loop-t05`)

- [x] R7.1's criterion holds: TAGS questions render as multi-select chips grouped by category, TEXT questions as textareas, built only from the intake questions
- [x] R7.2's criterion holds: no intake yet is empty and saves with POST, toast and feed; an existing intake is prefilled and saves with PUT, toast and Settings
- [x] R7.3's criterion holds: fewer than 3 reflections shows "The intake opens after your 3rd reflection." instead of the form
- [x] A 400 field error on submit shows next to its question
