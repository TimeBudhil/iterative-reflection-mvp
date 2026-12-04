# Iterative Reflection Frontend: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-04_

## Next

- **Phase 02: Student loop:** `🔵`, blocked by nothing (01 is `✅`). Closes R3, R4, R5, R6, R7, R8. See [PLAN.md § 02](PLAN.md#02-student-loop).
- **Next action:** only [task 11](phases/02-student-loop/tasks/11-three-engines-acceptance.md)'s Firefox run is left (N4.1; Playwright's firefox-1572 won't launch on this Mac). Run the student-loop specs on Firefox in CI or on another machine, then `implement-phase 02` to review and archive. Context: [phases/02-student-loop/phase.md](phases/02-student-loop/phase.md).
- **After that:** 03 Release 2 features (Explore, locked feed, Insights, comparison, celebration and history, guides, privacy, counselor export, admin students and deletion, contact, privacy and terms pages, dark mode, plus the portals and themes) can start now, alongside 02 and the backend's 04. Its phase doc covers only the old portals scope: refine the release 2 requirements first (`grill-requirements` or `amend`), then re-run `to-phase-doc 03`, then `to-tasks 03`. 04 Deployment is last, after the backend's 07 content pass, 08 AWS refactor and 09 deployment.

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
| `phases/NN-slug/` | One folder per phase: `phase.md` + `tasks/NN-slug.md`. Now: 02-student-loop (10 `✅`, 1 `🔵`) and 03-counselor-and-admin-portals (old portals scope, 7 tasks `⬜`, to be rewritten) |
