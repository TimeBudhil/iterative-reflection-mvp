import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import { queryKeys } from "@/lib/query/keys";
import type { ExploreNext, SwipeDirection } from "./model";

export function useExploreNext() {
  return useQuery({
    queryKey: queryKeys.exploreNext,
    queryFn: async () =>
      (await api.GET("/api/explore/next")).data as ExploreNext,
  });
}

export function useSwipe() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async ({
      careerId,
      direction,
    }: {
      careerId: number;
      direction: SwipeDirection;
    }) => {
      await api.POST("/api/explore/{careerId}/swipe", {
        params: { path: { careerId } },
        body: { direction },
      });
    },
    // The next card appears after the 204; /api/me carries swipeCount.
    onSuccess: async () => {
      await Promise.all([
        qc.invalidateQueries({ queryKey: queryKeys.exploreNext }),
        qc.invalidateQueries({ queryKey: queryKeys.me }),
      ]);
    },
  });
}

export function useUndoSwipe() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async () => {
      await api.DELETE("/api/explore/swipes/last");
    },
    onSuccess: async () => {
      await Promise.all([
        qc.invalidateQueries({ queryKey: queryKeys.exploreNext }),
        qc.invalidateQueries({ queryKey: queryKeys.me }),
      ]);
    },
  });
}
