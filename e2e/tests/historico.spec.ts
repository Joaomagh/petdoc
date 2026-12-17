import { expect, test } from '@playwright/test';

test.beforeEach(async ({ page }) => {
  await page.goto('/login');
  await page.getByRole('button', { name: /Entrar como visitante/i }).click();
  await expect(page).toHaveURL(/\/dashboard$/);
});

test('histórico do pet mostra a vacina atrasada e gera a carteira em PDF', async ({ page }) => {
  await page.getByText('Thor', { exact: true }).click();
  await expect(page).toHaveURL(/\/pets\/\d+$/);
  await expect(page.getByRole('heading', { name: 'Thor' })).toBeVisible();

  const giardia = page.locator('article, section, div').filter({ has: page.getByText('Giárdia', { exact: true }) }).last();
  await expect(giardia.getByText('Reforço atrasado')).toBeVisible();

  const download = page.waitForEvent('download');
  await page.getByRole('button', { name: /Carteira em PDF/i }).click();
  const arquivo = await download;
  expect(arquivo.suggestedFilename()).toBe('carteira-thor.pdf');
  const caminho = await arquivo.path();
  const { readFileSync } = await import('node:fs');
  expect(readFileSync(caminho).subarray(0, 5).toString()).toBe('%PDF-');
});

test('conta demo não pode alterar dados do perfil', async ({ page }) => {
  // page.request usa os cookies da sessão do navegador
  const resposta = await page.request.put('/api/perfil/dados', {
    headers: { 'X-Requested-With': 'XMLHttpRequest' },
    data: { nome: 'Outro nome', email: 'outro@exemplo.com' },
  });
  expect(resposta.status()).toBe(403);
});
