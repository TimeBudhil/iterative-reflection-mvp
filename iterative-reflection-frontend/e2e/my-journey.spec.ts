import { expect, test, type Page } from "@playwright/test";
import { seedLinkedStudent, type SeededStudent } from "./support/seed-student";
import { signIn as signInTo } from "./support/helpers";

// Needs the dev backend. Students are seeded through the real API (fresh each run).
const signIn = (page: Page, s: SeededStudent) => signInTo(page, s.email, s.password, /\/student\/feed$/);

type Reflection = { id: number; careerId: number; careerTitle: string; verdict: string; updatedAt: string; answers: { key: string; score: number }[] };

test("shows stats, tabs and rows from the reflections list and calls nothing else", async ({ page }) => {
  const student = await seedLinkedStudent({ reflections: 4, abandon: false, intake: false }); // YES, MAYBE, NO, YES
  await signIn(page, student);

  const apis: string[] = [];
  page.on("request", (r) => {
    const u = new URL(r.url());
    if (u.pathname.startsWith("/api/")) apis.push(`${r.method()} ${u.pathname}`);
  });
  const listCalls: URL[] = [];
  page.on("request", (r) => {
    const u = new URL(r.url());
    if (u.pathname === "/api/students/me/reflections") listCalls.push(u);
  });
  await page.goto("/student/journey");
  await expect(page.getByTestId("journey-row")).toHaveCount(3); // Saved = YES + MAYBE

  const list: Reflection[] = await page.evaluate(async () => (await (await fetch("/api/students/me/reflections?page=0&size=100")).json()).content);
  expect(list).toHaveLength(4);
  const count = (v: string) => list.filter((r) => r.verdict === v).length;

  await expect(page.getByTestId("stat-total")).toContainText("4");
  await expect(page.getByTestId("stat-YES")).toContainText(String(count("YES")));
  await expect(page.getByTestId("stat-MAYBE")).toContainText(String(count("MAYBE")));
  await expect(page.getByTestId("stat-NO")).toContainText(String(count("NO")));
  const verdicts = ["YES", "MAYBE", "NO"].filter((v) => count(v) > 0);
  await expect(page.getByRole("img", { name: /^Verdict split:/ })).toHaveAccessibleName(`Verdict split: ${verdicts.map((v) => `${count(v)} ${v}`).join(", ")}`);
  for (const v of ["YES", "MAYBE", "NO"]) {
    if (count(v) > 0) await expect(page.getByText(`${v}: ${count(v)}`, { exact: true })).toBeVisible();
    else await expect(page.getByText(new RegExp(`^${v}: \\d+$`))).toHaveCount(0);
  }
  const keys = [...new Set(list.flatMap((r) => r.answers.map((a) => a.key)))];
  expect(keys.length).toBeGreaterThan(0);
  for (const k of keys) {
    const scores = list.flatMap((r) => r.answers.filter((a) => a.key === k).map((a) => a.score));
    const avg = (scores.reduce((a, b) => a + b, 0) / scores.length).toFixed(1);
    await expect(page.getByTestId(`stat-avg-${k}`)).toContainText(avg);
  }

  // Newest first: the last career reflected on (highest id) leads the Saved list.
  const newest = list.reduce((a, b) => (b.id > a.id ? b : a));
  const saved = list.filter((r) => r.verdict !== "NO");
  const expectedSaved = [...saved].sort((a, b) => b.updatedAt.localeCompare(a.updatedAt) || b.id - a.id);
  const rows = page.getByTestId("journey-row");
  await expect(rows.first()).toContainText(newest.careerTitle);
  for (let i = 0; i < expectedSaved.length; i++) {
    await expect(rows.nth(i)).toContainText(expectedSaved[i].careerTitle);
    await expect(rows.nth(i)).toContainText(expectedSaved[i].verdict);
    await expect(rows.nth(i).locator("time")).toHaveText(new Date(expectedSaved[i].updatedAt).toLocaleDateString());
  }

  for (const [tab, n] of [["YES", count("YES")], ["MAYBE", count("MAYBE")], ["NO", count("NO")], ["All", 4], ["Saved", 3]] as const) {
    await page.getByRole("tab", { name: tab, exact: true }).click();
    await expect(rows).toHaveCount(n);
  }

  // The page itself called nothing but the reflections list (and the session probe /api/me).
  expect(apis.filter((c) => c !== "GET /api/me" && c !== "GET /api/settings/theme" && c !== "GET /api/students/me/reflections")).toEqual([]);

  // R6.1: the page asks the reflections list for page 0 at size=100 (the test's own fetch above is not counted).
  expect(listCalls.length).toBeGreaterThan(0);
  expect(listCalls[0].searchParams.get("page")).toBe("0");
  for (const u of listCalls) expect(u.searchParams.get("size")).toBe("100");

  // R6.4: every row carries "Edit reflection" to that career's form; the title opens review mode.
  await page.getByRole("tab", { name: "All", exact: true }).click();
  for (let i = 0; i < 4; i++) {
    const row = rows.nth(i);
    const edit = row.getByRole("link", { name: "Edit reflection" });
    await expect(edit).toBeVisible();
    await expect(edit).toHaveAttribute("href", /\/student\/careers\/\d+\/reflect$/);
  }
  const first = rows.first();
  const href = await first.getByRole("link").first().getAttribute("href");
  await first.getByRole("link").first().click();
  await expect(page).toHaveURL(new RegExp(`${href}$`));
  await expect(page.locator("article")).toHaveAttribute("data-mode", "review");
  await expect(page.getByRole("link", { name: "Edit reflection" }).or(page.getByRole("button", { name: "Edit reflection" }))).toBeVisible();

});

test("zero reflections shows the empty state linking to the feed", async ({ page }) => {
  const student = await seedLinkedStudent({ reflections: 0, abandon: false, intake: false });
  await signIn(page, student);
  await page.goto("/student/journey");
  await expect(page.getByText("Reflect on your first career to see your journey here.")).toBeVisible();
  await expect(page.getByRole("img", { name: /^Verdict split:/ })).toHaveCount(0);
  await page.getByRole("link", { name: "Go to the feed" }).click();
  await expect(page).toHaveURL(/\/student\/feed$/);
});

const paint = (loc: import("@playwright/test").Locator) =>
  loc.evaluate((el) => {
    const cs = getComputedStyle(el);
    return { bg: cs.backgroundColor, image: cs.backgroundImage };
  });

test("verdict colors: YES positive, MAYBE a highlight tint over opaque surface, NO muted and never red; bar proportional", async ({ page }) => {
  const student = await seedLinkedStudent({ reflections: 4, abandon: false, intake: false }); // YES, MAYBE, NO, YES
  await signIn(page, student);
  await page.goto("/student/journey");
  await page.getByRole("tab", { name: "All", exact: true }).click();
  const rows = page.getByTestId("journey-row");
  await expect(rows).toHaveCount(4);

  const token = (name: string) =>
    page.evaluate((n) => {
      const probe = document.createElement("div");
      probe.style.backgroundColor = `var(${n})`;
      document.body.appendChild(probe);
      const c = getComputedStyle(probe).backgroundColor;
      probe.remove();
      return c;
    }, name);
  const [positive, muted, surface, highlight] = await Promise.all([token("--positive"), token("--muted"), token("--surface"), token("--highlight")]);
  const badge = (v: string) => rows.locator("span", { hasText: new RegExp(`^${v}$`) }).first();

  expect((await paint(badge("YES"))).bg).toBe(positive);
  expect((await paint(badge("NO"))).bg).toBe(muted);
  const maybe = await paint(badge("MAYBE"));
  expect(maybe.bg).toBe(surface); // opaque surface underneath
  expect(maybe.image).toContain("linear-gradient"); // the highlight tint on top
  expect(maybe.image).not.toBe("none");
  // NO is never red.
  const no = await paint(badge("NO"));
  const [r, g, b] = no.bg.match(/\d+/g)!.map(Number);
  expect(r > g + 40 && r > b + 40).toBe(false);

  const bar = page.getByRole("img", { name: /^Verdict split:/ });
  const segs = bar.locator("> div");
  await expect(segs).toHaveCount(3);
  const total = (await bar.boundingBox())!.width;
  const widths = await Promise.all([0, 1, 2].map(async (i) => (await segs.nth(i).boundingBox())!.width / total));
  expect(widths[0]).toBeCloseTo(0.5, 1); // YES 2 of 4
  expect(widths[1]).toBeCloseTo(0.25, 1);
  expect(widths[2]).toBeCloseTo(0.25, 1);
  expect((await paint(segs.nth(1))).bg).toBe(highlight);
});

test("one verdict kind fills the whole bar", async ({ page }) => {
  const student = await seedLinkedStudent({ reflections: 1, abandon: false, intake: false }); // YES only
  await signIn(page, student);
  await page.goto("/student/journey");
  const bar = page.getByRole("img", { name: "Verdict split: 1 YES" });
  const segs = bar.locator("> div");
  await expect(segs).toHaveCount(1);
  const [barBox, segBox] = await Promise.all([bar.boundingBox(), segs.first().boundingBox()]);
  expect(segBox!.width).toBeCloseTo(barBox!.width, 0);
});
