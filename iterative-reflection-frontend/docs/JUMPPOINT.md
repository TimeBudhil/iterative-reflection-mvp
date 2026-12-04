# Iterative Reflection Frontend: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-04_

## Next

- **Phase 02: Student loop:** `⬜`, blocked by nothing (01 is `✅`). Closes R3, R4, R5, R6, R7, R8. See [PLAN.md § 02](PLAN.md#02-student-loop).
- **Next action:** frontier tasks [01](phases/02-student-loop/tasks/01-verify-feed.md), [02](phases/02-student-loop/tasks/02-verify-experience.md), [03](phases/02-student-loop/tasks/03-verify-reflection-form.md), [04](phases/02-student-loop/tasks/04-verify-my-journey.md), [05](phases/02-student-loop/tasks/05-verify-intake.md), [06](phases/02-student-loop/tasks/06-verify-student-settings.md), [07](phases/02-student-loop/tasks/07-student-a11y-and-widths.md), [08](phases/02-student-loop/tasks/08-student-error-copy.md), [09](phases/02-student-loop/tasks/09-student-performance.md); then run `implement-phase 02`. Context: [phases/02-student-loop/phase.md](phases/02-student-loop/phase.md).
- **After that:** 03 Counselor and admin portals can run in parallel with 02 now (its tasks are written); 04 Deploy and theme close-out follows once 02 and 03 are `✅`.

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
| `phases/NN-slug/` | One folder per phase: `phase.md` + `tasks/NN-slug.md`. Now: 02-student-loop (11 tasks, all `⬜`) and 03-counselor-and-admin-portals (7 tasks, all `⬜`) |
