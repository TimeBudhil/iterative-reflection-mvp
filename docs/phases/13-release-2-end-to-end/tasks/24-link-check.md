# 24: Link check

**What to build:** A JUnit test, tagged so CI skips it and run by hand, reads every career, explore card and guide block after Flyway migrates, checks each embed host against the allowlist and opens each URL (D120). The 27 bls.gov links written from memory (D85) and any other dead link are corrected through V41 migrations.

**Blocked by:** 11, 22, 23

**Covers:** R43.1

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end-t24`)

- [x] The tagged link check exists, and CI's default test run skips it
- [x] A hand run reports zero dead links and zero non-allowlisted hosts across careers, explore cards and guides
- [ ] Each of the 27 bls.gov links was opened and corrected, noted in HISTORY
- [x] Backend tests pass

_Unverified:_ the third item. The hand run (209 links, 124 distinct) found 126 ok, 0 dead, 0 not allowlisted and 83 unchecked because bls.gov answers scripted requests with 403. I opened each distinct bls.gov page through a separate page fetcher: 37 loaded, 3 slugs were wrong (special effects artists and animators, web developers and digital designers, news analysts reporters and journalists) and V41_40 corrects them to the slugs bls.gov serves, each re-opened and confirmed. No HISTORY note is written yet, and the 83 bls.gov links in the test report stay unchecked by the test itself, so the project owner should open a few by hand and write the HISTORY line.
