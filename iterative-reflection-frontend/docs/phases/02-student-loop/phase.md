# Phase 02: Student loop

_Written 2026-12-04 · closes R3, R4, R5, R6, R7, R8 · checks N1, N3.1, N3.2, N3.3, N4, N5.1, N5.2 · decisions D1, D2, D4, D18, D27, D28, D31, D32, D33, D34, D36, D37, D38, D39, D49, D54, D55 · blocked by: 01 · status `⬜`_

## Problem Statement

Every page of the student loop (feed, experience, reflection form, My Journey, intake, student settings) is built, and the R3–R8 rows are tagged `🔵`, but nobody has run their acceptance checks end to end. The Playwright specs were written and not run, Lighthouse hasn't been measured on the current build, and keyboard and engine coverage is unproven. Release 2 (Explore, the locked feed, Insights) changes the feed and the student home, so building it on unverified pages would break their tests mid-build (D49).

## Solution

This is a verification phase (D49). It runs the existing checks for R3–R8 and the N rows it lists against the dev backend as it stands today, fixes every gap they find at the same seam, and fills any acceptance criterion no check covers yet. A row moves to `✅` only after its check passes in this phase. No new behaviour is added: the phase ends when a student goes from sign-up through 3 reflections and the intake to My Journey unaided, with every R3–R8 check, the axe and keyboard checks and Lighthouse passing.

## User Stories

1. As a student, I want the feed to show exactly one feed card with its title, summary, tag chips and "~N min", and nothing to browse, so that I focus on one career at a time (R3.1).
2. As a student, I want the card's button to read "Start" with no progress and "Continue (page n of m)" once I've viewed pages, computed from the card alone, so that I know where I left off (R3.2, D27, D28).
3. As a student, I want the Continue label to be current as soon as I come back from the experience, so that it's never stale (R3.2).
4. As a student, I want the same feed card after a refresh or after signing out and back in, until I reflect on it or abandon it, so that the feed feels stable (R3.3).
5. As a student who has seen every career, I want the exhausted state ("You've explored every career.") with a link to My Journey instead of an error (R3.4).
6. As a student with the intake due, I want the intake prompt on the feed offering "Fill it in" and "Not now", and I don't want it back on reload after either choice (R3.5).
7. As a student with fewer than 3 reflections, I want a progress bar and "n of 3 reflections" on the card, gone after the 3rd (R3.6, D38).
8. As a student with at least one reflection, I want "n career(s) explored" on the feed with no "of N" total, hidden at 0 (R3.6, D39).
9. As a student, I want the experience to show one page at a time with Previous/Next and "Page n of m", so that I read at my pace (R4.1).
10. As a student, I want every block type to render: text, sandboxed video and audio embeds, images with alt text, and external links opening in a new tab with `noopener noreferrer` (R4.1).
11. As a student, I want each page I view saved, and reopening the career to resume at the last viewed page (R4.2).
12. As a student, I want "Reflect on this career" only on the last page, so that I reflect after reading it all (R4.3).
13. As a student, I want "This isn't for me" from page 1 on, behind a confirm dialog; cancel keeps the career, confirm returns me to a new feed card (R4.4).
14. As a student opening a career I've already reflected on (from My Journey or a bookmark), I want review mode: every page, free navigation, no Abandon, and "Edit reflection" on every page (R4.5, D1, D36).
15. As a student opening a career that isn't my in-progress card, isn't reflected on, or is retired, I want "This career isn't available right now." with a link to the feed (R4.6).
16. As a student, I want a progress bar under the page header that fills by n/m on Next, Previous and in review mode, exposed as a `progressbar` with the page numbers (R4.7, D38).
17. As a student, I want one scrolling reflection form built from the active questions: each with its 1–10 scale and an optional collapsible textarea with a live counter (≤1000 chars), then the YES / MAYBE / NO verdict (R5.1).
18. As a student, I want Submit disabled until every scale and the verdict are set, and any per-field 400 error shown next to its question (R5.2).
19. As a student, I want a successful submit to refresh my account state and take me to the feed, where the intake prompt can appear (R5.3).
20. As a student editing a reflection, I want the form prefilled from my existing answers and verdict, saved with PUT, returning me to My Journey (R5.4, D2).
21. As a student who double-clicks Submit, I want exactly one request sent (R5.5).
22. As a student, I want a 409 for an unviewed last page to send me back to the experience, any other submit 409 to say "not open for reflection" with a link to the feed, and a concurrent-edit 409 to show "Someone saved this reflection at the same time. Reload and try again." and refetch (R5.6, D4).
23. As a student, I want the scale to fill segments 1 to n in `primary`, and the selected verdict marked by its verdict color plus an outline and check icon, so that the choice isn't shown by color alone (R5.7, D34, D37).
24. As a student, I want My Journey's Reflections tab to load only from my reflections list, all pages at `size=100` (R6.1).
25. As a student, I want a stat strip with careers reflected on, YES / MAYBE / NO counts and the average score per dimension, matching the list exactly (R6.2).
26. As a student, I want the list filtered to Saved (YES + MAYBE) by default, with YES, MAYBE, NO and All tabs, each row showing title, verdict badge and last-updated date, newest first (R6.3).
27. As a student, I want a row to open the career in review mode and to carry an "Edit reflection" action (R6.4).
28. As a student with 0 reflections, I want "Reflect on your first career to see your journey here." with a link to the feed (R6.5).
29. As a student, I want every verdict chip, badge and bar styled by one shared verdict mapping (YES `positive`, MAYBE a `highlight` tint over an opaque `surface`, NO `muted`, never red), and a proportional verdict bar with an accessible label; one verdict kind fills the bar, 0 reflections shows none (R6.6, D31, D32, D33, D37).
30. As a student, I want the intake built from the intake questions: TAGS as multi-select chips grouped by category, TEXT as textareas, with new DB questions showing up unchanged (R7.1).
31. As a student, I want the intake prefilled and saved with PUT when I've filled it in, empty and saved with POST when I haven't, and a toast taking me to the feed (new) or Settings (edit) (R7.2).
32. As a student with fewer than 3 reflections, I want the intake page to say "The intake opens after your 3rd reflection." instead of the form (R7.3).
33. As a student, I want Settings to be one page of anchored cards (Profile, Password, My counselors, Interests), each reachable by its anchor (R8.1).
34. As a student, I want to change my display name and see it in the user menu without a reload, with my email read-only (R8.2).
35. As a student, I want to change my password with current, new (≥12) and confirm fields; a mismatch is blocked before sending, a wrong current password shows on that field, and success toasts and keeps me signed in (R8.3).
36. As a student, I want each counselor link listed with the counselor's name, linked date and an "Inactive" badge when the counselor is inactive (R8.4).
37. As a student, I want to link a counselor by join code, with the link added on 201 and written copy for 404, 409 and 429 (R8.5).
38. As a student, I want revoking a link to ask "<name> will no longer see your reflections" first, then remove the row (R8.6).
39. As a student, I want the Interests card to show "Completed" or "Not filled in" with a button to the intake (R8.7).
40. As a student, I want `/signin` and `/student/feed` to score ≥90 on Lighthouse desktop performance on the production build (N1.1, D54).
41. As a student, I want moving between student pages to show the new page or its skeleton in under 500 ms (N1.2).
42. As a student using assistive technology, I want every student page free of serious or critical axe violations (N3.1).
43. As a keyboard-only student, I want to read, reflect with the 1–10 scale and verdict, submit, and use the abandon and revoke dialogs with Tab/Enter/Space/arrows, with visible focus trapped inside open dialogs (N3.2).
44. As a student using a screen reader, I want every input labelled and every field error tied to its input and announced (N3.3).
45. As a student on Firefox or Safari, I want the student loop to work the same as on Chrome (N4.1, D55).
46. As a student at 1024 px or 768 px wide, I want no horizontal page scroll and every action still reachable, with the sidebar behind the "Menu" button (N4.2).
47. As a new student, I want to reach a submitted reflection with only Start → Next × pages → Reflect → Submit, with no other writes on the way (N5.1).
48. As a student, I want every backend status a student page can get (400/401/403/404/409/429/5xx) to show written status copy, never raw JSON, a stack or the backend's `detail`, except per-field errors under their inputs (N5.2).

## Implementation Decisions

- **Verification first, no new behaviour:** the phase runs existing checks and fixes what fails; a requirement whose behaviour must change is an `amend`, not a fix here (D49).
- **Backend as it is today:** checks run against the dev backend before its release 2 work lands, so the feed has no locked state and the student home is still the feed (D49).
- **Fixing a gap:** a failing or missing check is fixed test-first at the seam below: the check is written or corrected to state the acceptance criterion, then the page or model is changed until it passes. A failing check is never loosened to pass.
- **Status honesty:** a row moves `🔵` → `✅` only when its check passed in a run during this phase; a row whose check can't be run stays `🔵` with a note.
- **Feed card:** the Start / Continue label comes from the card's `lastPage` and `lastViewedPage` alone, with n = `lastViewedPage` (D27, D28). The explored count is reflections and has no total (D39). Progress bars take a fraction (D38).
- **Review mode and edit prefill:** both come from the shared reflections-list query, since the experience has no "reflected" flag and there's no single-reflection GET (D1, D2). The review-mode page jumper marks the current page with an outline and `aria-current`, so "Edit reflection" stays the one primary button (D36).
- **Concurrent edit:** a 409 on PUT is the backend's optimistic lock and gets the "saved at the same time" copy (D4).
- **Verdict styling:** one verdict type and one mapping (D37); NO is `muted`, never red (D31); `highlight` is fill-only (D32); the MAYBE chip is a tint over an opaque `surface` (D33); the selected verdict carries an outline and check icon (D34).
- **Lighthouse:** measured by hand on the production standalone build, signed-in pages through a Playwright Chromium session that Lighthouse attaches to, scores recorded in HISTORY (D54).
- **Engines:** the student-loop specs run on Chromium, Firefox and WebKit against the dev backend; axe, keyboard and layout checks stay on Chromium (D55).
- **E2E data:** unique `e2e+<timestamp>` emails per run, `pnpm e2e:reset` for a clean dev DB, and a backend restart between full runs to clear the sign-in throttle (D18).

## Testing Decisions

- **Seam:** Playwright against the running app and the dev backend (`./mvnw spring-boot:run`) is the main seam: it checks what the student sees and which requests are sent, as each R row states them. Pure page logic (feed label, journey stats, reflection form validation, intake and settings models) is checked by Vitest at each model's exported functions. Playwright misses production-build behaviour, which the Lighthouse run covers; Vitest misses rendering and network, which Playwright covers.
- **Fixtures:** the dev backend's seeded careers and demo accounts (password `demo`), fresh students made per test through the seed-student helper (reflections, abandons, intake and counselor links as each test needs), and route interception to inject 4xx/5xx responses and poison `detail` text (D18).
- **Checks:**
  - R3.1–R3.6: the feed-card spec (one card, Start/Continue, stable after reload and re-sign-in, exhausted state, progress and explored count) and the intake spec's prompt-modal tests (R3.5).
  - R4.1–R4.7: the experience-viewer spec (paging, every block type, progress saved and resumed, Reflect on the last page only, unavailable state, review mode, progress bar), the abandon spec (R4.4) and the edit-reflection spec's bookmark test (R4.5).
  - R5.1–R5.7: the submit-reflection spec (form built from the questions, disabled Submit, keyboard scale, one request on double-click, landing on the feed), the edit-reflection spec (prefill, PUT, concurrent-edit 409) and the 409 and 400 paths (R5.2, R5.6); the reflection form unit tests cover validation.
  - R6.1–R6.6: the my-journey spec (only the reflections list is called, stats match the rows, filter tabs, row opens review mode, Edit action, empty state, verdict bar) and the journey model unit tests (stats and bar segments).
  - R7.1–R7.3: the intake spec (chips by category, POST then PUT via Settings, toast and destination, the not-yet-available panel, a 400 next to its question).
  - R8.1–R8.7: the settings spec (anchors, display name, password) and the student-counselor-links spec (list with Inactive, link by code with 201/404/409/429, revoke dialog, Interests card).
  - N1.1: a manual Lighthouse desktop run on `/signin` and `/student/feed` on the standalone build, both ≥90, scores recorded in HISTORY (D54).
  - N1.2: the navigation-perf spec, median under 500 ms across student pages.
  - N3.1: the axe spec's student sweep with zero serious or critical violations on every student page.
  - N3.2: the per-role spec's keyboard-only student path, including the 1–10 scale, the verdict and dialog focus trapping.
  - N3.3: the a11y-forms spec (labels, `aria-describedby`, announced errors) on the student forms.
  - N4.1: the student-loop specs pass on Chromium, Firefox and WebKit (D55).
  - N4.2: the axe spec's width sweep at 1280, 1024 and 768 px on student pages, and the sidebar-collapse test.
  - N5.1: the per-role student path asserts that the only writes before the intake are page views and reflections.
  - N5.2: the error-copy spec's poison-`detail` sweep on every student page and the intake and password failure tests.
- **Acceptance for the phase:** in one run against a freshly reset dev backend, the per-role student path signs up, reflects 3 times, handles the intake prompt and lands on My Journey with no extra writes; every R3–R8 check above passes; the axe, keyboard and width checks pass; and Lighthouse scores ≥90 on both pages.
- **Prior art:** the Playwright specs under `e2e/` and their seed-student and helpers support files, the Vitest model tests under `src/lib/`, and the Lighthouse method recorded in HISTORY ("Performance, third-party and error copy").

## Out of Scope

- R3.7 (locked feed before the unlock), Explore (R14), Insights (R15), Comparison (R16) and every other release 2 row: their own phases, after 02 and 03 are verified (D49).
- R2.1's student home moving to `/student/explore`: waits for Explore (R14); this phase keeps the feed as the student home.
- R9 and R10 (counselor and admin portals): phase 03.
- N3.4, N3.5, N6.2 per role, N6.3 CI, the rehearsal and the smoke test over HTTPS: phase 04.
- S1–S5: not planned.

## Further Notes

- The keyboard and layout checks ran on Chromium only when they were built (HISTORY, ticket 24); D55 keeps them there.
- Full suites can trip the backend's 15-minute sign-in lockout; restart the backend between full runs.
