#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
[[ -f deploy/.env.production ]] || { echo 'Missing deploy/.env.production' >&2; exit 1; }
set -a
# shellcheck disable=SC1091
source deploy/.env.production
set +a
[[ -n "${APP_DOMAIN:-}" ]] || { echo 'Missing APP_DOMAIN' >&2; exit 1; }
base="https://${APP_DOMAIN}"
# curl --fail ensures non-2xx responses fail the check; jq validates payloads.
curl -fsS --retry 5 --retry-delay 2 "${base}/api/health" | jq -e '.status == "UP"' > /dev/null
curl -fsS --retry 5 --retry-delay 2 "${base}/api/jobs" | jq -e 'type == "array"' > /dev/null
curl -fsS --retry 5 --retry-delay 2 "${base}/" | grep -qi '<html'
echo 'HTTPS smoke checks passed (health, jobs JSON, HTML).'
echo 'Not equivalent to authenticated or end-to-end testing.'
