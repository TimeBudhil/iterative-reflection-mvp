import { AccessLogCard } from "@/components/settings/access-log-card";
import { DownloadDataCard } from "@/components/settings/download-data-card";
import { InterestsCard } from "@/components/settings/interests-card";
import { MyCounselorsCard } from "@/components/settings/my-counselors-card";
import { SettingsPage } from "@/components/settings/settings-page";

export default function Page() {
  return (
    <SettingsPage>
      <MyCounselorsCard />
      <AccessLogCard />
      <InterestsCard />
      <DownloadDataCard />
    </SettingsPage>
  );
}
