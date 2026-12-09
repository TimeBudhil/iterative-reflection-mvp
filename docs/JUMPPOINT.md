# Iterative Reflection Frontend: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-09_

## Next

- **Phase 02: Student loop:** `🔵`, blocked by nothing (01 is `✅`); only task 11, the three-engines acceptance run, is left to verify (`🔵` on branch `phase/frontend-02-student-loop`). Closes R3, R4, R5, R6, R7, R8. See [PLAN.md § 02](PLAN.md#02-student-loop).
- **Next action:** start phase 13 Release 2 end to end with `/budhilthijm-skills:implement-phase 13`; frontier tasks 01, 04, 05, 06, 07, 08, 11, 15, 19 ([phases/13-release-2-end-to-end/phase.md](phases/13-release-2-end-to-end/phase.md), 25 tasks `⬜`, blocked by none). Phase 02's task 11 ([tasks/11-three-engines-acceptance.md](phases/02-student-loop/tasks/11-three-engines-acceptance.md), `🔵`) can still be verified and archived alongside. Context: [phases/02-student-loop/phase.md](phases/02-student-loop/phase.md), [PLAN.md § 13](PLAN.md#13-release-2-end-to-end).
- **After that:** 02 and 13 run in parallel; 14 AWS refactor and deployment is last and waits on 13.

## Open questions

None blocking.

## Read rules

- **Start of a session:** this file, then the phase it names under Next.
- **What to build:** [REQUIREMENTS.md](REQUIREMENTS.md), only the R/N/D ids the phase lists (grep the id). Never the whole file.
- **Flows:** [flows/INDEX.md](flows/INDEX.md) lists them. Read a flow file only by grepping `docs/flows/` for the phase's R-ids (to-phase-doc does); never whole.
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
| [flows/INDEX.md](flows/INDEX.md) | One line per flow (F-id, kind, file, purpose), or `_None._`; flows in `flows/<kind>-<slug>.md` |
| `phases/NN-slug/` | One folder per phase: `phase.md` + `tasks/NN-slug.md`. Now: 02 (10 of 11 tasks `✅`, task 11 `🔵`) and 13 (25 tasks `⬜`) |
