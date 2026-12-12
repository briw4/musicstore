import { defineConfig, devices } from '@playwright/test';

export default defineConfig({
  testDir: './e2e',
  fullyParallel: true,
  forbidOnly: !!process.env['CI'],
  retries: 0,
  reporter: 'list',
  use: {
    baseURL: 'http://127.0.0.1:4300',
    locale: 'fr-FR',
    reducedMotion: 'reduce',
    screenshot: 'only-on-failure',
    trace: 'retain-on-failure',
  },
  projects: [
    { name: 'desktop', use: { ...devices['Desktop Chrome'], viewport: { width: 1440, height: 1000 } } },
    { name: 'mobile', use: { ...devices['Pixel 7'] } },
  ],
  webServer: [{
    command: 'java -jar ../backend/target/musicstore-0.0.1-SNAPSHOT.jar --server.port=18080 --server.address=127.0.0.1 --spring.datasource.url=jdbc:h2:mem:frontend-e2e',
    url: 'http://127.0.0.1:18080/api/instruments',
    env: { MUSICSTORE_ADMIN_EMAIL: '', MUSICSTORE_ADMIN_PASSWORD: '' },
    reuseExistingServer: false,
    timeout: 60_000,
  }, {
    command: 'npm run start -- --port 4300',
    url: 'http://127.0.0.1:4300',
    env: { MUSICSTORE_API_TARGET: 'http://127.0.0.1:18080' },
    reuseExistingServer: false,
    timeout: 60_000,
  }],
});
