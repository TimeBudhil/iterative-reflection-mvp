import { describe, expect, it } from "vitest";
import { exploreView } from "./model";

const card = (blocks: object[]) => ({
  exhausted: false,
  card: { careerId: 7, title: "Nurse", hook: "You check on patients all day.", estimatedMinutes: 4, tags: [{ id: 1, name: "Care" }], blocks },
});

describe("exploreView (R14.2, R14.6)", () => {
  it("shows the title, hook, tags and '~N min'", () => {
    const v = exploreView(card([]));
    expect(v).toMatchObject({ kind: "card", title: "Nurse", hook: "You check on patients all day.", minutes: "~4 min", tags: [{ id: 1, name: "Care" }] });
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
    expect(exploreView({ card: null, exhausted: true })).toEqual({ kind: "exhausted" });
  });
});
