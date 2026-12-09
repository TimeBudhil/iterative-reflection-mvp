import { describe, expect, it } from "vitest";
import { studentSearchFromParams, studentSearchToSearch, studentStatusLabel } from "./student-model";

const NOW = new Date("2030-01-01T12:00:00Z");

describe("studentStatusLabel", () => {
  it("says Active for an active student", () => {
    expect(studentStatusLabel("ACTIVE", undefined, NOW)).toBe("Active");
  });
  it("counts the days left until purgeAt, rounding a partial day up", () => {
    expect(studentStatusLabel("PENDING_DELETION", "2030-01-31T12:00:00Z", NOW)).toBe("Pending deletion: 30 days left");
    expect(studentStatusLabel("PENDING_DELETION", "2030-01-02T00:00:00Z", NOW)).toBe("Pending deletion: 1 day left");
  });
  it("never goes below 0 days", () => {
    expect(studentStatusLabel("PENDING_DELETION", "2029-12-01T00:00:00Z", NOW)).toBe("Pending deletion: 0 days left");
  });
  it("falls back to plain text without a purgeAt", () => {
    expect(studentStatusLabel("PENDING_DELETION", undefined, NOW)).toBe("Pending deletion");
  });
});

describe("student search in the URL", () => {
  it("reads q, empty when absent", () => {
    expect(studentSearchFromParams(new URLSearchParams("q=ann"))).toBe("ann");
    expect(studentSearchFromParams(new URLSearchParams(""))).toBe("");
  });
  it("writes q, dropping it when blank and keeping other params", () => {
    expect(studentSearchToSearch("ann lee")).toBe("?q=ann+lee");
    expect(studentSearchToSearch("  ")).toBe("");
    expect(studentSearchToSearch("x", "z=1&q=old")).toBe("?z=1&q=x");
  });
});
