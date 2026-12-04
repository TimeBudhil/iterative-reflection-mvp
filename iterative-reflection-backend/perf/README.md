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
   to the demo counselor, and an intake for every second student. That is 6,000 reflections, 30,000 answers.
3. Signs everyone in over HTTP (real sessions, CSRF cookie and header) and drives every endpoint the API serves (D30):
   feed (first call that picks a card, then stored card), experience, page viewed, reflect, edit, abandon, intake
   submit, **intake edit and dismiss**, reflection list and history, counselor dashboard (list at three page positions,
   detail for all students), admin metrics, audit and counselor list, **admin activity log**, **admin and public theme
   settings** (read, and save harbor then grove), plus sign-in. The write phase then runs the rest: **link and unlink**
   (each student unlinks, then links again by join code), **profile edit** (`PATCH /api/me`), **join-code rotate**,
   **signup** and **password change** (on freshly signed-up students whose sessions nothing else uses, because D23
   signs out the other sessions), and **counselor create and deactivate/reactivate** (only counselors it created). Reads
   run again afterwards, so a broken write phase shows up as an unexpected status.
4. Prints p50 / p95 / max per endpoint. Targets: p95 < 100 ms for `GET /api/feed/next`, p95 < 300 ms for every
   other endpoint. It also scans the controllers under `src/main/java` for every `@Get/Post/Put/Patch/DeleteMapping`
   route and fails with `MISSING ROW` if one has no row in the table, so new endpoints can't slip past the check.

## Results

Run 2026-12-03 at commit `0636a32`, on a developer laptop (macOS), client and server on the same machine, fresh H2 file
database, dev profile, default 300 students × 20 reflections, 4 concurrent client threads, app on `-Xmx512m` for the
whole run (`PORT=18103 perf/run-perf.sh`). Exit code 0; the app stayed up and its log has no out-of-memory error.

| Endpoint | n | p50 ms | p95 ms | max ms | target | result |
|---|---|---|---|---|---|---|
| DELETE /api/students/me/counselors/{id} | 50 | 0.9 | 4.4 | 4.5 | < 300 | PASS |
| GET /api/admin/activity | 20 | 1.0 | 1.4 | 3.3 | < 300 | PASS |
| GET /api/admin/audit | 20 | 0.6 | 1.6 | 2.4 | < 300 | PASS |
| GET /api/admin/counselors | 25 | 1.1 | 1.8 | 8.8 | < 300 | PASS |
| GET /api/admin/pilot-metrics | 25 | 22.4 | 26.9 | 33.5 | < 300 | PASS |
| GET /api/admin/settings/theme | 20 | 0.5 | 0.8 | 0.9 | < 300 | PASS |
| GET /api/careers/{id}/experience | 600 | 0.9 | 1.6 | 6.4 | < 300 | PASS |
| GET /api/careers/{id}/reflection/versions | 300 | 1.1 | 1.7 | 17.8 | < 300 | PASS |
| GET /api/counselor/me | 26 | 0.6 | 1.1 | 2.3 | < 300 | PASS |
| GET /api/counselor/students (last page) | 20 | 26.8 | 30.0 | 31.2 | < 300 | PASS |
| GET /api/counselor/students (page of 20) | 25 | 27.7 | 33.3 | 56.2 | < 300 | PASS |
| GET /api/counselor/students (size 100) | 20 | 27.0 | 31.8 | 35.6 | < 300 | PASS |
| GET /api/counselor/students/{id} | 300 | 1.7 | 3.5 | 16.3 | < 300 | PASS |
| GET /api/feed/next (after abandoning) | 100 | 1.0 | 4.0 | 4.4 | < 100 | PASS |
| GET /api/feed/next (after reflecting) | 100 | 1.2 | 1.8 | 2.2 | < 100 | PASS |
| GET /api/feed/next (card stored) | 900 | 1.4 | 1.9 | 5.4 | < 100 | PASS |
| GET /api/feed/next (first call, picks card) | 300 | 2.7 | 5.0 | 31.9 | < 100 | PASS |
| GET /api/intake | 600 | 0.8 | 1.4 | 9.9 | < 300 | PASS |
| GET /api/intake/questions | 600 | 0.7 | 1.3 | 10.8 | < 300 | PASS |
| GET /api/me | 650 | 0.8 | 1.6 | 5.4 | < 300 | PASS |
| GET /api/reflection-questions | 600 | 0.7 | 1.3 | 5.3 | < 300 | PASS |
| GET /api/settings/theme | 20 | 0.3 | 0.5 | 2.7 | < 300 | PASS |
| GET /api/students/me/counselors | 700 | 1.0 | 1.9 | 11.9 | < 300 | PASS |
| GET /api/students/me/reflections (page of 20) | 600 | 1.4 | 2.7 | 17.8 | < 300 | PASS |
| GET /api/students/me/reflections (size 100) | 600 | 1.2 | 2.1 | 5.7 | < 300 | PASS |
| PATCH /api/admin/counselors/{id} | 20 | 1.1 | 3.9 | 3.9 | < 300 | PASS |
| PATCH /api/me | 30 | 1.1 | 4.9 | 4.9 | < 300 | PASS |
| POST /api/admin/counselors | 10 | 56.6 | 61.7 | 61.7 | < 300 | PASS |
| POST /api/auth/signin (admin) | 1 | 57.1 | 57.1 | 57.1 | < 300 | PASS |
| POST /api/auth/signin (counselor) | 1 | 56.7 | 56.7 | 56.7 | < 300 | PASS |
| POST /api/auth/signin (signed-up student) | 10 | 55.8 | 56.2 | 56.2 | < 300 | PASS |
| POST /api/auth/signin (student) | 300 | 54.5 | 58.0 | 60.7 | < 300 | PASS |
| POST /api/auth/signup | 10 | 55.9 | 70.4 | 70.4 | < 300 | PASS |
| POST /api/careers/{id}/abandon | 100 | 1.0 | 1.7 | 5.7 | < 300 | PASS |
| POST /api/careers/{id}/pages/{n}/viewed | 400 | 0.7 | 1.2 | 4.4 | < 300 | PASS |
| POST /api/careers/{id}/reflection | 100 | 2.0 | 4.1 | 30.6 | < 300 | PASS |
| POST /api/counselor/me/join-code/rotate | 1 | 2.0 | 2.0 | 2.0 | < 300 | PASS |
| POST /api/intake | 40 | 1.2 | 9.7 | 9.7 | < 300 | PASS |
| POST /api/intake/dismiss | 20 | 0.6 | 1.7 | 1.8 | < 300 | PASS |
| POST /api/students/me/counselors | 50 | 1.1 | 4.6 | 4.6 | < 300 | PASS |
| PUT /api/admin/settings/theme | 2 | 4.1 | 36.0 | 36.0 | < 300 | PASS |
| PUT /api/careers/{id}/reflection | 100 | 1.9 | 2.9 | 7.8 | < 300 | PASS |
| PUT /api/intake | 40 | 1.2 | 5.5 | 5.5 | < 300 | PASS |
| PUT /api/me/password | 10 | 110.9 | 114.2 | 114.2 | < 300 | PASS |

All targets met with no production changes. Worst p95 outside the feed is `PUT /api/me/password` (114.2 ms, BCrypt);
worst `GET /api/feed/next` p95 is 5.0 ms. Sign-in, signup, password change and counselor create are dominated by
BCrypt (about 55 to 110 ms each, by design). The slowest read is the counselor student list (about 30 ms p95).

## Caveats

- H2 on the same host removes network latency to the database; re-run against Postgres (`DB_URL` style
  `spring.datasource.url` override in `run-perf.sh`) before trusting absolute numbers for production hardware.
- Everything runs the dev profile (demo seed on, springdoc on); the perf students reuse the demo student's BCrypt
  hash.
- The write phase mutates data (reflects, abandons, intakes); each run starts from a fresh database.
