import { defineConfig, devices } from "@playwright/test";

const port = Number(process.env.NEXT_PORT ?? 5173);
const baseURL = `http://localhost:${port}`;

// D55: the student-loop specs run on all three engines; every other spec, and the
// axe, keyboard and width checks, run on Chromium only.
const studentLoop = [
  "feed-card",
  "experience-viewer",
  "abandon-career",
  "submit-reflection",
  "edit-reflection",
  "my-journey",
  "intake",
  "settings",
  "student-counselor-links",
].map((name) => new RegExp(`${name}\\.spec\\.ts$`));

export default defineConfig({
  testDir: "./e2e",
  expect: { timeout: 15_000 },
  use: { baseURL },
  projects: [
    { name: "chromium", use: { ...devices["Desktop Chrome"] } },
    { name: "firefox", use: { ...devices["Desktop Firefox"] }, testMatch: studentLoop },
    { name: "webkit", use: { ...devices["Desktop Safari"] }, testMatch: studentLoop },
  ],
  webServer: {
    command: `pnpm exec next dev -p ${port}`,
    url: baseURL,
    reuseExistingServer: true,
    timeout: 120_000,
  },
});
