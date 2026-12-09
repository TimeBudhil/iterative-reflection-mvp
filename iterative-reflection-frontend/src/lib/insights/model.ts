/** Pure display logic for My Journey's Insights tab (R15.1, R15.2). Affinity numbers never reach this model (D51). */

export type Interest = { tagId?: number; name?: string; category?: string };
export type TrendMonth = { month?: string; averages?: Record<string, number> };

export type InterestGroup = { category: string; tags: { tagId: number; name: string }[] };

/** Chips grouped by category; categories and chips keep the order of the backend's ranking. */
export function groupInterestsByCategory(interests: Interest[]): InterestGroup[] {
  const groups = new Map<string, InterestGroup>();
  for (const i of interests) {
    const category = i.category ?? "";
    const group = groups.get(category) ?? { category, tags: [] };
    group.tags.push({ tagId: i.tagId ?? 0, name: i.name ?? "" });
    groups.set(category, group);
  }
  return [...groups.values()];
}

const MONTHS = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"];

/** "2030-01" is a UTC calendar month (D104); label it without building a Date, so no timezone can shift it. */
export function monthLabel(month: string): string {
  const [year, m] = month.split("-");
  return `${MONTHS[Number(m) - 1] ?? m} ${year}`;
}

export type TrendTable = {
  keys: string[];
  rows: { month: string; label: string; values: (number | null)[] }[];
};

/** The text equivalent of the chart (N3.7): a column per dimension, a row per month. */
export function trendTable(months: TrendMonth[]): TrendTable {
  const keys: string[] = [];
  for (const m of months) {
    for (const key of Object.keys(m.averages ?? {})) if (!keys.includes(key)) keys.push(key);
  }
  return {
    keys,
    rows: months.map((m) => ({
      month: m.month ?? "",
      label: monthLabel(m.month ?? ""),
      values: keys.map((k) => m.averages?.[k] ?? null),
    })),
  };
}

export type JourneyTab = "reflections" | "insights";

/** The `?tab=` value; Reflections is the default and anything unknown falls back to it (R15.1). */
export function journeyTabFromParam(value: string | null): JourneyTab {
  return value === "insights" ? "insights" : "reflections";
}

/** The URL search for a tab, keeping any other params; the default tab leaves no `tab` param. */
export function journeyTabToSearch(tab: JourneyTab, current: URLSearchParams | string = ""): string {
  const params = new URLSearchParams(typeof current === "string" ? current : current.toString());
  if (tab === "insights") params.set("tab", "insights");
  else params.delete("tab");
  const s = params.toString();
  return s ? `?${s}` : "";
}
