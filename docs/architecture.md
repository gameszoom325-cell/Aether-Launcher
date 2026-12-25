# Aether Minimal Android Launcher — Architecture & Engineering Plan

> [!IMPORTANT]
> **Status:** Pre-implementation engineering blueprint. Zero launcher code has been written yet. This document is the single source of truth for Aether Launcher's architecture, design system translation, performance budgets, and technology decisions.

---

## 1. Installed Antigravity Skills Audit

Before designing the system, all installed skills were reviewed and mapped to Aether Launcher engineering phases:

| Skill | Relevance | How It Will Be Used |
|---|---|---|
| `impeccable` | **High (UI / UX)** | Enforce Stitch fidelity on Compose screens, verify typography/spacing hierarchy, run `audit.native.md` (accessibility, contrast, touch targets, 120Hz smoothness), `harden`, and `polish` passes. |
| `find-docs` / `context7-mcp` | **High (Docs)** | Fetch current API docs and migration guides for AGP 9.x, Jetpack Compose BOM `2026.11.01`, Kotlin `2.3+`/`2.5`, KSP 2.3+, Room 2.8+, Hilt `2.59+`, Navigation Compose / Navigation 3, Coil 3, and DataStore before writing Gradle or API code. |
| `security-audit` | **High (Security)** | Guidance-mode review of high-trust Android boundaries: `NotificationListenerService`, optional `AccessibilityService`, `Backup/Restore` JSON/zip import (path traversal, size limits, malformed schema), `Intent` resolution, exported components, and `AppWidgetHost` lifecycle. |
| `github` | **Medium (VCS)** | Manage repository workflows via the official `gh` launcher (`gh.cmd`): PRs, CI status checks, release notes, and issue tracking when coding begins. |
| `craft-anything` / `reverse-engineer-anything` | **Low (Optional)** | Only relevant if inspecting compiled APKs, baseline profile artifacts, or binary resources of our own builds during release auditing. Not used to copy third-party apps. |
| Unrelated skills (`edge-tts`, `whisper-stt`, `ffmpeg-toolkit`, `figma-*`, `hyperframes-*`, `live2d-cubism`, `mobbin-*`, `slideshow`, `style-sampling`) | **Not Applicable** | Skipped—Stitch HTML/PNG exports are our visual source of truth, not Figma or video pipelines. |

---

## 2. Reference Repository Study

We inspected live repository structures and key source files of all four reference launchers (via GitHub API and official documentation). **No code will be copied.** Aether is an original Kotlin + Compose launcher combining their strongest engineering lessons.

### 2.1 Lawnchair Launcher (`LawnchairLauncher/lawnchair`, branch `16-dev`)
- **What was studied:**
  - Top-level modular organization (`baseline-profile/`, `compose_compiler_config.conf`, `dagger/`, `compatLib/`, `schemas/`, `proguard.flags`).
  - `lawnchair/src/app/lawnchair/data/AppDatabase.kt`: lean Room database (`IconOverride`, `Wallpaper`, `FolderInfoEntity`, `FolderItemEntity`) with explicit migrations, foreign-key cascade deletes, indexed `folderId`, and WAL checkpointing (`pragma wal_checkpoint(full)`) prior to backup.
  - `compose_compiler_config.conf`: marks `androidx.collection.*`, `kotlin.collections.*`, `kotlin.time.Duration`, `java.nio.file.Path`, and `kotlinx.coroutines.CoroutineScope` as stable to eliminate redundant recompositions.
  - Separation of `icons/iconpack`, `icons/shape`, `icons/picker`, `search/algorithms`, `gestures/handlers`, `backup/`, and `smartspace/`.
- **Adopted for Aether:**
  - Room WAL checkpoint before snapshot export.
  - Compose compiler stability configuration file.
  - Dedicated `baseline-profile` module + R8 rules from early milestones.
  - Clean separation of icon-pack resolution, icon-override persistence, and adaptive shape masking.
- **Intentionally avoided:**
  - Heavy Launcher3 View-system legacy inheritance (`Quickstep`, `nexuslauncher`, `wmshell`, `hidden-api`). Aether targets standard public Android APIs (no root/hidden-API coupling).

### 2.2 KISS Launcher (`Neamar/KISS`, branch `master`)
- **What was studied:**
  - `fr.neamar.kiss.dataprovider` (`AppProvider`, `ContactsProvider`, `ShortcutsProvider`, `simpleprovider/{CalculatorProvider, SettingsProvider, TimerProvider, TagsProvider, PhoneProvider, SearchProvider}`).
  - `fr.neamar.kiss.normalizer` (`StringNormalizer`, `PhoneNormalizer`, `IntSequenceBuilder`) and `searcher/` (`QuerySearcher`, `HistorySearcher`, `ApplicationsSearcher`).
  - `fr.neamar.kiss.db` (`DB.java`, `DBHelper.java`): ultra-minimal SQLite schema (`history`, `shortcuts`, `custom_apps`, `tags`) with lazy singleton initialization and probabilistic pruning (~0.5% of inserts purge entries older than 3 months).
  - `app/build.gradle`: aggressive `minifyEnabled true` + `shrinkResources = true` and minimal dependency footprint.
- **Adopted for Aether:**
  - **In-memory pre-normalized search index**: normalize labels once (Unicode `NFD` + strip combining marks + lowercase) when `LauncherApps` notifies changes—never run regex or SQLite queries per keystroke.
  - **Provider-based search architecture**: unified `SearchProvider` interface covering Apps, Quick Calc (pure Kotlin expression evaluator), Shortcuts, Contacts (optional), and Aether Settings actions.
  - **History-weighted ranking & probabilistic pruning**: boost frequently/recently launched items without ML overhead; prune stale usage rows probabilistically to keep the DB tiny.
- **Intentionally avoided:**
  - Raw `SQLiteOpenHelper` string concatenation (Room gives compile-time SQL verification, Flow reactivity, and clean migrations with negligible overhead when kept small).

### 2.3 Android Launcher3 (AOSP)
- **What was studied:**
  - Core framework contracts: `RoleManager.ROLE_HOME` (with pre-API 29 fallback), `launchMode="singleTask"`, `stateNotNeeded="true"`, `CATEGORY_HOME` / `DEFAULT` / `MONKEY`.
  - `LauncherApps` multi-profile (`UserHandle`) querying and incremental `LauncherApps.Callback` updates (`onPackageAdded`, `onPackageRemoved`, `onPackageChanged`, `onPackagesAvailable/Unavailable`).
  - `AppWidgetHost` lifecycle: unique persistent host ID, `startListening()` only while visible, `stopListening()` on background, `bindAppWidgetIdIfAllowed()` + fallback `ACTION_APPWIDGET_BIND` flow.
  - `ShortcutManager` / `LauncherApps.PinItemRequest` asynchronous loading off the main thread.
  - `onTrimMemory()` / `onLowMemory()` cache shedding for long-lived launcher processes.
- **Adopted for Aether:**
  - Full `LauncherApps` multi-profile support (Personal + Work profile badges).
  - Incremental package delta updates instead of full reloads.
  - Strict `AppWidgetHost` visibility-bound lifecycle and graceful bind permission handling.
  - Aggressive `onTrimMemory` icon/bitmap cache eviction.

### 2.4 Neo / Omega Launcher (`NeoApplications/Neo-Launcher`, branch `main`)
- **What was studied:**
  - `Omega/src/com/neoapps/neolauncher/data/NeoLauncherDb.kt`: clean Room schema with `exportSchema = true`, `AutoMigration`, and separate entities for `IconOverride`, `AppTracker`, `PeopleInfo`, `GestureItemInfo`, and `SearchProvider`.
  - `iconpack/` (`IconPack`, `CustomIconPack`, `SystemIconPack`, `IconPackProvider`, `IconEntry`, `IconPickerCategory`).
  - `backup/` (`BackupManager`, `FileInfo`, `FileLoader`) and `theme/` (`ThemeManager`, `AccentColorOption`, `Typography`, `Shape`).
- **Adopted for Aether:**
  - Exported Room schemas under `schemas/` for safe future migrations.
  - Pluggable `IconPackSource` interface (`AetherMonochromeIconPack`, `SystemAdaptiveIconPack`, `ExternalXmlIconPack`).
  - Versioned backup snapshot metadata (`BackupManifest`) with atomic import/restore and explicit validation.
  - Clean design-token theming layer independent of UI screens.
- **Intentionally avoided:**
  - Mixed DI frameworks (Neo uses Koin + Dagger remnants; Aether uses **Hilt only**).
  - `GlobalScope.launch` inside DB initialization (Aether uses injected `@ApplicationScope` `SupervisorJob`).

---

## 3. Stitch UI Source-of-Truth Inventory

All 15 Stitch screens (`stitch_aether_minimal_android_launcher/`) were extracted and inspected (both rendered `screen.png` screenshots and `code.html` Tailwind tokens).

### 3.1 Exact Design Tokens Extracted from Stitch

#### Typography
| Role | Font Family | Size / Line Height | Tracking | Weight |
|---|---|---|---|---|
| `displayLarge` (Clock desktop/tall) | `Red Hat Display` | `40sp` / `44sp` | `-0.75sp` | `500` (Medium) |
| `displayLarge` (Compact mobile) | `Red Hat Display` | `32sp` / `36sp` | `-0.5sp` | `500` |
| `headlineLarge` | `Red Hat Display` | `28sp` / `34sp` (mobile `24/30`) | `-0.25sp` | `600` (SemiBold) |
| `headlineMedium` | `Red Hat Display` | `20sp` / `26sp` | `-0.1sp` | `600` |
| `titleMedium` | `Commissioner` | `16sp` / `22sp` | `0sp` | `600` |
| `bodyMedium` | `Commissioner` | `14sp` / `20sp` | `0sp` | `400` |
| `labelLarge` | `Commissioner` | `14sp` / `20sp` | `0.1sp` | `500` |
| `labelSmall` | `Commissioner` | `12sp` / `16sp` | `0.25sp` | `500` |
| `monoSmall` (counts, times, calc, version, hex) | `Red Hat Mono` | `12sp` / `16sp` | `0sp` | `500` |

> Bundle `Red Hat Display`, `Commissioner`, and `Red Hat Mono` as local variable/static `.ttf` resources in `:core:designsystem` (`res/font/`) so startup never waits on Play Services Downloadable Fonts or network.

#### Color Palettes (Exact Material 3 Mapping)
| Token | Dark — *Obsidian Neutral* | Light — *Swiss Paper* |
|---|---|---|
| `background` / `surfaceContainerLowest` | `#0D0F12` | `#F9F9FD` |
| `onBackground` / `onSurface` | `#F5F5F4` | `#191C1F` |
| `surface` / `surfaceContainerLow` | `#15181D` | `#F3F3F7` |
| `surfaceContainer` | `#1C2025` | `#EDEEF1` |
| `surfaceContainerHigh` | `#252A30` | `#E7E8EC` |
| `onSurfaceVariant` | `#A8B0B8` | `#41474E` |
| `primary` | `#98CCF9` | `#286088` |
| `onPrimary` | `#003350` | `#FFFFFF` |
| `primaryContainer` | `#054B71` | `#D1E5F9` |
| `onPrimaryContainer` | `#CCE5FF` | `#001E31` |
| `secondary` | `#A8B0B8` | `#4E6071` |
| `onSecondary` | `#15181D` | `#FFFFFF` |
| `secondaryContainer` | `#1C2025` | `#E7F2FF` |
| `onSecondaryContainer` | `#F5F5F4` | `#203242` |
| `outline` | `#6B727B` | `#71787F` |
| `outlineVariant` (1dp hairlines) | `#2B3137` | `#C1C7CF` |
| `error` / `errorContainer` | `#FFB4AB` / `#93000A` | `#BA1A1A` / `#FFDAD6` |
| Restrained Accent (`Mineral Slate`) | `#5B8FB9` | `#5B8FB9` |
| Semantic `success` / `warning` | `#4E9A76` / `#D8A158` | `#4E9A76` / `#D8A158` |

#### Spacing, Shape & Motion Tokens
- **Spacing:** `4dp` (xs), `8dp` (sm), `16dp` (md), `24dp` (lg), `32dp` (xl), `40dp` (section), `20dp` (page horizontal margin).
- **Corner Radii:** `4dp` (sm), `8dp` (default), `12dp` (md — dominant card/icon/input radius, **110 occurrences** across Stitch), `16dp` (lg), `20dp` (xl), `Circle` (`full`).
- **Motion Curves:**
  - State change: `100ms`, `CubicBezierEasing(0.2f, 0f, 0f, 1f)`
  - Surface enter: `220ms`, `CubicBezierEasing(0.16f, 1f, 0.3f, 1f)`
  - Surface exit: `150ms`, `CubicBezierEasing(0.4f, 0f, 1f, 1f)`
- **Iconography:** Stitch uses Material Symbols Outlined. Use crisp vector drawables (`res/drawable`) or a trimmed Compose `ImageVector` set—avoid bundling the full `material-icons-extended` artifact (saves ~10+ MB APK & dex overhead!).

### 3.2 Complete 15-Screen Inventory & Real-Data Mapping

| # | Stitch Screen | Compose Route / Surface | Key Visual Elements & Real Android Backing |
|---|---|---|---|
| 1 | `splash_screen` | System SplashScreen API + subtle mark | Centered `A` mark + mineral dot, version & live refresh rate (`120Hz`). Never add an artificial delay; dismiss as soon as first home frame is ready. |
| 2 | `onboarding` | `onboarding` (3 steps) | Progress pills (`01 / 03`), Skip, toggles for *One-handed reachability* & *Notification dots*, *Default home app* status row, primary `Set as default launcher` (`ROLE_HOME`), secondary `Import layout from backup`. |
| 3 | `home_screen` | `home` (root `HOME` task) | Top anchor: clock (`Red Hat Display` + tabular numerals), date + weather chip, battery pill. Glance cards: next calendar event strip (`CalendarContract`), now-playing media bar (`MediaSessionManager`). Lower thumb-zone: pinned essentials list (~7–10 items + folders with mono count) with mineral-slate notification dots. Bottom bar: `Search apps or swipe up` pill + app drawer grid button. |
| 4 | `app_drawer` | `drawer` (modal sheet / slide-up overlay) | Top filter input + hidden-apps lock button, `RECENT` horizontal row (4 tiles), `PINNED` cards with pin icon, alphabetically grouped list with sticky-free lightweight headers, right-edge touch **alphabet rail** (`A–Z`) with haptic ticks, footer (`N hidden apps`, `N total`). |
| 5 | `search` | `search` (thumb-zone input!) | **Bottom-anchored** query bar (one-handed!), `QUICK CALC` live result card (`240 * 1.15 -> 276`), `APPS` section (`Launch` hint on top match for IME Go), `ACTIONS & SETTINGS` (shortcuts, contacts, deep-links into Aether settings). |
| 6 | `folder_view` | `folder/{folderId}` (bottom-anchored modal card) | Dimmed backdrop, rounded `16dp`/`20dp` card anchored low for thumb reach, title + mono count, edit/close icons, 3-column squircle icon grid, `+ Add app`, `Swipe down to close`. |
| 7 | `widgets` | `widgets` | Header (`Widgets`, `N active`), modular card stack: Weather (optional), Memory (live `ActivityManager.MemoryInfo`), Focus timer (25:00 local countdown), Upcoming calendar events, plus real `AppWidgetHost` pinned widget cards & bottom `+ Add widget` button. |
| 8 | `settings` | `settings` | Searchable settings hub grouped into `APPEARANCE` (Theme & Polarity, Icon Packs & Masking, Wallpaper & Scrim), `INTERACTION & LAYOUT` (Gestures & Shortcuts, Notification Dots), `SYSTEM` (Backup & Restore, About Aether). Real version badge. |
| 9 | `theme_picker` | `settings/theme` | Segmented polarity selector (`Dark` / `Light` / `System`), Neutral surface cards (*Obsidian Neutral* `#0D0F12·#1C2025`, *Swiss Paper* `#F9F9FD·#EDEEF1`), Restrained accent card (*Mineral Slate* `#5B8FB9`), bottom `Apply theme`. |
| 10 | `icon_pack_manager` | `settings/icons` | Live preview card (`44dp · Squircle`), Adaptive mask segmented buttons (`Squircle` / `Circle` / `Sharp`), Installed packs list (built-in *Aether Monochrome*, *System Adaptive*, detected external icon packs with parsed icon count). |
| 11 | `wallpaper_picker` | `settings/wallpaper` | 2-column thumbnail grid (bundled *Obsidian Ridge* extracted from Stitch, *Slate Horizon*, *Mist Concrete*, `Solid #0D0F12`, plus system picker option in Advanced), `Readability scrim` slider (`0–100%`, default `75%`). |
| 12 | `gesture_settings` | `settings/gestures` | `HOME SCREEN GESTURES` list (*Swipe up*, *Swipe down*, *Double tap*, *Swipe right*, *Pinch in*), `Reset gestures`, `Haptic feedback on gesture` switch. Note: *Lock screen* uses opt-in `AccessibilityService` or `DevicePolicyManager` with clear rationale. |
| 13 | `notification_dots` | `home` inline expanded preview state | Shows how home screen adapts when a dot/app is expanded: clock + unread count subtitle, inline conversation card (*Signal*, timestamp, sender, preview text, `Dismiss` / `Reply` `RemoteInput` actions), compact row badge for *Proton Mail*, normal rows below. |
| 14 | `backup_restore` | `settings/backup` | `Create local snapshot` card (`Export backup`, `Import` via SAF `CreateDocument`/`OpenDocument`), `SAVED SNAPSHOTS` list with filename, timestamp, byte size, `Restore`, bottom destructive `Reset launcher to defaults` (confirmation dialog). |
| 15 | `about_page` | `settings/about` | Brand header with real `BuildConfig.VERSION_NAME (VERSION_CODE)` & real display refresh rate, `Telemetry: Zero tracking` + **real** `Memory footprint` (live `Debug.getPss()` in MB—**never** hardcoded `18.4 MB`!), Release notes, Open-source licenses, Offline-first privacy pledge. |

---

## 4. Multi-Module Architecture

A strict layered modular graph maximizes build caching, enforces boundaries, prevents giant god-classes (unlike Launcher3's legacy monolith), and lets R8 strip unused code aggressively.

```mermaid
flowchart TD
    app[":app (Application, MainActivity, DI graph, NavHost)"]
    bp[":baselineprofile (Macrobenchmark + Baseline Profile)"]

    subgraph features["Feature Modules (Compose UI + ViewModels)"]
        fHome[":feature:home (Home, Folder sheet, Inline Notifs)"]
        fDrawer[":feature:drawer (App Drawer, Alphabet Rail, Hidden)"]
        fSearch[":feature:search (Bottom Search, Quick Calc, Actions)"]
        fWidgets[":feature:widgets (Built-in cards + AppWidgetHost)"]
        fSettings[":feature:settings (Hub, Theme, Icons, Wallpaper, Gestures, Backup, About)"]
        fOnboard[":feature:onboarding (Splash handoff, 3-step Setup, ROLE_HOME)"]
    end

    subgraph core["Core Modules"]
        cUi[":core:designsystem (Stitch Tokens, Type, Theme, Reusable Components)"]
        cModel[":core:model (Pure Kotlin immutable models, zero Android deps)"]
        cDomain[":core:domain (Use cases, Search ranking, Normalizer, Calc parser)"]
        cData[":core:data (Repositories, LauncherApps bridge, IconCache, Backup engine)"]
        cDb[":core:database (Room DB, DAOs, Migrations, Schemas)"]
        cPrefs[":core:datastore (Typed Preferences DataStore)"]
        cSys[":core:system (NotificationListener, Accessibility, MediaSession, Calendar, Role, Battery)"]
    end

    bp -.profiles.-> app
    app --> features
    features --> cUi
    features --> cDomain
    features --> cModel
    fWidgets --> cSys
    fHome --> cSys
    fOnboard --> cSys
    fSettings --> cData
    cDomain --> cModel
    cData --> cDb
    cData --> cPrefs
    cData --> cModel
    cData --> cSys
    cDb --> cModel
    cPrefs --> cModel
```

### Key Boundary Rules
- `:core:model` and `:core:domain` are **pure Kotlin JVM modules** (no `android.*` imports) → ultra-fast unit tests for fuzzy search, Unicode normalization, math evaluator, and ranking.
- Feature modules **never depend on each other**; cross-feature navigation happens via typed route contracts owned by `:app`.
- All heavy Android framework hooks (`LauncherApps`, `AppWidgetHost`, `NotificationListenerService`, `MediaSessionManager`, `CalendarContract`, `RoleManager`) are isolated behind clean interfaces in `:core:system` and `:core:data`.

---

## 5. Data Flow & Concurrency Model

Aether follows strict **Unidirectional Data Flow (UDF)**:

```mermaid
sequenceDiagram
    participant OS as Android OS (LauncherApps / Notif / Media)
    participant Sys as :core:system Bridge
    participant Repo as :core:data Repository
    participant DB as Room / DataStore
    participant Index as In-Memory Search Index
    participant VM as ViewModel (StateFlow)
    participant UI as Compose Screen

    OS-->>Sys: onPackageChanged / onNotificationPosted
    Sys->>Repo: Emit delta event (SharedFlow)
    Repo->>DB: Persist metadata / overrides (Dispatchers.IO)
    Repo->>Index: Rebuild normalized entry (Dispatchers.Default)
    Index-->>VM: Immutable State snapshot (List / ImmutableList)
    VM-->>UI: StateFlow.collectAsStateWithLifecycle()
    UI->>VM: User Intent (Tap, Swipe, Query, Pin)
    VM->>Repo: Execute command / launch intent
```

- **Dispatchers:**
  - `Dispatchers.Main.immediate`: UI state emissions and gesture dispatch only.
  - `Dispatchers.Default`: Fuzzy search scoring, Unicode normalization, sorting, adaptive icon bitmap masking.
  - `Dispatchers.IO`: Room reads/writes, DataStore, icon disk cache, backup JSON SAF streams, `LauncherApps` queries.
- **No `GlobalScope`:** A single Hilt-provided `@ApplicationScope CoroutineScope(SupervisorJob() + Dispatchers.Default)` manages long-lived listeners.
- **Lifecycle Awareness:** Notification/media/calendar/widget listeners activate strictly when the home surface is started (`ON_START` → `ON_STOP`) except `NotificationListenerService` (which receives OS callbacks passively and pushes into a conflated `StateFlow` with zero polling!).

---

## 6. Database & Persistence Design

### 6.1 Room Database (`aether.db`, `exportSchema = true`)
Kept deliberately compact (inspired by Lawnchair + Neo + KISS):

| Table | Columns & Constraints | Purpose |
|---|---|---|
| `app_entries` | `key` (`PK`: `pkg/activity#userId`), `packageName`, `activityName`, `userSerial`, `label`, `normalizedLabel`, `customLabel?`, `isPinnedHome`, `homeRank`, `isPinnedDrawer`, `drawerRank`, `isHidden`, `isWorkProfile`, `lastUpdatedMs` | Cached app catalog & user customizations (survives instant cold start before `LauncherApps` finishes!). |
| `folders` | `id` (`PK auto`), `title`, `homeRank`, `createdAtMs` | Home screen folders (e.g., *Dev Tools*). |
| `folder_items` | `folderId` (`FK -> folders.id ON DELETE CASCADE`, indexed), `appKey` (`FK -> app_entries.key ON DELETE CASCADE`), `rank`, composite `PK(folderId, appKey)` | Ordered folder membership. |
| `launch_history` | `id` (`PK auto`), `appKey` (`indexed`), `queryText`, `launchedAtMs` (`indexed`) | KISS-style recency/frequency ranking; probabilistically pruned (>90 days) on ~1% of writes. |
| `icon_overrides` | `appKey` (`PK`), `iconPackPackage?`, `drawableName?`, `updatedAtMs` | Per-app custom icon selection. |
| `gesture_bindings` | `trigger` (`PK`: enum string), `actionType`, `actionTarget?` | Maps Swipe Up/Down/Right, Double Tap, Pinch In to actions. |
| `widget_entries` | `appWidgetId` (`PK`), `providerComponent`, `slotKind` (`BUILTIN`/`HOSTED`), `rank`, `heightDp`, `isEnabled` | Persists Widgets screen stack order & `AppWidgetHost` IDs. |

> **Pre-backup rule:** Run `PRAGMA wal_checkpoint(FULL)` before generating a JSON snapshot.

### 6.2 Preferences DataStore (`aether_prefs`)
Lightweight flat configuration (zero `SharedPreferences` blocking on main thread):
- `theme_polarity` (`DARK` / `LIGHT` / `SYSTEM`)
- `surface_theme` (`OBSIDIAN_NEUTRAL` / `SWISS_PAPER`)
- `accent_color` (`MINERAL_SLATE`, future options)
- `icon_pack_package` (`aether_mono` / `system` / external package)
- `icon_mask_shape` (`SQUIRCLE` / `CIRCLE` / `SHARP`)
- `wallpaper_id` (`obsidian_ridge` / `slate_horizon` / `mist_concrete` / `solid` / `system`)
- `scrim_alpha` (`Float`, default `0.75f`)
- `one_handed_mode` (`Boolean`, default `true`)
- `notification_dots_enabled` (`Boolean`, default `true`)
- `inline_previews_enabled` (`Boolean`, default `true`)
- `haptic_gestures_enabled` (`Boolean`, default `true`)
- `onboarding_completed` (`Boolean`, default `false`)

### 6.3 Versioned Backup Format (`aether_YYYY-MM-DD.json`)
Matches the Stitch `backup_restore` screen (`142 KB` lightweight JSON):
```json
{
  "schemaVersion": 1,
  "appVersion": "0.1.0",
  "exportedAtIso": "2026-12-25T09:15:00Z",
  "preferences": { ... },
  "appCustomizations": [ ... ],
  "folders": [ ... ],
  "gestures": [ ... ],
  "iconOverrides": [ ... ],
  "widgets": [ ... ]
}
```
Validated strictly with `kotlinx.serialization`, capped input byte size (e.g., max `2 MB` to guard against OOM/DoS on import), and applied inside a single Room transaction so partial restores can never corrupt state.

---

## 7. UI Architecture & Compose Performance Rules

1. **Single Activity (`HomeActivity`)** with `launchMode="singleTask"`, `stateNotNeeded="true"`, `enableEdgeToEdge()`, translucent wallpaper window where applicable, and clean system-bar scrims.
2. **Compose Compiler Stability:** Enable strong skipping + configure `compose_compiler_config.conf` marking `ImmutableList` / pure models / `CoroutineScope` stable.
3. **Zero-Allocation Scrolling (120Hz = `8.33 ms`/frame budget):**
   - `LazyColumn` with stable `key = { it.key }` and `contentType = { it.rowType }` on Home, Drawer, Search, and Settings.
   - Use lambda modifiers (`Modifier.offset { ... }`, `Modifier.graphicsLayer { alpha = ... }`) during drag/sheet/alphabet-rail interactions so animations skip composition and layout entirely.
   - No `Blur` (`RenderEffect`) on per-row cards or scrolling lists—Stitch's calm obsidian palette relies on crisp flat tonal elevation (`#0D0F12` → `#15181D` → `#1C2025`) + `1dp` `#2B3137` borders, which are blazingly fast on GPU!
4. **Icon Rendering Pipeline (Critical for Launcher RAM):**
   - Decode & mask icons **once** off the main thread to exact display pixel size (`44dp × density`).
   - Two-tier cache: small bounded in-memory `LruCache<IconCacheKey, ImageBitmap>` (capped at **~6–8 MB**) + disk cache (`cacheDir/icons/`) keyed by `(appKey, iconPackPkg, maskShape, appVersionCode)`.
   - Never keep raw `Drawable` trees for all installed apps in RAM simultaneously.

---

## 8. Memory, Startup & Battery Strategy

| Metric | Target | Enforcement Strategy |
|---|---|---|
| **Idle RAM (PSS)** | **50–80 MB** (stretch < 55 MB) | Release builds with R8 full mode + `shrinkResources`, bounded 6–8 MB icon `LruCache`, no heavy WebView/Chromium/Play Services SDKs, no idle video/animation loops, Coil 3 disk-only for wallpaper thumbs, `onTrimMemory()` sheds non-visible bitmaps and search icon refs. |
| **Cold Start (TTID)** | **< 250 ms** on mid-range, **< 150 ms** flagship | Hydrate home essentials immediately from compact Room `app_entries` row set (~10 items), defer drawer icon decoding, `AppWidgetHost`, and calendar/weather queries until after first frame (`reportFullyDrawn()`). Ship generated **Baseline Profile** + **Startup Profile**. |
| **Frame Rate** | **120Hz sustained**, < 1% janky frames | Zero DB/IPC on UI thread, pre-normalized in-memory search index, `graphicsLayer`-only transitions, Macrobenchmark frame timing tests in CI/local emulator. |
| **Battery Drain** | **< 1% / day idle** | Zero `WorkManager` polling, zero foreground services, zero wake locks, clock uses `Intent.ACTION_TIME_TICK` (only while visible!), `AppWidgetHost.stopListening()` on `onStop()`, Media/Calendar observers unregister on `onStop()`. |
| **APK Size** | **< 8–10 MB** release | No `material-icons-extended`, no unused Compose modules, vector assets only, R8 full mode + resource shrinking, ABI splits (if shipping APKs) or AAB. |

> [!NOTE]
> Stitch's `about_page` displays a mock `18.4 MB` footprint label. A real Jetpack Compose + ART launcher typically uses **~45–75 MB PSS** at idle (compared to 120–250 MB+ for feed-heavy launchers). Aether's `About` screen will report the **true live `Debug.getPss()`** value so engineering claims stay verifiable and honest.

---

## 9. Security, Privacy & Threat Model Notes

Assumed threat model: offline-first personal device launcher; untrusted inputs come from third-party app metadata/icons, external icon pack XMLs, incoming notification contents, and user-imported backup JSON files.

- **Zero Telemetry / Zero Network Default:** Do not request `INTERNET` permission in MVP. (Weather in *Widgets* stays manual/local or behind an optional future module/flavor.)
- **Permission Minimization:**
  - `QUERY_ALL_PACKAGES` — strictly required for a launcher to list installed apps (standard Play declaration).
  - `NotificationListenerService` — **opt-in**, strictly local in-memory previews, never persisted to disk or DB.
  - `READ_CALENDAR` — **opt-in**, graceful hide of calendar glance strip if denied.
  - `AccessibilityService` (optional, for *Double-tap to lock screen* without Device Admin lock friction) — **strictly opt-in**, clear user consent sheet, **zero window-content reading** (`canRetrieveWindowContent="false"`).
- **Safe External Parsers:**
  - Icon-pack `appfilter.xml`: use `XmlPullParser` with entity expansion disabled and bounded entry count.
  - Backup JSON import: enforce `2 MB` size limit, strict `kotlinx.serialization` schema check, `schemaVersion` validation, sanitize/reject unknown `Intent` schemes or invalid `appWidgetId` bindings.
- **Component Exposure:** Only `HomeActivity` is `exported="true"` (required for `HOME`). `NotificationListenerService` and optional `AccessibilityService` enforce system `BIND_*` permissions. All internal activities/receivers stay `exported="false"`.

---

## 10. Technology Decisions & Version Matrix

> [!WARNING]
> **AGP 9.x Build Compatibility:** AGP 9.x includes built-in Kotlin support—do **not** apply `org.jetbrains.kotlin.android` alongside AGP 9.x, use `org.jetbrains.kotlin.plugin.compose` instead of legacy `kotlinCompilerExtensionVersion`, and keep Hilt ≥ `2.59` with KSP ≥ `2.3.1` (no KAPT). Verify exact latest artifact coordinates via `find-docs`/Maven metadata when initializing the Gradle project.

| Layer | Technology | Target Baseline | Why Chosen | What Was Rejected & Why |
|---|---|---|---|---|
| **Language** | Kotlin | `2.3.20+` (standalone CLI `2.5.0` installed) | Concise, null-safe, coroutines, first-class Compose & KSP support | Java (verbose, no Compose DSL) |
| **Build System** | Gradle + AGP + Version Catalog (`libs.versions.toml`) | Gradle `9.9.4` (installed), AGP `9.1.x` | Reproducible multi-module builds, built-in Kotlin support, configuration cache | Groovy scripts (slower typing/IDE support) |
| **Annotation Processing** | KSP | `2.3.6+` | Decoupled from Kotlin compiler, faster incremental builds than KAPT | KAPT (slow, Java-stub overhead) |
| **UI Toolkit** | Jetpack Compose + Material 3 | Compose BOM `2026.11.01` (M3 `1.5.0`) | Direct match for Stitch token/component architecture, reactive state, strong skipping | Legacy XML Views / Launcher3 View hierarchy (massive complexity) |
| **Navigation** | Navigation Compose | `2.10.2` (type-safe Kotlin routes) | Lightweight, mature, Hilt integration, handles Home/Drawer/Settings graph cleanly | Navigation 3 (newer paradigm; evaluate later once core stabilizes) |
| **DI** | Dagger Hilt | `2.59.2+` (or `2.61` if verified compatible with AGP 9.x) | Compile-time verified graph, zero reflection overhead at startup (faster than Koin!) | Koin (runtime service locator reflection adds startup cost) |
| **Concurrency** | Kotlin Coroutines + Flow | Latest stable bundled w/ Kotlin | Structured concurrency, cold/hot state streams, zero-overhead backpressure | RxJava (heavy method count & allocation overhead) |
| **Database** | Room | `2.8.x` | Compile-time SQL checks, Flow reactivity, auto-migrations, schema export | Raw `SQLiteOpenHelper` (error-prone maintenance), Realm (heavy binary size) |
| **Preferences** | Jetpack DataStore (Preferences) | `1.3.0` | Asynchronous, crash-safe, Flow-based, tiny memory footprint | `SharedPreferences` (main-thread ANR risk) |
| **Serialization** | `kotlinx.serialization-json` | Latest stable (`1.7.x`+) | Zero-reflection, fast, tiny APK delta for Backup/Restore JSON & type-safe routes | Gson/Moshi (reflection, larger overhead) |
| **Image Loading** | Coil 3 | `3.7.0` (`coil-compose` only—no `okhttp`!) | Offline-only wallpaper thumbnails with Compose-native caching; skips network artifact | Glide (heavier legacy cache pipeline) |
| **Icons (UI Chrome)** | Hand-picked vector drawables | Local `res/drawable` | Saves ~10 MB vs `material-icons-extended` | `material-icons-extended` (bloats dex & R8 time) |
| **Performance** | Baseline Profiles + Macrobenchmark + R8 Full Mode | `androidx.benchmark` / `profileinstaller` | Directly hits < 250 ms cold start & 120Hz scrolling targets | Manual tuning without profiles |
| **Testing** | JUnit 5/4 + Turbine + Compose UI Test + Roborazzi (optional) | Latest stable | Fast pure-JVM tests for search/calc/ranking + UI regression checks | Manual-only testing |
| **Accompanist** | **Not added** | — | Native Compose/M3 now handles edge-to-edge, insets, sheets, and horizontal pagers | Accompanist (deprecated/unneeded extra dep) |

---

## 11. Open Decisions Before Writing Code

1. **Git identity:** Confirm global `user.name` / `user.email` (GitHub reports `Ayush Singh` / `gameszoom325@gmail.com`).
2. **Application ID / Package name:** Proposed `app.aether.launcher` (confirm before scaffolding).
3. **`minSdk`:** Proposed `minSdk = 28` or `29` (`ROLE_HOME` & dark mode native; `compileSdk = 37`, `targetSdk = 36` — confirm whether older devices < API 29 need support).
4. **Weather Glance Card:** Keep *Widgets* Weather card offline/manual-disabled in MVP (maintains zero `INTERNET` permission & strict privacy pledge) or add optional opt-in API in v1.x?
5. **External Icon Pack Support:** Confirm whether to include basic `appfilter.xml` external icon pack loading in MVP or right after v1.0 in Advanced v1.1.
