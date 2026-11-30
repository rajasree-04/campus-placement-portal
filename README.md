# New to this project? Start here

**You do not need to follow 34 lessons.** Read [START_HERE.md](START_HERE.md) for all installations, Docker setup, demo accounts, user walkthrough, tests, file map, troubleshooting and next work. For the short list see [QUICK_START_CHECKLIST.md](QUICK_START_CHECKLIST.md).

---

# Campus Placement Portal (P1)

A placement-management application for students, recruiters and placement officers.

## Lesson 34 — final presentation and handover

- [Editable 10-slide project presentation](project-docs/presentation/Campus_Placement_Portal_Final_Presentation.pptx)
- [Final handover](project-docs/FINAL_HANDOVER.md)
- [Live demo runbook](project-docs/presentation/LIVE_DEMO_SCRIPT.md)
- [Presenter notes](project-docs/presentation/SLIDE_SPEAKER_NOTES.md)
- [Evidence checklist](project-docs/presentation/EVIDENCE_CHECKLIST.md)
- [Interview and viva questions](project-docs/presentation/FINAL_INTERVIEW_QA.md)

**Status: implementation candidate, not production verified.** Do not present unrun tests, unmeasured performance or unverified deployment as confirmed results.

## Project status — Lesson 32 release-readiness audit

The repository now includes a full-stack placement portal with student, recruiter and placement officer roles, JWT authorization, academic profiles, resume upload, jobs, applications, drives, interview rounds, Flyway-managed MySQL, and React UI. It also includes Java/React/browser tests, Docker Compose, GitHub Actions CI/optional GHCR publishing, and optional Prometheus/Grafana alerting and log aggregation.

**Source code implemented does not mean successfully verified.** This release candidate is **NOT YET VERIFIED FOR PRODUCTION USE WITH REAL STUDENT DATA**. For actual evidence and outstanding requirements, see:

- [Lesson 32: final verification](LESSON_32.md)
- [Release-readiness findings](RELEASE_READINESS.md)
- [Release verification matrix](RELEASE_VERIFICATION_MATRIX.md)
- [Static source audit report](RELEASE_STATIC_AUDIT.json)

Run `python scripts/release-audit.py` to inspect source/config prerequisites without changing any data. Run `powershell -ExecutionPolicy Bypass -File scripts/verify-release.ps1` on Windows after installing the developer tools and starting Docker Desktop to execute Maven and frontend tests.

**Known issue before release:** `frontend/package-lock.json` is not yet committed. Generate it with `cd frontend; npm install`, commit it, switch CI to `npm ci` and rerun the checks.

## Requirements

- Java JDK 17 or newer (Java 17 or 21 recommended)
- Maven 3.6.3+
- Recent Node.js LTS + npm compatible with Vite 7 (Node 20.19+ or 22.12+)

## Start the backend (PowerShell)

```powershell
cd backend
mvn spring-boot:run
```

Open http://localhost:8080/api/health. Expected response:

```json
{"status":"UP","application":"Campus Placement Portal"}
```

## Start the frontend (new PowerShell window)

```powershell
cd frontend
npm install
npm run dev
```

Open the local URL printed by Vite. The page should show `Backend connected`.

## Test the backend

```powershell
cd backend
mvn test
```

## Original planned milestones

1. Run frontend + backend + unit test
2. Design MySQL schema and add database migrations
3. Student/recruiter/admin registration and secure authentication
4. Student profiles and recruiter job drives
5. Eligibility checks, applications and shortlisting
6. Tests, dashboards, Docker, CI/CD and deployment

## Project design

Frontend (React / Nginx) -> REST API (Spring Boot) -> MySQL (Flyway-managed)

No credentials or personal information should be committed to GitHub.


## Lesson 6 authentication
See [LESSON_6.md](LESSON_6.md) for local configuration, security notes and test instructions.


## Lesson 11
See [LESSON_10.md](LESSON_10.md) for eligibility and application APIs and testing instructions.


See [Lesson 11](LESSON_11.md) for officer dashboard setup and metrics.

## Lesson 17
See `LESSON_17.md` before starting the Flyway-enabled backend with an existing database.


## Lesson 18: GitHub Actions CI

The `.github/workflows/ci.yml` workflow runs backend tests with Docker/Testcontainers and a separate React build on pushes and pull requests. See `LESSON_18.md` for setup and troubleshooting.


## Frontend tests (Lesson 19)

Run `cd frontend`, `npm install`, `npm test`, `npm run build`. CI runs frontend tests before the Vite build. See `LESSON_19.md`.


## Lesson 21 – Docker CI smoke tests

The GitHub Actions workflow runs backend tests, React tests/build, then builds and starts the Docker Compose stack on an isolated CI runner to check real backend health, Nginx API proxy, React HTML, public jobs and Flyway migration history. See `LESSON_21.md`. The smoke script is intentionally CI-only and deletes only disposable CI volumes; use `docker compose down` (without `-v`) locally to preserve your data.

## Lesson 22 – Publish versioned Docker images

CI now publishes GHCR backend and frontend images **only** for validated `vMAJOR.MINOR.PATCH` tag pushes after all checks pass. See `LESSON_22.md` for setup, package permissions, digest verification and caveats. Nothing is deployed automatically.


## Lesson 23 – Deployment planning
See [LESSON_23.md](LESSON_23.md). Use `compose.prod.yaml` only with verified GHCR digests, a managed MySQL instance and a domain configured for Caddy HTTPS. This is a template; no real server is provisioned.

## Lesson 24: Monitoring

Optional local observability: `docker compose -f compose.yaml -f compose.monitoring.yaml up -d --build`. Set `GRAFANA_ADMIN_PASSWORD` in local `.env` first. Grafana: `http://localhost:3000` (localhost only), Prometheus: `http://localhost:9090` (localhost only). Spring Boot management port 8081 is **internal only**. See `LESSON_24.md`.


## Lesson 25 — Alerting & Incident Response
Use the existing Lesson 24 monitoring Compose overlays. They now include an Alertmanager service on `127.0.0.1:9093`, four Prometheus alerts and a deliberately non-delivering `local-only` receiver. See `LESSON_25.md` and `RUNBOOK_ALERTS.md`. Never expose monitoring ports publicly or run `docker compose down -v` on valued data.

## Lesson 26: request correlation and centralized logging
See `LESSON_26.md` and `RUNBOOK_LOGGING.md`. The optional monitoring overlay includes Loki and Fluent Bit; only safe generated request summaries enter centralized storage.

## Lesson 27: Integration verification
Run `mvn -Dtest=PlacementJourneyIntegrationTest test` from `backend/` (requires Docker Desktop), or `powershell -ExecutionPolicy Bypass -File scripts/verify-lesson27.ps1` on Windows to verify backend and frontend. See `LESSON_27.md` and `VERIFICATION_MATRIX.md`. Do not mark unexecuted checks as passed.


## Lesson 28 — Real browser tests

Use `cd frontend; npm install; npx playwright install chromium; npm run test:e2e` against the local Docker Compose stack. The full officer/recruiter scenario requires a disposable seeded test database. See `LESSON_28.md`. GitHub Actions now verifies these browser tests before publishing images.


## Lesson 29 – Security hardening
See [LESSON_29.md](LESSON_29.md) for the code review findings, targeted corrections, regression tests, and remaining production-security work.

## Lesson 30 — performance baseline (local-only)
Use `scripts/run-performance.ps1` on Windows with k6 installed; scenarios are strictly local, read-only GET requests. `JobRepository` now fetches Company for its public listing to reduce potential N+1 queries. See `LESSON_30.md` and `performance/REPORT_TEMPLATE.md`. Performance numbers have **not been measured** yet.


## Lesson 31 — Final UI/UX polish

See [LESSON_31.md](LESSON_31.md) for responsive design, keyboard access, accessible feedback, job filters and frontend regression testing.

## Lesson 33 — Project handover and technical documentation

Start with [project-docs/README.md](project-docs/README.md) for architecture, database ER diagram, controller-derived API inventory, setup/demo guide and interview preparation. Documentation does not change the runtime verification status. See [LESSON_33.md](LESSON_33.md).
