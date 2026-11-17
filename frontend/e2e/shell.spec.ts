import { expect, test } from '@playwright/test';

test('home loads directly and after refresh without browser errors', async ({ page }, testInfo) => {
  const errors: string[] = [];
  page.on('pageerror', (error) => errors.push(error.message));
  await page.goto('/');
  await expect(page).toHaveURL(/\/accueil$/);
  await expect(page).toHaveTitle('Accueil | Music Store');
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Bienvenue dans Music Store');
  await page.reload();
  await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
  await expect(page.getByRole('article')).toHaveCount(3);
  await expect(page.getByRole('img')).toBeVisible();
  await expect(page.getByRole('contentinfo').getByRole('link', { name: 'Découvrir nos instruments' }))
    .toHaveAttribute('href', '/catalogue');
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth)).toBe(true);
  expect(errors).toEqual([]);
  await page.screenshot({ path: testInfo.outputPath('home.png'), fullPage: true });
});

test('unknown addresses offer a working return to home', async ({ page }) => {
  await page.goto('/une-page-inconnue');
  await expect(page.getByRole('heading', { name: 'Page introuvable' })).toBeVisible();
  await page.getByRole('link', { name: "Retour à l'accueil" }).click();
  await expect(page).toHaveURL(/\/accueil$/);
  await expect(page.getByRole('heading', { level: 1 })).toHaveText('Bienvenue dans Music Store');
});

test('keyboard users can skip navigation', async ({ page }) => {
  await page.goto('/accueil');
  await expect(page.getByRole('heading', { level: 1 })).toBeVisible();
  await page.keyboard.press('Tab');
  await expect(page.getByRole('link', { name: 'Aller au contenu' })).toBeFocused();
  await page.keyboard.press('Enter');
  await expect(page.getByRole('main')).toBeFocused();
  await expect(page).toHaveURL(/\/accueil$/);
});

test('mobile drawer closes on Escape and navigation and restores focus', async ({ page, isMobile }) => {
  test.skip(!isMobile, 'The permanent desktop sidebar has no menu toggle.');
  await page.goto('/accueil');
  const toggle = page.getByRole('button', { name: 'Ouvrir le menu' });
  const navigation = page.getByRole('navigation', { name: 'Navigation principale' });
  await expect(navigation).not.toBeVisible();
  await toggle.click();
  await expect(navigation).toBeVisible();
  await expect(toggle).toHaveAttribute('aria-expanded', 'true');
  await page.keyboard.press('Escape');
  await expect(navigation).not.toBeVisible();
  await expect(toggle).toBeFocused();
  await toggle.click();
  await navigation.getByRole('link', { name: 'Accueil', exact: true }).click();
  await expect(navigation).not.toBeVisible();
  await expect(toggle).toHaveAttribute('aria-expanded', 'false');
});
