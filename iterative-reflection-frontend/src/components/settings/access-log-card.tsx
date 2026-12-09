"use client";

import { useState } from "react";
import { PaginatedTable } from "@/components/shared/paginated-table";
import { useAccessLog } from "@/lib/counselor-links/api";
import { NO_ACCESS_YET, outcomeLabel } from "@/lib/counselor-links/model";
import { SettingsCard } from "./settings-card";

export function AccessLogCard() {
  const [page, setPage] = useState(0);
  const query = useAccessLog(page);
  return (
    <SettingsCard id="access" title="Who viewed my data" description="Every time a counselor opened your details.">
      <PaginatedTable
        label="Who viewed my data"
        query={query}
        page={page}
        onPageChange={setPage}
        rowKey={(r) => `${r.at}-${r.counselorName}-${r.outcome}`}
        empty={NO_ACCESS_YET}
        columns={[
          { header: "Counselor", cell: (r) => r.counselorName },
          { header: "Result", cell: (r) => outcomeLabel(r.outcome) },
          { header: "When", cell: (r) => new Date(r.at!).toLocaleString() },
        ]}
      />
    </SettingsCard>
  );
}
