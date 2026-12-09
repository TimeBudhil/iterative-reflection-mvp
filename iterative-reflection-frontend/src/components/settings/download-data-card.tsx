"use client";

import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { ApiError } from "@/lib/api/client";
import { statusCopy } from "@/lib/api/error-copy";
import { useDownloadMyData } from "@/lib/export/api";
import { SettingsCard } from "./settings-card";

export function DownloadDataCard() {
  const download = useDownloadMyData();
  return (
    <SettingsCard
      id="data"
      title="Download my data"
      description="Save everything we hold about you as one file: your profile, reflections, intake and swipes."
    >
      <Button
        disabled={download.isPending}
        onClick={() =>
          download.mutate(undefined, {
            onError: (err) => toast.error(statusCopy(err instanceof ApiError ? err.status : 0)),
          })
        }
      >
        {download.isPending ? "Preparing…" : "Download my data"}
      </Button>
    </SettingsCard>
  );
}
