package app.aether.core.data

import app.aether.core.datastore.AetherPreferencesDataSource
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central repository mediating typed DataStore preferences.
 */
@Singleton
class PreferencesRepository @Inject constructor(
    private val dataSource: AetherPreferencesDataSource,
) {
    val preferences: Flow<LauncherPreferences> = dataSource.preferences

    suspend fun getSnapshot(): LauncherPreferences = dataSource.getSnapshot()

    suspend fun setThemePolarity(polarity: ThemePolarity) = dataSource.setThemePolarity(polarity)

    suspend fun setSurfaceTheme(theme: SurfaceTheme) = dataSource.setSurfaceTheme(theme)

    suspend fun setIconPackMode(mode: IconPackMode) = dataSource.setIconPackMode(mode)

    suspend fun setIconMaskShape(shape: IconMaskShape) = dataSource.setIconMaskShape(shape)

    suspend fun setWallpaper(wallpaperId: String) = dataSource.setWallpaper(wallpaperId)

    suspend fun setCustomWallpaper(path: String?, version: Long) =
        dataSource.setCustomWallpaper(path, version)

    suspend fun setWallpaperScaleMode(mode: WallpaperScaleMode) =
        dataSource.setWallpaperScaleMode(mode)

    suspend fun setWallpaperTransform(zoom: Float, offsetX: Float, offsetY: Float) =
        dataSource.setWallpaperTransform(zoom, offsetX, offsetY)

    suspend fun setWallpaperZoom(zoom: Float) = dataSource.setWallpaperZoom(zoom)

    suspend fun setWallpaperOffset(offsetX: Float, offsetY: Float) =
        dataSource.setWallpaperOffset(offsetX, offsetY)

    suspend fun resetWallpaperFraming() = dataSource.resetWallpaperFraming()

    suspend fun setScrimAlpha(alpha: Float) = dataSource.setScrimAlpha(alpha)

    suspend fun setScrimTone(tone: WallpaperScrimTone) = dataSource.setScrimTone(tone)

    suspend fun setGradientVignetteEnabled(enabled: Boolean) =
        dataSource.setGradientVignetteEnabled(enabled)

    suspend fun setTextShadowEnabled(enabled: Boolean) = dataSource.setTextShadowEnabled(enabled)

    suspend fun setStarParticlesEnabled(enabled: Boolean) =
        dataSource.setStarParticlesEnabled(enabled)

    suspend fun setTwinkleEnabled(enabled: Boolean) = dataSource.setTwinkleEnabled(enabled)

    suspend fun setGlowEffectsEnabled(enabled: Boolean) = dataSource.setGlowEffectsEnabled(enabled)

    suspend fun setClockAnimationsEnabled(enabled: Boolean) =
        dataSource.setClockAnimationsEnabled(enabled)

    suspend fun setListAnimationsEnabled(enabled: Boolean) =
        dataSource.setListAnimationsEnabled(enabled)

    suspend fun setAmbientBackgroundEffectsEnabled(enabled: Boolean) =
        dataSource.setAmbientBackgroundEffectsEnabled(enabled)

    suspend fun setOneHandedMode(enabled: Boolean) = dataSource.setOneHandedMode(enabled)

    suspend fun setShowIconsOnHome(enabled: Boolean) = dataSource.setShowIconsOnHome(enabled)

    suspend fun setReduceAnimations(enabled: Boolean) = dataSource.setReduceAnimations(enabled)

    suspend fun setSearchHistoryBoost(enabled: Boolean) = dataSource.setSearchHistoryBoost(enabled)

    suspend fun setNotificationDotsEnabled(enabled: Boolean) =
        dataSource.setNotificationDotsEnabled(enabled)

    suspend fun setInlinePreviewsEnabled(enabled: Boolean) =
        dataSource.setInlinePreviewsEnabled(enabled)

    suspend fun setHapticGesturesEnabled(enabled: Boolean) =
        dataSource.setHapticGesturesEnabled(enabled)

    suspend fun setOnboardingCompleted(completed: Boolean) =
        dataSource.setOnboardingCompleted(completed)

    suspend fun replaceAll(prefs: LauncherPreferences) = dataSource.replaceAll(prefs)
}
