import http from 'k6/http';
import { localBaseUrl, checkHealth, checkJobs } from './helpers.js';

const BASE_URL = localBaseUrl();
export const options = {
  vus: 1,
  iterations: 5,
  thresholds: {
    http_req_failed: ['rate<0.01'],
    checks: ['rate>0.99'],
  },
};

export default function () {
  checkHealth(http.get(`${BASE_URL}/api/health`, { tags: { endpoint: 'health' } }));
  checkJobs(http.get(`${BASE_URL}/api/jobs`, { tags: { endpoint: 'jobs' } }));
}
