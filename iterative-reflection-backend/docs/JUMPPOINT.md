# Iterative Reflection Backend: Jumppoint

Read this first, every session. It points to the rest; read only what the task needs.

_Last updated: 2026-12-04_

## Next

- **Phase 04: Release 2 features:** `⬜`, blocked by nothing. Closes R1.14, R13, R14, R15, R16, R17 (insights, comparison, guides, privacy and export, admin student list and deletion). See [PLAN.md § 04](PLAN.md#04-release-2-features).
- **Next action:** the phase doc and tasks were written for the old, smaller scope (R13–R15 only). Refine the release 2 requirements first (`grill-requirements` or `amend`), then re-run `to-phase-doc 04`, then `to-tasks 04`, then `implement-phase 04`. Context: [phases/04-insight-comparison-and-guides/phase.md](phases/04-insight-comparison-and-guides/phase.md).
- **After that:** 07 Content quality pass, then 08 AWS refactor, then 09 Deployment, in that order. The frontend builds its release 2 screens (its phase 03) alongside 04.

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
| `phases/NN-slug/` | One folder per phase: `phase.md` + `tasks/NN-slug.md`. Now: 04-insight-comparison-and-guides (old scope, 5 tasks `⬜`, to be rewritten); 03 archived |
