# Peak Coffee Roaster E-Commerce Storefront — complete Scala e-commerce storefront example app

**Peak Coffee Roaster E-Commerce Storefront** is a free, open-source e-commerce storefront built with Scala. Peak is a modern, responsive e-commerce storefront for a coffee roastery, built with Play Framework (Scala). Run it locally, deploy it as a self-hosted e-commerce storefront, or [remix it on cenius.ai](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala) to make it your own — the whole application (code, design, seeded demo data) ships in this repository under the Apache-2.0 license.

[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE) ![Stack](https://img.shields.io/badge/Stack-Scala-3b82f6) [![Built with cenius.ai](https://img.shields.io/badge/Built%20with-cenius.ai-8b5cf6)](https://cenius.ai)

[![Open in cenius.ai](https://img.shields.io/badge/▶%20Open%20%26%20edit%20in-cenius.ai-8b5cf6?style=for-the-badge)](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala)

> **▶ [Open & edit in cenius.ai](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala)** — one click to an editable workspace: describe changes in plain English, get an instant preview, one-click deploy and host. Modifications made on the platform come with full rebrand & relicense rights.

_Local clone? See [Quick start](#quick-start) below. cenius.ai is the zero-setup path._

## Demo

![Peak Coffee Roaster E-Commerce Storefront — e-commerce storefront](.github/media/poster.png)

![Peak Coffee Roaster E-Commerce Storefront demo — e-commerce storefront built with Scala](.github/media/hero_flagship.gif)

▶ **[Watch the full demo video](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala)** — the complete walkthrough, playing on the project's cenius.ai page · [MP4 file](.github/media/demo.mp4)

## Screenshots

<img src=".github/media/shot-1.png" width="32%" alt="Peak Coffee Roaster E-Commerce Storefront e-commerce storefront screenshot 1"/> <img src=".github/media/shot-2.png" width="32%" alt="Peak Coffee Roaster E-Commerce Storefront e-commerce storefront screenshot 2"/> <img src=".github/media/shot-3.png" width="32%" alt="Peak Coffee Roaster E-Commerce Storefront e-commerce storefront screenshot 3"/>

## Features

- Product Browsing
- Shopping Cart Management
- Guest Checkout
- Responsive Design with Theme Toggle
- Seeded Demo Coffee Data
- Order Confirmation

## Quick start

```bash
./install.sh   # installs dependencies + seeds demo data
```

See [`INSTALL.md`](INSTALL.md) for full setup and usage instructions.

## Usage guide

### Using the Peak Coffee Storefront

After starting the server with `sbt run`, open your browser and navigate to `http://localhost:9000`. The following sections describe the main user flows and available pages.

#### Home Page

- **URL**: `http://localhost:9000/`
- Rendered by `app/controllers/HomeController.scala` and `app/views/main.scala.html`.
- This page displays featured coffee products and serves as the entry point to the storefront.

#### Browse Coffees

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

#### Shopping Cart

_Full guide: [`USAGE.md`](USAGE.md)_

## Architecture

Scala application, delivered as a complete, runnable project (85 files). Top-level layout: `app/`, `conf/`, `data/`, `project/`, `public/`. `install.sh` provisions dependencies and seeds demo data, so the app boots with something to show. Setup details live in [`INSTALL.md`](INSTALL.md).

## FAQ

### How do I run Peak Coffee Roaster E-Commerce Storefront on my own server?

Clone this repository and run `./install.sh`, then start the app as described in [`INSTALL.md`](INSTALL.md). Peak Coffee Roaster E-Commerce Storefront is fully self-hostable — no external services are required to try it.

### How can I customize Peak Coffee Roaster E-Commerce Storefront without editing code?

Describe what you want changed on [cenius.ai](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala) — no code editing needed; the platform produces a fresh build you can download and deploy.

### Which technology stack does Peak Coffee Roaster E-Commerce Storefront use?

The app is built with Scala. What you see in this repo is the full production source, demo data included. Highlights include product Browsing.

### Is Peak Coffee Roaster E-Commerce Storefront free for commercial use?

Yes. The code is Apache-2.0-licensed — use it, modify it, and ship it commercially. See [LICENSE](LICENSE).

### How do I make Peak Coffee Roaster E-Commerce Storefront my own brand?

Absolutely. [Open it on cenius.ai](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala) and remix it there — platform modifications come with full rebrand and relicense rights over your derivative, so the result is entirely yours.

## License & rebranding

Released under the [Apache License 2.0](LICENSE) (© 2026 Cenius AI) — free for personal and commercial use. The Cenius name/logo are trademarks (see NOTICE).

**Need a customized version?** [Remix this app on cenius.ai](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala) — modifications made on the platform come with **full rebrand & relicense rights** over your derivative.

## Built with cenius.ai

This entire application — code, design, seeded demo data — was generated on **[cenius.ai](https://cenius.ai)** from a plain-English description.

- 🚀 [Build your own app on cenius.ai](https://cenius.ai)
- 🎛️ [Remix Peak Coffee Roaster E-Commerce Storefront on the marketplace](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala) — open it in a workspace, prompt for changes, and ship your own version.

More open-source apps: [the Cenius-ai catalog](https://github.com/Cenius-ai) · [showcase index](https://github.com/Cenius-ai/showcase)
