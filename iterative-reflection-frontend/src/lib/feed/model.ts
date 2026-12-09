export type FeedCard = {
  id?: number;
  title?: string;
  summary?: string;
  estimatedMinutes?: number;
  tags?: { id?: number; category?: string; name?: string }[];
  lastPage?: number;
  lastViewedPage?: number;
};

/** "Start" with no progress, otherwise "Continue (page n of m)" (R3.2). The feed card already carries `lastViewedPage`. */
export function startLabel(card: { lastViewedPage?: number; lastPage?: number }): string {
  const n = card.lastViewedPage ?? 0;
  return n > 0 ? `Continue (page ${n} of ${card.lastPage ?? n})` : "Start";
}

/** Explore swipes that unlock reflection. Mirrors the backend's fixed threshold. */
export const UNLOCK_THRESHOLD = 10;

export type FeedView =
  | { kind: "exhausted" }
  | { kind: "locked"; label: string; current: number; max: number; fraction: number; href: string }
  | { kind: "card"; card: FeedCard; minutes: string; label: string; href: string };

export function feedView(res: { career?: FeedCard | null; exhausted?: boolean; locked?: boolean; swipeCount?: number }): FeedView {
  if (res.locked) {
    const current = Math.min(Math.max(res.swipeCount ?? 0, 0), UNLOCK_THRESHOLD);
    return {
      kind: "locked",
      label: `${current} of ${UNLOCK_THRESHOLD} swipes to unlock reflection`,
      current,
      max: UNLOCK_THRESHOLD,
      fraction: current / UNLOCK_THRESHOLD,
      href: "/student/explore",
    };
  }
  const card = res.career;
  if (!card) return { kind: "exhausted" };
  return {
    kind: "card",
    card,
    minutes: `~${card.estimatedMinutes ?? 0} min`,
    label: startLabel(card),
    href: `/student/careers/${card.id}`,
  };
}

/** Reflections needed before the interests form unlocks. Mirrors the backend rule. */
export const INTAKE_UNLOCK_THRESHOLD = 3;

export type FeedProgress = {
  intake: { label: string; current: number; max: number; fraction: number } | null;
  exploredLabel: string | null;
};

/** Feed progress lines from the reflection count. Each is null (hidden) when it doesn't apply. */
export function feedProgress(reflectionCount: number): FeedProgress {
  const n = Math.max(0, reflectionCount);
  return {
    intake:
      n < INTAKE_UNLOCK_THRESHOLD
        ? {
            label: `${n} of ${INTAKE_UNLOCK_THRESHOLD} reflections until your interests form unlocks`,
            current: n,
            max: INTAKE_UNLOCK_THRESHOLD,
            fraction: n / INTAKE_UNLOCK_THRESHOLD,
          }
        : null,
    exploredLabel: n >= 1 ? `${n} ${n === 1 ? "career" : "careers"} explored` : null,
  };
}
