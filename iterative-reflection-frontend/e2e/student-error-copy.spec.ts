import { expect, test, type Page } from "@playwright/test";
import { signIn, xsrf } from "./support/helpers";
import { seedLinkedStudent, type SeededStudent } from "./support/seed-student";

// N5.2 on the student pages: every status (400/401/403/404/409/429/5xx) with a poison `detail` shows written copy
// on reads (every student page, incl. review mode and edit) and on every student write, never raw JSON or `detail`.
const LEAK = "RAWLEAK-do-not-render";
const READ_STATUSES = [400, 401, 403, 404, 409, 429, 500, 503];
const WRITE_STATUSES = [400, 401, 403, 404, 409, 429, 500];

const current = new WeakMap<Page, [number, string[]]>();

async function fail(page: Page, status: number, methods: string[]) {
  current.set(page, [status, methods]);
  await page.unroute("**/api/**");
  await page.route("**/api/**", (route) => {
    const req = route.request();
    if ((req.method() === "GET" && new URL(req.url()).pathname === "/api/me") || !methods.includes(req.method())) return route.continue();
    return route.fulfill({
      status,
      contentType: "application/problem+json",
      headers: { "X-Request-Id": "req-test" },
      body: JSON.stringify({ title: LEAK, detail: LEAK, status }),
    });
  });
}

async function expectClean(page: Page, label: string) {
  const text = await page.locator("body").innerText();
  expect(text, label).not.toContain(LEAK);
  expect(text, `${label} shows raw JSON`).not.toMatch(/\{\s*"(title|detail|status)"/);
  expect(text.trim().length, `${label} is blank`).toBeGreaterThan(0);
}

/** Clicks when the control is there; a 401/403 can already have replaced the page with its written copy. */
async function tryClick(page: Page, target: ReturnType<Page["locator"]>) {
  await target.click({ timeout: 5000 }).catch(() => {});
}

/** Opens a page; a 401 from the previous step may have sent the student to sign-in, so sign back in first. */
async function go(page: Page, s: SeededStudent, path: string) {
  if (/\/signin/.test(page.url())) {
    await page.unroute("**/api/**");
    await signInAs(page, s);
    const active = current.get(page);
    if (active) await fail(page, ...active);
  }
  await page.goto(path);
}

async function signInAs(page: Page, s: SeededStudent) {
  await page.context().clearCookies();
  await signIn(page, s.email, s.password, "away");
}

async function reflectedCareerId(page: Page): Promise<number> {
  const list = await (await page.request.get("/api/students/me/reflections?page=0&size=100")).json();
  return list.content[0].careerId;
}

test("every student page, review mode and edit show written copy for every read status", async ({ page }) => {
  test.setTimeout(240_000);
  const s = await seedLinkedStudent({ reflections: 3, abandon: false, intake: true });
  await signInAs(page, s);
  const reflected = await reflectedCareerId(page);
  const feed = await (await page.request.get("/api/feed/next")).json();
  const open = feed.career.id;
  const paths = [
    "/student/feed", "/student/journey", "/student/settings", "/student/intake",
    `/student/careers/${open}`, `/student/careers/${open}/reflect`,
    `/student/careers/${reflected}`, `/student/careers/${reflected}/reflect`,
  ];
  for (const status of READ_STATUSES) {
    await fail(page, status, ["GET"]);
    for (const path of paths) {
      await page.goto(path);
      await page.waitForTimeout(400);
      await expectClean(page, `${path} @ ${status}`);
    }
  }
});

test("failed student writes show written copy only", async ({ page }) => {
  test.setTimeout(300_000);
  const s = await seedLinkedStudent({ reflections: 3, abandon: false, intake: true });
  await signInAs(page, s);
  const reflected = await reflectedCareerId(page);
  const feed = await (await page.request.get("/api/feed/next")).json();
  const open: number = feed.career.id;
  const writes = ["PUT", "POST", "PATCH", "DELETE"];

  for (const status of WRITE_STATUSES) {
    // display name
    await fail(page, status, writes);
    await go(page, s, "/student/settings");
    await page.getByLabel("Display name").fill(`Renamed ${status}`, { timeout: 5000 }).catch(() => {});
    await tryClick(page, page.getByRole("button", { name: "Save", exact: true }));
    await page.waitForTimeout(500);
    await expectClean(page, `display name @ ${status}`);

    // link counselor by code
    await go(page, s, "/student/settings");
    await page.getByLabel("Join code").fill("ABCD2345", { timeout: 5000 }).catch(() => {});
    await tryClick(page, page.getByRole("button", { name: "Link counselor" }));
    await page.waitForTimeout(500);
    await expectClean(page, `link counselor @ ${status}`);

    // revoke
    await go(page, s, "/student/settings");
    await tryClick(page, page.getByTestId("counselor-link").first().getByRole("button", { name: "Revoke" }));
    await tryClick(page, page.getByRole("dialog").getByRole("button", { name: "Revoke" }));
    await page.waitForTimeout(500);
    await expectClean(page, `revoke @ ${status}`);

    // edit reflection (PUT)
    await go(page, s, `/student/careers/${reflected}/reflect`);
    await tryClick(page, page.getByRole("button", { name: /save|submit/i }).first());
    await page.waitForTimeout(500);
    await expectClean(page, `edit reflection @ ${status}`);

    // viewing a page, then abandoning
    await go(page, s, `/student/careers/${open}`);
    await page.waitForTimeout(500);
    await expectClean(page, `page view @ ${status}`);
    await tryClick(page, page.getByRole("button", { name: "This isn't for me" }));
    await tryClick(page, page.getByRole("dialog").getByRole("button", { name: "Yes, skip it" }));
    await page.waitForTimeout(500);
    await expectClean(page, `abandon @ ${status}`);
  }
});

test("a failed new-reflection submit shows written copy only", async ({ page }) => {
  test.setTimeout(240_000);
  const s = await seedLinkedStudent({ reflections: 0, abandon: false, intake: false });
  await signInAs(page, s);
  const id: number = (await (await page.request.get("/api/feed/next")).json()).career.id;
  const exp = await (await page.request.get(`/api/careers/${id}/experience`)).json();
  for (let n = 1; n <= exp.pages.length; n++) {
    const r = await page.request.post(`/api/careers/${id}/pages/${n}/viewed`, { headers: { "X-XSRF-TOKEN": await xsrf(page) } });
    expect(r.status()).toBe(200);
  }
  for (const status of WRITE_STATUSES) {
    await fail(page, status, ["POST"]);
    await page.goto(`/student/careers/${id}/reflect`);
    for (const key of ["interest", "values", "lifestyle", "responsibilities", "sacrifices"]) {
      await page.getByTestId(`question-${key}`).getByText("5", { exact: true }).click();
    }
    await page.getByText("NO", { exact: true }).click();
    await page.getByRole("button", { name: "Submit reflection" }).click();
    await page.waitForTimeout(500);
    await expectClean(page, `submit @ ${status}`);
  }
});

test("a per-field 400 on the password form shows under its input", async ({ page }) => {
  const s = await seedLinkedStudent({ reflections: 0, abandon: false, intake: false });
  await signInAs(page, s);
  await page.route("**/api/me/password", (route) =>
    route.fulfill({
      status: 400,
      contentType: "application/problem+json",
      body: JSON.stringify({ title: "Bad Request", status: 400, detail: LEAK, errors: [{ field: "newPassword", message: "Password must be 12 to 72 characters." }] }),
    }),
  );
  await page.goto("/student/settings");
  await page.getByLabel("Current password").fill(s.password);
  await page.getByLabel("New password", { exact: true }).fill("a-long-enough-password");
  await page.getByLabel("Confirm new password").fill("a-long-enough-password");
  await page.getByRole("button", { name: "Change password" }).click();
  await expect(page.getByText("Password must be 12 to 72 characters.")).toBeVisible();
  await expectClean(page, "password 400");
});
