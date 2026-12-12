import { expect, test } from '@playwright/test';

const password = 'ClientMusicStore-2026!';

test('invalid and expired saved sessions cannot open private profiles', async ({ page, request }, testInfo) => {
  const response = await request.post('/api/auth/inscription', { data: {
    client: { nom: 'Session', prenom: 'Test', email: `token-${testInfo.project.name}-${Date.now()}@example.com` }, password,
  } });
  expect(response.status()).toBe(201);
  const token = await response.json();
  await page.goto('/');
  await page.evaluate((token) => sessionStorage.setItem('musicstore.session', JSON.stringify({
    ...token, accessToken: token.accessToken.slice(0, -5) + 'AAAAA', expiresAt: Date.now() + 60_000,
  })), token);
  await page.goto('/compte');
  await expect(page).toHaveURL(/\/connexion\?.*expiree=true/);
  expect(await page.evaluate(() => sessionStorage.getItem('musicstore.session'))).toBeNull();
  await page.evaluate((token) => sessionStorage.setItem('musicstore.session', JSON.stringify({
    ...token, expiresAt: Date.now() - 1000,
  })), token);
  await page.goto('/compte');
  await expect(page.getByRole('heading', { name: 'Connectez-vous', exact: true })).toBeVisible();
  expect(await page.evaluate(() => sessionStorage.getItem('musicstore.session'))).toBeNull();
});

test('a client registers, reloads their profile, logs out and logs back in', async ({ page }, testInfo) => {
  const email = `ui-${testInfo.project.name}-${Date.now()}@example.com`;
  await page.goto('/inscription?retour=/compte');
  await page.getByLabel('Prénom', { exact: true }).fill('Camille');
  await page.getByLabel('Nom', { exact: true }).fill('Martin');
  await page.getByLabel('Email', { exact: true }).fill(email);
  await page.getByLabel(/^Mot de passe/).fill(password);
  await page.getByLabel('Confirmer le mot de passe').fill(password);
  await page.getByRole('button', { name: 'Créer mon compte' }).click();
  await expect(page).toHaveURL(/\/compte$/);
  await expect(page.getByText(email, { exact: true })).toBeVisible();
  const stored = await page.evaluate(() => sessionStorage.getItem('musicstore.session'));
  expect(stored).not.toContain(password);
  expect(JSON.parse(stored!).role).toBe('CLIENT');
  await page.reload();
  await expect(page.getByText(email, { exact: true })).toBeVisible();
  await page.getByRole('button', { name: 'Se déconnecter' }).click();
  await expect(page).toHaveURL(/\/catalogue$/);
  expect(await page.evaluate(() => sessionStorage.getItem('musicstore.session'))).toBeNull();
  await page.goto('/compte');
  await expect(page).toHaveURL(/\/connexion\?retour=/);
  await page.getByLabel('Email', { exact: true }).fill(email);
  await page.getByLabel(/^Mot de passe/).fill('Wrong-password-2026!');
  await page.getByRole('button', { name: 'Se connecter', exact: true }).click();
  await expect(page.getByRole('alert')).toContainText('incorrect');
  await page.getByLabel(/^Mot de passe/).fill(password);
  await page.getByRole('button', { name: 'Se connecter', exact: true }).click();
  await expect(page).toHaveURL(/\/compte$/);
  await expect(page.getByText(email, { exact: true })).toBeVisible();
});

test('registration rejects duplicate emails and does not follow external return URLs', async ({ page, request }, testInfo) => {
  const email = `duplicate-${testInfo.project.name}-${Date.now()}@example.com`;
  const response = await request.post('/api/auth/inscription', {
    data: { client: { nom: 'Test', prenom: 'Client', email }, password },
  });
  expect(response.status()).toBe(201);
  await page.goto('/inscription');
  await page.getByLabel('Prénom', { exact: true }).fill('Client');
  await page.getByLabel('Nom', { exact: true }).fill('Test');
  await page.getByLabel('Email', { exact: true }).fill(email);
  await page.getByLabel(/^Mot de passe/).fill(password);
  await page.getByLabel('Confirmer le mot de passe').fill(password);
  await page.getByRole('button', { name: 'Créer mon compte' }).click();
  await expect(page.getByRole('alert')).toBeVisible();
  await page.goto('/connexion?retour=https://example.org');
  await page.getByLabel('Email', { exact: true }).fill(email);
  await page.getByLabel(/^Mot de passe/).fill(password);
  await page.getByRole('button', { name: 'Se connecter', exact: true }).click();
  await expect(page).toHaveURL('http://127.0.0.1:4300/catalogue');
});
