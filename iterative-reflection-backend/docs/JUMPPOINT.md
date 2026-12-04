# Iterative Reflection Backend: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-03_

## Next

- **No open phase:** PLAN phases 01 and 02 are both `✅`; phase 02 (Verification close-out, closes R7.5) is archived in [HISTORY.md](HISTORY.md). Nothing is blocked or in progress. See [PLAN.md](PLAN.md).
- **Next action:** a choice. (1) Merge `phase/backend-02-verification-close-out` into `main` through a PR: `verify` is now a required check on `main`, so the PR also gives the final code its first GitHub CI run. (2) Then either plan new work with `to-plan` (PLAN parks EC2 deployment and Postgres in production as "a later phase"; the waiting S-items in PLAN's "Not planned" need an `amend` first), or stop here.
- **After that:** nothing is scheduled; any new phase comes from `to-plan`.

## Open questions

None blocking. [REQUIREMENTS.md](REQUIREMENTS.md) lists none open.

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
| `phases/NN-slug/` | One folder per phase: `phase.md` + `tasks/NN-slug.md`. None exist now: phases 01 and 02 are archived |
