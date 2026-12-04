import { expect, test, type Page } from "@playwright/test";
import { signIn } from "./support/helpers";

// Needs the dev backend. R2.5 (sign out + Back) and N2.1 (no auth value in web storage). The R11.5 mutation-refresh
// check lives in settings.spec.ts ("changing the display name updates the user menu without a reload").

const web = (page: Page) =>
  page.evaluate(() => ({
    local: Object.fromEntries(Object.entries(localStorage)),
    session: Object.fromEntries(Object.entries(sessionStorage)),
  }));

/** Web storage may hold only the non-auth theme hint (D42). */
async function expectNoAuthInStorage(page: Page) {
  const { local, session } = await web(page);
  expect(Object.keys(local).filter((k) => k !== "ir-theme")).toEqual([]);
  expect(session).toEqual({});
}

test("sign out lands on /signin, Back shows no protected data, and storage never holds an auth value", async ({ page }) => {
  await signIn(page, "student1@demo.example", "demo", /\/student\/feed$/);
  await expect(page.getByRole("navigation", { name: "Main" })).toBeVisible();
  await expectNoAuthInStorage(page);

  // Give Back a protected page to return to (sign-in replaces its own history entry).
  await page.goto("/student/journey");
  await expect(page.getByRole("navigation", { name: "Main" })).toBeVisible();
  await page.getByTestId("user-menu-name").click();
  await page.getByRole("menuitem", { name: "Sign out" }).click();
  await expect(page).toHaveURL(/\/signin$/);
  await expectNoAuthInStorage(page);

  await page.goBack();
  await expect(page).toHaveURL(/\/signin(\?|$)/);
  await expect(page.getByRole("navigation", { name: "Main" })).toHaveCount(0);
  await expect(page.getByTestId("user-menu-name")).toHaveCount(0);
  await expectNoAuthInStorage(page);

  // The session is really gone: a protected path bounces to sign-in.
  await page.goto("/student/feed");
  await expect(page).toHaveURL(/\/signin/);
});
