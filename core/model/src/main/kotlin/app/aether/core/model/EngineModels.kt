package app.aether.core.model

import kotlinx.serialization.Serializable

/**
 * Immutable search result union returned by the offline KISS-inspired search engine.
 */
sealed interface SearchResult {
    val stableKey: String
    val score: Int

    data class AppMatch(
        val app: AppEntry,
        override val score: Int,
        val matchIndices: List<Int> = emptyList(),
    ) : SearchResult {
        override val stableKey: String get() = "app:${app.key}"
    }

    data class QuickCalc(
        val expression: String,
        val formattedResult: String,
        override val score: Int = 10_000,
    ) : SearchResult {
        override val stableKey: String get() = "calc:$expression"
    }

    data class SettingShortcut(
        val id: String,
        val title: String,
        val subtitle: String,
        val routeKey: String,
        override val score: Int,
    ) : SearchResult {
        override val stableKey: String get() = "setting:$id"
    }
}

/**
 * Aggregated launch statistics derived from Room launch_history.
 */
data class AppUsageStat(
    val appKey: String,
    val launchCount: Int,
    val lastLaunchedMs: Long,
)

/**
 * Cache key for Aether's two-layer icon engine (memory LRU + disk).
 * Never stored in Room.
 */
data class IconCacheKey(
    val appKey: String,
    val packMode: IconPackMode,
    val maskShape: IconMaskShape,
    val sizePx: Int,
    val versionCode: Long,
    val externalPackPackage: String? = null,
    val overrideDrawableKey: String? = null,
) {
    val memoryKey: String
        get() = "$appKey|${packMode.name}|${maskShape.name}|$sizePx|$versionCode|${externalPackPackage.orEmpty()}|${overrideDrawableKey.orEmpty()}"
}

/**
 * Versioned JSON backup payload — strictly excludes binaries, icons, and temp files.
 */
@Serializable
data class AetherBackup(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val appVersion: String,
    val exportedAtIso: String,
    val preferences: LauncherPreferences = LauncherPreferences(),
    val appCustomizations: List<BackupAppCustomization> = emptyList(),
    val folders: List<BackupFolder> = emptyList(),
    val gestures: List<GestureBinding> = emptyList(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        const val MAX_BACKUP_BYTES = 2 * 1024 * 1024 // 2 MB strict import cap
    }
}

@Serializable
data class BackupAppCustomization(
    val key: String,
    val customLabel: String? = null,
    val isPinnedHome: Boolean = false,
    val homeRank: Int = -1,
    val isPinnedDrawer: Boolean = false,
    val drawerRank: Int = -1,
    val isHidden: Boolean = false,
)

@Serializable
data class BackupFolder(
    val title: String,
    val homeRank: Int,
    val itemKeys: List<String> = emptyList(),
)
