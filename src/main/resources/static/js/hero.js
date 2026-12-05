(function () {
  var hero = document.getElementById("hero");
  if (!hero) return;
  var slides = hero.querySelectorAll(".hero-slide");
  var dots = hero.querySelectorAll(".hero-dots button");
  var current = 0;
  var timer;

  function show(index) {
    current = (index + slides.length) % slides.length;
    slides.forEach(function (slide, position) { slide.classList.toggle("active", position === current); });
    dots.forEach(function (dot, position) { dot.classList.toggle("active", position === current); });
  }

  function restart() {
    clearInterval(timer);
    timer = setInterval(function () { show(current + 1); }, 7000);
  }

  dots.forEach(function (dot) {
    dot.addEventListener("click", function () { show(parseInt(dot.getAttribute("data-index"), 10)); restart(); });
  });
  hero.querySelectorAll(".hero-arrow").forEach(function (arrow) {
    arrow.addEventListener("click", function () { show(current + parseInt(arrow.getAttribute("data-direction"), 10)); restart(); });
  });
  restart();
})();
