import { useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import { queryKeys } from "@/lib/query/keys";

export type InsightsView = components["schemas"]["InsightsResponse"];

/** Loaded only while the Insights tab is mounted, so the request fires only when it is opened (R15.1). */
export function useInsights() {
  return useQuery({
    queryKey: queryKeys.insights,
    queryFn: async () => (await api.GET("/api/students/me/insights")).data as InsightsView,
  });
}
