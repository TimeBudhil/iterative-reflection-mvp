import { expect, test, type Page } from "@playwright/test";
import { freshStudent as freshStudentFor, signIn, xsrf } from "./support/helpers";
import { seedLinkedStudent } from "./support/seed-student";

// Needs the dev backend. Each test signs up a fresh student through the API.
const freshStudent = (page: Page) => freshStudentFor(page, "viewer", "Viewer Tester");

test("pages through the career, saves progress, shows Reflect only on the last page", async ({ page }) => {
  const id = await freshStudent(page);
  const viewed: string[] = [];
  page.on("request", (r) => {
    const m = r.url().match(/\/pages\/(\d+)\/viewed$/);
    if (m && r.method() === "POST") viewed.push(m[1]);
  });
  await page.getByRole("link", { name: "Start", exact: true }).click();
  await expect(page).toHaveURL(new RegExp(`/student/careers/${id}$`), { timeout: 30_000 }); // first dev compile of the route

  const indicator = page.getByTestId("page-indicator");
  await expect(indicator).toHaveText(/^Page 1 of (\d+)$/);
  const last = Number((await indicator.textContent())!.match(/of (\d+)/)![1]);
  await expect(page.getByRole("button", { name: "Previous" })).toBeDisabled();
  await expect(page.getByRole("link", { name: "Reflect on this career" })).toHaveCount(0);
  const bar = page.getByRole("progressbar", { name: `Page 1 of ${last}` });
  await expect(bar).toHaveAttribute("aria-valuenow", "1");
  await expect(bar).toHaveAttribute("aria-valuemax", String(last));

  // Page 2 holds the video embed, the last page the external link.
  await page.getByRole("button", { name: "Next", exact: true }).click();
  await expect(indicator).toHaveText(`Page 2 of ${last}`);
  await expect(page.getByRole("progressbar", { name: `Page 2 of ${last}` })).toHaveAttribute("aria-valuenow", "2");
  const frame = page.locator("iframe");
  await expect(frame).toHaveAttribute("sandbox", "allow-scripts allow-same-origin allow-presentation");
  expect(await frame.getAttribute("title")).toBeTruthy();

  for (let n = 3; n <= last; n++) await page.getByRole("button", { name: "Next", exact: true }).click();
  await expect(indicator).toHaveText(`Page ${last} of ${last}`);
  await expect(page.getByRole("progressbar", { name: `Page ${last} of ${last}` })).toHaveAttribute("aria-valuenow", String(last));
  const link = page.getByRole("link", { name: "Reflect on this career" });
  await expect(link).toHaveAttribute("href", `/student/careers/${id}/reflect`);
  await expect(page.getByRole("button", { name: "Next", exact: true })).toBeDisabled();
  const external = page.locator('a[target="_blank"]');
  await expect(external).toHaveAttribute("rel", "noopener noreferrer");

  await page.getByRole("button", { name: "Previous" }).click();
  await expect(page.getByRole("link", { name: "Reflect on this career" })).toHaveCount(0);

  expect(viewed).toEqual(expect.arrayContaining(["1", "2", String(last)]));
});

test("reopening resumes at lastViewedPage", async ({ page }) => {
  const id = await freshStudent(page);
  const res = await page.request.post(`/api/careers/${id}/pages/2/viewed`, { headers: { "X-XSRF-TOKEN": await xsrf(page) } });
  expect(res.status()).toBe(200);
  await page.goto(`/student/careers/${id}`);
  await expect(page.getByTestId("page-indicator")).toHaveText(/^Page 2 of/);
});

test("a career that isn't the in-progress card shows the unavailable state", async ({ page }) => {
  const id = await freshStudent(page);
  await page.goto(`/student/careers/${id + 1}`);
  await expect(page.getByText("This career isn't available right now.")).toBeVisible();
  await page.getByRole("link", { name: "Back to the feed" }).click();
  await expect(page).toHaveURL(/\/student\/feed$/);

  await page.goto("/student/careers/999999");
  await expect(page.getByText("This career isn't available right now.")).toBeVisible();
});

test("renders IMAGE_URL, AUDIO_EMBED and EXTERNAL_LINK blocks safely", async ({ page }) => {
  const id = await freshStudent(page);
  await page.route(`**/api/careers/${id}/experience`, (route) =>
    route.fulfill({
      contentType: "application/json",
      body: JSON.stringify({
        id,
        title: "Mock",
        lastPage: 1,
        lastViewedPage: 0,
        pages: [
          {
            number: 1,
            title: "Blocks",
            blocks: [
              { type: "TEXT", text: "Hello\n\nWorld" },
              { type: "IMAGE_URL", url: "https://example.com/x.png", label: "A diagram" },
              { type: "AUDIO_EMBED", url: "https://w.soundcloud.com/player/?x=1", label: "A podcast" },
              { type: "EXTERNAL_LINK", url: "https://www.bls.gov/ooh/", label: "More info" },
            ],
          },
        ],
      }),
    }),
  );
  await page.goto(`/student/careers/${id}`);
  await expect(page.getByRole("img", { name: "A diagram" })).toBeVisible();
  await expect(page.locator('iframe[title="A podcast"]')).toHaveAttribute("sandbox", "allow-scripts allow-same-origin allow-presentation");
  const link = page.getByRole("link", { name: "More info" });
  await expect(link).toHaveAttribute("target", "_blank");
  await expect(link).toHaveAttribute("rel", "noopener noreferrer");
  await expect(page.getByText("World")).toBeVisible();
});

test("a reflected career opens in review mode: free navigation, no reflect button, no progress calls", async ({ page }) => {
  const id = await freshStudent(page);
  await page.route("**/api/students/me/reflections*", (route) =>
    route.fulfill({
      contentType: "application/json",
      body: JSON.stringify({ content: [{ careerId: id }], page: { size: 100, number: 0, totalElements: 1, totalPages: 1 } }),
    }),
  );
  let viewedCalls = 0;
  page.on("request", (r) => {
    if (/\/viewed$/.test(r.url())) viewedCalls++;
  });
  await page.goto(`/student/careers/${id}`);
  await expect(page.getByTestId("page-indicator")).toHaveText(/^Page 1 of/);
  await page.getByRole("list", { name: "Jump to page" }).getByRole("button", { name: "3", exact: true }).click();
  await expect(page.getByTestId("page-indicator")).toHaveText(/^Page 3 of/);
  const bar = page.getByRole("progressbar");
  await expect(bar).toHaveAttribute("aria-valuenow", "3");
  await expect(bar).toHaveAccessibleName(/^Page 3 of \d+$/);
  await expect(page.getByRole("link", { name: "Reflect on this career" })).toHaveCount(0);
  expect(viewedCalls).toBe(0);
});

test("after viewing page 2, going back to the feed shows Continue (page 2 of m) at once", async ({ page }) => {
  await freshStudent(page); // leaves the feed loaded (and cached) with "Start"
  await page.getByRole("link", { name: "Start", exact: true }).click();
  await expect(page.getByTestId("page-indicator")).toHaveText(/^Page 1 of (\d+)$/, { timeout: 30_000 });
  const last = Number((await page.getByTestId("page-indicator").textContent())!.match(/of (\d+)/)![1]);
  await page.getByRole("button", { name: "Next", exact: true }).click();
  await expect(page.getByTestId("page-indicator")).toHaveText(`Page 2 of ${last}`);
  await page.getByRole("link", { name: "Feed", exact: true }).first().click();
  await expect(page.getByRole("link", { name: `Continue (page 2 of ${last})` })).toBeVisible();
});

test("an unexpected error loading the experience shows the shared retry panel with the request id", async ({ page }) => {
  const id = await freshStudent(page);
  await page.route(`**/api/careers/${id}/experience`, (route) =>
    route.fulfill({ status: 500, contentType: "application/problem+json", headers: { "X-Request-Id": "req-viewer-1" }, body: "{}" }),
  );
  await page.goto(`/student/careers/${id}`);
  await expect(page.getByTestId("retry-panel")).toBeVisible();
  await expect(page.getByTestId("request-id")).toHaveText("req-viewer-1");
});

test("R4.7: the progress bar follows Next and Previous", async ({ page }) => {
  const id = await freshStudent(page);
  await page.goto(`/student/careers/${id}`);
  const indicator = page.getByTestId("page-indicator");
  await expect(indicator).toHaveText(/^Page 1 of (\d+)$/);
  const last = Number((await indicator.textContent())!.match(/of (\d+)/)![1]);
  const bar = page.getByRole("progressbar");
  await page.getByRole("button", { name: "Next", exact: true }).click();
  await expect(bar).toHaveAccessibleName(`Page 2 of ${last}`);
  await expect(bar).toHaveAttribute("aria-valuenow", "2");
  await page.getByRole("button", { name: "Previous" }).click();
  await expect(bar).toHaveAccessibleName(`Page 1 of ${last}`);
  await expect(bar).toHaveAttribute("aria-valuenow", "1");
});

test("R4.5/D36: from My Journey the review page jumper marks the current page with aria-current, and Previous/Next move the bar", async ({ page }) => {
  const student = await seedLinkedStudent({ reflections: 1, abandon: false, intake: false });
  await signIn(page, student.email, student.password, /\/student\/feed$/);
  await page.goto("/student/journey");
  await page.getByRole("tab", { name: "All", exact: true }).click();
  await page.getByTestId("journey-row").first().getByRole("link").first().click();
  await expect(page.locator("article")).toHaveAttribute("data-mode", "review");
  const jump = page.getByRole("list", { name: "Jump to page" });
  await expect(jump.locator('[aria-current="page"]')).toHaveText("1");
  await page.getByRole("button", { name: "Next", exact: true }).click();
  await expect(jump.locator('[aria-current="page"]')).toHaveText("2");
  await expect(jump.locator('[aria-current="page"]')).toHaveCount(1);
  await expect(page.getByRole("progressbar")).toHaveAttribute("aria-valuenow", "2");
  await page.getByRole("button", { name: "Previous" }).click();
  await expect(page.getByRole("progressbar")).toHaveAttribute("aria-valuenow", "1");
  await expect(page.getByRole("button", { name: /isn't for me/i })).toHaveCount(0);
});

for (const status of [404, 409]) {
  test(`R4.6: a ${status} loading the experience shows the unavailable copy and a feed link`, async ({ page }) => {
    const id = await freshStudent(page);
    await page.route(`**/api/careers/${id}/experience`, (route) =>
      route.fulfill({ status, contentType: "application/problem+json", body: JSON.stringify({ status, detail: "poison detail" }) }),
    );
    await page.goto(`/student/careers/${id}`);
    await expect(page.getByText("This career isn't available right now.")).toBeVisible();
    await expect(page.getByText("poison detail")).toHaveCount(0);
    await expect(page.getByRole("link", { name: "Back to the feed" })).toHaveAttribute("href", "/student/feed");
  });
}
