/** Pure comparison logic: the 2-3 selection rule (R16.1, D52), the compare URL and highest-score marking (R16.2). */

export const MIN_COMPARE = 2;
export const MAX_COMPARE = 3;

export const canCompare = (selected: readonly number[]) => selected.length >= MIN_COMPARE && selected.length <= MAX_COMPARE;

/** An unticked box can be ticked only while fewer than 3 are ticked; a ticked box can always be unticked. */
export const canTick = (selected: readonly number[], id: number) => selected.includes(id) || selected.length < MAX_COMPARE;

export function toggleSelection(selected: readonly number[], id: number): number[] {
  if (selected.includes(id)) return selected.filter((s) => s !== id);
  return canTick(selected, id) ? [...selected, id] : [...selected];
}

export const compareHref = (ids: readonly number[]) => `/student/compare?ids=${ids.join(",")}`;

/** The ids in the `ids` param, in order; null when absent, empty or not all numeric (the backend answers 400 anyway). */
export function idsFromParam(value: string | null): number[] | null {
  if (!value) return null;
  const parts = value.split(",");
  const ids = parts.map((p) => (/^\d+$/.test(p.trim()) ? Number(p.trim()) : NaN));
  return ids.some(Number.isNaN) ? null : ids;
}

export type ComparedAnswerLike = { key?: string; score?: number };
export type ComparedCareerLike = { careerId?: number; answers?: ComparedAnswerLike[] };

const scoreOf = (c: ComparedCareerLike, key: string) => c.answers?.find((a) => a.key === key)?.score;

/** The careers holding the highest score for a dimension; every career in a tie is included. */
export function highestScoreCareerIds(careers: readonly ComparedCareerLike[], key: string): Set<number> {
  const scores = careers.map((c) => scoreOf(c, key));
  const best = Math.max(...scores.filter((s): s is number => typeof s === "number"));
  if (!Number.isFinite(best)) return new Set();
  return new Set(careers.filter((_, i) => scores[i] === best).map((c) => c.careerId ?? 0));
}

/** Dimension keys in the order the first career lists them. */
export function dimensionKeys(careers: readonly ComparedCareerLike[]): string[] {
  const keys: string[] = [];
  for (const c of careers) for (const a of c.answers ?? []) if (a.key && !keys.includes(a.key)) keys.push(a.key);
  return keys;
}

export const scoreFor = scoreOf;
