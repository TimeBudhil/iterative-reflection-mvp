import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import { queryKeys } from "@/lib/query/keys";
import { isConcurrentEdit, type Question, type SubmitRequest } from "./form";

export function useReflectionQuestions() {
  return useQuery({
    queryKey: queryKeys.reflectionQuestions,
    queryFn: async () => (await api.GET("/api/reflection-questions")).data as Question[],
  });
}

/** POST a new reflection. On success the reflections list, the feed card and `/api/me` are refetched (R5.3). */
export function useSubmitReflection(careerId: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (body: SubmitRequest) =>
      (await api.POST("/api/careers/{careerId}/reflection", { params: { path: { careerId } }, body })).data,
    onSuccess: async () => {
      // Drop the cached feed card outright: invalidating would still show it, stale, until the refetch lands,
      // and a fast keyboard user could press Start on the career they just reflected on.
      qc.removeQueries({ queryKey: queryKeys.feed });
      await Promise.all([
        qc.invalidateQueries({ queryKey: queryKeys.reflections }),
        qc.invalidateQueries({ queryKey: queryKeys.me }),
      ]);
    },
  });
}

/** PUT an edited reflection (R5.4). A 409 optimistic-lock collision refetches the list so the form can show the latest (R5.6). */
export function useEditReflection(careerId: number) {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (body: SubmitRequest) =>
      (await api.PUT("/api/careers/{careerId}/reflection", { params: { path: { careerId } }, body })).data,
    onSuccess: () => qc.invalidateQueries({ queryKey: queryKeys.reflections }),
    onError: (e) => {
      if (isConcurrentEdit(e)) void qc.invalidateQueries({ queryKey: queryKeys.reflections });
    },
  });
}
