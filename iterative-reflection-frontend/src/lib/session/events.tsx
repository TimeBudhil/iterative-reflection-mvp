"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";
import { api } from "@/lib/api/client";
import { queryKeys } from "@/lib/query/keys";
import { hasOwnForbiddenCopy, isSigningOut, setAccessDenied } from "./access";
import { identityChanged, isProtectedPath, signInHref } from "./model";
import { fetchMe, type Me } from "./session";

const currentPath = () => window.location.pathname + window.location.search;

/**
 * Plugs the app-level reactions into the API client's hooks (once, at startup):
 * - 401 on a protected page (role prefix or /change-password) -> /signin?next=<path> with the expiry notice;
 *   open pages (/signin, /terms, the 404) never redirect (R2.3)
 * - unexpected 403 -> refetch /api/me; a changed role/mustChangePassword re-runs the guards, otherwise the
 *   no-access panel shows (R2.7)
 */
export function SessionEvents() {
  const router = useRouter();
  const qc = useQueryClient();

  useEffect(() => {
    api.setHooks({
      onUnauthorized: () => {
        if (isSigningOut()) return;
        // Open pages (/signin, /terms, the 404) have nothing to protect, so a signed-out visitor stays on them.
        if (!isProtectedPath(window.location.pathname)) return;
        router.replace(signInHref(currentPath()));
        qc.clear();
      },
      onForbidden: () => {
        const path = window.location.pathname;
        const before = qc.getQueryData<Me>(queryKeys.me);
        qc
          .fetchQuery({
            queryKey: queryKeys.me,
            staleTime: 0,
            queryFn: fetchMe,
          })
          .then((after) => {
            if (!identityChanged(before, after) && !hasOwnForbiddenCopy()) setAccessDenied(path);
          })
          .catch(() => {
            // A 401 here is handled by onUnauthorized; any other failure leaves the page as is.
          });
      },
    });
  }, [router, qc]);

  return null;
}
