# Lesson 27 verification. Runs commands locally; does not change databases manually.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Write-Host 'Checking Java, Maven, Docker and Node...' -ForegroundColor Cyan
java -version
mvn -version
docker info --format '{{.ServerVersion}}'
node --version
npm --version
Push-Location (Join-Path $root 'backend')
try {
    Write-Host 'Running complete backend suite (includes disposable Testcontainers MySQL)...' -ForegroundColor Cyan
    & mvn --batch-mode --no-transfer-progress verify
    if ($LASTEXITCODE -ne 0) { throw 'Maven verification failed' }
} finally { Pop-Location }
Push-Location (Join-Path $root 'frontend')
try {
    Write-Host 'Installing and testing frontend...' -ForegroundColor Cyan
    & npm install --no-audit --no-fund
    if ($LASTEXITCODE -ne 0) { throw 'npm install failed' }
    & npm test
    if ($LASTEXITCODE -ne 0) { throw 'Vitest failed' }
    & npm run build
    if ($LASTEXITCODE -ne 0) { throw 'React build failed' }
} finally { Pop-Location }
Write-Host 'PASS: Local Maven suite, React tests and React build.' -ForegroundColor Green
Write-Host 'Next: perform manual browser checks in VERIFICATION_MATRIX.md.'
