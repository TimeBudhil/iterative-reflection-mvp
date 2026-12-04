# 01: Intake read checks

**What to build:** HTTP-seam tests for `GET /api/intake` that close the gaps R7.5 leaves: a student with no intake gets 404, a dismissal still reads as 404, a submitted and then edited intake reads back the latest answers, and only a signed-in student may read it (D18, D26). Built with the existing intake HTTP test support and its fixture students, tags and questions. Production code changes only if one of these checks fails.

**Blocked by:** None (can start immediately)

**Covers:** R7.5

**Status:** `🟡` in progress (branch `phase/backend-02-verification-close-out-t01`)

- [ ] A fixture student who never submitted the intake gets 404 from `GET /api/intake`
- [ ] After dismissing the intake prompt without submitting, the same read still returns 404 (R7.3 behaviour is not mistaken for answers)
- [ ] After submitting, the read returns 200 with the submitted answers; after editing, it returns 200 with the edited answers, not the first ones (R7.5's criterion holds)
- [ ] A signed-out request gets 401
- [ ] A counselor and an admin are refused (deny by default, D26)
- [ ] `./mvnw verify` is green with the new tests
