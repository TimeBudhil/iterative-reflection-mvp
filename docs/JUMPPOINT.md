# Iterative Reflection Frontend: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-09_

## Next

- **Phase 02: Student loop:** `🔵`, blocked by nothing (01 is `✅`); only task 11 ([three-engines acceptance](phases/02-student-loop/tasks/11-three-engines-acceptance.md), `🔵`, branch `phase/frontend-02-student-loop`) is left to verify. Closes R3, R4, R5, R6, R7, R8. See [PLAN.md § 02](PLAN.md#02-student-loop).
- **Next action:** the user's goal for the next phase: "the goal for the next phase is to get a working e2e that has all features backend inside also the frontend", i.e. a working end-to-end app where every backend feature is also built and wired up in the frontend. PLAN has no single phase for that yet: release 2 is split into a frontend phase ([§ 03](PLAN.md#03-release-2-features): R3.7, R9, R10, R13–R23) and a backend phase ([§ 08](PLAN.md#08-release-2-features): R25.14, R37–R41), and both phase docs are stale. Re-plan them into that goal first (to-plan, or amend), then to-phase-doc and to-tasks. Context: [phases/02-student-loop/phase.md](phases/02-student-loop/phase.md).
- **After that:** 03 and 08 (release 2, frontend and backend, side by side), then 10 Content quality pass, 11 AWS refactor, 12 Deployment, in order; the frontend's 04 Deployment waits on 02, 03 and the backend's 10–12.

## Open questions

None blocking phase 02. For the release 2 re-plan, [O4](REQUIREMENTS.md#open-questions) (privacy-policy text, contact address) touches R22.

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
| `phases/NN-slug/` | One folder per phase: `phase.md` + `tasks/NN-slug.md`. 02-student-loop (10 of 11 tasks `✅`), 03-counselor-and-admin-portals and 08-insight-comparison-and-guides (both stale, from the old scope) |
