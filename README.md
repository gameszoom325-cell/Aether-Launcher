# Aether Launcher

Calm, one-handed, open-source Android launcher engineered for **fast startup**, **low RAM usage**, **smooth 60–120Hz scrolling**, **deep personalization**, and **zero tracking**.

> [!NOTE]
> **Status:** **`v1.0.0` — Stable Release** (`versionCode = 4`, `app.aether.launcher`).
> Supports **Android 10+ (`minSdk = 29`)** through **`targetSdk = 36` / `compileSdk = 37.1`**.

---

## Key Features

- **One-Handed Home Screen** — Configurable hero clock (`Inline`, `Stacked`, `Minimal`), adjustable clock size (`75%–140%`), date display formats (`Short`, `Full`, `Numeric`, `Hidden`), `List` or `3–5` column `Grid` layouts, adjustable icon size/spacing, label visibility, custom icon labels, optional compact widget strip (`Hidden`, `Above Apps`, `Bottom Bar`), and drag-to-reorder favorites.
- **Alphabet-Rail App Drawer** — Fast `List` or `3–5` column `Grid`, sort modes (`A–Z`, `Recent`, `Z–A`), optional Recent & Favorites sections, wave-magnified A–Z touch rail with haptic ticks, floating letter indicator, Hidden Apps Vault, and multi-profile / Work Profile support via `LauncherApps`.
- **Instant In-Memory Search** — Unicode-normalized fuzzy ranking (ASCII fast path, zero SQLite per keystroke), pure-Kotlin Quick Calc, local recent search history (max 8), and Settings shortcuts.
- **Folders & App Management** — Bottom-anchored folder sheet with create, rename, delete, add/remove, **reorder apps inside folders**, customizable folder appearance (`Squircle`, `Pill`, `Minimal`), real folder icon previews (`2×2 Grid`, `Stack`, `Letter`), plus a dedicated **App Management** screen for restoring hidden apps, pinning favorites, and custom app labels.
- **Real Android Icon Pack Support** — Detects installed ADW, Nova, Apex, and Lawnchair compatible icon packs via `appfilter.xml`, shows live icon previews, applies packs globally, supports **individual per-app icon overrides**, and offers one-tap reset to defaults.
- **Fonts & Typography Studio** — **Browse / Installed / Custom** tabs with 14 bundled OFL/ITF-FFL fonts (real OpenType variable weight axes for `Regular`, `Medium`, `SemiBold`, `Bold`), 12 on-demand downloadable SIL OFL 1.1 Google Fonts with progress & retry, custom `.TTF`/`.OTF` importing via `OpenDocument`, rename dialog, active-font delete guard, global or clock-only scope, and a 6-element live preview modal.
- **Wallpapers & Appearance Gallery** — **My Wallpapers** library (`360 px` cached JPEG thumbnails + legacy migration), **Recent Wallpapers**, separate **Home Screen** & **App Drawer** configs, native Android **Photo Picker** (JPG, JPEG, PNG, WebP — **zero storage permissions**), full-screen preview with **Apply to Home / Drawer / Both**, `Center Crop`/`Fit`/`Fill Width`, pinch-to-zoom & drag-to-pan, double-tap center, `Dim`/`Blur` (GPU `Modifier.blur` on Android 12+)/`Opacity`/overlay tint sliders, and automatic vibrancy-weighted HSV accent color extraction.
- **Themes & Visual Effects** — Midnight Navy (Dark) & Polar Mist (Light) themes with dynamic accent palettes, **Match wallpaper colors**, and independent toggleable effects (star particles, twinkling, glow halos, clock animations, list animations, ambient wash).
- **Gestures & Haptics** — Dedicated **Gestures** studio with explicit action pickers for `Swipe up`, `Swipe down`, `Double tap`, `Swipe right`, `Pinch in`, `Long press`, and `Two-finger tap` (`Open Drawer`, `Notifications`, `Quick Settings`, `Search`, `Widgets`, `Settings`, `Launch selected app`), plus 32 dp top/bottom edge guards to avoid system gesture conflicts.
- **Safe Backup & Restore** — Versioned local JSON snapshots via Android SAF covering settings, fonts, icon packs/overrides, custom labels, home layout, folders, gestures, and wallpaper preferences. Validates bounds/NaN safely and **always requires user confirmation** before overwriting existing settings.

---

## Permissions & Privacy

| Permission | Purpose |
|---|---|
| `QUERY_ALL_PACKAGES` | Required by Android launchers to list installed launchable apps and detect icon packs |
| `INTERNET` | Declared **strictly** for user-initiated HTTPS downloads of Google Fonts / OFL typefaces (zero telemetry, zero tracking, zero background traffic) |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Optional user-granted service for in-memory notification dots only (never persisted) |

**Zero storage permissions** (wallpapers use Android Photo Picker / SAF; custom fonts and backups use Android `OpenDocument` / `CreateDocument`).

---

## Design Previews (Stitch UI Reference)

| Home Screen | App Drawer | Search & Quick Calc | Folder View |
|---|---|---|---|
| ![Home Screen](screenshots/home_screen.png) | ![App Drawer](screenshots/app_drawer.png) | ![Search](screenshots/search.png) | ![Folder View](screenshots/folder_view.png) |

| Widgets | Settings | Theme Picker | Icon Pack Manager |
|---|---|---|---|
| ![Widgets](screenshots/widgets.png) | ![Settings](screenshots/settings.png) | ![Theme Picker](screenshots/theme_picker.png) | ![Icon Pack Manager](screenshots/icon_pack_manager.png) |

---

## Installation

1. Download the latest release APK (`Aether-Launcher-v1.0.0-release.apk` or `Aether-Launcher-v1.0.0-release-unsigned.apk` / debug APK) from the [GitHub Releases](https://github.com/gameszoom325-cell/Aether-Launcher/releases) page.
2. Install on **Android 10+ (API 29+)**.
3. Open **Aether** → follow the onboarding prompt to set **Aether** as your default home app (`ROLE_HOME`).
4. Optionally verify integrity using the attached `SHA256SUMS.txt`.

---

## Building Locally

See [docs/build.md](docs/build.md) for SDK setup and release signing instructions.

```bash
# Run pure-JVM unit tests
./gradlew :core:domain:test

# Run Android lint checks
./gradlew :app:lintDebug

# Build debug APK
./gradlew assembleDebug

# Build R8-optimized release APK & AAB (unsigned unless signing env vars are set)
./gradlew assembleRelease bundleRelease
```

---

## Version & Compatibility

- **Current Version:** `1.0.0` (`versionCode = 4`)
- **Application ID:** `app.aether.launcher`
- **Minimum Android:** Android 10 (API 29)
- **Target / Compile SDK:** `targetSdk = 36`, `compileSdk = 37` (`minorApiLevel = 1`)
- **Optimization:** R8 full mode + resource shrinking, Compose stability config, bounded LRU caches, `onTrimMemory` trimming

---

## Known Limitations

- **Hardware live wallpaper blur:** Uses Compose `Modifier.blur`, supported natively on **Android 12+ (API 31+)**; gracefully becomes a no-op on Android 10–11.
- **Quick Settings expansion:** Uses `StatusBarManager.expandSettingsPanel` where permitted by the OS/OEM, falling back safely to the notification shade.
- **Unsigned CI/local release builds:** Configure `AETHER_KEYSTORE_BASE64`, `AETHER_KEYSTORE_PASSWORD`, `AETHER_KEY_ALIAS`, and `AETHER_KEY_PASSWORD` secrets in GitHub Actions (or local `keystore.properties`) to produce signed APKs/AABs.
- **Physical device QA:** Release artifacts are verified via automated JVM unit tests, Android lint, R8 release compilation, and `aapt2` inspection; on-device manual verification is recommended on target hardware before broad distribution.

---

## Documentation & Links

- [Architecture](docs/architecture.md)
- [Performance & Profiling Notes](docs/performance.md)
- [Build & Release Guide](docs/build.md)
- [Changelog](CHANGELOG.md)
- [Release Notes (v1.0.0)](docs/release-notes/v1.0.0.md)
- [Contributing Guide](CONTRIBUTING.md)

## License

Licensed under the [Apache License 2.0](LICENSE). Copyright © 2026 Ayush Singh.
