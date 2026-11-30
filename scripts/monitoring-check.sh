#!/usr/bin/env bash
# Inspect LOCAL monitoring endpoints; no destructive operations.
set -euo pipefail
command -v curl >/dev/null || { echo 'curl is required' >&2; exit 1; }
command -v python3 >/dev/null || { echo 'python3 is required' >&2; exit 1; }
for i in $(seq 1 30); do
  if curl -fsS --max-time 3 'http://127.0.0.1:9090/-/ready' >/dev/null; then break; fi
  sleep 2
done
curl -fsS 'http://127.0.0.1:9090/-/ready' >/dev/null
curl -fsS 'http://127.0.0.1:3000/api/health' | python3 -c 'import json,sys; j=json.load(sys.stdin); assert j.get("database")=="ok", j'
# Prometheus scrape target reports UP after backend and metric exporter are ready.
for i in $(seq 1 30); do
  data="$(curl -fsSG --data-urlencode 'query=up{job="campus-placement-backend"}' 'http://127.0.0.1:9090/api/v1/query')"
  if printf '%s' "$data" | python3 -c 'import json,sys; j=json.load(sys.stdin); assert j["status"]=="success"; assert any(v["value"][1]=="1" for v in j["data"]["result"])' 2>/dev/null; then
    echo 'OK: Grafana is healthy and Prometheus is scraping the backend.'
    exit 0
  fi
  sleep 2
done
echo 'ERROR: Prometheus target is not UP; check monitoring and backend logs.' >&2
exit 1
