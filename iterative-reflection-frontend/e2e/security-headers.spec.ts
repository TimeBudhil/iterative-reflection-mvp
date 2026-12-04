import { readFileSync } from "node:fs";
import { resolve } from "node:path";
import { expect, test } from "@playwright/test";
import { DEMO_PASSWORD, signIn } from "./support/helpers";

// N2.4 / D16: the CSP on every page holds the five required directives, a frame-src equal to the backend's
// `career.embed-hosts`, and no script-src.

const properties = readFileSync(
  resolve(process.cwd(), "../iterative-reflection-backend/src/main/resources/application.properties"),
  "utf8",
);
const backendHosts = properties.match(/^career\.embed-hosts=(.+)$/m)![1].split(",").map((h) => h.trim());

function directives(csp: string) {
  return new Map(csp.split(";").map((d) => d.trim()).filter(Boolean).map((d) => {
    const [name, ...values] = d.split(/\s+/);
    return [name, values] as const;
  }));
}

function expectPolicy(csp: string | undefined) {
  expect(csp).toBeTruthy();
  const d = directives(csp!);
  expect(backendHosts).toHaveLength(8);
  expect([...(d.get("frame-src") ?? [])].sort()).toEqual(backendHosts.map((h) => `https://${h}`).sort());
  expect(d.get("object-src")).toEqual(["'none'"]);
  expect(d.get("base-uri")).toEqual(["'self'"]);
  expect(d.get("form-action")).toEqual(["'self'"]);
  expect(d.get("frame-ancestors")).toEqual(["'none'"]);
  expect(d.has("script-src")).toBe(false);
}

test("public pages carry the CSP with the backend's embed hosts and no script-src", async ({ request }) => {
  for (const path of ["/", "/signin", "/signin?mode=signup", "/terms"]) {
    const res = await request.get(path);
    expectPolicy(res.headers()["content-security-policy"]);
  }
});

for (const [role, email, paths] of [
  ["student", "student1@demo.example", ["/student/feed", "/student/journey"]],
  ["counselor", "counselor@demo.example", ["/counselor", "/counselor/students"]],
  ["admin", "admin@demo.example", ["/admin", "/admin/audit"]],
] as const) {
  test(`${role} pages carry the CSP`, async ({ page }) => {
    await page.context().clearCookies();
    await signIn(page, email, DEMO_PASSWORD, "away");
    for (const path of paths) {
      const res = await page.goto(path);
      expectPolicy(res!.headers()["content-security-policy"]);
    }
  });
}
