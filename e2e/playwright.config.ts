import { defineConfig, devices } from '@playwright/test';

/**
 * Testes de ponta a ponta contra o app completo (Spring Boot + Angular + PostgreSQL).
 * Por padrão usam http://localhost:8080; para outro endereço: E2E_BASE_URL=https://... npm test
 */
export default defineConfig({
  testDir: './tests',
  fullyParallel: true,
  forbidOnly: !!process.env.CI,
  retries: process.env.CI ? 1 : 0,
  workers: process.env.CI ? 2 : undefined,
  reporter: process.env.CI ? [['github'], ['html', { open: 'never' }]] : [['list'], ['html', { open: 'never' }]],
  use: {
    baseURL: process.env.E2E_BASE_URL ?? 'http://localhost:8080',
    locale: 'pt-BR',
    timezoneId: 'America/Fortaleza',
    // Navegador instalado na máquina, se preferir (ex.: E2E_CHANNEL=msedge)
    channel: process.env.E2E_CHANNEL || undefined,
    trace: 'retain-on-failure',
    screenshot: 'only-on-failure',
  },
  projects: [
    { name: 'desktop', use: { ...devices['Desktop Chrome'] } },
    { name: 'celular', use: { ...devices['Pixel 7'] }, testMatch: /demo\.spec\.ts/ },
  ],
});
