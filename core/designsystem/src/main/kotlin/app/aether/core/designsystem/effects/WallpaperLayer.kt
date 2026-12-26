package app.aether.core.designsystem.effects

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.theme.AetherColors
import kotlin.math.max

/**
 * Pure UI-layer wallpaper configuration decoupled from persistence/domain models.
 */
@Immutable
enum class WallpaperScaleOption { CROP, FIT, FILL_WIDTH }

@Immutable
enum class ScrimToneOption { AUTO, DARK, LIGHT }

@Immutable
data class WallpaperLayerConfig(
    val wallpaperId: String = "obsidian_ridge",
    val customBitmap: ImageBitmap? = null,
    val scaleMode: WallpaperScaleOption = WallpaperScaleOption.CROP,
    val zoom: Float = 1.0f,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scrimAlpha: Float = 0.65f,
    val scrimTone: ScrimToneOption = ScrimToneOption.AUTO,
    val gradientVignetteEnabled: Boolean = true,
)

/**
 * Computes whether the effective scrim backdrop is dark so text/icons maintain
 * crisp readability across light, dark, and busy gallery wallpapers.
 */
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
 * Completely independent wallpaper rendering layer supporting:
 * - User gallery bitmaps
 * - Built-in default photography
 * - Procedural minimalist monochrome presets
 * - Solid canvas
 * - Independent scaling, zoom, horizontal/vertical positioning
 * - Contrast-aware scrim and directional readability vignette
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
    val scrimColor = if (useDarkScrim) Color(0xFF0A0C0F) else Color(0xFFF6F7FB)

    val contentScale = when (config.scaleMode) {
        WallpaperScaleOption.CROP -> ContentScale.Crop
        WallpaperScaleOption.FIT -> ContentScale.Fit
        WallpaperScaleOption.FILL_WIDTH -> ContentScale.FillWidth
    }

    val safeZoom = config.zoom.coerceIn(1.0f, 3.0f)
    val safeOffsetX = config.offsetX.coerceIn(-1f, 1f)
    val safeOffsetY = config.offsetY.coerceIn(-1f, 1f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(baseBg),
    ) {
        val maxTranslationX = (constraints.maxWidth * (safeZoom - 1f) * 0.5f) +
            if (config.scaleMode != WallpaperScaleOption.CROP) constraints.maxWidth * 0.2f else 0f
        val maxTranslationY = (constraints.maxHeight * (safeZoom - 1f) * 0.5f) +
            if (config.scaleMode != WallpaperScaleOption.CROP) constraints.maxHeight * 0.25f else 0f

        val transformModifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = safeZoom
                scaleY = safeZoom
                translationX = safeOffsetX * maxTranslationX
                translationY = safeOffsetY * maxTranslationY
            }

        when {
            config.wallpaperId == "solid" -> {
                Box(modifier = Modifier.fillMaxSize().background(baseBg))
            }
            config.wallpaperId == "monochrome_horizon" -> {
                MonochromeHorizonPreset(
                    isDarkTheme = isDarkTheme,
                    modifier = transformModifier,
                )
            }
            config.wallpaperId == "deep_void" -> {
                DeepVoidPreset(
                    isDarkTheme = isDarkTheme,
                    modifier = transformModifier,
                )
            }
            config.wallpaperId == "gallery" && config.customBitmap != null -> {
                Image(
                    bitmap = config.customBitmap,
                    contentDescription = null,
                    contentScale = contentScale,
                    alignment = Alignment.Center,
                    modifier = transformModifier,
                )
            }
            else -> {
                // Default wallpaper fallback (always works even if custom image is missing)
                Image(
                    painter = painterResource(DsR.drawable.wallpaper_obsidian_ridge),
                    contentDescription = null,
                    contentScale = contentScale,
                    alignment = Alignment.Center,
                    modifier = transformModifier,
                )
            }
        }

        // Uniform readability scrim (skipped only when completely transparent or pure solid)
        if (config.wallpaperId != "solid" && config.scrimAlpha > 0.005f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(scrimColor.copy(alpha = config.scrimAlpha.coerceIn(0f, 1f))),
            )
        }

        // Directional top/bottom gradient vignette keeps clock & thumb-zone favorites crisp
        // while letting the center of the wallpaper breathe.
        if (config.gradientVignetteEnabled && config.wallpaperId != "solid") {
            val edgeAlpha = (0.28f + config.scrimAlpha * 0.35f).coerceIn(0f, 0.72f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to scrimColor.copy(alpha = edgeAlpha),
                            0.28f to scrimColor.copy(alpha = edgeAlpha * 0.12f),
                            0.55f to Color.Transparent,
                            0.78f to scrimColor.copy(alpha = edgeAlpha * 0.42f),
                            1.0f to scrimColor.copy(alpha = (edgeAlpha * 1.15f).coerceAtMost(0.85f)),
                        ),
                    ),
            )
        }
    }
}

/**
 * Procedural monochrome ridge/horizon backdrop — crisp at any resolution, zero APK bloat.
 */
@Composable
private fun MonochromeHorizonPreset(
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val skyBrush = if (isDarkTheme) {
            Brush.verticalGradient(
                0f to Color(0xFF0A0C10),
                0.42f to Color(0xFF161B22),
                0.68f to Color(0xFF232A33),
                1f to Color(0xFF0D1015),
            )
        } else {
            Brush.verticalGradient(
                0f to Color(0xFFECEFF4),
                0.48f to Color(0xFFD8DEE7),
                0.72f to Color(0xFFC5CDD8),
                1f to Color(0xFFADB6C4),
            )
        }
        drawRect(brush = skyBrush)

        // Subtle luminous horizon mist arc
        drawCircle(
            brush = Brush.radialGradient(
                colors = if (isDarkTheme) {
                    listOf(Color(0xFF3E4C5E).copy(alpha = 0.45f), Color.Transparent)
                } else {
                    listOf(Color.White.copy(alpha = 0.65f), Color.Transparent)
                },
                center = Offset(w * 0.5f, h * 0.48f),
                radius = max(w, h) * 0.55f,
            ),
            radius = max(w, h) * 0.55f,
            center = Offset(w * 0.5f, h * 0.48f),
        )

        // Far ridge
        val farPath = Path().apply {
            moveTo(0f, h * 0.62f)
            cubicTo(w * 0.25f, h * 0.54f, w * 0.52f, h * 0.60f, w * 0.78f, h * 0.51f)
            cubicTo(w * 0.90f, h * 0.48f, w * 0.96f, h * 0.53f, w, h * 0.52f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = farPath,
            color = if (isDarkTheme) Color(0xFF14181F) else Color(0xFFB5BECC),
        )

        // Mid ridge
        val midPath = Path().apply {
            moveTo(0f, h * 0.68f)
            cubicTo(w * 0.20f, h * 0.64f, w * 0.42f, h * 0.72f, w * 0.68f, h * 0.63f)
            cubicTo(w * 0.84f, h * 0.59f, w * 0.94f, h * 0.66f, w, h * 0.64f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = midPath,
            color = if (isDarkTheme) Color(0xFF0E1116) else Color(0xFF9EA8B8),
        )

        // Foreground ridge
        val nearPath = Path().apply {
            moveTo(0f, h * 0.78f)
            cubicTo(w * 0.30f, h * 0.74f, w * 0.58f, h * 0.82f, w, h * 0.73f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = nearPath,
            color = if (isDarkTheme) Color(0xFF090B0E) else Color(0xFF8A95A6),
        )
    }
}

/**
 * Ultra-minimal monochrome radial canvas preset.
 */
@Composable
private fun DeepVoidPreset(
    isDarkTheme: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val base = if (isDarkTheme) Color(0xFF050608) else Color(0xFFF3F4F8)
        drawRect(color = base)

        val core = if (isDarkTheme) Color(0xFF1D2430) else Color(0xFFD6DCE7)
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(core.copy(alpha = 0.85f), core.copy(alpha = 0.25f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.36f),
                radius = max(w, h) * 0.68f,
            ),
        )
    }
}
