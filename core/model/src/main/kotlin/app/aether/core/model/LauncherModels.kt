package app.aether.core.model

import kotlinx.serialization.Serializable

/**
 * Immutable representation of a launchable app installed on the device.
 */
@Serializable
data class AppEntry(
    val key: String,
    val packageName: String,
    val activityName: String,
    val userSerial: Long,
    val label: String,
    val normalizedLabel: String,
    val customLabel: String? = null,
    val isPinnedHome: Boolean = false,
    val homeRank: Int = -1,
    val isPinnedDrawer: Boolean = false,
    val drawerRank: Int = -1,
    val isHidden: Boolean = false,
    val isWorkProfile: Boolean = false,
    val lastUpdatedMs: Long = 0L,
) {
    val displayLabel: String get() = customLabel?.takeIf { it.isNotBlank() } ?: label
}

/**
 * A minimal home-screen folder grouping multiple apps.
 */
@Serializable
data class FolderInfo(
    val id: Long,
    val title: String,
    val homeRank: Int,
    val itemKeys: List<String> = emptyList(),
)

/**
 * Theme polarity and surface tokens matching the Stitch design system.
 */
enum class ThemePolarity { DARK, LIGHT, SYSTEM }

enum class SurfaceTheme { OBSIDIAN_NEUTRAL, SWISS_PAPER }

enum class IconMaskShape { SQUIRCLE, CIRCLE, SHARP }

enum class IconPackMode { AETHER_MONOCHROME, SYSTEM_ADAPTIVE }

enum class GestureTrigger { SWIPE_UP, SWIPE_DOWN, DOUBLE_TAP, SWIPE_RIGHT, PINCH_IN }

enum class GestureActionType {
    NONE,
    OPEN_APP_DRAWER,
    EXPAND_NOTIFICATIONS,
    LOCK_SCREEN,
    OPEN_SEARCH,
    OPEN_WIDGETS,
    LAUNCH_APP,
}

@Serializable
data class GestureBinding(
    val trigger: GestureTrigger,
    val actionType: GestureActionType,
    val actionTarget: String? = null,
)

enum class WallpaperScaleMode { CROP, FIT, FILL_WIDTH }

enum class WallpaperScrimTone { AUTO, DARK, LIGHT }

object WallpaperPresets {
    const val OBSIDIAN_RIDGE = "obsidian_ridge"
    const val MONOCHROME_HORIZON = "monochrome_horizon"
    const val DEEP_VOID = "deep_void"
    const val SOLID = "solid"
    const val GALLERY = "gallery"
    const val DEFAULT = OBSIDIAN_RIDGE
}

/**
 * Snapshot of user preferences persisted via Jetpack DataStore.
 */
@Serializable
data class LauncherPreferences(
    val themePolarity: ThemePolarity = ThemePolarity.DARK,
    val surfaceTheme: SurfaceTheme = SurfaceTheme.OBSIDIAN_NEUTRAL,
    val iconPackMode: IconPackMode = IconPackMode.AETHER_MONOCHROME,
    val iconMaskShape: IconMaskShape = IconMaskShape.SQUIRCLE,
    val wallpaperId: String = WallpaperPresets.DEFAULT,
    val customWallpaperPath: String? = null,
    val customWallpaperVersion: Long = 0L,
    val wallpaperScaleMode: WallpaperScaleMode = WallpaperScaleMode.CROP,
    val wallpaperZoom: Float = 1.0f,
    val wallpaperOffsetX: Float = 0f,
    val wallpaperOffsetY: Float = 0f,
    val scrimAlpha: Float = 0.65f,
    val scrimTone: WallpaperScrimTone = WallpaperScrimTone.AUTO,
    val gradientVignetteEnabled: Boolean = true,
    val textShadowEnabled: Boolean = true,
    val starParticlesEnabled: Boolean = false,
    val twinkleEnabled: Boolean = false,
    val glowEffectsEnabled: Boolean = true,
    val clockAnimationsEnabled: Boolean = true,
    val listAnimationsEnabled: Boolean = true,
    val ambientBackgroundEffectsEnabled: Boolean = true,
    val oneHandedMode: Boolean = true,
    val showIconsOnHome: Boolean = true,
    val reduceAnimations: Boolean = false,
    val searchHistoryBoost: Boolean = true,
    val notificationDotsEnabled: Boolean = true,
    val inlinePreviewsEnabled: Boolean = true,
    val hapticGesturesEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
)

/**
 * Optional weather snapshot contract — weather remains disabled/offline in MVP
 * so the core launcher requires zero INTERNET permission.
 */
data class WeatherSnapshot(
    val locationLabel: String,
    val temperatureCelsius: Int,
    val conditionLabel: String,
    val highCelsius: Int,
    val lowCelsius: Int,
)
