import { describe, expect, it } from "vitest";
import { CONTACT_EMAIL, FOOTER_LINKS, PRIVACY_VERSION } from "@/lib/site/config";

describe("site config", () => {
  it("footer links to Terms, Privacy and Contact (R22.4)", () => {
    expect(FOOTER_LINKS).toEqual([
      { label: "Terms", href: "/terms" },
      { label: "Privacy", href: "/privacy" },
      { label: "Contact", href: "/contact" },
    ]);
  });

  it("has a privacy version and a contact email by default", () => {
    expect(PRIVACY_VERSION).toMatch(/\S/);
    expect(CONTACT_EMAIL).toMatch(/^[^@\s]+@[^@\s]+$/);
  });
});
