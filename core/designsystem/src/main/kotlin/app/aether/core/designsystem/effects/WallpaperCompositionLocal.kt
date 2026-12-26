package app.aether.core.designsystem.effects

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap

/**
 * Provides the currently persisted custom gallery wallpaper bitmap (if any)
 * across launcher surfaces without redundant disk decoding.
 */
val LocalCustomWallpaperBitmap = staticCompositionLocalOf<ImageBitmap?> { null }
