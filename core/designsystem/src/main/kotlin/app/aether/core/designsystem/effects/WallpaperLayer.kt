package app.aether.core.designsystem.effects

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.theme.AetherColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

@Immutable
enum class WallpaperScaleOption { CROP, FIT, FILL_WIDTH }

@Immutable
enum class ScrimToneOption { AUTO, DARK, LIGHT }

@Immutable
data class WallpaperLayerConfig(
    val wallpaperId: String = "aurora_nebula",
    val customBitmap: ImageBitmap? = null,
    val scaleMode: WallpaperScaleOption = WallpaperScaleOption.CROP,
    val zoom: Float = 1.0f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scrimAlpha: Float = 0.15f,
    val scrimTone: ScrimToneOption = ScrimToneOption.AUTO,
    val gradientVignetteEnabled: Boolean = true,
    val blurDp: Float = 0f,
    val opacity: Float = 1.0f,
)

@Composable
fun rememberEffectiveDarkBackdrop(
    scrimTone: ScrimToneOption,
    themeDark: Boolean = isSystemInDarkTheme(),
): Boolean = remember(scrimTone, themeDark) {
    when (scrimTone) {
        ScrimToneOption.DARK -> true
        ScrimToneOption.LIGHT -> false
        ScrimToneOption.AUTO -> themeDark
    }
}

/**
 * Downscaled 2-pass separable box blur for static gallery wallpapers.
 * Processes ~1/64th of the screen pixels ONCE off the main thread so scrolling
 * the App Drawer or animating sheets over a blurred wallpaper pays ZERO per-frame
 * GPU RenderEffect Gaussian blur cost.
 */
private fun computeFastPreBlurredBitmap(source: ImageBitmap, blurBucket: Int): ImageBitmap? {
    return runCatching {
        val androidSrc = source.asAndroidBitmap()
        if (androidSrc.isRecycled || androidSrc.width <= 0 || androidSrc.height <= 0) return null
        val targetLongest = 220f
        val scale = (targetLongest / max(androidSrc.width, androidSrc.height).toFloat()).coerceAtMost(0.5f)
        val w = (androidSrc.width * scale).roundToInt().coerceAtLeast(16)
        val h = (androidSrc.height * scale).roundToInt().coerceAtLeast(16)
        val small = Bitmap.createScaledBitmap(androidSrc, w, h, true)
        val mutable = if (small.isMutable && small.config == Bitmap.Config.ARGB_8888) {
            small
        } else {
            small.copy(Bitmap.Config.ARGB_8888, true).also { if (small !== androidSrc) small.recycle() }
        }
        val radius = blurBucket.coerceIn(1, 10)
        val pixels = IntArray(w * h)
        val temp = IntArray(w * h)
        mutable.getPixels(pixels, 0, w, 0, 0, w, h)
        // Two fast separable horizontal+vertical box passes approximate a smooth Gaussian blur.
        repeat(2) {
            boxBlurHorizontal(pixels, temp, w, h, radius)
            boxBlurVertical(temp, pixels, w, h, radius)
        }
        mutable.setPixels(pixels, 0, w, 0, 0, w, h)
        mutable.asImageBitmap()
    }.getOrNull()
}

private fun boxBlurHorizontal(src: IntArray, dst: IntArray, w: Int, h: Int, radius: Int) {
    val div = radius * 2 + 1
    for (y in 0 until h) {
        val row = y * w
        var rSum = 0
        var gSum = 0
        var bSum = 0
        for (i in -radius..radius) {
            val px = src[row + i.coerceIn(0, w - 1)]
            rSum += (px ushr 16) and 0xFF
            gSum += (px ushr 8) and 0xFF
            bSum += px and 0xFF
        }
        for (x in 0 until w) {
            dst[row + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
            val addPx = src[row + (x + radius + 1).coerceAtMost(w - 1)]
            val remPx = src[row + (x - radius).coerceAtLeast(0)]
            rSum += ((addPx ushr 16) and 0xFF) - ((remPx ushr 16) and 0xFF)
            gSum += ((addPx ushr 8) and 0xFF) - ((remPx ushr 8) and 0xFF)
            bSum += (addPx and 0xFF) - (remPx and 0xFF)
        }
    }
}

private fun boxBlurVertical(src: IntArray, dst: IntArray, w: Int, h: Int, radius: Int) {
    val div = radius * 2 + 1
    for (x in 0 until w) {
        var rSum = 0
        var gSum = 0
        var bSum = 0
        for (i in -radius..radius) {
            val px = src[i.coerceIn(0, h - 1) * w + x]
            rSum += (px ushr 16) and 0xFF
            gSum += (px ushr 8) and 0xFF
            bSum += px and 0xFF
        }
        for (y in 0 until h) {
            dst[y * w + x] = (0xFF shl 24) or ((rSum / div) shl 16) or ((gSum / div) shl 8) or (bSum / div)
            val addPx = src[(y + radius + 1).coerceAtMost(h - 1) * w + x]
            val remPx = src[(y - radius).coerceAtLeast(0) * w + x]
            rSum += ((addPx ushr 16) and 0xFF) - ((remPx ushr 16) and 0xFF)
            gSum += ((addPx ushr 8) and 0xFF) - ((remPx ushr 8) and 0xFF)
            bSum += (addPx and 0xFF) - (remPx and 0xFF)
        }
    }
}

/**
 * High-performance independent wallpaper layer.
 * Uses drawWithCache for all procedural gradients and vignettes, skips redundant
 * full-screen overdraw & identity graphicsLayers, and pre-blurs static gallery
 * images once off-thread so scrolling pays zero per-frame GPU blur cost.
 */
@Composable
fun WallpaperLayer(
    config: WallpaperLayerConfig,
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    val useDarkScrim = when (config.scrimTone) {
        ScrimToneOption.DARK -> true
        ScrimToneOption.LIGHT -> false
        ScrimToneOption.AUTO -> isDarkTheme
    }
    val baseBg = if (isDarkTheme) AetherColors.DarkBackground else AetherColors.LightBackground
    val scrimColor = if (useDarkScrim) Color(0xFF000000) else Color(0xFFFFFFFF)

    val contentScale = when (config.scaleMode) {
        WallpaperScaleOption.CROP -> ContentScale.Crop
        WallpaperScaleOption.FIT -> ContentScale.Fit
        WallpaperScaleOption.FILL_WIDTH -> ContentScale.FillWidth
    }

    val safeZoom = config.zoom.coerceIn(1.0f, 3.0f)
    val safeOffsetX = config.offsetX.coerceIn(-1f, 1f)
    val safeOffsetY = config.offsetY.coerceIn(-1f, 1f)
    val safeBlur = config.blurDp.coerceIn(0f, 24f)
    val safeOpacity = config.opacity.coerceIn(0.25f, 1.0f)

    // Pre-blur static gallery wallpapers once off the main thread instead of running a
    // full-resolution GPU RenderEffect Gaussian shader on every scroll/animation frame.
    val isGalleryWithBitmap = config.wallpaperId == "gallery" && config.customBitmap != null
    val blurBucket = if (safeBlur > 0.5f) (safeBlur / 2.4f).roundToInt().coerceIn(1, 10) else 0
    var preBlurredBitmap by remember(config.customBitmap, blurBucket) {
        mutableStateOf<ImageBitmap?>(null)
    }
    LaunchedEffect(isGalleryWithBitmap, config.customBitmap, blurBucket) {
        preBlurredBitmap = if (isGalleryWithBitmap && blurBucket > 0) {
            withContext(Dispatchers.Default) {
                computeFastPreBlurredBitmap(config.customBitmap!!, blurBucket)
            }
        } else {
            null
        }
    }

    val scaleMode = config.scaleMode
    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(baseBg),
    ) {
        val needsTransformLayer = safeZoom > 1.001f ||
            safeOffsetX != 0f ||
            safeOffsetY != 0f ||
            safeOpacity < 0.999f
        // Only apply live GPU Modifier.blur for non-gallery presets (gallery uses pre-blurred bitmap).
        val useLiveGpuBlur = !isGalleryWithBitmap &&
            safeBlur > 0.5f &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val blurModifier = if (useLiveGpuBlur) {
            Modifier.blur(radius = safeBlur.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
        } else {
            Modifier
        }
        val transformModifier = Modifier
            .fillMaxSize()
            .then(blurModifier)
            .then(
                if (needsTransformLayer) {
                    Modifier.graphicsLayer {
                        val maxTranslationX = (size.width * (safeZoom - 1f) * 0.5f) +
                            if (scaleMode != WallpaperScaleOption.CROP) size.width * 0.2f else 0f
                        val maxTranslationY = (size.height * (safeZoom - 1f) * 0.5f) +
                            if (scaleMode != WallpaperScaleOption.CROP) size.height * 0.25f else 0f
                        scaleX = safeZoom
                        scaleY = safeZoom
                        translationX = safeOffsetX * maxTranslationX
                        translationY = safeOffsetY * maxTranslationY
                        alpha = safeOpacity
                    }
                } else {
                    Modifier
                },
            )

        when {
            config.wallpaperId == "solid" -> {
                // Outer Box already paints baseBg — zero redundant full-screen overdraw!
            }
            config.wallpaperId == "gallery" && config.customBitmap != null -> {
                Image(
                    bitmap = if (blurBucket > 0) (preBlurredBitmap ?: config.customBitmap) else config.customBitmap,
                    contentDescription = null,
                    contentScale = contentScale,
                    alignment = Alignment.Center,
                    modifier = transformModifier,
                )
            }
            config.wallpaperId == "gallery" -> {
                // Outer Box already paints solid monochrome canvas while decoding or if file is missing.
            }
            config.wallpaperId == "obsidian_ridge" -> {
                Image(
                    painter = painterResource(DsR.drawable.wallpaper_obsidian_ridge),
                    contentDescription = null,
                    contentScale = contentScale,
                    alignment = Alignment.Center,
                    modifier = transformModifier,
                )
            }
            config.wallpaperId == "aurora_nebula" -> {
                AuroraNebulaPreset(isDarkTheme = isDarkTheme, modifier = transformModifier)
            }
            config.wallpaperId == "midnight_iris" -> {
                MidnightIrisPreset(isDarkTheme = isDarkTheme, modifier = transformModifier)
            }
            config.wallpaperId == "electric_horizon" -> {
                ElectricHorizonPreset(isDarkTheme = isDarkTheme, modifier = transformModifier)
            }
            else -> {
                // Outer Box already paints baseBg.
            }
        }

        // Cached readability scrim + directional vignette (zero per-frame Brush creation)
        if (config.wallpaperId != "solid" && (config.scrimAlpha > 0.005f || config.gradientVignetteEnabled)) {
            val scrimAlpha = config.scrimAlpha.coerceIn(0f, 1f)
            val vignetteEnabled = config.gradientVignetteEnabled
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val edgeAlpha = (0.20f + scrimAlpha * 0.36f).coerceIn(0f, 0.72f)
                        val vignetteBrush = if (vignetteEnabled) {
                            Brush.verticalGradient(
                                0.0f to scrimColor.copy(alpha = edgeAlpha),
                                0.30f to Color.Transparent,
                                0.62f to Color.Transparent,
                                0.85f to scrimColor.copy(alpha = edgeAlpha * 0.52f),
                                1.0f to scrimColor.copy(alpha = (edgeAlpha * 1.15f).coerceAtMost(0.84f)),
                            )
                        } else {
                            null
                        }
                        onDrawBehind {
                            if (scrimAlpha > 0.005f) {
                                drawRect(color = scrimColor.copy(alpha = scrimAlpha))
                            }
                            if (vignetteBrush != null) {
                                drawRect(brush = vignetteBrush)
                            }
                        }
                    },
            )
        }
    }
}

/**
 * Signature Aether Aurora preset: Deep navy canvas with sweeping indigo, violet,
 * electric-blue, and cyan luminous aurora ribbons — fully cached in GPU memory.
 */
@Composable
private fun AuroraNebulaPreset(
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val m = max(w, h)

            val base = if (isDarkTheme) {
                Brush.verticalGradient(
                    0f to Color(0xFF040715),
                    0.35f to Color(0xFF091230),
                    0.72f to Color(0xFF0E1130),
                    1f to Color(0xFF050816),
                )
            } else {
                Brush.verticalGradient(
                    0f to Color(0xFFEAF0FF),
                    0.50f to Color(0xFFDFE5FF),
                    1f to Color(0xFFEAF6FF),
                )
            }

            val indigoGlow = Brush.radialGradient(
                colors = if (isDarkTheme) {
                    listOf(Color(0xFF4F46E5).copy(alpha = 0.55f), Color(0xFF312E81).copy(alpha = 0.22f), Color.Transparent)
                } else {
                    listOf(Color(0xFF818CF8).copy(alpha = 0.34f), Color.Transparent)
                },
                center = Offset(w * 0.16f, h * 0.20f),
                radius = m * 0.62f,
            )

            val violetGlow = Brush.radialGradient(
                colors = if (isDarkTheme) {
                    listOf(Color(0xFF8B5CF6).copy(alpha = 0.44f), Color(0xFF5B21B6).copy(alpha = 0.18f), Color.Transparent)
                } else {
                    listOf(Color(0xFFC4B5FD).copy(alpha = 0.42f), Color.Transparent)
                },
                center = Offset(w * 0.88f, h * 0.34f),
                radius = m * 0.58f,
            )

            val cyanArc = Brush.radialGradient(
                colors = if (isDarkTheme) {
                    listOf(Color(0xFF22D3EE).copy(alpha = 0.34f), Color(0xFF2563EB).copy(alpha = 0.22f), Color.Transparent)
                } else {
                    listOf(Color(0xFF67E8F9).copy(alpha = 0.34f), Color.Transparent)
                },
                center = Offset(w * 0.52f, h * 0.62f),
                radius = m * 0.54f,
            )

            val ribbon = Path().apply {
                moveTo(-w * 0.1f, h * 0.56f)
                cubicTo(w * 0.22f, h * 0.40f, w * 0.58f, h * 0.66f, w * 1.1f, h * 0.36f)
                lineTo(w * 1.1f, h * 0.54f)
                cubicTo(w * 0.60f, h * 0.78f, w * 0.26f, h * 0.52f, -w * 0.1f, h * 0.68f)
                close()
            }
            val ribbonBrush = Brush.linearGradient(
                colors = if (isDarkTheme) {
                    listOf(
                        Color(0xFF3B82F6).copy(alpha = 0.18f),
                        Color(0xFF22D3EE).copy(alpha = 0.24f),
                        Color(0xFF8B5CF6).copy(alpha = 0.22f),
                        Color(0xFFC4B5FD).copy(alpha = 0.10f),
                    )
                } else {
                    listOf(
                        Color(0xFF60A5FA).copy(alpha = 0.22f),
                        Color(0xFF22D3EE).copy(alpha = 0.18f),
                        Color(0xFFA78BFA).copy(alpha = 0.20f),
                    )
                },
                start = Offset(0f, h * 0.55f),
                end = Offset(w, h * 0.38f),
            )

            onDrawBehind {
                drawRect(brush = base)
                drawRect(brush = indigoGlow)
                drawRect(brush = violetGlow)
                drawRect(brush = cyanArc)
                drawPath(path = ribbon, brush = ribbonBrush)
            }
        },
    )
}

/**
 * Velvety deep navy -> indigo -> violet -> lavender vertical wash.
 */
@Composable
private fun MidnightIrisPreset(
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val m = max(w, h)
            val grad = if (isDarkTheme) {
                Brush.verticalGradient(
                    0f to Color(0xFF070A1D),
                    0.45f to Color(0xFF151742),
                    0.80f to Color(0xFF2A1B5E),
                    1f to Color(0xFF090B1C),
                )
            } else {
                Brush.verticalGradient(
                    0f to Color(0xFFF3F0FF),
                    0.50f to Color(0xFFE0E7FF),
                    1f to Color(0xFFEDE9FE),
                )
            }
            val bloom = Brush.radialGradient(
                colors = if (isDarkTheme) {
                    listOf(Color(0xFFA78BFA).copy(alpha = 0.32f), Color(0xFF6366F1).copy(alpha = 0.14f), Color.Transparent)
                } else {
                    listOf(Color(0xFFC4B5FD).copy(alpha = 0.45f), Color.Transparent)
                },
                center = Offset(w * 0.5f, h * 0.72f),
                radius = m * 0.58f,
            )
            onDrawBehind {
                drawRect(brush = grad)
                drawRect(brush = bloom)
            }
        },
    )
}

/**
 * Crisp electric-blue & cyan luminous horizon arc over deep midnight navy.
 */
@Composable
private fun ElectricHorizonPreset(
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val m = max(w, h)
            val bg = if (isDarkTheme) Color(0xFF040814) else Color(0xFFEBF5FF)
            val arc = Brush.radialGradient(
                colors = if (isDarkTheme) {
                    listOf(
                        Color(0xFF22D3EE).copy(alpha = 0.45f),
                        Color(0xFF3B82F6).copy(alpha = 0.30f),
                        Color(0xFF4F46E5).copy(alpha = 0.12f),
                        Color.Transparent,
                    )
                } else {
                    listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.36f),
                        Color(0xFF6366F1).copy(alpha = 0.16f),
                        Color.Transparent,
                    )
                },
                center = Offset(w * 0.5f, h * 0.92f),
                radius = m * 0.68f,
            )
            val topTint = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF6366F1).copy(alpha = if (isDarkTheme) 0.22f else 0.12f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.25f, h * 0.08f),
                radius = m * 0.48f,
            )
            onDrawBehind {
                drawRect(color = bg)
                drawRect(brush = topTint)
                drawRect(brush = arc)
            }
        },
    )
}
