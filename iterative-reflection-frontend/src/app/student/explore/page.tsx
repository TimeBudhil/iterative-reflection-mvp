"use client";

import Link from "next/link";
import { BlockView } from "@/components/experience/blocks";
import { RetryPanel } from "@/components/shared/retry-panel";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Skeleton } from "@/components/ui/skeleton";
import { exploreView } from "@/lib/explore/model";
import { useExploreNext } from "@/lib/explore/queries";

export default function Page() {
  const explore = useExploreNext();
  return (
    <div className="max-w-2xl space-y-4">
      <h1 className="text-2xl font-semibold">Explore</h1>
      {explore.isPending ? (
        <Skeleton className="h-48 w-full" aria-label="Loading" />
      ) : explore.isError ? (
        <RetryPanel error={explore.error} onRetry={() => void explore.refetch()} />
      ) : (
        <ExploreBody data={explore.data} />
      )}
    </div>
  );
}

function ExploreBody({ data }: { data: Parameters<typeof exploreView>[0] }) {
  const view = exploreView(data);
  if (view.kind === "exhausted") {
    return (
      <div data-testid="explore-exhausted" className="space-y-2">
        <p>You&apos;ve seen every explore card.</p>
        <Link href="/student/feed" className="underline">
          Go to the feed
        </Link>
      </div>
    );
  }
  return (
    <Card data-testid="explore-card">
      <CardHeader>
        <CardTitle className="text-xl">{view.title}</CardTitle>
        <CardDescription>{view.minutes}</CardDescription>
      </CardHeader>
      <CardContent className="space-y-3">
        <p>{view.hook}</p>
        <ul className="flex flex-wrap gap-2" aria-label="Tags">
          {view.tags.map((t) => (
            <li key={t.id} className="rounded-full border px-2.5 py-0.5 text-xs">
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
  );
}
