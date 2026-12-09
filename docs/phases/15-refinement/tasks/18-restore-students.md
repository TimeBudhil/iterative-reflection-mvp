# 18: Restore students

**What to build:** The admin restores a pending student before `purgeAt`, bringing them back to active with every row intact; after the purge, restore returns 404. The action is logged in admin activity. Pending rows in the Students table get Restore with a confirm dialog, and a 404 shows the already-deleted message and refetches.

**Blocked by:** 16, 17

**Covers:** R41.3, R41.5 [restored], R21.3, R21.4 [restored label]

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end-t18`)

_Found in the e2e run (2026-12-09, moved from phase 13):_ not tested: it needs a deactivated student, and 16 fails.

- [x] HTTP test: R41.3's criterion holds: restore before `purgeAt` returns the student to active, they can sign in, and their reflections, links and intake are intact
- [x] HTTP test: restore after the purge returns 404
- [x] HTTP test: a `STUDENT_RESTORED` row carries the student id only
- [ ] R21.3's criterion holds by hand: Restore confirms and updates the row; a 404 shows "This student has already been deleted." and refetches
- [ ] R21.4 [restored] holds by hand: the activity tab shows "Restored student #id"
- [x] Backend tests, Vitest, typecheck and lint pass

_Unverified:_ R21.3 by-hand screen check (Restore confirm, row update, 404 message and refetch): left for the user's end-to-end check.
_Unverified:_ R21.4 [restored] by-hand check (activity tab shows "Restored student #id"): left for the user's end-to-end check; the label text is covered by a Vitest test.
