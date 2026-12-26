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
}
