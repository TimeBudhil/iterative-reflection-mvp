# 04: Admin counselor management

**What to build:** Verify `/admin/counselors` end to end: the paginated counselor table with its five columns, the Add counselor dialog (create with the share notice, per-field 400/409 errors, and the new counselor's first sign-in forcing a password change), and the deactivate/reactivate row action with its confirm dialog and badge update. Counselors are created per run with unique emails (D18). Run the existing admin-counselors and forced-password-change specs and the counselor Vitest model tests, write any missing check, and fix the page where a check fails (D58).

**Blocked by:** None (can start immediately)

**Covers:** R10.3, R10.4, R10.5

**Status:** `⬜` ready

- [ ] R10.3's criterion holds: the table shows name, email, join code, an Active/Inactive badge and linked-student count, and page controls move 20 rows at a time.
- [ ] R10.4's criterion holds: a valid create adds the new row and shows "Share this temporary password with the counselor. They must change it on first sign-in."
- [ ] A duplicate email shows its error under the email field, and a temporary password under 12 characters shows its error under the password field.
- [ ] The new counselor's first sign-in with the temporary password is held at the forced password change until a new password is set.
- [ ] R10.5's criterion holds: the deactivate confirm warns the counselor is signed out immediately, Cancel changes nothing, confirming flips the badge to Inactive, and reactivating flips it back to Active.
- [ ] On a reset dev backend, the admin-counselors and forced-password-change specs and the counselor model tests pass.
