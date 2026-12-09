# 07: Portal accessibility, error copy and clean run

**What to build:** Run the counselor and admin parts of the axe sweep and the keyboard-only paths (D57), the error-copy check and the role guards for both portals, after the row slices have landed their fixes. Add the rotate dialog to the axe sweep and to the counselor keyboard path where they are missing, and fix every failure on these pages. Then do the phase's clean run: with a reset dev backend, every counselor and admin spec and `pnpm test` pass. This slice does not move the N3.1 or N3.2 tags; phase 02 does (D57).

**Blocked by:** 01, 02, 03, 04, 05, 06

**Covers:** R9 [axe, keyboard, error copy and guards for the counselor portal], R10.1–R10.7 [axe, keyboard, error copy and guards for the admin portal]

**Status:** `⬜` ready

- [ ] The axe sweep reports zero serious or critical violations on every counselor and admin page, the add-counselor dialog and the rotate dialog.
- [ ] The counselor keyboard-only path signs in, opens a student's detail, and opens, cancels and confirms the rotate dialog, which traps focus and closes on Escape.
- [ ] The admin keyboard-only path opens the add-counselor dialog, which traps focus, closes on Escape and creates a counselor by keyboard.
- [ ] Counselor and admin pages never render the backend's raw text on read failures.
- [ ] A counselor sent to an admin page, or an admin sent to a counselor page, lands on their own role home.
- [ ] With a reset dev backend, `pnpm e2e` passes every counselor and admin spec, and `pnpm test` passes.
