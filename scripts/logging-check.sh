#!/usr/bin/env bash
set -euo pipefail
command -v curl >/dev/null || { echo 'curl required' >&2; exit 1; }
command -v python3 >/dev/null || { echo 'python3 required' >&2; exit 1; }
: "${GRAFANA_ADMIN_PASSWORD:?Export Grafana admin password from local .env for this check}"
base='http://127.0.0.1:5173'
headers="$(mktemp)"
trap 'rm -f "$headers"' EXIT
curl -fsS -D "$headers" -o /dev/null "$base/api/jobs"
id="$(grep -i '^x-request-id:' "$headers" | tr -d '' | awk '{print $2}' | tail -1)"
python3 - "$id" <<'PYTEST'
import sys, uuid
uuid.UUID(sys.argv[1]); print('OK: server-generated X-Request-ID:',sys.argv[1])
PYTEST
# Query through Grafana's localhost-bound datasource proxy rather than exposing Loki.
query='{app="campus-placement-portal",stream="request-summary"} |= "'"$id"'"'
for i in $(seq 1 25); do
  data="$(curl -fsSG -u "admin:${GRAFANA_ADMIN_PASSWORD}"     --data-urlencode "query=$query"     --data-urlencode 'limit=20'     'http://127.0.0.1:3000/api/datasources/proxy/uid/campus-loki/loki/api/v1/query_range')"
  if printf '%s' "$data" | python3 -c 'import json,sys; d=json.load(sys.stdin); assert d.get("status")=="success" and d["data"]["result"]' 2>/dev/null; then
    echo 'OK: request ID is searchable in Loki via Grafana.'; exit 0
  fi
  sleep 2
done
echo 'Request ID not found in Loki. Inspect fluent-bit, loki, backend logs.' >&2
exit 1
