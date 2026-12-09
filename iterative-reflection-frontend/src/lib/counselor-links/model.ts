import { TOO_MANY_ATTEMPTS } from "@/lib/api/error-copy";

/** Pure rules for the My counselors card (R8.4 to R8.6). */

/** Join codes are case-insensitive; strip whitespace a user may paste in. */
export function normalizeCode(raw: string): string {
  return raw.replace(/\s+/g, "").toUpperCase();
}

/** Maps by status: the backend's own messages differ from the spec wording. */
export function linkErrorMessage(status: number): string {
  switch (status) {
    case 404:
      return "Code not found.";
    case 409:
      return "You're already linked to this counselor.";
    case 429:
      return TOO_MANY_ATTEMPTS;
    default:
      return "Could not link. Please try again.";
  }
}

export function revokeDescription(name: string): string {
  return `${name} will no longer see your reflections.`;
}

export function formatLinkedDate(iso: string): string {
  return new Date(iso).toLocaleDateString("en-US", { year: "numeric", month: "short", day: "numeric", timeZone: "UTC" });
}

/** What a linked counselor will see (R19.2); shown before anything links. */
export const CONSENT_ITEMS = [
  "Your reflections, with scores and open answers",
  "Careers you abandoned",
  "Your top interests",
  "Your intake answers",
] as const;

export function consentHeading(name?: string): string {
  return `${name ?? "Your counselor"} will see:`;
}

export function outcomeLabel(outcome: string | undefined): "Allowed" | "Denied" {
  return outcome === "ALLOWED" ? "Allowed" : "Denied";
}

export const NO_ACCESS_YET = "No counselor has viewed your data yet.";

/** Where a consent preview stands, as the signup form sees it. */
export type PreviewState =
  | { status: "idle" }
  | { status: "pending" }
  | { status: "success"; displayName: string }
  | { status: "error"; httpStatus: number };

export type SignupConsent =
  | { kind: "none" }
  | { kind: "loading" }
  | { kind: "ready"; heading: string; items: readonly string[] }
  | { kind: "error"; message: string };

/** The consent text under the signup code field (R19.2): nothing without a code, else the name or the R8.5 copy. */
export function signupConsent(code: string, preview: PreviewState): SignupConsent {
  if (!normalizeCode(code)) return { kind: "none" };
  switch (preview.status) {
    case "success":
      return { kind: "ready", heading: consentHeading(preview.displayName), items: CONSENT_ITEMS };
    case "error":
      return { kind: "error", message: linkErrorMessage(preview.httpStatus) };
    default:
      return { kind: "loading" };
  }
}
