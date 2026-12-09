/** Light / Dark / System color mode (R23, D48). Browser-only: stored in localStorage, never sent to the backend. */
export const COLOR_MODES = ["light", "dark", "system"] as const;
export type ColorMode = (typeof COLOR_MODES)[number];

export const DEFAULT_COLOR_MODE: ColorMode = "system";
export const COLOR_MODE_KEY = "ir-color-mode";
export const COLOR_MODE_NAMES: Record<ColorMode, string> = { light: "Light", dark: "Dark", system: "System" };

const DARK_QUERY = "(prefers-color-scheme: dark)";

export function resolveColorMode(value: unknown): ColorMode {
  return (COLOR_MODES as readonly unknown[]).includes(value) ? (value as ColorMode) : DEFAULT_COLOR_MODE;
}

export function shouldUseDark(mode: ColorMode, systemDark: boolean): boolean {
  return mode === "dark" || (mode === "system" && systemDark);
}

/** Stored mode, or System when nothing is stored or storage throws. */
export function readColorMode(): ColorMode {
  try {
    return resolveColorMode(window.localStorage.getItem(COLOR_MODE_KEY));
  } catch {
    return DEFAULT_COLOR_MODE;
  }
}

export function writeColorMode(mode: ColorMode): void {
  try {
    window.localStorage.setItem(COLOR_MODE_KEY, mode);
  } catch {
    // Storage blocked: the mode still applies for this page load.
  }
}

/** Toggles the `dark` class on `<html>`; for System it follows the OS setting live. Returns a stop function. */
export function applyColorMode(mode: ColorMode): () => void {
  const root = document.documentElement;
  const mql = window.matchMedia(DARK_QUERY);
  const sync = () => root.classList.toggle("dark", shouldUseDark(mode, mql.matches));
  sync();
  if (mode !== "system") return () => {};
  mql.addEventListener("change", sync);
  return () => mql.removeEventListener("change", sync);
}

/** Head-script part: applies the stored mode before first paint. Storage failure means System. */
export const COLOR_MODE_HEAD_SCRIPT = `try{var m;try{m=localStorage.getItem(${JSON.stringify(COLOR_MODE_KEY)})}catch(e){}if(m==="dark"||(m!=="light"&&window.matchMedia(${JSON.stringify(DARK_QUERY)}).matches))document.documentElement.classList.add("dark")}catch(e){}`;
