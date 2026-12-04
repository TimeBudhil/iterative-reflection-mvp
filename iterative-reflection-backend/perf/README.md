# Performance check (N1, N6.1)

A run-by-hand latency check. It is **not** part of `./mvnw verify` or CI: it lives outside `src/` and is only
started by `perf/run-perf.sh`.

## Run it

```
cd iterative-reflection-backend
perf/run-perf.sh            # 300 students, 4 client threads
perf/run-perf.sh 300 8      # other student count / client concurrency
PORT=18102 perf/run-perf.sh 12 2   # small, quick smoke run on another port
```

Needs JDK 25+ (`java` on the PATH), `curl`, `unzip`. Environment: `PORT` (default 18080), `HEAP` (default
`-Xmx512m`). Takes about 2 minutes. Exit code 0 only if every p95 target is met, no request returned an
unexpected status and every route has a row; the table is also saved to `target/perf/results.txt` (app log: `target/perf/app.log`).

What it does:

1. `./mvnw package -DskipTests`, then starts the jar with `-Xmx512m` (dev profile: seed careers, demo accounts) on a
   fresh file-based H2 database (`AUTO_SERVER`, so the script can reach the same database as the app).
2. `PerfCheck.java` seeds, with plain SQL, on top of the 27 seed careers: 300 students (password `demo`), each with
   20 reflections (1 version and 5 answers each), page progress, 2 abandoned careers, affinity contributions, a link
   to the demo counselor, and an intake for every second student. That is 6,000 reflections, 30,000 answers. Every
   student is also explore-unlocked and has 2 swiped careers (with their affinity nudges), leaving 3 unswiped careers
   in each deck so the explore deck is never exhausted (N1.3).
3. Signs everyone in over HTTP (real sessions, CSRF cookie and header) and drives every endpoint the app's controllers serve (D30; Spring Security's `POST /api/auth/signout` is not a controller route and isn't measured):
   feed (first call that picks a card, then stored card), **explore** (`GET /api/explore/next`, swipe, re-swipe, undo, swipe
   again; at most one more career is swiped per student), experience, page viewed, reflect, edit, abandon, intake
   submit, **intake edit and dismiss**, reflection list and history, counselor dashboard (list at three page positions,
   detail for all students), admin metrics, audit and counselor list, **admin activity log**, **admin and public theme
   settings** (read, and save harbor then grove), plus sign-in. The write phase then runs the rest: **link and unlink**
   (each student unlinks, then links again by join code), **profile edit** (`PATCH /api/me`), **join-code rotate**,
   **signup** and **password change** (on freshly signed-up students whose sessions nothing else uses, because D23
   signs out the other sessions), and **counselor create and deactivate/reactivate** (only counselors it created). Reads
   run again afterwards, so a broken write phase shows up as an unexpected status.
4. Prints p50 / p95 / max per endpoint. Targets: p95 < 100 ms for `GET /api/feed/next`, `GET /api/explore/next` and the swipe (N1.2, N1.3), p95 < 300 ms for every
   other endpoint. It also scans the controllers under `src/main/java` for every `@Get/Post/Put/Patch/DeleteMapping`
   route and fails with `MISSING ROW` if one has no row in the table, so new endpoints can't slip past the check. The scan reads
   `value=` and `path=`, several paths, extra attributes, a class-level `@RequestMapping` prefix and
   `@RequestMapping(method=...)`; a path that is not a string literal (a constant) is reported as missing, and the run
   stops if the directory yields no routes. `java perf/PerfCheck.java --self-test` checks the scan against fixture sources.

## Results

Run 2026-12-04 at commit `69adf04` plus the explore perf rows (phase 03 task 08), on a developer laptop (macOS), client and
server on the same machine, fresh H2 file database, dev profile, default 300 students x 20 reflections (all
explore-unlocked, 2 swipes each), 4 concurrent client threads, app on `-Xmx512m` for the whole run
(`PORT=8108 perf/run-perf.sh`). Exit code 0, no MISSING ROW, no unexpected status; the app log has no out-of-memory error.
Earlier run (2026-12-03, `bf8d275`, before explore): worst p95 114.0 ms, worst feed p95 5.3 ms, also passing.

| Endpoint | n | p50 ms | p95 ms | max ms | target | result |
|---|---|---|---|---|---|---|
| DELETE /api/explore/swipes/last | 300 | 0.7 | 1.4 | 4.2 | < 300 | PASS |
| DELETE /api/students/me/counselors/{id} | 50 | 0.8 | 4.0 | 4.1 | < 300 | PASS |
| GET /api/admin/activity | 20 | 1.3 | 1.7 | 3.3 | < 300 | PASS |
| GET /api/admin/audit | 20 | 0.7 | 1.4 | 2.9 | < 300 | PASS |
| GET /api/admin/counselors | 25 | 1.3 | 1.8 | 9.7 | < 300 | PASS |
| GET /api/admin/pilot-metrics | 25 | 49.0 | 52.4 | 62.6 | < 300 | PASS |
| GET /api/admin/settings/theme | 20 | 0.5 | 0.9 | 1.0 | < 300 | PASS |
| GET /api/careers/{id}/experience | 600 | 0.7 | 1.2 | 10.5 | < 300 | PASS |
| GET /api/careers/{id}/reflection/versions | 300 | 0.9 | 1.5 | 17.3 | < 300 | PASS |
| GET /api/counselor/me | 26 | 0.6 | 0.8 | 2.3 | < 300 | PASS |
| GET /api/counselor/students (last page) | 20 | 33.5 | 35.4 | 36.5 | < 300 | PASS |
| GET /api/counselor/students (page of 20) | 25 | 34.0 | 36.9 | 57.2 | < 300 | PASS |
| GET /api/counselor/students (size 100) | 20 | 33.9 | 36.8 | 38.2 | < 300 | PASS |
| GET /api/counselor/students/{id} | 300 | 1.5 | 3.3 | 11.1 | < 300 | PASS |
| GET /api/explore/next | 900 | 1.1 | 1.9 | 8.7 | < 100 | PASS |
| GET /api/feed/next (after abandoning) | 100 | 0.9 | 1.4 | 1.7 | < 100 | PASS |
| GET /api/feed/next (after reflecting) | 100 | 1.3 | 1.7 | 2.2 | < 100 | PASS |
| GET /api/feed/next (card stored) | 1200 | 1.2 | 2.0 | 13.7 | < 100 | PASS |
| GET /api/feed/next (first call, picks card) | 300 | 2.7 | 6.0 | 27.1 | < 100 | PASS |
| GET /api/intake | 600 | 0.6 | 1.1 | 10.0 | < 300 | PASS |
| GET /api/intake/questions | 600 | 0.5 | 1.0 | 2.6 | < 300 | PASS |
| GET /api/me | 650 | 0.8 | 1.4 | 10.8 | < 300 | PASS |
| GET /api/reflection-questions | 600 | 0.5 | 0.9 | 6.1 | < 300 | PASS |
| GET /api/settings/theme | 20 | 0.3 | 0.5 | 2.8 | < 300 | PASS |
| GET /api/students/me/counselors | 700 | 0.8 | 1.6 | 11.1 | < 300 | PASS |
| GET /api/students/me/reflections (page of 20) | 600 | 1.1 | 1.9 | 12.7 | < 300 | PASS |
| GET /api/students/me/reflections (size 100) | 600 | 0.9 | 1.7 | 4.8 | < 300 | PASS |
| PATCH /api/admin/counselors/{id} | 20 | 1.1 | 4.0 | 4.0 | < 300 | PASS |
| PATCH /api/me | 30 | 1.3 | 5.7 | 5.7 | < 300 | PASS |
| POST /api/admin/counselors | 10 | 56.1 | 62.0 | 62.0 | < 300 | PASS |
| POST /api/auth/signin (admin) | 1 | 56.5 | 56.5 | 56.5 | < 300 | PASS |
| POST /api/auth/signin (counselor) | 1 | 56.3 | 56.3 | 56.3 | < 300 | PASS |
| POST /api/auth/signin (signed-up student) | 10 | 55.9 | 56.3 | 56.3 | < 300 | PASS |
| POST /api/auth/signin (student) | 300 | 55.3 | 57.7 | 71.2 | < 300 | PASS |
| POST /api/auth/signup | 10 | 56.8 | 69.2 | 69.2 | < 300 | PASS |
| POST /api/careers/{id}/abandon | 100 | 0.6 | 2.5 | 3.7 | < 300 | PASS |
| POST /api/careers/{id}/pages/{n}/viewed | 400 | 0.6 | 1.0 | 3.6 | < 300 | PASS |
| POST /api/careers/{id}/reflection | 100 | 1.8 | 6.3 | 23.5 | < 300 | PASS |
| POST /api/counselor/me/join-code/rotate | 1 | 1.9 | 1.9 | 1.9 | < 300 | PASS |
| POST /api/explore/{careerId}/swipe | 900 | 1.0 | 1.9 | 16.4 | < 100 | PASS |
| POST /api/intake | 40 | 1.3 | 10.4 | 10.4 | < 300 | PASS |
| POST /api/intake/dismiss | 20 | 0.5 | 1.1 | 1.1 | < 300 | PASS |
| POST /api/students/me/counselors | 50 | 1.0 | 4.6 | 4.6 | < 300 | PASS |
| PUT /api/admin/settings/theme | 2 | 3.6 | 36.8 | 36.8 | < 300 | PASS |
| PUT /api/careers/{id}/reflection | 100 | 1.9 | 3.4 | 8.7 | < 300 | PASS |
| PUT /api/intake | 40 | 1.2 | 5.4 | 5.4 | < 300 | PASS |
| PUT /api/me/password | 10 | 111.5 | 115.1 | 115.1 | < 300 | PASS |

All targets met. Explore: `GET /api/explore/next` p95 1.9 ms and the swipe p95 1.9 ms (< 100 ms, N1.3), undo p95 1.4 ms;
`GET /api/feed/next` stays at most 6.0 ms p95 (first call, picks card) with the lock check. Worst p95 outside the feed is
`PUT /api/me/password` (115.1 ms, BCrypt). Sign-in, signup, password change and counselor create are dominated by
BCrypt (about 55 to 110 ms each, by design). The slowest read is the counselor student list (about 30 ms p95).

## Caveats

- H2 on the same host removes network latency to the database; re-run against Postgres (`DB_URL` style
  `spring.datasource.url` override in `run-perf.sh`) before trusting absolute numbers for production hardware.
- Everything runs the dev profile (demo seed on, springdoc on); the perf students reuse the demo student's BCrypt
  hash.
- The write phase mutates data (reflects, abandons, intakes); each run starts from a fresh database.
