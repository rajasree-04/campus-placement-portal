// Safety-first shared helpers for local-only, read-only load tests.
// No arbitrary URLs, request bodies, account creation, or credential use.
import { check } from 'k6';

export function localBaseUrl() {
  const value = (__ENV.P1_BASE_URL || 'http://127.0.0.1:5173').replace(/\/$/, '');
  // Strictly restrict tests to localhost or Docker Desktop host bridge.
  // Reject paths, query strings, credentials, alternate schemes and nonlocal hosts.
  if (!/^http:\/\/(127\.0\.0\.1|localhost|host\.docker\.internal):(?:5173|8080)$/.test(value)) {
    throw new Error('Refusing non-local performance target. Use localhost/127.0.0.1/host.docker.internal on port 5173 or 8080.');
  }
  return value;
}

export function checkHealth(res) {
  check(res, {
    'health returns HTTP 200': r => r.status === 200,
    'health reports UP': r => { try { return r.json('status') === 'UP'; } catch { return false; } },
  });
}

export function checkJobs(res) {
  check(res, {
    'jobs returns HTTP 200': r => r.status === 200,
    'jobs body is JSON array': r => { try { return Array.isArray(r.json()); } catch { return false; } },
  });
}
