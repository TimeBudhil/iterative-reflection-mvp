"use client";

import Link from "next/link";
import { buttonVariants } from "@/components/ui/button";
import { VerdictBar } from "@/components/shared/verdict-bar";
import { VerdictBadge } from "@/components/shared/verdict-badge";
import { useReflectedCareers } from "@/lib/experience/queries";
import { celebrationModel } from "@/lib/celebration/model";

/** The exhausted feed screen (R3.4) with the celebration extras (R17.1). The extras wait for the reflections to load. */
export function Celebration() {
  const reflections = useReflectedCareers();
  const m = reflections.data ? celebrationModel(reflections.data.content) : null;
  return (
    <div data-testid="feed-exhausted" className="space-y-4">
      <p>You&apos;ve explored every career.</p>
      {m ? (
        <section aria-label="Your journey so far" className="space-y-3" data-testid="celebration">
          <p className="text-lg font-semibold" data-testid="celebration-total">
            {m.total} {m.total === 1 ? "reflection" : "reflections"}
          </p>
          <VerdictBar distribution={m.distribution} />
          {m.topYes.length > 0 ? (
            <div className="space-y-1">
              <h2 className="text-base font-medium">Your top YES careers</h2>
              <ol className="list-decimal space-y-1 pl-5" data-testid="top-yes">
                {m.topYes.map((c) => (
                  <li key={c.careerId}>
                    <Link href={`/student/careers/${c.careerId}`} className="underline">
                      {c.careerTitle}
                    </Link>{" "}
                    <VerdictBadge verdict={c.verdict} className="rounded-full" />
                  </li>
                ))}
              </ol>
            </div>
          ) : null}
          {m.compareHref ? (
            <Link href={m.compareHref} className={buttonVariants({})}>
              Compare
            </Link>
          ) : null}
        </section>
      ) : null}
      <Link href="/student/journey" className="underline">
        My Journey
      </Link>
    </div>
  );
}
