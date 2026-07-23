/**
 * Peak Coffee — Cart AJAX interactions
 * Updates cart counter in header, handles add/update/remove without page reload.
 */

(function () {
  'use strict';

  const csrfMeta = document.querySelector('meta[name="csrf-token"]');
  const csrfToken = csrfMeta ? csrfMeta.getAttribute('content') : '';

  function apiFetch(url, options) {
    if (!options) options = {};
    options.headers = options.headers || {};
    if (csrfToken) {
      options.headers['Csrf-Token'] = csrfToken;
    }
    if (options.body && typeof options.body === 'object' && !(options.body instanceof FormData)) {
      options.headers['Content-Type'] = 'application/json';
      options.body = JSON.stringify(options.body);
    }
    return fetch(url, options).then(function (r) {
      if (!r.ok) throw new Error('Request failed: ' + r.status);
      return r.json();
    });
  }

  function updateCartCounter(summary) {
    var counter = document.getElementById('cart-counter');
    if (!counter) return;
    var total = summary.totalItems || 0;
    counter.textContent = total;
    if (total > 0) {
      counter.classList.remove('hidden');
    } else {
      counter.classList.add('hidden');
    }
    // Sidebar counter
    var sideCounter = document.getElementById('sidebar-cart-count');
    if (sideCounter) {
      sideCounter.textContent = total > 0 ? '(' + total + ')' : '';
    }
  }

  // Add to cart (called from onclick on product cards)
  window.addToCart = function (coffeeId, event) {
    if (event) {
      event.preventDefault();
      event.stopPropagation();
    }

    var btn = event ? event.currentTarget : document.querySelector('[data-coffee-id="' + coffeeId + '"]');
    if (btn) {
      btn.disabled = true;
      btn.textContent = 'Adding…';
    }

    apiFetch('/api/cart/add', {
      method: 'POST',
      body: { coffeeId: coffeeId, quantity: 1 }
    }).then(function (summary) {
      updateCartCounter(summary);
      if (btn) {
        btn.textContent = '✓ Added';
        setTimeout(function () {
          btn.disabled = false;
          btn.textContent = '+ Add';
        }, 1500);
      }
    }).catch(function (err) {
      console.error('Cart add failed:', err);
      if (btn) {
        btn.disabled = false;
        btn.textContent = '+ Add';
      }
    });
  };

  // Update cart quantity
  window.updateCartQty = function (cartItemId, quantity) {
    if (quantity < 1) {
      return window.removeFromCart(cartItemId);
    }

    apiFetch('/api/cart/update', {
      method: 'PUT',
      body: { cartItemId: cartItemId, quantity: quantity }
    }).then(function (summary) {
      updateCartCounter(summary);
      // Reload to reflect changes in the cart table
      location.reload();
    }).catch(function (err) {
      console.error('Cart update failed:', err);
    });
  };

  // Remove from cart
  window.removeFromCart = function (cartItemId) {
    apiFetch('/api/cart/remove/' + cartItemId, { method: 'DELETE' })
      .then(function (summary) {
        updateCartCounter(summary);
        location.reload();
      }).catch(function (err) {
        console.error('Cart remove failed:', err);
      });
  };

  // Filter pills
  document.addEventListener('DOMContentLoaded', function () {
    var pills = document.querySelectorAll('.filter-pill');
    var grid = document.getElementById('product-grid');
    var showingInfo = document.getElementById('showing-info');

    if (!pills.length || !grid) return;

    var activeFilters = { roast: '', origin: '' };

    pills.forEach(function (pill) {
      pill.addEventListener('click', function () {
        var filterType = pill.getAttribute('data-filter');
        var filterValue = pill.getAttribute('data-value');

        // Update active state in same group
        document.querySelectorAll('.filter-pill[data-filter="' + filterType + '"]')
          .forEach(function (p) { p.classList.remove('active'); });
        pill.classList.add('active');

        activeFilters[filterType] = filterValue;

        // Build query
        var params = new URLSearchParams();
        if (activeFilters.roast) params.set('roast', activeFilters.roast);
        if (activeFilters.origin) params.set('origin', activeFilters.origin);

        apiFetch('/api/coffees?' + params.toString(), { method: 'GET' })
          .then(function (data) {
            grid.innerHTML = data.coffees.map(function (c) {
              var desc = c.description.length > 120 ? c.description.substring(0, 120) + '…' : c.description;
              var price = '$' + (c.priceCents / 100).toFixed(2);
              return '<article class="product-card">' +
                '<a href="/products/' + c.id + '" class="product-card-link">' +
                '<div class="product-image-wrap ' + c.roastType.toLowerCase() + '">' +
                '<img src="' + c.imageUrl + '" alt="' + c.name + '" class="product-image" loading="lazy">' +
                '</div>' +
                '<div class="product-card-body">' +
                '<div class="product-meta">' +
                '<span class="roast-badge roast-' + c.roastType.toLowerCase() + '">' + c.roastType + '</span>' +
                '<span class="origin-label">' + c.origin + '</span>' +
                '</div>' +
                '<h3 class="product-name">' + c.name + '</h3>' +
                '<p class="product-desc">' + desc + '</p>' +
                '<div class="product-footer">' +
                '<span class="product-price">' + price + '</span>' +
                '<button class="add-to-cart-btn" data-coffee-id="' + c.id + '" data-coffee-name="' + c.name + '" onclick="addToCart(' + c.id + ', event)" aria-label="Add ' + c.name + ' to cart">+&nbsp;Add</button>' +
                '</div>' +
                '</div>' +
                '</a>' +
                '</article>';
            }).join('');
            if (showingInfo) {
              showingInfo.textContent = 'Showing ' + data.coffees.length + ' of ' + data.total + ' products';
            }
          }).catch(function (err) {
            console.error('Filter failed:', err);
          });
      });
    });

    // Initial cart count fetch
    apiFetch('/api/cart', { method: 'GET' })
      .then(function (summary) { updateCartCounter(summary); })
      .catch(function () { /* cart not available yet, that's fine */ });
  });
})();
