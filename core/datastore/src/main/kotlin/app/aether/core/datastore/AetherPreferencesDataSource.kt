package app.aether.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperPresets
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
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
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val CUSTOM_WALLPAPER_VERSION = longPreferencesKey("custom_wallpaper_version")
        val WALLPAPER_SCALE_MODE = stringPreferencesKey("wallpaper_scale_mode")
        val WALLPAPER_ZOOM = floatPreferencesKey("wallpaper_zoom")
        val WALLPAPER_OFFSET_X = floatPreferencesKey("wallpaper_offset_x")
        val WALLPAPER_OFFSET_Y = floatPreferencesKey("wallpaper_offset_y")
        val SCRIM_ALPHA = floatPreferencesKey("scrim_alpha")
        val SCRIM_TONE = stringPreferencesKey("scrim_tone")
        val GRADIENT_VIGNETTE = booleanPreferencesKey("gradient_vignette")
        val TEXT_SHADOW = booleanPreferencesKey("text_shadow")
        val STAR_PARTICLES = booleanPreferencesKey("star_particles")
        val TWINKLE_EFFECT = booleanPreferencesKey("twinkle_effect")
        val GLOW_EFFECTS = booleanPreferencesKey("glow_effects")
        val CLOCK_ANIMATIONS = booleanPreferencesKey("clock_animations")
        val LIST_ANIMATIONS = booleanPreferencesKey("list_animations")
        val AMBIENT_BG_EFFECTS = booleanPreferencesKey("ambient_bg_effects")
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
            wallpaperId = prefs[Keys.WALLPAPER_ID] ?: WallpaperPresets.DEFAULT,
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH]?.takeIf { it.isNotBlank() },
            customWallpaperVersion = prefs[Keys.CUSTOM_WALLPAPER_VERSION] ?: 0L,
            wallpaperScaleMode = prefs[Keys.WALLPAPER_SCALE_MODE].toEnumOrDefault(WallpaperScaleMode.CROP),
            wallpaperZoom = (prefs[Keys.WALLPAPER_ZOOM] ?: 1.0f).coerceIn(1.0f, 3.0f),
            wallpaperOffsetX = (prefs[Keys.WALLPAPER_OFFSET_X] ?: 0f).coerceIn(-1f, 1f),
            wallpaperOffsetY = (prefs[Keys.WALLPAPER_OFFSET_Y] ?: 0f).coerceIn(-1f, 1f),
            scrimAlpha = (prefs[Keys.SCRIM_ALPHA] ?: 0.65f).coerceIn(0f, 1f),
            scrimTone = prefs[Keys.SCRIM_TONE].toEnumOrDefault(WallpaperScrimTone.AUTO),
            gradientVignetteEnabled = prefs[Keys.GRADIENT_VIGNETTE] ?: true,
            textShadowEnabled = prefs[Keys.TEXT_SHADOW] ?: true,
            starParticlesEnabled = prefs[Keys.STAR_PARTICLES] ?: false,
            twinkleEnabled = prefs[Keys.TWINKLE_EFFECT] ?: false,
            glowEffectsEnabled = prefs[Keys.GLOW_EFFECTS] ?: true,
            clockAnimationsEnabled = prefs[Keys.CLOCK_ANIMATIONS] ?: true,
            listAnimationsEnabled = prefs[Keys.LIST_ANIMATIONS] ?: true,
            ambientBackgroundEffectsEnabled = prefs[Keys.AMBIENT_BG_EFFECTS] ?: true,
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

    suspend fun setCustomWallpaper(path: String?, version: Long) {
        context.aetherDataStore.edit { dst ->
            if (path.isNullOrBlank()) {
                dst.remove(Keys.CUSTOM_WALLPAPER_PATH)
                dst[Keys.CUSTOM_WALLPAPER_VERSION] = 0L
                if (dst[Keys.WALLPAPER_ID] == WallpaperPresets.GALLERY) {
                    dst[Keys.WALLPAPER_ID] = WallpaperPresets.DEFAULT
                }
            } else {
                dst[Keys.CUSTOM_WALLPAPER_PATH] = path
                dst[Keys.CUSTOM_WALLPAPER_VERSION] = version
                dst[Keys.WALLPAPER_ID] = WallpaperPresets.GALLERY
                dst[Keys.WALLPAPER_ZOOM] = 1.0f
                dst[Keys.WALLPAPER_OFFSET_X] = 0f
                dst[Keys.WALLPAPER_OFFSET_Y] = 0f
            }
        }
    }

    suspend fun setWallpaperScaleMode(mode: WallpaperScaleMode) {
        context.aetherDataStore.edit { it[Keys.WALLPAPER_SCALE_MODE] = mode.name }
    }

    suspend fun setWallpaperTransform(zoom: Float, offsetX: Float, offsetY: Float) {
        context.aetherDataStore.edit { dst ->
            dst[Keys.WALLPAPER_ZOOM] = zoom.coerceIn(1.0f, 3.0f)
            dst[Keys.WALLPAPER_OFFSET_X] = offsetX.coerceIn(-1f, 1f)
            dst[Keys.WALLPAPER_OFFSET_Y] = offsetY.coerceIn(-1f, 1f)
        }
    }

    suspend fun setWallpaperZoom(zoom: Float) {
        context.aetherDataStore.edit { it[Keys.WALLPAPER_ZOOM] = zoom.coerceIn(1.0f, 3.0f) }
    }

    suspend fun setWallpaperOffset(offsetX: Float, offsetY: Float) {
        context.aetherDataStore.edit { dst ->
            dst[Keys.WALLPAPER_OFFSET_X] = offsetX.coerceIn(-1f, 1f)
            dst[Keys.WALLPAPER_OFFSET_Y] = offsetY.coerceIn(-1f, 1f)
        }
    }

    suspend fun resetWallpaperFraming() {
        context.aetherDataStore.edit { dst ->
            dst[Keys.WALLPAPER_SCALE_MODE] = WallpaperScaleMode.CROP.name
            dst[Keys.WALLPAPER_ZOOM] = 1.0f
            dst[Keys.WALLPAPER_OFFSET_X] = 0f
            dst[Keys.WALLPAPER_OFFSET_Y] = 0f
        }
    }

    suspend fun setScrimAlpha(alpha: Float) {
        context.aetherDataStore.edit { it[Keys.SCRIM_ALPHA] = alpha.coerceIn(0f, 1f) }
    }

    suspend fun setScrimTone(tone: WallpaperScrimTone) {
        context.aetherDataStore.edit { it[Keys.SCRIM_TONE] = tone.name }
    }

    suspend fun setGradientVignetteEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.GRADIENT_VIGNETTE] = enabled }
    }

    suspend fun setTextShadowEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.TEXT_SHADOW] = enabled }
    }

    suspend fun setStarParticlesEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.STAR_PARTICLES] = enabled }
    }

    suspend fun setTwinkleEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.TWINKLE_EFFECT] = enabled }
    }

    suspend fun setGlowEffectsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.GLOW_EFFECTS] = enabled }
    }

    suspend fun setClockAnimationsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.CLOCK_ANIMATIONS] = enabled }
    }

    suspend fun setListAnimationsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.LIST_ANIMATIONS] = enabled }
    }

    suspend fun setAmbientBackgroundEffectsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.AMBIENT_BG_EFFECTS] = enabled }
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
            if (prefs.customWallpaperPath.isNullOrBlank()) {
                dst.remove(Keys.CUSTOM_WALLPAPER_PATH)
            } else {
                dst[Keys.CUSTOM_WALLPAPER_PATH] = prefs.customWallpaperPath!!
            }
            dst[Keys.CUSTOM_WALLPAPER_VERSION] = prefs.customWallpaperVersion
            dst[Keys.WALLPAPER_SCALE_MODE] = prefs.wallpaperScaleMode.name
            dst[Keys.WALLPAPER_ZOOM] = prefs.wallpaperZoom.coerceIn(1.0f, 3.0f)
            dst[Keys.WALLPAPER_OFFSET_X] = prefs.wallpaperOffsetX.coerceIn(-1f, 1f)
            dst[Keys.WALLPAPER_OFFSET_Y] = prefs.wallpaperOffsetY.coerceIn(-1f, 1f)
            dst[Keys.SCRIM_ALPHA] = prefs.scrimAlpha.coerceIn(0f, 1f)
            dst[Keys.SCRIM_TONE] = prefs.scrimTone.name
            dst[Keys.GRADIENT_VIGNETTE] = prefs.gradientVignetteEnabled
            dst[Keys.TEXT_SHADOW] = prefs.textShadowEnabled
            dst[Keys.STAR_PARTICLES] = prefs.starParticlesEnabled
            dst[Keys.TWINKLE_EFFECT] = prefs.twinkleEnabled
            dst[Keys.GLOW_EFFECTS] = prefs.glowEffectsEnabled
            dst[Keys.CLOCK_ANIMATIONS] = prefs.clockAnimationsEnabled
            dst[Keys.LIST_ANIMATIONS] = prefs.listAnimationsEnabled
            dst[Keys.AMBIENT_BG_EFFECTS] = prefs.ambientBackgroundEffectsEnabled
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
