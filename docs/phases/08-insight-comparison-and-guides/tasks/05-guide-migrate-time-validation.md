# 05: Guide migrate-time validation

**What to build:** Expose the career module's content-block rules (type, body or url, https without credentials, embed host on the allowlist) as public API, using the same implementation the catalog check uses, and add the guide module's own after-migrate check. It applies those rules to every guide block plus the guide rules: slug is lowercase words joined by hyphens, title and summary are non-blank, at least one page, pages run 1..n without gaps, each page has at least one block. Any problem fails migration and so stops startup, as the catalog check does.

**Blocked by:** 04

**Covers:** R39.1 [migrate-time validation]

**Status:** `⬜` ready

- [ ] The existing catalog validation and seed tests still pass using the shared block rules (D106)
- [ ] The guide validator rejects, over an in-memory guide, a non-allowlisted embed host, an http URL, a TEXT block with a url and a malformed block (D106)
- [ ] The guide validator rejects a bad slug, a blank title, a blank summary, a guide with no pages, a page gap and an empty page (D106)
- [ ] The real seed passes the check and the application starts
- [ ] An invalid guide present at migrate time fails startup, as the catalog check does (R39.1's criterion holds: validated like R27.3)
- [ ] The modularity test passes with `guide` depending on `career` only through its public API (D106)
