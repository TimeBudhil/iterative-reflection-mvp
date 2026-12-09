# 21: Larger catalog

**What to build:** Grow the catalog to at least 40 active careers, at least 3 in each of the 9 clusters (D70), each with its seeded explore card, through new V41 migrations only (D115, R27.6). Content is drafted to match the existing seed format and the approved taxonomy.

**Blocked by:** 11

**Covers:** R43.2, R43.5 [new content through new migrations only]

**Status:** `🟡` in progress (branch `phase/13-release-2-end-to-end-t21`)

- [x] Seed test: ≥40 active careers, ≥3 in each of the 9 clusters, and every active career has an explore card
- [x] Every new or changed row arrives in a V41 migration that sorts above every version on `main`; no earlier migration is edited
- [x] The catalog's after-migrate validation passes on the new content
- [x] Backend tests pass

_Unverified:_ the BLS Occupational Outlook links and YouTube video ids in the 14 new careers: the YouTube ids were checked against YouTube's oEmbed (all CareerOneStop videos), but bls.gov blocks scripted requests, so those 14 links are left for the R43.1 hand-run link check.
