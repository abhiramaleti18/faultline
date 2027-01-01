import { useEffect, useState } from "react";

const STORAGE_KEY = "faultline-theme";

export function useTheme() {
  const [darkMode, setDarkMode] = useState(() => {
    try {
      return localStorage.getItem(STORAGE_KEY) !== "light";
    } catch {
      return true;
    }
  });

  useEffect(() => {
    try {
      localStorage.setItem(
        STORAGE_KEY,
        darkMode ? "dark" : "light"
      );
    } catch {
      // Theme still works if browser storage is unavailable.
    }
  }, [darkMode]);

  return {
    darkMode,
    toggleTheme: () => setDarkMode(previous => !previous)
  };
}