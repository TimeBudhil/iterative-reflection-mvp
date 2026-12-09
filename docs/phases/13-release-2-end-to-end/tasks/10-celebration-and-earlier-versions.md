# 10: Celebration and earlier versions

**What to build:** The exhausted feed screen becomes a celebration: total reflections, the verdict bar, the top 3 YES careers by average score and a Compare link to those careers (hidden with fewer than 2 YES). In review mode a "See earlier versions" drawer lists the reflection's earlier versions from the existing versions endpoint, newest first, read-only.

**Blocked by:** 09

**Covers:** R17.1, R17.2

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end-t10`)

- [ ] R17.1's criterion holds by hand: the exhausted screen shows the total, the verdict bar and the top 3 YES careers, and Compare opens the comparison with them
- [ ] R17.1: with fewer than 2 YES careers the Compare link is hidden
- [ ] R17.2's criterion holds by hand: the drawer lists earlier versions newest first with date, verdict and scores, read-only, and the button is hidden with one version
- [ ] Vitest covers top-3 selection (ties included); existing exhausted-state Playwright specs pass
- [x] Vitest, typecheck and lint pass

_Unverified:_ the three by-hand screen items are left for the user's end-to-end check. For the Vitest item, top-3 selection (ties included) passes, but the existing exhausted-state Playwright specs were not run (headless runs: 0).
