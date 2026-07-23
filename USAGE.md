## Using the Peak Coffee Storefront

After starting the server with `sbt run`, open your browser and navigate to `http://localhost:9000`. The following sections describe the main user flows and available pages.

### Home Page

- **URL**: `http://localhost:9000/`
- Rendered by `app/controllers/HomeController.scala` and `app/views/main.scala.html`.
- This page displays featured coffee products and serves as the entry point to the storefront.

### Browse Coffees

- **Coffee Listing** – `GET /coffees`
  - Rendered by `app/views/coffee/list.scala.html`.
  - Lists all available coffee products with their names and prices.
  - `curl http://localhost:9000/coffees`
- **Coffee Details** – `GET /coffees/:id`
  - Rendered by `app/views/coffee/show.scala.html`.
  - Shows detailed information about a specific coffee, including an image and a description.
  - Example: `curl http://localhost:9000/coffees/1`
- **Coffee Not Found** – `GET /coffees/notfound` (or shown when an invalid `:id` is requested)
  - Rendered by `app/views/coffee/notFound.scala.html`.
  - Displays a friendly error message when a coffee product is not found.

### Shopping Cart

- **View Cart** – `GET /cart`
  - Rendered by `app/views/cart/show.scala.html`.
  - Shows the current items in the cart, quantities, and a link to checkout.
  - `curl http://localhost:9000/cart`
- **Add to Cart** – `POST /cart/add/:id` (approximate)
  - Triggered by the "Add to Cart" button on coffee detail pages. Sends the product ID and desired quantity.
  - Example: `curl -X POST http://localhost:9000/cart/add/1 -d "quantity=1"`
- **Update/Remove Items** – Handled via cart page interactions (JavaScript `public/javascripts/cart.js`).

### Checkout

- **Checkout Page** – `GET /checkout` (or reached from the cart)
  - Rendered by `app/views/order/checkout.scala.html`.
  - Collects shipping and payment details to finalize the order.
- **Submit Order** – `POST /checkout`
  - Processes the order and redirects to the confirmation page.

### Order Confirmation

- **Confirmation Page** – `GET /confirmation` (or redirected after successful checkout)
  - Rendered by `app/views/order/confirmation.scala.html`.
  - Displays a thank‑you message and order summary.

### Theme Toggle

A theme switcher is available in the navigation bar, implemented via `public/javascripts/theme.js`. Click it to cycle between light and dark modes.