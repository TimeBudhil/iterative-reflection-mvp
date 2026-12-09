import { useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import { queryKeys } from "@/lib/query/keys";

export type GuideSummary = components["schemas"]["GuideSummaryResponse"];
export type Guide = components["schemas"]["GuideResponse"];

export function useGuides() {
  return useQuery({
    queryKey: queryKeys.guides,
    queryFn: async () => ((await api.GET("/api/guides")).data ?? []) as GuideSummary[],
  });
}

export function useGuide(slug: string) {
  return useQuery({
    queryKey: queryKeys.guide(slug),
    queryFn: async () => (await api.GET("/api/guides/{slug}", { params: { path: { slug } } })).data as Guide,
    retry: false,
  });
}
