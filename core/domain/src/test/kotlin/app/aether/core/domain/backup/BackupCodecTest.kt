package app.aether.core.domain.backup

import app.aether.core.model.AetherBackup
import app.aether.core.model.BackupAppCustomization
import app.aether.core.model.BackupFolder
import app.aether.core.model.GestureActionType
import app.aether.core.model.GestureBinding
import app.aether.core.model.GestureTrigger
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCodecTest {
    @Test
    fun roundTripsVersionedBackupAndExcludesBinaryData() {
        val original = AetherBackup(
            schemaVersion = 1,
            appVersion = "0.1.0",
            exportedAtIso = "2026-12-26T00:00:00Z",
            preferences = LauncherPreferences(
                themePolarity = ThemePolarity.DARK,
                surfaceTheme = SurfaceTheme.OBSIDIAN_NEUTRAL,
                scrimAlpha = 0.72f,
            ),
            appCustomizations = listOf(
                BackupAppCustomization(
                    key = "org.thoughtcrime.securesms/.Main#0",
                    isPinnedHome = true,
                    homeRank = 0,
                ),
            ),
            folders = listOf(
                BackupFolder(title = "Dev Tools", homeRank = 7, itemKeys = listOf("com.termux/.App#0")),
            ),
            gestures = listOf(
                GestureBinding(GestureTrigger.SWIPE_UP, GestureActionType.OPEN_APP_DRAWER),
            ),
        )

        val json = BackupCodec.encode(original)
        val decoded = BackupCodec.decode(json)
        assertTrue(decoded is BackupCodec.DecodeResult.Success)
        val parsed = (decoded as BackupCodec.DecodeResult.Success).backup
        assertEquals(original, parsed)
    }

    @Test
    fun rejectsFutureSchemaAndOversizedOrCorruptPayloads() {
        val future = """{"schemaVersion":99,"appVersion":"9.0.0","exportedAtIso":"2026-12-26T00:00:00Z"}"""
        assertTrue(BackupCodec.decode(future) is BackupCodec.DecodeResult.Error)

        val corrupt = "{not valid json"
        assertTrue(BackupCodec.decode(corrupt) is BackupCodec.DecodeResult.Error)

        val huge = ByteArray(AetherBackup.MAX_BACKUP_BYTES + 1) { ' '.code.toByte() }
        assertTrue(BackupCodec.decode(huge) is BackupCodec.DecodeResult.Error)
    }

    @Test
    fun sanitizesOutOfRangeScrimAlphaAndBlankFolderTitles() {
        val raw = """
            {
              "schemaVersion": 1,
              "appVersion": "0.1.0",
              "exportedAtIso": "2026-12-26T00:00:00Z",
              "preferences": { "scrimAlpha": 2.5 },
              "folders": [ { "title": "   ", "homeRank": 0 } ]
            }
        """.trimIndent()
        val decoded = BackupCodec.decode(raw) as BackupCodec.DecodeResult.Success
        assertEquals(1.0f, decoded.backup.preferences.scrimAlpha)
        assertTrue(decoded.backup.folders.isEmpty())
    }

    @Test
    fun migratesLegacyBackupMissingSchemaVersion() {
        val legacy = """
            {
              "appVersion": "0.0.9",
              "exportedAtIso": "2026-12-20T00:00:00Z",
              "preferences": { "themePolarity": "LIGHT" }
            }
        """.trimIndent()
        val decoded = BackupCodec.decode(legacy) as BackupCodec.DecodeResult.Success
        assertEquals(1, decoded.backup.schemaVersion)
        assertEquals(ThemePolarity.LIGHT, decoded.backup.preferences.themePolarity)
    }

    @Test
    fun sanitizesOutOfRangeWallpaperFramingAndDefaultsEffects() {
        val raw = """
            {
              "schemaVersion": 1,
              "appVersion": "0.1.1",
              "exportedAtIso": "2026-12-26T00:00:00Z",
              "preferences": {
                "wallpaperZoom": 9.5,
                "wallpaperOffsetX": -4.0,
                "wallpaperOffsetY": 3.2
              }
            }
        """.trimIndent()
        val decoded = BackupCodec.decode(raw) as BackupCodec.DecodeResult.Success
        assertEquals(3.0f, decoded.backup.preferences.wallpaperZoom)
        assertEquals(-1.0f, decoded.backup.preferences.wallpaperOffsetX)
        assertEquals(1.0f, decoded.backup.preferences.wallpaperOffsetY)
        assertEquals(false, decoded.backup.preferences.starParticlesEnabled)
        assertEquals(true, decoded.backup.preferences.clockAnimationsEnabled)
    }

    @Test
    fun roundTripsFontPreferencesAndDefaultsForLegacyBackups() {
        val original = AetherBackup(
            schemaVersion = 1,
            appVersion = "0.1.2",
            exportedAtIso = "2026-12-26T00:00:00Z",
            preferences = LauncherPreferences(
                fontFamily = app.aether.core.model.AppFontFamily.GRENZE_GOTISCH,
                fontApplyScope = app.aether.core.model.FontApplyScope.CLOCK_ONLY,
            ),
        )
        val decoded = BackupCodec.decode(BackupCodec.encode(original)) as BackupCodec.DecodeResult.Success
        assertEquals(app.aether.core.model.AppFontFamily.GRENZE_GOTISCH, decoded.backup.preferences.fontFamily)
        assertEquals(app.aether.core.model.FontApplyScope.CLOCK_ONLY, decoded.backup.preferences.fontApplyScope)

        val legacy = """{"schemaVersion":1,"appVersion":"0.1.0","exportedAtIso":"2026-12-20T00:00:00Z"}"""
        val legacyDecoded = BackupCodec.decode(legacy) as BackupCodec.DecodeResult.Success
        assertEquals(app.aether.core.model.AppFontFamily.PLUS_JAKARTA_SANS, legacyDecoded.backup.preferences.fontFamily)
        assertEquals(app.aether.core.model.FontApplyScope.ALL, legacyDecoded.backup.preferences.fontApplyScope)
    }

    @Test
    fun roundTripsAndSanitizesPhase4And5Preferences() {
        val original = AetherBackup(
            schemaVersion = 1,
            appVersion = "0.2.0",
            exportedAtIso = "2026-12-26T08:00:00Z",
            preferences = LauncherPreferences(
                fontWeight = app.aether.core.model.AppFontWeight.SEMIBOLD,
                wallpaperBlurDp = 12f,
                wallpaperOpacity = 0.85f,
                drawerWallpaperBlurDp = 18f,
                drawerWallpaperOpacity = 0.70f,
                recentWallpaperIds = listOf("aurora_nebula", "wp_123"),
                useWallpaperAccent = true,
                extractedAccentArgb = 0xFF22D3EEL,
                extractedSecondaryArgb = 0xFF8B5CF6L,
            ),
        )
        val decoded = BackupCodec.decode(BackupCodec.encode(original)) as BackupCodec.DecodeResult.Success
        assertEquals(app.aether.core.model.AppFontWeight.SEMIBOLD, decoded.backup.preferences.fontWeight)
        assertEquals(12f, decoded.backup.preferences.wallpaperBlurDp)
        assertEquals(0.85f, decoded.backup.preferences.wallpaperOpacity)
        assertEquals(18f, decoded.backup.preferences.drawerWallpaperBlurDp)
        assertEquals(0.70f, decoded.backup.preferences.drawerWallpaperOpacity)
        assertEquals(listOf("aurora_nebula", "wp_123"), decoded.backup.preferences.recentWallpaperIds)
        assertEquals(true, decoded.backup.preferences.useWallpaperAccent)
        assertEquals(0xFF22D3EEL, decoded.backup.preferences.extractedAccentArgb)

        val outOfRange = """
            {
              "schemaVersion": 1,
              "appVersion": "0.2.0",
              "exportedAtIso": "2026-12-26T08:00:00Z",
              "preferences": {
                "wallpaperBlurDp": 99.0,
                "wallpaperOpacity": 0.01,
                "drawerWallpaperBlurDp": -5.0,
                "drawerWallpaperOpacity": 3.5,
                "recentWallpaperIds": ["a", "a", " ", "b", "c", "d", "e", "f", "g", "h", "i"]
              }
            }
        """.trimIndent()
        val clamped = (BackupCodec.decode(outOfRange) as BackupCodec.DecodeResult.Success).backup.preferences
        assertEquals(24f, clamped.wallpaperBlurDp)
        assertEquals(0.25f, clamped.wallpaperOpacity)
        assertEquals(0f, clamped.drawerWallpaperBlurDp)
        assertEquals(1.0f, clamped.drawerWallpaperOpacity)
        assertEquals(8, clamped.recentWallpaperIds.size)
        assertEquals("a", clamped.recentWallpaperIds.first())
    }

    @Test
    fun roundTripsAndSanitizesPhase7Preferences() {
        val original = AetherBackup(
            schemaVersion = 1,
            appVersion = "0.2.0",
            exportedAtIso = "2026-12-26T08:30:00Z",
            preferences = LauncherPreferences(
                iconPackPackage = "com.example.iconpack",
                iconOverrides = mapOf("com.app/.Main#0" to "com.example.iconpack:ic_custom"),
                homeClockScale = 1.25f,
                homeDateFormat = app.aether.core.model.HomeDateFormat.FULL,
                homeWidgetPosition = app.aether.core.model.HomeWidgetPosition.ABOVE_APPS,
                folderIconPreviewMode = app.aether.core.model.FolderIconPreviewMode.STACK,
            ),
        )
        val decoded = (BackupCodec.decode(BackupCodec.encode(original)) as BackupCodec.DecodeResult.Success).backup.preferences
        assertEquals("com.example.iconpack", decoded.iconPackPackage)
        assertEquals(mapOf("com.app/.Main#0" to "com.example.iconpack:ic_custom"), decoded.iconOverrides)
        assertEquals(1.25f, decoded.homeClockScale)
        assertEquals(app.aether.core.model.HomeDateFormat.FULL, decoded.homeDateFormat)
        assertEquals(app.aether.core.model.HomeWidgetPosition.ABOVE_APPS, decoded.homeWidgetPosition)
        assertEquals(app.aether.core.model.FolderIconPreviewMode.STACK, decoded.folderIconPreviewMode)

        val bad = """
            {
              "schemaVersion": 1,
              "appVersion": "0.2.0",
              "exportedAtIso": "2026-12-26T08:30:00Z",
              "preferences": {
                "homeClockScale": 9.0,
                "iconOverrides": {"": "bad", "ok": "  ", "good": "pkg:ic_ok"}
              }
            }
        """.trimIndent()
        val sanitized = (BackupCodec.decode(bad) as BackupCodec.DecodeResult.Success).backup.preferences
        assertEquals(1.40f, sanitized.homeClockScale)
        assertEquals(mapOf("good" to "pkg:ic_ok"), sanitized.iconOverrides)
    }

    @Test
    fun roundTripsPhase10GestureAndAnimationPreferences() {
        val original = AetherBackup(
            schemaVersion = 1,
            appVersion = "1.0.0",
            exportedAtIso = "2026-12-26T08:50:00Z",
            preferences = LauncherPreferences(
                gesturesEnabled = false,
                animationIntensity = app.aether.core.model.AnimationIntensity.SUBTLE,
                hapticGesturesEnabled = false,
            ),
            gestures = listOf(
                GestureBinding(GestureTrigger.SWIPE_LEFT, GestureActionType.OPEN_WIDGETS),
                GestureBinding(GestureTrigger.TWO_FINGER_TAP, GestureActionType.OPEN_QUICK_SETTINGS),
            ),
        )
        val decoded = BackupCodec.decode(BackupCodec.encode(original)) as BackupCodec.DecodeResult.Success
        assertEquals(false, decoded.backup.preferences.gesturesEnabled)
        assertEquals(app.aether.core.model.AnimationIntensity.SUBTLE, decoded.backup.preferences.animationIntensity)
        assertEquals(false, decoded.backup.preferences.hapticGesturesEnabled)
        assertEquals(2, decoded.backup.gestures.size)
        assertEquals(GestureTrigger.SWIPE_LEFT, decoded.backup.gestures[0].trigger)

        val legacy = """{"schemaVersion":1,"appVersion":"0.1.0","exportedAtIso":"2026-12-20T00:00:00Z"}"""
        val legacyPrefs = (BackupCodec.decode(legacy) as BackupCodec.DecodeResult.Success).backup.preferences
        assertEquals(true, legacyPrefs.gesturesEnabled)
        assertEquals(app.aether.core.model.AnimationIntensity.SMOOTH, legacyPrefs.animationIntensity)
    }

    @Test
    fun roundTripsAndSanitizesPhase11AppOrganization() {
        val original = AetherBackup(
            schemaVersion = 1,
            appVersion = "1.0.0",
            exportedAtIso = "2026-12-26T09:00:00Z",
            preferences = LauncherPreferences(
                drawerSortMode = app.aether.core.model.DrawerSortMode.CUSTOM,
                drawerLabelScale = 1.2f,
                drawerSectionSpacingDp = 22,
                drawerShowCategories = true,
                drawerCustomOrder = listOf("a/.M#0", "b/.M#0"),
            ),
            folders = listOf(
                BackupFolder(title = "Work", homeRank = 0, itemKeys = listOf("a/.M#0", "a/.M#0", "b/.M#0")),
            ),
        )
        val decoded = BackupCodec.decode(BackupCodec.encode(original)) as BackupCodec.DecodeResult.Success
        assertEquals(app.aether.core.model.DrawerSortMode.CUSTOM, decoded.backup.preferences.drawerSortMode)
        assertEquals(1.2f, decoded.backup.preferences.drawerLabelScale)
        assertEquals(22, decoded.backup.preferences.drawerSectionSpacingDp)
        assertEquals(true, decoded.backup.preferences.drawerShowCategories)
        assertEquals(listOf("a/.M#0", "b/.M#0"), decoded.backup.preferences.drawerCustomOrder)
        assertEquals(listOf("a/.M#0", "b/.M#0"), decoded.backup.folders[0].itemKeys)

        val bad = """
            {
              "schemaVersion": 1,
              "appVersion": "1.0.0",
              "exportedAtIso": "2026-12-26T09:00:00Z",
              "preferences": {
                "drawerLabelScale": 9.0,
                "drawerSectionSpacingDp": 99,
                "drawerCustomOrder": ["x", " ", "x", "y"]
              }
            }
        """.trimIndent()
        val sanitized = (BackupCodec.decode(bad) as BackupCodec.DecodeResult.Success).backup.preferences
        assertEquals(1.35f, sanitized.drawerLabelScale)
        assertEquals(28, sanitized.drawerSectionSpacingDp)
        assertEquals(listOf("x", "y"), sanitized.drawerCustomOrder)
    }
}
