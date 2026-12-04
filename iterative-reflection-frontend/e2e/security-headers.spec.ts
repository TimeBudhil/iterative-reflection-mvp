import { existsSync, readFileSync } from "node:fs";
import { resolve } from "node:path";
import { expect, test } from "@playwright/test";
import { DEMO_ACCOUNTS, DEMO_PASSWORD, signIn } from "./support/helpers";

// N2.4 / D16: the CSP on every page holds the five required directives, a frame-src equal to the backend's
// `career.embed-hosts`, and no script-src.

// The embed hosts the CSP must allow (D16). Kept literal so this spec runs without the backend checked out beside it;
// the parity test below compares it with the backend's `career.embed-hosts` when that checkout is present.
const EMBED_HOSTS = [
  "youtube.com",
  "www.youtube.com",
  "www.youtube-nocookie.com",
  "player.vimeo.com",
  "vimeo.com",
  "w.soundcloud.com",
  "soundcloud.com",
  "open.spotify.com",
];
const BACKEND_PROPERTIES = resolve(process.cwd(), "../iterative-reflection-backend/src/main/resources/application.properties");

function directives(csp: string) {
  return new Map(csp.split(";").map((directive) => directive.trim()).filter(Boolean).map((directive) => {
    const [name, ...values] = directive.split(/\s+/);
    return [name, values] as const;
  }));
}

function expectPolicy(csp: string | undefined) {
  expect(csp).toBeTruthy();
  const policy = directives(csp!);
  expect([...(policy.get("frame-src") ?? [])].sort()).toEqual(EMBED_HOSTS.map((h) => `https://${h}`).sort());
  expect(policy.get("object-src")).toEqual(["'none'"]);
  expect(policy.get("base-uri")).toEqual(["'self'"]);
  expect(policy.get("form-action")).toEqual(["'self'"]);
  expect(policy.get("frame-ancestors")).toEqual(["'none'"]);
  expect(policy.has("script-src")).toBe(false);
}

test("N2.4: the CSP embed hosts match the backend's career.embed-hosts", async () => {
  test.skip(!existsSync(BACKEND_PROPERTIES), "backend not checked out beside the frontend");
  const hosts = readFileSync(BACKEND_PROPERTIES, "utf8").match(/^career\.embed-hosts=(.+)$/m)![1].split(",").map((h) => h.trim());
  expect([...hosts].sort()).toEqual([...EMBED_HOSTS].sort());
});

test("N2.4: public pages carry the CSP with the backend's embed hosts and no script-src", async ({ request }) => {
  for (const path of ["/", "/signin", "/signin?mode=signup", "/terms"]) {
    const res = await request.get(path);
    expectPolicy(res.headers()["content-security-policy"]);
  }
});

for (const [role, paths] of [
  ["student", ["/student/feed", "/student/journey"]],
  ["counselor", ["/counselor", "/counselor/students"]],
  ["admin", ["/admin", "/admin/audit"]],
] as const) {
  const { email } = DEMO_ACCOUNTS[role];
  test(`N2.4: ${role} pages carry the CSP`, async ({ page }) => {
    await page.context().clearCookies();
    await signIn(page, email, DEMO_PASSWORD, "away");
    for (const path of paths) {
      const res = await page.goto(path);
      expectPolicy(res!.headers()["content-security-policy"]);
    }
  });
}
