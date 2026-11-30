import { useState } from 'react';

const MAX_SIZE = 5 * 1024 * 1024;

export default function ResumePanel({ token, hasResume, onChanged }) {
  const [file, setFile] = useState(null);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState('');
  const [isError, setIsError] = useState(false);

  async function upload(event) {
    event.preventDefault();
    if (!file) { setIsError(true); return setMessage('Choose a PDF first.'); }
    if (!file.name.toLowerCase().endsWith('.pdf') || file.size > MAX_SIZE) {
      setIsError(true);
      return setMessage('Choose a PDF smaller than or equal to 5 MB.');
    }
    setBusy(true);
    setMessage('');
    setIsError(false);
    const body = new FormData();
    body.append('file', file);
    try {
      const response = await fetch('/api/students/me/resume', {
        method: 'POST',
        headers: { Authorization: `Bearer ${token}` },
        body
      });
      if (!response.ok) throw new Error(`Upload failed (HTTP ${response.status})`);
      setFile(null);
      setMessage('Resume uploaded successfully.');
      onChanged();
    } catch (error) { setIsError(true); setMessage(error.message); }
    finally { setBusy(false); }
  }

  async function download() {
    setBusy(true);
    setMessage('');
    setIsError(false);
    try {
      const response = await fetch('/api/students/me/resume', {
        headers: { Authorization: `Bearer ${token}` }
      });
      if (!response.ok) throw new Error(`Download failed (HTTP ${response.status})`);
      const blob = await response.blob();
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = 'resume.pdf';
      document.body.appendChild(link);
      link.click();
      link.remove();
      URL.revokeObjectURL(url);
    } catch (error) { setIsError(true); setMessage(error.message); }
    finally { setBusy(false); }
  }

  async function remove() {
    if (!window.confirm('Delete your uploaded resume?')) return;
    setBusy(true);
    setMessage('');
    setIsError(false);
    try {
      const response = await fetch('/api/students/me/resume', {
        method: 'DELETE',
        headers: { Authorization: `Bearer ${token}` }
      });
      if (!response.ok) throw new Error(`Delete failed (HTTP ${response.status})`);
      setMessage('Resume removed.');
      onChanged();
    } catch (error) { setIsError(true); setMessage(error.message); }
    finally { setBusy(false); }
  }

  return (
    <section className="resume-panel" aria-label="Resume upload">
      <h4>My resume (PDF)</h4>
      <p>{hasResume ? 'A resume is saved to your account.' : 'No resume uploaded yet.'}</p>
      <form onSubmit={upload}>
        <label>Choose a PDF, up to 5 MB
          <input type="file" accept=".pdf,application/pdf" disabled={busy}
            onChange={event => setFile(event.target.files?.[0] ?? null)} />
        </label>
        <button type="submit" disabled={busy || !file}>{busy ? 'Working...' : hasResume ? 'Replace resume' : 'Upload resume'}</button>
      </form>
      {hasResume && <div className="resume-actions">
        <button type="button" disabled={busy} onClick={download}>Download my resume</button>
        <button type="button" disabled={busy} onClick={remove}>Delete resume</button>
      </div>}
      {message && <p role={isError ? 'alert' : 'status'} className={`auth-message ${isError ? 'auth-error' : ''}`}>{message}</p>}
    </section>
  );
}
