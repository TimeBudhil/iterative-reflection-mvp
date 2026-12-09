# 12: Who viewed my data and consent screen

**What to build:** A new `privacy` module with no tables (D121) serves a student's access log from counselor's audit rows. Counselor linking adds a consent preview that returns a counselor's name for a valid code and counts misses toward the link rate limit. Settings gets the "Who viewed my data" card, and entering a code in Settings or at signup shows the consent screen before anything links.

**Blocked by:** 07

**Covers:** R40.1, R40.2, R19.1, R19.2

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end`)

- [x] HTTP test: R40.1's criterion holds: the student's audit rows, newest first and paginated; another student's rows never appear
- [x] HTTP test: R40.2's criterion holds: a valid active code returns the name; an unknown or deactivated code returns 404 and counts toward the rate limit until 429
- [ ] R19.1's criterion holds by hand: the card lists counselor name, Allowed/Denied badge and local time, paginated, or the empty copy
- [ ] R19.2's criterion holds by hand: in Settings only "Link" sends the request after "<name> will see:"; at signup the same text shows under the code field; 404 and 429 use the R8.5 copy
- [x] Backend tests, Vitest, typecheck and lint pass

_Unverified:_ The two by-hand screen checks (R19.1 card, R19.2 consent flow in Settings and at signup) are left for the user's end-to-end check. The preview is open to anonymous callers (misses rate-limited per client IP), so the signup text names the counselor; that is covered by tests but the screen itself is part of the R19.2 by-hand check. The Playwright specs for the link flow were edited for the new Continue then Link steps but not run (no headless runs).
