/**
 * Switch between light and dark themes (color modes)
 * Copyright 2023 Createx Studio
 */

 (() => {
  "use strict";

  const getStoredTheme = () => localStorage.getItem("theme");
  const setStoredTheme = (theme) => localStorage.setItem("theme", theme);

  const getPreferredTheme = () => {
    const storedTheme = getStoredTheme();
    if (storedTheme) {
      return storedTheme;
    }

    // Set default theme to 'light'
    return "light";
  };

  const setTheme = (theme) => {
    if (
      theme === "auto" &&
      window.matchMedia("(prefers-color-scheme: dark)").matches
    ) {
      document.documentElement.setAttribute("data-bs-theme", "dark");
    } else {
      document.documentElement.setAttribute("data-bs-theme", theme);
    }
  };

  setTheme(getPreferredTheme());

  const showActiveTheme = (theme) => {
    const themeSwitcher = document.querySelector('[data-bs-toggle="mode"]');
    if (!themeSwitcher) return; // ✅ Évite le crash si l'élément n'existe pas

    const themeSwitcherCheck = themeSwitcher.querySelector(
      'input[type="checkbox"]'
    );
    if (!themeSwitcherCheck) return; // ✅ Évite le crash si la checkbox n'existe pas

    if (theme === "dark") {
      themeSwitcherCheck.checked = true;
    } else {
      themeSwitcherCheck.checked = false;
    }
  };

  window
    .matchMedia("(prefers-color-scheme: dark)")
    .addEventListener("change", () => {
      const storedTheme = getStoredTheme();
      if (storedTheme !== "light" && storedTheme !== "dark") {
        setTheme(getPreferredTheme());
      }
    });

  window.addEventListener("DOMContentLoaded", () => {
    showActiveTheme(getPreferredTheme());

    document.querySelectorAll('[data-bs-toggle="mode"]').forEach((toggle) => {
      toggle.addEventListener("click", () => {
        const checkbox = toggle.querySelector('input[type="checkbox"]');
        if (!checkbox) return;

        const theme = checkbox.checked ? "dark" : "light";
        setStoredTheme(theme);
        setTheme(theme);
        showActiveTheme(theme);
      });
    });
  });
})();
