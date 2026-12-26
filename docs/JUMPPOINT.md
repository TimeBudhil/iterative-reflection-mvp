# Iterative Reflection Frontend: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-25_

## Next

- **Phase 02: Student loop:** `🔵`, blocked by nothing; only task 11, the three-engines run, is left to verify. Closes R3, R4, R5, R6, R7, R8. See [PLAN.md § 02](PLAN.md#02-student-loop) and [phase.md](phases/02-student-loop/phase.md).
- **Next action:** use the student web flow prototype (round 3, with the picked UI) and give verdicts, or continue prototyping: `cd iterative-reflection-frontend && pnpm dev`, then open <http://localhost:5173/prototype/student-flow>. No backend needed. Press Copy in the bottom bar and paste the codes, a score out of 10 and comments into `/budhilthijm-skills:prototype student-flow: <codes and feedback>`. Belongs to [PLAN.md § 15](PLAN.md#15-refinement) (`🟡`; [carried tasks](phases/15-refinement/tasks/), no phase doc yet).
  - **Still to choose:** feed F3a–F3e (the main one), reflection R5a–R5c (each "Write it" or "Say it"), onboarding O3a–O3d, swipe feedback E1–E4 (default E3), guides G2a–G2c. Feed rules from the user: little on screen at once, depth by choice, enough to feel the job and reflect on it.
  - **UI picked ("good for UI for now"):** unify SY5 Hairline, palette P3a Plum and blue, background B1 White, radius 6, Hanken Grotesk. HDR3 TTL2d FTR3 TXT2b LNK1 BTN4 look with BTN2d sizing, OPT3d CHK5b SEG3d TAB3a INP2h DAT3d TXA4c NTE5c QUO1d TAG1c PRG1a ROW6b ART2a PHO2c VID1a TML1c DSC5a TBL1d MSG2c with MSG2d's header, VPK3c VBD2 SWP2b REC4f SHT3c DLG2 TST2d ERR2d EMP4b. Kit: `pnpm --dir src/prototypes/ui-kit --ignore-workspace dev`, <http://localhost:5180>.
  - **Check by hand:** nothing has been judged by eye: layout, dark mode, dragging, real recording, narrow windows. Watch the 10 videos. The days and messages of the five software jobs are made up; facts link to sources.
  - **Where it is:** only on this machine, gitignored, in `iterative-reflection-frontend/src/prototypes/`: `student-flow/`, `ui-kit/` (`PICKS-round-2.md` has the scores) and copies of earlier rounds. No D-id or HISTORY entry yet; the verdict makes them.
- **Alternatives (AI-generated suggestions):**
  - Pin down the career content the deeper feed needs (videos, sourced facts, photos): `/budhilthijm-skills:grill-requirements`
  - Verify phase 02's last task: `/budhilthijm-skills:implement-phase 02 11`
  - Review and archive phase 13: `/budhilthijm-skills:implement-phase 13`
- **After that:** `/budhilthijm-skills:amend` the rows the verdict changes (the 1–10 scores, the separate experience pages, R11.1, N4.2, R13.1, and D127 with [VISUAL-IDENTITY.md](VISUAL-IDENTITY.md)), then `/budhilthijm-skills:to-phase-doc 15`. 14 AWS refactor and deployment waits on 15. 02's task 11 can run alongside.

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
