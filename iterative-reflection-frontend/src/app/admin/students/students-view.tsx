"use client";

import { useEffect, useState } from "react";
import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { PaginatedTable, type Column } from "@/components/shared/paginated-table";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { useAdminStudents } from "@/lib/admin/students";
import {
  STUDENT_SEARCH_DEBOUNCE_MS,
  studentSearchFromParams,
  studentSearchToSearch,
  studentStatusLabel,
} from "@/lib/admin/student-model";
import type { components } from "@/lib/api/schema";

type StudentRow = components["schemas"]["StudentListing"];

export function StudentsView() {
  const router = useRouter();
  const pathname = usePathname();
  const params = useSearchParams();
  const q = studentSearchFromParams(params);
  const [text, setText] = useState(q);
  const [page, setPage] = useState(0);
  const students = useAdminStudents(page, q);

  // The URL is the source of truth for the search: the box writes to it after a pause.
  useEffect(() => {
    if (text.trim() === q) return;
    const id = setTimeout(() => {
      setPage(0);
      router.replace(`${pathname}${studentSearchToSearch(text, params.toString())}`);
    }, STUDENT_SEARCH_DEBOUNCE_MS);
    return () => clearTimeout(id);
  }, [text, q, pathname, params, router]);

  const now = new Date();
  const columns: Column<StudentRow>[] = [
    { header: "Name", cell: (r) => r.displayName ?? "–" },
    { header: "Email", cell: (r) => r.email ?? "–" },
    { header: "Signed up", cell: (r) => (r.createdAt ? new Date(r.createdAt).toLocaleDateString() : "–") },
    { header: "Status", cell: (r) => studentStatusLabel(r.status, r.purgeAt, now) },
  ];

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-semibold">Students</h1>
      <div className="max-w-sm space-y-2">
        <Label htmlFor="student-search">Search by name or email</Label>
        <Input
          id="student-search"
          type="search"
          autoComplete="off"
          value={text}
          onChange={(e) => setText(e.target.value)}
        />
      </div>
      <PaginatedTable
        label="Students"
        columns={columns}
        rowKey={(r) => r.id!}
        query={students}
        page={page}
        onPageChange={setPage}
        empty={q ? "No students match your search." : "No students yet."}
      />
    </div>
  );
}
