"use client";

import Link from "next/link";
import { QueryView } from "@/components/feedback/query-view";
import { useInsights, type InsightsView } from "@/lib/insights/queries";
import { groupInterestsByCategory, trendTable, type TrendTable } from "@/lib/insights/model";
import { dimensionLabel, formatAverage } from "@/lib/journey/model";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";

const W = 480;
const H = 200;
const PAD = { left: 28, right: 12, top: 10, bottom: 24 };
const MARKERS = ["circle", "square", "triangle", "diamond", "cross"] as const;
const DASHES = ["", "6 3", "2 3", "8 3 2 3", "1 4"];

function x(i: number, n: number) {
  const inner = W - PAD.left - PAD.right;
  return n === 1 ? PAD.left + inner / 2 : PAD.left + (inner * i) / (n - 1);
}
function y(score: number) {
  return PAD.top + (H - PAD.top - PAD.bottom) * (1 - (score - 1) / 9);
}

function Marker({ kind, cx, cy }: { kind: (typeof MARKERS)[number]; cx: number; cy: number }) {
  const r = 4;
  switch (kind) {
    case "square":
      return <rect x={cx - r} y={cy - r} width={2 * r} height={2 * r} />;
    case "triangle":
      return <polygon points={`${cx},${cy - r - 1} ${cx + r + 1},${cy + r} ${cx - r - 1},${cy + r}`} />;
    case "diamond":
      return <polygon points={`${cx},${cy - r - 1} ${cx + r + 1},${cy} ${cx},${cy + r + 1} ${cx - r - 1},${cy}`} />;
    case "cross":
      return <path d={`M${cx - r},${cy - r}L${cx + r},${cy + r}M${cx + r},${cy - r}L${cx - r},${cy + r}`} strokeWidth={2} fill="none" />;
    default:
      return <circle cx={cx} cy={cy} r={r} />;
  }
}

/** A plain SVG line per dimension; every dimension has its own dash and marker, so colour is never the only cue (N3.7). */
function TrendChart({ table }: { table: TrendTable }) {
  const n = table.rows.length;
  return (
    <div className="space-y-2">
      <svg viewBox={`0 0 ${W} ${H}`} role="img" aria-label="Average score per dimension by month. The table below has the same numbers." className="w-full max-w-xl text-foreground">
        {[1, 5, 10].map((tick) => (
          <g key={tick}>
            <line x1={PAD.left} x2={W - PAD.right} y1={y(tick)} y2={y(tick)} stroke="currentColor" strokeOpacity={0.2} />
            <text x={PAD.left - 6} y={y(tick) + 4} textAnchor="end" fontSize="10" fill="currentColor">
              {tick}
            </text>
          </g>
        ))}
        {table.rows.map((r, i) => (
          <text key={r.month} x={x(i, n)} y={H - 6} textAnchor="middle" fontSize="10" fill="currentColor">
            {r.label}
          </text>
        ))}
        {table.keys.map((key, k) => {
          const pts = table.rows.map((r, i) => ({ i, v: r.values[k] })).filter((p): p is { i: number; v: number } => p.v !== null);
          return (
            <g key={key} stroke="currentColor" fill="currentColor" style={{ opacity: 0.9 }}>
              <polyline
                fill="none"
                strokeWidth={1.5}
                strokeDasharray={DASHES[k % DASHES.length]}
                points={pts.map((p) => `${x(p.i, n)},${y(p.v)}`).join(" ")}
              />
              {pts.map((p) => (
                <Marker key={p.i} kind={MARKERS[k % MARKERS.length]} cx={x(p.i, n)} cy={y(p.v)} />
              ))}
            </g>
          );
        })}
      </svg>
      <ul className="flex flex-wrap gap-x-4 text-sm text-muted-foreground" aria-label="Legend">
        {table.keys.map((key, k) => (
          <li key={key} className="flex items-center gap-1">
            <svg width="28" height="12" aria-hidden="true" className="text-foreground" stroke="currentColor" fill="currentColor">
              <line x1="0" x2="28" y1="6" y2="6" strokeWidth="1.5" strokeDasharray={DASHES[k % DASHES.length]} />
              <Marker kind={MARKERS[k % MARKERS.length]} cx={14} cy={6} />
            </svg>
            {dimensionLabel(key)}
          </li>
        ))}
      </ul>
    </div>
  );
}

function Insights({ data }: { data: InsightsView }) {
  const groups = groupInterestsByCategory(data.topInterests ?? []);
  const abandons = data.abandonedCareers ?? [];
  const table = trendTable(data.scoreTrends ?? []);
  return (
    <div className="space-y-8" data-testid="insights">
      <section aria-labelledby="interests-h" className="space-y-3">
        <h2 id="interests-h" className="text-lg font-semibold">
          Your top interests
        </h2>
        {groups.length === 0 ? (
          <p className="text-sm text-muted-foreground">Your interests will show up as you reflect and swipe.</p>
        ) : (
          groups.map((g) => (
            <div key={g.category} data-testid="interest-group">
              <h3 className="mb-1 text-sm font-medium text-muted-foreground">{g.category}</h3>
              <ul className="flex flex-wrap gap-2">
                {g.tags.map((t) => (
                  <li key={t.tagId} className="rounded-full border px-3 py-1 text-sm">
                    {t.name}
                  </li>
                ))}
              </ul>
            </div>
          ))
        )}
      </section>

      <section aria-labelledby="abandons-h" className="space-y-3">
        <h2 id="abandons-h" className="text-lg font-semibold">
          Careers you set aside
        </h2>
        {abandons.length === 0 ? (
          <p className="text-sm text-muted-foreground">You haven&apos;t set any careers aside.</p>
        ) : (
          <ul className="space-y-2" data-testid="abandon-rows">
            {abandons.map((a) => (
              <li key={a.careerId} className="flex flex-wrap items-center gap-3 rounded-lg border p-3">
                <Link href={`/student/careers/${a.careerId}`} className="min-w-0 flex-1 font-medium underline-offset-2 hover:underline">
                  {a.title}
                </Link>
                <span className="text-sm text-muted-foreground">Got to page {a.lastViewedPage}</span>
              </li>
            ))}
          </ul>
        )}
      </section>

      <section aria-labelledby="trends-h" className="space-y-3">
        <h2 id="trends-h" className="text-lg font-semibold">
          Your scores by month
        </h2>
        {table.rows.length === 0 ? (
          <p className="text-sm text-muted-foreground">Scores by month appear after you reflect.</p>
        ) : (
          <>
            <TrendChart table={table} />
            <Table data-testid="trend-table">
              <caption className="sr-only">Average score per dimension by month (1 to 10)</caption>
              <TableHeader>
                <TableRow>
                  <TableHead scope="col">Month</TableHead>
                  {table.keys.map((k) => (
                    <TableHead key={k} scope="col">
                      {dimensionLabel(k)}
                    </TableHead>
                  ))}
                </TableRow>
              </TableHeader>
              <TableBody>
                {table.rows.map((r) => (
                  <TableRow key={r.month}>
                    <TableHead scope="row">{r.label}</TableHead>
                    {r.values.map((v, i) => (
                      <TableCell key={table.keys[i]}>{v === null ? "–" : formatAverage(v)}</TableCell>
                    ))}
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </>
        )}
      </section>
    </div>
  );
}

/** Mounted only while the tab is open, so the insights request fires only then (R15.1). */
export function InsightsTab() {
  const query = useInsights();
  return <QueryView query={query}>{(data) => <Insights data={data} />}</QueryView>;
}
