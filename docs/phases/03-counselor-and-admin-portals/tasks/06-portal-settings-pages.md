# 06: Counselor and admin settings

**What to build:** Verify that `/counselor/settings` and `/admin/settings` render the shared Profile and Password cards and that they work on those two routes: a profile change saves and shows, and the password card is reachable. The cards' own behaviour (R8.2–R8.3) is verified in phase 02; this slice checks only that they are wired on the portal routes. Run the existing settings spec for the counselor and admin roles, write any missing check, and fix the pages where a check fails (D58). The admin theme card (R13) is phase 04's.

**Blocked by:** None (can start immediately)

**Covers:** R9.6, R10.7

**Status:** `⬜` ready

- [ ] R9.6's criterion holds: `/counselor/settings` shows the Profile and Password cards, reachable by their anchors, with the email shown read-only.
- [ ] A display-name change on `/counselor/settings` saves and shows in the user menu without a reload.
- [ ] R10.7's criterion holds: `/admin/settings` shows the Profile and Password cards, reachable by their anchors, with the email shown read-only.
- [ ] On a reset dev backend, the settings spec passes for the counselor and admin roles.
