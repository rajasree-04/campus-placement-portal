# Request troubleshooting runbook

1. Obtain the response's `X-Request-ID`. Do not ask for passwords, access tokens, or resume files.
2. In Grafana Explore select Loki and search:
   `{app="campus-placement-portal", stream="request-summary"} |= "UUID-HERE"`
3. Inspect safe numeric status and duration plus the HTTP method; the request path and personal details are deliberately excluded.
4. Correlate with timeframe, Prometheus metrics (`http_server_requests_seconds_count`, 5xx alerts), and locally protected backend console logs if authorized.
5. Do not paste private user data into bug trackers or chat. Record the request ID, redacted symptoms, timeframe, root cause, resolution and verification.
6. Check `docker compose -f compose.yaml -f compose.monitoring.yaml logs fluent-bit loki` if logs are missing.
7. Never expose Loki port 3100 or mount the Docker socket in the collector.

Expected source records: JSONL lines such as:
`{"timestamp":"2026-11-27T10:00:00.000Z","level":"INFO","event":"request_completed","request_id":"<uuid>","message":"method=GET status=200 duration_ms=3"}`
