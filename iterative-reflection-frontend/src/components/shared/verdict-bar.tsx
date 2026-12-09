import { cn } from "@/lib/utils";
import { type VerdictDistribution } from "@/lib/journey/model";
import { verdictStyle } from "@/lib/theme/status-styles";

export function VerdictBar({ distribution, className }: { distribution: VerdictDistribution; className?: string }) {
  const label = `Verdict split: ${distribution.map((d) => `${d.count} ${d.verdict}`).join(", ")}`;
  return (
    <div className={cn("space-y-2", className)}>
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
