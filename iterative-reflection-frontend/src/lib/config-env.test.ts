import { readFileSync, readdirSync, statSync } from "node:fs";
import { join } from "node:path";
import { describe, expect, it } from "vitest";

// N6.4 / D12: the only env reads are NEXT_PUBLIC_TERMS_VERSION (inlined at build) and BACKEND_URL (dev rewrite).

const root = process.cwd();

function sources(dir: string): string[] {
  return readdirSync(dir).flatMap((name) => {
    const p = join(dir, name);
    if (statSync(p).isDirectory()) return sources(p);
    return /\.(ts|tsx)$/.test(name) && !/\.test\.tsx?$/.test(name) ? [p] : [];
  });
}

describe("env reads", () => {
  it("are limited to NEXT_PUBLIC_TERMS_VERSION and BACKEND_URL", () => {
    const names = new Set<string>();
    for (const file of [...sources(join(root, "src")), join(root, "next.config.ts")]) {
      const text = readFileSync(file, "utf8");
      for (const m of text.matchAll(/process\.env\.([A-Z0-9_]+)|process\.env\[/g)) names.add(m[1] ?? "<dynamic>");
      expect(text, file).not.toMatch(/process\.env\s*[^.\[\s]|\benv\s*\}\s*=\s*process|import\.meta\.env/);
    }
    expect([...names].sort()).toEqual(["BACKEND_URL", "NEXT_PUBLIC_TERMS_VERSION"]);
  });
});
