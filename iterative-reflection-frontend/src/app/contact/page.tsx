import { CONTACT_EMAIL } from "@/lib/site/config";

export const metadata = { title: "Contact" };

export default function ContactPage() {
  return (
    <main className="mx-auto max-w-2xl space-y-4 p-6">
      <h1 className="text-2xl font-semibold">Contact</h1>
      <p>
        Email us at{" "}
        <a href={`mailto:${CONTACT_EMAIL}`} className="underline">
          {CONTACT_EMAIL}
        </a>
        .
      </p>
      <p>Account deletion and password help go through this address.</p>
    </main>
  );
}
