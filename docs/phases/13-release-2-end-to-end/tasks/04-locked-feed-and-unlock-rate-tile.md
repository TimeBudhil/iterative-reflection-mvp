# 04: Locked feed and unlock-rate tile

**What to build:** While the feed reports `locked` (D112), the feed page shows the unlock progress and a link to Explore instead of a card. The admin's pilot metrics page adds a "% unlocked Explore" tile from the pilot-metrics fields (R33.7), under the same date filter as the other tiles.

**Blocked by:** None (can start immediately)

**Covers:** R3.7, R10.8

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end`)

- [ ] R3.7's criterion holds by hand: a locked student's feed shows "n of 10 swipes to unlock reflection", a progress bar and a link to Explore, and no card
- [ ] An unlocked student's feed is unchanged (existing feed Playwright specs pass)
- [ ] R10.8's criterion holds by hand: the tile shows the unlock percentage and follows the From/To filter
- [x] Vitest, typecheck and lint pass

_Unverified:_ items 1 and 3 are by-hand screen checks on a local deployment, which can't run here (D114). Item 2 needs the existing Playwright feed specs, and this run allows no headless runs.
