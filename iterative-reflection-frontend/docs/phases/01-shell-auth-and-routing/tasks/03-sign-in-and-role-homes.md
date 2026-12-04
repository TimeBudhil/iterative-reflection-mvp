# 03: Sign in and role homes

**What to build:** Verify the Sign in tab end to end against the dev backend: the two-tab `/signin` route and its `?mode=signup` link, sign-in for each demo account landing on its role home, the generic wrong-credentials copy, the throttle copy on a 429, and the redirects from `/` and `/signin` for signed-out and signed-in users of every role. Fix the owning code where a check fails.

**Blocked by:** 02

**Covers:** R1.1, R1.2, R1.3, R1.8, R2.1

**Status:** `🟡` in progress (branch `phase/frontend-01-shell-auth-and-routing-t03`)

- [ ] R1.1's criterion holds: `/signin?mode=signup` opens with Sign up selected, and switching tabs updates the URL with no full reload.
- [ ] R1.2's criterion holds: each demo account (STUDENT, COUNSELOR, ADMIN) lands on its role home; a wrong password shows only "Email or password is incorrect."
- [ ] R1.3's criterion holds: an intercepted 429 shows the throttle copy and the submit button stays enabled.
- [ ] R1.8's criterion holds: a signed-in user opening `/signin` lands on their role home.
- [ ] R2.1's criterion holds: `/` redirects correctly for signed-out, STUDENT, COUNSELOR and ADMIN.
