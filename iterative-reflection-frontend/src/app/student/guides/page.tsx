"use client";

import Link from "next/link";
import { QueryView } from "@/components/feedback/query-view";
import { Card, CardContent } from "@/components/ui/card";
import { useGuides } from "@/lib/guides/queries";

export default function Page() {
  const guides = useGuides();
  return (
    <div className="max-w-3xl space-y-6">
      <h1 className="text-2xl font-semibold">Guides</h1>
      <QueryView query={guides}>
        {(list) => (
          <ul className="space-y-3" data-testid="guide-list">
            {list.map((g) => (
              <li key={g.slug}>
                <Link href={`/student/guides/${g.slug}`} className="block rounded-lg focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring">
                  <Card className="hover:bg-accent">
                    <CardContent className="space-y-1 p-4">
                      <h2 className="text-lg font-medium">{g.title}</h2>
                      <p className="text-sm text-muted-foreground">{g.summary}</p>
                    </CardContent>
                  </Card>
                </Link>
              </li>
            ))}
          </ul>
        )}
      </QueryView>
    </div>
  );
}
