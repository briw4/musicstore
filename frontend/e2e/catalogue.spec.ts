import { expect, test } from '@playwright/test';

test('real catalogue supports paging, photographs and product details', async ({ page }, testInfo) => {
  await page.goto('/catalogue');
  await expect(page.getByRole('article')).toHaveCount(6);
  const firstProduct = page.getByRole('article').first();
  await firstProduct.scrollIntoViewIfNeeded();
  await expect.poll(() => firstProduct.locator('img').evaluate((image: HTMLImageElement) => image.naturalWidth)).toBeGreaterThan(0);
  await expect(firstProduct.locator('img')).not.toHaveAttribute('src', /unavailable/);
  expect(await page.evaluate(() => document.documentElement.scrollWidth <= window.innerWidth)).toBe(true);
  await page.screenshot({ path: testInfo.outputPath('catalogue.png'), fullPage: true });
  await page.getByRole('button', { name: 'Page suivante' }).click();
  await expect(page.getByRole('article')).toHaveCount(4);
  await expect(page).toHaveURL(/page=1/);
  await page.getByRole('link', { name: 'Voir le produit', exact: true }).first().click();
  await expect(page).toHaveURL(/\/instruments\/\d+$/);
  await expect(page.getByRole('article')).toHaveCount(1);
  await expect(page.getByText('Référence magasin')).toBeVisible();
  await page.reload();
  await expect(page.getByText('Référence magasin')).toBeVisible();
  await page.route('**/images/instruments/*.jpg', (route) => route.abort());
  await page.reload();
  const fallback = page.getByRole('img', { name: 'Photo non disponible', exact: true });
  await expect(fallback).toBeVisible();
  await expect.poll(() => fallback.evaluate((image: HTMLImageElement) => image.naturalWidth)).toBeGreaterThan(0);
});

test('combined filters, sorting, reload and reset use real server results', async ({ page }) => {
  await page.goto('/catalogue');
  await page.getByLabel('Rechercher', { exact: true }).fill('yamaha');
  await page.getByLabel('Famille', { exact: true }).selectOption('PIANO');
  await page.getByLabel('Budget maximum').fill('500');
  await page.getByRole('button', { name: 'Rechercher', exact: true }).click();
  await expect(page.getByRole('article')).toHaveCount(1);
  await expect(page.getByRole('heading', { name: 'P45', exact: true })).toBeVisible();
  await page.reload();
  await expect(page.getByLabel('Rechercher', { exact: true })).toHaveValue('yamaha');
  await expect(page.getByRole('article')).toHaveCount(1);
  await page.getByRole('button', { name: 'Effacer les filtres' }).click();
  await expect(page.getByRole('article')).toHaveCount(6);
  await page.getByLabel('Trier par').selectOption('prix-desc');
  await expect(page.getByRole('article').first().getByRole('heading')).toHaveText('Stratocaster');
});

test('empty searches and API errors have working recovery actions', async ({ page }) => {
  await page.goto('/catalogue?recherche=aucun-modele-xyz');
  await expect(page.getByRole('heading', { name: 'Aucun instrument trouvé' })).toBeVisible();
  await page.getByRole('button', { name: 'Voir tous les instruments' }).click();
  await expect(page.getByRole('article')).toHaveCount(6);
  await page.route('**/api/instruments/catalogue?**', (route) => route.abort());
  await page.goto('/catalogue?recherche=fender');
  await expect(page.getByRole('alert')).toContainText("Le catalogue n'est pas disponible");
  await page.unroute('**/api/instruments/catalogue?**');
  await page.getByRole('button', { name: 'Réessayer' }).click();
  await expect(page.getByRole('article')).toHaveCount(2);
  await expect(page.getByLabel('Rechercher', { exact: true })).toHaveValue('fender');
});
