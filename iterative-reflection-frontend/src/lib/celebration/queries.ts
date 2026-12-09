import { useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import type { components } from "@/lib/api/schema";
import { queryKeys } from "@/lib/query/keys";

export type VersionView = components["schemas"]["VersionView"];

/** Every version of a reflection, newest first, from the existing versions endpoint (R17.2). */
export function useReflectionVersions(careerId: number, enabled: boolean) {
  return useQuery({
    queryKey: queryKeys.reflectionVersions(careerId),
    enabled,
    queryFn: async () => {
      const content: VersionView[] = [];
      for (let page = 0; ; page++) {
        const data = (
          await api.GET("/api/careers/{careerId}/reflection/versions", {
            params: { path: { careerId }, query: { pageable: { page, size: 100 } } },
          })
        ).data as { content?: VersionView[]; page?: { totalPages?: number } } | undefined;
        content.push(...(data?.content ?? []));
        if (page + 1 >= (data?.page?.totalPages ?? 0)) break;
      }
      return content;
    },
  });
}
