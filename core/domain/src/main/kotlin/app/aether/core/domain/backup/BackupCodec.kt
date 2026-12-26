package app.aether.core.domain.backup

import app.aether.core.model.AetherBackup
import kotlinx.serialization.json.Json

/**
 * Safe versioned JSON codec for Aether Launcher backups.
 * Enforces byte-size caps, schema version checks, and clean sanitization.
 */
object BackupCodec {
    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        ignoreUnknownKeys = true
    }

    sealed interface DecodeResult {
        data class Success(val backup: AetherBackup) : DecodeResult
        data class Error(val reason: String) : DecodeResult
    }

    fun encode(backup: AetherBackup): String = json.encodeToString(AetherBackup.serializer(), backup)

    fun decode(rawBytes: ByteArray): DecodeResult {
        if (rawBytes.isEmpty()) return DecodeResult.Error("Backup file is empty.")
        if (rawBytes.size > AetherBackup.MAX_BACKUP_BYTES) {
            return DecodeResult.Error("Backup exceeds maximum allowed size (2 MB).")
        }
        return decode(rawBytes.decodeToString())
    }

    fun decode(rawJson: String): DecodeResult {
        val bytes = rawJson.encodeToByteArray()
        if (bytes.isEmpty()) return DecodeResult.Error("Backup file is empty.")
        if (bytes.size > AetherBackup.MAX_BACKUP_BYTES) {
            return DecodeResult.Error("Backup exceeds maximum allowed size (2 MB).")
        }
        val rawObject = runCatching {
            json.parseToJsonElement(rawJson)
        }.getOrElse { error ->
            return DecodeResult.Error("Invalid backup JSON: ${error.message ?: "parse error"}")
        }
        val migratedJson = migrateLegacyIfNeeded(rawJson, rawObject) ?: rawJson
        val parsed = runCatching {
            json.decodeFromString(AetherBackup.serializer(), migratedJson)
        }.getOrElse { error ->
            return DecodeResult.Error("Invalid backup JSON: ${error.message ?: "parse error"}")
        }
        if (parsed.schemaVersion <= 0 || parsed.schemaVersion > AetherBackup.CURRENT_SCHEMA_VERSION) {
            return DecodeResult.Error(
                "Unsupported backup schema version ${parsed.schemaVersion} (max ${AetherBackup.CURRENT_SCHEMA_VERSION}).",
            )
        }
        // Sanitize numeric bounds (guarding NaN/Infinity) & strip blank keys defensively.
        val p = parsed.preferences
        val sanitized = parsed.copy(
            preferences = p.copy(
                scrimAlpha = p.scrimAlpha.safeClamp(0f, 1f, 0.15f),
                wallpaperZoom = p.wallpaperZoom.safeClamp(1.0f, 3.0f, 1.0f),
                wallpaperOffsetX = p.wallpaperOffsetX.safeClamp(-1f, 1f, 0f),
                wallpaperOffsetY = p.wallpaperOffsetY.safeClamp(-1f, 1f, 0f),
                wallpaperBlurDp = p.wallpaperBlurDp.safeClamp(0f, 24f, 0f),
                wallpaperOpacity = p.wallpaperOpacity.safeClamp(0.25f, 1.0f, 1.0f),
                drawerScrimAlpha = p.drawerScrimAlpha.safeClamp(0f, 1f, 0.42f),
                drawerWallpaperZoom = p.drawerWallpaperZoom.safeClamp(1.0f, 3.0f, 1.0f),
                drawerWallpaperOffsetX = p.drawerWallpaperOffsetX.safeClamp(-1f, 1f, 0f),
                drawerWallpaperOffsetY = p.drawerWallpaperOffsetY.safeClamp(-1f, 1f, 0f),
                drawerWallpaperBlurDp = p.drawerWallpaperBlurDp.safeClamp(0f, 24f, 0f),
                drawerWallpaperOpacity = p.drawerWallpaperOpacity.safeClamp(0.25f, 1.0f, 1.0f),
                iconLabelScale = p.iconLabelScale.safeClamp(0.85f, 1.25f, 1.0f),
                homeClockScale = p.homeClockScale.safeClamp(0.75f, 1.40f, 1.0f),
                homeGridColumns = p.homeGridColumns.coerceIn(3, 5),
                homeIconSizeDp = p.homeIconSizeDp.coerceIn(32, 56),
                homeRowSpacingDp = p.homeRowSpacingDp.coerceIn(0, 12),
                drawerGridColumns = p.drawerGridColumns.coerceIn(3, 5),
                drawerIconSizeDp = p.drawerIconSizeDp.coerceIn(32, 56),
                drawerLabelScale = p.drawerLabelScale.safeClamp(0.80f, 1.35f, 1.0f),
                drawerSectionSpacingDp = p.drawerSectionSpacingDp.coerceIn(4, 28),
                drawerCustomOrder = p.drawerCustomOrder
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct(),
                iconOverrides = p.iconOverrides.entries
                    .filter { (k, v) -> k.isNotBlank() && v.isNotBlank() }
                    .associate { (k, v) -> k.trim() to v.trim() },
                recentWallpaperIds = p.recentWallpaperIds
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .take(8),
                recentSearchQueries = p.recentSearchQueries
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .take(8),
            ),
            appCustomizations = parsed.appCustomizations.filter { it.key.isNotBlank() }.distinctBy { it.key },
            folders = parsed.folders.mapNotNull { folder ->
                val title = folder.title.trim()
                if (title.isEmpty()) null
                else folder.copy(title = title, itemKeys = folder.itemKeys.filter { it.isNotBlank() }.distinct())
            },
        )
        return DecodeResult.Success(sanitized)
    }

    private fun Float.safeClamp(min: Float, max: Float, fallback: Float): Float =
        if (isFinite()) coerceIn(min, max) else fallback

    /**
     * Schema migration hook for future backup format versions (e.g., v1 -> v2).
     * Currently normalizes legacy missing `schemaVersion` fields to v1.
     */
    private fun migrateLegacyIfNeeded(
        rawJson: String,
        element: kotlinx.serialization.json.JsonElement,
    ): String? {
        val obj = element as? kotlinx.serialization.json.JsonObject ?: return null
        if ("schemaVersion" in obj) return rawJson
        val patched = kotlinx.serialization.json.buildJsonObject {
            put("schemaVersion", kotlinx.serialization.json.JsonPrimitive(1))
            for ((k, v) in obj) put(k, v)
        }
        return json.encodeToString(kotlinx.serialization.json.JsonObject.serializer(), patched)
    }
}
