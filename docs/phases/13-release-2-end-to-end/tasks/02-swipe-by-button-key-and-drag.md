# 02: Swipe by button, key and drag

**What to build:** A student swipes the explore card by the "Interested" / "Not for me" buttons, the → / ← keys, or a drag (D53). The drag uses hand-written Pointer Events: a horizontal drag past 25% of the card's width swipes, and vertical movement scrolls the page (D118). One action sends one swipe, and the next card appears after the 204. With reduced motion the card changes with no animation.

**Blocked by:** 01

**Covers:** R14.3, N3.6, N4.3

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end`)

- [x] Vitest: the drag threshold decision swipes right past +25% of the card width, left past −25%, and does nothing below it or on a mostly vertical move
- [ ] R14.3's criterion holds by hand: buttons, arrow keys and drag each send the right direction, and the buttons are disabled while a swipe is pending, so a double click sends one request
- [ ] N3.6 holds by hand: every swipe works by keyboard alone, and with `prefers-reduced-motion` there's no slide or fling
- [ ] N4.3 holds by hand at 768 px in touch emulation: a horizontal drag past the threshold swipes, a vertical drag scrolls
- [ ] The existing axe scan covers the Explore page with no violations
- [x] Vitest, typecheck and lint pass

_Unverified:_ the R14.3, N3.6 and N4.3 by-hand items: left for the user's end-to-end check. The axe scan item: it is a Playwright run and this build had 0 headless runs, so it was left for the user's end-to-end check.
