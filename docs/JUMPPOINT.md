# Iterative Reflection Frontend: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-25_

## Next

- **Phase 02: Student loop:** `🔵`, blocked by nothing; only task 11, the three-engines run, is left to verify. Closes R3, R4, R5, R6, R7, R8. See [PLAN.md § 02](PLAN.md#02-student-loop).
- **Next action:** refine the features through prototyping (now, the next step): `/budhilthijm-skills:prototype`. The styles are decided, so this round is about how features work, including the reflection mechanisms. Belongs to [PLAN.md § 15](PLAN.md#15-refinement) (`🟡`; [carried tasks](phases/15-refinement/tasks/), no phase doc yet).
  - Then get better quality data for the application (career content): `/budhilthijm-skills:grill-requirements`.
  - Then implement the new frontends together with the better data and the improved reflection mechanisms: `/budhilthijm-skills:amend` the new rows, then `/budhilthijm-skills:to-phase-doc 15`.
- **Alternatives (AI-generated suggestions):**
  - Settle what W3 and Pearl change before phase 15's phase doc: R11.1 and N4.2 say left sidebar, W3 has top navigation; whether Pearl replaces the four theme presets (R13.1, D29) is undecided: `/budhilthijm-skills:amend R11.1, N4.2 and R13.1 for the W3 look`
  - Verify phase 02's last task: `/budhilthijm-skills:implement-phase 02 11`
  - Review and archive phase 13: `/budhilthijm-skills:implement-phase 13`
- **Styles (settled 2026-12-25):** [VISUAL-IDENTITY.md](VISUAL-IDENTITY.md): iOS P3 Pearl Native (D123), mobile is student portal only (D124), React Native (D125), Android P3A (D126), web W3 Pearl Reader (D127). The mobile and desktop style prototyping in PLAN § 15 is done. The React Native app has no phase in PLAN yet (X28).
- **After that:** 15 Refinement, then 14 AWS refactor and deployment, which waits on 15. 02's task 11 can run alongside.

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
| [VISUAL-IDENTITY.md](VISUAL-IDENTITY.md) | Principles, tokens, layout, how it was picked (≤ 60 lines). Only when it exists |
| `phases/NN-slug/` | One folder per phase: `phase.md` + `tasks/NN-slug.md`. Now: 02 (task 11 `🔵`), 13 (`✅`, not yet archived) and 15 (6 carried tasks, no `phase.md` yet) |
