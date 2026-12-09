"use client";

import { useMutation } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import { exportFilename } from "./model";

/** Fetches the student's export through the typed client and saves it from a blob (D116). */
export function useDownloadMyData() {
  return useMutation({
    mutationFn: async () => {
      const { data } = await api.GET("/api/students/me/export", { parseAs: "blob" });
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
    },
  });
}
