/* Set theme before the stylesheet renders to prevent a light flash. */
(function () {
    "use strict";
    var saved = null;
    try { saved = window.localStorage.getItem("cougarCommonsTheme"); } catch (ignored) { }
    var prefersDark = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
    var dark = saved === "dark" || (saved !== "light" && prefersDark);
    document.documentElement.setAttribute("data-theme", dark ? "dark" : "light");
})();
