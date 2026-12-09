import { useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import { queryKeys } from "@/lib/query/keys";
import type { ExploreNext } from "./model";

export function useExploreNext() {
  return useQuery({
    queryKey: queryKeys.exploreNext,
    queryFn: async () => (await api.GET("/api/explore/next")).data as ExploreNext,
  });
}
