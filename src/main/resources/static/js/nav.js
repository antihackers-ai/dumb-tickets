(function () {
  var drawer = document.getElementById("mobile-drawer");
  var scrim = document.querySelector(".drawer-scrim");
  var menuToggle = document.querySelector(".menu-toggle");
  var searchToggle = document.querySelector(".search-toggle");
  var search = document.getElementById("mobile-search");
  if (!drawer) return;

  function setDrawer(open) {
    drawer.hidden = !open;
    scrim.hidden = !open;
    document.body.classList.toggle("drawer-open", open);
    menuToggle.setAttribute("aria-expanded", String(open));
  }

  menuToggle.addEventListener("click", function () { setDrawer(true); });
  document.querySelectorAll("[data-close-drawer]").forEach(function (element) {
    element.addEventListener("click", function () { setDrawer(false); });
  });
  document.addEventListener("keydown", function (event) {
    if (event.key === "Escape") setDrawer(false);
  });
  searchToggle.addEventListener("click", function () {
    search.hidden = !search.hidden;
    searchToggle.setAttribute("aria-expanded", String(!search.hidden));
    if (!search.hidden) search.querySelector("input").focus();
  });
})();
