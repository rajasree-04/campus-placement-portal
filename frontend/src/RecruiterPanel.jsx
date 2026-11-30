import { useCallback, useEffect, useState } from 'react';

const blank = {
  jobTitle: '', jobDescription: '', minimumCgpa: '', salaryLpa: '',
  applicationDeadline: '', status: 'OPEN'
};

export default function RecruiterPanel({ token }) {
  const [jobs, setJobs] = useState([]);
  const [form, setForm] = useState(blank);
  const [editingId, setEditingId] = useState(null);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [busy, setBusy] = useState(false);
  const [loading, setLoading] = useState(true);

  const load = useCallback(async (signal) => {
    const res = await fetch('/api/recruiter/jobs', {
      headers: { Authorization: `Bearer ${token}` }, signal
    });
    if (!res.ok) throw new Error(`Could not load your jobs (HTTP ${res.status})`);
    return res.json();
  }, [token]);

  useEffect(() => {
    const controller = new AbortController();
    load(controller.signal).then(data => setJobs(data)).catch(err => {
      if (err.name !== 'AbortError') setError(err.message);
    }).finally(() => { if (!controller.signal.aborted) setLoading(false); });
    return () => controller.abort();
  }, [load]);

  function change(e) {
    const { name, value } = e.target;
    setForm(previous => ({ ...previous, [name]: value }));
  }

  function edit(job) {
    setEditingId(job.jobId);
    setForm({
      jobTitle: job.jobTitle, jobDescription: '', minimumCgpa: job.minimumCgpa,
      salaryLpa: job.salaryLpa ?? '', applicationDeadline: job.applicationDeadline,
      status: job.status
    });
    setMessage('Editing job. Description is not returned by the public API; reenter it if needed.');
  }

  async function submit(e) {
    e.preventDefault(); setBusy(true); setError(''); setMessage('');
    try {
      const payload = {
        ...form,
        minimumCgpa: Number(form.minimumCgpa),
        salaryLpa: form.salaryLpa === '' ? null : Number(form.salaryLpa)
      };
      const res = await fetch(editingId ? `/api/recruiter/jobs/${editingId}` : '/api/recruiter/jobs', {
        method: editingId ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
        body: JSON.stringify(payload)
      });
      if (!res.ok) throw new Error(`Save failed (HTTP ${res.status}). Check the form and deadline.`);
      setJobs(await load());
      setEditingId(null); setForm(blank);
      setMessage('Job saved successfully.');
    } catch (err) { setError(err.message); }
    finally { setBusy(false); }
  }

  return (
    <section className="recruiter-panel">
      <h3>Manage your company's jobs</h3>
      <p>Your company is determined by your account, not by a company ID supplied in the form.</p>
      <form className="recruiter-form" onSubmit={submit}>
        <label>Job title<input name="jobTitle" required maxLength="150" value={form.jobTitle} onChange={change} /></label>
        <label>Minimum CGPA<input type="number" name="minimumCgpa" required step="0.01" min="0" max="10" value={form.minimumCgpa} onChange={change} /></label>
        <label>Salary (LPA; optional)<input type="number" name="salaryLpa" min="0" step="0.01" value={form.salaryLpa} onChange={change} /></label>
        <label>Application deadline<input type="date" name="applicationDeadline" required value={form.applicationDeadline} onChange={change} /></label>
        <label>Status<select name="status" value={form.status} onChange={change}><option>OPEN</option><option>CLOSED</option></select></label>
        <label className="full">Job description<textarea name="jobDescription" value={form.jobDescription} onChange={change} rows="3" maxLength="65000" /></label>
        <div className="full recruiter-actions">
          <button disabled={busy} type="submit">{busy ? 'Saving…' : editingId ? 'Update job' : 'Post job'}</button>
          {editingId && <button type="button" onClick={() => { setEditingId(null); setForm(blank); }}>Cancel edit</button>}
        </div>
      </form>
      {error && <p role="alert" className="recruiter-error">{error}</p>}
      {message && <p role="status">{message}</p>}
      <h4>Your company's job postings</h4>
      {loading ? <p>Loading…</p> : jobs.length === 0 ? <p>No jobs found.</p> : (
        <ul className="recruiter-jobs">{jobs.map(job =>
          <li key={job.jobId}>
            <span>{job.jobTitle} · {job.companyName} · {job.status}</span>
            <button type="button" onClick={() => edit(job)}>Edit</button>
          </li>
        )}</ul>
      )}
    </section>
  );
}
