# Campus Placement Portal — Release verification matrix (Lesson 32)

**Evidence policy:** `NOT RUN` means no run was observed and is **not a pass**. Fill in date, OS, Git SHA, versions, logs/screenshots (redacted), and result after running each check. Never include passwords, JWTs, production resumes, or other personal data in evidence.

| ID | Verification | How to run or inspect | Current result | Evidence / notes |
|---|---|---|---|---|
| R01 | Static source/config readiness | `python scripts/release-audit.py` | PASS (static only) | `RELEASE_STATIC_AUDIT.json`: 12 PASS, 3 WARN, 0 FAIL, as packaged |
| R02 | Java compilation and all backend tests | `cd backend; mvn verify` (Docker required) | NOT RUN | Record Maven test summary |
| R03 | Flyway migrations on a **fresh disposable DB** | Integration tests / CI Compose job | NOT RUN | Check `flyway_schema_history` V1/V2 |
| R04 | React Vitest component tests | `cd frontend; npm install; npm test` | NOT RUN | Record actual test count and failures |
| R05 | React production build | `cd frontend; npm run build` | NOT RUN | Record output of Vite build |
| R06 | Disposable Docker full-stack smoke | GitHub Actions `docker-compose-smoke` | NOT RUN | Health, jobs JSON, HTML, Flyway |
| R07 | Browser public/student journey | `cd frontend; npm run test:e2e` against isolated stack | NOT RUN | Screenshot/trace only if safe |
| R08 | Browser officer→recruiter→student | GitHub Actions `browser-e2e` (ephemeral officer) | NOT RUN | Record result from CI |
| R09 | Role authorization boundaries | Java integration + browser negative tests | NOT RUN | Record 401/403 results |
| R10 | Resume PDF upload, download, delete | Browser E2E + focused backend tests | NOT RUN | Use synthetic fixture only |
| R11 | Versioned GHCR publication | Version-tag CI run | NOT RUN | Record image digest and tag |
| R12 | Production preflight | `bash scripts/production-preflight.sh` (server only) | NOT RUN | Secret-free summary only |
| R13 | HTTPS and production API smoke | `bash scripts/production-check.sh` (server only) | NOT RUN | Verify valid certificate and API JSON |
| R14 | Restore drill (MySQL and resumes) | Isolated staging restore procedure | NOT RUN | Document restored checksum/counts |
| R15 | k6 localhost smoke/baseline | `scripts/run-performance.ps1` | NOT RUN | Fill in `performance/REPORT_TEMPLATE.md` |
| R16 | Prometheus / Grafana / Alertmanager / Loki | Optional monitoring Compose overlays | NOT RUN | Scrapes, dashboards, logs, alerts |
| R17 | Manual role-based UX and mobile audit | Follow `VERIFICATION_MATRIX.md` | NOT RUN | Screenshots, browser/version |
| R18 | Dependency lockfile and deterministic install | Generate and commit `frontend/package-lock.json`; switch CI to `npm ci` | OPEN BLOCKER | No lockfile in Lesson 31 source |
| R19 | Security hardening signoff | Threat model; login throttling; JWT revocation; PDF malware scanning; dependency checks | OPEN BLOCKER | Must review before real student data |
| R20 | Deployment/operations approval | Domain, private DB + TLS, backups, rollback, monitoring, access control | OPEN BLOCKER | No production deployment verified |

## Release gate

**Do not announce production-ready** until R02–R17 have evidence as applicable, R18–R20 are resolved, and the owner has approved use of real accounts and data. Static checks prove only file presence and simple configuration invariants.

**Fast local commands (PowerShell, from project root):**

```powershell
python scripts/release-audit.py
powershell -ExecutionPolicy Bypass -File scripts/verify-release.ps1
```

For a read-only static audit only:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/verify-release.ps1 -StaticOnly
```

To run browser tests against an **already running local test stack**:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/verify-release.ps1 -IncludeBrowser
```

The script does **not** reset or delete MySQL data. Do **not** run the CI-only cleanup scripts manually: they deliberately use `docker compose down --volumes` for disposable CI resources.
