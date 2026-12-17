import { expect, test } from '@playwright/test';

test('tutor cria conta, entra, cadastra pet e registra vacina', async ({ page }) => {
  const email = `e2e-${Date.now()}-${Math.random().toString(36).slice(2, 8)}@exemplo.com`;
  const senha = 'SenhaForte#2026';

  // Cadastro
  await page.goto('/cadastro');
  await page.getByLabel('Nome completo').fill('Tutora E2E');
  await page.getByLabel('E-mail', { exact: true }).fill(email);
  await page.getByLabel('Confirme o e-mail').fill(email);
  await page.getByLabel('Senha', { exact: true }).fill(senha);
  await page.getByRole('button', { name: 'Criar conta', exact: true }).click();

  // Login (o e-mail já vem preenchido)
  await expect(page).toHaveURL(/\/login/);
  await expect(page.getByLabel('E-mail')).toHaveValue(email);
  await page.getByLabel('Senha', { exact: true }).fill(senha);
  await page.getByRole('button', { name: 'Entrar', exact: true }).click();

  // Primeiro acesso: boas-vindas e o formulário de pet já abre sozinho
  await expect(page).toHaveURL(/\/dashboard\?onboarding=primeiro-pet$/);
  await expect(page.getByText('Conta criada! Vamos cadastrar seu primeiro pet?')).toBeVisible();
  const dialogoPet = page.getByRole('dialog');
  await expect(dialogoPet).toBeVisible();
  await dialogoPet.getByLabel('Nome').fill('Bolinha');
  await dialogoPet.getByText('Gato', { exact: true }).click();
  await dialogoPet.getByLabel('Data de nascimento').fill('2024-03-10');
  await dialogoPet.getByRole('button', { name: /Cadastrar pet/i }).click();
  await expect(dialogoPet).toBeHidden();
  await expect(page.getByText('Bolinha', { exact: true })).toBeVisible();

  // Primeira vacina
  await page.getByText('Bolinha', { exact: true }).click();
  await expect(page).toHaveURL(/\/pets\/\d+$/);
  await expect(page.getByText('Nenhuma vacina registrada')).toBeVisible();
  await page.getByRole('button', { name: /Adicionar vacina/i }).first().click();
  const dialogoVacina = page.getByRole('dialog');
  const vacina = dialogoVacina.getByLabel('Vacina');
  await expect(vacina.locator('option').nth(2)).toBeAttached();
  const primeiraOpcao = await vacina.locator('optgroup option').first().textContent();
  await vacina.selectOption({ label: primeiraOpcao!.trim() });
  await dialogoVacina.getByLabel('Data de aplicação').fill(new Date().toLocaleDateString('en-CA', { timeZone: 'America/Fortaleza' }));
  await dialogoVacina.getByRole('button', { name: '1 ano' }).click();
  await dialogoVacina.getByRole('button', { name: /Salvar vacina/i }).click();
  await expect(dialogoVacina).toBeHidden();

  await expect(page.getByText(primeiraOpcao!.trim(), { exact: true })).toBeVisible();
  await expect(page.getByText('Nenhuma vacina registrada')).toBeHidden();
});
