# 22: Richer experiences

**What to build:** Every career's experience is enriched through V41 migrations: at least 4 pages and 2 media embeds, with one page on a day in the job and one on the path into it (education, cost, time).

**Blocked by:** 21

**Covers:** R43.3

**Status:** `🟡` in progress (branch `phase/13-release-2-end-to-end-t22`)

- [x] Seed test: every active career has ≥4 pages and ≥2 VIDEO_EMBED or AUDIO_EMBED blocks
- [x] Every career has a page covering a day in the job and one covering the path into it (checked by hand against a list)
- [x] Changes arrive only through V41 migrations, and the catalog validation passes
- [x] Backend tests pass

_Unverified:_ the 41 new second videos (V41_20) were confirmed to exist and be embeddable through YouTube oEmbed and chosen by title, but nobody has watched them, so their content and tone are left for the user's end-to-end check; the cost and time figures on the new path pages are general ranges from memory, not sourced, and are left for the user to sign off. No new links were added, so the R43.1 link check is unchanged.
