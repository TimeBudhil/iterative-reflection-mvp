import { expect, test, type Page } from "@playwright/test";
import { DEMO_ACCOUNTS, STUDENT_PASSWORD, signIn, uniqueEmail } from "./support/helpers";

// Needs the dev backend with CSRF on (default). Task: dev stack and CSRF bootstrap (R11.2, R11.3, N2.2).

/** Records every POST/PUT/PATCH/DELETE to /api and its response status. */
function watchMutations(page: Page) {
  const seen: { method: string; path: string; status: number; token: string | undefined }[] = [];
  page.on("response", (res) => {
    const req = res.request();
    if (!["POST", "PUT", "PATCH", "DELETE"].includes(req.method())) return;
    const path = new URL(res.url()).pathname;
    if (path.startsWith("/api/")) seen.push({ method: req.method(), path, status: res.status(), token: req.headers()["x-xsrf-token"] });
  });
  return seen;
}

test("R11.2: GET /api/me through the rewrite is not rejected by CORS even with the frontend Origin", async ({ page, baseURL }) => {
  const res = await page.request.get("/api/me", { headers: { Origin: baseURL! } });
  expect(res.status()).toBe(401); // anonymous, not a text/plain "Invalid CORS request" 403
  expect(res.headers()["content-type"]).toContain("problem+json");
  expect((await page.context().cookies()).some((c) => c.name === "XSRF-TOKEN")).toBe(true);
});

test("R11.3: a demo account signs in on the first try from a clean browser", async ({ page }) => {
  await page.context().clearCookies();
  const mutations = watchMutations(page);
  await signIn(page, DEMO_ACCOUNTS.student.email, undefined, DEMO_ACCOUNTS.student.home);
  const signins = mutations.filter((m) => m.path === "/api/auth/signin");
  expect(signins).toHaveLength(1);
  expect(signins[0].status).toBe(200);
  expect(signins[0].token).toBeTruthy();
});

test("R11.3 + N2.2: unique signup auto-signs in, and the first mutation after sign-in carries a token and succeeds", async ({ page }) => {
  await page.context().clearCookies();
  const mutations = watchMutations(page);
  await page.goto("/signin?mode=signup");
  await page.getByLabel("Email").fill(uniqueEmail("csrf"));
  await page.getByLabel("Password").fill(STUDENT_PASSWORD);
  await page.getByLabel("Display name").fill("CSRF Student");
  await page.getByLabel("Birthdate").fill("2005-05-05");
  await page.getByLabel(/I agree to the/).check();
  await page.getByRole("button", { name: "Create account" }).click();
  await expect(page).toHaveURL(/\/student\/explore$/, { timeout: 30_000 });
  const signup = mutations.filter((m) => m.path === "/api/auth/signup");
  expect(signup).toHaveLength(1);
  expect(signup[0].status).toBe(201);
  expect(mutations.filter((m) => m.path === "/api/auth/signin").map((m) => m.status)).toEqual([200]);

  // First mutation after the auto sign-in (which cleared the token): rename in settings.
  await page.goto("/student/settings");
  await page.getByLabel("Display name").fill("Renamed CSRF");
  await page.getByRole("button", { name: "Save" }).click();
  await expect(page.getByTestId("user-menu-name")).toHaveText("Renamed CSRF");
  const renames = mutations.filter((m) => m.method === "PATCH" && m.path === "/api/me");
  expect(renames.length).toBeGreaterThan(0);
  expect(renames.every((m) => m.status === 200 && !!m.token)).toBe(true);
  expect(mutations.some((m) => m.status === 403)).toBe(false);
});
