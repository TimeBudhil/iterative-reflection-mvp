# 24: Link check

**What to build:** A JUnit test, tagged so CI skips it and run by hand, reads every career, explore card and guide block after Flyway migrates, checks each embed host against the allowlist and opens each URL (D120). The 27 bls.gov links written from memory (D85) and any other dead link are corrected through V41 migrations.

**Blocked by:** 11, 22, 23

**Covers:** R43.1

**Status:** `⬜` ready

- [ ] The tagged link check exists, and CI's default test run skips it
- [ ] A hand run reports zero dead links and zero non-allowlisted hosts across careers, explore cards and guides
- [ ] Each of the 27 bls.gov links was opened and corrected, noted in HISTORY
- [ ] Backend tests pass
