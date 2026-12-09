"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { Skeleton } from "@/components/ui/skeleton";
import { useExploreNext } from "@/lib/explore/queries";
import { studentHomePath } from "@/lib/session/model";

/** `/student`: Explore, or the feed once the explore deck reports exhausted (R14.1). */
export default function Page() {
  const explore = useExploreNext();
  const router = useRouter();
  useEffect(() => {
    if (explore.data) router.replace(studentHomePath(explore.data.exhausted === true));
    else if (explore.isError) router.replace("/student/explore");
  }, [explore.data, explore.isError, router]);
  return <Skeleton className="h-8 w-64" aria-label="Loading" />;
}
