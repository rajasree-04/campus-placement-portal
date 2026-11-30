param(
    [ValidateSet('smoke', 'baseline')]
    [string]$Scenario = 'smoke',
    [string]$BaseUrl = 'http://127.0.0.1:5173'
)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot

# Reject non-local destinations even if a user specifies a custom URL.
if ($BaseUrl -notmatch '^http://(127\.0\.0\.1|localhost|host\.docker\.internal):(5173|8080)/?$') {
    throw 'For safety, performance tests run only against localhost/127.0.0.1 or the Docker Desktop host bridge on ports 5173/8080.'
}
if (-not (Get-Command k6 -ErrorAction SilentlyContinue)) {
    throw 'k6 was not found. Install k6 from the official Grafana instructions, then reopen PowerShell.'
}
$env:P1_BASE_URL = $BaseUrl.TrimEnd('/')
$results = Join-Path $root 'performance/results'
New-Item -Path $results -ItemType Directory -Force | Out-Null
try {
    Write-Host "Checking $env:P1_BASE_URL/api/health before sending any test requests..."
    $health = Invoke-RestMethod -Uri "$env:P1_BASE_URL/api/health" -TimeoutSec 10
    if ($health.status -ne 'UP') { throw 'Health endpoint did not return status UP.' }
    Push-Location $root
    try {
        & k6 run "performance/$Scenario.js"
        if ($LASTEXITCODE -ne 0) { throw "k6 $Scenario failed (exit $LASTEXITCODE)." }
    } finally { Pop-Location }
} finally {
    Remove-Item Env:P1_BASE_URL -ErrorAction SilentlyContinue
}
