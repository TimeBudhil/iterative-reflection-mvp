# 01: Explore card and home

**What to build:** Explore becomes the student home (D47). A student lands on Explore after sign-in, signup and at the root, or on the feed once the deck reports exhausted. Explore is the first sidebar item. The page shows one explore card at a time from the explore endpoint (D112), and the empty-deck screen when nothing is left. Existing Playwright specs that assumed the feed as home are updated so the suite stays green.

**Blocked by:** None (can start immediately)

**Covers:** R14.1, R14.2, R14.6, N5.4 [lands on Explore with no extra click]

**Status:** `🟡` in progress (branch `phase/13-release-2-end-to-end-t01`)

- [ ] R14.1's criterion holds by hand: sign-in, signup and the root land a student on Explore before and after the unlock, and on the feed once the deck is exhausted
- [ ] Explore is the first item in the student sidebar
- [ ] R14.2's criterion holds by hand: title, hook, tags, "~N min", at most one sandboxed video or image, up to 2 links opening in a new tab with `noopener noreferrer`, and no list of careers
- [ ] R14.6's criterion holds by hand: an exhausted deck shows "You've seen every explore card." with a link to the feed, not an error
- [ ] N5.4 [zero-click start] holds by hand: right after signup the student is on Explore with a card ready to swipe
- [ ] The existing Playwright suite, Vitest suite, typecheck and lint pass
