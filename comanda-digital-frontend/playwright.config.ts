import { defineConfig } from "@playwright/test";
const baseURL = "http://localhost:3100";
export default defineConfig({
  testDir: "tests/e2e",
  timeout: 90000,
  expect: { timeout: 15000 },
  use: { baseURL, viewport: { width: 360, height: 740 } },
  webServer: process.env.CD_E2E_DEV === "1" ? undefined : {
    command: "npm run start",
    url: baseURL + "/login",
    env: { API_URL: "http://127.0.0.1:8180", APP_ORIGIN: baseURL },
    reuseExistingServer: false,
  },
});
