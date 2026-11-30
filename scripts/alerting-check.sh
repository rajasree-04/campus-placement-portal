#!/usr/bin/env bash
# Non-destructive health/configuration check. No alert notifications sent.
set -euo pipefail
command -v curl >/dev/null || { echo 'curl is required' >&2; exit 1; }
command -v python3 >/dev/null || { echo 'python3 is required' >&2; exit 1; }
for i in $(seq 1 30); do
  if curl -fsS --max-time 3 'http://127.0.0.1:9090/-/ready' >/dev/null && \
     curl -fsS --max-time 3 'http://127.0.0.1:9093/-/ready' >/dev/null; then break; fi
  sleep 2
done
curl -fsS 'http://127.0.0.1:9090/-/ready' >/dev/null
curl -fsS 'http://127.0.0.1:9093/-/ready' >/dev/null
curl -fsS 'http://127.0.0.1:9090/api/v1/rules?type=alert' | python3 -c '
import json,sys
p=json.load(sys.stdin)
assert p["status"] == "success", p
rules=[r for group in p["data"]["groups"] for r in group["rules"] if r.get("type")=="alerting"]
names={r["name"] for r in rules}
required={"BackendUnavailable","ElevatedServerErrorRatio","HighP95Latency","HighJvmHeapPressure"}
assert required <= names, (required-names,names)
print("OK: all four Prometheus alert rules are loaded")
'
curl -fsS 'http://127.0.0.1:9093/api/v2/status' | python3 -c '
import json,sys
p=json.load(sys.stdin)
assert "config" in p, p
assert "local-only" in str(p["config"]), "Expected demonstration receiver is missing"
print("OK: Alertmanager is reachable and local-only receiver configured")
'
echo 'OK: rules and Alertmanager accessible; does NOT prove alerts fired or external delivery.'
