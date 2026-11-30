# Lesson 32: Non-destructive verification runner.
# Requires Python 3, Maven, Java, Node/npm and (for full suites) Docker Desktop.
param(
  [switch]$StaticOnly,
  [switch]$IncludeBrowser,
  [switch]$IncludePerformance
)
$ErrorActionPreference = 'Stop'
Set-StrictMode -Version Latest
$root = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path

function Run-Step([string]$title, [string]$cmd, [string[]]$arguments, [string]$folder) {
  Write-Host "`n===== $title =====" -ForegroundColor Cyan
  Push-Location $folder
  try {
    & $cmd @arguments
    if ($LASTEXITCODE -ne 0) { throw "$title failed (exit $LASTEXITCODE)" }
  } finally { Pop-Location }
}

Run-Step 'Static release audit' 'python' @('scripts/release-audit.py') $root
if ($StaticOnly) {
  Write-Host 'Static-only mode complete. Runtime tests were not run.'
  exit 0
}
Run-Step 'Docker engine availability' 'docker' @('info', '--format', '{{.ServerVersion}}') $root
Run-Step 'Backend unit and integration tests' 'mvn' @('--batch-mode', '--no-transfer-progress', 'verify') (Join-Path $root 'backend')
Run-Step 'Install frontend dependencies' 'npm' @('install', '--no-audit', '--no-fund') (Join-Path $root 'frontend')
Run-Step 'React component tests' 'npm' @('test') (Join-Path $root 'frontend')
Run-Step 'React production build' 'npm' @('run', 'build') (Join-Path $root 'frontend')
if ($IncludeBrowser) {
  Write-Host 'Browser tests assume your LOCAL application is already running and reachable on http://127.0.0.1:5173.' -ForegroundColor Yellow
  Write-Host 'This mode does not create an officer account or reset databases.' -ForegroundColor Yellow
  Run-Step 'Install Chromium' 'npx' @('playwright', 'install', 'chromium') (Join-Path $root 'frontend')
  Run-Step 'Public and student browser tests' 'npm' @('run', 'test:e2e') (Join-Path $root 'frontend')
}
if ($IncludePerformance) {
  Write-Host 'This is a localhost-only read-only test; ensure the local app is running.' -ForegroundColor Yellow
  Run-Step 'k6 smoke test' 'powershell' @('-ExecutionPolicy','Bypass','-File','scripts/run-performance.ps1','-Scenario','smoke') $root
}
Write-Host "`nVerification commands finished. Record observed results in RELEASE_VERIFICATION_MATRIX.md." -ForegroundColor Green
