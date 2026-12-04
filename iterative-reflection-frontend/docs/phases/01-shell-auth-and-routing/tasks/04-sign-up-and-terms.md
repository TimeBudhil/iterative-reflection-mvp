# 04: Sign up and terms

**What to build:** Verify the Sign up tab end to end against the dev backend: a valid signup gets 201, signs the new student in automatically and lands on `/student/feed`; client-side validation and the backend's per-field 400 errors show under their inputs; the under-13, existing-email and unknown-counselor-code cases show their copy; and the terms checkbox links to `/terms`, which shows the build's terms version and the draft mark, with submit disabled until ticked and the payload carrying that version (D8, D12). Fix the owning code where a check fails. Real terms text is O1 and does not block this task.

**Blocked by:** 02

**Covers:** R1.4, R1.5 [Playwright part], R1.6, R1.7

**Status:** `🟡` in progress (branch `phase/frontend-01-shell-auth-and-routing-t04`)

- [x] R1.4's criterion holds: a unique-email signup gets 201, auto-signs in and lands on `/student/feed`.
- [x] R1.5's criterion holds in the browser: the "12+ characters" hint shows, an 11-char password is blocked before submit, and each `errors[]` field of a 400 shows under its own input.
- [x] R1.6's criterion holds: the under-13 copy shows from both the client check and the backend's field-less 400; a 409 shows the existing-email copy; a 404 shows on the code field with other values kept and no account created.
- [x] R1.7's criterion holds: `/terms` shows the build's terms version and "Draft — not legal text"; submit is disabled until the box is ticked; the request payload's `acceptedTermsVersion` equals the build's version.

_Note:_ the 400 `errors[]` mapping and the field-less under-13 400 are checked with intercepted backend responses (the client blocks the same inputs before the backend sees them); the 201, 409 and 404 cases run against the real dev backend.
