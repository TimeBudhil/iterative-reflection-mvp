"use client";

import { useState } from "react";
import { Button } from "@/components/ui/button";
import { Dialog, DialogClose, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Skeleton } from "@/components/ui/skeleton";
import { VerdictBadge } from "@/components/shared/verdict-badge";
import { RetryPanel } from "@/components/shared/retry-panel";
import { earlierVersions } from "@/lib/celebration/model";
import { useReflectionVersions } from "@/lib/celebration/queries";
import { dimensionLabel } from "@/lib/journey/model";

/** "See earlier versions" drawer for review mode (R17.2): read-only, newest first. Hidden with a single version. */
export function EarlierVersions({ careerId }: { careerId: number }) {
  const [open, setOpen] = useState(false);
  const versions = useReflectionVersions(careerId, true);
  if (versions.isPending) return <Skeleton className="h-9 w-40" aria-label="Loading" />;
  if (versions.isError) return <RetryPanel error={versions.error} onRetry={() => void versions.refetch()} />;
  const earlier = earlierVersions(versions.data);
  if (earlier.length === 0) return null;
  return (
    <>
      <Button type="button" variant="outline" onClick={() => setOpen(true)}>
        See earlier versions
      </Button>
      <Dialog open={open} onOpenChange={setOpen}>
        <DialogContent className="top-0 right-0 left-auto h-full max-h-screen translate-x-0 translate-y-0 overflow-y-auto rounded-none sm:max-w-md" data-testid="earlier-versions">
          <DialogHeader>
            <DialogTitle>Earlier versions</DialogTitle>
            <DialogDescription>Your past answers for this career, newest first. They can&apos;t be changed.</DialogDescription>
          </DialogHeader>
          <ol className="space-y-3">
            {earlier.map((v) => (
              <li key={v.versionNumber} className="space-y-1 rounded-lg border p-3" data-testid="earlier-version">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-medium">Version {v.versionNumber}</span>
                  <VerdictBadge verdict={v.verdict} className="rounded-full" />
                  <time dateTime={v.createdAt} className="text-sm text-muted-foreground">
                    {v.createdAt ? new Date(v.createdAt).toLocaleDateString() : ""}
                  </time>
                </div>
                <ul className="text-sm text-muted-foreground">
                  {v.answers?.map((a) => (
                    <li key={a.key}>
                      {dimensionLabel(a.key ?? "")}: {a.score}
                    </li>
                  ))}
                </ul>
              </li>
            ))}
          </ol>
          <DialogClose asChild>
            <Button type="button" variant="outline">
              Close
            </Button>
          </DialogClose>
        </DialogContent>
      </Dialog>
    </>
  );
}
