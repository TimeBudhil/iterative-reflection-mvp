import { readFileSync, readdirSync, statSync } from "node:fs";
import { join } from "node:path";
import { describe, expect, it } from "vitest";

// N6.4 / D12: the only env reads are NEXT_PUBLIC_TERMS_VERSION (inlined at build) and BACKEND_URL (dev rewrite).

const root = process.cwd();

/** Any use of `process.env` other than a named read (`process.env.X` / `process.env["X"]`), or `import.meta.env`. */
const hiddenEnvRead = (text: string): boolean => /process\.env(?!\.[A-Z0-9_]|\[)|import\.meta\.env/.test(text);

function sources(dir: string): string[] {
  return readdirSync(dir).flatMap((name) => {
    const p = join(dir, name);
    if (statSync(p).isDirectory()) return sources(p);
    return /\.(ts|tsx)$/.test(name) && !/\.test\.tsx?$/.test(name) ? [p] : [];
  });
}

describe("hiddenEnvRead", () => {
  it.each([
    "const { X } = process.env",
    "const { X } = process.env;",
    "const { X } = process.env\nfoo()",
    "const env = process.env;",
    "Object.keys(process.env)",
    "run({ ...process.env })",
    "const v = import.meta.env.X",
  ])("flags %j", (text) => expect(hiddenEnvRead(text)).toBe(true));

  it.each(["const v = process.env.BACKEND_URL;", 'const v = process.env["BACKEND_URL"]'])("allows %j", (text) =>
    expect(hiddenEnvRead(text)).toBe(false),
  );
});

describe("env reads", () => {
  it("are limited to the public build-time config and BACKEND_URL", () => {
    const names = new Set<string>();
    for (const file of [...sources(join(root, "src")), join(root, "next.config.ts")]) {
      const text = readFileSync(file, "utf8");
      for (const m of text.matchAll(/process\.env\.([A-Z0-9_]+)|process\.env\[/g)) names.add(m[1] ?? "<dynamic>");
      expect(hiddenEnvRead(text), file).toBe(false);
    }
    expect([...names].sort()).toEqual([
      "BACKEND_URL",
      "NEXT_PUBLIC_CONTACT_EMAIL",
      "NEXT_PUBLIC_PRIVACY_VERSION",
      "NEXT_PUBLIC_TERMS_VERSION",
    ]);
  });
});
