# 15: Admin student list

**What to build:** Identity gets the student status (`ACTIVE` / `PENDING_DELETION`) and `purgeAt` through a V40 migration (D94, D115). The `admin` module serves a paginated, searchable student list to the admin only (D93). The admin portal gets a Students sidebar item and a table with the debounced search kept in the URL.

**Blocked by:** None (can start immediately)

**Covers:** R41.1, R21.1

**Status:** `🔵` built, not verified (branch `phase/13-release-2-end-to-end`)

- [x] HTTP test: R41.1's criterion holds: name, email, signup date, status and `purgeAt`, paginated per N14.1, with `q` matching name or email case-insensitively
- [x] HTTP test: a student or counselor gets 403, anonymous 401
- [ ] R21.1's criterion holds by hand: the table shows every column with "Active", and the search is debounced and survives a reload via the URL
- [x] Vitest: the "Pending deletion: n days left" label from `purgeAt`
- [x] Backend tests, Vitest, typecheck and lint pass

_Unverified:_ the by-hand R21.1 screen check (table columns, debounced search surviving a reload via the URL) needs a local deployment, which can't run here.
