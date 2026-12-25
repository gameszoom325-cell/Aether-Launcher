package app.aether.core.data

import app.aether.core.datastore.AetherPreferencesDataSource
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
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

    suspend fun setScrimAlpha(alpha: Float) = dataSource.setScrimAlpha(alpha)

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
