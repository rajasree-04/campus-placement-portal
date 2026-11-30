# Campus Placement Portal — Release readiness (Lesson 32)

## Executive status

**Current classification: FEATURE-COMPLETE CANDIDATE / NOT VERIFIED FOR PRODUCTION.**

The source includes student, recruiter, and officer journeys, JWT/RBAC, private resumes, Flyway migrations, React/Java tests, Playwright, Docker Compose, GitHub Actions and optional monitoring. Source presence is not equivalent to runtime correctness. The package's static audit reports **12 PASS, 3 WARN, 0 FAIL**, with no Maven, Docker or browser executions in this environment.

## Architecture and responsibility

Browser → React (Nginx) → `/api` Spring Boot (Java 17) → MySQL (Flyway-managed schema). Local Compose starts MySQL + backend + frontend. The illustrative deployment uses digest-pinned GHCR images, Caddy HTTPS, and separately managed private MySQL. Optional monitoring adds Actuator, Prometheus, Grafana, Alertmanager, Loki, Fluent Bit. Only locally needed ports should be exposed. Sensitive data must not be used during demos.

## Findings during Lesson 32 source audit

1. **Reproducible frontend installs — OPEN.** `frontend/package-lock.json` is absent, and the GitHub workflow uses `npm install`. On a development machine with network access, run `cd frontend; npm install`, inspect/commit the generated lockfile, then change both CI frontend install commands to `npm ci --no-audit --no-fund` and rerun CI. Also verify the Dockerfile selects `npm ci` when the lockfile is present.
2. **README — CORRECTED.** The prior README's opening stated database/auth were not yet implemented. This is stale; the current README now links to release checks and distinguishes configuration from runtime verification.
3. **CI — STATICALLY PRESENT.** The workflow defines Java integration tests, React tests and build, Docker smoke, real browser E2E, and tag-only GHCR publishing gated on all tests. No successful GitHub run was observed.
4. **Environment protection — STATICALLY PRESENT.** Real `.env` files are not in the packaged source; `.gitignore` excludes them. Local Compose uses bound loopback ports; production Compose does not publish Spring Boot directly. This does not replace a network security audit.
5. **Release/security — OPEN.** Need actual MySQL backup/restore drill, TLS/managed-DB verification, rate limiting, token revocation strategy, malware scanning of PDFs and dependency/container scanning before handling real student records.
6. **Measurement — OPEN.** k6 benchmark results, monitoring operation and p95 response latencies have not been observed. Do not state numeric performance results until measured.

## Minimal responsible verification sequence

1. Create an isolated database/test environment. Never run destructive test scripts against student records.
2. Run `python scripts/release-audit.py` and address warnings (particularly the lockfile).
3. Run `mvn verify` in `backend/` with Docker running; capture JUnit/Surefire results.
4. Run `npm install`, `npm test`, `npm run build` in `frontend/`.
5. Run the CI-only Docker smoke and Playwright jobs on GitHub. Verify results and download failure traces only to a secure location.
6. Manually test role workflows and an actual, synthetic resume upload/download using `VERIFICATION_MATRIX.md`.
7. Run k6 locally and record actual baseline in `performance/REPORT_TEMPLATE.md`.
8. For a deployment, validate the specific release's GHCR image digests, private database TLS, Flyway changes, certificates, backups and rollback compatibility in staging before exposing any live data.
9. Record all evidence in `RELEASE_VERIFICATION_MATRIX.md`, leaving unexecuted checks as `NOT RUN`.

## Readiness decision

- **Suitable for continued local development and a controlled demo after local tests pass:** Yes, subject to verification.
- **Suitable for public/production use with real student accounts and resumes:** **Not yet verified or approved.**
- **Automatic deployment:** Not implemented. GHCR publishing only occurs on validated version-tag pushes following CI checks.

## Safety

No plain-text secrets or sensitive user uploads in Git. Never share JWTs, full request traces with credentials, resume files or database dumps. Use synthetic demonstration accounts. `docker compose down -v` deletes volumes; avoid it on any non-disposable environment.
