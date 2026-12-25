# Build & Release Guide

## Prerequisites

- **JDK 21** (`JAVA_HOME` pointing to Temurin/OpenJDK 21)
- **Android SDK** with `platforms/android-37.1`, `platforms/android-36`, `build-tools/37.0.0`, `platform-tools`, `emulator`
- **Gradle Wrapper** (included; uses Gradle `9.9.4`)

## Local Build Commands

```bash
# Debug APK (for local testing; applicationIdSuffix = ".debug")
./gradlew assembleDebug

# Release APK (R8 full mode + resource shrinking enabled)
./gradlew assembleRelease

# Unit tests across all modules
./gradlew testDebugUnitTest

# Android Lint checks
./gradlew lintDebug
```

## Signing Configuration (Release APK)

Never commit `.jks` / `.keystore` files or `keystore.properties`!

Supply signing credentials via **either**:

1. **Environment variables (recommended for CI / GitHub Actions):**
   - `AETHER_KEYSTORE_PATH`
   - `AETHER_KEYSTORE_PASSWORD`
   - `AETHER_KEY_ALIAS`
   - `AETHER_KEY_PASSWORD`
2. **Local `keystore.properties` (git-ignored) at repo root:**
   ```properties
   storeFile=path/to/release.jks
   storePassword=...
   keyAlias=...
   keyPassword=...
   ```

When credentials are absent, `assembleRelease` produces an unsigned optimized APK for build verification.

## GitHub Release Workflow

Push a SemVer tag matching `v*.*.*` (e.g., `v0.1.0`, `v0.2.0`, `v1.0.0`):

```bash
git tag -a v0.1.0 -m "Release v0.1.0"
git push origin v0.1.0
```

GitHub Actions (`.github/workflows/release.yml`) will:
1. Build unit tests & R8-optimized release APK (signed if `KEYSTORE_BASE64` and signing secrets are configured).
2. Generate SHA-256 checksum and build info summary.
3. Attach the APK, checksum, and `docs/release-notes/vX.Y.Z.md` (if present) to the GitHub Release.
