# 05: Admin counselor views audit

**What to build:** Verify the Counselor views tab on `/admin/audit`: rows show the counselor name (falling back to `#id`), student `#id`, an Allowed/Denied badge and the local timestamp, newest first and paginated; the student-id filter sends `?studentId=`, rejects bad input and shows an empty state when there are no entries. The Denied badge stays a solid fill (D45). Run the existing admin-audit spec's counselor-views tests and the audit Vitest model tests, write any missing check, and fix the page where a check fails (D58). The Admin activity tab is phase 04's (R13) and is not checked here.

**Blocked by:** None (can start immediately)

**Covers:** R10.6

**Status:** `⬜` ready

- [ ] R10.6's criterion holds: after a counselor reads a seeded student's detail, a row shows the counselor's name, the student `#id`, an Allowed badge and the time in local time, newest first.
- [ ] A row whose counselor isn't in the admin counselor list shows `#id` in place of the name, and a denied read shows the Denied badge as a solid destructive fill.
- [ ] The student-id filter sends `?studentId=`; an id with no entries shows the empty state; non-numeric input is rejected and not sent.
- [ ] The table pages through entries with page controls.
- [ ] On a reset dev backend, the admin-audit counselor-views tests and the audit model tests pass.
