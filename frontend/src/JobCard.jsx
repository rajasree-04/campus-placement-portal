function formatSalary(value) {
  if (value === null || value === undefined) return 'Not specified';
  return `${Number(value).toLocaleString('en-IN', { maximumFractionDigits: 2 })} LPA`;
}

export default function JobCard({ job }) {
  const isOpen = job.status === 'OPEN';
  const deadline = job.applicationDeadline
    ? new Date(`${job.applicationDeadline}T00:00:00`).toLocaleDateString('en-IN', {
        day: 'numeric', month: 'short', year: 'numeric'
      })
    : 'Not specified';

  return (
    <article className="job-card">
      <div className="job-card-top">
        <div>
          <p className="company-name">{job.companyName}</p>
          <h3>{job.jobTitle}</h3>
        </div>
        <span className={`status ${isOpen ? 'open' : 'closed'}`}>{job.status}</span>
      </div>
      <dl className="job-details">
        <div><dt>Minimum CGPA</dt><dd>{job.minimumCgpa}</dd></div>
        <div><dt>Salary</dt><dd>{formatSalary(job.salaryLpa)}</dd></div>
        <div><dt>Deadline</dt><dd>{deadline}</dd></div>
      </dl>
      <p className="card-note">Sign in as a student to check eligibility and apply.</p>
    </article>
  );
}
