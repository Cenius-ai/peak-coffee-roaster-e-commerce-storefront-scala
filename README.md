# Peak Coffee Roaster E-Commerce Storefront — complete Scala e-commerce storefront example app

**Peak Coffee Roaster E-Commerce Storefront** is Apache-2.0-licensed and fully open-source: a e-commerce storefront written in Scala that you can run, modify, and ship commercially without restrictions. Peak is a modern, responsive e-commerce storefront for a coffee roastery, built with Play Framework (Scala). Grab Peak Coffee Roaster E-Commerce Storefront from this repo and self-host it, or [remix it on cenius.ai](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala) — the platform grants full rebrand rights on every change.


[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE) ![Stack](https://img.shields.io/badge/Stack-Scala-3b82f6) [![Built with cenius.ai](https://img.shields.io/badge/Built%20with-cenius.ai-8b5cf6)](https://cenius.ai)

[![Open in cenius.ai](https://img.shields.io/badge/▶%20Open%20%26%20edit%20in-cenius.ai-8b5cf6?style=for-the-badge)](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala)

> **▶ [Open & edit in cenius.ai](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala)** — one click to an editable workspace: describe changes in plain English, get an instant preview, one-click deploy and host. Modifications made on the platform come with full rebrand & relicense rights.

_Local clone? See [Quick start](#quick-start) below. cenius.ai is the zero-setup path._

## Demo

![Peak Coffee Roaster E-Commerce Storefront — e-commerce storefront](.github/media/poster.png)

![Peak Coffee Roaster E-Commerce Storefront demo — e-commerce storefront built with Scala](.github/media/hero_flagship.gif)

▶ **[Full demo walkthrough](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala)** — watch it on the project page · [download MP4](.github/media/demo.mp4)

## Screenshots

<img src=".github/media/shot-1.png" width="32%" alt="Peak Coffee Roaster E-Commerce Storefront e-commerce storefront screenshot 1"/> <img src=".github/media/shot-2.png" width="32%" alt="Peak Coffee Roaster E-Commerce Storefront e-commerce storefront screenshot 2"/> <img src=".github/media/shot-3.png" width="32%" alt="Peak Coffee Roaster E-Commerce Storefront e-commerce storefront screenshot 3"/>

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

## Features

- Product Browsing
- Shopping Cart Management
- Guest Checkout
- Responsive Design with Theme Toggle
- Seeded Demo Coffee Data
- Order Confirmation

## Architecture

A self-contained Scala project (85 files): top-level directories include `app/`, `conf/`, `data/`, `project/`, `public/`. One command (`./install.sh`) covers dependency setup and demo-data seeding. Step-by-step setup guide: [`INSTALL.md`](INSTALL.md).

## FAQ

### How do I run Peak Coffee Roaster E-Commerce Storefront on my own server?

Clone this repository and run `./install.sh`, then start the app as described in [`INSTALL.md`](INSTALL.md). Peak Coffee Roaster E-Commerce Storefront is fully self-hostable — no external services are required to try it.

### What technologies are in Peak Coffee Roaster E-Commerce Storefront's stack?

The app is built with Scala. What you see in this repo is the full production source, demo data included. Highlights include product Browsing.

### How do I make Peak Coffee Roaster E-Commerce Storefront my own brand?

Yes. The MIT license lets you remove the original branding and ship under your own name. For a guided approach, [remix it on cenius.ai](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala): you get a fresh build with full rebrand and relicense rights.

### Can I build a business on Peak Coffee Roaster E-Commerce Storefront?

Yes. The code is Apache-2.0-licensed — use it, modify it, and ship it commercially. See [LICENSE](LICENSE).

### What if I want to add features to Peak Coffee Roaster E-Commerce Storefront without coding?

The easiest route: [visit the project on cenius.ai](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala), tell the platform what to change, and collect the updated build. No source-editing needed.

## License & rebranding

Released under the [Apache License 2.0](LICENSE) (© 2026 Cenius AI) — free for personal and commercial use. The Cenius name/logo are trademarks (see NOTICE).

**Need a customized version?** [Remix this app on cenius.ai](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala) — modifications made on the platform come with **full rebrand & relicense rights** over your derivative.

## Built with cenius.ai

This entire application — code, design, seeded demo data — was generated on **[cenius.ai](https://cenius.ai)** from a plain-English description.

- 🚀 [Build your own app on cenius.ai](https://cenius.ai)
- 🎛️ [Remix Peak Coffee Roaster E-Commerce Storefront on the marketplace](https://cenius.ai/marketplace/p/peak-coffee-roaster-e-commerce-storefront?ref=gh&utm_campaign=peak-coffee-roaster-e-commerce-storefront-scala) — open it in a workspace, prompt for changes, and ship your own version.

More open-source apps: [the Cenius-ai catalog](https://github.com/Cenius-ai) · [showcase index](https://github.com/Cenius-ai/showcase)
