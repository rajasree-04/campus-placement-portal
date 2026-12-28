# Campus Placement Portal

**A full-stack campus recruitment management system** connecting placement officers, recruiters, and students in a single platform—from company registration and job posting to student applications and interview scheduling.

**Built with:** React, Vite, Java 17, Spring Boot 3, Spring Security, JWT, MySQL 8.4, Flyway, Docker Compose.

> **Project status:** Developed and tested locally for a portfolio/academic demonstration. This repository is **not a publicly deployed production service** and should be used with synthetic test data only. Local test results should be verified by running the commands below.

[Campus Placement Portal homepage](screenshots/homepage.png)
[Campus Placement Portal homepage](screenshots/register-login page.png)

## Overview

College placement activities involve multiple stakeholders who need consistent, up-to-date information about companies, recruitment drives, job openings, candidate eligibility, applications, and interviews. Campus Placement Portal brings these workflows together behind role-specific views and a shared backend.

### Key features

| Placement Officer | Recruiter | Student |
|---|---|---|
| Manage companies and provision recruiter accounts | Post and manage company job openings | Register and sign in |
| Schedule placement drives and link jobs | Review applications and shortlist candidates | Maintain academic profile |
| View placement dashboard | Schedule interview rounds and record allowed outcomes | Upload, download, and delete a private PDF resume |
| | | Check eligibility, apply once per job, track applications and interviews |

### Application screenshots

Upload screenshots to a `screenshots/` folder at the **repository root**, then uncomment the corresponding image lines below. Use fictional data only.

**Placement Officer — Dashboard and Company Management**

[Placement officer dashboard](screenshots/officer-dashboard.png)
[Company and recruiter management](screenshots/officer-management.png)

**Recruiter — Job Posting and Applicant Management**

[Recruiter job management](screenshots/recruiter-jobs.png)
[Recruiter applications and shortlisting](screenshots/recruiter-applications.png)

**Student — Profile, Resume, and Applications**

[Student academic profile](screenshots/student-profile.png)
[Student job applications](screenshots/student-applications.png)

**Interview Scheduling**

[Interview scheduling and tracking](screenshots/interviews.png)

## Technology stack

| Layer | Technologies |
|---|---|
| Frontend | React, Vite, JavaScript, CSS |
| Backend | Java 17, Spring Boot 3, Spring Security, REST APIs |
| Authentication | JWT, role-based authorization, password hashing |
| Database | MySQL 8.4, Spring Data JPA, Flyway migrations |
| Containerization | Docker, Docker Compose, Nginx |
| Testing | JUnit, Maven, Vitest, React Testing Library, Playwright |
| CI / Observability | GitHub Actions, optional Prometheus, Grafana, Loki, Alertmanager |

## System architecture

```mermaid
flowchart TD
    U[Student / Recruiter / Placement Officer] --> FE[React + Vite frontend]
    FE --> N[Nginx reverse proxy]
    N --> API[Spring Boot REST API]
    API --> SEC[Spring Security + JWT authorization]
    SEC --> SVC[Business services]
    SVC --> JPA[Spring Data JPA repositories]
    JPA --> DB[(MySQL database)]
    API --> RS[(Private PDF resume storage)]
    F[Flyway migrations] --> DB
```

**Simplified request flow:** User action in React → API request → JWT and role checks → controller/service validation → database or resume storage → JSON response → updated interface.

[System architecture](screenshots/system-architecture.png)

## Database design

The application models eight main entities: `users`, `students`, `companies`, `recruiter_profiles`, `placement_drives`, `jobs`, `applications`, and `interview_schedules`.

Key relationships include company → recruiters/jobs, student → applications → jobs, and application → interview rounds. The system prevents duplicate applications for the same student and job. Flyway manages schema migrations.

## Getting started (Windows + Docker Desktop)

### Prerequisites

- Git
- Docker Desktop running with Linux containers / WSL 2
- A modern browser
- VS Code (optional)

Java, Maven, and Node.js are **not necessary** just to run the Docker Compose application.

### 1. Clone the repository

```powershell
git clone https://github.com/rajasree-04/campus-placement-portal.git
cd campus-placement-portal
```

### 2. Configure local environment variables

```powershell
Copy-Item .env.example .env
notepad .env
```

Fill in the values required by the example file. In particular, provide **different strong passwords** for `DB_PASSWORD` and `MYSQL_ROOT_PASSWORD`, and a Base64-encoded JWT secret of at least 32 random bytes.

For a Windows PowerShell 5.1-compatible JWT secret:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
[Convert]::ToBase64String($bytes)
```

Copy the generated value to `JWT_SECRET_BASE64` in your local `.env`. **Never commit or share `.env`.** The `.env.example` file contains placeholders only.

### 3. Start the application

From the project root:

```powershell
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Open **http://localhost:5173**.

Verify the backend and public jobs endpoint:

```powershell
curl.exe http://localhost:5173/api/health
curl.exe http://localhost:5173/api/jobs
```

A fresh database may initially have no jobs. This is normal.

### 4. Set up demo accounts

Website self-registration creates **student** accounts only. For a complete three-role demo, provision a **local-only placement officer** in an isolated database, following the `START_HERE.md` officer-bootstrap instructions. Then:

1. Sign in as the officer and register a company.
2. Provision a recruiter for that company and create a placement drive.
3. Sign in as the recruiter and publish an open job.
4. Register a student, complete the academic profile, and upload a **synthetic** PDF resume.
5. Check eligibility, submit one application, then switch back to the recruiter to shortlist and schedule an interview.
6. Sign in as the student to verify the application and interview information.

The backend rejects interview outcomes attempted before the scheduled interview time.

### 5. Stop or restart safely

```powershell
docker compose stop       # stop existing containers
docker compose start      # start them again
docker compose down       # remove containers, retain named volumes
```

**Do not use `docker compose down -v` if you need to preserve MySQL records or stored resumes.**

## Testing

**Backend** — requires JDK 17, Maven, and Docker Desktop (for integration tests):

```powershell
cd backend
mvn verify
cd ..
```

**Frontend** — requires a compatible Node.js installation (Node 22.12+ recommended):

```powershell
cd frontend
npm ci
npm test
npm run build
cd ..
```

**Playwright browser tests** — require Playwright Chromium and a **disposable test database** because tests create/update data:

```powershell
cd frontend
npx playwright install chromium
npm run test:e2e
cd ..
```

Some officer/recruiter end-to-end scenarios require a dedicated test setup and may be skipped in the ordinary local environment. **Do not run data-mutating browser tests against a database you want to retain.** If the sample PDF fixture has been removed from this repository, restore a safe synthetic fixture and update the tests before expecting the resume E2E scenario to pass.

**Static release audit:**

```powershell
powershell -ExecutionPolicy Bypass -File scripts/verify-release.ps1 -StaticOnly
```

A static audit checks source/configuration properties; it does not replace runtime tests or security review.

## Example APIs

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/api/health` | Application health |
| `GET` | `/api/jobs` | Public job listings |
| `POST` | `/api/auth/register` | Student registration |
| `POST` | `/api/auth/login` | Login for supported roles |
| `GET` | `/api/auth/me` | Current authenticated user |
| `GET` | `/api/students/me/eligibility/{jobId}` | Student eligibility |
| `POST` | `/api/students/me/applications` | Submit a job application |

Additional routes in the source controllers handle company/recruiter provisioning, placement drives, resumes, job management, applications, and interviews. Protected routes require the appropriate JWT and role.

## Project structure

```text
campus-placement-portal/
├── backend/            # Spring Boot application, tests, migrations
├── frontend/           # React components and frontend/browser tests
├── database/           # SQL references
├── monitoring/         # Optional monitoring configuration
├── performance/        # Optional k6 scripts
├── scripts/            # Verification and utility scripts
├── screenshots/        # Screenshots added for this README
├── compose.yaml        # Local Docker Compose stack
├── .env.example        # Safe environment variable template
├── START_HERE.md       # Detailed setup and troubleshooting handbook
└── README.md
```

## Security and limitations

- Access is controlled with JWT authentication and role-based authorization; passwords are hashed.
- PDF resumes are intended to be private and subject to file restrictions.
- Signing out clears the frontend's in-memory token, **but does not revoke an issued JWT** before expiry.
- Production use still requires hardening such as rate limiting, token revocation, malware scanning for resumes, privacy/retention controls, managed database TLS, and verified backup restoration.
- No publicly hosted live demo is claimed here. Localhost links work only when the application is running on your machine.

## Project notes

Developed as a full-stack placement portal project to practice role-based application design, REST APIs, relational data modeling, testing, and containerized deployment.
