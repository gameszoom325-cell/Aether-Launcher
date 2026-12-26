package app.aether.core.designsystem.effects

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.Modifier
import app.aether.core.designsystem.theme.AetherMotion

/**
 * Shared silky, lag-free GPU transitions across Aether screens, sheets, and overlays.
 */
object AetherTransitions {
    fun screenEnter(reduceAnimations: Boolean): EnterTransition =
        if (reduceAnimations) EnterTransition.None
        else fadeIn(tween(AetherMotion.SURFACE_ENTER_MS, easing = AetherMotion.SurfaceEnterEasing)) +
            slideInVertically(
                tween(AetherMotion.SURFACE_ENTER_MS, easing = AetherMotion.SurfaceEnterEasing),
            ) { it / 18 }

    fun screenExit(reduceAnimations: Boolean): ExitTransition =
        if (reduceAnimations) ExitTransition.None
        else fadeOut(tween(AetherMotion.SURFACE_EXIT_MS))

    fun screenPopEnter(reduceAnimations: Boolean): EnterTransition =
        if (reduceAnimations) EnterTransition.None
        else fadeIn(tween(AetherMotion.STATE_CHANGE_MS + 40)) +
            scaleIn(
                initialScale = 0.98f,
                animationSpec = tween(AetherMotion.SURFACE_ENTER_MS, easing = AetherMotion.SurfaceEnterEasing),
            )

    fun screenPopExit(reduceAnimations: Boolean): ExitTransition =
        if (reduceAnimations) ExitTransition.None
        else fadeOut(tween(AetherMotion.SURFACE_EXIT_MS)) +
            slideOutVertically(
                tween(AetherMotion.SURFACE_EXIT_MS, easing = AetherMotion.SurfaceExitEasing),
            ) { it / 16 }

    fun overlayEnter(reduceAnimations: Boolean): EnterTransition =
        if (reduceAnimations) EnterTransition.None
        else fadeIn(tween(AetherMotion.SURFACE_ENTER_MS)) +
            slideInVertically(
                tween(AetherMotion.SURFACE_ENTER_MS, easing = AetherMotion.SurfaceEnterEasing),
            ) { it / 6 }

    fun overlayExit(reduceAnimations: Boolean): ExitTransition =
        if (reduceAnimations) ExitTransition.None
        else fadeOut(tween(AetherMotion.SURFACE_EXIT_MS)) +
            slideOutVertically(
                tween(AetherMotion.SURFACE_EXIT_MS, easing = AetherMotion.SurfaceExitEasing),
            ) { it / 6 }

    fun badgePopEnter(reduceAnimations: Boolean): EnterTransition =
        if (reduceAnimations) EnterTransition.None
        else fadeIn(tween(120)) + scaleIn(initialScale = 0.88f, animationSpec = tween(120))

    fun badgePopExit(reduceAnimations: Boolean): ExitTransition =
        if (reduceAnimations) ExitTransition.None
        else fadeOut(tween(100)) + scaleOut(targetScale = 0.88f, animationSpec = tween(100))
}

/**
 * Zero-overhead pass-through kept for API compatibility — replaces expensive per-row
 * `Modifier.composed {}` sub-composition that previously caused dropped frames in LazyColumns.
 * Smooth placement/reorder animations run natively via `LazyItemScope.animateItem()`.
 */
@Suppress("UNUSED_PARAMETER")
fun Modifier.aetherListEntrance(
    index: Int,
    enabled: Boolean,
): Modifier = this
