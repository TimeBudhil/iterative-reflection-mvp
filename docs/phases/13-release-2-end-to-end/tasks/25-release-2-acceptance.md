# 25: Release 2 acceptance

**What to build:** Run the phase's acceptance by hand on a local deployment (D114): the full student flow from signup through Explore, the unlock, reflections, intake, My Journey, Insights, comparison, guides and export, the counselor export, the admin deactivate/restore and purge, and dark mode. Check that only the allowed fields are stored, and that the dev database migrates to the new content with existing data intact.

**Blocked by:** 01, 02, 03, 04, 05, 06, 07, 08, 09, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24

**Covers:** N6.7, N8.8, R43.5 [dev database migrates with data in place]

**Status:** `⬜` ready

- [ ] N6.7 holds by hand: signup → Explore × 10 (one undo) → unlock → reflect × 3 → intake → My Journey → Compare, plus the counselor export, admin deactivate/restore, guides and dark mode flows
- [ ] Every new page passes an axe scan by hand
- [ ] N8.8 holds: an HTTP or schema test shows only the allowed fields are stored, release 2 adds only swipes and the privacy version, and no birthdate column exists
- [ ] R43.5 holds: a dev H2 with reflections, swipes and page progress migrates through V41 with that data intact
- [ ] The backend tests, Vitest suite, existing Playwright suite, typecheck and lint all pass
- [ ] The phase acceptance in the phase doc holds, recorded in HISTORY
