# 03: Undo and unlock progress

**What to build:** After a swipe, Undo brings the last card back and hides until the next swipe. Until the student is unlocked, Explore shows "n of 10 swipes to unlock reflection" with a progress bar, read from the unlock state on the current user (D112). The 10th swipe shows a one-time "Reflection unlocked" notice with a link to the feed.

**Blocked by:** 02

**Covers:** R14.4, R14.5, N5.4 [progress visible without scrolling]

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end-t03`)

- [ ] R14.4's criterion holds by hand: Undo calls the undo endpoint, the card comes back, and Undo is hidden after an undo until the next swipe
- [ ] R14.5's criterion holds by hand: the progress line and bar show n of 10 until the unlock and update after every swipe and undo
- [ ] The 10th swipe shows the "Reflection unlocked" notice once, with a link to the feed, and it doesn't come back on reload
- [ ] N5.4 [progress] holds by hand: at 1280 px the unlock progress is visible without scrolling
- [x] Vitest covers any pure progress or notice logic; Vitest, typecheck and lint pass

_Unverified:_ items 1 to 4 (R14.4, R14.5, the one-time notice, N5.4 at 1280 px) are left for the user's end-to-end check; they are by-hand screen checks and no headless run was allowed.
