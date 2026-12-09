# 13: Student export

**What to build:** The `privacy` module serves a student's own export as one JSON attachment holding every R40.3 section. Settings gets a "Download my data" card that fetches it through the typed client and saves it from a blob as `iterative-reflection-export-<date>.json` (D116).

**Blocked by:** 12

**Covers:** R40.3, R19.3, N7.4, N8.9 [student export]

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end-t13`)

- [x] HTTP test: R40.3's criterion holds: profile without password hash, links, every reflection with history, intake, swipes, abandons and page progress, sent as an attachment
- [x] HTTP test (N8.9): two seeded students' exports each hold none of the other's id, email, reflections or swipes, and no password hash
- [x] Perf check (N7.4): the export for 30 reflections with history and 27 swipes returns in < 2 s
- [x] Vitest: the export filename for a given date
- [ ] R19.3's criterion holds by hand: the button saves the file with that name
- [x] Backend tests, Vitest, typecheck and lint pass

_Unverified:_ "R19.3's criterion holds by hand: the button saves the file with that name": left for the user's end-to-end check (no Playwright this run; the filename is covered by Vitest, the card builds and typechecks).
