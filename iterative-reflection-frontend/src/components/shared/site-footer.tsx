import Link from "next/link";
import { FOOTER_LINKS } from "@/lib/site/config";

export function SiteFooter() {
  return (
    <footer className="border-t border-border px-6 py-4 text-sm text-muted-foreground">
      <nav aria-label="Footer" className="flex gap-4">
        {FOOTER_LINKS.map((l) => (
          <Link key={l.href} href={l.href} className="underline">
            {l.label}
          </Link>
        ))}
      </nav>
    </footer>
  );
}
