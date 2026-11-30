import http from 'k6/http';
import { sleep } from 'k6';
import { localBaseUrl, checkHealth, checkJobs } from './helpers.js';

const BASE_URL = localBaseUrl();

// Intentionally small baseline on a developer laptop; never a stress test.
// Thresholds are *starting guardrails*, not demonstrated SLOs.
export const options = {
  scenarios: {
    local_read_only: {
      executor: 'constant-vus',
      vus: 5,
      duration: '30s',
      gracefulStop: '10s',
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.01'],
    checks: ['rate>0.99'],
    'http_req_duration{endpoint:jobs}': ['p(95)<1500'],
    'http_req_duration{endpoint:health}': ['p(95)<1000'],
  },
};

export default function () {
  checkHealth(http.get(`${BASE_URL}/api/health`, { tags: { endpoint: 'health' } }));
  checkJobs(http.get(`${BASE_URL}/api/jobs`, { tags: { endpoint: 'jobs' } }));
  sleep(0.5);
}

// k6 invokes handleSummary after the test. Write reproducible, *measured*
// results; never insert made-up throughput or latency figures in reports.
export function handleSummary(data) {
  const metrics = data.metrics || {};
  const duration = metrics.http_req_duration?.values || {};
  const failure = metrics.http_req_failed?.values || {};
  const checks = metrics.checks?.values || {};
  const requests = metrics.http_reqs?.values || {};
  const summary = {
    generatedAtUtc: new Date().toISOString(),
    scenario: 'local_read_only',
    vus: 5,
    duration: '30s',
    requests: requests.count ?? null,
    requestsPerSecond: requests.rate ?? null,
    averageResponseMs: duration.avg ?? null,
    p95ResponseMs: duration['p(95)'] ?? null,
    p99ResponseMs: duration['p(99)'] ?? null,
    httpFailureRate: failure.rate ?? null,
    checkPassRate: checks.rate ?? null,
    thresholdResults: Object.fromEntries(Object.entries(metrics)
      .filter(([,m]) => m.thresholds)
      .map(([name,m]) => [name, m.thresholds])),
  };
  return {
    'performance/results/baseline-summary.json': JSON.stringify(summary, null, 2),
    stdout: '\nMeasured results written to performance/results/baseline-summary.json\n'
      + 'HTTP requests: ' + String(summary.requests ?? 'n/a') + '\n'
      + 'Overall p95: ' + String(summary.p95ResponseMs ?? 'n/a') + ' ms\n',
  };
}
