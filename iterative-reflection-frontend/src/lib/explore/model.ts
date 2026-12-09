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
    media: blocks.find((b) => b.type === "VIDEO_EMBED" || b.type === "IMAGE_URL") ?? null,
    links: blocks.filter((b) => b.type === "EXTERNAL_LINK").slice(0, MAX_LINKS),
  };
}
