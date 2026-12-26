# Aether Launcher (React Web Edition)

A clean, one-handed, local-first launcher rewritten from the original Android (Kotlin / Jetpack Compose) **Aether Launcher** into a **React + Vite + TypeScript + Tailwind CSS** web application.

## Features

- **One-Handed Home Screen** — Configurable clock (`Inline`, `Stacked`, `Minimal`, scale, date formats), List or Grid favorites (3–5 columns), icon sizing and spacing, drag/arrow reordering, folders, optional widget strip, gestures, Add Shortcut picker, context actions, rename dialog, and bottom dock.
- **App Drawer** — Independent wallpaper, List/Grid toggle, sorting (`A–Z`, `Recent`, `Z–A`), Recent & Favorites sections, wave-magnified A–Z rail with floating letter indicator, Hidden Apps Vault, and work profile labels.
- **Instant Search & Quick Calc** — Unicode-normalized fuzzy search with Damerau-Levenshtein typo tolerance, safe recursive-descent arithmetic evaluator with tap-to-copy, recent search history, and Settings shortcuts.
- **Folders & App Management** — Create, rename, delete, add, remove, and reorder apps inside folders; `Squircle`, `Pill`, and `Minimal` styles; `2×2 Grid`, `Stack`, and `Letter` previews; custom app labels; hide/unhide vault; and home pinning.
- **Widgets Hub** — Device Pulse (live browser Battery API when supported), circular ticking Focus Timer (`5m` / `15m` / `25m`), mini calendar, and quick access shortcuts.
- **Settings Studio**
  - *Home & Drawer* layout customization
  - *Wallpapers & Appearance* with presets, image upload, thumbnail library, HSV dominant accent extraction, blur/dim/opacity/scrim/vignette/shadow, separate Home & Drawer wallpapers, and full-screen live preview
  - *Fonts & Typography* with all 14 bundled offline font families, 11 on-demand Google Fonts, custom `.TTF/.OTF/.WOFF2` local import, rename, delete guard, weight selector, global/clock-only scope, and live preview modal
  - *Icons & Packs* with Monochrome/Adaptive styles, Squircle/Circle/Sharp masks, built-in icon packs, per-app icon override picker, and label scale
  - *Theme & Colors* (`Dark` / `Light` / `System`, Aurora Blue / Cyber Cyan / Electric Violet / Soft Lavender, Match wallpaper colors, Obsidian Neutral / Swiss Paper)
  - *Visual Effects* with 6 independent effect toggles plus reduce animations
  - *Gestures* (7 triggers × 9 actions + app picker + haptic feedback toggle)
  - *Backup & Restore* with versioned JSON export/import, bounds clamping, validation, onboarding replay, and reset to defaults
  - *About & Diagnostics* (tap About header 7 times to unlock runtime diagnostics)

## Running Locally

```bash
npm install
npm run dev
```

The dev server starts on `http://localhost:3000`.

To build for production:

```bash
npm run build
npm run preview
```

## Web Adaptations & Limitations

Because web browsers cannot act as the OS home screen or launch native Android packages:

- **App catalog & launching** use a curated set of 24 sample apps; tapping an app logs usage stats, clears its notification dot, and shows a launch toast (except Aether Settings and Calendar, which open the in-app Settings Studio and Widgets Hub).
- **Persistence** uses browser `localStorage` (`aether_launcher_state_v1`) instead of Android Room/DataStore. Very large uploaded wallpapers may be constrained by browser storage quotas.
- **Icon packs** include built-in vector styles (`Aurora Line`, `Slate Mono`, `Iris Duotone`) powered by Lucide icons instead of third-party Android APK icon packs.
- **Battery & haptics** use the browser Battery Status and Vibration APIs where supported, falling back cleanly otherwise.
- **Custom fonts** are registered locally via the CSS `FontFace` API.

## Architecture

- `src/models/types.ts` — Core types, font catalogs, accent palettes, defaults, and constants
- `src/domain/` — `fuzzySearch.ts`, `quickCalc.ts`, `textNormalizer.ts`, `backupCodec.ts`
- `src/state/` — `launcherStore.tsx` (React Context + `localStorage` persistence) and `colorExtract.ts`
- `src/components/` — `AppIcon.tsx`, `WallpaperLayer.tsx`, `AmbientEffects.tsx`, `ClockDisplay.tsx`, `UiPrimitives.tsx`
- `src/screens/` — `OnboardingScreen`, `HomeScreen`, `AppDrawerScreen`, `SearchScreen`, `WidgetsScreen`, `FolderBottomSheet`, `SettingsScreen`, and `settings/*` panes
- `public/assets/` — Bundled fonts and wallpaper assets

## License

MIT License. Bundled font licenses are preserved in `docs/fonts/`.
