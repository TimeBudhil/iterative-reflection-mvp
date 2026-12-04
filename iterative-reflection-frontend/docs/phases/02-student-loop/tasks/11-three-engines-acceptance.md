# 11: Three engines and phase acceptance

**What to build:** Run the student-loop specs on Chromium, Firefox and WebKit against the dev backend (D55), with the axe, keyboard and layout checks staying on Chromium; fix any engine-specific failure test-first. Then do the phase's acceptance run: one full run against a freshly reset dev backend, restarting the backend between full runs to clear the sign-in throttle (D18).

**Blocked by:** 01, 02, 03, 04, 05, 06, 07, 08, 09, 10

**Covers:** N4.1 [student loop]

**Status:** `🔵` built, not verified (branch `phase/frontend-02-student-loop`)

- [ ] N4.1's criterion holds: every student-loop spec (feed, experience, abandon, reflect, edit, My Journey, intake, Settings, counselor links) passes on Firefox
- [x] N4.1's criterion holds: every student-loop spec passes on WebKit
- [x] The axe, keyboard and width checks still run on Chromium only
- [x] In one run against a freshly reset dev backend, every R3–R8 check, the axe, keyboard and width checks and the per-role student path pass

_Unverified:_ The Firefox item: Playwright's Firefox 159 build (firefox-1572) exits at launch on this machine with "Could not find profile folder" for any profile directory, even when run by hand outside Playwright, so no Firefox test could start (54 student-loop tests unrun). Re-run `pnpm exec playwright test --project=firefox` on a machine where Firefox launches.
