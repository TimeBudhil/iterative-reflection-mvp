# Phase 03: Counselor and admin portals

_Written 2026-12-04 · closes R9, R10 · checks none · decisions D6, D7, D18, D22, D45, D49, D56, D57, D58 · blocked by: 01 · parallel with: 02 · status `⬜`_

## Problem Statement

The counselor portal (R9) and the admin portal (R10.1–R10.7) are built and tagged `🔵`, but nobody has run their acceptance checks and seen them pass. A counselor can't be sure the join code, the linked-students table and the student detail show what the backend says, and an admin can't be sure the pilot metrics, counselor management and the counselor views audit are right. Release 2 changes the student side of the app, and D49 says nothing in release 2 starts until these pages are verified.

## Solution

Run every R9 and R10.1–R10.7 acceptance criterion against the dev backend with the demo accounts, through the existing Playwright specs, plus the axe sweep and keyboard-only paths for the counselor and admin pages. Where a check is missing, write it; where a check fails, fix the code to match the row (D58). Each row moves to `✅` when its check passes. R10.8 is release 2 and stays `⬜` (D56), so R10 ends at `🟡` while R9 ends at `✅`.

## User Stories

1. As a counselor, I want my join code shown on `/counselor/students`, so that I can give it to students (R9.1).
2. As a counselor, I want a Copy button that puts the join code on the clipboard and confirms with a toast, so that I don't retype it (R9.1).
3. As a counselor, I want Rotate to ask for confirmation with "The old code stops working. Linked students stay linked.", so that I don't rotate by accident (R9.2).
4. As a counselor, I want Cancel in the rotate dialog to keep the old code, so that backing out is safe (R9.2).
5. As a counselor, I want a confirmed rotate to show the new code at once and keep my linked students, so that I can share the new code straight away (R9.2).
6. As a counselor, I want the linked-students table to show name, seen, reflected, abandoned, YES/MAYBE/NO, intake ✓ and last active as relative time, so that I can see each student's progress at a glance (R9.3).
7. As a counselor, I want the rows in the order the API returns them (last active first), so that the most active students are on top (R9.3).
8. As a counselor with more than 20 linked students, I want page controls that move 20 rows at a time, so that I can reach every student (R9.3).
9. As a counselor with no linked students, I want "No students yet. Share your join code above.", so that I know what to do next (R9.4).
10. As a counselor, I want a student row to open `/counselor/students/[id]` with their top 5 interests (tag and category), reflections (career, verdict, score per dimension, open answers, date), abandoned careers (career, last page reached, count) and intake answers, so that I can prepare a conversation (R9.5).
11. As a counselor, I want the detail page to have no inputs that change student data, so that viewing can't alter a student's record (R9.5).
12. As a counselor viewing a student with no activity, I want each section to show an empty state, not a blank or an error, so that I can tell "nothing yet" from "broken" (R9.5).
13. As a counselor opening a student who hasn't shared with me, I want "This student hasn't shared their progress with you.", so that a 403 is explained (R9.5, D7).
14. As a counselor, I want a server error on my pages to show the retry panel with the request id, so that I can report it (R9.3, R9.5).
15. As a counselor, I want `/counselor/settings` to have the same Profile and Password cards students have, so that I can change my name and password (R9.6).
16. As an admin, I want `/admin/metrics` to show tiles for total students, % with ≥3 reflections and % intake completed, and a YES/MAYBE/NO bar chart, all from the pilot-metrics endpoint, so that I can track the pilot (R10.1).
17. As an admin, I want a note saying demo accounts are excluded, so that I read the numbers correctly (R10.1).
18. As an admin, I want From/To date inputs that send `from`/`to` and live in the URL query, so that a filtered view survives a reload and can be shared (R10.2).
19. As an admin, I want clearing the dates to return to all-time numbers, so that the filter is easy to undo (R10.2).
20. As an admin, I want `/admin/counselors` to list name, email, join code, an Active/Inactive badge and linked-student count, paginated, so that I can see every counselor (R10.3).
21. As an admin, I want an Add counselor dialog with email, display name and a temporary password of at least 12 characters, so that I can onboard a counselor (R10.4).
22. As an admin, after a successful create, I want the new row to appear and the notice "Share this temporary password with the counselor. They must change it on first sign-in.", so that I know what to tell them (R10.4).
23. As an admin, I want a 400 or 409 from create (bad field, duplicate email) shown under the field it concerns, so that I can correct it (R10.4).
24. As a new counselor, I want my first sign-in with the temporary password to force a password change, so that only I know my password (R10.4).
25. As an admin, I want a row action that deactivates or reactivates a counselor after a confirm dialog, with the badge updating, so that I can manage access (R10.5).
26. As an admin, I want the deactivate confirm to warn that the counselor is signed out immediately, so that I'm not surprised (R10.5).
27. As an admin, I want `/admin/audit`'s Counselor views tab to list counselor name (falling back to `#id`), student `#id`, an Allowed/Denied badge and the local timestamp, newest first and paginated, so that I can see who read which student (R10.6, D45).
28. As an admin, I want a student-id filter that sends `?studentId=`, rejects bad input and shows an empty state when there are no entries, so that I can audit one student (R10.6).
29. As an admin, I want `/admin/settings` to have the Profile and Password cards, so that I can manage my own account (R10.7).
30. As a counselor or admin using only the keyboard, I want to reach and use every control on my portal, with dialogs trapping focus and closing on Escape, so that I don't need a mouse (D57).
31. As a counselor or admin using assistive tech, I want every portal page and the add-counselor and rotate dialogs to pass the axe scan, so that the pages are usable (D57).
32. As a counselor or admin, I want any backend status my pages can get to show written copy, never the backend's raw text, so that errors are readable (R9, R10, D7, D22).
33. As a counselor or admin, I want the role guard to keep me on my own portal, so that I never land on another role's page (D6).

## Implementation Decisions

- **Verification, not new building (D49):** the pages, models and specs already exist. Each task runs the checks for a slice of rows, writes the missing ones and fixes failing code. No new pages, routes or endpoints.
- **Gaps (D58):** a failing check is fixed in code so the page matches the R row. A row is changed through `amend` only when the dev backend's real behaviour makes the criterion impossible, and that amend is recorded before the row is marked.
- **Scope of R10 (D56):** R10.1–R10.7 are verified here. R10.8 (the unlock-rate tile) is release 2 and stays `⬜`, so R10 rolls up to `🟡` at the end of this phase, which is the expected end state, not a gap.
- **Accessibility (D57):** the counselor and admin parts of the axe sweep and of the keyboard-only paths run in this phase and their failures are fixed here. Only phase 02 moves the N3.1 and N3.2 tags.
- **Guards and error copy (D6, D7, D22):** the portal layouts keep their client-side role guards. A 403 on student detail is the "hasn't shared" copy; any other unexpected 403 re-runs the guards. Server errors show the retry panel.
- **Audit badge (D45):** the Denied badge stays a solid `destructive` fill with `destructive-foreground` text; the axe sweep confirms it.
- **Shared settings cards (R9.6, R10.7):** counselor and admin Settings reuse the student Profile and Password cards. Phase 02 verifies the cards' behaviour (R8.2–R8.3); this phase checks they render and work on the two portal routes.
- **Status updates:** a row moves to `✅` through update-status only after its check passed on a clean dev backend run (D18).

## Testing Decisions

- **Seam:** the browser, through Playwright against the dev backend (`./mvnw spring-boot:run`) and `next dev` on port 5173, signed in as the demo counselor and admin. A good test drives the page the way a counselor or admin would and asserts what they see (text, badges, toasts, URL query, dialog copy), not internal state. The pure models behind the pages (pagination, metrics, counselor, audit and student-detail models) keep their Vitest tests as the lower seam for formatting and mapping rules. This seam misses production-only behaviour (nginx, Secure cookies), which phase 04's smoke test covers.
- **Fixtures:** the dev backend's demo accounts (password `demo`): the demo counselor with 2 linked students and the demo admin; students seeded through the API with unique `e2e+<timestamp>@…` emails; counselors created per run with unique emails; `pnpm e2e:reset` before a clean run (D18). Error cases use route interception for 403 and 5xx.
- **Checks:**
  - R9.1: Copy writes the code to the clipboard and toasts "Join code copied".
  - R9.2: Rotate opens the confirm with the exact copy; Cancel keeps the code; confirm swaps it and linked students stay.
  - R9.3: the table has the seven columns, API order, relative last-active times and 20-per-page controls.
  - R9.4: zero students shows "No students yet. Share your join code above."
  - R9.5: the detail shows all four read-only sections, has no inputs that change data, shows empty states for a student with no activity, shows the 403 copy, and a 5xx shows the retry panel.
  - R9.6: `/counselor/settings` shows the Profile and Password cards and a profile change saves.
  - R10.1: the three tiles, the verdict chart and the demo-exclusion note render from pilot metrics.
  - R10.2: From/To send `from`/`to`, appear in the URL, survive a reload, and clearing returns to all-time.
  - R10.3: the counselor table shows the five columns and pages 20 at a time.
  - R10.4: create shows the share notice and the new row; a duplicate email and a short password show per field; the new counselor's first sign-in forces a password change.
  - R10.5: deactivate shows the signed-out warning, the badge flips, and reactivate flips it back.
  - R10.6: rows show name (or `#id`), student `#id`, badge and local time, newest first; the filter sends `studentId`; no entries shows the empty state; bad input is rejected.
  - R10.7: `/admin/settings` shows the Profile and Password cards.
  - D57: the axe sweep reports zero serious or critical violations on every counselor and admin page, the add-counselor dialog and the rotate dialog; the counselor and admin keyboard-only paths pass.
  - R9, R10 error copy: counselor and admin pages never render raw backend text on read failures.
- **Acceptance for the phase:** with a reset dev backend, `pnpm e2e` passes every counselor and admin spec, the counselor and admin axe and keyboard checks, and `pnpm test` passes; R9 and R10.1–R10.7 are `✅`, R10.8 is `⬜`.
- **Prior art:** the counselor-students, counselor-student-detail, admin-metrics, admin-counselors, admin-audit, settings, forced-password-change, error-copy, a11y and per-role e2e specs; the Vitest model tests for pagination, metrics, counselor, audit and student detail.

## Out of Scope

- R10.8 (unlock-rate tile): release 2 (D56).
- The admin activity tab and theme card on `/admin/audit` and `/admin/settings` (R13): phase 04.
- Moving the N3.1, N3.2, N5.2 and N6.2 tags: phase 02 lists N3.1, N3.2 and N5.2; phase 04 checks N6.2 (D57).
- Cross-browser runs and the HTTPS rehearsal: phase 04's smoke test (R12.5).
- Counselor export (R20), admin students and deletion (R21), the consent screen and who-viewed card (R19), and dark mode (R23): release 2.
- The student side of the counselor link (R8.4–R8.6): phase 02.

## Further Notes

- The backend is unfrozen for release 2 (D46), but the release 2 changes must not land before this phase ends (D49). Run against the backend's main as it stands; if an endpoint the portals use changes shape, stop and raise it rather than chase it.
- The demo counselor's join code changes every time the rotate check runs; specs that need the code read it from the page.
