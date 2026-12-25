# Contributing to Aether Launcher

Thank you for contributing to Aether Launcher! We build Aether with a strict priority order:

1. **Speed** (fast cold start)
2. **RAM efficiency** (50–80 MB idle PSS target)
3. **Battery life** (zero background polling)
4. **Smooth 120Hz UI**
5. **Features**

## Getting Started

1. Install **Android Studio Rabbit 3+** (or JDK 21 + Android SDK API 36/37).
2. Clone the repository and run `./gradlew assembleDebug testDebugUnitTest`.
3. Create a feature branch from `main` (e.g., `feat/home-favorites`, `fix/icon-cache-trim`).

## Commit Convention

Use Conventional Commits:

- `feat:` new user-facing capability (e.g., `feat: add launcher home screen`)
- `fix:` bug fix (e.g., `fix: resolve icon loading issue`)
- `perf:` measurable startup/RAM/frame-time optimization (e.g., `perf: optimize memory cache`)
- `docs:` documentation updates (e.g., `docs: update architecture`)
- `refactor:` internal restructuring with no behavior change
- `test:` unit, integration, or benchmark tests
- `chore:` build scripts, CI, dependencies

## Engineering Rules

- **Kotlin only** — clean, modular files; avoid giant classes.
- **No `INTERNET` permission** in the core launcher.
- **No unnecessary dependencies** — every added library must justify its APK size and startup impact (no `material-icons-extended`, no Accompanist, no reflection-heavy DI/JSON libs).
- **Respect module boundaries:** `:core:model` and `:core:domain` stay pure Kotlin JVM (no Android framework imports). Feature modules never depend on each other.
- **Compose performance:** use stable keys, lambda modifiers for animations, and avoid per-row blur effects.
- **Original code only:** do not copy code from third-party launchers.

## Pull Request Checklist

- [ ] `./gradlew testDebugUnitTest` passes
- [ ] `./gradlew assembleDebug` and `./gradlew assembleRelease` pass
- [ ] No new lint errors or unapproved permissions
- [ ] Updated docs/changelog if behavior or architecture changed
- [ ] Included screenshots or Perfetto/PSS notes for UI or performance changes
