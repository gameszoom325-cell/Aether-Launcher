package app.aether.core.data

import app.aether.core.datastore.AetherPreferencesDataSource
import app.aether.core.model.AccentPalette
import app.aether.core.model.AppFontFamily
import app.aether.core.model.FontApplyScope
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
import app.aether.core.model.WallpaperTarget
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepository @Inject constructor(
    private val dataSource: AetherPreferencesDataSource,
) {
    val preferences: Flow<LauncherPreferences> = dataSource.preferences

    suspend fun getSnapshot(): LauncherPreferences = dataSource.getSnapshot()

    suspend fun setThemePolarity(polarity: ThemePolarity) = dataSource.setThemePolarity(polarity)

    suspend fun setSurfaceTheme(theme: SurfaceTheme) = dataSource.setSurfaceTheme(theme)

    suspend fun setAccentPalette(palette: AccentPalette) = dataSource.setAccentPalette(palette)

    suspend fun setIconPackMode(mode: IconPackMode) = dataSource.setIconPackMode(mode)

    suspend fun setIconMaskShape(shape: IconMaskShape) = dataSource.setIconMaskShape(shape)

    suspend fun setIconLabelScale(scale: Float) = dataSource.setIconLabelScale(scale)

    suspend fun setIconPackPackage(packageName: String?) = dataSource.setIconPackPackage(packageName)

    suspend fun setIconOverride(appKey: String, drawableKey: String?) = dataSource.setIconOverride(appKey, drawableKey)

    suspend fun clearAllIconOverrides() = dataSource.clearAllIconOverrides()

    suspend fun setFontFamily(fontFamily: AppFontFamily) = dataSource.setFontFamily(fontFamily)

    suspend fun setClockFontFamily(fontFamily: AppFontFamily?) = dataSource.setClockFontFamily(fontFamily)

    suspend fun setHeadingFontFamily(fontFamily: AppFontFamily?) = dataSource.setHeadingFontFamily(fontFamily)

    suspend fun setUiFontFamily(fontFamily: AppFontFamily?) = dataSource.setUiFontFamily(fontFamily)

    suspend fun resetAppearanceToDefaults() = dataSource.resetAppearanceToDefaults()

    suspend fun setFontApplyScope(scope: FontApplyScope) = dataSource.setFontApplyScope(scope)

    suspend fun setFontWeight(weight: app.aether.core.model.AppFontWeight) = dataSource.setFontWeight(weight)

    suspend fun setCustomFont(path: String?, name: String?, version: Long, managedId: String? = null) =
        dataSource.setCustomFont(path, name, version, managedId)

    suspend fun setDrawerSameAsHome(same: Boolean) = dataSource.setDrawerSameAsHome(same)

    suspend fun applyWallpaperConfig(
        target: WallpaperTarget,
        wallpaperId: String,
        customWallpaperPath: String?,
        customWallpaperVersion: Long,
        scaleMode: WallpaperScaleMode,
        zoom: Float,
        offsetX: Float,
        offsetY: Float,
        scrimAlpha: Float,
        scrimTone: WallpaperScrimTone,
        gradientVignetteEnabled: Boolean,
        textShadowEnabled: Boolean,
        blurDp: Float = 0f,
        opacity: Float = 1.0f,
        libraryId: String? = null,
        applyBoth: Boolean = false,
        extractedAccentArgb: Long? = null,
        extractedSecondaryArgb: Long? = null,
    ) = dataSource.applyWallpaperConfig(
        target = target,
        wallpaperId = wallpaperId,
        customWallpaperPath = customWallpaperPath,
        customWallpaperVersion = customWallpaperVersion,
        scaleMode = scaleMode,
        zoom = zoom,
        offsetX = offsetX,
        offsetY = offsetY,
        scrimAlpha = scrimAlpha,
        scrimTone = scrimTone,
        gradientVignetteEnabled = gradientVignetteEnabled,
        textShadowEnabled = textShadowEnabled,
        blurDp = blurDp,
        opacity = opacity,
        libraryId = libraryId,
        applyBoth = applyBoth,
        extractedAccentArgb = extractedAccentArgb,
        extractedSecondaryArgb = extractedSecondaryArgb,
    )

    suspend fun setWallpaper(wallpaperId: String) = dataSource.setWallpaper(wallpaperId)

    suspend fun setCustomWallpaper(
        path: String?,
        version: Long,
        target: WallpaperTarget = WallpaperTarget.HOME,
    ) = dataSource.setCustomWallpaper(path, version, target)

    suspend fun setWallpaperAppearance(
        target: WallpaperTarget,
        blurDp: Float,
        scrimAlpha: Float,
        opacity: Float,
        scrimTone: WallpaperScrimTone,
    ) = dataSource.setWallpaperAppearance(target, blurDp, scrimAlpha, opacity, scrimTone)

    suspend fun setUseWallpaperAccent(enabled: Boolean) = dataSource.setUseWallpaperAccent(enabled)

    suspend fun setExtractedWallpaperColors(accentArgb: Long?, secondaryArgb: Long?) =
        dataSource.setExtractedWallpaperColors(accentArgb, secondaryArgb)

    suspend fun removeRecentWallpaperId(id: String) = dataSource.removeRecentWallpaperId(id)

    suspend fun resetWallpaperFraming(target: WallpaperTarget = WallpaperTarget.HOME) =
        dataSource.resetWallpaperFraming(target)

    suspend fun setScrimAlpha(alpha: Float) = dataSource.setScrimAlpha(alpha)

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

    suspend fun setGesturesEnabled(enabled: Boolean) =
        dataSource.setGesturesEnabled(enabled)

    suspend fun setAnimationIntensity(intensity: app.aether.core.model.AnimationIntensity) =
        dataSource.setAnimationIntensity(intensity)

    suspend fun setOnboardingCompleted(completed: Boolean) =
        dataSource.setOnboardingCompleted(completed)

    suspend fun setHomeClockStyle(style: app.aether.core.model.HomeClockStyle) =
        dataSource.setHomeClockStyle(style)

    suspend fun setHomeClockScale(scale: Float) = dataSource.setHomeClockScale(scale)

    suspend fun setHomeDateFormat(format: app.aether.core.model.HomeDateFormat) =
        dataSource.setHomeDateFormat(format)

    suspend fun setHomeWidgetPosition(position: app.aether.core.model.HomeWidgetPosition) =
        dataSource.setHomeWidgetPosition(position)

    suspend fun setHomeLayoutMode(mode: app.aether.core.model.HomeLayoutMode) =
        dataSource.setHomeLayoutMode(mode)

    suspend fun setHomeGridColumns(columns: Int) = dataSource.setHomeGridColumns(columns)

    suspend fun setHomeIconSizeDp(sizeDp: Int) = dataSource.setHomeIconSizeDp(sizeDp)

    suspend fun setHomeRowSpacingDp(spacingDp: Int) = dataSource.setHomeRowSpacingDp(spacingDp)

    suspend fun setHomeShowLabels(show: Boolean) = dataSource.setHomeShowLabels(show)

    suspend fun setDrawerLayoutMode(mode: app.aether.core.model.DrawerLayoutMode) =
        dataSource.setDrawerLayoutMode(mode)

    suspend fun setDrawerGridColumns(columns: Int) = dataSource.setDrawerGridColumns(columns)

    suspend fun setDrawerIconSizeDp(sizeDp: Int) = dataSource.setDrawerIconSizeDp(sizeDp)

    suspend fun setDrawerSortMode(mode: app.aether.core.model.DrawerSortMode) =
        dataSource.setDrawerSortMode(mode)

    suspend fun setDrawerShowLabels(show: Boolean) = dataSource.setDrawerShowLabels(show)

    suspend fun setDrawerShowRecentSection(show: Boolean) = dataSource.setDrawerShowRecentSection(show)

    suspend fun setDrawerShowFavoritesSection(show: Boolean) = dataSource.setDrawerShowFavoritesSection(show)

    suspend fun setDrawerLabelScale(scale: Float) = dataSource.setDrawerLabelScale(scale)

    suspend fun setDrawerSectionSpacingDp(spacingDp: Int) = dataSource.setDrawerSectionSpacingDp(spacingDp)

    suspend fun setDrawerShowCategories(show: Boolean) = dataSource.setDrawerShowCategories(show)

    suspend fun setDrawerCustomOrder(orderedKeys: List<String>) = dataSource.setDrawerCustomOrder(orderedKeys)

    suspend fun setFolderStyle(style: app.aether.core.model.FolderStyle) =
        dataSource.setFolderStyle(style)

    suspend fun setFolderIconPreviewMode(mode: app.aether.core.model.FolderIconPreviewMode) =
        dataSource.setFolderIconPreviewMode(mode)

    suspend fun recordSearchQuery(query: String) = dataSource.recordSearchQuery(query)

    suspend fun clearSearchHistory() = dataSource.clearSearchHistory()

    suspend fun replaceAll(prefs: LauncherPreferences) = dataSource.replaceAll(prefs)
}
