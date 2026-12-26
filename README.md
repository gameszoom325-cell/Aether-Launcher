# Aether Launcher

Calm, one-handed, open-source Android launcher engineered for **fast startup**, **low RAM usage (50–80 MB idle PSS target)**, **120Hz smooth scrolling**, and **zero tracking**.

> [!NOTE]
> **Status:** **`v0.1.1`** — Customizable UI-independent wallpaper system (gallery import, scaling/zoom/positioning, contrast-aware scrim), modular toggleable visual effects, refined hero animated clock, and wave-magnified A–Z drawer rail. Live Android 16 (`Pixel_8_API_36`) captures are under [`screenshots/live/`](screenshots/live).

## Build Progress

- [x] **Phase 0:** Multi-module scaffold, AGP `9.5.3` / Gradle `9.9.4`, Stitch tokens, R8 full mode, GitHub CI & Release workflows
- [x] **Phase 1:** Core Data & System Engine (`LauncherApps` multi-profile incremental sync, two-layer Icon Engine, offline fuzzy search + Quick Calc, Room v2 + `MIGRATION_1_2`, DataStore, versioned JSON backup)
- [x] **Phase 2:** Stitch Design System (bundled Red Hat Display / Commissioner / Red Hat Mono fonts, Obsidian Ridge & Swiss Paper palettes, 13 minimal icons, extracted wallpaper, reusable Compose components & previews)
- [x] **Phase 3:** Home Screen, Drag-to-Reorder Favorites, App Drawer + A–Z Rail, Bottom Search + Quick Calc, Folder Sheet (`screenshots/live/`)
- [x] **Phase 4:** Onboarding (`ROLE_HOME`), Optional Notification Dots, Settings Hub, Theme/Wallpaper/Gestures/Backup UI, hidden Debug Diagnostics (`v0.1.0-alpha`)
- [x] **v0.1.1 Redesign:** Independent customizable wallpaper engine (gallery import, scaling/crop/position, scrim tone/vignette), toggleable effects layer, hero animated clock, and wave A–Z rail
- [ ] **Phase 5:** Baseline Profiles, Macrobenchmark, Release PSS & 120Hz tuning (`v1.0.0`)

---

## Design Previews (Stitch UI Reference)

| Home Screen | App Drawer | Search & Quick Calc | Folder View |
|---|---|---|---|
| ![Home Screen](screenshots/home_screen.png) | ![App Drawer](screenshots/app_drawer.png) | ![Search](screenshots/search.png) | ![Folder View](screenshots/folder_view.png) |

| Widgets | Settings | Theme Picker | Icon Pack Manager |
|---|---|---|---|
| ![Widgets](screenshots/widgets.png) | ![Settings](screenshots/settings.png) | ![Theme Picker](screenshots/theme_picker.png) | ![Icon Pack Manager](screenshots/icon_pack_manager.png) |

---

## Key Features (Planned & Phased)

- **One-handed home screen** — Clock & glance context anchored high; essential favorites and search pill anchored in the lower thumb zone.
- **Alphabet-rail app drawer** — Recent apps row, pinned section, A–Z touch rail with haptic feedback, hidden apps vault, and full Work Profile support via `LauncherApps`.
- **Instant in-memory search** — Unicode-normalized fuzzy ranking (zero SQLite per keystroke), pure-Kotlin Quick Calc, app shortcuts, and settings deep links.
- **Minimal folders & inline notification previews** — Bottom-anchored 3-column folder sheets and opt-in `NotificationListenerService` dots/previews.
- **Offline-first privacy** — **No `INTERNET` permission** in the core launcher. Weather stays offline/disabled in MVP and is architected as a pluggable optional module.
- **Obsidian Neutral & Swiss Paper themes** — Exact Material 3 dark/light palettes with *Aether Monochrome* and *System Adaptive* icons in MVP (external icon packs in `v1.1`).
- **Local JSON backup & restore** — Crash-safe versioned snapshots via Android Storage Access Framework (SAF).

---

## Performance Goals

| Metric | Target |
|---|---|
| Idle RAM (PSS) | **50–80 MB** (stretch < 55 MB) |
| Cold Start (TTID) | **< 250 ms** mid-range / **< 150 ms** flagship |
| Frame Pacing | **120Hz sustained** (< 1% janky frames) |
| Background Drain | **< 1% / day idle** (zero polling / zero wake locks) |
| Release APK | **< 10 MB** (R8 full mode + resource shrinking) |

---

## Tech Stack

- **Kotlin** + **AGP 9.x** + **Gradle 9.9** (Version Catalog `gradle/libs.versions.toml`)
- **Jetpack Compose** + **Material 3** (`compose_compiler_config.conf` stability rules)
- **Dagger Hilt** (with KSP — zero KAPT, zero runtime reflection)
- **Room** (exported schemas, WAL checkpointing) + **Preferences DataStore**
- **Baseline Profiles** + **Macrobenchmark** + **R8 Full Mode**
- **Android API:** `minSdk = 29`, `targetSdk = 36`, `compileSdk = 37`

---

## Installation

Pre-built APKs are published on the [GitHub Releases](../../releases) page once `v0.1.0`+ releases are tagged:

1. Download the latest `Aether-Launcher-vX.Y.Z-release.apk` (or debug APK for testing).
2. Install on Android 10+ (API 29+).
3. Open **Aether** → confirm **Default home app** (`ROLE_HOME`).

---

## Building Locally

See [docs/build.md](docs/build.md) for full details, SDK setup, and release signing.

```bash
# Build debug APK
./gradlew assembleDebug

# Build R8-optimized release APK (unsigned unless signing env vars are set)
./gradlew assembleRelease

# Run pure-JVM unit tests
./gradlew testDebugUnitTest

# Run Android lint checks
./gradlew lintDebug
```

---

## Documentation

- [Architecture](docs/architecture.md)
- [Feature & Module Roadmap](docs/roadmap.md)
- [Performance & Profiling Notes](docs/performance.md)
- [Build & Release Guide](docs/build.md)
- [Contributing Guide](CONTRIBUTING.md)
- [Changelog](CHANGELOG.md)

---

## Roadmap Snapshot

- **MVP (`v0.1` → `v1.0`):** Core launcher shell, app discovery, home screen, drawer + A–Z rail, search + Quick Calc, folders, notification dots, settings, theme/wallpaper/scrim, gestures, backup/restore, Baseline Profiles.
- **Advanced (`v1.1` → `v1.5`):** External `appfilter.xml` icon packs, `AppWidgetHost` + Focus/RAM/Calendar widgets, `MediaSession` bar, inline notification reply, optional double-tap lock `AccessibilityService`.
- **Future (`v2.0+`):** Optional weather module, biometric hidden-apps vault, scheduled focus modes, foldable/tablet adaptive layout.

---

## Credits & Inspirations

Aether Launcher is an **original implementation** inspired by architectural principles from:
- [Lawnchair Launcher](https://github.com/LawnchairLauncher/lawnchair) — Room/WAL backups, Compose stability configs, Baseline Profiles.
- [KISS Launcher](https://github.com/Neamar/KISS) — Fast in-memory normalized search & minimal resource footprint.
- [Android Launcher3 (AOSP)](https://android.googlesource.com/platform/packages/apps/Launcher3/) — Official `ROLE_HOME`, `LauncherApps`, `AppWidgetHost`, and lifecycle best practices.
- [Neo / Omega Launcher](https://github.com/NeoApplications/Neo-Launcher) — Theme/icon-pack abstraction and snapshot backup design.
- **Niagara Launcher** — Calm, one-handed vertical thumb-zone interaction philosophy.

No code was copied from those projects.

---

## License

Licensed under the [Apache License 2.0](LICENSE). Copyright © 2026 Ayush Singh.
