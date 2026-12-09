"use client";

import { useEffect, useState } from "react";
import { applyColorMode, readColorMode, resolveColorMode, writeColorMode, type ColorMode } from "./color-mode";

/** The stored color mode (System by default), applied to `<html>` and kept live with the OS setting. */
export function useColorMode(): [ColorMode, (value: string) => void] {
  const [mode, setMode] = useState<ColorMode>(() => (typeof window === "undefined" ? "system" : readColorMode()));
  useEffect(() => applyColorMode(mode), [mode]);
  return [
    mode,
    (value) => {
      const next = resolveColorMode(value);
      writeColorMode(next);
      setMode(next);
    },
  ];
}
