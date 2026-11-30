#!/usr/bin/env bash
# Runs official promtool validation in a temporary Docker container; does not touch application volumes.
set -euo pipefail
command -v docker >/dev/null || { echo 'Docker is required' >&2; exit 1; }
cd "$(dirname "$0")/.."
docker run --rm -v "$(pwd)/monitoring:/etc/prometheus:ro" --entrypoint /bin/promtool prom/prometheus:v3.5.1 check config /etc/prometheus/prometheus.yml
docker run --rm -v "$(pwd)/monitoring:/etc/prometheus:ro" --entrypoint /bin/promtool prom/prometheus:v3.5.1 check rules /etc/prometheus/alerts.yml
docker run --rm -v "$(pwd)/monitoring:/etc/prometheus:ro" --entrypoint /bin/promtool prom/prometheus:v3.5.1 test rules /etc/prometheus/alerts.test.yml
