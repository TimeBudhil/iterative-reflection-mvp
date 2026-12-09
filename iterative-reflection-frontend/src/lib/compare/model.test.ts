import { describe, expect, it } from "vitest";
import { canCompare, canTick, compareHref, highestScoreCareerIds, idsFromParam, toggleSelection } from "./model";

describe("selection rule (2 to 3, no 4th tick)", () => {
  it("enables Compare only with 2 or 3 selected", () => {
    expect(canCompare([])).toBe(false);
    expect(canCompare([1])).toBe(false);
    expect(canCompare([1, 2])).toBe(true);
    expect(canCompare([1, 2, 3])).toBe(true);
  });

  it("lets an unticked box be ticked only below 3, and a ticked box always be unticked", () => {
    expect(canTick([1, 2], 3)).toBe(true);
    expect(canTick([1, 2, 3], 4)).toBe(false);
    expect(canTick([1, 2, 3], 2)).toBe(true);
  });

  it("toggles in tick order and never adds a 4th", () => {
    let sel: number[] = [];
    sel = toggleSelection(sel, 5);
    sel = toggleSelection(sel, 7);
    sel = toggleSelection(sel, 9);
    expect(sel).toEqual([5, 7, 9]);
    expect(toggleSelection(sel, 11)).toEqual([5, 7, 9]);
    expect(toggleSelection(sel, 7)).toEqual([5, 9]);
  });
});

describe("compare URL", () => {
  it("builds /student/compare?ids=a,b[,c]", () => {
    expect(compareHref([4, 2, 9])).toBe("/student/compare?ids=4,2,9");
  });

  it("reads ids back in order and drops anything non-numeric", () => {
    expect(idsFromParam("4,2,9")).toEqual([4, 2, 9]);
    expect(idsFromParam("4,x,2")).toBeNull();
    expect(idsFromParam(null)).toBeNull();
    expect(idsFromParam("")).toBeNull();
  });
});

describe("highestScoreCareerIds", () => {
  const careers = [
    { careerId: 1, answers: [{ key: "interest", score: 8 }, { key: "values", score: 3 }] },
    { careerId: 2, answers: [{ key: "interest", score: 8 }, { key: "values", score: 6 }] },
    { careerId: 3, answers: [{ key: "interest", score: 2 }, { key: "values", score: 6 }] },
  ];

  it("marks the careers holding the highest score", () => {
    expect(highestScoreCareerIds(careers, "values")).toEqual(new Set([2, 3]));
  });

  it("marks every career in a tie for highest", () => {
    expect(highestScoreCareerIds(careers, "interest")).toEqual(new Set([1, 2]));
  });

  it("marks nobody for an unknown dimension", () => {
    expect(highestScoreCareerIds(careers, "nope")).toEqual(new Set());
  });
});
