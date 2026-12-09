# 16: Deactivate for deletion

**What to build:** The admin deactivates a student for deletion (D94): status becomes pending deletion with `purgeAt` 30 days out, the student's sessions end, and sign-in gives the generic 401. Counselor lists, counselor detail and pilot metrics treat the student as gone. The action is logged in admin activity with the student id only (D86). The Students table gets the row action, confirm dialog and in-place status update, and the activity tab its label.

**Blocked by:** None (13/15 is `✅`)

**Covers:** R41.2, R41.5 [deactivated], R21.2, R21.4 [deactivated label]

**Status:** `⬜` ready

_Found in the e2e run (2026-12-09, moved from phase 13):_ R21.2 fails: deactivating a student shows "couldn't deactivate account, please try again".

- [x] HTTP test: R41.2's criterion holds: status and `purgeAt` set, the student's existing session returns 401, and sign-in returns the generic 401
- [x] HTTP test: the student drops out of a linked counselor's list, counselor detail returns 403, and pilot metrics no longer count them
- [x] HTTP test: a `STUDENT_DEACTIVATED` activity row carries the student id and no name or email
- [ ] R21.2's criterion holds by hand: the confirm dialog text, and the status updates without a reload
- [ ] R21.4 [deactivated] holds by hand: the activity tab shows "Deactivated student #id"
- [x] Backend tests, Vitest, typecheck and lint pass

_Unverified:_ the two by-hand screen checks (R21.2 confirm dialog and in-place status update, R21.4 "Deactivated student #id" label) were left for the user's end-to-end check; the label wording is covered by a Vitest test.
