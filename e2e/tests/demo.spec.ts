import { expect, test } from '@playwright/test';

test('visitante entra na conta demo e vê os pets de exemplo', async ({ page }) => {
  await page.goto('/');
  await page.getByRole('button', { name: /Testar sem cadastro/i }).first().click();

  await expect(page).toHaveURL(/\/dashboard$/);
  await expect(page.getByText('Conta de demonstração.')).toBeVisible();
  for (const nome of ['Thor', 'Mia', 'Paçoca']) {
    await expect(page.getByText(nome, { exact: true })).toBeVisible();
  }
  await expect(page.getByText('Atenção: 1 reforço está atrasado.')).toBeVisible();
});
