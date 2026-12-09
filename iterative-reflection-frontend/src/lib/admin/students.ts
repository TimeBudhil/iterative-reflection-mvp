"use client";

import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import { queryKeys } from "@/lib/query/keys";
import { replaceStudentRow } from "./student-model";

export const STUDENTS_PAGE_SIZE = 20;

/** `GET /api/admin/students?q=` (newest first). */
export function useAdminStudents(page: number, q: string) {
  return useQuery({
    queryKey: queryKeys.adminStudents(page, q),
    queryFn: async () =>
      (
        await api.GET("/api/admin/students", {
          params: { query: { q: q || undefined, pageable: { page, size: STUDENTS_PAGE_SIZE } } },
        })
      ).data!,
    placeholderData: keepPreviousData,
  });
}

/** `POST /api/admin/students/{id}/deactivate`; the cached list rows update in place, no refetch needed. */
export function useDeactivateStudent() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (id: number) =>
      (await api.POST("/api/admin/students/{id}/deactivate", { params: { path: { id } } })).data!,
    onSuccess: (updated) =>
      qc.setQueriesData({ queryKey: queryKeys.adminStudentsAll }, (old: { content: { id?: number }[] } | undefined) =>
        replaceStudentRow(old, updated),
      ),
  });
}

/** `POST /api/admin/students/{id}/restore`; the cached list rows update in place. A 404 (purged) is the caller's to handle. */
export function useRestoreStudent() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (id: number) =>
      (await api.POST("/api/admin/students/{id}/restore", { params: { path: { id } } })).data!,
    onSuccess: (updated) =>
      qc.setQueriesData({ queryKey: queryKeys.adminStudentsAll }, (old: { content: { id?: number }[] } | undefined) =>
        replaceStudentRow(old, updated),
      ),
  });
}
