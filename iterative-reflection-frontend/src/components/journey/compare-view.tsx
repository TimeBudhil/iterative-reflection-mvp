"use client";

import Link from "next/link";
import { VerdictBadge } from "@/components/shared/verdict-badge";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { dimensionKeys, highestScoreCareerIds, scoreFor } from "@/lib/compare/model";
import type { CompareView as CompareData } from "@/lib/compare/queries";
import { dimensionLabel } from "@/lib/journey/model";

type Career = NonNullable<CompareData["careers"]>[number];

const W = 480;
const H = 220;
const PAD = { left: 28, right: 8, top: 10, bottom: 28 };
/** Each career gets its own fill pattern as well as a tone, so colour is never the only cue (N3.7). */
const PATTERNS = ["solid", "stripes", "dots"] as const;

function y(score: number) {
  return PAD.top + (H - PAD.top - PAD.bottom) * (1 - score / 10);
}

/** Plain SVG grouped bars: one group per dimension, one bar per career (R16.3). */
function CompareChart({ careers, keys }: { careers: Career[]; keys: string[] }) {
  const groupW = (W - PAD.left - PAD.right) / keys.length;
  const barW = Math.min(28, (groupW - 8) / careers.length);
  return (
    <div className="space-y-2">
      <svg viewBox={`0 0 ${W} ${H}`} role="img" aria-label="Score per dimension for each career. The table below has the same numbers." className="w-full max-w-2xl text-foreground">
        <defs>
          <pattern id="cmp-stripes" width="6" height="6" patternUnits="userSpaceOnUse" patternTransform="rotate(45)">
            <rect width="6" height="6" fill="var(--background)" />
            <rect width="3" height="6" fill="currentColor" />
          </pattern>
          <pattern id="cmp-dots" width="6" height="6" patternUnits="userSpaceOnUse">
            <rect width="6" height="6" fill="var(--background)" />
            <circle cx="3" cy="3" r="1.6" fill="currentColor" />
          </pattern>
        </defs>
        {[0, 5, 10].map((tick) => (
          <g key={tick}>
            <line x1={PAD.left} x2={W - PAD.right} y1={y(tick)} y2={y(tick)} stroke="currentColor" strokeOpacity={0.2} />
            <text x={PAD.left - 6} y={y(tick) + 4} textAnchor="end" fontSize="10" fill="currentColor">
              {tick}
            </text>
          </g>
        ))}
        {keys.map((key, g) => {
          const gx = PAD.left + g * groupW + (groupW - barW * careers.length) / 2;
          return (
            <g key={key}>
              {careers.map((c, i) => {
                const s = scoreFor(c, key) ?? 0;
                const fill = PATTERNS[i % PATTERNS.length] === "solid" ? "currentColor" : `url(#cmp-${PATTERNS[i % PATTERNS.length]})`;
                return <rect key={c.careerId} x={gx + i * barW} y={y(s)} width={barW - 2} height={y(0) - y(s)} fill={fill} stroke="currentColor" />;
              })}
              <text x={PAD.left + g * groupW + groupW / 2} y={H - 10} textAnchor="middle" fontSize="10" fill="currentColor">
                {dimensionLabel(key)}
              </text>
            </g>
          );
        })}
      </svg>
      <ul className="flex flex-wrap gap-x-4 text-sm text-muted-foreground" aria-label="Legend" data-testid="compare-legend">
        {careers.map((c, i) => (
          <li key={c.careerId} className="flex items-center gap-1">
            <svg width="16" height="12" aria-hidden="true" className="text-foreground">
              <rect
                width="16"
                height="12"
                stroke="currentColor"
                fill={PATTERNS[i % PATTERNS.length] === "solid" ? "currentColor" : `url(#cmp-${PATTERNS[i % PATTERNS.length]})`}
              />
            </svg>
            {c.title}
          </li>
        ))}
      </ul>
    </div>
  );
}

export function CompareView({ careers }: { careers: Career[] }) {
  const keys = dimensionKeys(careers);
  const best = new Map(keys.map((k) => [k, highestScoreCareerIds(careers, k)]));
  const cols = { gridTemplateColumns: `repeat(${careers.length}, minmax(0, 1fr))` };
  return (
    <div className="space-y-8" data-testid="compare">
      <div className="grid gap-4" style={cols}>
        {careers.map((c) => (
          <section key={c.careerId} aria-labelledby={`cmp-${c.careerId}`} className="space-y-2 rounded-lg border p-4" data-testid="compare-column">
            <h2 id={`cmp-${c.careerId}`} className="text-lg font-semibold">
              <Link href={`/student/careers/${c.careerId}`} className="underline-offset-2 hover:underline">
                {c.title}
              </Link>
            </h2>
            <VerdictBadge verdict={c.verdict} className="rounded-full" />
            <p className="text-sm">{c.summary}</p>
            <ul className="flex flex-wrap gap-1" aria-label="Tags">
              {(c.tags ?? []).map((t) => (
                <li key={t.id} className="rounded-full border px-2 py-0.5 text-xs">
                  {t.name}
                </li>
              ))}
            </ul>
            <p className="text-sm text-muted-foreground">About {c.estimatedMinutes} min</p>
            <dl className="space-y-2 border-t pt-2">
              {keys.map((k) => {
                const a = c.answers?.find((x) => x.key === k);
                const top = best.get(k)?.has(c.careerId ?? 0) ?? false;
                return (
                  <div key={k} data-testid={`score-${k}`}>
                    <dt className="text-sm font-medium">{dimensionLabel(k)}</dt>
                    <dd className="text-sm">
                      <span className={top ? "font-semibold" : undefined}>{a?.score ?? "–"} / 10</span>
                      {top ? (
                        <span data-testid="highest" className="ml-2 rounded border border-foreground px-1 text-xs">
                          <span aria-hidden="true">★ </span>Highest
                        </span>
                      ) : null}
                      {a?.openText ? <p className="mt-1 whitespace-pre-wrap text-muted-foreground">{a.openText}</p> : null}
                    </dd>
                  </div>
                );
              })}
            </dl>
          </section>
        ))}
      </div>

      <section aria-labelledby="chart-h" className="space-y-3">
        <h2 id="chart-h" className="text-lg font-semibold">
          Scores by dimension
        </h2>
        <CompareChart careers={careers} keys={keys} />
        <Table data-testid="compare-table">
          <caption className="sr-only">Score per dimension for each career (1 to 10)</caption>
          <TableHeader>
            <TableRow>
              <TableHead scope="col">Dimension</TableHead>
              {careers.map((c) => (
                <TableHead key={c.careerId} scope="col">
                  {c.title}
                </TableHead>
              ))}
            </TableRow>
          </TableHeader>
          <TableBody>
            {keys.map((k) => (
              <TableRow key={k}>
                <TableHead scope="row">{dimensionLabel(k)}</TableHead>
                {careers.map((c) => (
                  <TableCell key={c.careerId}>
                    {scoreFor(c, k) ?? "–"}
                    {best.get(k)?.has(c.careerId ?? 0) ? " (highest)" : ""}
                  </TableCell>
                ))}
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </section>
    </div>
  );
}
