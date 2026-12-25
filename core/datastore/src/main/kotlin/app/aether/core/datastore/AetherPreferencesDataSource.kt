package app.aether.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.aetherDataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_prefs")

/**
 * Typed Preferences DataStore wrapper — zero blocking SharedPreferences calls.
 */
@Singleton
class AetherPreferencesDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val THEME_POLARITY = stringPreferencesKey("theme_polarity")
        val SURFACE_THEME = stringPreferencesKey("surface_theme")
        val ICON_PACK_MODE = stringPreferencesKey("icon_pack_mode")
        val ICON_MASK_SHAPE = stringPreferencesKey("icon_mask_shape")
        val WALLPAPER_ID = stringPreferencesKey("wallpaper_id")
        val SCRIM_ALPHA = floatPreferencesKey("scrim_alpha")
        val ONE_HANDED_MODE = booleanPreferencesKey("one_handed_mode")
        val SHOW_ICONS_ON_HOME = booleanPreferencesKey("show_icons_on_home")
        val REDUCE_ANIMATIONS = booleanPreferencesKey("reduce_animations")
        val SEARCH_HISTORY_BOOST = booleanPreferencesKey("search_history_boost")
        val NOTIFICATION_DOTS = booleanPreferencesKey("notification_dots")
        val INLINE_PREVIEWS = booleanPreferencesKey("inline_previews")
        val HAPTIC_GESTURES = booleanPreferencesKey("haptic_gestures")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    val preferences: Flow<LauncherPreferences> = context.aetherDataStore.data.map { prefs ->
        LauncherPreferences(
            themePolarity = prefs[Keys.THEME_POLARITY].toEnumOrDefault(ThemePolarity.DARK),
            surfaceTheme = prefs[Keys.SURFACE_THEME].toEnumOrDefault(SurfaceTheme.OBSIDIAN_NEUTRAL),
            iconPackMode = prefs[Keys.ICON_PACK_MODE].toEnumOrDefault(IconPackMode.AETHER_MONOCHROME),
            iconMaskShape = prefs[Keys.ICON_MASK_SHAPE].toEnumOrDefault(IconMaskShape.SQUIRCLE),
            wallpaperId = prefs[Keys.WALLPAPER_ID] ?: "obsidian_ridge",
            scrimAlpha = (prefs[Keys.SCRIM_ALPHA] ?: 0.75f).coerceIn(0f, 1f),
            oneHandedMode = prefs[Keys.ONE_HANDED_MODE] ?: true,
            showIconsOnHome = prefs[Keys.SHOW_ICONS_ON_HOME] ?: true,
            reduceAnimations = prefs[Keys.REDUCE_ANIMATIONS] ?: false,
            searchHistoryBoost = prefs[Keys.SEARCH_HISTORY_BOOST] ?: true,
            notificationDotsEnabled = prefs[Keys.NOTIFICATION_DOTS] ?: true,
            inlinePreviewsEnabled = prefs[Keys.INLINE_PREVIEWS] ?: true,
            hapticGesturesEnabled = prefs[Keys.HAPTIC_GESTURES] ?: true,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
        )
    }

    suspend fun getSnapshot(): LauncherPreferences = preferences.first()

    suspend fun setThemePolarity(polarity: ThemePolarity) {
        context.aetherDataStore.edit { it[Keys.THEME_POLARITY] = polarity.name }
    }

    suspend fun setSurfaceTheme(theme: SurfaceTheme) {
        context.aetherDataStore.edit { it[Keys.SURFACE_THEME] = theme.name }
    }

    suspend fun setIconPackMode(mode: IconPackMode) {
        context.aetherDataStore.edit { it[Keys.ICON_PACK_MODE] = mode.name }
    }

    suspend fun setIconMaskShape(shape: IconMaskShape) {
        context.aetherDataStore.edit { it[Keys.ICON_MASK_SHAPE] = shape.name }
    }

    suspend fun setWallpaper(wallpaperId: String) {
        context.aetherDataStore.edit { it[Keys.WALLPAPER_ID] = wallpaperId }
    }

    suspend fun setScrimAlpha(alpha: Float) {
        context.aetherDataStore.edit { it[Keys.SCRIM_ALPHA] = alpha.coerceIn(0f, 1f) }
    }

    suspend fun setOneHandedMode(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.ONE_HANDED_MODE] = enabled }
    }

    suspend fun setShowIconsOnHome(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.SHOW_ICONS_ON_HOME] = enabled }
    }

    suspend fun setReduceAnimations(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.REDUCE_ANIMATIONS] = enabled }
    }

    suspend fun setSearchHistoryBoost(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.SEARCH_HISTORY_BOOST] = enabled }
    }

    suspend fun setNotificationDotsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.NOTIFICATION_DOTS] = enabled }
    }

    suspend fun setInlinePreviewsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.INLINE_PREVIEWS] = enabled }
    }

    suspend fun setHapticGesturesEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.HAPTIC_GESTURES] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.aetherDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun replaceAll(prefs: LauncherPreferences) {
        context.aetherDataStore.edit { dst ->
            dst[Keys.THEME_POLARITY] = prefs.themePolarity.name
            dst[Keys.SURFACE_THEME] = prefs.surfaceTheme.name
            dst[Keys.ICON_PACK_MODE] = prefs.iconPackMode.name
            dst[Keys.ICON_MASK_SHAPE] = prefs.iconMaskShape.name
            dst[Keys.WALLPAPER_ID] = prefs.wallpaperId
            dst[Keys.SCRIM_ALPHA] = prefs.scrimAlpha.coerceIn(0f, 1f)
            dst[Keys.ONE_HANDED_MODE] = prefs.oneHandedMode
            dst[Keys.SHOW_ICONS_ON_HOME] = prefs.showIconsOnHome
            dst[Keys.REDUCE_ANIMATIONS] = prefs.reduceAnimations
            dst[Keys.SEARCH_HISTORY_BOOST] = prefs.searchHistoryBoost
            dst[Keys.NOTIFICATION_DOTS] = prefs.notificationDotsEnabled
            dst[Keys.INLINE_PREVIEWS] = prefs.inlinePreviewsEnabled
            dst[Keys.HAPTIC_GESTURES] = prefs.hapticGesturesEnabled
            dst[Keys.ONBOARDING_COMPLETED] = prefs.onboardingCompleted
        }
    }

    private inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T =
        this?.let { raw -> runCatching { enumValueOf<T>(raw) }.getOrNull() } ?: default
}
