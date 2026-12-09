# 01: Explore card and home

**What to build:** Explore becomes the student home (D47). A student lands on Explore after sign-in, signup and at the root, or on the feed once the deck reports exhausted. Explore is the first sidebar item. The page shows one explore card at a time from the explore endpoint (D112), and the empty-deck screen when nothing is left. Existing Playwright specs that assumed the feed as home are updated so the suite stays green.

**Blocked by:** None (can start immediately)

**Covers:** R14.1, R14.2, R14.6, N5.4 [lands on Explore with no extra click]

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end`)

- [ ] R14.1's criterion holds by hand: sign-in, signup and the root land a student on Explore before and after the unlock, and on the feed once the deck is exhausted
- [x] Explore is the first item in the student sidebar
- [ ] R14.2's criterion holds by hand: title, hook, tags, "~N min", at most one sandboxed video or image, up to 2 links opening in a new tab with `noopener noreferrer`, and no list of careers
- [ ] R14.6's criterion holds by hand: an exhausted deck shows "You've seen every explore card." with a link to the feed, not an error
- [ ] N5.4 [zero-click start] holds by hand: right after signup the student is on Explore with a card ready to swipe
- [ ] The existing Playwright suite, Vitest suite, typecheck and lint pass

_Unverified:_ the four by-hand items (R14.1, R14.2, R14.6, N5.4) need a local deployment checked by eye (D114); not run here.
_Unverified:_ the Playwright suite: one chromium run (the allowed one) failed, because fresh students are locked out of the feed until 10 swipes (D47, R3.7) and because a merge landed mid-run. The specs were then fixed (new `unlockExplore`/`openFeed`/`signInToFeed` helpers in `e2e/support/helpers.ts`, landings now expect `/student/explore`) but not re-run, since only one headless run is allowed. Vitest (318), typecheck and lint pass.
