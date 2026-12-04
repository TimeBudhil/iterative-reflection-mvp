# 04: Verify My Journey

**What to build:** Run the my-journey checks and the journey model unit tests against the dev backend, fix every gap test-first at the journey page or its model, and fill any R6.1–R6.6 acceptance criterion no check covers yet. Every verdict chip, badge and bar uses the one shared verdict mapping (D31, D32, D33, D37).

**Blocked by:** None (can start immediately)

**Covers:** R6.1, R6.2, R6.3, R6.4, R6.5, R6.6

**Status:** `🟡` in progress (branch `phase/frontend-02-student-loop-t04`)

- [x] R6.1's criterion holds: the Reflections tab calls only the reflections list, every page at `size=100`
- [x] R6.2's criterion holds: the stat strip's counts and per-dimension averages match the rows exactly
- [x] R6.3's criterion holds: Saved (YES + MAYBE) is the default, YES/MAYBE/NO/All tabs filter, rows show title, verdict badge and date, newest first
- [x] R6.4's and R6.5's criteria hold: a row opens review mode and carries "Edit reflection"; 0 reflections shows the empty state with a feed link
- [x] R6.6's criterion holds: YES `positive`, MAYBE a `highlight` tint over opaque `surface`, NO `muted` and never red; the bar is proportional with an accessible label, one kind fills it, 0 reflections shows none
