# 14: Counselor export

**What to build:** A linked, active counselor downloads a student's export: the R40.3 file without swipes (D99, D100). Every attempt writes an audit row, including a 403 for an unlinked student; the admin can't download it. The counselor's student detail page gets "Download data", saved the same way as the student's (D116), with a 403 showing the not-shared copy.

**Blocked by:** 13

**Covers:** R40.4, R20.1, N8.9 [counselor export]

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end-t14`)

- [x] HTTP test: R40.4's criterion holds: a linked active counselor gets the export without swipes, and an audit row is written
- [x] HTTP test: an unlinked counselor gets 403 with an audit row; a deactivated counselor gets 403 (R26.9); the admin gets 403
- [x] HTTP test (N8.9): the counselor export for one student holds nothing of another student's
- [ ] R20.1's criterion holds by hand: "Download data" saves the file, and a 403 shows the R9.5 copy
- [x] Backend tests, Vitest, typecheck and lint pass

_Unverified:_ "Download data" saves the file and a 403 shows the R9.5 copy: a by-hand screen check, left for the user's end-to-end check.
