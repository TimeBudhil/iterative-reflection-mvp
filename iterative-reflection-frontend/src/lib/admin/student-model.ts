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

/** The confirm dialog's body for deactivating a student (R21.2). */
export function deactivateConfirmText(name: string): string {
  return `${name} is signed out now and permanently deleted in 30 days. You can restore them until then.`;
}

/** The confirm dialog's body for restoring a pending student (R21.3). */
export function restoreConfirmText(name: string): string {
  return `${name} will be able to sign in again, with everything they had.`;
}

export const ALREADY_DELETED_MESSAGE = "This student has already been deleted.";

/** A restore that answers 404 means the purge got there first (R21.3). */
export function isAlreadyDeleted(error: unknown): boolean {
  return typeof error === "object" && error !== null && (error as { status?: unknown }).status === 404;
}

type Listing = { id?: number };
type PageOf<T> = { content: T[] };

/** The page with the row of the same id swapped for `updated`; any other page shape is returned as is. */
export function replaceStudentRow<T extends Listing, P extends PageOf<T>>(page: P | undefined, updated: T): P | undefined {
  if (!page?.content) return page;
  return { ...page, content: page.content.map((r) => (r.id === updated.id ? updated : r)) };
}
