# Aether Minimal Android Launcher — Development Roadmap

> [!IMPORTANT]
> Implementation proceeds **module by module** only after the architecture plan is approved. Every phase closes with measurable build, memory, and 120Hz frame-timing verification—no prototype shortcuts.

---

## Feature Separation Matrix

### MVP (`v0.1` → `v1.0` — Daily-Driver Launchable)
Goal: A rock-solid, calm, one-handed, offline-first launcher matching all core Stitch screens at 50–80 MB idle RAM and 120Hz.

- **System & Onboarding:**
  - `ROLE_HOME` declaration, `HomeActivity` (`singleTask`, `stateNotNeeded`), Android SplashScreen handoff.
  - 3-step `Onboarding` (one-handed toggle, notification dots toggle, default launcher prompt, import backup link).
- **Home Screen (Stitch `home_screen`):**
  - Clock (`Red Hat Display`, live `ACTION_TIME_TICK`), date, battery chip (`BatteryManager`).
  - Lower thumb-zone pinned favorites list (7–10 apps + folders with mono item count).
  - Bottom `Search apps or swipe up` pill + app drawer grid trigger.
  - Home screen wallpaper rendering (*Obsidian Ridge* extracted asset + *Slate Horizon* / *Mist Concrete* / `Solid #0D0F12`) with adjustable readability scrim (`75%` default).
  - Swipe-up → App Drawer, Swipe-down → Expand notification shade, Swipe-right → Search.
- **App Drawer (Stitch `app_drawer`):**
  - Live filter input, `RECENT` row (4 apps), `PINNED` section, A–Z alphabetical list with right-edge touch **Alphabet Rail** & haptic ticks.
  - Hide/unhide apps (basic hidden section behind lock icon).
  - Long-press context sheet (Pin to Home, Pin in Drawer, Add to Folder, Rename, Hide, App Info, Uninstall).
  - Multi-profile support via `LauncherApps` (Work profile apps & badging).
- **Search Engine (Stitch `search`):**
  - Bottom-anchored search input (thumb-zone).
  - Pre-normalized Unicode `NFD` in-memory index + KISS-style fuzzy matching & history-weighted ranking.
  - `QUICK CALC` pure-Kotlin math expression evaluator (`240 * 1.15` → `276`).
  - Launch top result on IME `Go`/`Search`.
  - Deep links into Aether Settings pages.
- **Folders (Stitch `folder_view`):**
  - Bottom-anchored 3-column squircle folder sheet, create/rename/delete folders, add/remove/reorder apps, swipe-down to close.
- **Notification Dots & Basic Glance (Stitch `notification_dots`):**
  - Opt-in `NotificationListenerService` for unread mineral-slate dots on Home & Drawer.
  - Inline preview card for top unread messaging/email app with `Dismiss` action.
- **Settings Core (Stitch `settings`, `theme_picker`, `wallpaper_picker`, `gesture_settings`, `backup_restore`, `about_page`):**
  - Theme polarity (`Dark` / `Light` / `System`) with *Obsidian Neutral* & *Swiss Paper* palettes.
  - Wallpaper & scrim slider.
  - Gesture bindings (Swipe Up/Down/Right, Double Tap, Pinch In) + haptic feedback toggle.
  - Local JSON `Export backup` / `Import` / `Reset launcher to defaults` via Android Storage Access Framework (SAF).
  - `About` screen showing live `BuildConfig` version, real display refresh rate, **live `Debug.getPss()` RAM**, licenses, and zero-tracking privacy pledge.
- **Performance Baseline:**
  - R8 full mode + resource shrinking, `compose_compiler_config.conf`, two-tier icon cache, `onTrimMemory()` handling.
  - Initial `:baselineprofile` generated against `Pixel_8_API_36` emulator.

---

### Advanced (`v1.1` → `v1.5` — Full Power-User Capabilities)
Goal: Match Lawnchair/Neo customization breadth without sacrificing KISS-level speed or idle RAM.

- **Icon Pack Manager (Stitch `icon_pack_manager`):**
  - Built-in *Aether Monochrome* vector/tint pipeline + *System Adaptive* + external ADW/Nova-compatible `appfilter.xml` icon pack loader.
  - Adaptive mask shapes (`Squircle`, `Circle`, `Sharp`) with live `44dp` preview.
  - Per-app icon overrides & icon picker.
- **Widgets Stack & Hosting (Stitch `widgets`):**
  - Built-in offline cards: Live RAM Monitor (`ActivityManager.MemoryInfo`), Focus Timer (`25:00` countdown), Next Calendar Events (`CalendarContract`, opt-in).
  - Real third-party Android `AppWidgetHost` pinning, bind permission flow, resize controls, strict `onStart`/`onStop` lifecycle.
- **Richer Home Glance & Inline Actions:**
  - Live `MediaSessionManager` now-playing mini card (play/pause/skip + subtle waveform indicator).
  - Inline notification `Reply` (`RemoteInput`) from the Home preview card.
  - Next calendar event strip on Home (`CalendarContract`, opt-in).
- **Double-Tap Lock Screen & Advanced Gestures:**
  - Optional `AccessibilityService` (`canRetrieveWindowContent="false"`) for seamless biometric-preserving lock screen on double-tap.
  - Custom app launch / shortcut launch gesture targets.
- **App Shortcuts & Search Expansion:**
  - `ShortcutManager` dynamic/static app shortcuts on long-press and inside Search.
  - Optional Contacts search provider (`READ_CONTACTS`, opt-in).
  - Custom font size / row density controls.
- **Performance Hardening:**
  - Continuous Macrobenchmark tracking: cold-start TTID/TTFD, 120Hz scroll jank percentile, idle PSS regression gates.

---

### Future (`v2.0+` — Exploration & Delight)
Goal: Thoughtful extensions only if they respect the strict battery, RAM, and calm-UI principles.

- **Optional Weather Provider:** Pluggable offline-friendly or opt-in privacy-respecting weather source (separate opt-in flavor/permission so core remains zero-network!).
- **Biometric Lock for Hidden Apps:** `BiometricPrompt` gate on the hidden-apps vault in the drawer.
- **Scheduled Calm / Focus Modes:** Auto-hide distracting apps or swap home favorites during focus windows.
- **Additional Restrained Accents:** Subtle curated mineral accents (e.g., *Sage*, *Graphite*, *Amber*) alongside *Mineral Slate*, plus optional Material You (`dynamicColor`) toggle.
- **Cross-Launcher Backup Importer:** Read-only import converters for common Nova/Lawnchair JSON/backup layouts (hinted by `nova_import_dec18.json` in Stitch).
- **Tablet / Foldable Adaptive Layout:** Two-pane thumb-reachable layout using WindowSizeClass while maintaining Aether's quiet visual rhythm.
- **Widget Corner/Padding Harmonization:** Subtle automatic border & surface styling for legacy third-party widgets.
- **Localization & RTL Polish:** Full RTL alphabet rail support and community translation workflow.

---

## Module-by-Module Implementation Order

```mermaid
flowchart LR
    P0["Phase 0: Project Scaffold"] --> P1["Phase 1: Core Data & System"]
    P1 --> P2["Phase 2: Stitch Design System"]
    P2 --> P3["Phase 3: Home, Drawer, Search, Folders"]
    P3 --> P4["Phase 4: Settings, Onboarding, Backup"]
    P4 --> P5["Phase 5: Optimization & v1.0 Release"]
    P5 --> P6["Phase 6: Advanced v1.x Modules"]
```

| Phase | Modules Built | Exit / Verification Gate | Status |
|---|---|---|---|
| **0 — Scaffold** | Root Gradle (`libs.versions.toml`, AGP 9.x), `:app`, `:core:model`, `:core:designsystem`, `:baselineprofile`, `compose_compiler_config.conf`, `.gitignore`, Git init | Clean `./gradlew assembleDebug` + `assembleRelease` passes with R8 enabled. | **Done** (`c750d23`, `1.66 MB` release APK) |
| **1 — Core Engine** | `:core:database`, `:core:datastore`, `:core:system` (`LauncherApps`, Icon Engine, `PerformanceMonitor`), `:core:domain` (normalizer, fuzzy ranker, quick calc, backup codec), `:core:data` (repos, atomic JSON backup) | Pure-JVM unit tests + instrumented Room `MIGRATION_1_2` tests pass; Room schemas `1.json`/`2.json` exported. | **Done** (`16/16` JVM, `4/4` Android 16 Room, `0.883 ms` search, `1.77 MB` release APK) |
| **2 — Design System** | `:core:designsystem` (local `Red Hat Display` / `Commissioner` / `Red Hat Mono` fonts, Obsidian Ridge & Swiss Paper M3 schemes, spacing/shape/motion tokens, 13 vector icons, extracted wallpaper, reusable row/card/pill/switch/sheet/dialog components) | `@Preview` states compile, `:core:designsystem:lintDebug` passes, R8 release builds cleanly; pixel captures verified live in Phase 3. | **Done** (`2.05 MB` release APK, zero lint errors) |
| **3 — Core UX** | `:feature:home`, `:feature:drawer`, `:feature:search`, Folder Bottom Sheet | End-to-end on `Pixel_8_API_36`: Home, drag reorder, Drawer + A–Z rail, Search (`250*4` → `1000`, `chr` → `Chrome`), live context sheet & app launching, zero crashes. | **Done** (`3.68 MB` release APK, `screenshots/live/`) |
| **4 — System UX** | `:feature:onboarding`, `:feature:settings` (Hub, Theme, Wallpaper & Scrim, Gestures, Notification Dots config, Backup/Restore, About with live PSS + hidden Diagnostics), `AetherNotificationListenerService` | Fresh install → Onboarding → Home → Settings → About verified on `Pixel_8_API_36` (`88.1 MB` debug PSS, zero crashes, zero `INTERNET` permission); pre-release `v0.1.0-alpha`. | **Done** (`v0.1.0-alpha`, `3.88 MB` release APK) |
| **5 — Optimize (`v1.0`)** | `:baselineprofile` generation, Startup Profiler trace, Layout Inspector check, `onTrimMemory()` verification, `impeccable` `audit.native.md` + `polish` pass | **Cold start TTID < 250 ms**, **Idle PSS 50–80 MB**, **120Hz smooth drawer scroll**, **APK < 10 MB**, zero critical lint/security issues. | Pending |
| **6 — Advanced (`v1.x`)** | External `appfilter.xml` icon packs, `AppWidgetHost` + Focus/RAM/Calendar widget cards, `MediaSession` bar, inline `RemoteInput` reply, optional lock `AccessibilityService`, shortcuts | Each feature benchmarked against idle PSS & startup budgets before merge. | Pending |
