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
        // Sanitize numeric bounds & strip blank keys defensively.
        val sanitized = parsed.copy(
            preferences = parsed.preferences.copy(
                scrimAlpha = parsed.preferences.scrimAlpha.coerceIn(0f, 1f),
                wallpaperZoom = parsed.preferences.wallpaperZoom.coerceIn(1.0f, 3.0f),
                wallpaperOffsetX = parsed.preferences.wallpaperOffsetX.coerceIn(-1f, 1f),
                wallpaperOffsetY = parsed.preferences.wallpaperOffsetY.coerceIn(-1f, 1f),
            ),
            appCustomizations = parsed.appCustomizations.filter { it.key.isNotBlank() },
            folders = parsed.folders.mapNotNull { folder ->
                val title = folder.title.trim()
                if (title.isEmpty()) null
                else folder.copy(title = title, itemKeys = folder.itemKeys.filter { it.isNotBlank() })
            },
        )
        return DecodeResult.Success(sanitized)
    }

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
