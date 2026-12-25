package app.aether.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import app.aether.core.designsystem.theme.AetherSize

/**
 * Decoupled lazy icon loader provided at the app root so feature modules never
 * hold direct references to Android bitmap caches or IconEngine internals.
 */
fun interface AetherIconLoader {
    suspend fun load(
        appKey: String,
        packageName: String,
        activityName: String,
        userSerial: Long,
        versionCode: Long,
        sizePx: Int,
    ): ImageBitmap?
}

val LocalAetherIconLoader = staticCompositionLocalOf<AetherIconLoader?> { null }

/**
 * Remembers and lazily loads an app icon ONLY while this composable is visible in the viewport.
 */
@Composable
fun rememberLazyAppIcon(
    appKey: String,
    packageName: String,
    activityName: String,
    userSerial: Long,
    versionCode: Long,
    size: Dp = AetherSize.IconTile,
): ImageBitmap? {
    val loader = LocalAetherIconLoader.current ?: return null
    val sizePx = with(LocalDensity.current) { size.roundToPx().coerceAtLeast(48) }
    var bitmap by remember(appKey, versionCode, sizePx, loader) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(appKey, versionCode, sizePx, loader) {
        bitmap = loader.load(appKey, packageName, activityName, userSerial, versionCode, sizePx)
    }
    return bitmap
}
