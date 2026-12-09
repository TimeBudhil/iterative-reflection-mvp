"use client";

import { use, useState } from "react";
import Link from "next/link";
import { notFound } from "next/navigation";
import { BlockView } from "@/components/experience/blocks";
import { QueryView } from "@/components/feedback/query-view";
import { buttonVariants } from "@/components/ui/button";
import { ProgressBar } from "@/components/ui/progress-bar";
import { guidePageState } from "@/lib/guides/model";
import { useGuide, type Guide } from "@/lib/guides/queries";

function GuideViewer({ guide }: { guide: Guide }) {
  const pages = guide.pages ?? [];
  const [page, setPage] = useState(1);
  const state = guidePageState(page, pages.length);
  const current = pages.find((p) => p.number === page);
  return (
    <article className="max-w-3xl space-y-6">
      <header className="space-y-1">
        <Link href="/student/guides" className="text-sm underline">
          All guides
        </Link>
        <h1 className="text-2xl font-semibold">{guide.title}</h1>
        <div className="flex items-center gap-3">
          <ProgressBar fraction={page / Math.max(pages.length, 1)} value={page} max={pages.length} label={state.label} className="flex-1" />
          <p className="text-sm text-muted-foreground" data-testid="page-indicator">
            {state.label}
          </p>
        </div>
      </header>
      <section aria-label={current?.title ?? `Page ${page}`} className="space-y-4">
        {current?.title ? <h2 className="text-xl font-medium">{current.title}</h2> : null}
        {current?.blocks?.map((b, i) => <BlockView key={`${page}-${i}`} block={b} />)}
      </section>
      <nav aria-label="Pages" className="flex gap-2">
        <button type="button" className={buttonVariants({ variant: "outline" })} disabled={!state.hasPrev} onClick={() => setPage(page - 1)}>
          Previous
        </button>
        <button type="button" className={buttonVariants({ variant: "outline" })} disabled={!state.hasNext} onClick={() => setPage(page + 1)}>
          Next
        </button>
      </nav>
    </article>
  );
}

export default function Page({ params }: { params: Promise<{ slug: string }> }) {
  const { slug } = use(params);
  const guide = useGuide(slug);
  if ((guide.error as { status?: number } | null)?.status === 404) notFound();
  return <QueryView query={guide}>{(g) => <GuideViewer guide={g} />}</QueryView>;
}
