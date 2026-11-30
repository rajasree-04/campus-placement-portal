import { test, expect } from '@playwright/test';
import { createProfile, login, password, registerStudent, unique } from './helpers.js';
import { fileURLToPath } from 'node:url';

const resumePath = fileURLToPath(new URL('./fixtures/example-resume.pdf', import.meta.url));

test('public React page reaches real jobs API through Nginx', async ({ page }) => {
  const response = await page.goto('/');
  expect(response.status()).toBe(200);
  await expect(page.getByRole('heading', { name: 'Explore available jobs' })).toBeVisible();
  await expect(page.getByRole('heading', { name: 'Job listings' })).toBeVisible();
  await expect(page.getByText(/job(s)? found|No jobs have been added yet/)).toBeVisible();
  const jobsResponse = await page.request.get('/api/jobs');
  expect(jobsResponse.ok()).toBeTruthy();
  expect(Array.isArray(await jobsResponse.json())).toBeTruthy();
});

test('student registers, logs in, creates profile and manages PDF resume', async ({ page }) => {
  const id = unique('student');
  const email = `${id}@example.test`;
  const roll = id.slice(0, 27).toUpperCase();
  await registerStudent(page, email);
  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Login', exact: true }).click();
  await expect(page.getByText(email, { exact: true })).toBeVisible();
  await createProfile(page, roll);

  const resume = page.getByRole('region', { name: 'Resume upload' });
  await resume.getByLabel('Choose a PDF, up to 5 MB').setInputFiles(resumePath);
  await resume.getByRole('button', { name: 'Upload resume' }).click();
  await expect(resume.getByText('A resume is saved to your account.')).toBeVisible();

  const [download] = await Promise.all([
    page.waitForEvent('download'),
    resume.getByRole('button', { name: 'Download my resume' }).click(),
  ]);
  expect(download.suggestedFilename()).toBe('resume.pdf');

  page.once('dialog', dialog => dialog.accept());
  await resume.getByRole('button', { name: 'Delete resume' }).click();
  await expect(resume.getByText('No resume uploaded yet.')).toBeVisible();
  await page.getByRole('button', { name: 'Sign out' }).click();
  await expect(
    page.getByRole('button', { name: 'Login', exact: true })
  ).toBeVisible();

  // The demo deliberately stores the JWT in memory only, so a fresh login is required.
  await login(page, email);
  await expect(page.getByRole('button', { name: 'Update profile' })).toBeVisible();
});
