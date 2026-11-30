import { useEffect, useState } from 'react';

export default function StudentApplicationsPanel({ token }) {
  const [jobs, setJobs] = useState([]);
  const [applications, setApplications] = useState([]);
  const [eligibility, setEligibility] = useState({});
  const [busyJob, setBusyJob] = useState(null);
  const [loading, setLoading] = useState(true);
  const [message, setMessage] = useState('');
  const auth = { Authorization: `Bearer ${token}` };

  async function fetchJson(url, options = {}) {
    const response = await fetch(url, { ...options, headers: { ...auth, ...options.headers } });
    if (!response.ok) throw new Error(`Request failed (HTTP ${response.status})`);
    return response.json();
  }
  async function load() {
    setLoading(true); setMessage('');
    try {
      const [jobRows, applicationRows] = await Promise.all([
        fetchJson('/api/jobs'), fetchJson('/api/students/me/applications')
      ]);
      setJobs(jobRows); setApplications(applicationRows);
    } catch (error) { setMessage(error.message); }
    finally { setLoading(false); }
  }
  useEffect(() => { load(); }, [token]);

  async function check(jobId) {
    setBusyJob(jobId); setMessage('');
    try {
      const result = await fetchJson(`/api/students/me/eligibility/${jobId}`);
      setEligibility(previous => ({ ...previous, [jobId]: result }));
    } catch (error) { setMessage(error.message); }
    finally { setBusyJob(null); }
  }
  async function apply(jobId) {
    setBusyJob(jobId); setMessage('');
    try {
      await fetchJson('/api/students/me/applications', {
        method: 'POST', headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ jobId })
      });
      setMessage('Application submitted successfully.');
      setEligibility(previous => ({ ...previous, [jobId]: { eligible: false, reason: 'Already applied' } }));
      await load();
    } catch (error) { setMessage(error.message); }
    finally { setBusyJob(null); }
  }

  return (
    <section className="profile-panel" aria-labelledby="applications-heading">
      <h3 id="applications-heading">Job eligibility and applications</h3>
      <p>Check the minimum CGPA, then apply. The backend validates your eligibility again when you submit.</p>
      {message && <p role="status" className="auth-message">{message}</p>}
      {loading ? <p role="status">Loading applications...</p> : <>
        <div className="job-grid">
          {jobs.map(job => {
            const result = eligibility[job.jobId];
            const applied = applications.some(app => app.jobId === job.jobId);
            return <article className="job-card" key={job.jobId}>
              <strong>{job.jobTitle}</strong><p>{job.companyName}</p>
              <p>Min. CGPA: {job.minimumCgpa} · Deadline: {job.applicationDeadline}</p>
              <p>Status: {job.status}</p>
              {applied ? <p>Already applied</p> : <>
                <button disabled={busyJob !== null} onClick={() => check(job.jobId)}>Check eligibility</button>
                {result && <p role="status">{result.reason}</p>}
                {result?.eligible && <button disabled={busyJob !== null} onClick={() => apply(job.jobId)}>Apply now</button>}
              </>}
            </article>;
          })}
        </div>
        <h4>My applications</h4>
        {applications.length === 0 ? <p>No applications submitted yet.</p> : <ul>
          {applications.map(app => <li key={app.applicationId}>
            {app.jobTitle} — {app.companyName}: <strong>{app.status}</strong>
          </li>)}
        </ul>}
      </>}
    </section>
  );
}
