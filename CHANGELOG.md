# Changelog

All notable changes to Aether Launcher are documented in this file.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.0.0] - 2026-12-26 (Stable Release)

### Added
- **Rebuilt Core UI & Navigation:** OLED design system (`#08090B` / `#101214` / `#22252A` / `#2563EB`) across Home, App Drawer, Folder Sheet, App Context Menu, Hidden Vault, Search, Widgets, Onboarding, and the Settings hub (`Typography`, `Iconography`, `Wallpaper & OLED`, `Focus & Profiles`).
- **Aether Now & Profiles:** Dynamic single-slot Aether Now readout (collapses when `Idle`), `Home` / `Work` / `Sleep` / `Travel` profiles, distraction-free Home filtering, monochrome mode, and a focus countdown timer (`25m` / `45m` / `60m` / `90m`).
- **Icon Pack & Typography Engines:** 10 lazy-loaded open-source SVG icon packs (`lucide`, `tabler`, `phosphor`, `heroicons`, `remix`, `feather`, `bootstrap`, `iconoir`, `fluent`, `mdi`) with 6×6 live preview, `.zip` import, auto-recolor, and per-app overrides; 19 bundled fonts + `.ttf`/`.otf`/`.woff2` import + independent Clock Typeface selector.
- **Smart Widgets & Live Weather:** Dot-matrix snap canvas (`Snap 4×4` / `Free Grid`), resize/reorder/remove controls, minute-aligned clock, and real Open-Meteo weather (GPS or manual city, zero fabricated data).
- **Universal Search & Commands:** Fuzzy search with highlighted matches, safe inline Quick Calc, quick commands (`focus 45`, `work`, `sleep`, `travel`, `vault`, `oled on`, `light`, `widgets`, `drawer`, `settings`), recent history, and copy-for-web-search fallback.

### Changed
- **CI & Release Workflows:** Replaced stale Gradle CI/release workflows with Node 22 + TypeScript + unit test + Vite build pipelines (`.github/workflows/ci.yml`, `.github/workflows/release.yml`).
- **Repository Hygiene:** Hardened `.gitignore` for `node_modules/`, `dist/`, `.env*`, `.aistudio/`, `.playwright-cli/`, and IDE files; updated `README.md` and `docs/release-notes/v1.0.0.md`.
- **Versioning:** Unified version badge in Settings header to `APP_VERSION` (`v1.0.0`).

### Fixed
- Removed fabricated fallback data (`88%` battery, placeholder commute ETA, sample track title, placeholder calendar event).
- Hardened `backupCodec.ts` with numeric clamping for `fontScale`, `fontLetterSpacingEm`, `fontLineHeight`, and `focusDurationMinutes`.
- Fixed wallpaper preview clock overlay positioning and hairline divider contrast (`divide-[var(--aether-border)]`).
- Updated `VisualEffectsPane` labels to match the calm minimal design system.

## [0.2.0] - 2026-12-26

### Added
- **Home Screen & App Drawer Customization (Phase 3):** Clock styles (`Inline`, `Stacked`, `Minimal`), Home/Drawer `List` or `Grid` (`3–5` columns), icon size (`32–56 dp`), row spacing (`0–12 dp`), label visibility toggles, Drawer sort modes (`A–Z`, `Recent`, `Z–A`), optional Recent & Favorites sections, folder styles (`Squircle`, `Pill`, `Minimal`), local recent search history (max 8), direct **Add to Home** picker, full long-press menus (including Uninstall), and edge-guarded gesture bindings.
- **Fonts & Typography Studio (Phase 4):** **Browse / Installed / Custom** tabs, 14 bundled OFL/ITF-FFL fonts with real variable weight axes (`Regular`, `Medium`, `SemiBold`, `Bold`), 12 on-demand downloadable Google Fonts with live progress/retry, custom `.TTF`/`.OTF` import via `OpenDocument`, rename dialog, active-font delete guard, and 6-element live Font Preview modal.
- **Wallpapers & Appearance Gallery (Phase 5):** **My Wallpapers** library with cached `360 px` thumbnails and legacy migration, **Recent Wallpapers**, separate Home/Drawer configs, native Android Photo Picker (JPG/JPEG/PNG/WebP, zero storage permissions), full-screen preview with **Home / Drawer / Both** apply targets, `Zoom`/`Pos X`/`Pos Y`/`Dim`/`Blur` (API 31+ GPU `Modifier.blur`)/`Opacity`/tint controls, and automatic vibrancy-weighted HSV accent color extraction.

### Changed
- **Performance Optimization (Phase 1):** Offloaded notification listener Binder IPC, deduplicated badges and icon loads, optimized search normalization with ASCII fast path, removed `BoxWithConstraints` from `WallpaperLayer`, deferred `Canvas` particle reads, and wired `onTrimMemory` to icon, wallpaper, library, and font caches.
- **Aether Aurora Visual Redesign (Phase 2):** Deep navy canvas with dynamic electric blue, indigo, violet, cyan, and lavender accents; removed legacy boxed card layouts and harsh borders; fixed Search Light Mode contrast; added GPU press-scale feedback.
- **Privacy Disclosure:** Updated Settings & About text transparently (`INTERNET` declared strictly for user-initiated font downloads; zero telemetry or background network calls).
- **Versioning:** Bumped `appVersionName` to `0.2.0` and `appVersionCode` to `3` (preserving published `v0.1.1`).

### Fixed
- Hardened `BackupCodec` with `safeClamp` finite float guards and Phase 5 `wallpaperBlurDp`, `wallpaperOpacity`, and `recentWallpaperIds` sanitization (+ unit test coverage).
- Replaced static violet gradient on Home App Drawer button with dynamic `accentSecondary` for wallpaper-derived accent consistency.
- Rethrew coroutine `CancellationException` inside `FontLibraryManager` and `WallpaperLibraryManager` so cancelled downloads/imports propagate cleanly.

## [0.1.1] - 2026-12-26

### Added
- **Customizable Wallpaper System (UI-Independent):**
  - Zero-permission gallery wallpaper import via Android Photo Picker (`PickVisualMedia`) with `OpenDocument` fallback.
  - Internal app-private wallpaper persistence (`WallpaperStorageManager`) with safe downsampling and EXIF orientation rotation so selected wallpapers survive launcher restarts.
  - Independent scaling modes (`Crop`, `Fit`, `Width`), zoom (`1.0x–3.0x`), horizontal/vertical position sliders, quick alignment anchors (`Top`, `Center`, `Bottom`), and live pinch-to-zoom / drag-to-pan preview inside `WallpaperCustomizerPane`.
  - Built-in default (*Obsidian Ridge*), procedural `Horizon`, `Deep Void`, and `Solid` presets plus one-tap reset and custom photo removal.
  - Contrast-aware readability system with `Auto` / `Dark scrim` / `Light scrim` tones, scrim opacity (`0%–95%`), directional edge gradient vignette, and optional text legibility shadow.
- **Independent Visual Effects (`core/designsystem/effects`):**
  - Decoupled toggleable components: `StarParticleLayer`, `TwinkleLayer`, `AmbientGlowLayer`, `SubtleBackgroundAuraLayer`, `AetherClockDisplay`, `FloatingLetterIndicator`, and `AetherTransitions` + `aetherListEntrance`.
  - None of the atmospheric or star effects are mandatory — star particles and twinkle default to off.

### Changed
- **Minimalist Clock & Typography:** Elevated hero display clock (`58.sp`, `-1.8.sp` tracking, tabular numerals `tnum`) with rolling digit transitions, gentle breathing colon pulse, and tracked uppercase editorial date.
- **App Drawer Navigation:** Upgraded A–Z navigation rail with spring wave magnification and an independent crossfading `FloatingLetterIndicator` with optional glow halo.
- **Theme-Safe Home Surface:** Fixed hardcoded dark background/scrim on Home so Light and Dark polarities stay consistent across all wallpapers.
- **Backup Codec:** Sanitized `wallpaperZoom`, `wallpaperOffsetX`, and `wallpaperOffsetY` bounds on JSON import while preserving backward compatibility with v1 backups.
- **Versioning:** Bumped `appVersionName` to `0.1.1` and `appVersionCode` to `2`.

## [0.1.0-alpha] - 2026-12-26 (Pre-release)

### Added (Phase 4 — System UX & Settings)
- **Onboarding (`:feature:onboarding`):** Stitch-accurate welcome screen (`01 / 03`), `ROLE_HOME` default launcher prompt, optional notification access explanation, `Skip setup`, and SAF backup import.
- **Optional Notifications (`:core:system`):** Zero-polling, in-memory `AetherNotificationListenerService` + `NotificationBadgeStore` wired to Home screen unread dots (completely optional, never persists notification text).
- **Settings Hub (`:feature:settings`):** Searchable hub covering Appearance (Theme & Polarity, Accent, Wallpaper & Scrim), Home & Search (`showIconsOnHome`, `reduceAnimations`, `searchHistoryBoost`), Interaction & Notifications (Gestures & optional Notification Dots), System (SAF JSON Backup/Restore + Reset), About (live `BuildConfig` version, refresh rate, real `Debug.getPss()` **`88.1 MB`** even in debug!), and hidden 7-tap **Debug Diagnostics** (total PSS, Java/Native heap, refresh rate, indexed count, icon LRU cache, clear cache).
- **Backup Migration & Reset:** `BackupCodec` legacy schema migration hook + `BackupRepository.resetToDefaults()`.
- **Navigation Polish:** `OnboardingRoute` start gate, live `reduceAnimations` handling, `BackHandler` inside Settings sub-screens, and `v0.1.0-alpha` prerelease automation in `.github/workflows/release.yml`.

### Added (Phase 3 — Core Launcher UX)
- **Home Screen (`:feature:home`):** *Obsidian Ridge* wallpaper + readability scrim, live `ACTION_TIME_TICK` clock (`Red Hat Display` `44sp` tabular numerals), date, lifecycle-safe `ACTION_BATTERY_CHANGED` pill, Niagara-inspired lower thumb-zone favorites & folders, smart first-run favorites seeding, swipe-up (Drawer) / swipe-down (notification shade) / swipe-right (Search) gestures, and long-press app actions sheet.
- **Persistent Favorites Reordering:** Long-press → *Reorder favorites* enables drag-and-drop with `graphicsLayer` offset, `animateItem()` spring motion, and transactional Room persistence (`reorderHomeFavorites`).
- **Folder System (`:feature:home`):** Bottom-anchored `FolderBottomSheetOverlay` matching Stitch `folder_view` with 3-column squircle grid, swipe-down dismiss, create/rename/delete dialogs, and add/remove app picker.
- **App Drawer (`:feature:drawer`):** Live filter pill, `RECENT` row (top 4 launched apps), `PINNED` cards, alphabetical list with `#5B8FB9` section letters, touch-and-drag **A–Z navigation rail** with haptic ticks & floating letter bubble, Hidden Apps Vault, and long-press app context sheet.
- **Offline Search (`:feature:search`):** Bottom-anchored auto-focused search pill connected to `FuzzySearchEngine` + `QuickCalcEvaluator` (`250*4` → `1000`, tap to copy), `Launch` hint on top match with IME `Go` launch (`chr` → `Chrome`), and Settings deep links.
- **Polish & System Bars (`:app`):** Explicit `SystemBarStyle.dark` / `.light` edge-to-edge sync, `LocalAetherIconLoader` lazy icon decoding, smooth `AetherMotion` navigation transitions, and replaced deprecated `TRIM_MEMORY_COMPLETE` check.
- **APK Size:** R8 release APK is **`3.68 MB`** (`< 10 MB` budget). Live emulator captures saved in `screenshots/live/` with zero crashes on Android 16 (`Pixel_8_API_36`).

### Added (Phase 2 — Stitch Design System)
- **Bundled Typography (`:core:designsystem`):** Local static TTFs for **Red Hat Display** (`500`, `600`), **Commissioner** (`400`, `500`, `600`), and **Red Hat Mono** (`500`) — ~602 KB total, zero Play Services font latency.
- **Themes & Tokens (`:core:designsystem`):** Exact *Obsidian Ridge* (dark) and *Swiss Paper* (light) color schemes, `AetherExtendedColors` (`accent`, `success`, `warning`, `divider`, disabled states, `scrimOverlay`, `notificationDot`), spacing/size/shape/motion tokens.
- **Stitch Assets:** Extracted `wallpaper_obsidian_ridge.jpg` and created 13 minimal stroke vector icons (zero `material-icons-extended` dependency).
- **Reusable Compose Components:** `AetherIconTile`, `AetherFavoriteAppRow`, `AetherAppTile`, `AetherNotificationDot`, `AetherSearchPill`, `AetherSwitch`, `AetherSegmentedControl`, `AetherChip`, primary/secondary/destructive buttons, `AetherCard`, `AetherSectionHeader`, `AetherSettingsRow`, `AetherTopBar`, `AetherHairlineDivider`, `AetherBottomSheetCard`, `AetherDialog`, and `AetherEmptyState`.
- **Previews:** Multi-state Compose `@Preview` catalog covering Dark/Light polarity, normal state, empty state, long app names, `fontScale = 1.6f`, and folder bottom sheet.
- **APK Size:** R8 release APK is **`2.05 MB`** (`+0.28 MB` over Phase 1 including fonts, icons, wallpaper, and components).

### Added (Phase 1 — Core Data & System Engine)
- **App Discovery Engine (`:core:system`):** `LauncherAppsDiscoverySource` using `LauncherApps` + `UserManager` with multi-profile/Work Profile support and incremental `LauncherApps.Callback` deltas (no full rescans after startup).
- **Aether Icon Engine (`:core:system`):** Two-layer cache (`6 MB` byte-bounded in-memory LRU + `24 MB` disk PNG cache), lazy decoding, `System Adaptive` & `Aether Monochrome` masking, pluggable `IconPackSource` interface for v1.1 external packs, and `onTrimMemory()` shedding.
- **Offline Search Engine (`:core:domain`):** KISS-inspired pre-normalized `FuzzySearchEngine` (prefix, token, substring, acronym, subsequence, bounded Damerau-Levenshtein typo tolerance, history ranking boost), `QuickCalcEvaluator`, and camelCase/diacritic `TextNormalizer`.
- **Room Database v2 (`:core:database`):** Full DAOs (`AppEntryDao`, `FolderDao`, `LaunchHistoryDao`, `GestureBindingDao`, `MaintenanceDao` WAL checkpoint), `MIGRATION_1_2` + exported schema `2.json`, and zero bitmap/icon storage.
- **DataStore & Backup (`:core:datastore`, `:core:domain`, `:core:data`):** Complete typed DataStore setters, `AppCatalogRepository` (with ~1% probabilistic >90-day history pruning), `FolderRepository`, `GestureRepository`, and versioned JSON `BackupCodec`/`BackupRepository` (2 MB import cap, atomic Room transaction restore, zero binaries/icons).
- **Tests:** 16 pure-JVM unit tests (including 251-app search benchmark at `0.883 ms` avg) and 4 instrumented Room tests on Android 16 (`Pixel_8_API_36`), including `MIGRATION_1_2` validation.

## [0.1.0] - 2026-12-25

### Added
- Multi-module Gradle architecture (`:app`, `:baselineprofile`, 7 `:core:*` modules, 6 `:feature:*` modules) using AGP `9.5.3`, Gradle `9.9.4`, Kotlin `2.4.21`, and Version Catalog.
- `compileSdk = 37` (`minorApiLevel = 1`), `targetSdk = 36`, `minSdk = 29` (`app.aether.launcher`) with zero `INTERNET` permission.
- Hilt (KSP), Room (`exportSchema = true`), Preferences DataStore, Compose BOM `2026.12.00`, R8 full mode, and Compose compiler stability config.
- Exact Stitch design system tokens (*Obsidian Neutral* dark & *Swiss Paper* light palettes, spacing, radii, and motion curves) in `:core:designsystem`.
- Pure-JVM `:core:model` and `:core:domain` foundation with `TextNormalizer` and unit test.
- Adaptive Aether launcher icon and Android SplashScreen handoff.
- GitHub Actions CI (`ci.yml`) and tag-based signed APK Release workflow (`release.yml`).
- Project documentation under `/docs` and Stitch reference previews under `/screenshots`.
