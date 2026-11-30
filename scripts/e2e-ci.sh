#!/usr/bin/env bash
# Isolated GitHub Actions ONLY. Intentionally removes ephemeral containers and volumes.
set -Eeuo pipefail
if [[ "${GITHUB_ACTIONS:-}" != "true" ]]; then
  echo 'Refusing local execution: CI script destroys its disposable Compose volumes.' >&2
  exit 2
fi
cd "$(dirname "$0")/.."
export DB_PASSWORD="$(openssl rand -hex 24)"
export MYSQL_ROOT_PASSWORD="$(openssl rand -hex 24)"
export JWT_SECRET_BASE64="$(openssl rand -base64 32 | tr -d '\n')"
export E2E_OFFICER_EMAIL="officer-$(openssl rand -hex 6)@example.test"
export E2E_OFFICER_PASSWORD="$(openssl rand -hex 20)A1!"
export COMPOSE_PROJECT_NAME="placement-e2e-${GITHUB_RUN_ID:-local}-${GITHUB_RUN_ATTEMPT:-1}"
export PLAYWRIGHT_BASE_URL='http://127.0.0.1:5173'
compose=(docker compose -f compose.yaml -f compose.e2e.yaml)
cleanup(){
  result=$?
  if (( result != 0 )); then
    "${compose[@]}" ps || true
    "${compose[@]}" logs --tail=100 backend frontend db || true
  fi
  "${compose[@]}" down --volumes --remove-orphans || true
  exit "$result"
}
trap cleanup EXIT
"${compose[@]}" config --quiet
"${compose[@]}" up -d --build --wait --wait-timeout 180
for i in $(seq 1 60); do
  if curl -fsS --max-time 5 "$PLAYWRIGHT_BASE_URL/api/health" >/dev/null 2>&1; then break; fi
  if (( i == 60 )); then echo 'Timed out waiting for backend via Nginx' >&2; exit 1; fi
  sleep 3
done
cd frontend
npm run test:e2e
