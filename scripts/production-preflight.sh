#!/usr/bin/env bash
# Static checks only. Does not connect to the DB or change running containers.
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ ! -f deploy/.env.production ]]; then
  echo 'Create deploy/.env.production from deploy/.env.production.example' >&2
  exit 1
fi
set -a
# shellcheck disable=SC1091
source deploy/.env.production
set +a
for key in BACKEND_IMAGE FRONTEND_IMAGE BACKEND_DIGEST FRONTEND_DIGEST APP_DOMAIN DATABASE_JDBC_URL DB_USERNAME DB_PASSWORD JWT_SECRET_BASE64; do
  [[ -n "${!key:-}" ]] || { echo "Missing $key" >&2; exit 1; }
done
for key in BACKEND_DIGEST FRONTEND_DIGEST; do
  [[ "${!key}" =~ ^sha256:[0-9a-f]{64}$ ]] || { echo "Invalid $key" >&2; exit 1; }
done
[[ "$BACKEND_IMAGE" =~ ^ghcr\.io/[a-z0-9._/-]+$ ]] || { echo 'Invalid BACKEND_IMAGE' >&2; exit 1; }
[[ "$FRONTEND_IMAGE" =~ ^ghcr\.io/[a-z0-9._/-]+$ ]] || { echo 'Invalid FRONTEND_IMAGE' >&2; exit 1; }
[[ "$APP_DOMAIN" != *example* ]] || { echo 'Replace example APP_DOMAIN' >&2; exit 1; }
[[ "$DATABASE_JDBC_URL" == jdbc:mysql://* ]] || { echo 'Expected a MySQL JDBC URL' >&2; exit 1; }
[[ "$DB_PASSWORD" != REPLACE* && "$JWT_SECRET_BASE64" != REPLACE* ]] || { echo 'Replace placeholder credentials' >&2; exit 1; }
# Avoid printing docker compose config: it includes expanded credentials.
docker compose --env-file deploy/.env.production -f compose.prod.yaml config --quiet
echo 'Preflight passed: variables, image digests and Compose syntax verified.'
echo 'NOT verified: DB connectivity, TLS certificates, security readiness or backups.'
