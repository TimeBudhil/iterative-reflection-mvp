# Iterative Reflection Frontend: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-09_

## Next

- **Phase 02: Student loop:** `🔵`, blocked by nothing (01 is `✅`); only task 11, the three-engines acceptance run, is left to verify (`🔵` on branch `phase/frontend-02-student-loop`). Closes R3, R4, R5, R6, R7, R8. See [PLAN.md § 02](PLAN.md#02-student-loop).
- **Phase 13: Release 2 end to end:** `✅`, ready to archive. The by-hand e2e run (2026-12-09) passed the rest; failed and untested tasks moved to 15 (see HISTORY). See [PLAN.md § 13](PLAN.md#13-release-2-end-to-end).
- **Phase 15: Refinement:** `🟡`, blocked by 13 (`✅`); sits before 14. Closes R10.1–R10.7, R21.2–R21.4, R41.2–R41.5, R43.4, R43.5, plus the UI upgrade rows the prototypes add. See [PLAN.md § 15](PLAN.md#15-refinement). Carried tasks: [phases/15-refinement/tasks/](phases/15-refinement/tasks/) (06 admin metrics + filter fail, 16 deactivate student fails, 17, 18, 23, 25 untested); no phase doc yet.
- **Next action:** 1) prototype the mobile frontend UI (`/budhilthijm-skills:prototype`); 2) prototype the desktop UI/UX the same way; 3) then phase 15 Refinement: `amend` the new UI rows, `to-phase-doc 15`, `to-tasks 15`, and build the upgraded UI with the carried failures and the desktop swipe animation. Archiving 13 (`/budhilthijm-skills:implement-phase 13`: review, archive, hand over to `main`) can go first.
- **After that:** 14 AWS refactor and deployment, which waits on 15. 02's task 11 can run alongside anything.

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
| `phases/NN-slug/` | One folder per phase: `phase.md` + `tasks/NN-slug.md`. Now: 02 (task 11 `🔵`), 13 (all `✅`, ready to archive) and 15 (6 carried tasks, no `phase.md` yet) |
