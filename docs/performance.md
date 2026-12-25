# Performance & Profiling Notes

## Target Budgets

| Metric | Target | Measurement Tool |
|---|---|---|
| **Idle RAM (PSS)** | **50–80 MB** (stretch < 55 MB) | `adb shell dumpsys meminfo app.aether.launcher` & Android Studio Memory Profiler |
| **Cold Start (TTID)** | **< 250 ms** mid-range / **< 150 ms** flagship | Macrobenchmark `StartupTimingMetric` & Startup Profiler |
| **Frame Pacing** | **120Hz sustained** (`8.33 ms`/frame budget, < 1% jank) | Macrobenchmark `FrameTimingMetric`, Android Studio CPU Profiler, AGI |
| **Idle Battery** | **< 1% / day** | Zero polling, zero wake locks, `onStop()` listener teardown |
| **Release APK** | **< 10 MB** | `apkanalyzer` / Android Studio APK Analyzer |

## Key Engineering Controls

1. **R8 Full Mode + Resource Shrinking** enabled in `gradle.properties` and `:app/build.gradle.kts`.
2. **Compose Stability Config** (`config/compose_compiler_config.conf`) marks immutable collections and `:core:model` classes stable to skip unnecessary recompositions.
3. **Zero DB / IPC per Keystroke:** app labels are Unicode-NFD normalized once on package change and searched entirely in memory.
4. **Bounded Icon Cache (planned Phase 1):** 6–8 MB in-memory `LruCache<IconCacheKey, ImageBitmap>` + disk cache, cleared on `onTrimMemory()`.
5. **No Heavy Icon/UI Bloat:** `material-icons-extended`, Accompanist, and Coil's `okhttp` network artifact are intentionally excluded.
6. **Baseline Profiles:** `:baselineprofile` generates startup and CUJ profiles for ART AOT compilation.

## Baseline Recording Commands

Once features land on a device/emulator:

```bash
# Memory PSS snapshot
adb shell dumpsys meminfo app.aether.launcher

# APK size breakdown
apkanalyzer apk summary app/build/outputs/apk/release/app-release.apk
```

## Phase 1 Measured Snapshot (2026-12-26)

| Metric | Phase 0 | Phase 1 | Target | Notes |
|---|---|---|---|---|
| **Debug APK** | `36.97 MB` | `37.36 MB` (`+0.39 MB`) | — | Unminified debug build |
| **Release APK (R8 full mode)** | `1.66 MB` | `1.77 MB` (`+0.11 MB`) | `< 10 MB` | Unsigned, `shrinkResources = true` |
| **Fuzzy Search Latency** | — | **`0.883 ms` avg** | `< 50 ms` | 251 apps, typo query `"camra"`, 20 runs on JVM |
| **Cold Start (Debug, Emulator)** | — | `3,664 ms` | `< 250 ms` (release) | Unminified debug APK, cold JIT, `Pixel_8_API_36` SwiftShader — release + Baseline Profile benchmark scheduled for Phase 5 |
| **Idle RAM (Debug, Emulator)** | — | `125.2 MB` total PSS (`14.5 MB` Java, `11.9 MB` Native, `42.3 MB` Code) | `50–80 MB` (release) | Debug dex/tooling inflates `Code` PSS; runtime heap is ~`31.5 MB` total |
| **Room Instrumented Tests** | — | **4/4 PASS** | Pass | Verified CRUD, FK cascades, history pruning, and `MIGRATION_1_2` on Android 16 |
| **Background Services** | 0 | **0** | 0 | Zero polling, zero wake locks, zero `INTERNET` permission |

## Phase 3 Measured Snapshot (2026-12-26, Live Core UX)

| Metric | Value | Notes |
|---|---|---|
| **Debug APK** | `39.19 MB` | Unminified debug build |
| **Release APK (R8 full mode)** | **`3.68 MB`** | Includes 680 KB wallpaper + 6 TTF fonts + Home/Drawer/Search/Folder UI (`< 10 MB` target) |
| **Idle RAM (Debug, Emulator Home)** | `174.0 MB` total PSS (`15.9 MB` Java, `21.4 MB` Native, `96.0 MB` Code) | Unminified debug dex/tooling inflates `Code` PSS; runtime heap is **`~37.3 MB`** |
| **Cold Start (Debug, Emulator)** | `5,314 ms` | Unminified debug APK + cold JIT on SwiftShader; release + Baseline Profile benchmark runs in Phase 5 |
| **Drawer Scroll `gfxinfo` (Debug)** | `21` frames, `90th = 121 ms` | Expected on software SwiftShader GPU + unminified debug Compose; hardware GPU + R8 + Baseline Profiles measured in Phase 5 |
| **Crashes (`logcat`)** | **`0` (`NO_CRASHES`)** | Verified live across Home, Context Sheet, App Launch, Drawer, and Search |
