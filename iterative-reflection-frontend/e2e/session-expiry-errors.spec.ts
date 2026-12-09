import { expect, test, type Page, type Route } from "@playwright/test";
import { signIn as signInTo } from "./support/helpers";

// Needs the dev backend (demo accounts, password "demo").
const signIn = (page: Page, email = "student1@demo.example") => signInTo(page, email);

const NOTICE = "Your session expired. Please sign in again.";

const problem = (status: number, extra: Record<string, unknown> = {}) => ({
  status,
  contentType: "application/problem+json",
  body: JSON.stringify({ status, ...extra }),
});

/** A `/api/me` body for the demo student, with `overrides` (a changed role or mustChangePassword). */
const meBody = (overrides: Record<string, unknown> = {}) =>
  JSON.stringify({ id: 3, email: "student1@demo.example", displayName: "Student", role: "STUDENT", mustChangePassword: false, intakePromptDue: false, ...overrides });

/** Makes `url` fail with `fail` until the returned `recover()` is called, after which requests go through. */
async function failUntilRecovered(page: Page, url: string, fail: (route: Route) => Promise<void>) {
  let failing = true;
  await page.route(url, (route) => (failing ? fail(route) : route.continue()));
  return () => {
    failing = false;
  };
}

test("R2.3: an expired session goes to /signin?next=<path> with the notice, and sign-in returns there", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  await page.goto("/student/journey");
  await expect(page.getByRole("navigation", { name: "Main" })).toBeVisible();

  await page.context().clearCookies({ name: "SESSION" }); // the server no longer knows this session
  await page.reload();

  await expect(page).toHaveURL(/\/signin\?next=%2Fstudent%2Fjourney&expired=1$/);
  await expect(page.getByRole("status")).toHaveText(NOTICE);

  await page.getByLabel("Email").fill("student1@demo.example");
  await page.getByLabel("Password").fill("demo");
  await page.getByRole("button", { name: "Sign in", exact: true }).click();
  await expect(page).toHaveURL(/\/student\/journey$/);
});

// The 404 is the open page that calls the API when signed out (useMe); /signin has its own 401 test below.
test("R2.3: a 401 on an open page (the 404) keeps the visitor there, no redirect", async ({ page }) => {
  const unauthorized = page.waitForResponse((res) => new URL(res.url()).pathname === "/api/me" && res.status() === 401);
  await page.goto("/no/such/page");
  await unauthorized;
  await page.waitForTimeout(500); // a redirect, if any, would have started by now
  await expect(page).toHaveURL(/\/no\/such\/page$/);
  await expect(page.getByRole("heading", { name: "Page not found" })).toBeVisible();
});

test("R2.3: a 401 on sign-in itself is wrong credentials, not an expiry", async ({ page }) => {
  await page.goto("/signin");
  await page.getByLabel("Email").fill("student1@demo.example");
  await page.getByLabel("Password").fill("nope");
  await page.getByRole("button", { name: "Sign in", exact: true }).click();
  await expect(page.locator("form [role=alert]")).toHaveText("Email or password is incorrect.");
  await expect(page).toHaveURL(/\/signin$/);
});

for (const [label, next] of [
  ["absolute URL", "https://evil.com"],
  ["protocol-relative URL", "//evil.com"],
  ["another role's prefix", "/admin/metrics"],
] as const) {
  test(`N2.5: next=${label} lands on the role home`, async ({ page }) => {
    await page.goto(`/signin?next=${encodeURIComponent(next)}`);
    await page.getByLabel("Email").fill("student1@demo.example");
    await page.getByLabel("Password").fill("demo");
    await page.getByRole("button", { name: "Sign in", exact: true }).click();
    await expect(page).toHaveURL(/localhost:\d+\/student\/explore$/);
  });
}

test("R2.6: an unmatched path renders a 404 with a link to the user's home", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  await page.goto("/no/such/page");
  await expect(page.getByRole("heading", { name: "Page not found" })).toBeVisible();
  await page.getByTestId("not-found-home").click();
  await expect(page).toHaveURL(/\/student\/feed$/);
});

test("R2.7: an unexpected 403 with nothing changed shows the no-access panel with a link home", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  await page.route("**/api/auth/signout", (route) =>
    route.fulfill(problem(403, { title: "Forbidden", detail: "Access is denied." })),
  );
  await page.getByTestId("user-menu-name").click();
  await page.getByRole("menuitem", { name: "Sign out" }).click();
  const panel = page.getByTestId("no-access");
  await expect(panel).toHaveText(/You don't have access to this\./);
  await expect(page.getByText("Access is denied")).toHaveCount(0);
  await panel.getByRole("link").click();
  await expect(page).toHaveURL(/\/student\/feed$/);
  await expect(page.getByTestId("no-access")).toHaveCount(0);
});

test("R2.7: an unexpected 403 after the role changed re-runs the guards instead", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  await page.route("**/api/auth/signout", (route) =>
    route.fulfill(problem(403, { title: "Forbidden" })),
  );
  await page.route("**/api/me", (route) =>
    route.fulfill({
      status: 200,
      contentType: "application/json",
      body: meBody({ role: "ADMIN" }),
    }),
  );
  await page.getByTestId("user-menu-name").click();
  await page.getByRole("menuitem", { name: "Sign out" }).click();
  await expect(page).toHaveURL(/\/admin\/metrics$/);
});

test("R11.6: a 5xx shows the retry panel with the request ID and Try again refetches", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  const recover = await failUntilRecovered(page, "**/api/me", (route) =>
    route.fulfill({
      status: 503,
      headers: { "X-Request-Id": "req-abc-123" },
      contentType: "application/json",
      body: JSON.stringify({ status: 503, trace: "java.lang.NullPointerException at x.y.Z" }),
    }),
  );
  await page.goto("/student/journey");
  const panel = page.getByTestId("retry-panel");
  await expect(panel).toBeVisible();
  await expect(page.getByTestId("request-id")).toHaveText("req-abc-123");
  await expect(page.getByText("NullPointerException")).toHaveCount(0);

  recover();
  await panel.getByRole("button", { name: "Try again" }).click();
  await expect(page.getByRole("heading", { name: "My Journey" })).toBeVisible();
  await expect(page.getByTestId("retry-panel")).toHaveCount(0);
});

test("R11.6: a network failure also shows the retry panel", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  await page.route("**/api/me", (route) => route.abort());
  await page.goto("/student/journey");
  await expect(page.getByTestId("retry-panel")).toContainText("We couldn't reach the server");
  await expect(page.getByTestId("request-id")).toHaveCount(0);
});

test("data pages show a skeleton while loading", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  await page.route("**/api/me", async (route) => {
    await new Promise((r) => setTimeout(r, 1500));
    await route.continue();
  });
  await page.goto("/student/journey");
  await expect(page.getByLabel("Loading")).toBeVisible();
  await expect(page.getByRole("heading", { name: "My Journey" })).toBeVisible();
});

// Task 08. The 403 tests above and the next one trigger the 403 from the sign-out action; the "page's own data request"
// test and the feed tests below use the feed's data request instead of the /api/me guard fetch.
test("R2.7: an unexpected 403 after mustChangePassword flipped redirects to /change-password", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  await page.route("**/api/auth/signout", (route) =>
    route.fulfill(problem(403, { title: "Forbidden" })),
  );
  await page.route("**/api/me", (route) =>
    route.fulfill({
      status: 200,
      contentType: "application/json",
      body: meBody({ mustChangePassword: true }),
    }),
  );
  await page.getByTestId("user-menu-name").click();
  await page.getByRole("menuitem", { name: "Sign out" }).click();
  await expect(page).toHaveURL(/\/change-password$/);
});

test("R2.7: an unexpected 403 on a page's own data request shows the no-access panel", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  await page.route("**/api/feed/next", (route) => route.fulfill(problem(403, { title: "Forbidden", detail: "Access is denied." })));
  await page.goto("/student/feed");
  await expect(page.getByTestId("no-access")).toHaveText(/You don't have access to this\./);
  await expect(page.getByText("Access is denied")).toHaveCount(0);
});

test("a slow feed request shows the skeleton, then the page", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  await page.route("**/api/feed/next", async (route) => {
    await new Promise((r) => setTimeout(r, 1500));
    await route.continue();
  });
  await page.goto("/student/feed");
  await expect(page.getByLabel("Loading")).toBeVisible();
  await expect(page.getByLabel("Loading")).toHaveCount(0);
});

test("R11.6: a feed 5xx shows the retry panel with the request ID and Try again refetches", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  const recover = await failUntilRecovered(page, "**/api/feed/next", (route) =>
    route.fulfill({ status: 500, headers: { "X-Request-Id": "req-feed-500" }, contentType: "application/json", body: "{}" }),
  );
  await page.goto("/student/feed");
  const panel = page.getByTestId("retry-panel");
  await expect(panel).toBeVisible();
  await expect(page.getByTestId("request-id")).toHaveText("req-feed-500");
  recover();
  const refetched = page.waitForRequest("**/api/feed/next");
  await panel.getByRole("button", { name: "Try again" }).click();
  await refetched;
  await expect(page.getByTestId("retry-panel")).toHaveCount(0);
});

test("R11.6: a feed network failure shows the retry panel and Try again refetches", async ({ page }) => {
  await signIn(page);
  await expect(page).toHaveURL(/\/student\/explore$/);
  const recover = await failUntilRecovered(page, "**/api/feed/next", (route) => route.abort());
  await page.goto("/student/feed");
  const panel = page.getByTestId("retry-panel");
  await expect(panel).toContainText("We couldn't reach the server");
  await expect(page.getByTestId("request-id")).toHaveCount(0);
  recover();
  const refetched = page.waitForRequest("**/api/feed/next");
  await panel.getByRole("button", { name: "Try again" }).click();
  await refetched;
  await expect(page.getByTestId("retry-panel")).toHaveCount(0);
});
