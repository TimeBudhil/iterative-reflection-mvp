/** Pure model for the exhausted-feed celebration (R17.1) and the earlier-versions drawer (R17.2). */
import { compareHref } from "@/lib/compare/model";
import { journeyModel, type JourneyReflection } from "@/lib/journey/model";

export const TOP_YES_COUNT = 3;
export const MIN_YES_TO_COMPARE = 2;

const average = (r: JourneyReflection) => {
  const scores = (r.answers ?? []).map((a) => a.score).filter((s): s is number => typeof s === "number");
  return scores.length ? scores.reduce((a, b) => a + b, 0) / scores.length : 0;
};

/** Totals, verdict bar data and the top 3 YES careers by average score (ties: lowest career id first). */
export function celebrationModel<T extends JourneyReflection>(reflections: readonly T[]) {
  const journey = journeyModel(reflections);
  const topYes = reflections
    .filter((r) => r.verdict === "YES")
    .map((r) => ({ r, avg: average(r) }))
    .sort((a, b) => b.avg - a.avg || (a.r.careerId ?? 0) - (b.r.careerId ?? 0))
    .slice(0, TOP_YES_COUNT)
    .map((x) => x.r);
  const yesCount = journey.counts.YES;
  return {
    total: journey.total,
    counts: journey.counts,
    distribution: journey.distribution,
    topYes,
    /** Hidden (null) with fewer than 2 YES careers. */
    compareHref:
      yesCount >= MIN_YES_TO_COMPARE ? compareHref(topYes.map((r) => r.careerId ?? 0)) : null,
  };
}

/** The versions endpoint lists every version, current included. The drawer shows the older ones, newest first. */
export function earlierVersions<T extends { versionNumber?: number }>(versions: readonly T[]): T[] {
  const sorted = [...versions].sort((a, b) => (b.versionNumber ?? 0) - (a.versionNumber ?? 0));
  return sorted.slice(1);
}
