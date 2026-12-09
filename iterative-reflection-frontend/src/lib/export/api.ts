"use client";

import { useMutation } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import { exportFilename } from "./model";

/** Saves a fetched blob as `iterative-reflection-export-<date>.json` (D116). */
function saveBlob(data: unknown) {
  const url = URL.createObjectURL(data as Blob);
  try {
    const a = document.createElement("a");
    a.href = url;
    a.download = exportFilename(new Date());
    document.body.appendChild(a);
    a.click();
    a.remove();
  } finally {
    URL.revokeObjectURL(url);
  }
}

/** Fetches the student's export through the typed client and saves it from a blob (D116). */
export function useDownloadMyData() {
  return useMutation({
    mutationFn: async () => {
      const { data } = await api.GET("/api/students/me/export", { parseAs: "blob" });
      saveBlob(data);
    },
  });
}

/** A linked student's export for the counselor, saved the same way (R20.1, D116). */
export function useDownloadStudentData(studentId: string) {
  return useMutation({
    mutationFn: async () => {
      const { data } = await api.GET("/api/counselor/students/{studentId}/export", {
        params: { path: { studentId: Number(studentId) } },
        parseAs: "blob",
      });
      saveBlob(data);
    },
  });
}
