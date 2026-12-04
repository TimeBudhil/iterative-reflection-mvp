import { expect, test } from "@playwright/test";
import { signIn } from "./support/helpers";

// Task 05: portal shell per role (R11.1) and the 404 page (R2.6). Needs the dev backend (demo accounts).
const ROLES = {
  student: { email: "student1@demo.example", home: /\/student\/feed$/ },
  counselor: { email: "counselor@demo.example", home: /\/counselor\/students$/ },
  admin: { email: "admin@demo.example", home: /\/admin\/metrics$/ },
} as const;

for (const [role, a] of Object.entries(ROLES)) {
  test(`${role}: the user menu shows the display name, Settings and Sign out`, async ({ page }) => {
    await signIn(page, a.email, "demo", a.home);
    const name = (await page.request.get("/api/me").then((r) => r.json())).displayName as string;
    expect(name).toBeTruthy();
    await expect(page.getByTestId("user-menu-name")).toHaveText(name);
    await page.getByTestId("user-menu-name").click();
    await expect(page.getByRole("menuitem", { name: "Settings" })).toBeVisible();
    await expect(page.getByRole("menuitem", { name: "Sign out" })).toBeVisible();
  });

  test(`${role}: an unmatched path shows the 404 with a link to the role home`, async ({ page }) => {
    await signIn(page, a.email, "demo", a.home);
    await page.goto("/no/such/page");
    await expect(page.getByRole("heading", { name: "Page not found" })).toBeVisible();
    await page.getByTestId("not-found-home").click();
    await expect(page).toHaveURL(a.home);
  });
}

test("signed out: an unmatched path shows the 404 with a link to sign in", async ({ page }) => {
  await page.goto("/no/such/page");
  await expect(page.getByRole("heading", { name: "Page not found" })).toBeVisible();
  await page.getByTestId("not-found-home").click();
  await expect(page).toHaveURL(/\/signin$/);
});
