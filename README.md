# Blaze

A personal Android media tracker — movies, TV series and anime — built with Kotlin and Jetpack Compose. Liquid/frosted obsidian glass UI, minimal clutter, and local-first data.

Maintained by **Abinav B** · Instagram: [@abinavh.b](https://www.instagram.com/abinavh.b/)

## Features

- **Editorial home** — hero carousel, continue-tracking rail, Top 10 and regional filters
- **Discovery** — seasonal and mood-based browsing across movies, series and anime
- **Search** — instant title search with genre and year filters
- **Details** — ratings, cast, episode guides, related titles and trailers
- **Library & lists** — watchlist, custom lists, progress tracking, multi-profile with PIN lock and Kid-Safe mode
- **Sync** — optional cloud account sync plus two-way Trakt.tv and Simkl tracking
- **Localization** — English, Hindi, Spanish, Portuguese (BR), Arabic (RTL), French, Indonesian, Turkish
- **Personalization** — glass style options, launcher icon choices, motion preferences

## Screenshots

| Home | Library | Search |
|:---:|:---:|:---:|
| <img src="screenshots/home.jpg" width="240" alt="Home"/> | <img src="screenshots/library.jpg" width="240" alt="Library"/> | <img src="screenshots/search.jpg" width="240" alt="Search"/> |
| **Trending** | **Details** | **Discover** |
| <img src="screenshots/trending.jpg" width="240" alt="Trending"/> | <img src="screenshots/details.jpg" width="240" alt="Details"/> | <img src="screenshots/discover.jpg" width="240" alt="Discover"/> |

## Project layout

- `app/` — UI, activities, Compose screens, settings, player
- `core/` — data, network, sync, catalog, storage and parsing modules
- `gradle/` — version catalog and wrapper

## Privacy

See [PRIVACY.md](PRIVACY.md). Blaze stores watch history and preferences on-device; optional third-party sync talks directly to the provider's API.

## Disclaimer

Blaze is a media discovery and tracking app. It does not host, store or distribute media files. Blaze uses Trakt, Simkl and TMDB metadata services but is not endorsed or certified by them.
