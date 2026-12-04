# Iterative Reflection Backend: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-03_

## Next

- **Phase 02: Verification close-out:** `🟡`, blocked by nothing (01 is `✅`). Closes R7.5. Tasks 01-03 are `✅`; task 04 is in progress. See [PLAN.md § 02](PLAN.md#02-verification-close-out).
- **Next action:** finish task [04](phases/02-verification-close-out/tasks/04-ci-required-check.md) (`🟡`, claimed by branch `phase/backend-02-verification-close-out-t04`), done without `gh`: the owner opens the PRs and sets the `verify` required-check rule on `main` in the GitHub web UI, then push `ci-check/failing-test` (local only; `ci-check/green` is already on origin), confirm the merge is blocked, close both PRs and delete both branches. Then review and archive phase 02 via `implement-phase`. Context: [phases/02-verification-close-out/phase.md](phases/02-verification-close-out/phase.md).
- **After that:** nothing; 02 is the last open phase, so no parallel work.

## Open questions

None blocking.

## Read rules

- **Start of a session:** this file, then the phase it names under Next.
- **What to build:** [REQUIREMENTS.md](REQUIREMENTS.md), only the R/N/D ids the phase lists (grep the id). Never the whole file.
- **Order and dependencies:** [PLAN.md](PLAN.md), only the current phase's section.
- **Terms:** [GLOSSARY.md](GLOSSARY.md) when writing phase docs or tasks.
- **The why behind a decision, or anything from the past:** [HISTORY.md](HISTORY.md), by grep only. Never opened by default.

## Update rules

| When this happens | Update |
|---|---|
| A requirement or decision is added or changed | REQUIREMENTS.md (next free id; ids never change), why + old text appended to HISTORY.md |
| A new term appears | GLOSSARY.md |
| Phases or their order change | PLAN.md |
| A task is claimed or finished, or a row is built | Status tags in the task file, REQUIREMENTS.md and PLAN.md |
| A phase is done | Archive it: summary to HISTORY.md, confirmed, then delete its `phases/NN-slug/` folder |
| A session ends | This file's "Next" |

Bump `_Last updated_` in each doc you change.

## The docs

| File | Holds |
|---|---|
| [JUMPPOINT.md](JUMPPOINT.md) | This file: next step, open questions, read/update rules, doc index (≤ 100 lines) |
| [REQUIREMENTS.md](REQUIREMENTS.md) | Summary, In-Scope R, Stretch S, Out-of-Scope X, Non-functional N, Decisions D, Open Questions O |
| [PLAN.md](PLAN.md) | Ordered phases of R-ids with dependencies and status (≤ 150 lines) |
| [GLOSSARY.md](GLOSSARY.md) | Domain terms |
| [HISTORY.md](HISTORY.md) | Append-only: decision reasons, superseded text, finished phases |
| `phases/NN-slug/` | One folder per phase: `phase.md` + `tasks/NN-slug.md`. Only `02-verification-close-out/` exists: tasks 01-03 `✅`, task 04 `🟡` |
