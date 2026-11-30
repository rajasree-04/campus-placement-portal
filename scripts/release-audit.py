#!/usr/bin/env python3
"""Non-destructive static release-readiness audit. Never runs Docker or modifies data."""
from __future__ import annotations

import argparse
import json
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--json', action='store_true', help='Print machine-readable results')
    parser.add_argument('--strict', action='store_true', help='Fail on warnings as well as failures')
    parser.add_argument('--output', type=Path, help='Optional JSON output path')
    args = parser.parse_args()
    results: list[dict[str, str]] = []

    def check(name: str, ok: bool, detail: str, *, warning: bool = False):
        results.append({'name': name, 'status': 'PASS' if ok else ('WARN' if warning else 'FAIL'), 'detail': detail})

    required = [
        'backend/pom.xml', 'frontend/package.json', 'frontend/src/App.jsx',
        'compose.yaml', 'compose.prod.yaml', 'compose.e2e.yaml',
        '.github/workflows/ci.yml', 'frontend/playwright.config.js',
        'scripts/ci-smoke.sh', 'scripts/e2e-ci.sh',
        'scripts/production-preflight.sh', 'scripts/production-check.sh',
        'database/lesson17_existing_database_preflight.sql',
        'backend/src/main/resources/db/migration/V1__complete_legacy_schema.sql',
        'backend/src/main/resources/db/migration/V2__index_job_status_deadline.sql',
        'VERIFICATION_MATRIX.md', 'RUNBOOK_ALERTS.md', 'RUNBOOK_LOGGING.md',
    ]
    missing = [f for f in required if not (ROOT / f).is_file()]
    check('Required release files', not missing, 'All expected files present' if not missing else 'Missing: ' + ', '.join(missing))

    try:
        pkg = json.loads((ROOT / 'frontend/package.json').read_text(encoding='utf-8'))
        scripts = pkg['scripts']
        expected_scripts = ['test', 'build', 'test:e2e']
        check('Frontend scripts', all(k in scripts for k in expected_scripts), f"Configured: {', '.join(sorted(scripts))}")
    except (ValueError, KeyError, OSError) as exc:
        check('Frontend scripts', False, str(exc))

    lockfile = ROOT / 'frontend/package-lock.json'
    check('Reproducible frontend dependencies', lockfile.is_file(),
          'package-lock.json present' if lockfile.exists() else
          'No package-lock.json: run npm install in frontend, commit lockfile, replace CI npm install with npm ci', warning=True)

    try:
        ET.parse(ROOT / 'backend/pom.xml')
        check('Maven POM XML', True, 'Valid XML')
    except (ET.ParseError, OSError) as exc:
        check('Maven POM XML', False, str(exc))

    try:
        ci = (ROOT / '.github/workflows/ci.yml').read_text(encoding='utf-8')
        jobs = ['backend-tests', 'frontend-build', 'docker-compose-smoke', 'browser-e2e', 'publish-ghcr']
        missing_jobs = [j for j in jobs if not re.search(r'^  ' + re.escape(j) + r':', ci, re.M)]
        check('CI verification and publishing jobs', not missing_jobs,
              'All 5 jobs defined' if not missing_jobs else f'Missing: {missing_jobs}')
        check('Publish gated by browser tests', bool(re.search(r'publish-ghcr:.*?needs:\s*\[[^\]]*browser-e2e', ci, re.S)),
              'Publish job depends on browser-e2e')
        check('Publish restricted to tags', "startsWith(github.ref, 'refs/tags/v')" in ci,
              'Publishing condition requires a version tag')
    except OSError as exc:
        check('CI verification jobs', False, str(exc))

    try:
        prod = (ROOT / 'compose.prod.yaml').read_text(encoding='utf-8')
        check('Production image digests', '${BACKEND_DIGEST' in prod and '${FRONTEND_DIGEST' in prod,
              'Digest-pinned application images configured')
        check('Production backend not host-published', bool(re.search(r'(?ms)^  backend:\n(?:(?!^  [a-z_-]+:).)*?^    # No ports:', prod)),
              'Backend port is not published in production template')
        check('No local MySQL in production template', not bool(re.search(r'(?m)^  db:', prod)),
              'Production requires external managed database')
    except OSError as exc:
        check('Production Compose template', False, str(exc))

    gitignore = (ROOT / '.gitignore').read_text(encoding='utf-8')
    check('Local secrets excluded from Git', '.env' in gitignore and '.env.*' in gitignore,
          'Environment files excluded (except intentionally tracked examples)')
    unsafe_files = [str(p.relative_to(ROOT)) for p in (ROOT / '.env', ROOT / 'deploy/.env.production') if p.exists()]
    check('No local credential files in release package', not unsafe_files,
          'No real .env files present' if not unsafe_files else 'Local configuration present: '+', '.join(unsafe_files))

    junit_files = list((ROOT / 'backend/src/test').rglob('*Test.java'))
    frontend_tests = list((ROOT / 'frontend/src/__tests__').glob('*.test.jsx'))
    browser_tests = list((ROOT / 'frontend/e2e').glob('*.spec.js'))
    check('Automated test source present', bool(junit_files and frontend_tests and browser_tests),
          f'{len(junit_files)} Java, {len(frontend_tests)} React test files, {len(browser_tests)} browser spec files')

    check('Actual runtime results', False,
          'Not verified by this static audit: Maven, Vitest, Playwright, Docker, k6, deployment, backups, TLS', warning=True)
    check('Security/reliability signoff', False,
          'Manual review still required: rate limits, token revocation, PDF malware scanning, managed database TLS and restore drill', warning=True)

    failures = sum(r['status'] == 'FAIL' for r in results)
    warnings = sum(r['status'] == 'WARN' for r in results)
    summary = {'checks': results, 'counts': {'pass': len(results) - failures - warnings, 'warn': warnings, 'fail': failures},
               'message': 'Static checks only; a PASS is not evidence of a successful runtime test.'}
    if args.output:
        args.output.parent.mkdir(parents=True, exist_ok=True)
        args.output.write_text(json.dumps(summary, indent=2) + '\n', encoding='utf-8')
    if args.json:
        print(json.dumps(summary, indent=2))
    else:
        for r in results:
            print(f"[{r['status']:4}] {r['name']}: {r['detail']}")
        print(f"\n{summary['counts']} — {summary['message']}")
    return 1 if failures or (args.strict and warnings) else 0


if __name__ == '__main__':
    sys.exit(main())
