import StudentInterviewsPanel from './StudentInterviewsPanel.jsx';
import RecruiterInterviewsPanel from './RecruiterInterviewsPanel.jsx';
import OfficerDriveJobsPanel from './OfficerDriveJobsPanel.jsx';
import OfficerManagement from './OfficerManagement.jsx';
import OfficerDashboard from './OfficerDashboard.jsx';
import StudentApplicationsPanel from './StudentApplicationsPanel.jsx';
import RecruiterApplicationsPanel from './RecruiterApplicationsPanel.jsx';
import { useState } from 'react';
import StudentProfilePanel from './StudentProfilePanel.jsx';
import RecruiterPanel from './RecruiterPanel.jsx';

export default function AuthPanel() {
  const [mode, setMode] = useState('register');
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [token, setToken] = useState(''); // Memory only: not localStorage.
  const [profile, setProfile] = useState(null);
  const [busy, setBusy] = useState(false);
  const [message, setMessage] = useState('');
  const [messageIsError, setMessageIsError] = useState(false);
  const [showPassword, setShowPassword] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setMessage('');
    setMessageIsError(false);
    try {
      const registering = mode === 'register';
      const response = await fetch(`/api/auth/${registering ? 'register' : 'login'}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(registering ? { fullName, email, password } : { email, password })
      });
      if (!response.ok) {
        if (response.status === 409) throw new Error('Email already registered. Try logging in.');
        if (response.status === 401) throw new Error('Invalid email or password.');
        if (response.status === 400) throw new Error('Check your details. Registration password must contain 12–72 characters and at most 72 UTF-8 bytes.');
        throw new Error(`Request failed (HTTP ${response.status}).`);
      }
      const result = await response.json();
      setPassword('');
      if (registering) {
        setMode('login');
        setMessage('Account created! Sign in using the same email and password.');
      } else {
        setToken(result.accessToken);
        const meResponse = await fetch('/api/auth/me', {
          headers: { Authorization: `Bearer ${result.accessToken}` }
        });
        if (!meResponse.ok) throw new Error('Login succeeded, but profile verification failed.');
        setProfile(await meResponse.json());
        setMessage('Signed in successfully.');
      }
    } catch (error) {
      if (!profile) { setToken(''); setProfile(null); }
      setMessageIsError(true);
      setMessage(error.message);
    } finally { setBusy(false); }
  }

  function logout() {
    setToken('');
    setProfile(null);
    setMessageIsError(false);
    setMessage('Signed out of this page. Existing JWT remains valid until expiry.');
  }

  return (
    <section className="auth-panel" aria-labelledby="auth-heading">
      <h2 id="auth-heading">Account access</h2>
      {profile ? (
        <div>
          <p>Signed in as <strong>{profile.email}</strong> ({profile.role})</p>
          <button onClick={logout} type="button">Sign out</button>
          {profile.role === 'STUDENT' && <>
            <StudentProfilePanel token={token} />
            <StudentApplicationsPanel token={token} />
            <StudentInterviewsPanel token={token} />
          </>}
          {profile.role === 'OFFICER' && <><OfficerDashboard token={token} /><OfficerManagement token={token} /><OfficerDriveJobsPanel token={token} /></>}
          {profile.role === 'RECRUITER' && <>
            <RecruiterPanel token={token} />
            <RecruiterApplicationsPanel token={token} />
            <RecruiterInterviewsPanel token={token} />
          </>}
        </div>
      ) : (
        <>
          <div className="auth-switch" aria-label="Account access mode">
            <button type="button" aria-pressed={mode === 'register'} disabled={busy}
              onClick={() => { setMode('register'); setMessage(''); setMessageIsError(false); }}>Register</button>
            <button type="button" aria-pressed={mode === 'login'} disabled={busy}
              onClick={() => { setMode('login'); setMessage(''); setMessageIsError(false); }}>Login (all roles)</button>
          </div>
          <form className="auth-form" onSubmit={submit}>
            {mode === 'register' && (
              <label>Full name<input required maxLength={100} value={fullName} onChange={e => setFullName(e.target.value)} autoComplete="name" /></label>
            )}
            <label>Email<input required type="email" maxLength={150} value={email} onChange={e => setEmail(e.target.value)} autoComplete="email" /></label>
            <label>Password<input required type={showPassword ? 'text' : 'password'} minLength={mode === 'register' ? 12 : undefined} value={password} onChange={e => setPassword(e.target.value)} autoComplete={mode === 'register' ? 'new-password' : 'current-password'} aria-describedby={mode === 'register' ? 'password-help' : undefined} /></label>
            {mode === 'register' && <p className="field-help" id="password-help">Use at least 12 characters and no more than 72 UTF-8 bytes.</p>}
            <label className="password-toggle"><input type="checkbox" checked={showPassword} onChange={e => setShowPassword(e.target.checked)} /> Show password</label>
            <button type="submit" disabled={busy}>{busy ? 'Please wait...' : mode === 'register' ? 'Create student account' : 'Login'}</button>
          </form>
        </>
      )}
      {message && <p role={messageIsError ? 'alert' : 'status'} className={`auth-message ${messageIsError ? 'auth-error' : ''}`}>{message}</p>}
      <p className="auth-note">Learning demo: token stays only in page memory. Refreshing the browser requires logging in again.</p>
    </section>
  );
}
