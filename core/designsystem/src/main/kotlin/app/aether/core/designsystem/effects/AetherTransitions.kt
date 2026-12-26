package app.aether.core.designsystem.effects

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import app.aether.core.designsystem.theme.AetherMotion
import kotlinx.coroutines.delay

/**
 * Shared animated transitions across Aether screens, sheets, and overlays.
 */
object AetherTransitions {
    fun screenEnter(reduceAnimations: Boolean): EnterTransition =
        if (reduceAnimations) EnterTransition.None
        else fadeIn(tween(AetherMotion.SURFACE_ENTER_MS)) +
            slideInVertically(
                tween(AetherMotion.SURFACE_ENTER_MS, easing = AetherMotion.SurfaceEnterEasing),
            ) { it / 12 }

    fun screenExit(reduceAnimations: Boolean): ExitTransition =
        if (reduceAnimations) ExitTransition.None
        else fadeOut(tween(AetherMotion.SURFACE_EXIT_MS))

    fun screenPopEnter(reduceAnimations: Boolean): EnterTransition =
        if (reduceAnimations) EnterTransition.None
        else fadeIn(tween(AetherMotion.STATE_CHANGE_MS + 40)) +
            scaleIn(initialScale = 0.97f, animationSpec = tween(AetherMotion.SURFACE_ENTER_MS))

    fun screenPopExit(reduceAnimations: Boolean): ExitTransition =
        if (reduceAnimations) ExitTransition.None
        else fadeOut(tween(AetherMotion.SURFACE_EXIT_MS)) +
            slideOutVertically(
                tween(AetherMotion.SURFACE_EXIT_MS, easing = AetherMotion.SurfaceExitEasing),
            ) { it / 10 }

    fun overlayEnter(reduceAnimations: Boolean): EnterTransition =
        if (reduceAnimations) EnterTransition.None
        else fadeIn(tween(AetherMotion.SURFACE_ENTER_MS)) +
            slideInVertically(
                tween(AetherMotion.SURFACE_ENTER_MS, easing = AetherMotion.SurfaceEnterEasing),
            ) { it / 5 }

    fun overlayExit(reduceAnimations: Boolean): ExitTransition =
        if (reduceAnimations) ExitTransition.None
        else fadeOut(tween(AetherMotion.SURFACE_EXIT_MS)) +
            slideOutVertically(
                tween(AetherMotion.SURFACE_EXIT_MS, easing = AetherMotion.SurfaceExitEasing),
            ) { it / 5 }

    fun badgePopEnter(reduceAnimations: Boolean): EnterTransition =
        if (reduceAnimations) EnterTransition.None
        else fadeIn(tween(140)) + scaleIn(initialScale = 0.85f, animationSpec = tween(140))

    fun badgePopExit(reduceAnimations: Boolean): ExitTransition =
        if (reduceAnimations) ExitTransition.None
        else fadeOut(tween(120)) + scaleOut(targetScale = 0.85f, animationSpec = tween(120))
}

/**
 * Independent staggered fade + upward settle entrance modifier for app list rows.
 * Only runs once per item key when [enabled] is true.
 */
fun Modifier.aetherListEntrance(
    index: Int,
    enabled: Boolean,
): Modifier = composed {
    if (!enabled || index > 14) return@composed this

    val alpha = remember { Animatable(0f) }
    val offsetY = remember { Animatable(18f) }

    LaunchedEffect(Unit) {
        delay((index * 24L).coerceAtMost(220L))
        alpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 220, easing = AetherMotion.SurfaceEnterEasing),
        )
    }
    LaunchedEffect(Unit) {
        delay((index * 24L).coerceAtMost(220L))
        offsetY.animateTo(
            targetValue = 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    this.graphicsLayer {
        this.alpha = alpha.value
        this.translationY = offsetY.value
    }
}
