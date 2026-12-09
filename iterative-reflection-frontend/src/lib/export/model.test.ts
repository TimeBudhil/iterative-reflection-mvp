import { describe, expect, it } from "vitest";
import { exportFilename } from "./model";

describe("exportFilename", () => {
  it("names the file with the local date (R19.3, D116)", () => {
    expect(exportFilename(new Date(2026, 11, 9, 23, 59))).toBe("iterative-reflection-export-2026-12-09.json");
  });
  it("zero-pads the month and day", () => {
    expect(exportFilename(new Date(2027, 0, 5))).toBe("iterative-reflection-export-2027-01-05.json");
  });
});
