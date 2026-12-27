# Changelog

All notable changes to Aether Launcher are documented in this file.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [2.1.0] - 2026-12-27 (Minimal Monochrome, Battery/Play Compliance & Appearance Studio)

### Added
- **Unified Monochrome Appearance Studio (`AppearanceStudioPane`):** Live preview stage (`Home` / `Drawer` / `Both`), 7 distinct icon styles, 4 icon shapes, draft-buffered size/spacing/clock/label sliders, independent typography role selection (`Global`, `Clock`, `Headings`, `UI Text`), font weight controls, and one-tap **Reset to Default**.
- **7 Genuinely Distinct Icon Styles & 4 Shapes:** `Default Android`, `Monochrome` (Material 13 monochrome layer or neutral glyph), `Outline` (crisp hairline border frame), `Filled` (solid white plaque with inverted dark glyph), `Geometric` (architectural monogram tiles), `Line-Art` (cached 3×3 Sobel edge-detection contours), and `Adaptive`, across `Squircle`, `Rounded`, `Circle`, and `Sharp` shapes.
- **Expanded Font Customization:** Added `Roboto` (native system modern sans), plus verified SIL OFL 1.1 downloadable Google Fonts `Montserrat`, `Poppins`, `IBM Plex Sans`, `IBM Plex Mono`, and `Space Mono` alongside existing bundled/downloadable fonts.
- **Manually Customizable Home Screen:** Clean empty-state Home screen on fresh installs (no auto-populated apps), explicit **`Edit Home Screen`** mode (`Add App`, `Done`, drag-and-drop + `↑`/`↓` reorder + `✕` remove without uninstalling), and searchable **`Add to Home`** sheet toggling all non-hidden installed apps.
- **Google Play Compliance & Privacy Documentation:** Added `data_extraction_rules.xml`, `backup_rules.xml`, `network_security_config.xml` (`usesCleartextTraffic="false"`), prominent Notification Access disclosure, in-app Privacy Policy dialog, [`docs/privacy-policy.md`](docs/privacy-policy.md), and [`docs/play-store-compliance.md`](docs/play-store-compliance.md).

### Changed
- **Pure Minimal Monochrome Identity:** Replaced remaining navy/cobalt/violet accents with pure black (`#000000`), pure white (`#FFFFFF`), and neutral grayscale tokens; fixed dark-mode button/switch contrast (`onPrimary`).
- **Custom Wallpaper Pipeline Reliability:** Single-read URI copy into app-private cache, native `ImageDecoder` (API 29+) with `BitmapFactory` + EXIF fallback, `rememberSaveable` Settings navigation across Photo Picker recreation, `takePersistableUriPermission` fallback, and **`Apply Wallpaper`** preview flow.
- **Versioning:** Bumped `appVersionName` to **`2.1.0`** and `appVersionCode` to **`6`** (`app.aether.launcher`).

### Fixed & Optimized
- **Zero 60–120 Hz Slider Disk Writes:** Buffered all Appearance, Wallpaper, Home/Drawer, and Icon sliders locally during drag and persisted once on `onValueChangeFinished`.
- **Eliminated Per-Frame Full-Screen GPU Blur:** Pre-blurred static gallery wallpapers once off-thread (`~220 px` 2-pass separable box blur, ~100 KB RAM) instead of running live GPU `RenderEffect` blur during scrolling.
- **Eliminated Redundant Full-Screen Overdraw & Idle Layers:** Removed duplicate `SOLID` background fills and identity `graphicsLayer` allocations in `WallpaperLayer`.
- **Coalesced Background Activity & I/O:** 350 ms trailing coalescing on `AetherNotificationListenerService` Binder queries, 200 ms micro-batching of `LauncherApps.Callback` package update bursts into a single Room snapshot/transaction, signature-guarded search index rebuilds (and fixed stale `indexedCount = 0`), memoized DataStore JSON/list parsing with `.distinctUntilChanged()`, halved full-res wallpaper LRU cap (`4 → 2`), cancelled superseded A–Z rail scroll jobs, and eliminated `ObsoleteSdkInt` lint warning (`mipmap-anydpi`).
- **Play Policy Cleanup:** Removed restricted hidden `StatusBarManager` (`@PrivateApi`) reflection in `DeviceStatusMonitor`.

## [2.0.0] - 2026-12-26 (Swiss OLED Editorial Revamp)

### Added
- **7 New Bundled SIL OFL 1.1 Typefaces (21 total):** `Bebas Neue`, `Caveat`, `Corinthia`, `Edu VIC WA NT Hand`, `Lobster Two`, `Playwrite NZ Guides`, and `Smooch Sans` integrated globally and inside `FontPickerPane` alongside existing families.
- **Unified 1.75 px Lucide-Style Icon System (29 vectors):** Redesigned all 13 existing `ic_aether_*` vector drawables and added 16 new matching 24×24 stroke icons (`chevron_up`, `chevron_down`, `type`, `image`, `layers`, `sliders`, `shield`, `info`, `trash`, `grid`, `list`, `clock`, `compass`, `calendar`, `sun`, `battery`).
- **Phase 10 — Advanced Gestures, Motion & Accessibility:** Added `SWIPE_LEFT` trigger (8 configurable gestures total), 36 dp side edge guards protecting system Back gestures, `AnimationIntensity` setting (`Off`, `Subtle`, `Smooth`, `Expressive`) observing OS `ANIMATOR_DURATION_SCALE`, hoisted scroll states across Home/Drawer/Settings, layered `BackHandler`, TalkBack `customActions`, 48 dp minimum touch targets, and unified haptic gating.
- **Phase 11 — Advanced App Management & Organization:** Added `DrawerSortMode.RECENTLY_USED` and `CUSTOM`, offline `AppCategorizer` with unit tests, `drawerLabelScale`, `drawerSectionSpacingDp`, `drawerShowCategories`, `drawerCustomOrder`, folder drag-and-drop reordering with atomic Room transaction cleanup, and upgraded `AppManagementPane` (real icons, filter bar, Favorites reorder, custom Order tab, App Info & Uninstall shortcuts).

### Changed
- **Complete Swiss OLED Editorial UI Revamp:** Replaced the previous navy/violet/cyan Aurora neon aesthetic with true deep OLED black (`#08090B`) / crisp Swiss paper (`#FAFAFA`), subtle 1 px structural hairlines (`#22252A` / `#E4E4E7`), a single surgical cobalt accent (`#2563EB`), zero unnecessary glowing cards or gradients, and natural editorial typography across Onboarding, Home, App Drawer, Search, Widget Canvas, Settings Hub, Theme Picker, Fonts Studio, Wallpaper Customizer, and About.
- **Clean Defaults:** Default wallpaper set to `Pure OLED` (`SOLID`), default font weight `Regular`, scrim `0%`, vignette/glow/text-shadow/ambient-wash disabled by default (all remain optional in settings).
- **Accent Palette Labels:** Renamed display labels to `Cobalt` (`#2563EB`), `Sky` (`#0EA5E9`), `Graphite` (`#71717A`), and `Emerald` (`#10B981`) while keeping enum keys intact for 100% backup compatibility.
- **Versioning:** Bumped `appVersionName` to **`2.0.0`** and `appVersionCode` to **`5`** (`app.aether.launcher`).

## [1.0.0] - 2026-12-26 (Stable Release)

### Added
- **Advanced Home Personalization:** Adjustable clock size (`75%–140%`), date display formats (`Short`, `Full`, `Numeric`, `Hidden`), compact Home widget strip positioning (`Hidden`, `Above Apps`, `Bottom Bar`), custom app labels (rename/reset from Home & App Management), and live Home personalization preview card.
- **Real Android Icon Pack Support:** `AndroidIconPackManager` discovering installed ADW / Nova / Apex / Lawnchair compatible icon packs via `appfilter.xml`, live icon previews, global pack application, individual per-app icon overrides picker, and one-tap restore defaults.
- **Folder Customization & Reordering:** Reorder apps inside folders (`↑`/`↓` arrows + Room rank persistence), remove apps directly, and real folder preview icons (`2×2 Grid`, `Stack`, `Letter`).
- **Expanded Gestures Studio:** Explicit action picker dialog (no blind cycling), `Long press` and `Two-finger tap` triggers, `Quick Settings` and `Open Settings` actions, and real **Launch selected app** binding with 32 dp top/bottom edge guards.
- **App Management Studio:** Dedicated `AppManagementPane` with **Hidden / Favorites / All Apps** tabs, **Restore all** hidden apps, pin/unpin Home shortcuts, and custom app label renaming.
- **Safe Backup Confirmation:** Split backup validation from application so imports preview included counts and **always require user confirmation** before overwriting existing settings.

### Changed
- **Versioning:** Bumped `appVersionName` to **`1.0.0`** and `appVersionCode` to **`4`** (`app.aether.launcher`).
- **Documentation:** Updated `README.md`, `CHANGELOG.md`, and created `docs/release-notes/v1.0.0.md`.
- **Release Pipeline:** Updated GitHub Actions release workflow to build and attach both APK and AAB artifacts.

### Fixed
- Added `kotlinx-serialization-json` dependency to `:core:datastore` for `iconOverrides` map persistence.
- Fixed `setCustomLabel` invocation in `HomeViewModel` and `SettingsViewModel`.
- Hardened `BackupCodec` with `homeClockScale` clamping and `iconOverrides` blank-entry sanitization (+ unit test coverage).
- Updated design system preview label to `v1.0.0`.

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
