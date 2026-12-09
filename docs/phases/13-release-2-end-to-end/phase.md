# Phase 13: Release 2 end to end

_Written 2026-12-09 · closes R3.7, R9, R10, R13.1–R13.9, R14, R15, R16, R17, R18, R19, R20, R21, R22, R23, R25.14, R37, R38, R39, R40, R41, R43 · checks N3.4, N3.5, N3.6, N3.7, N3.8, N4.3, N5.3, N5.4, N6.5, N6.6, N6.7, N7.4, N8.8, N8.9, N9.5 · decisions D46, D47, D48, D50, D51, D52, D53, D56, D57, D58, D84, D85, D86, D90, D93, D94, D95, D99, D100, D102, D103, D104, D105, D106, D112, D114, D115, D116, D117, D118, D120, D121, D122 · blocked by: none · status `✅`_

_Moved 2026-12-09: tasks 06, 16, 17, 18, 23 and 25 (R10.1–R10.7, R21.2–R21.4, R41.2–R41.5, R43.4, R43.5, N6.7, N8.8, N9.5) went to [phase 15: Refinement](../15-refinement/tasks/) after the by-hand e2e run. See HISTORY._

## Problem Statement

The backend has release 2's Explore deck and unlock (R36), but the frontend has no Explore page, and none of the other release 2 features exist on either side. A student can't see their own insights, compare careers, read guides, see who viewed their data or download it. A counselor can't export a linked student's data. The admin can't list or delete students. There are no privacy or contact pages, and no dark mode. The counselor and admin portals (R9, R10.1–R10.7) and the theme checks (R13) are built but were never verified. Nothing here works end to end yet.

## Solution

One phase builds every release 2 feature on both sides and wires it up. Each feature gets its backend endpoint (R25.14, R37–R41) and its screen (R3.7, R14–R23), and the counselor and admin portals are verified along the way (R9, R10, R13.1–R13.9). The content quality pass comes last (R43): it grows the catalog to ≥40 careers, enriches the experiences and explore cards, adds the guides, and checks every link. The backend is covered by HTTP integration tests and pure frontend logic by Vitest. The developer checks the screens by hand, end to end on a local deployment (D114).

## User Stories

Explore and the unlock

1. As a new student, I want sign-up and sign-in to land me on Explore, so I can start swiping with no extra click (R14.1, N5.4, D47).
2. As a student, I want Explore to stay my home after the unlock, and the feed to become my home only once the explore deck is exhausted (R14.1).
3. As a student, I want "Explore" to be the first sidebar item (R14.1).
4. As a student, I want one explore card at a time, showing the title, hook, tags, "~N min", at most one sandboxed video or image and up to 2 links that open in a new tab, and never a list of careers (R14.2, N2.4).
5. As a student, I want to swipe by dragging, with the "Interested" / "Not for me" buttons or with → / ←, so I don't need gestures (R14.3, D53, N3.6).
6. As a student, I want one action to send exactly one swipe, with the buttons disabled while it's pending (R14.3).
7. As a touch user, I want a horizontal drag past the threshold to swipe while a vertical drag scrolls the page (N4.3, D118).
8. As a student who prefers reduced motion, I want the card to change with no slide or fling animation (N3.6).
9. As a student, I want to undo my last swipe and get that card back, with Undo hidden after an undo until my next swipe (R14.4).
10. As a student before the unlock, I want to always see "n of 10 swipes to unlock reflection" with a progress bar, visible without scrolling at 1280 px (R14.5, N5.4).
11. As a student, I want my 10th swipe to show a one-time "Reflection unlocked" notice with a link to the feed (R14.5).
12. As a student with no cards left, I want "You've seen every explore card." with a link to the feed, not an error (R14.6).
13. As a locked student who opens the feed, I want "n of 10 swipes to unlock reflection" with a progress bar and a link to Explore, and no card (R3.7).

Insights, comparison and history

14. As a student, I want My Journey to have Reflections and Insights tabs, with the tab kept in the URL and Reflections unchanged as the default (R15.1).
15. As a student, I want Insights to load only when I open the tab (R15.1).
16. As a student, I want to see my top 5 interests as chips grouped by category, my abandoned careers with the last page I reached, and my per-dimension average by month as a small chart with a table equivalent (R15.2, N3.7, D51).
17. As a student, I never want to see a raw affinity number (R15.2, D51).
18. As a student with 0 reflections, I want Insights to show the R6.5 empty state (R15.2).
19. As a student, I want to tick 2 or 3 reflection rows and press "Compare", which is disabled otherwise and won't let me tick a 4th (R16.1, D52).
20. As a student, I want one comparison column per career, with the title, verdict badge, summary, tags and duration, a row per dimension with the highest score marked by text and a non-color marker, and the open answers (R16.2).
21. As a student, I want a grouped bar chart per dimension, with a legend and a table equivalent, drawn in plain CSS/SVG (R16.3, N3.7, N2.6).
22. As a student with a bad selection (wrong count, or a career not reflected on), I want "These careers can't be compared." with a link back to My Journey (R16.4).
23. As a student who has explored every career, I want the exhausted screen to show my total reflections, the verdict bar and my top 3 YES careers, with a Compare link that's hidden when I have fewer than 2 YES (R17.1).
24. As a student in review mode, I want a "See earlier versions" drawer listing earlier versions newest first, each with its date, verdict and scores, read-only, with the button hidden when there's only one version (R17.2).

Guides

25. As a student, before or after the unlock, I want a "Guides" sidebar item listing each guide's title and summary (R18.1, R39.2).
26. As a student, I want a guide's pages rendered with the experience block renderer, with Previous/Next and "Page n of m" (R18.2).
27. As a student following a bad guide link, I want the 404 page (R18.2, R39.2).

Privacy, consent and exports

28. As a student, I want a "Who viewed my data" card in Settings listing each counselor view with the counselor's name, an Allowed/Denied badge and the local time, paginated, or "No counselor has viewed your data yet." (R19.1, R40.1).
29. As a student entering a join code in Settings, I want to see "<name> will see:" and what they'll see before anything links, with only "Link" sending the request (R19.2, R40.2).
30. As a student signing up with a code, I want the same consent text under the code field before I submit (R19.2).
31. As a student entering an unknown or rate-limited code, I want the R8.5 copy, and the preview to count toward the link rate limit (R19.2, R40.2).
32. As a student, I want "Download my data" to save my export as `iterative-reflection-export-<date>.json` (R19.3, R40.3, D116).
33. As a student, I want my export to hold my profile (no password hash), my counselor links, every reflection with its history, my intake, swipes, abandons and page progress, and nothing about anyone else (R40.3, N8.9).
34. As a linked counselor, I want "Download data" on a student's detail page to save their export without swipes, with a 403 showing the R9.5 copy (R20.1, R40.4, D99, D100).
35. As a student, I want every counselor export of my data audit-logged, including denied attempts (R40.4).
36. As a student, I want my export to come back in under 2 s, even with 30 reflections and 27 swipes (N7.4).

Admin students and deletion

37. As the admin, I want a "Students" sidebar item showing a paginated table of name, email, signup date and status ("Active" or "Pending deletion: n days left"), with a debounced search kept in the URL (R21.1, R41.1, D93).
38. As the admin, I want to deactivate a student for deletion after a confirm dialog, and see the status update without a reload (R21.2, R41.2, D94).
39. As a deactivated student, I want my sessions ended and sign-in to give the generic 401 (R41.2).
40. As a counselor, I want a deactivated student to drop out of my list, with their detail returning 403, and pilot metrics to stop counting them (R41.2).
41. As the admin, I want to restore a pending student, with every row intact, after a confirm dialog; and if they've already been purged, see "This student has already been deleted." and a refetch (R21.3, R41.3).
42. As the operator, I want the purge to hard-delete every row of a student past `purgeAt` except their counselor-view audit rows, which show the deleted-student placeholder (R41.4, D94).
43. As the operator, I want each student's purge to happen in one transaction, a repeat run to purge nothing extra, and a run that fails part-way to be finished by the next run (N9.5, D122).
44. As the admin, I want the activity tab to show "Deactivated student #id", "Restored student #id" and "Deleted student #id (automatic)", written with the student id only (R21.4, R41.5, D86).
45. As a non-admin, I want every admin student endpoint to return 403 (R41.1).

Signup, privacy and contact pages

46. As a new student, I want one checkbox reading "I agree to the Terms and Privacy Policy" with both links, and signup to send `acceptedPrivacyVersion` (R22.3, R25.14, D50, D95).
47. As the backend, I want a signup without `acceptedPrivacyVersion` to return 400, and the version and a UTC timestamp to be stored next to the terms version; existing users aren't asked again (R25.14, X37).
48. As anyone, I want a `/privacy` page that shows its version and is marked "Draft — not legal text" until O4 is settled (R22.1, D50).
49. As anyone, I want a `/contact` page with the contact email as a `mailto:` link, saying that account deletion and password help go through it, and no form (R22.2, D93).
50. As anyone, I want footer links to Terms, Privacy and Contact on `/signin`, `/terms`, `/privacy`, `/contact` and every portal (R22.4).

Dark mode and theme checks

51. As any user, I want every preset to have a dark variant with all 15 color slots, and the token check to fail if one is missing (R23.1, N6.5, D48).
52. As any user, I want a Light / Dark / System toggle in the user menu, System by default and following `prefers-color-scheme` live, stored only in `ir-color-mode` (R23.2, D48).
53. As any user, I want my stored color mode applied before first paint, falling back to System with no error if `localStorage` throws (R23.3).
54. As any user, I want every text/ground pair of every preset to pass 4.5:1 in light and dark (N3.4, N3.8).
55. As the admin, I want the theme card keyboard operable and announced, and the theme flow (select `harbor`, save, see it signed out, reset to `grove`) to work (N3.5, N6.6, R13.1–R13.9).
56. As the developer, I want the N5.3 brand check signed off (N5.3).

Counselor and admin portals, verified

57. As a counselor, I want the join-code card with Copy and Rotate, the linked-students table, its empty state, the read-only student detail and Settings to meet their R rows (R9.1–R9.6, D56–D58).
58. As the admin, I want pilot metrics with the date filter, the counselor list, create, deactivate/reactivate, the audit log and Settings to meet their R rows (R10.1–R10.7, D56–D58).
59. As the admin, I want a "% unlocked Explore" tile on `/admin/metrics` under the same date filter (R10.8, R33.7, D112).

Backend endpoints

60. As a student, I want `GET /api/students/me/insights` to return only my data: the top 5 tags with affinity > 0 (tag and category, no scores), every abandon row with its title, `lastViewedPage` and count, and per-dimension averages by UTC month of `updatedAt` (R37.1, D103, D104).
61. As a fresh student, I want insights to return three empty lists (R37.1).
62. As a student, I want `GET /api/students/me/compare?careerIds=` to return 2–3 of my reflected careers in request order, with 400 for a bad count or a non-numeric id (checked first) and 409 for one I haven't reflected on (R38.1, D105).
63. As a student, I want `GET /api/guides` and `GET /api/guides/{slug}` to work without the unlock, store nothing on read, and return 404 for an unknown slug (R39.2, D106).
64. As the project owner, I want ≥3 seeded guides (LinkedIn basics, talking to a professional, informational interviews), validated like career content, with no write routes (R39.1, D106).
65. As a student, I want `GET /api/students/me/access-log` to return my audit rows, newest first and paginated (R40.1, D121).
66. As a student, I want `GET /api/counselors/preview?code=` to return the counselor's name for a valid active code, and 404 for an unknown or deactivated one (R40.2).
67. As the privacy reviewer, I want only the R25–R33, R35–R41 fields stored, the release 2 additions limited to swipes and `acceptedPrivacyVersion`, and the birthdate never persisted (N8.8).

Content quality pass

68. As the project owner, I want a link check over every career, explore card and guide to report zero dead or non-allowlisted links, with the 27 bls.gov links opened and corrected (R43.1, D85, D120).
69. As a student, I want ≥40 active careers, with ≥3 in each of the 9 clusters and an explore card for each (R43.2).
70. As a student, I want every experience to have ≥4 pages and ≥2 media embeds, including a day in the job and the path into it (R43.3).
71. As a student, I want every hook to say what the person does all day, in ≤2 sentences and ≤40 words, signed off by the project owner against a checklist (R43.4).
72. As an existing student, I want my reflections, swipes and page progress to survive the new content, which arrives only through new migrations (R43.5, D115).

## Implementation Decisions

- **Order inside the phase:** the backend endpoints for a feature land before or with its screen, so each feature is usable end to end when it's built. The R43 content pass comes last, after the explore cards and guides exist (D102).
- **Backend scope:** release 2 can add new endpoints and modules freely (D46, D90). New routes are opened explicitly in the security config: insights, compare, guides, access log, preview and the student export are STUDENT; the counselor export is COUNSELOR; `/api/admin/students/**` is ADMIN. Everything else stays deny by default (D84). The student id always comes from the session.
- **`insight` module:** a new module with no tables. It reads only the public APIs of feed (affinity, abandons), reflection (current versions with question keys) and career (titles, tags), adding a public call to the owning module where one is missing (D103). Its response shape follows D104 (insights) and D105 (compare).
- **`guide` module:** owns guide, page and block tables with a display order, seeded only by migration. Career exposes its content-block rules as public API, and guide's after-migrate check applies them plus slug, title, summary and page rules. Guide pages use the experience's block shape (D106).
- **`privacy` module:** a new module with no tables for the student export, the counselor export and the access log. It reads identity, counselor (links and audit rows), reflection (with history), intake and feed (swipes, abandons, page progress) through their public APIs (D121). The counselor export leaves out swipes (D100), and every attempt writes an audit row through counselor, including a 403 (D99).
- **Consent preview:** lives with linking in counselor. An unknown or deactivated code counts toward the existing link rate limit (R40.2).
- **Privacy version at signup:** identity stores `acceptedPrivacyVersion` and a UTC timestamp next to the terms version and returns 400 without it. Existing users aren't asked again (D95).
- **Deletion:** identity holds the student's status (`ACTIVE` / `PENDING_DELETION`) and `purgeAt` (now + 30 days). Deactivation ends their sessions and makes sign-in return the generic 401. Counselor lists, counselor detail and pilot metrics treat a pending student as gone (D94). The `admin` module owns the student list, deactivate, restore and the purge. For each student, in one transaction, the purge calls a delete-student-data operation on each owning module's public API, has counselor swap the student for the deleted-student placeholder in their audit rows, and then deletes the user (D122). In this phase the purge can be called but nothing schedules it (D117). Admin activity rows carry only the student id and are best-effort (D86).
- **Migrations:** feature tables and seeds are numbered V40_n, and the R43 content V41_n. Both must sort above every version on `main` before the branch merges (D115).
- **Frontend client:** after the backend endpoints land, `pnpm gen:api` regenerates the committed schema. Every new call goes through the typed client and TanStack Query, with the existing loading, error and status copy.
- **Explore page:** the student home (D47). The page reads `exploreUnlocked` and `swipeCount` from `/api/me` and the card from `GET /api/explore/next` (D112). Root and sign-in redirect a student to `/student/explore`, or to `/student/feed` when the deck reports `exhausted`. The drag uses hand-written Pointer Events with `touch-action: pan-y`, and a horizontal drag past 25% of the card's width swipes (D118). Buttons and arrow keys do the same (D53). With reduced motion there's no animation.
- **Locked feed:** `GET /api/feed/next` always carries `locked` (D112). When it's true, the feed shows the unlock progress instead of a card (R3.7).
- **My Journey tabs and comparison:** the tab is a `?tab=` query value. Insights never shows affinity numbers (D51). Comparison is reached only from My Journey's checkboxes, for 2–3 careers (D52). Both charts are plain CSS/SVG with a table equivalent, and the pure logic (monthly grouping for display, highest-score marking) is model code tested in Vitest.
- **Exports in the browser:** both downloads are fetched through the typed client and saved from a blob as `iterative-reflection-export-<date>.json`. A 403 shows the page's copy (D116).
- **Static pages:** `/privacy` and `/contact` are static, and their version and email come from build-time public config, next to the terms version. The privacy text is a draft placeholder until O4 is settled (D50).
- **Dark mode:** each preset gets a `.dark` variant of all 15 color slots in the global stylesheet, with no component changes, and the token check covers the dark variants. The color mode is stored only in `ir-color-mode`, and the existing theme head script applies it before first paint (D48).
- **Portal verification:** R9 and R10.1–R10.7 are verified against their rows; old phase 03's decisions D56–D58 apply here. A gap is fixed in code unless the backend makes the criterion impossible (D58).
- **Content pass:** new and changed careers, explore cards and guides arrive only through V41_n migrations (R43.5). The link check is a JUnit test tagged so CI skips it, and it's run by hand over the migrated content with the embed allowlist (D120). The R43.4 hook checklist is signed off by the project owner. Taxonomy changes follow D70's 9 clusters.

## Testing Decisions

- **Seam:** backend: the HTTP API through the existing `HttpIntegrationTest` base (full context on H2 with Flyway, real sessions, assertions only on status and body), plus a unit test with a fixed `Clock` for pure month bucketing. Frontend: Vitest for pure model code and the token check. The screens are checked by hand by the developer, end to end on a local deployment, and no new Playwright specs are written (D114). Existing Playwright specs that release 2 changes (for example, the student home moving to Explore) are updated so the suite stays green.
- **Fixtures:** test students made through signup or the base helpers. Reflections come from the reflection test support (view all pages, submit, edit), with the `Clock` moved to place `updatedAt` in chosen months. Abandons and swipes come from the feed test support, intake from the intake test support, and links and audit rows from the counselor dashboard test support. Guides and content come from the real V40/V41 seeds. For the manual run: the dev demo accounts and a fresh signup per run.
- **Checks:**
  - R25.14: a signup without `acceptedPrivacyVersion` → 400; with it, the version and timestamp are stored; existing users can still sign in.
  - R37.1: top interests (≤5, affinity > 0, ties by tag id, no scores), abandons, and monthly trends where an edit moves a reflection to its month; another student's data never appears; a fresh student gets three empty lists; counselor → 403, anonymous → 401.
  - R38.1: 2 and 3 careers in request order, comma and repeated forms both work, retired-but-reflected careers are included; 1, 4, `1,1`, missing and non-numeric → 400 (before 409); unreflected or another student's → 409.
  - R39.1: ≥3 seeded guides with the named topics; the validator rejects each bad rule; a restart doesn't duplicate rows; the route inventory shows no write routes under `/api/guides`.
  - R39.2: the list is in display order; a guide's pages have typed blocks; an unknown slug → 404; a locked student can read guides; nothing is written on read.
  - R40.1: a student's audit rows, newest first, paginated; another student's rows are absent.
  - R40.2: valid active code → name; unknown or deactivated code → 404 and counts toward the rate limit (→ 429).
  - R40.3, N8.9: two seeded students' exports each hold every listed section and none of the other's id, email, reflections or swipes; no password hash; `Content-Disposition: attachment`.
  - R40.4: a linked active counselor gets the export without swipes and an audit row; an unlinked counselor → 403 with an audit row; the admin → 403.
  - N7.4: the export for 30 reflections with history and 27 swipes returns in < 2 s (perf check).
  - R41.1: the list with `q` matching name or email case-insensitively, paginated; non-admin → 403.
  - R41.2: deactivate sets `PENDING_DELETION` and `purgeAt`; the student's session is dead and sign-in → 401; they drop out of the counselor list, counselor detail → 403, and pilot metrics drop them.
  - R41.3: restore before `purgeAt` brings every row back; after the purge → 404.
  - R41.4, N9.5: past `purgeAt`, every owned row is gone and the audit rows show the placeholder; a second run purges nothing extra; a forced failure mid-student leaves that student whole, and the next run purges them.
  - R41.5: the three activity rows carry the student id only.
  - N8.8: the stored columns match the allowed fields; no birthdate column.
  - N6.5, N3.4, N3.8, R23.1: the token check passes for every preset's light and dark variants and fails on a missing dark slot.
  - Vitest: insights display grouping, compare highest-score marking (ties included), the swipe threshold decision, compare selection rules (2–3, no 4th), "Pending deletion: n days left", and the export filename.
  - R43.1: the tagged link check reports zero dead or non-allowlisted links.
  - R43.2, R43.3: seed tests assert ≥40 active careers, ≥3 per cluster, an explore card for each, and ≥4 pages and ≥2 embeds per career.
  - R43.5: the dev H2 with existing reflections, swipes and progress migrates to V41 with that data intact.
  - By hand (D114): R3.7, R9, R10, R13.1–R13.9 with N3.5 and N6.6, R14–R23, N3.6, N3.7, N4.3, N5.4 and the N6.7 flows, each against its row; N5.3 sign-off; R43.4 sign-off.
- **Acceptance for the phase:** on a local deployment, a new student signs up, lands on Explore, swipes 10 cards (with one undo), unlocks, reflects 3 times, sees Insights, compares 3 careers, reads a guide and downloads an export holding only their own data. A linked counselor downloads an audit-logged export with no swipes. The admin deactivates and restores a student, and the purge is idempotent. The theme works in light and dark on every preset. Every backend HTTP test, the Vitest suite and the existing Playwright suite pass, and the link check reports zero dead links.
- **Prior art:** backend: `CareerExperienceHttpTest` (block shape), `ExploreNextHttpTest`, `SwipeHttpTest`, `FeedLockHttpTest` and `UnlockStateOnMeHttpTest` with `FeedTestSupport`; `OwnershipMatrixHttpTest` (cross-student isolation); `CounselorStudentDetailHttpTest` and `CounselorSwipePrivacyHttpTest` (audit, swipe privacy); `AdminActivityHttpTest` and `AdminActivityBestEffortHttpTest`; `IdentityHttpTest` (signup); `PaginationHttpTest`; the `perf/` check (N7). Frontend: the token check `tokens.test.ts` and the model tests under `src/lib/*`.

## Out of Scope

- R13.10's CI, rehearsal and three-engine smoke run, and R12, R24 and R42: phase 14 (D119).
- A schedule for the purge: R42.4 in phase 14 (D117).
- New Playwright specs for release 2 screens (D114).
- The real privacy text, its version and the contact address: O4. A draft placeholder ships.
- A student deleting their own account (D93), and an admin downloading exports (D99).
- Stretch items S4, S5, S6/S15, S7/S16, S10, S13 and S14: not planned.

## Further Notes

- Some rows name Playwright, axe or e2e specs (R23.3, N3.6, N3.8, N4.3, N6.7), but this phase checks them by hand (D114). Amend those rows if their text should match.
- D49 still says phases 02 and 03 are verified before release 2 work starts, but the re-plan dropped 13's wait on 02. Amend D49 if that order no longer holds.
- Several frontend rows cite the old backend IDs: B-R1.14 is R25.14, B-R9.7 is R33.7, B-R12.x is R36.x, B-R13.1 is R37.1, B-R14.1 is R38.1, B-R15.2 is R39.2, B-R16.x is R40.x and B-R17.x is R41.x.
- The stale folders `docs/phases/03-counselor-and-admin-portals/` and `docs/phases/08-insight-comparison-and-guides/` are superseded by this doc. Their backend testing notes (old phase 08) are folded in above. Delete both folders before to-tasks runs.
- R13.1–R13.9 are already `✅`; what's left for R13 here are the N3.4, N3.5, N5.3 and N6.6 checks.
