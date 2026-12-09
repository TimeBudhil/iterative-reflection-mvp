import { describe, expect, it } from "vitest";
import { groupInterestsByCategory, journeyTabFromParam, journeyTabToSearch, monthLabel, trendTable } from "./model";

describe("groupInterestsByCategory", () => {
  it("groups chips by category, categories and chips in rank order", () => {
    const groups = groupInterestsByCategory([
      { tagId: 5, name: "Technology", category: "Cluster" },
      { tagId: 9, name: "Outdoors", category: "Environment" },
      { tagId: 2, name: "Health", category: "Cluster" },
    ]);
    expect(groups).toEqual([
      { category: "Cluster", tags: [{ tagId: 5, name: "Technology" }, { tagId: 2, name: "Health" }] },
      { category: "Environment", tags: [{ tagId: 9, name: "Outdoors" }] },
    ]);
  });

  it("returns no groups for no interests", () => {
    expect(groupInterestsByCategory([])).toEqual([]);
  });
});

describe("monthLabel", () => {
  it("names the month without any timezone shift", () => {
    expect(monthLabel("2030-01")).toBe("Jan 2030");
    expect(monthLabel("2029-12")).toBe("Dec 2029");
  });
});

describe("trendTable", () => {
  it("makes one column per dimension and one row per month, with a gap where a month lacks a dimension", () => {
    const table = trendTable([
      { month: "2030-01", averages: { interest: 6, values: 4.5 } },
      { month: "2030-02", averages: { interest: 10 } },
    ]);
    expect(table.keys).toEqual(["interest", "values"]);
    expect(table.rows).toEqual([
      { month: "2030-01", label: "Jan 2030", values: [6, 4.5] },
      { month: "2030-02", label: "Feb 2030", values: [10, null] },
    ]);
  });
});

describe("journeyTabFromParam", () => {
  it("opens Insights only for ?tab=insights and falls back to Reflections", () => {
    expect(journeyTabFromParam("insights")).toBe("insights");
    expect(journeyTabFromParam(null)).toBe("reflections");
    expect(journeyTabFromParam("reflections")).toBe("reflections");
    expect(journeyTabFromParam("nonsense")).toBe("reflections");
  });
});

describe("journeyTabToSearch", () => {
  it("writes ?tab=insights, leaves no param for the default tab and keeps other params", () => {
    expect(journeyTabToSearch("insights")).toBe("?tab=insights");
    expect(journeyTabToSearch("reflections", "tab=insights")).toBe("");
    expect(journeyTabToSearch("insights", "x=1")).toBe("?x=1&tab=insights");
  });
});
