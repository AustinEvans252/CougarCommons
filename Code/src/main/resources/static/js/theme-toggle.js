/* Shared theme switch for all pages; remember choice in this browser only. */
(function () {
    "use strict";
    var storageKey = "cougarCommonsTheme";
    var button;
    function updateButton() {
        if (!button) return;
        var isDark = document.documentElement.getAttribute("data-theme") === "dark";
        var label = isDark ? "Light mode" : "Dark mode";
        button.setAttribute("aria-label", "Switch to " + label.toLowerCase());
        button.setAttribute("title", "Switch to " + label.toLowerCase());
        button.setAttribute("aria-pressed", String(isDark));
        button.querySelector("[data-theme-label]").textContent = label;
        button.querySelector("[data-theme-icon]").textContent = isDark ? "☀" : "☾";
    }
    function changeTheme(theme) {
        document.documentElement.setAttribute("data-theme", theme);
        try { window.localStorage.setItem(storageKey, theme); } catch (ignored) { }
        updateButton();
    }
    function init() {
        button = document.querySelector("[data-theme-toggle]");
        if (!button) return;
        button.addEventListener("click", function () {
            var isDark = document.documentElement.getAttribute("data-theme") === "dark";
            changeTheme(isDark ? "light" : "dark");
        });
        updateButton();
        // Follow an OS appearance change only when the user has no saved choice.
        if (window.matchMedia) {
            var preference = window.matchMedia("(prefers-color-scheme: dark)");
            if (preference.addEventListener) {
                preference.addEventListener("change", function (event) {
                    var saved = null;
                    try { saved = window.localStorage.getItem(storageKey); } catch (ignored) { }
                    if (saved !== "dark" && saved !== "light") {
                        document.documentElement.setAttribute("data-theme", event.matches ? "dark" : "light");
                        updateButton();
                    }
                });
            }
        }
    }
    if (document.readyState === "loading") document.addEventListener("DOMContentLoaded", init);
    else init();
})();
