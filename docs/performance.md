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
