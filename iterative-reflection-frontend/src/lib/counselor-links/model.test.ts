import { describe, expect, it } from "vitest";
import { consentHeading, CONSENT_ITEMS, formatLinkedDate, outcomeLabel, linkErrorMessage, normalizeCode, revokeDescription, signupConsent } from "./model";

describe("counselor link model", () => {
  it("normalizes a pasted code", () => {
    expect(normalizeCode("  abcd 2345 ")).toBe("ABCD2345");
  });
  it("maps link statuses to the spec messages", () => {
    expect(linkErrorMessage(404)).toBe("Code not found.");
    expect(linkErrorMessage(409)).toBe("You're already linked to this counselor.");
    expect(linkErrorMessage(429)).toBe("Too many attempts. Try again in 15 minutes.");
    expect(linkErrorMessage(500)).toBe("Could not link. Please try again.");
  });
  it("words the revoke confirmation", () => {
    expect(revokeDescription("Ms. Rivera")).toBe("Ms. Rivera will no longer see your reflections.");
  });
  it("formats the linked date", () => {
    expect(formatLinkedDate("2026-11-18T12:00:00Z")).toMatch(/Nov 18, 2026/);
  });
  it("words the consent heading with the counselor's name", () => {
    expect(consentHeading("Ms. Rivera")).toBe("Ms. Rivera will see:");
    expect(consentHeading()).toBe("Your counselor will see:");
    expect(CONSENT_ITEMS).toHaveLength(4);
  });
  it("labels audit outcomes", () => {
    expect(outcomeLabel("ALLOWED")).toBe("Allowed");
    expect(outcomeLabel("DENIED")).toBe("Denied");
  });

  describe("signup consent text", () => {
    it("shows nothing without a code", () => {
      expect(signupConsent("", { status: "idle" })).toEqual({ kind: "none" });
      expect(signupConsent("   ", { status: "success", displayName: "Ms. Rivera" })).toEqual({ kind: "none" });
    });
    it("names the counselor once the preview returns", () => {
      expect(signupConsent("ABCD2345", { status: "success", displayName: "Ms. Rivera" })).toEqual({
        kind: "ready",
        heading: "Ms. Rivera will see:",
        items: CONSENT_ITEMS,
      });
    });
    it("waits while the preview loads", () => {
      expect(signupConsent("ABCD2345", { status: "pending" })).toEqual({ kind: "loading" });
    });
    it("uses the R8.5 copy on 404 and 429", () => {
      expect(signupConsent("ZZZZ", { status: "error", httpStatus: 404 })).toEqual({ kind: "error", message: "Code not found." });
      expect(signupConsent("ZZZZ", { status: "error", httpStatus: 429 })).toEqual({
        kind: "error",
        message: "Too many attempts. Try again in 15 minutes.",
      });
    });
  });
});
