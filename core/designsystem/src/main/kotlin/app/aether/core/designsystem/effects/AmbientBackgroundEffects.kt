package app.aether.core.designsystem.effects

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import app.aether.core.designsystem.theme.AetherColors
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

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

private val SHARED_STAR_SEEDS: List<StarSeed> by lazy {
    val rng = Random(4207)
    List(44) {
        StarSeed(
            x = rng.nextFloat(),
            y = rng.nextFloat(),
            radiusDp = 0.65f + rng.nextFloat() * 1.35f,
            alpha = 0.18f + rng.nextFloat() * 0.56f,
            driftY = 0.015f + rng.nextFloat() * 0.045f,
            phase = rng.nextFloat() * (2f * PI.toFloat()),
            twinkleSpeed = 0.8f + rng.nextFloat() * 1.6f,
        )
    }
}

/**
 * Single-clock, GPU-efficient ambient visual effects layer.
 * Uses ONE shared InfiniteTransition (instead of 4 separate clocks!) only when
 * an animated effect is actually enabled, and drawWithCache for static washes.
 */
@Composable
fun AetherAmbientEffectsOverlay(
    config: VisualEffectsConfig,
    isDarkBackdrop: Boolean,
    modifier: Modifier = Modifier,
) {
    val isResumed = rememberIsLifecycleResumed()
    val needsLoop = isResumed && !config.reduceAnimations && (config.starParticlesEnabled || config.twinkleEnabled)

    // Static cached subtle monochrome wash (zero frame cost!)
    if (config.ambientBackgroundEffectsEnabled || config.glowEffectsEnabled) {
        val washTint = if (isDarkBackdrop) Color.White else Color.Black
        Spacer(
            modifier = modifier
                .fillMaxSize()
                .drawWithCache {
                    val m = max(size.width, size.height)
                    val topAura = if (config.ambientBackgroundEffectsEnabled) {
                        Brush.verticalGradient(
                            0f to washTint.copy(alpha = if (isDarkBackdrop) 0.04f else 0.025f),
                            0.22f to Color.Transparent,
                        )
                    } else null

                    val clockGlow = if (config.glowEffectsEnabled) {
                        Brush.radialGradient(
                            colors = listOf(
                                washTint.copy(alpha = if (isDarkBackdrop) 0.05f else 0.03f),
                                Color.Transparent,
                            ),
                            center = Offset(size.width * 0.24f, size.height * 0.16f),
                            radius = m * 0.36f,
                        )
                    } else null

                    onDrawBehind {
                        if (topAura != null) drawRect(brush = topAura)
                        if (clockGlow != null) drawRect(brush = clockGlow)
                    }
                },
        )
    }

    if (!config.starParticlesEnabled && !config.twinkleEnabled) return

    val phaseState = if (needsLoop) {
        val transition = rememberInfiniteTransition(label = "aether_particles")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 32_000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "particle_clock",
        )
    } else {
        null
    }

    val starTint = if (isDarkBackdrop) Color(0xFFE5E5E5) else Color(0xFF262626)
    val twinkleTint = if (isDarkBackdrop) Color(0xFFFFFFFF) else Color(0xFF0A0A0A)
    val stars = remember { SHARED_STAR_SEEDS }

    Canvas(modifier = modifier.fillMaxSize()) {
        // Deferred read: ONLY the Draw phase runs per frame — zero recompositions!
        val phase = phaseState?.value ?: 0.25f
        val w = size.width
        val h = size.height
        val d = density
        val twoPi = 2f * PI.toFloat()

        for (i in stars.indices) {
            val s = stars[i]
            if (config.starParticlesEnabled) {
                val cy = ((s.y - phase * s.driftY) % 1f + 1f) % 1f
                val cx = s.x + sin(phase * twoPi + s.phase) * 0.003f
                drawCircle(
                    color = starTint.copy(alpha = s.alpha * 0.65f),
                    radius = s.radiusDp * d,
                    center = Offset(cx * w, cy * h),
                )
            }
            if (config.twinkleEnabled && i < 18) {
                val pulse = 0.2f + 0.8f * ((sin(phase * twoPi * s.twinkleSpeed + s.phase) + 1f) * 0.5f)
                val cx = s.x * w
                val cy = s.y * h * 0.82f
                drawCircle(
                    color = twinkleTint.copy(alpha = s.alpha * pulse * 0.22f),
                    radius = s.radiusDp * 3.0f * d,
                    center = Offset(cx, cy),
                )
                drawCircle(
                    color = starTint.copy(alpha = (s.alpha * pulse * 0.90f).coerceIn(0f, 1f)),
                    radius = s.radiusDp * 0.85f * d,
                    center = Offset(cx, cy),
                )
            }
        }
    }
}
