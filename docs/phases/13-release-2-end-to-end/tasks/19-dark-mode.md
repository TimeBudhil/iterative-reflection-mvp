# 19: Dark mode

**What to build:** Every preset gets a dark variant of all 15 color slots in the global stylesheet, with no component changes (D48). The user menu gets a Light / Dark / System toggle, System by default and following the system setting live, stored only in the browser. The existing theme head script also applies the stored color mode before first paint. The token check covers every dark variant.

**Blocked by:** None (can start immediately)

**Covers:** R23.1, R23.2, R23.3, N3.8, N6.5 [dark variants]

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end`)

- [x] Token check: every preset's dark variant defines all 15 slots and fails when one is removed (R23.1)
- [x] Token check (N3.8): every dark variant's text/ground pairs pass 4.5:1
- [ ] R23.2's criterion holds by hand: the three-way control, System by default and following `prefers-color-scheme` live, stored only in `ir-color-mode`, never sent to the backend
- [ ] R23.3's criterion holds by hand: with Dark stored there's no light flash on reload, and when storage throws System is used with no error
- [ ] N3.8 [axe] holds by hand: Explore and My Journey in dark mode pass an axe scan
- [x] Vitest, typecheck and lint pass

_Unverified:_ the three by-hand items (R23.2 toggle, R23.3 no flash and storage-throws, N3.8 axe scan of Explore and My Journey in dark) need a local deployment and a browser, which can't run here (D114). The unit tests cover the mode logic and the head script, but not the real screens.
