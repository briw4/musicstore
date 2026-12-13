import { expect, test } from '@playwright/test';

test('checkout recovers from stock conflicts and lost replies without exposing another account', async ({ page, request }, testInfo) => {
  const productId = testInfo.project.name === 'desktop' ? 8 : 9;
  async function account(suffix: string) {
    const response = await request.post('/api/auth/inscription', { data: {
      client: { nom: 'Test', prenom: suffix, email: `recovery-${testInfo.project.name}-${suffix}-${Date.now()}@example.com` },
      password: 'MusicStore-recovery-2026!',
    } });
    expect(response.status()).toBe(201);
    const token = await response.json();
    return { ...token, expiresAt: Date.now() + token.expiresIn * 1000 };
  }
  const first = await account('first');
  await page.goto('/');
  await page.evaluate((session) => sessionStorage.setItem('musicstore.session', JSON.stringify(session)), first);
  await page.goto(`/instruments/${productId}`);
  await page.getByRole('button', { name: 'Ajouter au panier' }).click();
  await page.getByRole('link', { name: 'Voir mon panier', exact: true }).click();
  const cartId = await page.evaluate((id) => sessionStorage.getItem(`musicstore.cart.${id}`), first.clientId);
  await page.route('**/api/commandes', (route) => route.fulfill({ status: 409,
    contentType: 'application/problem+json', body: JSON.stringify({ detail: 'Stock insuffisant pour cet instrument.' }) }));
  await page.getByRole('button', { name: 'Passer commande', exact: true }).click();
  await page.getByRole('button', { name: 'Confirmer ma commande', exact: true }).click();
  await expect(page.getByRole('alert')).toContainText('Stock insuffisant');
  await expect(page.getByRole('article')).toHaveCount(1);
  await page.unroute('**/api/commandes');
  await page.route('**/api/commandes', async (route) => { await route.fetch(); await route.abort(); });
  await page.getByRole('button', { name: 'Passer commande', exact: true }).click();
  await page.getByRole('button', { name: 'Confirmer ma commande', exact: true }).click();
  await expect(page.getByRole('alert')).toContainText('Vérifiez vos commandes');
  await expect(page.getByRole('button', { name: 'Passer commande', exact: true })).toBeDisabled();
  await page.getByRole('link', { name: 'Vérifier mes commandes', exact: true }).click();
  await expect(page.getByRole('article')).toHaveCount(1);
  const orderPath = await page.getByRole('link', { name: 'Voir la commande', exact: true }).getAttribute('href');
  const second = await account('second');
  await page.evaluate(({ session, cartId }) => {
    sessionStorage.setItem('musicstore.session', JSON.stringify(session));
    sessionStorage.setItem(`musicstore.cart.${session.clientId}`, cartId!);
  }, { session: second, cartId });
  await page.goto('/panier');
  await expect(page.getByRole('heading', { name: 'Votre panier est vide' })).toBeVisible();
  await page.goto(orderPath!);
  await expect(page.getByRole('alert')).toContainText('Vous ne pouvez pas accéder');
  await expect(page.getByRole('article')).toHaveCount(0);
  await page.goto('/commandes');
  await expect(page.getByRole('heading', { name: "Vous n'avez pas encore de commande" })).toBeVisible();
});
