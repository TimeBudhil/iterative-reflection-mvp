# 17: Purge job

**What to build:** The `admin` module's purge job hard-deletes every student past `purgeAt`. For each student, in one transaction, it calls a delete-student-data operation on each owning module's public API, has counselor replace the student in their audit rows with the deleted-student placeholder, then deletes the user (D122). It logs one system-attributed activity row per student. In this phase the job is called directly; nothing schedules it (D117).

**Blocked by:** 16

**Covers:** R41.4, R41.5 [purged], R21.4 [deleted label], N9.5

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end-t17`)

_Found in the e2e run (2026-12-09, moved from phase 13):_ not testable: nothing triggers the purge (D117), and the "Deleted student #id (automatic)" label was never built on the frontend.

- [x] HTTP test: R41.4's criterion holds: past `purgeAt` the user, reflections and history, affinity, intake, swipes, abandons, page progress and links are gone, and audit rows show the placeholder
- [x] HTTP test: a student before `purgeAt` and an active student are untouched
- [x] HTTP test (N9.5): a second run purges nothing extra; a forced failure mid-student leaves that student whole, and the next run purges them
- [x] HTTP test: a `STUDENT_PURGED` row attributed to the system carries only the student id
- [ ] R21.4 [deleted] holds by hand: the activity tab shows "Deleted student #id (automatic)"
- [x] Backend tests pass

_Unverified:_ R21.4 [deleted] by hand: left for the user's end-to-end check (the API returns the `STUDENT_PURGED` row with no admin name; the frontend label "Deleted student #id (automatic)" is not built or checked here).
