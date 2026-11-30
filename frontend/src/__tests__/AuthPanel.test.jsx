import { beforeEach, describe, expect, it, vi } from 'vitest';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import AuthPanel from '../AuthPanel.jsx';

// Avoid fetching profile, application, or interview data in these focused auth tests.
vi.mock('../StudentProfilePanel.jsx', () => ({ default: () => <div>Academic profile panel</div> }));
vi.mock('../StudentApplicationsPanel.jsx', () => ({ default: () => null }));
vi.mock('../StudentInterviewsPanel.jsx', () => ({ default: () => null }));
vi.mock('../RecruiterPanel.jsx', () => ({ default: () => null }));
vi.mock('../RecruiterApplicationsPanel.jsx', () => ({ default: () => null }));
vi.mock('../RecruiterInterviewsPanel.jsx', () => ({ default: () => null }));
vi.mock('../OfficerDashboard.jsx', () => ({ default: () => null }));
vi.mock('../OfficerManagement.jsx', () => ({ default: () => null }));
vi.mock('../OfficerDriveJobsPanel.jsx', () => ({ default: () => null }));

beforeEach(() => vi.stubGlobal('fetch', vi.fn()));

describe('AuthPanel', () => {
  it('requires a password of at least 12 characters on the registration form', () => {
    render(<AuthPanel />);
    expect(screen.getByLabelText('Password')).toHaveAttribute('minlength','12');
    expect(screen.getByRole('button',{name:'Create student account'})).toBeInTheDocument();
  });

  it('shows a success message and switches to login after registration', async () => {
    const user=userEvent.setup();
    fetch.mockResolvedValueOnce({ok:true,json:async()=>({userId:1})});
    render(<AuthPanel />);
    await user.type(screen.getByLabelText('Full name'),'Asha');
    await user.type(screen.getByLabelText('Email'),'asha@example.test');
    await user.type(screen.getByLabelText('Password'),'ExamplePass1234!');
    await user.click(screen.getByRole('button',{name:'Create student account'}));
    expect(await screen.findByText(/Account created!/)).toBeInTheDocument();
    expect(screen.getByRole('button',{name:'Login',exact:true})).toBeInTheDocument();
    expect(fetch).toHaveBeenCalledWith('/api/auth/register', expect.objectContaining({method:'POST'}));
  });

  it('logs in, calls /me with the bearer token, and signs out', async () => {
    const user=userEvent.setup();
    fetch.mockResolvedValueOnce({ok:true,json:async()=>({accessToken:'test.jwt.token'})})
      .mockResolvedValueOnce({ok:true,json:async()=>({userId:'1',email:'asha@example.test',role:'STUDENT'})});
    render(<AuthPanel />);
    await user.click(screen.getByRole('button',{name:'Login (all roles)'}));
    await user.type(screen.getByLabelText('Email'),'asha@example.test');
    await user.type(screen.getByLabelText('Password'),'ExamplePass1234!');
    await user.click(screen.getByRole('button',{name:'Login',exact:true}));
    expect(await screen.findByText('asha@example.test')).toBeInTheDocument();
    expect(fetch).toHaveBeenCalledWith('/api/auth/me',{
      headers: {Authorization:'Bearer test.jwt.token'}
    });
    expect(screen.getByText('Academic profile panel')).toBeInTheDocument();
    await user.click(screen.getByRole('button',{name:'Sign out'}));
    expect(screen.getByRole('button', { name: 'Login', exact: true })).toBeInTheDocument();
expect(screen.getByText('Signed out of this page. Existing JWT remains valid until expiry.')).toBeInTheDocument();
  });

  it('reports an incorrect password without showing a signed-in state', async () => {
    const user=userEvent.setup();
    fetch.mockResolvedValue({ok:false,status:401});
    render(<AuthPanel />);
    await user.click(screen.getByRole('button',{name:'Login (all roles)'}));
    await user.type(screen.getByLabelText('Email'),'asha@example.test');
    await user.type(screen.getByLabelText('Password'),'incorrect');
    await user.click(screen.getByRole('button',{name:'Login',exact:true}));
    expect(await screen.findByText('Invalid email or password.')).toBeInTheDocument();
    expect(screen.queryByRole('button',{name:'Sign out'})).not.toBeInTheDocument();
  });

  it('marks the selected auth mode and lets users reveal a password', async () => {
    const user = userEvent.setup();
    render(<AuthPanel />);
    const register = screen.getByRole('button',{name:'Register',exact:true});
    const login = screen.getByRole('button',{name:'Login (all roles)'});
    expect(register).toHaveAttribute('aria-pressed','true');
    expect(login).toHaveAttribute('aria-pressed','false');
    const password = screen.getByLabelText('Password');
    expect(password).toHaveAttribute('type','password');
    await user.click(screen.getByRole('checkbox',{name:'Show password'}));
    expect(password).toHaveAttribute('type','text');
    await user.click(login);
    expect(login).toHaveAttribute('aria-pressed','true');
  });

  it('announces invalid login credentials as an alert', async () => {
    const user = userEvent.setup();
    fetch.mockResolvedValue({ok:false,status:401});
    render(<AuthPanel />);
    await user.click(screen.getByRole('button',{name:'Login (all roles)'}));
    await user.type(screen.getByLabelText('Email'),'student@example.test');
    await user.type(screen.getByLabelText('Password'),'wrongpassword');
    await user.click(screen.getByRole('button',{name:'Login',exact:true}));
    expect(await screen.findByRole('alert')).toHaveTextContent('Invalid email or password.');
  });

});
