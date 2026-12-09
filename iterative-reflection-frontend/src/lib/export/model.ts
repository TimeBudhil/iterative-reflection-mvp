/** Pure rules for "Download my data" (R19.3, D116). */

const pad = (n: number) => String(n).padStart(2, "0");

/** `iterative-reflection-export-<date>.json`, with the date in the user's own time zone. */
export function exportFilename(date: Date): string {
  return `iterative-reflection-export-${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}.json`;
}
