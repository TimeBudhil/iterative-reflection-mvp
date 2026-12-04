# Phase 02: Verification close-out

_Written 2026-12-03 · closes R7.5 · checks N1.1, N1.2, N4.5, N6.1 · decisions D18, D20, D23, D24, D26, D30, D31 · blocked by: 01 · status `⬜`_

## Problem Statement

Everything in phase 01 was built, but four quality bars and one capability were never proven. The intake read (R7.5) has its 200 path under test, but nothing checks that a student with no intake gets 404. The perf check for API and feed latency (N1.1, N1.2) under a 512 MB heap (N6.1) exists but hasn't been run since update 2, and it doesn't drive the endpoints update 2 added. The CI workflow (N4.5) exists, but nobody has seen it run on GitHub, and nothing stops a red build from being merged. Until these run, the `🔵` rows are claims, not facts.

## Solution

Add the missing 404 test for the intake read. Extend the perf check so it drives every endpoint (D30), then run it on the N1 dataset under `-Xmx512m` and record the table. Make the backend `verify` job a required status check on `main` (D31), watch a green run on a push and a PR, and prove a PR with a failing test can't be merged. When all three pass, R7.5, N1.1, N1.2, N4.5 and N6.1 go to `✅`.

## User Stories

1. As a student, I want `GET /api/intake` to return my current answers after I've submitted the intake, so that the edit form opens pre-filled (R7.5, D18).
2. As a student who hasn't submitted the intake, I want `GET /api/intake` to return 404, so that the frontend knows to show an empty form rather than an error (R7.5).
3. As a student who dismissed the intake prompt but never submitted, I want `GET /api/intake` to still return 404, so that a dismissal isn't mistaken for answers (R7.5, R7.3).
4. As a student who edited the intake, I want `GET /api/intake` to return the edited answers, not the first ones, so that the form shows what's saved (R7.5, R7.4).
5. As a signed-out visitor, I want `GET /api/intake` to return 401, so that nobody reads an intake without a session (R7.5, D26).
6. As a counselor or admin, I want `GET /api/intake` to be refused, so that the student-only intake read stays student-only (R7.5, D26).
7. As the operator, I want the perf check to drive every endpoint the API serves, including the admin activity log, the admin and public theme settings, signup, password change, profile edit, link and unlink, join-code rotate, counselor create and deactivate/reactivate, and intake edit and dismiss, so that "every endpoint" in N1.1 is literally true (N1.1, D30).
8. As the operator, I want every endpoint's p95 under 300 ms on the N1 dataset (seed data plus 300 students × 20 reflections), measured locally, so that the API is fast enough for a pilot (N1.1).
9. As the operator, I want `GET /api/feed/next` p95 under 100 ms on the same dataset, in every feed state the check covers (first pick, stored card, after reflecting, after abandoning), so that the core loop feels instant (N1.2).
10. As the operator, I want the app started with `-Xmx512m` for the whole run, and the run to fail if it dies or runs out of memory, so that it fits a t4g.small-class instance (N6.1).
11. As the operator, I want the perf check to fail when any request returns an unexpected status, so that a fast error isn't counted as a fast success (N1.1).
12. As the operator, I want a re-run to start from a fresh database, so that the write endpoints added under D30 (deactivating counselors, unlinking, changing passwords) don't break a second run (N1.1).
13. As the operator, I want the run's table, with the date and commit, recorded in the perf README in place of the old one, so that the numbers that set the tags can be found again (N1.1, N1.2, N6.1).
14. As a developer, I want GitHub Actions to run `./mvnw verify` on Java 25 for every push and every PR, and to see at least one green run of each, so that CI is known to work, not assumed (N4.5).
15. As a developer, I want a PR whose backend build fails to be impossible to merge into `main`, so that a red build never lands (N4.5, D31).
16. As a developer, I want that blocking proven once with a throwaway PR carrying a deliberately failing test, closed unmerged afterwards, so that the rule is seen to work and leaves nothing behind (N4.5, D31).

## Implementation Decisions

- **R7.5 is a test, not a change:** the intake read already exists (D18) and returns 404 when the student has no intake. The phase adds the 404, post-dismiss and role checks at the HTTP seam; production code changes only if a check fails.
- **Who may read:** the route isn't opened to other roles, so deny by default applies (D26): signed out is 401 and a counselor or admin is refused.
- **Perf coverage (D30):** the perf check gains the 14 endpoints it doesn't drive today. Each is called by a role allowed to call it, with the status it expects, and labelled the way the existing rows are (method plus route). Destructive calls are spread so the run still ends with enough linked students, active counselors and signed-in sessions for the reads that follow; a password change applies D23 (other sessions are signed out), so it runs on its own sessions, not shared ones.
- **Perf environment:** the run stays as the perf README describes: dev profile with demo accounts (D24) on a fresh file-based H2 database, the jar started with `-Xmx512m`, client and server on one machine. The run passes a profile explicitly (D20). Postgres and EC2 numbers aren't part of N1 ("measured locally").
- **Perf stays out of CI:** the perf check is run by hand and isn't part of `./mvnw verify`; only its recorded table counts as evidence.
- **Merge blocking (D31):** `main` gets a required status check naming the backend `verify` job from the existing workflow. The frontend job is left to the frontend project. Setting the rule is a repository setting done by the owner on GitHub, not code; the throwaway PR that proves it is closed and its branch deleted.
- **CI workflow:** the existing workflow already runs on every push and PR with Java 25 and `./mvnw verify`; it changes only if its first real run shows a problem.
- **Status:** each row moves to `✅` only on the evidence its check names (a green test, a passing perf table, a seen GitHub run and a blocked PR), through update-status.

## Testing Decisions

- **Seam:** three seams, highest first. (1) The HTTP API through the existing intake HTTP test support: real sessions and CSRF against the running app context, checking status codes and bodies for `GET /api/intake`. Catches routing, security and the 404 mapping; misses nothing R7.5 asks. (2) The perf check's exit code and table: the real jar under `-Xmx512m` driven over HTTP. Catches latency, heap and unexpected statuses; misses Postgres and network latency (accepted by N1.1's "locally"). (3) GitHub itself: the Actions run status and the PR's merge state. Catches a broken workflow or a missing rule; nothing local can stand in for it.
- **Fixtures:** the intake test support's fixture students, tags and questions; the perf check's seeded 300 students × 20 reflections on top of the dev seed; one throwaway branch with a deliberately failing test.
- **Checks:**
  - R7.5: a student with no intake gets 404; after dismissing, still 404; after submitting, 200 with the submitted answers; after editing, 200 with the edited answers; signed out gets 401; a counselor is refused.
  - N1.1: the perf check drives every endpoint (D30) and every row is under 300 ms p95 with no unexpected statuses.
  - N1.2: every `GET /api/feed/next` row is under 100 ms p95 in the same run.
  - N6.1: that run used `-Xmx512m`, the app stayed up throughout and the app log shows no out-of-memory error.
  - N4.5: a push and a PR each show a green `verify` run on Java 25; the throwaway failing PR shows a red `verify` and GitHub refuses the merge (D31).
- **Acceptance for the phase:** the R7.5 test passes, a load run on the N1 dataset under `-Xmx512m` meets both p95 targets, and a GitHub Actions run of `./mvnw verify` is green and blocks a failing PR.
- **Prior art:** the intake HTTP tests (submit, edit, dismiss, and the existing 200 read after an edit); the perf check and its README; the existing CI workflow.

## Out of Scope

- EC2 deployment, Postgres in production and any perf run against Postgres: a later phase (PLAN § 02 "Why here").
- Running the perf check in CI: it stays manual by design (perf README).
- The frontend CI job and whether it's required on `main`: the frontend project.
- The deploy rehearsal and the cross-role smoke suite carried over from update 2: not N rows of this project, so not this phase.
- Any production change beyond what a failing check forces.

## Further Notes

- GitHub required status checks on a private repository need a paid plan (or the repository to be public). If the owner's plan can't enforce the rule, N4.5 can't reach `✅` as written; stop and raise it with the owner rather than marking it.
- The `gh` CLI isn't installed on the dev machine; the GitHub checks need it installed, or the web UI.
- The last recorded perf table predates update 2, so it doesn't count toward N1; only the run from this phase does.
