# Aether Launcher

A calm, one-handed, local-first launcher focused on fast interaction, honest OLED contrast, deep typography and icon customization, and zero unnecessary telemetry.

> **Repository Scope:** This workspace is the **React 19 + Vite + TypeScript + Tailwind CSS v4** production build of Aether Launcher (`v1.0.0`). Native Android Kotlin/Compose modules from the upstream archive are not present in this tree; see [Web Scope & Limitations](#scope--limitations) below for details.

## Key Features

- **Home Screen** — Minute-aligned clock (`12h` / `24h`, custom clock typeface & scale), live date, living **Aether Now** slot (collapses when `Idle`), distraction-free profile filtering, `Hybrid` / `Icon` / `Typography` display modes, drag-to-reorder favorites, inline folders, and right-click/menu app context actions.
- **App Drawer** — One-handed handedness toggle (`Right-hand` / `Left-hand`), bottom-lined instant search, recent/suggested row, alphabetical list, floating letter indicator, and quick jump to the **Hidden Vault**.
- **Folder Experience & Hidden Vault** — Editable bottom-sheet folders with `A–Z` / `Most Used` / `Custom` sort tabs and add/remove app controls; dedicated Hidden Vault with lock/unlock gate.
- **Universal Search & Quick Commands** — Offline fuzzy search with highlighted matches, safe inline Quick Calc (`128 * 4` → `512`), system shortcut links, recent search history, and quick commands (`focus 45`, `work`, `sleep`, `travel`, `vault`, `oled on`, `light`, `widgets`, `drawer`, `settings`).
- **Smart Widgets & Weather** — Dot-matrix snap canvas (`Snap 4×4` / `Free Grid`) supporting Clock, live **Open-Meteo Weather** (GPS or manual city, zero fabricated data), Focus Countdown, Battery & Status, Schedule placeholder, and Quick Actions — with resize, reorder, and remove controls.
- **Focus & Profiles** — `Home`, `Work`, `Sleep`, and `Travel` profiles with distraction-free Home filtering, grayscale monochrome filter, and a battery-friendly countdown session timer (`25m` / `45m` / `60m` / `90m`).
- **Appearance Studios**
  - **Typography** — Live preview, 19 bundled local fonts (`Inter`, `Geist`, `Manrope`, `DM Sans`, `Space Grotesk`, `Plus Jakarta Sans`, `General Sans`, `Satoshi`, `Cabinet Grotesk`, `Clash Display`, etc.), custom `.ttf`/`.otf`/`.woff2` import via `FontFace` API + IndexedDB, weight/scale/spacing/line-height sliders, and independent **Clock Typeface** selector.
  - **Iconography** — Before/After comparison toggle, live `Home`/`Drawer` preview, **10 lazy-loaded open-source SVG icon packs** (`lucide`, `tabler`, `phosphor`, `heroicons`, `remix`, `feather`, `bootstrap`, `iconoir`, `fluent`, `mdi`), 6×6 live SVG preview grid, `.zip` pack import (`jszip`), auto-recolor monochrome SVGs, and per-app overrides.
  - **Wallpaper & OLED** — Separate Home/Drawer previews, `Pure`/`Slate`/`Matte`/`Dusk` OLED presets, local image import, dimming, blur, and crop/zoom controls.
- **Backup & Privacy** — Versioned JSON export/import with strict size cap (`2 MB`), NaN/bounds sanitization (`backupCodec.ts`), local-only `localStorage` + `IndexedDB` persistence, zero telemetry, and zero `eval`/`dangerouslySetInnerHTML`.

## Screenshots

Reference and runtime captures are stored under `screenshots/`.

## Quick Start

```bash
npm install
npm run dev
```

Open `http://localhost:3000`.

### Build, Type Check & Test

```bash
npm run lint
npx --yes tsx --test src/domain/phase8.test.ts src/engine/phaseX.test.ts src/domain/aetherFeatures.test.ts
npm run build
npm run preview
```

## Architecture

```text
src/
├── components/      # AppContextSheet, AppIcon (Glyph + Tile), SvgRenderer, UiPrimitives
├── data/            # Sample app catalog & initial folder definitions
├── domain/          # Pure logic & unit tests (aetherFeatures, fuzzySearch, quickCalc, backupCodec, weatherService, clockSchedule)
├── engine/          # Lazy asset pipeline (iconPackManager, fontManager, svgSanitizer, assetCache, localDatabase, themeSynchronizer)
├── hooks/           # Battery-friendly minute-aligned useMinuteClock hook
├── models/          # Shared TypeScript types, defaults, font catalogs & version constants
├── screens/         # Home, AppDrawer, FolderBottomSheet, Vault, Search, Widgets, Onboarding, Settings
│   └── settings/    # Typography, Iconography, Wallpaper, Focus & Profiles, Home/Drawer, Backup, Gestures, About
└── state/           # LauncherProvider (globalThis-safe Context + localStorage persistence)
public/assets/       # Bundled offline fonts & 10 real SVG icon packs (catalog + JSON bundles)
docs/                # Architecture, font licenses, roadmap & v1.0.0 release notes
```

## Scope & Limitations

- Because this build runs in a web browser rather than as a system-privileged Android `ROLE_HOME` app:
  - App launching logs usage statistics, clears unread dots, and shows a launch toast (except `Aether`/`Settings` and `Calendar`, which open internal views).
  - Contacts, file indexing, and OS calendar events are not read without native Android bindings; the Calendar widget honestly reports when no calendar is connected.
  - Battery status is shown **only** when reported by the browser Battery Status API (no fabricated fallback percentages).
  - Network requests occur **only** when the user explicitly selects a weather location (Open-Meteo API) or downloads an optional font from Google Fonts.

## Roadmap

- Native Android wrapper / Kotlin Multiplatform sync for real `LauncherApps`, `AppWidgetHost`, biometric Vault gate, and OS calendar/contacts providers.
- Optional cloud backup sync (opt-in only).

## License

MIT License. See [LICENSE](LICENSE) and bundled font licenses in `docs/fonts/`.
