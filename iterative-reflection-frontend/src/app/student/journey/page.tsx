"use client";

import { Suspense, useMemo, useState } from "react";
import Link from "next/link";
import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { InsightsTab } from "@/components/journey/insights-tab";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { journeyTabFromParam, journeyTabToSearch, type JourneyTab } from "@/lib/insights/model";
import { QueryView } from "@/components/feedback/query-view";
import { Card, CardContent } from "@/components/ui/card";
import { useReflectedCareers, type ReflectionView } from "@/lib/experience/queries";
import { dimensionLabel, formatAverage, journeyModel, TABS, type TabId, type VerdictDistribution } from "@/lib/journey/model";
import { cn } from "@/lib/utils";
import { Button } from "@/components/ui/button";
import { canCompare, canTick, compareHref, toggleSelection } from "@/lib/compare/model";
import { VerdictBadge } from "@/components/shared/verdict-badge";
import { verdictStyle } from "@/lib/theme/status-styles";


function JourneyEmpty() {
  return (
    <p data-testid="journey-empty">
      Reflect on your first career to see your journey here.{" "}
      <Link href="/student/feed" className="underline">
        Go to the feed
      </Link>
    </p>
  );
}

function Journey({ reflections }: { reflections: ReflectionView[] }) {
  const model = useMemo(() => journeyModel(reflections), [reflections]);
  const [tab, setTab] = useState<TabId>("saved");
  const [selected, setSelected] = useState<number[]>([]);
  const router = useRouter();

  if (model.total === 0) return <JourneyEmpty />;
  const rows = model.tab(tab);
  return (
    <div className="space-y-6">
      <section aria-label="Progress" data-testid="stat-strip" className="grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
        <Stat label="Careers reflected on" value={model.total} id="total" />
        <Stat label="YES" value={model.counts.YES} id="YES" />
        <Stat label="MAYBE" value={model.counts.MAYBE} id="MAYBE" />
        <Stat label="NO" value={model.counts.NO} id="NO" />
        {model.averages.map((a) => (
          <Stat key={a.key} label={`Average ${dimensionLabel(a.key).toLowerCase()}`} value={formatAverage(a.average)} id={`avg-${a.key}`} />
        ))}
        <VerdictBar distribution={model.distribution} />
      </section>

      <div role="tablist" aria-label="Filter careers" className="flex flex-wrap gap-1">
        {TABS.map((t) => (
          <button
            key={t.id}
            type="button"
            role="tab"
            aria-selected={tab === t.id}
            onClick={() => setTab(t.id)}
            className={cn("h-9 rounded-md border px-3 text-sm font-medium", tab === t.id ? "border-primary bg-primary text-primary-foreground" : "hover:bg-accent")}
          >
            {t.label}
          </button>
        ))}
      </div>

      <div className="flex flex-wrap items-center gap-3">
        <Button type="button" disabled={!canCompare(selected)} onClick={() => router.push(compareHref(selected))}>
          Compare
        </Button>
        <span className="text-sm text-muted-foreground">Tick 2 or 3 careers to compare ({selected.length} ticked).</span>
      </div>

      {rows.length === 0 ? (
        <p className="text-sm text-muted-foreground">No careers here yet.</p>
      ) : (
        <ul className="space-y-2" data-testid="journey-rows">
          {rows.map((r) => (
            <li key={r.id} data-testid="journey-row" className="flex flex-wrap items-center gap-3 rounded-lg border p-3">
              <input
                type="checkbox"
                aria-label={`Compare ${r.careerTitle}`}
                className="size-4"
                checked={selected.includes(r.careerId ?? 0)}
                disabled={!canTick(selected, r.careerId ?? 0)}
                onChange={() => setSelected((sel) => toggleSelection(sel, r.careerId ?? 0))}
              />
              <Link href={`/student/careers/${r.careerId}`} className="min-w-0 flex-1 font-medium underline-offset-2 hover:underline">
                {r.careerTitle}
              </Link>
              <VerdictBadge verdict={r.verdict} className="rounded-full" />
              <time dateTime={r.updatedAt} className="text-sm text-muted-foreground">
                {r.updatedAt ? new Date(r.updatedAt).toLocaleDateString() : ""}
              </time>
              <Link href={`/student/careers/${r.careerId}/reflect`} className="text-sm underline">
                Edit reflection
              </Link>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}

function VerdictBar({ distribution }: { distribution: VerdictDistribution }) {
  const label = `Verdict split: ${distribution.map((d) => `${d.count} ${d.verdict}`).join(", ")}`;
  return (
    <div className="space-y-2 sm:col-span-2 lg:col-span-4">
      <div role="img" aria-label={label} className="flex h-3 w-full overflow-hidden rounded-full">
        {distribution.map((d) => (
          <div key={d.verdict} style={{ width: `${d.share * 100}%` }} className={verdictStyle(d.verdict).bar} />
        ))}
      </div>
      <ul className="flex flex-wrap gap-x-4 text-sm text-muted-foreground">
        {distribution.map((d) => (
          <li key={d.verdict}>
            {d.verdict}: {d.count}
          </li>
        ))}
      </ul>
    </div>
  );
}

function Stat({ label, value, id }: { label: string; value: number | string; id: string }) {
  return (
    <Card>
      <CardContent className="p-4" data-testid={`stat-${id}`}>
        <div className="text-2xl font-semibold">{value}</div>
        <div className="text-sm text-muted-foreground">{label}</div>
      </CardContent>
    </Card>
  );
}

function JourneyTabs() {
  const router = useRouter();
  const pathname = usePathname();
  const params = useSearchParams();
  const tab = journeyTabFromParam(params.get("tab"));
  const query = useReflectedCareers();
  return (
    <Tabs value={tab} onValueChange={(next) => router.replace(`${pathname}${journeyTabToSearch(next as JourneyTab, params)}`)}>
      <TabsList>
        <TabsTrigger value="reflections">Reflections</TabsTrigger>
        <TabsTrigger value="insights">Insights</TabsTrigger>
      </TabsList>
      <TabsContent value="reflections" className="pt-4">
        <QueryView query={query}>{(data) => <Journey reflections={data.content} />}</QueryView>
      </TabsContent>
      <TabsContent value="insights" className="pt-4">
        <QueryView query={query}>{(data) => (data.content.length === 0 ? <JourneyEmpty /> : <InsightsTab />)}</QueryView>
      </TabsContent>
    </Tabs>
  );
}

export default function Page() {
  return (
    <div className="max-w-4xl space-y-4">
      <h1 className="text-2xl font-semibold">My Journey</h1>
      <Suspense>
        <JourneyTabs />
      </Suspense>
    </div>
  );
}
