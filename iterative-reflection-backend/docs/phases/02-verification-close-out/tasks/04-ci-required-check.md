# 04: CI green and blocking on main

**What to build:** Prove the existing GitHub Actions workflow runs `./mvnw verify` on Java 25 and is green on a real push and a real PR, then have the owner make the backend `verify` job a required status check on `main` (D31), and prove it once with a throwaway PR carrying a deliberately failing test: its `verify` run is red and GitHub refuses the merge. The throwaway PR is closed unmerged and its branch deleted. The workflow changes only if its first real run shows a problem. The frontend job and whether it is required are left to the frontend project. Setting the rule is a repository setting done by the owner, not code.

Gap: required status checks on a private repository need a paid GitHub plan (or a public repository). If the owner's plan can't enforce the rule, stop and raise it with the owner; N4.5 can't reach `✅` as written, and no D-id says what to do instead. The `gh` CLI isn't installed on the dev machine: install it or use the web UI.

**Blocked by:** None (can start immediately)

**Covers:** N4.5

**Status:** `🟡` in progress (branch `phase/backend-02-verification-close-out-t04`)

- [x] A push to a branch shows a green `verify` run on Java 25 running `./mvnw verify`
- [x] A PR into `main` shows a green `verify` run on Java 25
- [x] `main`'s branch protection lists the backend `verify` job as a required status check (D31)
- [x] A throwaway PR with a deliberately failing test shows a red `verify` run and GitHub refuses to merge it (N4.5's criterion holds)
- [x] The throwaway PR is closed unmerged and its branch deleted

_Evidence:_ push run https://github.com/TimeBudhil/iterative-reflection-mvp/actions/runs/47272995945 and PR run https://github.com/TimeBudhil/iterative-reflection-mvp/actions/runs/47273001035, both green on `8a01809` (branch `ci-check/green`). The first real runs were red on Linux only: the system clock carries nanoseconds and the database keeps microseconds, so the app `Clock` now ticks in whole microseconds (production config and `SettingsModuleTest`'s slice clock). Ruleset 28723697 on `main` requires the `verify` status check (GitHub Actions), confirmed via `GET /repos/TimeBudhil/iterative-reflection-mvp/rules/branches/main`. Throwaway PR #2 (`ci-check/failing-test`, `DeliberatelyFailingTest`) ran red `verify` (https://github.com/TimeBudhil/iterative-reflection-mvp/actions/runs/47275258950); the owner saw the merge blocked by the required check. PRs #1 and #2 closed unmerged; both `ci-check/*` branches deleted (API 404), done without `gh` via plain git and the web UI.
