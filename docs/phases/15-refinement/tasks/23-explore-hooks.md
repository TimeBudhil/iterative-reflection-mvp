# 23: Explore hooks

**What to build:** Rewrite every explore card's hook so a student can decide in 30 seconds: what the person actually does all day, in at most 2 sentences and 40 words, with no salary or prestige framing alone. A written checklist is drafted, applied, and signed off by the project owner.

**Blocked by:** None (13/21 is `✅`)

**Covers:** R43.4

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end`)

_Found in the e2e run (2026-12-09, moved from phase 13):_ the project owner's hook sign-off is still pending.

- [x] The written hook checklist exists and is recorded in HISTORY
- [x] Seed test: every hook is ≤ 2 sentences and ≤ 40 words
- [ ] Every hook passes the checklist, signed off by the project owner, with the sign-off recorded in HISTORY
- [x] Changes arrive only through V41 migrations, and backend tests pass

_Unverified:_ "Every hook passes the checklist, signed off by the project owner": the sign-off is the project owner's and was left for the user's sign-off; the checklist is in HISTORY and items 3, 5 and 6 of it are by-hand checks.
