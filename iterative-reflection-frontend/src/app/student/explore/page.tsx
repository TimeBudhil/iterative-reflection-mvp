"use client";

import Link from "next/link";
import { useEffect, useRef, useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { ProgressBar } from "@/components/ui/progress-bar";
import { queryKeys } from "@/lib/query/keys";
import { useMe, type Me } from "@/lib/session/session";
import { Button } from "@/components/ui/button";
import { BlockView } from "@/components/experience/blocks";
import { RetryPanel } from "@/components/shared/retry-panel";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import {
  exploreView,
  justUnlocked,
  swipeDecision,
  undoState,
  unlockProgress,
  type SwipeDirection,
} from "@/lib/explore/model";
import { useExploreNext, useSwipe, useUndoSwipe } from "@/lib/explore/queries";

export default function Page() {
  const explore = useExploreNext();
  const me = useMe();
  const qc = useQueryClient();
  const swipe = useSwipe();
  const undo = useUndoSwipe();
  const [canUndo, setCanUndo] = useState(false);
  const [unlockedNotice, setUnlockedNotice] = useState(false);
  const progress = me.data ? unlockProgress(me.data) : null;
  const onSwipe = (careerId: number, direction: SwipeDirection) => {
    const before = qc.getQueryData<Me>(queryKeys.me);
    swipe.mutate(
      { careerId, direction },
      {
        onSuccess: () => {
          setCanUndo((c) => undoState(c, "swiped"));
          if (justUnlocked(before, qc.getQueryData<Me>(queryKeys.me)))
            setUnlockedNotice(true);
        },
      },
    );
  };
  const onUndo = () =>
    undo.mutate(undefined, {
      onSuccess: () => setCanUndo((c) => undoState(c, "undone")),
      onError: () => setCanUndo((c) => undoState(c, "undone")),
    });
  return (
    <div className="max-w-2xl space-y-4">
      <h1 className="text-2xl font-semibold">Explore</h1>
      {progress && (
        <div className="space-y-1.5" data-testid="unlock-progress">
          <p className="text-sm text-muted-foreground">{progress.label}</p>
          <ProgressBar
            fraction={progress.fraction}
            value={progress.current}
            max={progress.max}
            label={progress.label}
            className="w-full"
          />
        </div>
      )}
      {unlockedNotice && (
        <p
          role="status"
          data-testid="unlocked-notice"
          className="rounded-md border p-3 text-sm"
        >
          Reflection unlocked.{" "}
          <Link href="/student/feed" className="underline">
            Go to the feed
          </Link>
        </p>
      )}
      {explore.isPending ? (
        <Skeleton className="h-48 w-full" aria-label="Loading" />
      ) : explore.isError ? (
        <RetryPanel
          error={explore.error}
          onRetry={() => void explore.refetch()}
        />
      ) : (
        <ExploreBody
          data={explore.data}
          pending={swipe.isPending || undo.isPending}
          onSwipe={onSwipe}
          canUndo={canUndo}
          onUndo={onUndo}
        />
      )}
    </div>
  );
}

function ExploreBody({
  data,
  pending,
  onSwipe,
  canUndo,
  onUndo,
}: {
  data: Parameters<typeof exploreView>[0];
  pending: boolean;
  onSwipe: (careerId: number, direction: SwipeDirection) => void;
  canUndo: boolean;
  onUndo: () => void;
}) {
  const view = exploreView(data);
  const cardRef = useRef<HTMLDivElement>(null);
  const start = useRef<{ x: number; y: number } | null>(null);
  const [offset, setOffset] = useState(0);
  const reduced =
    typeof window !== "undefined" &&
    window.matchMedia?.("(prefers-reduced-motion: reduce)").matches;
  const careerId = view.kind === "card" ? view.careerId : undefined;
  const send = (direction: SwipeDirection) => {
    if (careerId === undefined || pending) return;
    onSwipe(careerId, direction);
  };
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      const t = e.target as HTMLElement | null;
      if (
        t &&
        (/^(INPUT|TEXTAREA|SELECT)$/.test(t.tagName) || t.isContentEditable)
      )
        return;
      if (e.key === "ArrowRight") send("INTERESTED");
      else if (e.key === "ArrowLeft") send("NOT_FOR_ME");
    };
    window.addEventListener("keydown", onKey);
    return () => window.removeEventListener("keydown", onKey);
  });
  if (view.kind === "exhausted") {
    return (
      <div data-testid="explore-exhausted" className="space-y-2">
        <p>You&apos;ve seen every explore card.</p>
        <Link href="/student/feed" className="underline">
          Go to the feed
        </Link>
        {canUndo && (
          <Button
            type="button"
            variant="ghost"
            disabled={pending}
            onClick={onUndo}
          >
            Undo
          </Button>
        )}
      </div>
    );
  }
  return (
    <div className="space-y-3">
      <Card
        data-testid="explore-card"
        ref={cardRef}
        className="touch-pan-y select-none motion-safe:transition-transform"
        style={{
          transform: offset && !reduced ? `translateX(${offset}px)` : undefined,
          touchAction: "pan-y",
        }}
        onPointerDown={(e) => {
          start.current = { x: e.clientX, y: e.clientY };
        }}
        onPointerMove={(e) => {
          if (!start.current) return;
          setOffset(e.clientX - start.current.x);
        }}
        onPointerUp={(e) => {
          const s = start.current;
          start.current = null;
          setOffset(0);
          if (!s) return;
          const dir = swipeDecision({
            dx: e.clientX - s.x,
            dy: e.clientY - s.y,
            width: cardRef.current?.getBoundingClientRect().width ?? 0,
          });
          if (dir) send(dir);
        }}
        onPointerCancel={() => {
          start.current = null;
          setOffset(0);
        }}
      >
        <CardHeader>
          <CardTitle className="text-xl">{view.title}</CardTitle>
          <CardDescription>{view.minutes}</CardDescription>
        </CardHeader>
        <CardContent className="space-y-3">
          <p>{view.hook}</p>
          <ul className="flex flex-wrap gap-2" aria-label="Tags">
            {view.tags.map((t) => (
              <li
                key={t.id}
                className="rounded-full border px-2.5 py-0.5 text-xs"
              >
                {t.name}
              </li>
            ))}
          </ul>
          {view.media && <BlockView block={view.media} />}
          {view.links.length > 0 && (
            <ul className="space-y-1">
              {view.links.map((l) => (
                <li key={l.url}>
                  <BlockView block={l} />
                </li>
              ))}
            </ul>
          )}
        </CardContent>
      </Card>
      <div className="flex gap-3">
        <Button
          type="button"
          variant="outline"
          disabled={pending}
          onClick={() => send("NOT_FOR_ME")}
        >
          Not for me
        </Button>
        <Button
          type="button"
          disabled={pending}
          onClick={() => send("INTERESTED")}
        >
          Interested
        </Button>
        {canUndo && (
          <Button
            type="button"
            variant="ghost"
            disabled={pending}
            onClick={onUndo}
          >
            Undo
          </Button>
        )}
      </div>
    </div>
  );
}
