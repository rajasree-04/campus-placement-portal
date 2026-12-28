
import { test, expect } from '@playwright/test';
import { createProfile, login, password, registerStudent, unique } from './helpers.js';

// Generate a small, valid PDF in memory for testing.
// No external PDF file or additional dependency is required.
function createTestPdf() {
  const content = 'BT /F1 14 Tf 40 250 Td (Sample Student Resume) Tj ET';

  const objects = [
    '<< /Type /Catalog /Pages 2 0 R >>',
    '<< /Type /Pages /Kids [3 0 R] /Count 1 >>',
    '<< /Type /Page /Parent 2 0 R /MediaBox [0 0 400 300] /Resources << /Font << /F1 5 0 R >> >> /Contents 4 0 R >>',
    `<< /Length ${Buffer.byteLength(content)} >>\nstream\n${content}\nendstream`,
    '<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica >>'
  ];

  const parts = ['%PDF-1.4\n'];
  const offsets = [0];

  for (let i = 0; i < objects.length; i++) {
    offsets.push(Buffer.byteLength(parts.join(''), 'ascii'));
    parts.push(`${i + 1} 0 obj\n${objects[i]}\nendobj\n`);
  }

  const xrefOffset = Buffer.byteLength(parts.join(''), 'ascii');

  parts.push(`xref\n0 ${objects.length + 1}\n`);
  parts.push('0000000000 65535 f \n');

  for (const offset of offsets.slice(1)) {
    parts.push(`${String(offset).padStart(10, '0')} 00000 n \n`);
  }

  parts.push(
    `trailer\n<< /Size ${objects.length + 1} /Root 1 0 R >>\n` +
    `startxref\n${xrefOffset}\n%%EOF\n`
  );

  return Buffer.from(parts.join(''), 'ascii');
}

test('public React page reaches real jobs API through Nginx', async ({ page }) => {
  const response = await page.goto('/');
  expect(response.status()).toBe(200);

  await expect(
    page.getByRole('heading', { name: 'Explore available jobs' })
  ).toBeVisible();

  await expect(
    page.getByRole('heading', { name: 'Job listings' })
  ).toBeVisible();

  await expect(
    page.getByText(/job(s)? found|No jobs have been added yet/)
  ).toBeVisible();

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

  await expect(
    page.getByText(email, { exact: true })
  ).toBeVisible();

  await createProfile(page, roll);

  // Upload a generated PDF instead of reading a deleted fixture.
  const resume = page.getByRole('region', { name: 'Resume upload' });

  await resume.getByLabel('Choose a PDF, up to 5 MB').setInputFiles({
    name: 'example-resume.pdf',
    mimeType: 'application/pdf',
    buffer: createTestPdf()
  });

  await resume.getByRole('button', { name: 'Upload resume' }).click();

  await expect(
    resume.getByText('A resume is saved to your account.')
  ).toBeVisible();

  // Verify resume download.
  const [download] = await Promise.all([
    page.waitForEvent('download'),
    resume.getByRole('button', { name: 'Download my resume' }).click(),
  ]);

  expect(download.suggestedFilename()).toBe('resume.pdf');

  // Verify resume deletion.
  page.once('dialog', dialog => dialog.accept());

  await resume.getByRole('button', { name: 'Delete resume' }).click();

  await expect(
    resume.getByText('No resume uploaded yet.')
  ).toBeVisible();

  // Verify sign-out.
  await page.getByRole('button', { name: 'Sign out' }).click();

  await expect(
    page.getByRole('button', { name: 'Login', exact: true })
  ).toBeVisible();

  // Verify the student can log in again and retrieve the saved profile.
  await login(page, email);

  await expect(
    page.getByRole('button', { name: 'Update profile' })
  ).toBeVisible();
});
