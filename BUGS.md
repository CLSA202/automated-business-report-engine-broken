# Intentional Bugs — Scoped Broken Version

App compiles and starts normally. All bugs are subtle runtime failures.
Failure categories: **Wrong status codes · Missing/renamed endpoints · Wrong JSON field names**

---

| # | Endpoint | Category | Expected | Actual |
|---|----------|----------|----------|--------|
| 1 | `GET /api/reports` | Wrong JSON field name | `{ "reports": [...] }` | `{ "report": [...] }` — singular key |
| 2 | `POST /api/reports` | Wrong status code | `201` for new reports | Always `200` |
| 3 | `POST /api/reports/run` | Wrong JSON field name | `{ "jobId": "..." }` | `{ "job_id": "..." }` — snake_case |
| 4 | `GET /api/reports/jobs/{id}` | Missing/renamed endpoint | Path `/jobs/{id}` → 200 | Mapped to `/job/{id}` (singular) → 404 |
| 5 | `GET /api/reports/schedule` | Wrong status code | `200` with body | `204 No Content` — body missing |

### Key evaluator flows this breaks

- **Report creation flow**: `POST /api/reports` with `reportId: "monthly_summary"` succeeds (report saved),
  but returns `200` instead of `201` — status code assertion fails.

- **Run + poll flow**: `POST /api/reports/run` returns `202` but body has `job_id` not `jobId`.
  If your evaluator parses `response.jobId` it gets `undefined`, then
  `GET /api/reports/jobs/undefined` → 404, breaking the entire poll loop.

- **Job status lookup**: Even if the evaluator hardcodes a job ID, `GET /api/reports/jobs/{id}`
  returns 404 because the handler is on `/job/{id}`.

- **Schedule check**: `GET /api/reports/schedule` returns `204` — HTTP 200 assertion fails,
  and any body/schema check also fails.

- **List reports**: `GET /api/reports` returns 200 but `response.reports` is `undefined`
  (key is `report`), so array-presence check fails.
