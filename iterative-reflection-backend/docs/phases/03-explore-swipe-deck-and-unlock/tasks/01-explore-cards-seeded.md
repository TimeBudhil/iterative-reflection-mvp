# 01: Seeded explore cards with catalog validation

**What to build:** Give every active career its own explore card in the `career` module's own tables (D39, D50): a hook plus ordered blocks limited to VIDEO_EMBED, IMAGE_URL and EXTERNAL_LINK. Extend the catalog's after-migrate validation with the card rules (hook of 1–2 sentences, counted the way summaries are; at most one VIDEO_EMBED or IMAGE_URL block; at most 2 EXTERNAL_LINK blocks; embed hosts on the R3.3 allowlist; one card per active career), so a bad card stops startup like any other catalog problem. Seed one card for each of the 27 careers in a V30_n migration (D55), with freshly written hooks and hand-checked links (D27). Expose the card through new `CareerCatalog` methods so `feed` can read it later.

**Blocked by:** None (can start immediately)

**Covers:** R12.1

**Status:** `🟡` in progress (branch `phase/backend-03-explore-swipe-deck-and-unlock-t01`)

- [x] The pure validator rejects a card whose hook has 0 or 3 sentences (R12.1's criterion holds: a breaking card fails validation)
- [x] The validator rejects a card with 2 media blocks (VIDEO_EMBED or IMAGE_URL), and one with 3 EXTERNAL_LINK blocks
- [x] The validator rejects a card whose embed host isn't on the R3.3 allowlist, and an active career with no card
- [x] The seed-content test passes over the real migrations: all 27 seeded careers have a card that passes every rule
- [x] The app starts on the dev profile with the new migrations, every phase 03 migration is numbered V30_n, and it sorts above every version on `main` (D55)
- [x] The modularity test passes, with card content read only through `CareerCatalog` (D50)
