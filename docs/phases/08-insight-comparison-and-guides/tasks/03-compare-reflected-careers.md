# 03: Compare reflected careers

**What to build:** Add `GET /api/students/me/compare?careerIds=` to the `insight` module. It accepts the comma-separated and repeated forms, de-duplicates ids keeping first occurrence, and returns 400 through the existing problem-details handling for a missing parameter, a non-numeric id, or fewer than 2 or more than 3 distinct ids. Only after those checks pass does any id the student hasn't reflected on return 409. Otherwise it returns one entry per career in request order: title, summary, tags, estimated duration, verdict, and per dimension of the current version the question key, prompt, score and open answer (null when blank). A reflected career that is now retired is still compared.

**Blocked by:** None (can start immediately)

**Covers:** R38.1

**Status:** `⬜` ready

- [ ] 2 and 3 reflected careers come back in request order with title, summary, tags, duration, verdict and per-dimension key, prompt, score and open answer (blank answer as null), and a retired reflected career is included (R38.1's criterion holds, D105)
- [ ] The comma-separated form and the repeated-parameter form return the same result (D105)
- [ ] 1 id, 4 ids, `1,1`, a missing parameter and a non-numeric id each return 400 (D105)
- [ ] A request that is malformed and also names an unreflected id returns 400, not 409 (D105)
- [ ] An unreflected id, an unknown career id and an id only another student reflected on each return 409
- [ ] A counselor gets 403 and an anonymous request gets 401
