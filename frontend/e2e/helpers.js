import { expect } from '@playwright/test';

export const password = 'E2eDemoPass1234!'; // Synthetic-only credentials for disposable test accounts.
export const unique = (prefix) => `${prefix}-${Date.now()}-${Math.random().toString(36).slice(2, 9)}`;

export async function registerStudent(page, email) {
  await page.goto('/');
  await page.getByLabel('Full name').fill('Browser Test Student');
  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(password);
  await page.getByRole('button', { name: 'Create student account' }).click();
  await expect(page.getByText(/Account created!/)).toBeVisible();
}

export async function login(page, email, secret = password) {
  await page.goto('/');
  await page.getByRole('button', { name: 'Login (all roles)' }).click();
  await page.getByLabel('Email').fill(email);
  await page.getByLabel('Password', { exact: true }).fill(secret);
  await page.getByRole('button', { name: 'Login', exact: true }).click();
  await expect(page.getByText(email, { exact: true })).toBeVisible();
}

export async function createProfile(page, roll) {
  const section = page.getByRole('region', { name: 'My academic profile' });
  await section.getByLabel('Roll number').fill(roll);
  await section.getByLabel('Branch').fill('CSE');
  await section.getByLabel('CGPA').fill('8.40');
  await section.getByLabel('Graduation year').fill('2027');
  await section.getByRole('button', { name: 'Create profile' }).click();
  await expect(section.getByText('Profile saved successfully.')).toBeVisible();
}
