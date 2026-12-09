/** Pure helpers for the admin student list (R21.1). */

const DAY_MS = 24 * 60 * 60 * 1000;

/** "Active", or "Pending deletion: n days left" counted from `purgeAt` (a partial day counts as a day). */
export function studentStatusLabel(status: string | undefined, purgeAt: string | undefined, now: Date): string {
  if (status !== "PENDING_DELETION") return "Active";
  if (!purgeAt) return "Pending deletion";
  const days = Math.max(0, Math.ceil((new Date(purgeAt).getTime() - now.getTime()) / DAY_MS));
  return `Pending deletion: ${days} ${days === 1 ? "day" : "days"} left`;
}

export const STUDENT_SEARCH_DEBOUNCE_MS = 300;

export function studentSearchFromParams(params: URLSearchParams): string {
  return params.get("q") ?? "";
}

/** The `?q=` search string for the box's text, keeping other params; "" when the text is blank. */
export function studentSearchToSearch(text: string, current = ""): string {
  const params = new URLSearchParams(current);
  const q = text.trim();
  if (q) params.set("q", q);
  else params.delete("q");
  const s = params.toString();
  return s ? `?${s}` : "";
}
