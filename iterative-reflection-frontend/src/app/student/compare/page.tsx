"use client";

import { Suspense } from "react";
import Link from "next/link";
import { useSearchParams } from "next/navigation";
import { CompareView } from "@/components/journey/compare-view";
import { QueryView } from "@/components/feedback/query-view";
import { idsFromParam } from "@/lib/compare/model";
import { useCompare } from "@/lib/compare/queries";

export const CANT_COMPARE = "These careers can't be compared.";

function CantCompare() {
  return (
    <div role="alert" className="max-w-md space-y-2 rounded-lg border p-6" data-testid="cant-compare">
      <p>{CANT_COMPARE}</p>
      <Link href="/student/journey" className="underline">
        Back to My Journey
      </Link>
    </div>
  );
}

function Compare() {
  const ids = idsFromParam(useSearchParams().get("ids"));
  const query = useCompare(ids);
  const status = (query.error as { status?: number } | null)?.status;
  if (ids === null || status === 400 || status === 409) return <CantCompare />;
  return <QueryView query={query}>{(data) => <CompareView careers={data.careers ?? []} />}</QueryView>;
}

export default function Page() {
  return (
    <div className="max-w-5xl space-y-4">
      <h1 className="text-2xl font-semibold">Compare careers</h1>
      <Suspense>
        <Compare />
      </Suspense>
    </div>
  );
}
