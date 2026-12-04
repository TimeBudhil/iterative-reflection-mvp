# 02: Verify the experience

**What to build:** Run the experience-viewer, abandon and edit-reflection bookmark checks against the dev backend, fix every gap test-first at the experience page or its model, and fill any R4.1–R4.7 acceptance criterion no check covers yet. Review mode reads the shared reflections-list query (D1); its page jumper marks the current page with an outline and `aria-current` (D36).

**Blocked by:** None (can start immediately)

**Covers:** R4.1, R4.2, R4.3, R4.4, R4.5, R4.6, R4.7

**Status:** `🟡` in progress (branch `phase/frontend-02-student-loop-t02`)

- [ ] R4.1's criterion holds: one page at a time with Previous/Next and "Page n of m", and every block type renders as stated (sandboxed embeds, image alt text, links in a new tab with `noopener noreferrer`)
- [ ] R4.2's criterion holds: each shown page is recorded as viewed and reopening resumes at the last viewed page
- [ ] R4.3's and R4.4's criteria hold: "Reflect on this career" only on the last page; "This isn't for me" from page 1, cancel keeps the career, confirm lands on a new feed card
- [ ] R4.5's criterion holds from My Journey and from a bookmarked URL: every page, free navigation, no Abandon, "Edit reflection" on every page
- [ ] R4.6's criterion holds: a 409 or 404 shows "This career isn't available right now." with a link to the feed
- [ ] R4.7's criterion holds: the progress bar fills n/m on Next, Previous and in review mode, as a `progressbar` with the page numbers (D38)
