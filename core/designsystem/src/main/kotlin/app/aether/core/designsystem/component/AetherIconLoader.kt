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
 * Decoupled lazy icon loader with synchronous Layer-1 memory peek so cached
 * app icons render on frame 0 without coroutine delay or extra recompositions.
 */
interface AetherIconLoader {
    fun peek(
        appKey: String,
        versionCode: Long,
        sizePx: Int,
    ): ImageBitmap? = null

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
 * Remembers and lazily loads an app icon ONLY while visible.
 * Reads memory LRU synchronously first to eliminate scroll flash and extra recompositions.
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
    val cached = remember(appKey, versionCode, sizePx, loader) {
        loader.peek(appKey, versionCode, sizePx)
    }
    var bitmap by remember(appKey, versionCode, sizePx, loader) {
        mutableStateOf(cached)
    }

    LaunchedEffect(appKey, versionCode, sizePx, loader) {
        if (bitmap == null) {
            bitmap = loader.load(appKey, packageName, activityName, userSerial, versionCode, sizePx)
        }
    }
    return bitmap
}
