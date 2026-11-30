#!/usr/bin/env bash
# Lesson 21: isolated CI-only Docker Compose smoke test.
set -Eeuo pipefail

if [[ "${GITHUB_ACTIONS:-}" != "true" ]]; then
  echo 'Refusing to run outside GitHub Actions: this script removes its Compose volumes.' >&2
  exit 2
fi

cd "$(dirname "$0")/.."

# The secrets are generated for this single CI run; they are not deployment secrets.
export DB_PASSWORD="$(openssl rand -hex 24)"
export MYSQL_ROOT_PASSWORD="$(openssl rand -hex 24)"
export JWT_SECRET_BASE64="$(openssl rand -base64 32 | tr -d '\n')"

# Use a unique Compose project and a known loopback-only port configuration.
export COMPOSE_PROJECT_NAME="placement-ci-${GITHUB_RUN_ID:-local}-${GITHUB_RUN_ATTEMPT:-1}"

cleanup() {
  result=$?
  echo '=== Compose service status ==='
  docker compose ps || true
  echo '=== Last backend logs ==='
  docker compose logs --tail=100 backend || true
  echo '=== Last database logs ==='
  docker compose logs --tail=35 db || true
  echo '=== Last frontend logs ==='
  docker compose logs --tail=35 frontend || true
  # CI uses an isolated runner and unique project/volumes.
  docker compose down --volumes --remove-orphans || true
  exit "$result"
}
trap cleanup EXIT

# Verify required interpolation and compose syntax before building.
docker compose config --quiet

echo '=== Building and starting the complete stack ==='
docker compose up --detach --build --wait --wait-timeout 180

echo '=== Showing images built by Compose ==='
docker compose images

# Retry because application initialization and HTTP availability may lag container creation.
check_url() {
  local url="$1"
  for i in $(seq 1 45); do
    if curl --fail --silent --show-error --max-time 5 "$url" -o /tmp/placement-smoke-response 2>/dev/null; then
      cat /tmp/placement-smoke-response
      return 0
    fi
    sleep 4
  done
  echo "Timed out fetching $url" >&2
  return 1
}

echo '=== Backend health response ==='
check_url 'http://127.0.0.1:8080/api/health'
python3 -c 'import json; d=json.load(open("/tmp/placement-smoke-response")); assert d.get("status")=="UP", d'

echo '=== Nginx reverse proxy to backend ==='
check_url 'http://127.0.0.1:5173/api/health'
python3 -c 'import json; d=json.load(open("/tmp/placement-smoke-response")); assert d.get("status")=="UP", d'

echo '=== Public jobs endpoint, served through proxy ==='
check_url 'http://127.0.0.1:5173/api/jobs'
python3 -c 'import json; d=json.load(open("/tmp/placement-smoke-response")); assert isinstance(d,list), d'

echo '=== React entrypoint is HTML ==='
check_url 'http://127.0.0.1:5173/'
python3 -c 's=open("/tmp/placement-smoke-response").read().lower(); assert "<html" in s and "</html>" in s, s[:250]'

echo '=== Flyway baseline and index migration recorded ==='
# SQL query returns two rows on a fresh, correctly migrated database.
docker compose exec -T db sh -c \
  'mysql -N -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE" -e "SELECT COUNT(*) FROM flyway_schema_history WHERE success=1 AND version IN (1,2)"' \
  > /tmp/placement-flyway-count
cat /tmp/placement-flyway-count
[[ "$(tr -d '[:space:]' < /tmp/placement-flyway-count)" == '2' ]]

echo 'SUCCESS: Docker images built, stack started, APIs served, Flyway verified.'
