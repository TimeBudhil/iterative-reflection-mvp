# 01: Verify the feed

**What to build:** Run the feed-card checks and the intake spec's prompt-modal tests against the dev backend as it stands today, fix every gap test-first at the feed page or its model, and fill any R3.1–R3.6 acceptance criterion no check covers yet. The feed keeps no locked state and stays the student home (D49). A failing check is never loosened to pass.

**Blocked by:** None (can start immediately)

**Covers:** R3.1, R3.2, R3.3, R3.4, R3.5, R3.6

**Status:** `🟡` in progress (branch `phase/frontend-02-student-loop-t01`)

- [ ] R3.1's criterion holds: exactly one feed card with title, summary, tag chips and "~N min", nothing else listed
- [ ] R3.2's criterion holds: "Start" with no progress, "Continue (page n of m)" from the card alone (D27, D28), current right after returning from the experience
- [ ] R3.3's criterion holds: the same card after a reload and after signing out and back in
- [ ] R3.4's criterion holds: the exhausted state with its link to My Journey, no error
- [ ] R3.5's criterion holds: the intake prompt offers "Fill it in" and "Not now" and doesn't return on reload after either
- [ ] R3.6's criterion holds: progress bar and "n of 3 reflections" below 3, gone after the 3rd; "n career(s) explored" with no total, hidden at 0 (D38, D39)
