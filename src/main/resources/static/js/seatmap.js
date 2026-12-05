(function () {
  var map = document.getElementById("seat-map");
  var list = document.getElementById("offer-list");
  if (!map || !list) return;
  var tooltip = document.getElementById("seat-tooltip");
  var sections = Array.prototype.slice.call(map.querySelectorAll(".seat-section"));
  var offers = Array.prototype.slice.call(list.querySelectorAll(".offer"));
  var quantity = document.getElementById("quantity-filter");
  var price = document.getElementById("price-filter");
  var priceLabel = document.getElementById("price-label");
  var showStandard = document.getElementById("show-standard");
  var showResale = document.getElementById("show-resale");
  var sort = document.getElementById("sort-filter");
  var clearSection = document.getElementById("clear-section");
  var emptyState = document.getElementById("offer-empty");
  var count = document.getElementById("offer-count");
  var selectedZone = null;

  function apply() {
    var maxPrice = parseFloat(price.value);
    var wanted = parseInt(quantity.value, 10);
    var visible = 0;
    priceLabel.textContent = "$" + price.value + (price.value === price.max ? "+" : "");
    offers.forEach(function (offer) {
      var type = offer.getAttribute("data-type");
      var matches = parseFloat(offer.getAttribute("data-price")) <= maxPrice
        && (type === "resale" ? showResale.checked : showStandard.checked)
        && (type === "resale" || parseInt(offer.getAttribute("data-available"), 10) >= wanted)
        && (selectedZone === null || offer.getAttribute("data-zone") === selectedZone);
      offer.hidden = !matches;
      if (matches) visible++;
      if (offer.tagName === "A") {
        offer.href = "/checkout?tier=" + offer.getAttribute("data-tier") + "&quantity=" + wanted;
      }
    });
    count.textContent = visible;
    emptyState.hidden = visible > 0;
    sections.forEach(function (section) {
      var sectionPrice = parseFloat(section.getAttribute("data-price"));
      section.classList.toggle("unavailable", sectionPrice > maxPrice);
      section.classList.toggle("selected", selectedZone !== null && section.getAttribute("data-zone") === selectedZone);
    });
    clearSection.hidden = selectedZone === null;
    var sorted = offers.slice().sort(function (first, second) {
      if (sort.value === "best") return first.getAttribute("data-zone") - second.getAttribute("data-zone");
      return first.getAttribute("data-price") - second.getAttribute("data-price");
    });
    sorted.forEach(function (offer) { list.insertBefore(offer, emptyState); });
  }

  sections.forEach(function (section) {
    section.addEventListener("mouseenter", function () {
      tooltip.hidden = false;
      tooltip.querySelector("strong").textContent = "Sec " + section.querySelector("text").textContent + " • " + section.getAttribute("data-name");
      tooltip.querySelector("span").textContent = "From $" + section.getAttribute("data-price") + " incl. fees";
    });
    section.addEventListener("mousemove", function (event) {
      var bounds = map.getBoundingClientRect();
      tooltip.style.left = (event.clientX - bounds.left + 14) + "px";
      tooltip.style.top = (event.clientY - bounds.top + 14) + "px";
    });
    section.addEventListener("mouseleave", function () { tooltip.hidden = true; });
    section.addEventListener("click", function () {
      var zone = section.getAttribute("data-zone");
      selectedZone = selectedZone === zone ? null : zone;
      apply();
    });
  });

  [quantity, price, showStandard, showResale, sort].forEach(function (control) {
    control.addEventListener("input", apply);
    control.addEventListener("change", apply);
  });
  clearSection.addEventListener("click", function () { selectedZone = null; apply(); });
  apply();
})();
