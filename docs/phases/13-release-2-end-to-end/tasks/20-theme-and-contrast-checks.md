# 20: Theme and contrast checks

**What to build:** Re-check the update 2 theme work after dark mode lands: the four presets and the theme card (R13.1–R13.9), light-mode contrast on every preset, the theme card's accessibility and the theme flow. The developer signs off the N5.3 brand look-alike check drafted in HISTORY.

**Blocked by:** 19

**Covers:** R13.1, R13.2, R13.3, R13.4, R13.5, R13.6, R13.7, R13.8, R13.9, N3.4, N3.5, N5.3, N6.5, N6.6

**Status:** `✅` verified

- [ ] Token check (N3.4, N6.5): every preset's light text/ground pairs pass 4.5:1, and source has no raw colors or palette classes
- [ ] N3.4 [axe] holds by hand: sign-in, the feed and admin Settings pass axe under each preset
- [ ] N3.5 holds by hand: the theme radios work by arrow keys and Space, names are the preset names, toasts are announced and focus stays on Save
- [ ] N6.6 holds: the existing theme e2e passes (select harbor, save, seen signed out, reset to grove), and R13.1–R13.9 still hold by hand
- [ ] N5.3: the developer's sign-off on the brand check is recorded in HISTORY
