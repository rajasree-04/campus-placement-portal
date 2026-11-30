# P1 Placement Portal — Incident Response Runbook (Lesson 25)

## Boundaries and safety
This monitoring deployment is for a demo/staging setup. It shows alerts in Prometheus and Alertmanager but **does not send email, chat, pager or webhook notifications**. Monitoring interfaces bind to `127.0.0.1` and must never be exposed publicly without additional authentication. Never use student records, secrets or resume contents as metric labels or in screenshots.

## Basic triage (first 5 minutes)
1. Confirm the incident and record UTC timestamp, affected routes, symptoms and detection source. Avoid recording tokens or personal data.
2. Check `http://localhost:9090/alerts`, `http://localhost:9093`, and Grafana (`http://localhost:3000`). For remote servers, use a protected SSH tunnel.
3. Check service status using `docker compose -f compose.yaml -f compose.monitoring.yaml ps` (use production Compose files only when applicable).
4. Inspect recent, *redacted* backend, Prometheus and Alertmanager logs with `docker compose ... logs --tail=100 backend prometheus alertmanager`.
5. Verify backend health through the public reverse-proxy path (`/api/health`) and inspect Prometheus `up{job="campus-placement-backend"}`. A scrape failure is not always a full-site outage.
6. Determine impact, assign an incident owner and communicate a short factual update. Do not promise a resolution time that is not supported.

## Severity guidelines (illustrative)
- **Critical:** Backend scrape unavailable for >=2 min. Confirm actual user impact. Escalate immediately if backend is inaccessible.
- **Warning:** >5% HTTP 5xx ratio for 5 minutes *with >=30 requests in 5 minutes*. Check top routes, errors and MySQL reachability.
- **Warning:** p95 request time >1 second for 10 minutes *with >=30 requests in 5 minutes*. Check recent releases, DB response times and JVM pressure.
- **Warning:** JVM heap >85% of configured heap for 10 minutes. Review GC and allocation trends; not by itself proof of a memory leak.

## Investigation and recovery
- Correlate symptoms with recent commits, image digests, configuration changes and Flyway migration history.
- Review backend logs without exposing personal data.
- Confirm MySQL access and managed-database health; do not reset DB volumes as an incident workaround.
- If a recent release is implicated, follow the documented application rollback and verify DB schema compatibility before changing images.
- For a real incident, notify the appropriate human owner through an approved out-of-band channel; the demo receiver sends no notifications.
- Verify recovery with `/api/health`, `/api/jobs`, Prometheus target UP, alert resolution, and focused user-journey tests.

## Post-incident review
Record timeline, customer impact, root cause (if known), detection gaps, mitigations, follow-up owner, action items, and which metrics/alerts need calibration. Document facts and unknowns separately.

## SLI and SLO examples, not commitments
- **Availability SLI:** percentage of successful HTTP requests (clearly define which paths/status codes count; exclude expected 4xx).
- **Latency SLI:** percentage of eligible requests faster than 1 second.
- **Illustrative SLO:** 99.5% successful eligible requests over rolling 30 days. This is a learning target, not a measured result.
- **Error budget:** 0.5% of eligible requests over the defined period; a request-weighted target is different from minute-based uptime.
- Real SLOs require reliable traffic, customer-impact definitions, exclusions, retention, expected operating hours and a responsible owner. No SLO alert/burn-rate alert is claimed in Lesson 25.
