# 06: Verify student Settings

**What to build:** Run the settings and student-counselor-links checks against the dev backend, fix every gap test-first at the Settings page or its models, and fill any R8.1–R8.7 acceptance criterion no check covers yet.

**Blocked by:** None (can start immediately)

**Covers:** R8.1, R8.2, R8.3, R8.4, R8.5, R8.6, R8.7

**Status:** `🟡` in progress (branch `phase/frontend-02-student-loop-t06`)

- [ ] R8.1's and R8.2's criteria hold: Profile, Password, My counselors and Interests are each reachable by anchor; a new display name shows in the user menu without a reload, email read-only
- [ ] R8.3's criterion holds: mismatch blocked before sending, a wrong current password shows on that field, success toasts and keeps the student signed in
- [ ] R8.4's criterion holds: each link shows counselor name, linked date and "Inactive" when the counselor is inactive
- [ ] R8.5's criterion holds: 201 adds the link; 404, 409 and 429 show their written copy
- [ ] R8.6's and R8.7's criteria hold: revoke asks "<name> will no longer see your reflections" then removes the row; Interests shows "Completed" or "Not filled in" with a button to the intake
