import { useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import { queryKeys } from "@/lib/query/keys";

export type CompareView = components["schemas"]["CompareResponse"];

export function useCompare(ids: readonly number[] | null) {
  return useQuery({
    queryKey: queryKeys.compare(ids ?? []),
    enabled: ids !== null,
    retry: false,
    queryFn: async () => (await api.GET("/api/students/me/compare", { params: { query: { careerIds: (ids ?? []).map(String) } } })).data as CompareView,
  });
}
