import { spawn } from "node:child_process";
import { existsSync } from "node:fs";
import { resolve } from "node:path";
import { expect, test } from "@playwright/test";

// N6.4 / D12: the standalone production server starts with no app config in its environment. Needs `pnpm build` first
// (skipped otherwise). The only variable passed is PORT, so the check doesn't collide with another server on 3000.
const SERVER = resolve(process.cwd(), ".next/standalone/server.js");
const PORT = 5391;

test("N6.4: the standalone server starts with no app env vars and serves /signin and /terms", async ({ request }) => {
  test.skip(!existsSync(SERVER), "run `pnpm build` first");
  const server = spawn(process.execPath, [SERVER], { env: { PORT: String(PORT) } as unknown as NodeJS.ProcessEnv /* typed env wants NODE_ENV; the server sets it itself */, stdio: "ignore" });
  try {
    await expect
      .poll(async () => (await request.get(`http://localhost:${PORT}/signin`).catch(() => null))?.status(), { timeout: 30_000 })
      .toBe(200);
    expect((await request.get(`http://localhost:${PORT}/terms`)).status()).toBe(200);
  } finally {
    server.kill();
  }
});
