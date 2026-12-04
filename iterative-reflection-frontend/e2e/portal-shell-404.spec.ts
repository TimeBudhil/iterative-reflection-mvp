import { expect, test } from "@playwright/test";
import { DEMO_ACCOUNTS, DEMO_PASSWORD, signIn } from "./support/helpers";

// Task 05: portal shell per role (R11.1) and the 404 page (R2.6). Needs the dev backend (demo accounts).

for (const [role, account] of Object.entries(DEMO_ACCOUNTS)) {
  test(`R11.1: ${role}: the user menu shows the display name, Settings and Sign out`, async ({ page }) => {
    await signIn(page, account.email, DEMO_PASSWORD, account.home);
    const name = (await page.request.get("/api/me").then((r) => r.json())).displayName as string;
    expect(name).toBeTruthy();
    await expect(page.getByTestId("user-menu-name")).toHaveText(name);
    await page.getByTestId("user-menu-name").click();
    await expect(page.getByRole("menuitem", { name: "Settings" })).toBeVisible();
    await expect(page.getByRole("menuitem", { name: "Sign out" })).toBeVisible();
  });

  test(`R2.6: ${role}: an unmatched path shows the 404 with a link to the role home`, async ({ page }) => {
    await signIn(page, account.email, DEMO_PASSWORD, account.home);
    await page.goto("/no/such/page");
    await expect(page.getByRole("heading", { name: "Page not found" })).toBeVisible();
    await page.getByTestId("not-found-home").click();
    await expect(page).toHaveURL(account.home);
  });
}

test("R2.6: signed out: an unmatched path shows the 404 with a link to sign in", async ({ page }) => {
  await page.goto("/no/such/page");
  await expect(page.getByRole("heading", { name: "Page not found" })).toBeVisible();
  await page.getByTestId("not-found-home").click();
  await expect(page).toHaveURL(/\/signin$/);
});
