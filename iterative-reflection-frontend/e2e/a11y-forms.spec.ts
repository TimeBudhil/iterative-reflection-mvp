import { expect, test, type Page } from "@playwright/test";
import { seedLinkedStudent } from "./support/seed-student";
import { signIn } from "./support/helpers";

const problem = (errors: { field: string; message: string }[]) => ({
  status: 400,
  contentType: "application/problem+json",
  body: JSON.stringify({ title: "Bad Request", status: 400, detail: "Validation failed.", errors }),
});

/** The alert inside `scope` must be pointed at by some control's aria-describedby (the field it belongs to). */
async function expectAlertTied(scope: import("@playwright/test").Locator, message: string) {
  const alert = scope.getByRole("alert").filter({ hasText: message });
  await expect(alert).toBeVisible();
  const id = await alert.getAttribute("id");
  expect(id, "the error needs an id to be referenced").toBeTruthy();
  const tied = await alert.evaluate((el) => !!document.querySelector(`[aria-describedby~="${el.id}"]`));
  expect(tied, `a control points at #${id}`).toBe(true);
}


// N3.3: field errors are tied to their input via aria-describedby and announced; N4.2: the sidebar collapses.

/** Every invalid input must point (aria-describedby) at non-empty text that is announced (role=alert). */
async function expectErrorsWired(page: Page, minInvalid = 1) {
  const invalid = page.locator('[aria-invalid="true"]');
  await expect(invalid.first()).toBeVisible();
  const n = await invalid.count();
  expect(n).toBeGreaterThanOrEqual(minInvalid);
  for (let i = 0; i < n; i++) {
    const info = await invalid.nth(i).evaluate((el) => {
      const ids = (el.getAttribute("aria-describedby") ?? "").split(/\s+/).filter(Boolean);
      const targets = ids.map((id) => document.getElementById(id)).filter((t): t is HTMLElement => !!t);
      return {
        resolved: targets.length === ids.length && ids.length > 0,
        announced: targets.some((t) => t.getAttribute("role") === "alert" && (t.textContent ?? "").trim().length > 0),
      };
    });
    expect(info, `invalid field #${i}`).toEqual({ resolved: true, announced: true });
  }
}

test("sign-up field errors are described and announced", async ({ page }) => {
  await page.goto("/signin?mode=signup");
  await page.getByLabel("Password").fill("short");
  await page.getByLabel(/I agree to the/).check();
  await page.getByRole("button", { name: "Create account" }).click();
  await expectErrorsWired(page, 3);
});

test("settings profile error is described and announced", async ({ page }) => {
  const s = await seedLinkedStudent({ reflections: 0, abandon: false, intake: false });
  await page.goto("/signin");
  await page.getByLabel("Email").fill(s.email);
  await page.getByLabel("Password").fill(s.password);
  await page.getByRole("button", { name: "Sign in", exact: true }).click();
  await expect(page).toHaveURL(/\/student\/feed$/);
  await page.goto("/student/settings");
  await page.getByLabel("Display name").fill("");
  await page.getByRole("button", { name: /save/i }).first().click();
  await expectErrorsWired(page);
});

test("the sidebar collapses behind a menu button at 1024 and 768 px", async ({ page }) => {
  await page.goto("/signin");
  await page.getByLabel("Email").fill("counselor@demo.example");
  await page.getByLabel("Password").fill("demo");
  await page.getByRole("button", { name: "Sign in", exact: true }).click();
  await expect(page).toHaveURL(/\/counselor\/students$/);
  for (const width of [1280, 1024, 768]) {
    await page.setViewportSize({ width, height: 800 });
    const menu = page.getByRole("button", { name: "Menu" });
    const nav = page.getByRole("navigation", { name: "Main" });
    if (width >= 1280) {
      await expect(menu).toBeHidden();
      await expect(nav).toBeVisible();
      continue;
    }
    await expect(menu).toBeVisible();
    await expect(nav).toBeHidden();
    await menu.focus();
    await page.keyboard.press("Enter");
    await expect(menu).toHaveAttribute("aria-expanded", "true");
    await page.getByRole("link", { name: "Settings", exact: true }).click();
    await expect(page).toHaveURL(/\/counselor\/settings$/);
    await expect(nav).toBeHidden();
    await page.getByRole("button", { name: "Menu" }).click();
    await page.getByRole("link", { name: "Students", exact: true }).click();
    await expect(page).toHaveURL(/\/counselor\/students$/);
  }
});

// N3.3 on the student forms: reflection, intake, password, link-by-code.
test("reflection form: every input is labelled and a field error is tied to its control", async ({ page }) => {
  const s = await seedLinkedStudent({ reflections: 0, abandon: false, intake: false });
  await signIn(page, s.email, s.password, /\/student\/feed$/);
  await page.getByRole("link", { name: "Start", exact: true }).click();
  await expect(page).toHaveURL(/\/student\/careers\/(\d+)$/);
  const id = page.url().match(/careers\/(\d+)/)![1];
  const exp = await (await page.request.get(`/api/careers/${id}/experience`)).json();
  for (let n = 1; n <= exp.lastPage; n++) {
    const xsrf = decodeURIComponent((await page.context().cookies()).find((c) => c.name === "XSRF-TOKEN")!.value);
    await page.request.post(`/api/careers/${id}/pages/${n}/viewed`, { headers: { "X-XSRF-TOKEN": xsrf } });
  }
  await page.route("**/api/careers/*/reflection", (route) => route.fulfill(problem([{ field: "answers[values].score", message: "Score must be between 1 and 10." }])));
  await page.goto(`/student/careers/${id}/reflect`);
  const form = page.locator("form");
  await expect(form.getByRole("radio").first()).toBeVisible();
  // Every control has an accessible name.
  const unnamed = await form.locator("textarea, input, [role=radio], [role=radiogroup], button").evaluateAll((els) =>
    els
      .filter((el) => {
        const e = el as HTMLElement;
        return !(e.getAttribute("aria-label") || e.getAttribute("aria-labelledby") || (e.textContent ?? "").trim() || (e as HTMLInputElement).labels?.length || e.closest("label"));
      })
      .map((el) => el.outerHTML.slice(0, 80)),
  );
  expect(unnamed).toEqual([]);
  for (const key of ["interest", "values", "lifestyle", "responsibilities", "sacrifices"]) {
    await page.getByTestId(`question-${key}`).getByText("5", { exact: true }).click();
  }
  await page.getByText("YES", { exact: true }).click();
  await page.getByRole("button", { name: "Submit reflection" }).click();
  await expectAlertTied(page.getByTestId("question-values"), "Score must be between 1 and 10.");
});

test("intake form: a field error is described and announced", async ({ page }) => {
  const s = await seedLinkedStudent({ reflections: 3, abandon: false, intake: false });
  await signIn(page, s.email, s.password, /\/student\/feed$/);
  await page.getByRole("button", { name: "Not now" }).click();
  await page.route("**/api/intake", (route) =>
    route.request().method() === "POST" ? route.fulfill(problem([{ field: "answers[goals].text", message: "Must be at most 2000 characters." }])) : route.fallback(),
  );
  await page.goto("/student/intake");
  await page.getByRole("button", { name: "Health & Medicine" }).click();
  await page.getByLabel("What are your goals for after school?").fill("Become a nurse");
  await page.getByRole("button", { name: "Save interests" }).click();
  await expectErrorsWired(page);
  await expectAlertTied(page.getByTestId("intake-goals"), "Must be at most 2000 characters.");
});

test("password form: mismatch and wrong-current errors are described and announced", async ({ page }) => {
  const s = await seedLinkedStudent({ reflections: 0, abandon: false, intake: false });
  await signIn(page, s.email, s.password, /\/student\/feed$/);
  await page.goto("/student/settings");
  await page.getByLabel("Current password").fill(s.password);
  await page.getByLabel("New password", { exact: true }).fill("a-brand-new-password-1");
  await page.getByLabel("Confirm new password").fill("something-else-entirely");
  await page.getByRole("button", { name: "Change password" }).click();
  await expectErrorsWired(page);
  await page.getByLabel("Confirm new password").fill("a-brand-new-password-1");
  await page.getByLabel("Current password").fill("wrong-current-password");
  await page.getByRole("button", { name: "Change password" }).click();
  await expectErrorsWired(page);
});

test("link-by-code form: a 404 is described and announced", async ({ page }) => {
  const s = await seedLinkedStudent({ reflections: 0, abandon: false, intake: false });
  await signIn(page, s.email, s.password, /\/student\/feed$/);
  await page.goto("/student/settings#my-counselors");
  await page.getByLabel("Join code").fill("ZZZZZZZZ");
  await page.getByRole("button", { name: "Link counselor" }).click();
  await expectErrorsWired(page);
});

test("student: the sidebar sits behind the Menu button below 1280 px and opens and closes from it", async ({ page }) => {
  const s = await seedLinkedStudent({ reflections: 0, abandon: false, intake: false });
  await signIn(page, s.email, s.password, /\/student\/feed$/);
  const menu = page.getByRole("button", { name: "Menu" });
  const nav = page.getByRole("navigation", { name: "Main" });
  await page.setViewportSize({ width: 1280, height: 800 });
  await expect(menu).toBeHidden();
  await expect(nav).toBeVisible();
  for (const width of [1024, 768]) {
    await page.setViewportSize({ width, height: 800 });
    await expect(menu).toBeVisible();
    await expect(nav).toBeHidden();
    await menu.click();
    await expect(menu).toHaveAttribute("aria-expanded", "true");
    await expect(nav).toBeVisible();
    await menu.click();
    await expect(menu).toHaveAttribute("aria-expanded", "false");
    await expect(nav).toBeHidden();
    await menu.click();
    await page.getByRole("link", { name: "My Journey" }).click();
    await expect(page).toHaveURL(/\/student\/journey$/);
    await expect(nav).toBeHidden();
    await page.getByRole("button", { name: "Menu" }).click();
    await page.getByRole("link", { name: "Feed", exact: true }).click();
    await expect(page).toHaveURL(/\/student\/feed$/);
  }
});
