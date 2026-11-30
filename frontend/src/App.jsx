import { useEffect, useState } from 'react';
import JobCard from './JobCard.jsx';
import AuthPanel from './AuthPanel.jsx';

export default function App() {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [refreshKey, setRefreshKey] = useState(0);
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState('ALL');
  const visibleJobs = jobs.filter(job => {
    const matchesText = `${job.jobTitle ?? ''} ${job.companyName ?? ''}`.toLowerCase().includes(search.trim().toLowerCase());
    const matchesStatus = statusFilter === 'ALL' || job.status === statusFilter;
    return matchesText && matchesStatus;
  });

  useEffect(() => {
    const controller = new AbortController();

    async function loadJobs() {
      setLoading(true);
      setError('');
      try {
        const response = await fetch('/api/jobs', { signal: controller.signal });
        if (!response.ok) {
          throw new Error(`Server returned HTTP ${response.status}`);
        }
        const data = await response.json();
        if (!Array.isArray(data)) {
          throw new Error('Unexpected response: expected a list of jobs');
        }
        setJobs(data);
      } catch (err) {
        if (err.name !== 'AbortError') {
          setError(err.message || 'Unable to load jobs');
        }
      } finally {
        if (!controller.signal.aborted) setLoading(false);
      }
    }

    loadJobs();
    return () => controller.abort();
  }, [refreshKey]);

  return (
    <main id="main-content" className="page">
      <a className="skip-link" href="#jobs-heading">Skip to job listings</a>
      <header className="header">
        <div className="brand"><span className="brand-mark">CP</span><span>Campus Placement Portal</span></div>
        <span className="version">Full-stack placement management</span>
      </header>
      <section className="hero">
        <p className="eyebrow">PLACEMENT OPPORTUNITIES</p>
        <h1>Explore available jobs</h1>
        <p>Explore opportunities, manage applications and follow placement drives. Job listings are loaded securely through our Spring Boot API.</p>
      </section>
      <AuthPanel />

      <section aria-labelledby="jobs-heading" className="jobs-section">
        <div className="section-heading">
          <div>
            <h2 id="jobs-heading">Job listings</h2>
            <p>{!loading && !error ? `${jobs.length} job${jobs.length === 1 ? '' : 's'} found` : 'Fetching placement opportunities'}</p>
          </div>
          <button className="refresh-button" onClick={() => setRefreshKey(key => key + 1)} disabled={loading}>
            Refresh jobs
          </button>
        </div>
        <div className="job-toolbar" role="search" aria-label="Filter job listings">
          <label htmlFor="job-search">Search jobs or companies
            <input id="job-search" type="search" placeholder="e.g. Java developer" value={search}
              onChange={event => setSearch(event.target.value)} />
          </label>
          <label htmlFor="job-status-filter">Job status
            <select id="job-status-filter" value={statusFilter} onChange={event => setStatusFilter(event.target.value)}>
              <option value="ALL">All statuses</option>
              <option value="OPEN">Open</option>
              <option value="CLOSED">Closed</option>
            </select>
          </label>
        </div>
        {loading ? (
          <div className="message" role="status">Loading jobs from the backend...</div>
        ) : error ? (
          <div className="message error" role="alert">
            <strong>Couldn't load jobs.</strong>
            <span>{error}</span>
            <span>Check that MySQL and Spring Boot are running, then try again.</span>
            <button className="refresh-button" type="button" onClick={() => setRefreshKey(key => key + 1)}>Try again</button>
          </div>
        ) : jobs.length === 0 ? (
          <div className="message" role="status">No jobs have been added yet. Add sample jobs in MySQL and refresh.</div>
        ) : visibleJobs.length === 0 ? (
          <div className="message" role="status">
            No jobs match your filters.
            <button className="refresh-button" type="button" onClick={() => { setSearch(''); setStatusFilter('ALL'); }}>Clear filters</button>
          </div>
        ) : (
          <>
            <p className="results-count" role="status">Showing {visibleJobs.length} of {jobs.length} jobs</p>
            <div className="job-grid">
              {visibleJobs.map(job => <JobCard key={job.jobId} job={job} />)}
            </div>
          </>
        )}
      </section>
      <footer>Recruiters can manage their own company jobs. Students can check eligibility and apply for jobs.</footer>
    </main>
  );
}
