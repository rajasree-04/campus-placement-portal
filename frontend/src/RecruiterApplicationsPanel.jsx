import { useState } from 'react';
export default function RecruiterApplicationsPanel({ token }) {
  const [jobId, setJobId] = useState('');
  const [applications, setApplications] = useState([]);
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);
  async function load(selected = jobId) {
    if (!selected) { setMessage('Enter a job ID first.'); return; }
    setBusy(true); setMessage('');
    try {
      const response = await fetch(`/api/recruiter/jobs/${selected}/applications`, {
        headers: { Authorization: `Bearer ${token}` }
      });
      if (!response.ok) throw new Error(`Unable to read applications (HTTP ${response.status})`);
      setApplications(await response.json());
    } catch (error) { setApplications([]); setMessage(error.message); }
    finally { setBusy(false); }
  }
  async function update(app, status) {
    setBusy(true); setMessage('');
    try {
      const response = await fetch(`/api/recruiter/jobs/${jobId}/applications/${app.applicationId}`, {
        method: 'PATCH', headers: {
          Authorization: `Bearer ${token}`, 'Content-Type': 'application/json'
        }, body: JSON.stringify({ status })
      });
      if (!response.ok) throw new Error(`Update failed (HTTP ${response.status})`);
      await load();
    } catch (error) { setMessage(error.message); setBusy(false); }
  }
  return <section className="profile-panel" aria-labelledby="review-heading">
    <h3 id="review-heading">Review job applications</h3>
    <p>Enter a job ID belonging to your company. Other companies' applications are not accessible.</p>
    <label>Job ID <input type="number" min="1" value={jobId} onChange={e => setJobId(e.target.value)}/></label>
    <button disabled={busy} onClick={() => load()}>Load applicants</button>
    {message && <p role="status">{message}</p>}
    {applications.length === 0 ? <p>No applications loaded.</p> :
      <ul>{applications.map(app => <li key={app.applicationId}>
        <strong>{app.studentRollNumber}</strong> · CGPA {app.studentCgpa} · {app.status}
        {app.status === 'APPLIED' && <>
          <button disabled={busy} onClick={() => update(app, 'SHORTLISTED')}>Shortlist</button>
          <button disabled={busy} onClick={() => update(app, 'REJECTED')}>Reject</button>
        </>}
        {app.status === 'SHORTLISTED' && <>
          <button disabled={busy} onClick={() => update(app, 'SELECTED')}>Select</button>
          <button disabled={busy} onClick={() => update(app, 'REJECTED')}>Reject</button>
        </>}
      </li>)}</ul>}
  </section>;
}
