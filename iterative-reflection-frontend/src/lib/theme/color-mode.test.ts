import { afterEach, describe, expect, it, vi } from "vitest";
import { applyColorMode, COLOR_MODE_KEY, readColorMode, resolveColorMode, shouldUseDark, writeColorMode } from "./color-mode";
import { THEME_HEAD_SCRIPT } from "./presets";

function mockSystemDark(dark: boolean) {
  const listeners = new Set<() => void>();
  const mql = {
    matches: dark,
    addEventListener: (_: string, l: () => void) => listeners.add(l),
    removeEventListener: (_: string, l: () => void) => listeners.delete(l),
  };
  vi.stubGlobal("matchMedia", () => mql);
  return {
    set(next: boolean) {
      mql.matches = next;
      listeners.forEach((l) => l());
    },
  };
}

afterEach(() => {
  document.documentElement.classList.remove("dark");
  window.localStorage.clear();
  vi.restoreAllMocks();
  vi.unstubAllGlobals();
});

describe("resolveColorMode", () => {
  it("keeps the three modes and treats anything else as system", () => {
    for (const m of ["light", "dark", "system"]) expect(resolveColorMode(m)).toBe(m);
    for (const bad of ["Dark", "", null, undefined, 3]) expect(resolveColorMode(bad)).toBe("system");
  });
});

describe("shouldUseDark", () => {
  it("follows the system only for system", () => {
    expect(shouldUseDark("dark", false)).toBe(true);
    expect(shouldUseDark("light", true)).toBe(false);
    expect(shouldUseDark("system", true)).toBe(true);
    expect(shouldUseDark("system", false)).toBe(false);
  });
});

describe("stored mode", () => {
  it("is system by default and round-trips through ir-color-mode", () => {
    expect(readColorMode()).toBe("system");
    writeColorMode("dark");
    expect(window.localStorage.getItem("ir-color-mode")).toBe("dark");
    expect(COLOR_MODE_KEY).toBe("ir-color-mode");
    expect(readColorMode()).toBe("dark");
  });

  it("falls back to system with no error when storage throws", () => {
    vi.spyOn(Storage.prototype, "getItem").mockImplementation(() => {
      throw new Error("blocked");
    });
    vi.spyOn(Storage.prototype, "setItem").mockImplementation(() => {
      throw new Error("blocked");
    });
    expect(readColorMode()).toBe("system");
    expect(() => writeColorMode("dark")).not.toThrow();
  });
});

describe("applyColorMode", () => {
  it("puts the dark class on <html> for dark and removes it for light", () => {
    mockSystemDark(false);
    const stop = applyColorMode("dark");
    expect(document.documentElement.classList.contains("dark")).toBe(true);
    stop();
    applyColorMode("light")();
    expect(document.documentElement.classList.contains("dark")).toBe(false);
  });

  it("system follows prefers-color-scheme live until stopped", () => {
    const sys = mockSystemDark(false);
    const stop = applyColorMode("system");
    expect(document.documentElement.classList.contains("dark")).toBe(false);
    sys.set(true);
    expect(document.documentElement.classList.contains("dark")).toBe(true);
    sys.set(false);
    expect(document.documentElement.classList.contains("dark")).toBe(false);
    stop();
    sys.set(true);
    expect(document.documentElement.classList.contains("dark")).toBe(false);
  });
});

describe("THEME_HEAD_SCRIPT color mode", () => {
  const run = () => new Function(THEME_HEAD_SCRIPT)();
  const dark = () => document.documentElement.classList.contains("dark");

  it("applies stored dark before paint, even when the system is light", () => {
    mockSystemDark(false);
    window.localStorage.setItem(COLOR_MODE_KEY, "dark");
    run();
    expect(dark()).toBe(true);
  });

  it("stored light beats a dark system; no value follows the system", () => {
    mockSystemDark(true);
    window.localStorage.setItem(COLOR_MODE_KEY, "light");
    run();
    expect(dark()).toBe(false);
    window.localStorage.clear();
    run();
    expect(dark()).toBe(true);
  });

  it("uses the system when storage throws, with no error", () => {
    mockSystemDark(true);
    vi.spyOn(Storage.prototype, "getItem").mockImplementation(() => {
      throw new Error("blocked");
    });
    expect(run).not.toThrow();
    expect(dark()).toBe(true);
  });
});
