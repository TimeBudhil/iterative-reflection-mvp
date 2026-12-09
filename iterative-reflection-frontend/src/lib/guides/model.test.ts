import { describe, expect, it } from "vitest";
import { guidePageState } from "./model";
import { navFor } from "@/lib/session/model";

describe("guidePageState", () => {
  it("labels the page and enables Previous/Next at the ends (R18.2)", () => {
    expect(guidePageState(1, 3)).toEqual({ label: "Page 1 of 3", hasPrev: false, hasNext: true });
    expect(guidePageState(2, 3)).toEqual({ label: "Page 2 of 3", hasPrev: true, hasNext: true });
    expect(guidePageState(3, 3)).toEqual({ label: "Page 3 of 3", hasPrev: true, hasNext: false });
  });

  it("a single-page guide has neither Previous nor Next", () => {
    expect(guidePageState(1, 1)).toEqual({ label: "Page 1 of 1", hasPrev: false, hasNext: false });
  });
});

describe("student sidebar", () => {
  it("has a Guides item (R18.1)", () => {
    expect(navFor("STUDENT")).toContainEqual({ label: "Guides", href: "/student/guides" });
  });
});
