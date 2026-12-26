package app.aether.core.designsystem.effects

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap

/**
 * Provides decoded custom gallery wallpapers across launcher surfaces without
 * redundant disk reads or bitmap churn.
 */
val LocalCustomWallpaperBitmap = staticCompositionLocalOf<ImageBitmap?> { null }
val LocalDrawerWallpaperBitmap = staticCompositionLocalOf<ImageBitmap?> { null }
