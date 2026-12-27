# Aether Launcher

Calm, one-handed, open-source Android launcher engineered for **fast startup**, **low RAM usage**, **smooth 60–120Hz scrolling**, **deep personalization**, and **zero tracking**.

> [!NOTE]
> **Status:** **`v2.1.0` — Minimal Monochrome, Appearance Studio & Battery Overhaul** (`versionCode = 6`, `app.aether.launcher`).
> Supports **Android 10+ (`minSdk = 29`)** through **`targetSdk = 36` / `compileSdk = 37.1`**.

---

## Key Features

- **Minimal Monochrome Design System** — Pure black (`#000000`) OLED dark & pure white (`#FFFFFF`) light themes, subtle 1 px structural hairlines (`#262626` / `#E5E5E5`), high-contrast monochrome tones (`Monochrome`, `Ash`, `Graphite`, `Slate`), zero idle infinite animation loops, and **29 unified 1.75 px stroke vector icons**.
- **Manually Customizable Home Screen** — Clean fresh-install state (never auto-populated), explicit **`Edit Home Screen`** mode (`Add App`, `Done`, drag-and-drop + `↑`/`↓` reorder + `✕` remove without uninstalling), searchable **`Add to Home`** sheet toggling all non-hidden apps, configurable hero clock (`Inline`, `Stacked`, `Minimal`), date formats, optional widget strip, and `List` or `3–5` column `Grid` layout.
- **Unified Appearance Studio** — Live preview (`Home` / `Drawer` / `Both`), **7 genuinely distinct icon styles** (`Default Android`, `Monochrome`, `Outline`, `Filled`, `Geometric` monogram tiles, `Line-Art` Sobel contours, `Adaptive`), **4 icon shapes** (`Squircle`, `Rounded`, `Circle`, `Sharp`), independent **Font Roles** (`Global`, `Clock`, `Headings`, `UI Text`), `Regular` / `Medium` / `SemiBold` / `Bold` weights, draft-buffered size/spacing sliders, and one-tap **Reset to Default**.
- **Alphabet-Rail App Drawer & Instant Search** — Fast `List` or `3–5` column `Grid`, sort modes (`A–Z`, `Recently Used`, `Recent`, `Custom`, `Z–A`), offline categorization, wave-magnified A–Z rail with cancelled stale scroll jobs, Hidden Apps Vault, multi-profile support via `LauncherApps`, Unicode-normalized fuzzy search, and Quick Calc.
- **Fonts & Typography Studio** — **22 built-in / system fonts** (including `Roboto`, `Plus Jakarta Sans`, `Outfit`, `Space Grotesk`, `Satoshi`, `JetBrains Mono`), **17 on-demand SIL OFL 1.1 Google Fonts** (including `Inter`, `Manrope`, `Montserrat`, `Poppins`, `DM Sans`, `Urbanist`, `IBM Plex Sans`, `IBM Plex Mono`, `Space Mono`), custom `.TTF`/`.OTF` importing via `OpenDocument`, and HTTPS-enforced download validation.
- **Reliable Wallpapers & Gallery** — **Pure Black / White** default, single-read Photo Picker URI staging + `ImageDecoder` (API 29+) with `BitmapFactory` + EXIF fallback, **My Wallpapers** library (`360 px` cached thumbnails), separate Home & Drawer configs, full-screen preview with **`Apply Wallpaper`**, crop/zoom/pan, **off-thread pre-blurred static gallery wallpapers** (no per-frame GPU blur), dimming, opacity, and safe `rememberSaveable` state across picker recreation.
- **Real Android Icon Pack Support & Overrides** — Detects ADW, Nova, Apex, and Lawnchair icon packs via `appfilter.xml`, live previews, per-app overrides, and one-tap restore defaults.
- **Gestures, Motion & Accessibility** — 8 configurable Home gestures with edge guards (`72 dp` top / `88 dp` bottom / `36 dp` side), `AnimationIntensity` synced to OS `ANIMATOR_DURATION_SCALE`, TalkBack `customActions`, 48 dp touch targets, and unified haptics.
- **Battery-First Architecture** — Zero foreground services, zero `WorkManager`/`AlarmManager`/`WakeLock`/polling, zero third-party analytics/ad SDKs, 350 ms coalesced notification listener IPC, 200 ms batched package sync transactions, signature-guarded search index rebuilds, memoized DataStore parsing, draft-buffered sliders, bounded LRU caches, and `onTrimMemory` cleanup.
- **Safe Backup & Restore** — Versioned local JSON snapshots via Android SAF with safe validation and confirmation before overwriting existing settings.

---

## Permissions & Privacy

| Permission | Purpose |
|---|---|
| `QUERY_ALL_PACKAGES` | Required by Android launchers to list installed launchable apps and detect icon packs |
| `INTERNET` | Declared **strictly** for user-initiated HTTPS downloads of Google Fonts / OFL typefaces (zero telemetry, zero tracking, zero background traffic) |
| `BIND_NOTIFICATION_LISTENER_SERVICE` | Optional user-granted service for in-memory notification dots only (never persisted) |

**Zero storage permissions** (wallpapers use Android Photo Picker / SAF; custom fonts and backups use Android `OpenDocument` / `CreateDocument`). See [Privacy Policy](docs/privacy-policy.md) and [Play Store Compliance](docs/play-store-compliance.md).

---

## Design Previews (Previous Reference)

| Home Screen | App Drawer | Search & Quick Calc | Folder View |
|---|---|---|---|
| ![Home Screen](screenshots/home_screen.png) | ![App Drawer](screenshots/app_drawer.png) | ![Search](screenshots/search.png) | ![Folder View](screenshots/folder_view.png) |

| Widgets | Settings | Theme Picker | Icon Pack Manager |
|---|---|---|---|
| ![Widgets](screenshots/widgets.png) | ![Settings](screenshots/settings.png) | ![Theme Picker](screenshots/theme_picker.png) | ![Icon Pack Manager](screenshots/icon_pack_manager.png) |

---

## Installation

1. Download the latest release APK (`Aether-Launcher-v2.1.0-release.apk` or unsigned release / debug APK) from the [GitHub Releases](https://github.com/gameszoom325-cell/Aether-Launcher/releases) page.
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

- **Current Version:** `2.1.0` (`versionCode = 6`)
- **Application ID:** `app.aether.launcher`
- **Minimum Android:** Android 10 (API 29)
- **Target / Compile SDK:** `targetSdk = 36`, `compileSdk = 37` (`minorApiLevel = 1`)
- **Optimization:** R8 full mode + resource shrinking, Compose stability config, bounded LRU caches, `onTrimMemory` trimming

---

## Known Limitations

- **Notification shade / Quick Settings gestures:** Restricted hidden `StatusBarManager` (`@PrivateApi`) reflection was removed for Android compatibility and Google Play compliance; gestures display a brief hint to swipe down from the system status bar.
- **Non-gallery live wallpaper blur:** Static gallery wallpapers are pre-blurred off-thread on all Android versions; optional procedural preset blur uses Compose `Modifier.blur` (Android 12+ / API 31+).
- **Unsigned CI/local release builds:** Configure `AETHER_KEYSTORE_BASE64`, `AETHER_KEYSTORE_PASSWORD`, `AETHER_KEY_ALIAS`, and `AETHER_KEY_PASSWORD` secrets in GitHub Actions (or local `keystore.properties`) to produce signed APKs/AABs.
- **Physical device QA:** Automated verification covers JVM unit tests, Android lint, and R8 release compilation/packaging; live CPU, RAM, frame-pacing, thermal, and battery profiling should be confirmed on target Android hardware using `adb dumpsys`.

---

## Documentation & Links

- [Architecture](docs/architecture.md)
- [Performance & Profiling Notes](docs/performance.md)
- [Privacy Policy](docs/privacy-policy.md)
- [Play Store Compliance](docs/play-store-compliance.md)
- [Build & Release Guide](docs/build.md)
- [Changelog](CHANGELOG.md)
- [Release Notes (v2.1.0)](docs/release-notes/v2.1.0.md)
- [Release Notes (v2.0.0)](docs/release-notes/v2.0.0.md)
- [Contributing Guide](CONTRIBUTING.md)

## License

Licensed under the [Apache License 2.0](LICENSE). Copyright © 2026 Ayush Singh.
