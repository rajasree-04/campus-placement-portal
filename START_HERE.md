# CAMPUS PLACEMENT PORTAL — COMPLETE DEVELOPER HANDOVER

**Start here. No need to follow the 34 individual lessons.**  
Project: React + Vite / Spring Boot 3 / Java 17 / Spring Security JWT / MySQL 8.4 / Flyway / Docker Compose.  
Source baseline: final Lesson 34 package.  
**Actual verification state:** source/configuration static audit passed 12 checks with 3 warnings, 0 static failures. Live Docker startup, Maven tests, browser tests, production deployment and performance are **not verified** by the package author. Do not use real student data yet.

## 0. Choose a path

| You want to... | Follow | Install |
|---|---|---|
| Just run and click around the complete website | **Path A** | Docker Desktop, browser; VS Code optional |
| Run source code and modify Java/React | **Path B** | Java JDK 17, Maven, Node.js 22, Docker Desktop, VS Code |
| Run full automated tests | **Path C** | Path B plus Python 3 and Playwright Chromium; k6 optional |
| Run monitoring dashboards | **Path D** | Path A plus monitoring overlay |
| Deploy publicly | **Do not start here** | Requires separately verified domain, TLS, managed database, secrets, backups and security review |

**Important:** Do not use the individual Lesson 1–33 archives for a new setup. They are historical milestones. Use this whole package, which contains the final combined source.

## 1. Package contents: what each directory is for

```text
P1_Campus_Placement_Portal_Complete_Developer_Handover/
├── START_HERE.md                 THIS GUIDE
├── README.md                     Original source overview
├── backend/                      Java Spring Boot source + tests
│   ├── pom.xml                   Maven dependencies/build
│   ├── Dockerfile                Backend image instructions
│   └── src/main/
│       ├── java/com/placement/portal/
│       │   ├── controller/       HTTP API endpoints
│       │   ├── service/          Placement rules and business logic
│       │   ├── repository/       JPA database access
│       │   ├── entity/           Tables mapped to Java classes
│       │   ├── security/         JWT and authorization
│       │   ├── setup/            LOCAL-ONLY bootstrap accounts
│       │   └── observability/    Request correlation
│       └── resources/
│           ├── application.properties
│           └── db/migration/    Flyway V1 and V2 SQL
├── frontend/                     React + Vite code + tests
│   ├── src/App.jsx               Public jobs screen
│   ├── src/AuthPanel.jsx         Register/Login and role-dependent views
│   ├── src/*Panel.jsx            Student/recruiter/officer modules
│   ├── src/style.css             Dark responsive styling
│   ├── src/__tests__/            Vitest tests
│   └── e2e/                      Playwright real-browser tests
├── compose.yaml                 SIMPLEST local all-in-one startup
├── compose.monitoring.yaml      Optional monitoring overlay
├── compose.e2e.yaml             Disposable test-only officer account; DO NOT use normal DB
├── compose.prod.yaml            DEPLOYMENT TEMPLATE, not a beginner launch option
├── .env.example                 Only local runtime secret placeholders
├── database/                    Schema/reference SQL
├── monitoring/                  Prometheus/Grafana/Loki/Alertmanager
├── scripts/                     Audits and verification helpers
├── project-docs/                Architecture, database, APIs, demo and presentation
├── performance/                 Local-only k6 smoke/load tests
├── RELEASE_VERIFICATION_MATRIX.md
└── project-docs/presentation/    PowerPoint, PDF, demo runbook and interview Q&A
```

### What we have implemented

- **STUDENT:** register, login, academic profile, upload/download/delete private PDF resume, see jobs/eligibility, apply once per job, see applications/interviews.
- **RECRUITER:** login with officer-created account, create/manage company jobs, see applicants, shortlist, schedule interviews and permitted later outcomes.
- **OFFICER:** login with locally provisioned test officer, create companies and recruiters, schedule drives, link jobs to drives, review dashboard.
- **API/security:** JWT, role gates, hashed passwords, file restrictions, migration-managed MySQL schema.
- **Optional engineering tools:** Java/React tests, Playwright, Docker smoke tests, GitHub Actions, image publishing, Grafana/Prometheus/Loki, and k6.

### What is NOT confirmed

- No evidence that all runtime tests passed; integration bugs may remain.
- No verified publicly deployed site, backed-up real database, production security signoff or official test benchmark numbers.
- `frontend/package-lock.json` is missing from the final Lesson 34 baseline. Generate and commit it before depending on CI reproducibility.

---

# PATH A — JUST RUN THE COMPLETE WEBSITE (RECOMMENDED FIRST)

## A1. Install exactly what you need

1. **Docker Desktop for Windows**: <https://docs.docker.com/desktop/setup/install/windows-install/>. Enable **WSL 2** / Linux containers and start Docker Desktop. Windows virtualization and WSL 2 must be functional.
2. **Modern browser**: Chrome, Edge or Firefox.
3. **VS Code** (recommended to view/edit files): <https://code.visualstudio.com/>.
4. **Unzip utility**: Windows Explorer is enough.

**Not required for Path A:** Java, Maven, Node.js, separate MySQL Server, Workbench, Python, Postman, Playwright or k6. Docker builds/run images using tools inside containers.

## A2. Extract files correctly

1. Unzip the handover archive.
2. In VS Code choose **File → Open Folder** and open the directory that directly contains `compose.yaml`, `backend`, and `frontend`.
3. Open **Terminal → New Terminal → PowerShell**.
4. Confirm the current directory is correct:

```powershell
Get-Location
Get-ChildItem compose.yaml, backend, frontend
```

Do not run Docker Compose inside `backend` or `frontend`; use the outer project root.

## A3. Confirm Docker is ready

```powershell
docker --version
docker compose version
docker info
```

If `docker info` says it cannot connect to the engine, open Docker Desktop and allow it to finish starting. Use Linux container mode. If WSL/virtualization fails, fix Docker Desktop setup first.

## A4. Create `.env` safely

The archive includes `.env.example`, not an operational `.env` (secrets must not be shipped in the ZIP).

```powershell
Copy-Item .env.example .env
notepad .env
```

Use **different strong passwords** for `DB_PASSWORD` and `MYSQL_ROOT_PASSWORD`. Do not use a password containing `$`, `#`, whitespace, quotes, or special Compose interpolation characters without understanding `.env` escaping; for this local demo, 24–32 random hexadecimal characters work well.

Generate random sample password values with PowerShell:

```powershell
function New-RandomHex {
  $bytes = [byte[]]::new(24)
  [System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
  [Convert]::ToHexString($bytes).ToLowerInvariant()
}
New-RandomHex            # copy as DB_PASSWORD
New-RandomHex            # generate a DIFFERENT MYSQL_ROOT_PASSWORD
```

Generate JWT signing secret (at least 32 random bytes, Base64-encoded):

```powershell
$bytes = [byte[]]::new(32)
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
[Convert]::ToBase64String($bytes)
```

Your populated `.env` will look like this (the values below are placeholders ONLY):

```dotenv
DB_PASSWORD=your_unique_random_hex_here
MYSQL_ROOT_PASSWORD=another_unique_random_hex_here
JWT_SECRET_BASE64=your_generated_base64_here
GRAFANA_ADMIN_PASSWORD=another_strong_password_if_using_monitoring
```

Never commit/share `.env`; the repository `.gitignore` excludes it. Ensure you don't accidentally upload screenshots showing secrets.

## A5. Run the application

In the ROOT terminal:

```powershell
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

The first run downloads images/dependencies and can take longer than subsequent runs. `docker compose ps` should show `db`, `backend`, `frontend`. MySQL's health check must pass before Spring Boot begins initialization. **Flyway V1/V2 runs against the newly created container database automatically.**

Check these URLs:

| URL | What to expect |
|---|---|
| <http://localhost:5173> | React website and public jobs screen |
| <http://localhost:5173/api/health> | JSON with `"status":"UP"` |
| <http://localhost:5173/api/jobs> | JSON array; may be `[]` initially |
| <http://localhost:8080/api/health> | Direct LOCAL backend health endpoint |

PowerShell commands:

```powershell
curl.exe -i http://127.0.0.1:5173/api/health
curl.exe -i http://127.0.0.1:5173/api/jobs
```

**A fresh database means no companies, no jobs and no officer account. This is normal; follow section A6.** The new containerized database is DIFFERENT from any existing MySQL installed on Windows.

## A6. Create a one-time LOCAL DEMO placement officer (required for complete 3-role demo)

Ordinary website registration creates only STUDENT users. **Do not** try to self-register as OFFICER or RECRUITER. A demo officer must be provisioned once, using the code's local-only `OfficerBootstrap` feature. This section is ONLY for an isolated local database containing synthetic data. Never use on public deployment.

Keep the normal Docker stack running and ensure `/api/health` succeeds. In PowerShell:

```powershell
# Pick an email and enter an original, 12+ character demo password.
$env:BOOTSTRAP_OFFICER_EMAIL = 'officer@example.test'
$env:BOOTSTRAP_OFFICER_NAME = 'Demo Placement Officer'
$env:BOOTSTRAP_OFFICER_PASSWORD = Read-Host 'Enter local demo officer password (12+ chars)'

# Starts an EXTRA temporary backend using the SAME isolated MySQL container;
# docker compose run does not publish the app port by default.
$demoContainerId = docker compose run --rm -d `
    -e BOOTSTRAP_OFFICER_EMAIL `
    -e BOOTSTRAP_OFFICER_NAME `
    -e BOOTSTRAP_OFFICER_PASSWORD `
    backend

# Look for: 'Local officer created. Unset BOOTSTRAP_OFFICER_* variables and restart.'
docker logs $demoContainerId --tail 80

# Stop only this TEMPORARY backend, never the normal Compose stack.
docker stop $demoContainerId

Remove-Item Env:BOOTSTRAP_OFFICER_EMAIL,Env:BOOTSTRAP_OFFICER_PASSWORD,Env:BOOTSTRAP_OFFICER_NAME -ErrorAction SilentlyContinue
```

**Critical:** Do not stop the temporary backend until the `Local officer created` message appears in its logs. If absent, inspect more logs and troubleshoot. Because the temporary container is started in detached mode, you may have to re-run `docker logs $demoContainerId` until Spring finishes startup. If the account already exists, the bootstrap intentionally refuses duplicate provisioning: simply remove the environment variables and log into the existing account. The password typed at `Read-Host` in this example isn't masked, so use a throwaway synthetic password and avoid screen-sharing while typing. The temporary password may be present in Docker's container environment during provisioning; stop/remove the temporary container immediately afterward. Do not use production secrets.

Now open <http://localhost:5173>, click **Login (all roles)**, and sign in as `officer@example.test` using the demo password. The interface should display **Officer dashboard** and **Officer management**.

## A7. Set up sample data and inspect every role

**OFFICER** (log in using temporary demo officer account):
1. In **Officer management → Register a company**, create `Example Technologies` (industry `Software`).
2. Under **Provision recruiter**, choose that company and enter a new synthetic recruiter email (e.g., `recruiter@example.test`) and 12+ character temporary password.
3. Under **Schedule a drive**, select that company, choose a title and date. Activate the drive if appropriate.
4. Sign out. (The front-end clears its in-memory JWT; an issued token is valid until expiry.)

**RECRUITER** (click Login (all roles), using officer-provisioned credentials):
5. Find **Manage your company's jobs**. Create an OPEN job, e.g. `Junior Java Developer`, minimum CGPA `7.0`, salary `8.5` LPA, deadline in the FUTURE. Add an example description.
6. Note the generated job; later use recruiter application/interview panels to shortlist and schedule.
7. Sign out.

**STUDENT** (click Register):
8. Register a synthetic student (unique email, 12–72 UTF-8-byte password). Registration switches to Login; log in with same credentials.
9. Enter roll number, branch `CSE`, CGPA `8.4`, graduation year `2027` and save the profile.
10. Upload the included synthetic PDF: `frontend/e2e/fixtures/example-resume.pdf` (max 5 MB). Test download. Never use a real resume in the demo.
11. Find the job, check eligibility, and apply once. A duplicate application should be rejected.
12. Sign out.

**RECRUITER again:**
13. Log in, open applicant management, find the student application, shortlist and schedule a future interview round.
14. Sign out, log in as student to see application/interview status.
15. Log in as officer to view the dashboard and link a job to the relevant drive if desired.

**Important:** The backend rejects interview outcomes attempted BEFORE their scheduled time. Demonstrate scheduling and this rule rather than fabricating a completed interview. For a real completed-outcome test use an authorized time-controlled disposable environment.

## A8. Safe start/stop/restart commands

```powershell
docker compose ps
docker compose logs --tail=100 backend
docker compose logs --tail=100 db
docker compose logs --tail=100 frontend

docker compose stop        # temporarily stop
docker compose start       # start existing containers
docker compose down        # remove containers but KEEP named volumes
docker compose up -d       # restart with current images/config
```

**Never run `docker compose down -v` on an environment with records you care about.** That flag removes named volumes, including MySQL data and stored resumes. Docker volumes help persistence, but are not verified backups.

---

# PATH B — OPEN, UNDERSTAND AND EDIT THE SOURCE

## B1. Developer installations

| Software | Recommended version | Why | Verification |
|---|---|---|---|
| VS Code | Current stable | Source code editor | Open app |
| Git | Current stable | Commits, branches, GitHub | `git --version` |
| Java JDK | **17** (Temurin) | Spring Boot runtime/compilation | `java -version`; `javac -version` |
| Apache Maven | Current stable 3.9.x | Build Java backend | `mvn -version` |
| Node.js | **22.12+** | React Vite 7 and test tools | `node -v`; `npm -v` |
| Docker Desktop | Current stable | Easiest MySQL + integration testing | `docker info` |
| MySQL Workbench | Optional | Visual database inspection | Open app |
| Postman | Optional | Manual REST API requests | Open app |
| Python 3 | Optional for source, needed for audit | Static audit | `python --version` |

Official sites: <https://adoptium.net/>, <https://maven.apache.org/download.cgi>, <https://nodejs.org/>, <https://git-scm.com/downloads>, <https://www.mysql.com/products/workbench/>, <https://www.postman.com/downloads/>.

**Important choice:** To edit the frontend and Java backend in separate processes but avoid installing MySQL locally, you can keep MySQL inside Docker **only if you change the local Compose port mapping** to publish MySQL to localhost, or connect through another verified local route. This requires careful port/credential management. For a beginner the recommended workflow is: **edit source → run `docker compose up -d --build` → view site**. No separate Java/Node runtime processes needed for this first stage.

## B2. Frontend: edit React locally

Folder: `frontend/src/`.

- `App.jsx` – public jobs, filters, retry/loading states.
- `AuthPanel.jsx` – register/login and role switching.
- `StudentProfilePanel.jsx`, `ResumePanel.jsx`, `StudentApplicationsPanel.jsx`, `StudentInterviewsPanel.jsx` – student.
- `RecruiterPanel.jsx`, `RecruiterApplicationsPanel.jsx`, `RecruiterInterviewsPanel.jsx` – recruiter.
- `OfficerDashboard.jsx`, `OfficerManagement.jsx`, `OfficerDriveJobsPanel.jsx` – officer.
- `style.css` – dark theme/responsive layout.

After a UI change, the easiest all-in-one preview is:

```powershell
# from project root
docker compose up -d --build frontend
```

A faster Vite development mode (hot reload) is possible, but it requires Node, a running Spring Boot backend on `localhost:8080`, and an appropriate database connection:

```powershell
cd frontend
npm install
npm run dev
```

**Known blocker to fix:** `frontend/package-lock.json` is missing. The first `npm install` should generate it. Verify test/build behavior, then commit it for repeatable builds. No dependency installation was performed while preparing this guide.

## B3. Backend: understand Java code

- `controller/` maps HTTP methods and URLs to Java handlers.
- `security/` validates JWT and determines allowed roles.
- `service/` implements eligibility, applications, resume and interview rules.
- `repository/` accesses MySQL through Spring Data JPA.
- `entity/` maps the eight application tables.
- `resources/db/migration/` contains the V1 baseline and V2 index migrations.
- `src/test` contains unit, web and MySQL integration tests.

Trace one example: browser clicks **Apply** → `POST /api/students/me/applications` → Spring Security JWT role check → controller → application service eligibility and duplicate check → repository saves application → JSON response.

To run backend as a standalone Maven process, you must provide **a reachable MySQL database**, set `DB_PASSWORD`, `DB_USERNAME` (defaults to `placement_app`) and `JWT_SECRET_BASE64`, and ensure that `jdbc:mysql://localhost:3306/campus_placement_portal` is correct. A **fresh empty DB** can be migrated using Flyway. For existing populated DB, **STOP and read `LESSON_17.md`**; do not change baselining settings blindly.

Example PowerShell (only after configuring MySQL properly):

```powershell
$env:DB_USERNAME = 'placement_app'
$env:DB_PASSWORD = Read-Host 'Local MySQL app password'
$env:JWT_SECRET_BASE64 = Read-Host 'Previously generated Base64 JWT signing key'
cd backend
mvn spring-boot:run
```

Note: for standalone source development, the configuration stores resumes in `./private-resumes` relative to the backend process. Don't share this directory publicly.

## B4. Database overview

Tables: `users`, `students`, `companies`, `recruiter_profiles`, `placement_drives`, `jobs`, `applications`, `interview_schedules`. Flyway also creates `flyway_schema_history`.

Core relationships: student → applications → jobs; company → jobs and recruiters; application → interview rounds; users → role-specific profiles. One application per `(student_id, job_id)`.

For Docker-contained MySQL, inspect schema without exposing port 3306:

```powershell
docker compose exec db sh -c 'mysql -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DATABASE" -e "SHOW TABLES; SELECT version, description, success FROM flyway_schema_history;"'
```

This does NOT automatically show data in a separately installed Windows MySQL Server. If you want Workbench, use a carefully configured localhost-only port mapping or a verified SSH tunnel; do not publish MySQL to the Internet.

## B5. API exploration / Postman

- `GET http://localhost:5173/api/health` – public status.
- `GET http://localhost:5173/api/jobs` – public listings.
- `POST http://localhost:5173/api/auth/register` – student registration only.
- `POST http://localhost:5173/api/auth/login` – login any role.
- `GET http://localhost:5173/api/auth/me` – bearer token required.
- `GET/POST/PUT /api/students/me` – student academic profile.
- `POST/GET/DELETE /api/students/me/resume` – authenticated resume.
- `GET /api/students/me/eligibility/{jobId}` – eligibility.
- `POST /api/students/me/applications` – apply.
- `/api/recruiter/jobs/...` – recruiter postings, applicants and interviews.
- `/api/officer/...` – companies, recruiters, drives and dashboard.

**Complete actual route inventory and payloads:** `project-docs/API_REFERENCE.md` (34 controller-derived HTTP routes). Use actual generated numeric IDs, not hardcoded example `1` values. Never paste a real bearer token into public screenshots, code or chat.

---

# PATH C — TEST THE WHOLE APPLICATION AND RECORD EVIDENCE

## C1. Minimal checks (Docker only)

```powershell
# project root, Docker Desktop running, .env configured
docker compose config --quiet
docker compose up -d --build
docker compose ps
curl.exe -i http://127.0.0.1:5173/api/health
curl.exe -i http://127.0.0.1:5173/api/jobs
```

If you also have Python, run the source audit (static checks only):

```powershell
python scripts/release-audit.py
```

The previous snapshot had **12 PASS / 3 WARN / 0 FAIL**. A newer result may differ after you generate a lockfile or modify code. It does not certify runtime behavior.

## C2. Backend tests (Java + Maven + Docker)

```powershell
cd backend
mvn verify
```

This includes JUnit, security/controller tests, Flyway integration, and disposable MySQL Testcontainers. Docker Desktop must be running. The tests don't require your normal local database records. **Record the actual Maven test summary rather than assuming success.**

[INFO] ------------------------------------------------------------------------
[INFO] BUILD SUCCESS
[INFO] ------------------------------------------------------------------------
[INFO] Total time:  01:51 min
[INFO] Finished at: 2026-11-28T23:55:42+05:30
[INFO] ------------------------------------------------------------------------

## C3. Frontend tests and build (Node + npm)

```powershell
cd frontend
npm install
npm test
npm run build
```

Vitest checks React behaviors. `npm run build` checks that Vite produces compiled assets in `frontend/dist/`. Neither alone proves the live app works.

## C4. Browser E2E tests (Node + Chromium + separate running app)

```powershell
cd frontend
npx playwright install chromium
npm run test:e2e
```

These hit the live local website at `http://127.0.0.1:5173`. **Use ONLY a disposable test database**, because the tests register users, update profiles and upload/delete files. The normal local setup may skip the officer/recruiter scenario unless special CI-only bootstrap variables are supplied. Never run `compose.e2e.yaml` against data you want to preserve. For isolated full E2E, use the existing `scripts/e2e-ci.sh` in its supported CI environment, not the normal local DB.

## C5. One-command verification helper (requires all dev tools)

From project root:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/verify-release.ps1
```

Optional: `-StaticOnly`, `-IncludeBrowser`, `-IncludePerformance`. The browser option expects the local stack already running and the appropriate isolated test environment. If a test fails, stop, read the first meaningful error, correct it, and rerun. **Do not mark the verification matrix PASS until you have evidence.**

## C6. Optional performance benchmarking

Install **k6** from <https://grafana.com/docs/k6/latest/set-up/install-k6/>. Scripts deliberately restrict load testing to local URLs only.

```powershell
powershell -ExecutionPolicy Bypass -File scripts/run-performance.ps1 -Scenario smoke
powershell -ExecutionPolicy Bypass -File scripts/run-performance.ps1 -Scenario baseline
```

Do not invent numbers. Record RPS, p95, errors, system configuration and database size in `performance/REPORT_TEMPLATE.md`.

## C7. What evidence to save

- Docker services state + backend health JSON.
- Student, recruiter and officer screens using only synthetic data.
- Representative application and interview statuses.
- Actual Maven `Tests run` summary.
- Actual Vitest/Playwright results with personal data removed.
- Actual GitHub Actions run URL/overall status if GitHub workflows are configured.
- Actual k6 summary if benchmark was executed.
- Observed issues and known limitations. Store evidence in `RELEASE_VERIFICATION_MATRIX.md` and presentation evidence checklist; **do not fake successful tests**.

---

# PATH D — OPTIONAL MONITORING/LOGGING (AFTER CORE APP WORKS)

Edit `.env` and choose a strong `GRAFANA_ADMIN_PASSWORD`, then run:

```powershell
docker compose -f compose.yaml -f compose.monitoring.yaml config --quiet
docker compose -f compose.yaml -f compose.monitoring.yaml up -d --build
docker compose -f compose.yaml -f compose.monitoring.yaml ps
```

| Local interface | URL |
|---|---|
| React website | <http://localhost:5173> |
| Grafana dashboard / Loki search | <http://localhost:3000> |
| Prometheus targets / rules | <http://localhost:9090/targets> / <http://localhost:9090/alerts> |
| Alertmanager | <http://localhost:9093> |

These monitoring endpoints bind to localhost. Backend Actuator metrics use internal port 8081. Alertmanager uses a **non-delivering local-only receiver** (no email/SMS automatically). For details see `LESSON_24.md`, `LESSON_25.md`, `LESSON_26.md`. Restarting with the monitoring overlay adds Loki, Fluent Bit, Prometheus, Grafana and Alertmanager; use normal `down` without `-v` for cleanup.

---

# WHAT TO WORK ON NEXT (PRIORITIZED REAL DEVELOPMENT BACKLOG)

### First: make the app work end-to-end (highest priority)

1. Run Docker stack and confirm `/api/health` and `/api/jobs` responses.
2. Provision demo officer in a fresh database (A6), then create company/recruiter/drive.
3. Create a recruiter job and a student profile, resume and application.
4. Shortlist and schedule interview; verify student view.
5. Test duplicate application rejection, unauthorized role access and early outcome rejection.
6. Fix **actual runtime errors observed**. Maintain a short issue log and regression test for each fix.

### Second: make builds reproducible and verify automated checks

7. Generate and commit `frontend/package-lock.json`; in CI change `npm install` to `npm ci` after confirming dependency compatibility.
8. Run `mvn verify`, `npm test`, `npm run build`, Playwright in an isolated test DB.
9. Push your own GitHub repository; verify checks run and fix any failures before publishing versions.
10. Review test artifacts, logs and failures; never assume all tests pass just because CI YAML exists.

### Third: security and reliability gaps before any real users

11. Add login brute-force protection/rate limiting and account lockout or risk controls.
12. Design JWT revocation/password reset/session and token-expiry UX.
13. Expand PDF validation and malware scanning; protect resume storage/backups.
14. Threat-model all role transitions and ownership checks; do not rely only on UI visibility.
15. Configure retention, data privacy consent, audit trail and log review appropriate to student records.
16. Verify TLS to managed database; backup and **restore** test, secrets handling, least privilege.

### Fourth: production rollout only when justified

17. Test staging environment with synthetic data; verify migrations and Caddy HTTPS.
18. Publish GHCR images only after verified CI; pin immutable digests.
19. Validate incident response, monitoring and rollback compatibility with database migrations.
20. Create final screenshots/demo and update truthful status in release matrix.

For a college/portfolio demo, the first two groups are usually the immediate priority. Production deployment is a separate operation with higher security and maintenance requirements.

---

# COMMON PROBLEMS AND EXACT FIRST CHECKS

| Symptom | Likely cause | Check / action |
|---|---|---|
| `docker` not recognized | Docker Desktop missing/PATH | Install Docker Desktop; restart terminal |
| Cannot connect to Docker daemon | Desktop/WSL not started | Start Docker Desktop; `docker info` |
| Docker build fails on Maven | Java compile/dependency resolution | `docker compose build --no-cache backend`; inspect error; fix source |
| Docker build fails on npm | Dependencies/network/Node | Inspect Docker build output; generate lockfile; test `npm install` |
| `8080` or `5173` already in use | Existing backend/Vite server | Stop other app; `netstat -ano | findstr :8080` |
| `502 Bad Gateway` | Nginx cannot reach Spring Boot | `docker compose logs backend frontend` |
| Spring Boot database error | Credentials, MySQL health, Flyway | `docker compose logs db backend`; inspect `.env` |
| Flyway reports non-empty schema problem | Reused existing database | **Do not enable baseline automatically.** Read `LESSON_17.md` and back up data |
| No jobs shown | Fresh empty MySQL database | Create officer/recruiter/job; `GET /api/jobs` initially `[]` |
| Officer cannot register | By design | Use one-time local demo bootstrap A6 |
| Officer bootstrap fails on restart | Variables left set/account already exists | Clear `BOOTSTRAP_OFFICER_*`, stop temporary container |
| Resume upload fails | Invalid/oversize PDF or permission issue | Use included sample PDF; inspect backend logs |
| Tests fail from Testcontainers | Docker unavailable | Start Docker Desktop and rerun `mvn verify` |
| Browser tests affect data | Shared DB used | Use disposable test environment only |
| Grafana has no data | Backend/Prometheus not ready | Prometheus `/targets`; container logs |
| SQL records absent in Workbench | Workbench points to Windows MySQL, not container | Check actual host/port/database; volumes are separate |
| Forgot student/recruiter login after refresh | JWT in memory | Log in again; intended behavior |
| Existing resume/database records disappear | Volumes removed | Do NOT run `docker compose down -v`; restore verified backup if one exists |

---

# QUICK COMMAND CHEAT SHEET

```powershell
# At project root
Copy-Item .env.example .env  # ONLY first setup; edit passwords/secret

docker compose config --quiet
docker compose up -d --build
docker compose ps
curl.exe http://localhost:5173/api/health
curl.exe http://localhost:5173/api/jobs

docker compose logs --tail=100 backend
docker compose logs --tail=100 frontend

docker compose down          # preserves named volumes

python scripts/release-audit.py
powershell -ExecutionPolicy Bypass -File scripts/verify-release.ps1

# In frontend/, after Node/npm installed
npm install
npm test
npm run build
npx playwright install chromium
npm run test:e2e  # disposable test data only

# In backend/, after JDK/Maven and Docker installed
mvn verify
```

## Read these included documents if you want deeper detail

- `project-docs/PROJECT_OVERVIEW.md` – features and scope.
- `project-docs/SYSTEM_ARCHITECTURE.md` – diagrams and request paths.
- `project-docs/DATABASE_DESIGN.md` – eight tables, constraints and relationships.
- `project-docs/API_REFERENCE.md` – 34 controller-derived HTTP routes and JSON examples.
- `project-docs/SETUP_AND_DEMO.md` – shorter official setup/demo guide.
- `project-docs/presentation/LIVE_DEMO_SCRIPT.md` – 10–12 minute presentation flow.
- `project-docs/presentation/FINAL_INTERVIEW_QA.md` – technical explanations.
- `RELEASE_READINESS.md` and `RELEASE_VERIFICATION_MATRIX.md` – outstanding work/evidence.
- `LESSON_17.md` – essential precautions for existing populated databases.

**Bottom line:** A new reviewer can run the whole application with Docker Desktop, a populated `.env`, and the code ZIP. They do NOT have to study 34 lessons. For full-feature exploration they must create a one-time local demo officer, then provision a company/recruiter and add sample jobs. For verified engineering claims they must actually run tests and document the results.
