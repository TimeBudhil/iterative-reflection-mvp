import Link from "next/link";
import { PRIVACY_VERSION } from "@/lib/site/config";

export const metadata = { title: "Privacy" };

export default function PrivacyPage() {
  return (
    <main className="mx-auto max-w-2xl space-y-4 p-6">
      <p className="inline-block rounded-md border border-destructive bg-surface px-2 py-1 text-sm font-medium text-destructive">
        Draft — not legal text
      </p>
      <h1 className="text-2xl font-semibold">Privacy policy</h1>
      <p className="text-sm text-muted-foreground">
        Version: <span data-testid="privacy-version">{PRIVACY_VERSION}</span>
      </p>
      <p>
        This is placeholder text. A real privacy policy will replace it before any school uses this app.
      </p>
      <Link href="/signin?mode=signup" className="underline">
        Back to sign up
      </Link>
    </main>
  );
}
