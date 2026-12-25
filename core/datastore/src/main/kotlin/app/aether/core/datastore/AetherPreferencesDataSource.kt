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
            scrimAlpha = prefs[Keys.SCRIM_ALPHA] ?: 0.75f,
            oneHandedMode = prefs[Keys.ONE_HANDED_MODE] ?: true,
            notificationDotsEnabled = prefs[Keys.NOTIFICATION_DOTS] ?: true,
            inlinePreviewsEnabled = prefs[Keys.INLINE_PREVIEWS] ?: true,
            hapticGesturesEnabled = prefs[Keys.HAPTIC_GESTURES] ?: true,
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
        )
    }

    suspend fun setThemePolarity(polarity: ThemePolarity) {
        context.aetherDataStore.edit { it[Keys.THEME_POLARITY] = polarity.name }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.aetherDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    private inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T =
        this?.let { raw -> runCatching { enumValueOf<T>(raw) }.getOrNull() } ?: default
}
