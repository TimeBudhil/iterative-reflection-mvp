import { describe, expect, it } from "vitest";
import { feedProgress, feedView, startLabel } from "./model";

describe("startLabel", () => {
  it("says Start with no progress", () => {
    expect(startLabel({ lastViewedPage: 0, lastPage: 5 })).toBe("Start");
    expect(startLabel({ lastPage: 5 })).toBe("Start");
  });
  it("says Continue (page n of m) with progress", () => {
    expect(startLabel({ lastViewedPage: 2, lastPage: 5 })).toBe("Continue (page 2 of 5)");
  });
});

describe("feedView", () => {
  const card = { id: 7, title: "Nurse", summary: "s", estimatedMinutes: 12, tags: [], lastPage: 3, lastViewedPage: 1 };
  it("is a card when a career is present", () => {
    expect(feedView({ career: card, exhausted: false })).toEqual({
      kind: "card",
      card,
      minutes: "~12 min",
      label: "Continue (page 1 of 3)",
      href: "/student/careers/7",
    });
  });
  it("is exhausted when there is no career", () => {
    expect(feedView({ career: undefined, exhausted: true })).toEqual({ kind: "exhausted" });
    expect(feedView({ career: null, exhausted: true })).toEqual({ kind: "exhausted" });
  });
});

describe("feedProgress", () => {
  it("0 reflections: intake line, no explored count", () => {
    expect(feedProgress(0)).toEqual({
      intake: { label: "0 of 3 reflections until your interests form unlocks", current: 0, max: 3, fraction: 0 },
      exploredLabel: null,
    });
  });
  it("1 reflection: singular explored count", () => {
    const p = feedProgress(1);
    expect(p.intake?.label).toBe("1 of 3 reflections until your interests form unlocks");
    expect(p.exploredLabel).toBe("1 career explored");
  });
  it("2 reflections: plural explored count", () => {
    const p = feedProgress(2);
    expect(p.intake).toMatchObject({ current: 2, max: 3, fraction: 2 / 3 });
    expect(p.exploredLabel).toBe("2 careers explored");
  });
  it("3 and 5 reflections: intake hidden", () => {
    expect(feedProgress(3)).toEqual({ intake: null, exploredLabel: "3 careers explored" });
    expect(feedProgress(5)).toEqual({ intake: null, exploredLabel: "5 careers explored" });
  });
});

import { feedView as fv, UNLOCK_THRESHOLD } from "./model";

describe("locked feed (R3.7)", () => {
  it("shows unlock progress and an Explore link, no card", () => {
    const v = fv({ career: null, locked: true, swipeCount: 4 });
    expect(v).toEqual({
      kind: "locked",
      label: "4 of 10 swipes to unlock reflection",
      current: 4,
      max: UNLOCK_THRESHOLD,
      fraction: 0.4,
      href: "/student/explore",
    });
  });
  it("clamps the count to the threshold", () => {
    expect(fv({ locked: true, swipeCount: 99 })).toMatchObject({ kind: "locked", current: 10, fraction: 1 });
  });
  it("leaves an unlocked card unchanged", () => {
    expect(fv({ career: { id: 1, title: "x" }, locked: false }).kind).toBe("card");
  });
});
