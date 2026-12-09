import { describe, expect, it } from "vitest";
import { celebrationModel, earlierVersions } from "./model";

const r = (careerId: number, verdict: string, scores: number[]) => ({
  careerId,
  careerTitle: `Career ${careerId}`,
  verdict,
  answers: scores.map((score, i) => ({ key: `k${i}`, score })),
});

describe("celebrationModel", () => {
  it("counts every reflection and picks the top 3 YES careers by average score", () => {
    const m = celebrationModel([
      r(1, "YES", [5, 5]), // 5
      r(2, "YES", [9, 7]), // 8
      r(3, "NO", [10, 10]),
      r(4, "YES", [6, 8]), // 7
      r(5, "YES", [2, 2]), // 2
      r(6, "MAYBE", [10, 9]),
    ]);
    expect(m.total).toBe(6);
    expect(m.counts).toEqual({ YES: 4, MAYBE: 1, NO: 1 });
    expect(m.topYes.map((c) => c.careerId)).toEqual([2, 4, 1]);
  });

  it("breaks ties by career id, lowest first", () => {
    const m = celebrationModel([r(9, "YES", [6]), r(3, "YES", [6]), r(5, "YES", [6]), r(1, "YES", [6])]);
    expect(m.topYes.map((c) => c.careerId)).toEqual([1, 3, 5]);
  });

  it("shows the Compare link only with 2 or more YES, pointing at the top careers", () => {
    expect(celebrationModel([r(1, "YES", [5]), r(2, "NO", [5])]).compareHref).toBeNull();
    expect(celebrationModel([]).compareHref).toBeNull();
    expect(celebrationModel([r(1, "YES", [5]), r(2, "YES", [7])]).compareHref).toBe("/student/compare?ids=2,1");
    expect(celebrationModel([r(1, "YES", [5]), r(2, "YES", [7]), r(3, "YES", [6]), r(4, "YES", [1])]).compareHref).toBe(
      "/student/compare?ids=2,3,1",
    );
  });
});

describe("earlierVersions", () => {
  const v = (versionNumber: number) => ({ versionNumber, verdict: "YES", createdAt: "2026-01-01T00:00:00Z", answers: [] });

  it("drops the current version and lists the rest newest first", () => {
    expect(earlierVersions([v(1), v(3), v(2)]).map((x) => x.versionNumber)).toEqual([2, 1]);
  });

  it("is empty with a single version, which hides the button", () => {
    expect(earlierVersions([v(1)])).toEqual([]);
    expect(earlierVersions([])).toEqual([]);
  });
});
