package app.aether.core.designsystem.effects

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * Toggleable visual effects contract — every effect is completely independent
 * and optional, never tied to a specific wallpaper.
 */
@Immutable
data class VisualEffectsConfig(
    val starParticlesEnabled: Boolean = false,
    val twinkleEnabled: Boolean = false,
    val glowEffectsEnabled: Boolean = true,
    val clockAnimationsEnabled: Boolean = true,
    val listAnimationsEnabled: Boolean = true,
    val ambientBackgroundEffectsEnabled: Boolean = true,
    val textShadowEnabled: Boolean = true,
    val reduceAnimations: Boolean = false,
)

private data class StarSeed(
    val x: Float,
    val y: Float,
    val radiusDp: Float,
    val alpha: Float,
    val driftY: Float,
    val phase: Float,
    val twinkleSpeed: Float,
)

private fun generateStarSeeds(count: Int, seed: Int): List<StarSeed> {
    val rng = Random(seed)
    return List(count) {
        StarSeed(
            x = rng.nextFloat(),
            y = rng.nextFloat(),
            radiusDp = 0.6f + rng.nextFloat() * 1.4f,
            alpha = 0.16f + rng.nextFloat() * 0.56f,
            driftY = 0.015f + rng.nextFloat() * 0.045f,
            phase = rng.nextFloat() * (2f * PI.toFloat()),
            twinkleSpeed = 0.7f + rng.nextFloat() * 1.8f,
        )
    }
}

/**
 * Composes all independent background rendering layers based on [config].
 * Each layer only runs animations and draws when explicitly enabled.
 */
@Composable
fun AetherAmbientEffectsOverlay(
    config: VisualEffectsConfig,
    isDarkBackdrop: Boolean,
    modifier: Modifier = Modifier,
) {
    val effectiveAnimate = !config.reduceAnimations
    val tint = if (isDarkBackdrop) Color(0xFFF2F5FA) else Color(0xFF1F2733)

    Box(modifier = modifier.fillMaxSize()) {
        if (config.ambientBackgroundEffectsEnabled) {
            SubtleBackgroundAuraLayer(
                tint = tint,
                isDarkBackdrop = isDarkBackdrop,
                animate = effectiveAnimate,
            )
        }
        if (config.glowEffectsEnabled) {
            AmbientGlowLayer(
                tint = if (isDarkBackdrop) Color(0xFFBBD4EC) else Color(0xFF5B8FB9),
                intensity = if (isDarkBackdrop) 0.14f else 0.08f,
                animate = effectiveAnimate,
            )
        }
        if (config.starParticlesEnabled) {
            StarParticleLayer(
                tint = tint,
                animate = effectiveAnimate,
            )
        }
        if (config.twinkleEnabled) {
            TwinkleLayer(
                tint = tint,
                animate = effectiveAnimate,
            )
        }
    }
}

/**
 * Independent drifting star/dust particle layer.
 */
@Composable
fun StarParticleLayer(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    particleCount: Int = 52,
    animate: Boolean = true,
) {
    val stars = remember(particleCount) { generateStarSeeds(particleCount, seed = 4207) }
    val progress = if (animate) {
        val transition = rememberInfiniteTransition(label = "aether_stars")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 36_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "star_drift",
        )
        value
    } else {
        0f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val density = this.density
        for (star in stars) {
            val cy = ((star.y - progress * star.driftY) % 1f + 1f) % 1f
            val cx = (star.x + sin((progress * 2f * PI.toFloat()) + star.phase) * 0.004f)
            drawCircle(
                color = tint.copy(alpha = star.alpha * 0.72f),
                radius = star.radiusDp * density,
                center = Offset(cx * w, cy * h),
            )
        }
    }
}

/**
 * Independent twinkling star shimmer layer with soft cross-halo highlights.
 */
@Composable
fun TwinkleLayer(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    starCount: Int = 22,
    animate: Boolean = true,
) {
    val stars = remember(starCount) { generateStarSeeds(starCount, seed = 9183) }
    val phase = if (animate) {
        val transition = rememberInfiniteTransition(label = "aether_twinkle")
        val value by transition.animateFloat(
            initialValue = 0f,
            targetValue = 2f * PI.toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "twinkle_phase",
        )
        value
    } else {
        0.8f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val density = this.density
        for (star in stars) {
            val pulse = 0.25f + 0.75f * ((sin(phase * star.twinkleSpeed + star.phase) + 1f) * 0.5f)
            val center = Offset(star.x * w, star.y * h * 0.85f)
            val glowRadius = (star.radiusDp * 3.8f) * density
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        tint.copy(alpha = star.alpha * pulse * 0.45f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = glowRadius,
                ),
                radius = glowRadius,
                center = center,
            )
            drawCircle(
                color = tint.copy(alpha = (star.alpha * pulse * 0.95f).coerceIn(0f, 1f)),
                radius = star.radiusDp * 0.9f * density,
                center = center,
            )
        }
    }
}

/**
 * Independent soft ambient luminance glow behind the upper clock anchor.
 */
@Composable
fun AmbientGlowLayer(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFFBBD4EC),
    intensity: Float = 0.14f,
    centerYFraction: Float = 0.16f,
    animate: Boolean = true,
) {
    val breath = if (animate) {
        val transition = rememberInfiniteTransition(label = "aether_glow")
        val value by transition.animateFloat(
            initialValue = 0.82f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 8_500, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "glow_breath",
        )
        value
    } else {
        1f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.22f, size.height * centerYFraction)
        val radius = max(size.width, size.height) * 0.52f * breath
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    tint.copy(alpha = intensity.coerceIn(0f, 0.4f)),
                    tint.copy(alpha = intensity * 0.35f),
                    Color.Transparent,
                ),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
    }
}

/**
 * Subtle atmospheric depth sheen & horizon wash independent of the chosen wallpaper.
 */
@Composable
fun SubtleBackgroundAuraLayer(
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    isDarkBackdrop: Boolean = true,
    animate: Boolean = true,
) {
    val drift = if (animate) {
        val transition = rememberInfiniteTransition(label = "aether_aura")
        val value by transition.animateFloat(
            initialValue = 0.42f,
            targetValue = 0.58f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18_000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "aura_drift",
        )
        value
    } else {
        0.5f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val sheenAlpha = if (isDarkBackdrop) 0.045f else 0.03f
        val horizonCenter = Offset(size.width * drift, size.height * 0.72f)
        val radius = max(size.width, size.height) * 0.65f
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(tint.copy(alpha = sheenAlpha), Color.Transparent),
                center = horizonCenter,
                radius = radius,
            ),
        )
        // Hairline ambient top rim light
        drawRect(
            brush = Brush.verticalGradient(
                0f to tint.copy(alpha = if (isDarkBackdrop) 0.035f else 0.02f),
                0.18f to Color.Transparent,
            ),
        )
    }
}
