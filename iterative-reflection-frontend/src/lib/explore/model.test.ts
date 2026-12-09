import { describe, expect, it } from "vitest";
import {
  exploreView,
  justUnlocked,
  swipeDecision,
  undoState,
  unlockProgress,
} from "./model";

const card = (blocks: object[]) => ({
  exhausted: false,
  card: {
    careerId: 7,
    title: "Nurse",
    hook: "You check on patients all day.",
    estimatedMinutes: 4,
    tags: [{ id: 1, name: "Care" }],
    blocks,
  },
});

describe("exploreView (R14.2, R14.6)", () => {
  it("shows the title, hook, tags and '~N min'", () => {
    const v = exploreView(card([]));
    expect(v).toMatchObject({
      kind: "card",
      title: "Nurse",
      hook: "You check on patients all day.",
      minutes: "~4 min",
      tags: [{ id: 1, name: "Care" }],
    });
  });
  it("keeps at most one media block (the first video or image) and at most 2 links", () => {
    const v = exploreView(
      card([
        { type: "TEXT", text: "ignored" },
        { type: "VIDEO_EMBED", url: "https://v/1" },
        { type: "IMAGE_URL", url: "https://i/2" },
        { type: "EXTERNAL_LINK", url: "https://a" },
        { type: "EXTERNAL_LINK", url: "https://b" },
        { type: "EXTERNAL_LINK", url: "https://c" },
      ]),
    );
    if (v.kind !== "card") throw new Error("expected card");
    expect(v.media).toEqual({ type: "VIDEO_EMBED", url: "https://v/1" });
    expect(v.links.map((l) => l.url)).toEqual(["https://a", "https://b"]);
  });
  it("has no media when the card has none", () => {
    const v = exploreView(card([{ type: "EXTERNAL_LINK", url: "https://a" }]));
    if (v.kind !== "card") throw new Error("expected card");
    expect(v.media).toBeNull();
  });
  it("is exhausted when there is no card", () => {
    expect(exploreView({ card: null, exhausted: true })).toEqual({
      kind: "exhausted",
    });
  });
});

describe("swipeDecision (R14.3, N4.3, D118)", () => {
  const w = 400;
  it("swipes INTERESTED past +25% of the card width", () => {
    expect(swipeDecision({ dx: 101, dy: 0, width: w })).toBe("INTERESTED");
  });
  it("swipes NOT_FOR_ME past -25% of the card width", () => {
    expect(swipeDecision({ dx: -101, dy: 10, width: w })).toBe("NOT_FOR_ME");
  });
  it("does nothing at or below the threshold", () => {
    expect(swipeDecision({ dx: 100, dy: 0, width: w })).toBeNull();
    expect(swipeDecision({ dx: -99, dy: 0, width: w })).toBeNull();
  });
  it("does nothing on a mostly vertical move", () => {
    expect(swipeDecision({ dx: 150, dy: 300, width: w })).toBeNull();
  });
});

describe("unlockProgress (R14.5, D112)", () => {
  it("shows 'n of 10 swipes to unlock reflection' while locked", () => {
    expect(unlockProgress({ swipeCount: 3, exploreUnlocked: false })).toEqual({
      label: "3 of 10 swipes to unlock reflection",
      current: 3,
      max: 10,
      fraction: 0.3,
    });
  });
  it("counts 0 when swipeCount is missing and caps at 10", () => {
    expect(unlockProgress({ exploreUnlocked: false })?.current).toBe(0);
    expect(
      unlockProgress({ swipeCount: 14, exploreUnlocked: false })?.current,
    ).toBe(10);
  });
  it("is hidden once unlocked", () => {
    expect(
      unlockProgress({ swipeCount: 10, exploreUnlocked: true }),
    ).toBeNull();
  });
});

describe("justUnlocked (R14.5)", () => {
  it("is true only on the swipe that flips locked to unlocked", () => {
    expect(
      justUnlocked({ exploreUnlocked: false }, { exploreUnlocked: true }),
    ).toBe(true);
    expect(
      justUnlocked({ exploreUnlocked: true }, { exploreUnlocked: true }),
    ).toBe(false);
    expect(
      justUnlocked({ exploreUnlocked: false }, { exploreUnlocked: false }),
    ).toBe(false);
    expect(justUnlocked(undefined, { exploreUnlocked: true })).toBe(false);
  });
});

describe("undoState (R14.4)", () => {
  it("shows after a swipe and hides after an undo until the next swipe", () => {
    let s = undoState(false, "load");
    expect(s).toBe(false);
    s = undoState(s, "swiped");
    expect(s).toBe(true);
    s = undoState(s, "undone");
    expect(s).toBe(false);
    expect(undoState(s, "swiped")).toBe(true);
  });
});
