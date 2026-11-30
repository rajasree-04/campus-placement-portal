import { useEffect, useState } from 'react';

const labels = {
  APPLIED: 'Applied', SHORTLISTED: 'Shortlisted',
  REJECTED: 'Rejected', SELECTED: 'Selected'
};

export default function OfficerDashboard({ token }) {
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [refresh, setRefresh] = useState(0);

  useEffect(() => {
    const controller = new AbortController();
    async function load() {
      setLoading(true);
      setError('');
      try {
        const response = await fetch('/api/officer/dashboard', {
          headers: { Authorization: `Bearer ${token}` },
          signal: controller.signal
        });
        if (!response.ok) throw new Error(`HTTP ${response.status}`);
        const data = await response.json();
        if (!controller.signal.aborted) setSummary(data);
      } catch (err) {
        if (err.name !== 'AbortError') setError(err.message || 'Unable to load dashboard');
      } finally {
        if (!controller.signal.aborted) setLoading(false);
      }
    }
    load();
    return () => controller.abort();
  }, [token, refresh]);

  const metrics = summary ? [
    ['Registered students', summary.registeredStudents],
    ['Completed profiles', summary.completedStudentProfiles],
    ['Companies', summary.companies],
    ['Total jobs', summary.totalJobs],
    ['Open jobs', summary.openJobs],
    ['Applications', summary.totalApplications],
    ['Unique applicants', summary.distinctApplicants]
  ] : [];

  return (
    <section className="officer-dashboard" aria-labelledby="officer-heading">
      <div className="section-heading">
        <div><h2 id="officer-heading">Placement officer dashboard</h2>
          <p>Read-only overview from the live MySQL database</p></div>
        <button type="button" onClick={() => setRefresh(x => x + 1)} disabled={loading}>Refresh</button>
      </div>
      {loading ? <p role="status">Loading statistics...</p> : error ? (
        <p role="alert" className="message error">Could not load: {error}</p>
      ) : summary && <>
        <div className="officer-metrics">
          {metrics.map(([label, value]) => (
            <div className="officer-metric" key={label}>
              <span>{label}</span><strong>{value}</strong>
            </div>
          ))}
        </div>
        <h3>Application status breakdown</h3>
        <div className="officer-statuses">
          {Object.entries(labels).map(([key, label]) => (
            <div className="officer-status" key={key}>
              <span>{label}</span><strong>{summary.applicationStatuses?.[key] ?? 0}</strong>
            </div>
          ))}
        </div>
        <p className="auth-note">Selected applications are not necessarily unique placed students. This dashboard does not calculate a placement rate.</p>
      </>}
    </section>
  );
}
