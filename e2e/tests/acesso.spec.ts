import { expect, test } from '@playwright/test';

test('página protegida sem sessão leva para o login', async ({ page }) => {
  await page.goto('/dashboard');
  await expect(page).toHaveURL(/\/login/);
});

test('login com senha errada mostra o erro e continua na tela de login', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('E-mail').fill('ninguem@exemplo.com');
  await page.getByLabel('Senha', { exact: true }).fill('senha-errada-123');
  await page.getByRole('button', { name: 'Entrar', exact: true }).click();

  await expect(page.getByRole('alert').first()).toBeVisible();
  await expect(page).toHaveURL(/\/login/);
});

test('rota inexistente mostra a página 404 do app', async ({ page }) => {
  await page.goto('/rota-que-nao-existe');
  await expect(page.getByRole('heading', { name: 'Essa página fugiu do quintal' })).toBeVisible();
});

test('API responde saúde UP', async ({ request }) => {
  const resposta = await request.get('/actuator/health');
  expect(resposta.ok()).toBeTruthy();
  expect((await resposta.json()).status).toBe('UP');
});
