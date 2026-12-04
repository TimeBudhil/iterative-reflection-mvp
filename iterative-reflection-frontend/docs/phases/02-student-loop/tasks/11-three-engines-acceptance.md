# 11: Three engines and phase acceptance

**What to build:** Run the student-loop specs on Chromium, Firefox and WebKit against the dev backend (D55), with the axe, keyboard and layout checks staying on Chromium; fix any engine-specific failure test-first. Then do the phase's acceptance run: one full run against a freshly reset dev backend, restarting the backend between full runs to clear the sign-in throttle (D18).

**Blocked by:** 01, 02, 03, 04, 05, 06, 07, 08, 09, 10

**Covers:** N4.1 [student loop]

**Status:** `🟡` in progress (branch `phase/frontend-02-student-loop-t11`)

- [ ] N4.1's criterion holds: every student-loop spec (feed, experience, abandon, reflect, edit, My Journey, intake, Settings, counselor links) passes on Firefox
- [ ] N4.1's criterion holds: every student-loop spec passes on WebKit
- [ ] The axe, keyboard and width checks still run on Chromium only
- [ ] In one run against a freshly reset dev backend, every R3–R8 check, the axe, keyboard and width checks and the per-role student path pass
