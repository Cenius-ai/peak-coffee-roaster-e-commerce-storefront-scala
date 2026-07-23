/**
 * Peak Coffee — Theme persistence
 * Stores preference in localStorage, defaults to dark.
 */
(function () {
  'use strict';
  var html = document.documentElement;
  var toggle = document.getElementById('theme-toggle');

  var saved = localStorage.getItem('peak-theme');
  if (saved === 'light' || saved === 'dark') {
    html.setAttribute('data-theme', saved);
  } else {
    html.setAttribute('data-theme', 'dark');
  }

  if (toggle) {
    toggle.addEventListener('click', function () {
      var current = html.getAttribute('data-theme');
      var next = current === 'dark' ? 'light' : 'dark';
      html.setAttribute('data-theme', next);
      localStorage.setItem('peak-theme', next);
    });
  }
})();
