import ResumePanel from './ResumePanel.jsx';
import { useEffect, useState } from 'react';

const empty = { rollNumber: '', branch: '', cgpa: '', graduationYear: '' };

export default function StudentProfilePanel({ token }) {
  const [form, setForm] = useState(empty);
  const [exists, setExists] = useState(false);
  const [hasResume, setHasResume] = useState(false);
  const [reloadKey, setReloadKey] = useState(0);
  const [loading, setLoading] = useState(true);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState('');

  useEffect(() => {
    const controller = new AbortController();
    async function load() {
      setLoading(true);
      setMessage('');
      try {
        const response = await fetch('/api/students/me', {
          headers: { Authorization: `Bearer ${token}` },
          signal: controller.signal
        });
        if (response.status === 404) {
          setExists(false);
          setHasResume(false);
          setForm(empty);
        } else if (!response.ok) {
          throw new Error(`Profile load failed (HTTP ${response.status})`);
        } else {
          const data = await response.json();
          setExists(true);
          setHasResume(Boolean(data.resumeUrl));
          setForm({
            rollNumber: data.rollNumber,
            branch: data.branch,
            cgpa: String(data.cgpa),
            graduationYear: String(data.graduationYear)
          });
        }
      } catch (err) {
        if (err.name !== 'AbortError') setMessage(err.message);
      } finally {
        if (!controller.signal.aborted) setLoading(false);
      }
    }
    load();
    return () => controller.abort();
  }, [token, reloadKey]);

  function change(event) {
    const { name, value } = event.target;
    setForm(previous => ({ ...previous, [name]: value }));
  }

  async function save(event) {
    event.preventDefault();
    setBusy(true);
    setMessage('');
    try {
      const response = await fetch('/api/students/me', {
        method: exists ? 'PUT' : 'POST',
        headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}` },
        body: JSON.stringify({
          rollNumber: form.rollNumber.trim(),
          branch: form.branch.trim(),
          cgpa: Number(form.cgpa),
          graduationYear: Number(form.graduationYear)
        })
      });
      if (!response.ok) {
        if (response.status === 409) throw new Error('Profile or roll number already exists. Check your details.');
        if (response.status === 400) throw new Error('Check CGPA (0–10), year and required fields.');
        if (response.status === 401) throw new Error('Session expired. Sign out and log in again.');
        throw new Error(`Could not save profile (HTTP ${response.status})`);
      }
      const data = await response.json();
      setExists(true);
      setHasResume(Boolean(data.resumeUrl));
      setForm({ rollNumber: data.rollNumber, branch: data.branch, cgpa: String(data.cgpa), graduationYear: String(data.graduationYear) });
      setMessage('Profile saved successfully.');
    } catch (err) {
      setMessage(err.message);
    } finally { setBusy(false); }
  }

  return (
    <section className="profile-panel" aria-labelledby="profile-heading">
      <h3 id="profile-heading">My academic profile</h3>
      {loading ? <p role="status">Loading profile...</p> : (
        <form onSubmit={save} className="profile-form">
          <label>Roll number
            <input name="rollNumber" value={form.rollNumber} onChange={change} maxLength={30} required placeholder="CSE101" />
          </label>
          <label>Branch
            <input name="branch" value={form.branch} onChange={change} maxLength={50} required placeholder="CSE" />
          </label>
          <label>CGPA
            <input name="cgpa" type="number" value={form.cgpa} onChange={change} min="0" max="10" step="0.01" required placeholder="8.50" />
          </label>
          <label>Graduation year
            <input name="graduationYear" type="number" value={form.graduationYear} onChange={change} min="2020" max="2100" step="1" required placeholder="2027" />
          </label>
          <button type="submit" disabled={busy}>{busy ? 'Saving...' : exists ? 'Update profile' : 'Create profile'}</button>
        </form>
      )}
      {exists && !loading && <ResumePanel token={token} hasResume={hasResume} onChanged={() => setReloadKey(k => k + 1)} />}
      {message && <p role="status" className="auth-message">{message}</p>}
      <p className="auth-note">Only your signed-in account can read or edit this profile. Resume files are private and can be accessed only through your authenticated account.</p>
    </section>
  );
}
