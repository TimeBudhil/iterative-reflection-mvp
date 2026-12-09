import { describe, expect, it } from "vitest";
import { ALREADY_DELETED_MESSAGE, deactivateConfirmText, isAlreadyDeleted, restoreConfirmText, replaceStudentRow, studentSearchFromParams, studentSearchToSearch, studentStatusLabel } from "./student-model";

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

describe("deactivate helpers", () => {
  it("words the confirm text", () => {
    expect(deactivateConfirmText("Ada")).toBe(
      "Ada is signed out now and permanently deleted in 30 days. You can restore them until then.",
    );
  });
  it("replaces only the matching row", () => {
    const page = { content: [{ id: 1, status: "ACTIVE" }, { id: 2, status: "ACTIVE" }], page: 0 };
    expect(replaceStudentRow(page, { id: 2, status: "PENDING_DELETION" })).toEqual({
      content: [{ id: 1, status: "ACTIVE" }, { id: 2, status: "PENDING_DELETION" }],
      page: 0,
    });
    expect(replaceStudentRow(undefined, { id: 2 })).toBeUndefined();
  });
});

describe("restore copy", () => {
  it("words the confirm dialog with the student's name", () => {
    expect(restoreConfirmText("Ada")).toBe("Ada will be able to sign in again, with everything they had.");
  });
  it("treats only a 404 as already deleted", () => {
    expect(isAlreadyDeleted({ status: 404 })).toBe(true);
    expect(isAlreadyDeleted({ status: 500 })).toBe(false);
    expect(isAlreadyDeleted(new Error("x"))).toBe(false);
    expect(ALREADY_DELETED_MESSAGE).toBe("This student has already been deleted.");
  });
});
