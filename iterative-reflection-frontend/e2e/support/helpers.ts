import { expect, type APIRequestContext, type Browser, type Page } from "@playwright/test";

/** Shared e2e helpers. Everything goes through the page's baseURL and the Next `/api` rewrite, never a fixed port. */

export const DEMO_PASSWORD = "demo";
export const STUDENT_PASSWORD = "correct-horse-battery";
export const TERMS_VERSION = "2026-11-18";

/** The seeded demo accounts (password `DEMO_PASSWORD`) and where each role lands after sign-in. */
export const DEMO_ACCOUNTS = {
  student: { email: "student1@demo.example", home: /\/student\/explore$/ },
  counselor: { email: "counselor@demo.example", home: /\/counselor\/students$/ },
  admin: { email: "admin@demo.example", home: /\/admin\/metrics$/ },
} as const;

/** A unique throwaway email, so specs never collide on the shared dev database. */
export const uniqueEmail = (prefix = "e2e") => `${prefix}-${Date.now()}-${Math.random().toString(36).slice(2, 8)}@e2e.example`;

/**
 * Signs in through the sign-in form. `landing` optionally waits for the result: a URL pattern, or "away" for
 * "anywhere but /signin".
 */
export async function signIn(page: Page, email: string, password = DEMO_PASSWORD, landing?: RegExp | "away") {
  await page.goto("/signin");
  await page.getByLabel("Email").fill(email);
  await page.getByLabel("Password").fill(password);
  await page.getByRole("button", { name: "Sign in", exact: true }).click();
  if (landing === "away") await expect(page).not.toHaveURL(/\/signin/, { timeout: 30_000 });
  else if (landing) await expect(page).toHaveURL(landing);
}

/**
 * Swipes through the Explore deck over the API until the student is unlocked (10 swipes), so a fresh student can
 * reach the feed (D47). Needs a signed-in context. Does nothing for a student who is already unlocked.
 */
export async function unlockExplore(ctx: APIRequestContext): Promise<void> {
  for (let i = 0; i < 12; i++) {
    const me = await (await ctx.get("/api/me")).json();
    if (me.exploreUnlocked) return;
    const next = await (await ctx.get("/api/explore/next")).json();
    if (!next.card) return;
    const res = await ctx.post(`/api/explore/${next.card.careerId}/swipe`, {
      data: { direction: "NOT_FOR_ME" },
      headers: await csrfHeaders(ctx),
    });
    expect(res.status()).toBe(204);
  }
}

/** Unlocks the signed-in student over the API, then opens the feed. */
export async function openFeed(page: Page) {
  await unlockExplore(page.request);
  await page.goto("/student/feed");
}

/** Signs in, lands on Explore (the student home, D47), then unlocks and opens the feed for specs that start from it. */
export async function signInToFeed(page: Page, email: string, password = DEMO_PASSWORD) {
  await signIn(page, email, password, /\/student\/explore$/);
  await openFeed(page);
}

/** Primes the XSRF-TOKEN cookie (GET /api/me re-issues it, e.g. after sign-in cleared it) and returns the header. */
export async function csrfHeaders(ctx: APIRequestContext): Promise<Record<string, string>> {
  await ctx.get("/api/me");
  const cookie = (await ctx.storageState()).cookies.find((k) => k.name === "XSRF-TOKEN");
  return { "X-XSRF-TOKEN": decodeURIComponent(cookie?.value ?? "") };
}

/** The current XSRF token of the page's cookie jar. */
export async function xsrf(page: Page): Promise<string> {
  return (await csrfHeaders(page.request))["X-XSRF-TOKEN"];
}

export type NewStudent = { prefix: string; displayName?: string; password?: string; birthdate?: string; termsVersion?: string };

/** Signs a unique student up through the API (no sign-in) and returns the email. */
export async function signUpStudent(page: Page, opts: NewStudent): Promise<string> {
  const email = uniqueEmail(opts.prefix);
  const res = await page.request.post("/api/auth/signup", {
    headers: await csrfHeaders(page.request),
    data: {
      email,
      password: opts.password ?? STUDENT_PASSWORD,
      displayName: opts.displayName ?? "E2E Student",
      birthdate: opts.birthdate ?? "2000-01-01",
      acceptedTermsVersion: opts.termsVersion ?? TERMS_VERSION,
      acceptedPrivacyVersion: "1",
    },
  });
  expect(res.status()).toBe(201);
  return email;
}

/** Signs up and signs in a fresh student; resolves to the id of the career on their feed card. */
export async function freshStudent(page: Page, prefix: string, displayName = "E2E Student"): Promise<number> {
  const email = await signUpStudent(page, { prefix, displayName });
  await signInToFeed(page, email, STUDENT_PASSWORD);
  return Number((await page.getByRole("link", { name: "Start", exact: true }).getAttribute("href"))!.split("/").pop());
}

/**
 * Puts the app theme back to Grove (the setting is global state shared by every spec). Signs the demo admin in on a
 * throwaway context, so it never touches the calling page's session. Call from `afterEach`/`afterAll` of any spec that saves a theme.
 */
export async function resetThemeToGrove(browser: Browser): Promise<void> {
  const ctx = await browser.newContext();
  try {
    const page = await ctx.newPage();
    await signIn(page, "admin@demo.example", DEMO_PASSWORD, "away");
    const res = await page.request.put("/api/admin/settings/theme", {
      headers: await csrfHeaders(page.request),
      data: { presetId: "grove" },
    });
    expect(res.status()).toBe(200);
  } finally {
    await ctx.close();
  }
}
