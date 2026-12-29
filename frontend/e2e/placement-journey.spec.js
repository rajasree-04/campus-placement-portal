import { test, expect } from '@playwright/test';
import { createProfile, login, password, registerStudent, unique } from './helpers.js';

// Requires an officer account created ONLY in a disposable CI DB or isolated local test DB.
test('officer provisions recruiter, recruiter posts job, student applies, recruiter shortlists', async ({ page, request }) => {
  test.skip(!process.env.E2E_OFFICER_EMAIL || !process.env.E2E_OFFICER_PASSWORD,
    'Requires disposable test officer account; set E2E_OFFICER_EMAIL / E2E_OFFICER_PASSWORD.');

  const name = unique('BrowserDemo');
  const companyName = `${name} Technologies`;
  const recruiterEmail = `${unique('recruiter')}@example.test`;
  const studentEmail = `${unique('candidate')}@example.test`;
  const roll = unique('CSE').slice(0, 28).toUpperCase();
  const jobTitle = `${name} Junior Java Developer`;
  const deadline = new Date(Date.now() + 30 * 86400000).toISOString().slice(0, 10);

  // Officer interacts with the REAL React form and real Spring Boot/MySQL services.
  await login(page, process.env.E2E_OFFICER_EMAIL, process.env.E2E_OFFICER_PASSWORD);
  const companyForm = page.locator('form').filter({ has: page.getByRole('heading', { name: 'Register a company' }) });
  await companyForm.getByLabel('Company name').fill(companyName);
  await companyForm.getByLabel('Industry').fill('Technology');
  await companyForm.getByRole('button', { name: 'Create company' }).click();
  await expect(page.getByText('Saved successfully').first()).toBeVisible();
  // Resolve ID through authenticated API only after logging in as officer.
  const officerAuth = await request.post('/api/auth/login', {
    data: { email: process.env.E2E_OFFICER_EMAIL, password: process.env.E2E_OFFICER_PASSWORD },
  });
  expect(officerAuth.ok()).toBeTruthy();
  const { accessToken } = await officerAuth.json();
  const companiesResponse = await request.get('/api/officer/companies', {
    headers: { Authorization: `Bearer ${accessToken}` },
  });
  expect(companiesResponse.ok()).toBeTruthy();
  const company = (await companiesResponse.json()).find(c => c.companyName === companyName);
  expect(company).toBeTruthy();
  const recruiterResponse = await request.post('/api/officer/recruiters', {
    headers: { Authorization: `Bearer ${accessToken}` },
    data: { companyId: company.companyId, fullName: 'Browser Demo Recruiter', email: recruiterEmail,
      temporaryPassword: password },
  });
  expect(recruiterResponse.status()).toBe(201);

  await page.getByRole('button', { name: 'Sign out' }).click();
  await login(page, recruiterEmail);
  const jobForm = page.locator('form.recruiter-form');
  await jobForm.getByLabel('Job title').fill(jobTitle);
  await jobForm.getByLabel('Minimum CGPA').fill('7');
  await jobForm.getByLabel('Salary (LPA; optional)').fill('8.5');
  await jobForm.getByLabel('Application deadline').fill(deadline);
  await jobForm.getByLabel('Job description').fill('Synthetic interview placement browser test.');
  await jobForm.getByRole('button', { name: 'Post job' }).click();
  await expect(page.getByText('Job saved successfully.')).toBeVisible();
  const recruiterAuth = await request.post('/api/auth/login', {
    data: { email: recruiterEmail, password },
  });
  expect(recruiterAuth.ok()).toBeTruthy();
  const recruiterToken = (await recruiterAuth.json()).accessToken;
  const jobsResp = await request.get('/api/recruiter/jobs', {
    headers: { Authorization: `Bearer ${recruiterToken}` },
  });
  const job = (await jobsResp.json()).find(j => j.jobTitle === jobTitle);
  expect(job).toBeTruthy();

  await page.getByRole('button', { name: 'Sign out' }).click();
  await registerStudent(page, studentEmail);
  await page.getByLabel('Email').fill(studentEmail);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Login', exact: true }).click();
  await expect(page.getByText(studentEmail, { exact: true })).toBeVisible();
  
  await createProfile(page, roll);
  // Sign in again after profile creation so the
  // student application panel loads with a valid profile.
  await page.getByRole('button', { name: 'Sign out' }).click();
  await login(page, studentEmail)
  const applications = page.getByRole('region', {name: 'Job eligibility and applications'});
  const card = applications.locator('article').filter({ hasText: jobTitle });
  await expect(card).toBeVisible();
  await card.getByRole('button', { name: 'Check eligibility' }).click();
  await expect(card.getByRole('button', { name: 'Apply now' })).toBeVisible();
  await card.getByRole('button', { name: 'Apply now' }).click();
  await expect(card.getByText('Already applied')).toBeVisible();

  await page.getByRole('button', { name: 'Sign out' }).click();
  await login(page, recruiterEmail);
  const review = page.getByRole('region', { name: 'Review job applications' });
  await review.getByLabel('Job ID').fill(String(job.jobId));
  await review.getByRole('button', { name: 'Load applicants' }).click();
  await expect(review.getByText(roll)).toBeVisible();
  await review.getByRole('button', { name: 'Shortlist' }).click();
  await expect(review.getByText('SHORTLISTED')).toBeVisible();
});
