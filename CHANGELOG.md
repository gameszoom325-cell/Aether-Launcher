# Changelog

All notable changes to Aether Launcher are documented in this file.
Format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and [Semantic Versioning](https://semver.org/).

## [Unreleased]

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
