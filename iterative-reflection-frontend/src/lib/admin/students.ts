"use client";

import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import { queryKeys } from "@/lib/query/keys";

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
