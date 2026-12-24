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

| Home | Discover | Trending |
|:---:|:---:|:---:|
| <img src="screenshots/home.jpg" width="240" alt="Home"/> | <img src="screenshots/discover.jpg" width="240" alt="Discover"/> | <img src="screenshots/trending.jpg" width="240" alt="Trending"/> |
| **Details** | **Search** | **Library** |
| <img src="screenshots/details.jpg" width="240" alt="Details"/> | <img src="screenshots/search.jpg" width="240" alt="Search"/> | <img src="screenshots/library.jpg" width="240" alt="Library"/> |

## Build from source

Requirements: JDK 17 or newer, Android SDK (compileSdk 36, targetSdk 35, minSdk 26).

```bash
./gradlew assembleDebug     # debug APK -> app/build/outputs/apk/debug/
./gradlew assembleRelease   # release APK -> app/build/outputs/apk/release/
```

### Optional API keys

Create `local.properties` in the project root (it is gitignored and never committed):

```properties
sdk.dir=C\:\\path\\to\\Android\\Sdk
# Optional integrations — leave unset to disable the corresponding feature
SUBDL_API_KEY=
TRAKT_CLIENT_ID=
TRAKT_CLIENT_SECRET=
SIMKL_CLIENT_ID=
TMDB_API_KEY=
FREEKZ_KEY_TOKEN=
SUPABASE_URL=
SUPABASE_ANON_KEY=
GOOGLE_WEB_CLIENT_ID=
GIFT_RECEIPT_PUBLIC_KEY=
GIFT_WORKER_BASE_URL=
STATIC_CATALOG_BASE_URL=
IS_SIDELOAD_BUILD=true
```

The app compiles without any of these; features with missing keys simply stay dormant.

### Release signing

`release` currently signs with the debug keystore so a sideload build works out of the box. For a production-signed build, add your own keystore in `app/build.gradle.kts` and keep it out of git.

## Project layout

- `app/` — UI, activities, Compose screens, settings, player
- `core/` — data, network, sync, catalog, storage and parsing modules
- `gradle/` — version catalog and wrapper

## Privacy

See [PRIVACY.md](PRIVACY.md). Blaze stores watch history and preferences on-device; optional third-party sync talks directly to the provider's API.

## Disclaimer

Blaze is a media discovery and tracking app. It does not host, store or distribute media files. Blaze uses Trakt, Simkl and TMDB metadata services but is not endorsed or certified by them.
