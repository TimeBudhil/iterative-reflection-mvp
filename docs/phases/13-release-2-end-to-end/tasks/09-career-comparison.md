# 09: Career comparison

**What to build:** The `insight` module adds the compare endpoint for 2–3 reflected careers (D105). In My Journey each reflection row gets a checkbox and a Compare button (D52), which opens the comparison page with one column per career, the highest score per dimension marked by text and a non-color marker, the open answers, and a plain CSS/SVG grouped bar chart with a table equivalent.

**Blocked by:** 08

**Covers:** R38.1, R16.1, R16.2, R16.3, R16.4, N3.7 [comparison chart]

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end`)

- [x] HTTP test: 2 and 3 careers come back in request order with every R38.1 field, comma and repeated forms both work, and a retired reflected career is included
- [x] HTTP test: 1, 4, duplicate-only, missing and non-numeric ids return 400 before any 409; an unreflected or another student's career returns 409
- [x] Vitest: highest-score marking (ties included) and the 2–3 selection rule, with no 4th tick
- [ ] R16.1 and R16.2's criteria hold by hand: Compare is enabled only at 2–3, and the columns show every listed field with the marker
- [ ] R16.3, R16.4 and N3.7 [comparison] hold by hand: chart with legend and table equivalent, no chart library; a 400/409 shows "These careers can't be compared." with a link back
- [x] Backend tests, Vitest, typecheck and lint pass

_Unverified:_ R16.1 and R16.2 screen checks (Compare enabled only at 2-3, columns with the highest-score marker): left for the user's end-to-end check.

_Unverified:_ R16.3, R16.4 and N3.7 [comparison] screen checks (chart, legend, table equivalent, "These careers can't be compared." with link back): left for the user's end-to-end check.
