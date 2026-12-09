import type { Block } from "@/lib/experience/model";

export type ExploreCard = {
  careerId?: number;
  title?: string;
  hook?: string;
  estimatedMinutes?: number;
  tags?: { id?: number; category?: string; name?: string }[];
  blocks?: Block[];
};
export type ExploreNext = { card?: ExploreCard | null; exhausted?: boolean };

export type ExploreView =
  | { kind: "exhausted" }
  | {
      kind: "card";
      careerId?: number;
      title: string;
      hook: string;
      minutes: string;
      tags: NonNullable<ExploreCard["tags"]>;
      media: Block | null;
      links: Block[];
    };

const MAX_LINKS = 2;

/** What the Explore page shows (R14.2, R14.6): one video or image at most, up to 2 links, never a career list. */
export function exploreView(res: ExploreNext): ExploreView {
  const card = res.card;
  if (!card) return { kind: "exhausted" };
  const blocks = card.blocks ?? [];
  return {
    kind: "card",
    careerId: card.careerId,
    title: card.title ?? "",
    hook: card.hook ?? "",
    minutes: `~${card.estimatedMinutes ?? 0} min`,
    tags: card.tags ?? [],
    media:
      blocks.find((b) => b.type === "VIDEO_EMBED" || b.type === "IMAGE_URL") ??
      null,
    links: blocks.filter((b) => b.type === "EXTERNAL_LINK").slice(0, MAX_LINKS),
  };
}

export type SwipeDirection = "INTERESTED" | "NOT_FOR_ME";
/** Fraction of the card's width a horizontal drag must pass to swipe (D118). */
export const SWIPE_THRESHOLD = 0.25;

/** The swipe a finished drag makes, or null: below the threshold or mostly vertical (R14.3, N4.3, D118). */
export function swipeDecision({
  dx,
  dy,
  width,
}: {
  dx: number;
  dy: number;
  width: number;
}): SwipeDirection | null {
  if (Math.abs(dy) > Math.abs(dx)) return null;
  if (dx > width * SWIPE_THRESHOLD) return "INTERESTED";
  if (dx < -width * SWIPE_THRESHOLD) return "NOT_FOR_ME";
  return null;
}

/** Explore swipes that unlock reflection (R14.5). Mirrors the backend's fixed threshold. */
export const UNLOCK_THRESHOLD = 10;

export type UnlockState = { swipeCount?: number; exploreUnlocked?: boolean };

/** "n of 10 swipes to unlock reflection" for a locked student, null once unlocked (R14.5, D112). */
export function unlockProgress(me: UnlockState) {
  if (me.exploreUnlocked) return null;
  const current = Math.min(Math.max(me.swipeCount ?? 0, 0), UNLOCK_THRESHOLD);
  return {
    label: `${current} of ${UNLOCK_THRESHOLD} swipes to unlock reflection`,
    current,
    max: UNLOCK_THRESHOLD,
    fraction: current / UNLOCK_THRESHOLD,
  };
}

/** True only for the swipe that flips locked to unlocked: the one-time notice (R14.5). */
export function justUnlocked(
  before: UnlockState | undefined,
  after: UnlockState | undefined,
): boolean {
  return before?.exploreUnlocked === false && after?.exploreUnlocked === true;
}

/** Whether Undo shows: after a swipe, hidden after an undo until the next swipe (R14.4). */
export function undoState(
  _current: boolean,
  event: "load" | "swiped" | "undone",
): boolean {
  return event === "swiped";
}
