/**
 * Peak Coffee — Mobile hamburger navigation toggle
 */
(function () {
  'use strict';
  var btn  = document.getElementById('hamburger-btn');
  var nav  = document.getElementById('main-nav');
  if (!btn || !nav) return;

  btn.addEventListener('click', function () {
    var expanded = btn.getAttribute('aria-expanded') === 'true';
    btn.setAttribute('aria-expanded', String(!expanded));
    nav.classList.toggle('nav-open');
  });

  // Close nav when a link is clicked (mobile)
  nav.querySelectorAll('.nav-link').forEach(function (link) {
    link.addEventListener('click', function () {
      nav.classList.remove('nav-open');
      btn.setAttribute('aria-expanded', 'false');
    });
  });
})();
