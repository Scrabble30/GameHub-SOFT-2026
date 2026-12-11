# Stress & Performance Testing (Task 9)

## Tool & Environment

- **Load generator:** Apache JMeter 5.6.3, run headless (non-GUI / CLI mode)
- **System under test:** GameHub Spring Boot app on `localhost:8080` with MySQL, running on the same machine as JMeter
- **Test plan:** `jmeter/gamehub-stress-performance.jmx` — four Ultimate Thread Groups, one enabled per run
- **Caveat:** JMeter, the app, and MySQL share one machine, so results reflect that setup (no distributed load generation). This is documented as a limitation, not a flaw.

## Test Scenario (identical in every test)

Each virtual user loops through three public GET endpoints (no authentication required):

1. `GET /api/mysql/players/lookup?nickname=Frost` — single-row lookup
2. `GET /api/mysql/players/1/statistics` — per-player aggregation
3. `GET /api/mysql/tickets/offers` — join across tournaments/matches

- **Think time:** Gaussian Random Timer, 2000ms ± 500ms before each request (~0.5 req/s per virtual user)
- **Assertions:** HTTP 200 on every sampler; the lookup response must contain `"Frost"`
- **Pass criteria agreed for all tests:** error rate < 1%, p95 < 2000ms

### Excluded endpoint

`GET /api/mysql/currency/quote` was deliberately **excluded**: it proxies
`https://api.frankfurter.dev` on *every* request (the configured 1-hour cache is not
implemented in the code), so stressing it would load a third-party service and
measure the wrong system.

## Test Profiles

| Test | Virtual users | Schedule | Duration |
|---|---|---|---|
| Baseline | 1 | 2 min hold | ~2 min |
| Load | 20 | ramp-up 60s, hold 300s | ~6 min |
| Stress | 40 → 200 (+40 every minute) | staircase, 90s at peak | ~6 min |
| Spike | 5 → 80 in 5s | burst held 60s, then decay back to 5 | ~3.5 min |

## Results

All four runs completed with **0 errors** (every sample HTTP 200, all assertions passed).

| Test | Samples | Throughput (avg / peak) | Lookup avg / p95 | Statistics avg / p95 | Offers avg / p95 | Max latency |
|---|---|---|---|---|---|---|
| Baseline | 62 | 0.5 / 0.5 req/s | 6 / 7 ms | 7 / 9 ms | 5 / 6 ms | 30 ms |
| Load | 3,300 | 9 / 10 req/s | 3 / 4 ms | 6 / 7 ms | 4 / 5 ms | 31 ms |
| Stress | 21,852 | 63 / 99 req/s | 3 / 3 ms | 5 / 7 ms | 4 / 5 ms | 35 ms |
| Spike | 2,916 | 14 / 39 req/s | 3 / 4 ms | 6 / 7 ms | 4 / 5 ms | 30 ms |

APDEX: 1.000 for all tests — every response is far below the 500ms satisfaction threshold.

## Findings

- **No breaking point found up to 200 concurrent users (~100 req/s).** Response times
  stayed flat (3–7ms average, ≤35ms maximum) across the whole stress staircase, and the
  error rate stayed at 0%. All tests passed the agreed pass criteria.
- **Load test:** latency stable across the full 5-minute hold — no drift, no degradation.
- **Spike:** a 16× sudden increase (5 → 80 users in 5s) was absorbed with no errors and
  no measurable latency impact; the system recovered immediately when the burst ended.
- **Database pool:** the default HikariCP pool (10 connections) did not become a
  bottleneck, because these are trivial single-row/join reads (~5ms) that release
  connections quickly.

## Screenshots

Each image is the JMeter HTML dashboard for one test. The `statistics` image shows the
APDEX value, the PASS/FAIL summary, and the full metrics table; the graph images show
latency and active threads over the run.

### Baseline (1 user, 2 min)

![Baseline statistics](screenshots/baseline/01-statistics.png)

One user with ~2 s think time produces ~0.5 req/s, so a 2-minute run gives ~62 samples.
All completed in single-digit ms (avg 5–7 ms, 0 errors), hence APDEX 1.000 — the reference
point the other tests are compared against.

![Baseline response times](screenshots/baseline/02-response-times.png)

All three endpoints stay under 10 ms. Lookup starts a bit higher (~8 ms) and settles to
~4 ms as the app/DB warms up; nothing degrades.

### Load (20 users)

![Load statistics](screenshots/load/01-statistics.png)

3,300 samples, 0 errors, ~9 req/s; average response times 4–6 ms.

![Load response times](screenshots/load/02-response-times.png)

All three endpoints trend gently downward during the 5-minute hold (warm-up) but remain in
the low single-digit ms — stable, with no degradation.

### Stress (40 → 200 users)

![Stress statistics](screenshots/stress/01-statistics.png)

21,852 samples, 0 errors; peak ~99 req/s; max latency 35 ms.

![Stress response times](screenshots/stress/02-response-times.png)

Response times are essentially flat while the load climbs — they drift down by only ~1–2 ms,
i.e. no degradation across the staircase.

![Stress active threads](screenshots/stress/03-active-threads.png)

The 40→200 staircase: threads climb in steps, hold at the peak, then wind down. (This chart
shows load only; the flat latency and 0 errors come from the images and data above.)

### Spike (5 → 80 users)

![Spike statistics](screenshots/spike/01-statistics.png)

2,916 samples, 0 errors.

![Spike response times](screenshots/spike/02-response-times.png)

At the burst, lookup spikes briefly (~13 ms) then immediately drops back to ~3 ms; the other
endpoints stay flat. No sustained impact.

![Spike active threads](screenshots/spike/03-active-threads.png)

The sharp burst (5→~80), a 60 s hold, then decay back to 5. (This chart shows load only; the
0-error result comes from the images and data above.)

## Reproduction

Raw output (`jmeter/results/*.jtl` and HTML dashboards) is gitignored — machine-
specific and regenerable. To reproduce a run:

1. Open `jmeter/gamehub-stress-performance.jmx` in Apache JMeter (any 5.x).
2. Enable **exactly one** thread group (right-click the group → toggle enabled/disabled)
   and save the plan.
3. Run headless from the repo root, using JMeter's `bin` directory (on Windows use
   `jmeter.bat`):

```bash
jmeter -n -t "jmeter/gamehub-stress-performance.jmx" \
  -l "jmeter/results/<name>.jtl" -e -o "jmeter/results/<name>-report"
```

Use `<name>` = `baseline`, `load`, `stress`, or `spike`.

If dashboard generation aborts with an unresolved `apdex_..._threshold` placeholder,
append `-Jjmeter.reportgenerator.apdex_satisfied_threshold=500
-Jjmeter.reportgenerator.apdex_tolerated_threshold=1500` to the command.

## Artifacts

- `doc/jmeter/screenshots/` — dashboard screenshots per test (statistics table, active
  threads over time, response times over time)
- `jmeter/gamehub-stress-performance.jmx` — the test plan