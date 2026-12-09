import { Suspense } from "react";
import { StudentsView } from "./students-view";

export default function Page() {
  return (
    <Suspense>
      <StudentsView />
    </Suspense>
  );
}
