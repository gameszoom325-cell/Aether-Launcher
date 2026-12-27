package app.aether.core.designsystem.effects

import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import app.aether.core.designsystem.theme.AetherMotion
import kotlin.math.roundToInt

/**
 * Effective animation multiplier shared across screens (0f = disabled/reduced motion, 1f = smooth).
 * Combines the user's in-app animation intensity with Android's system "Remove animations" setting.
 */
val LocalAetherAnimationScale = compositionLocalOf { 1.0f }

/**
 * Returns true strictly while the hosting LifecycleOwner is RESUMED.
 * Ensures infinite ambient/visual animations halt completely when covered, paused, or backgrounded.
 */
@Composable
fun rememberIsLifecycleResumed(): Boolean {
    val lifecycleOwner = LocalLifecycleOwner.current
    var resumed by remember(lifecycleOwner) {
        androidx.compose.runtime.mutableStateOf(
            lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED),
        )
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, _ ->
            resumed = lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return resumed
}

/**
 * Reactively observes Android's `Settings.Global.ANIMATOR_DURATION_SCALE` so toggling
 * Accessibility -> "Remove animations" immediately disables non-essential motion.
 */
@Composable
fun rememberSystemAnimatorScale(): Float {
    val context = LocalContext.current
    val resolver = context.contentResolver
    var scale by remember(resolver) {
        mutableFloatStateOf(
            runCatching {
                Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
            }.getOrDefault(1f).coerceIn(0f, 2f),
        )
    }

    DisposableEffect(resolver) {
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                scale = runCatching {
                    Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
                }.getOrDefault(1f).coerceIn(0f, 2f)
            }
        }
        runCatching {
            if (uri != null) resolver.registerContentObserver(uri, false, observer)
        }
        onDispose {
            runCatching { resolver.unregisterContentObserver(observer) }
        }
    }
    return scale
}

/**
 * Shared silky, lag-free GPU transitions across Aether screens, sheets, and overlays.
 * Supports smooth float scaling and subtle spring motion while preserving zero-overhead 0f mode.
 */
object AetherTransitions {
    fun scaledMs(baseMs: Int, scale: Float): Int =
        if (scale <= 0f) 0 else (baseMs * scale).roundToInt().coerceAtLeast(60)

    private fun stiffnessFor(scale: Float): Float = when {
        scale <= 0.7f -> Spring.StiffnessMedium
        scale >= 1.15f -> Spring.StiffnessLow + 120f
        else -> Spring.StiffnessMediumLow
    }

    private fun slideSpring(scale: Float) = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = stiffnessFor(scale),
    )

    private fun scaleSpring(scale: Float) = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = stiffnessFor(scale),
    )

    fun screenEnter(reduceAnimations: Boolean): EnterTransition =
        screenEnter(if (reduceAnimations) 0f else 1f)

    fun screenEnter(animationScale: Float): EnterTransition =
        if (animationScale <= 0f) EnterTransition.None
        else fadeIn(tween(scaledMs(AetherMotion.SURFACE_ENTER_MS, animationScale), easing = AetherMotion.SurfaceEnterEasing)) +
            slideInVertically(animationSpec = slideSpring(animationScale)) { it / 18 }

    fun screenExit(reduceAnimations: Boolean): ExitTransition =
        screenExit(if (reduceAnimations) 0f else 1f)

    fun screenExit(animationScale: Float): ExitTransition =
        if (animationScale <= 0f) ExitTransition.None
        else fadeOut(tween(scaledMs(AetherMotion.SURFACE_EXIT_MS, animationScale)))

    fun screenPopEnter(reduceAnimations: Boolean): EnterTransition =
        screenPopEnter(if (reduceAnimations) 0f else 1f)

    fun screenPopEnter(animationScale: Float): EnterTransition =
        if (animationScale <= 0f) EnterTransition.None
        else fadeIn(tween(scaledMs(AetherMotion.STATE_CHANGE_MS + 40, animationScale))) +
            scaleIn(
                initialScale = 0.98f,
                animationSpec = scaleSpring(animationScale),
            )

    fun screenPopExit(reduceAnimations: Boolean): ExitTransition =
        screenPopExit(if (reduceAnimations) 0f else 1f)

    fun screenPopExit(animationScale: Float): ExitTransition =
        if (animationScale <= 0f) ExitTransition.None
        else fadeOut(tween(scaledMs(AetherMotion.SURFACE_EXIT_MS, animationScale))) +
            slideOutVertically(
                tween(scaledMs(AetherMotion.SURFACE_EXIT_MS, animationScale), easing = AetherMotion.SurfaceExitEasing),
            ) { it / 16 }

    fun subPageEnter(animationScale: Float, forward: Boolean): EnterTransition =
        if (animationScale <= 0f) EnterTransition.None
        else fadeIn(tween(scaledMs(AetherMotion.SURFACE_ENTER_MS, animationScale), easing = AetherMotion.SurfaceEnterEasing)) +
            slideInHorizontally(animationSpec = slideSpring(animationScale)) { width ->
                if (forward) width / 12 else -width / 12
            }

    fun subPageExit(animationScale: Float, forward: Boolean): ExitTransition =
        if (animationScale <= 0f) ExitTransition.None
        else fadeOut(tween(scaledMs(AetherMotion.SURFACE_EXIT_MS, animationScale))) +
            slideOutHorizontally(
                tween(scaledMs(AetherMotion.SURFACE_EXIT_MS, animationScale), easing = AetherMotion.SurfaceExitEasing),
            ) { width ->
                if (forward) -width / 16 else width / 16
            }

    fun overlayEnter(reduceAnimations: Boolean): EnterTransition =
        overlayEnter(if (reduceAnimations) 0f else 1f)

    fun overlayEnter(animationScale: Float): EnterTransition =
        if (animationScale <= 0f) EnterTransition.None
        else fadeIn(tween(scaledMs(AetherMotion.SURFACE_ENTER_MS, animationScale))) +
            slideInVertically(animationSpec = slideSpring(animationScale)) { it / 6 }

    fun overlayExit(reduceAnimations: Boolean): ExitTransition =
        overlayExit(if (reduceAnimations) 0f else 1f)

    fun overlayExit(animationScale: Float): ExitTransition =
        if (animationScale <= 0f) ExitTransition.None
        else fadeOut(tween(scaledMs(AetherMotion.SURFACE_EXIT_MS, animationScale))) +
            slideOutVertically(
                tween(scaledMs(AetherMotion.SURFACE_EXIT_MS, animationScale), easing = AetherMotion.SurfaceExitEasing),
            ) { it / 6 }

    fun badgePopEnter(reduceAnimations: Boolean): EnterTransition =
        badgePopEnter(if (reduceAnimations) 0f else 1f)

    fun badgePopEnter(animationScale: Float): EnterTransition =
        if (animationScale <= 0f) EnterTransition.None
        else fadeIn(tween(scaledMs(120, animationScale))) +
            scaleIn(initialScale = 0.88f, animationSpec = scaleSpring(animationScale))

    fun badgePopExit(reduceAnimations: Boolean): ExitTransition =
        badgePopExit(if (reduceAnimations) 0f else 1f)

    fun badgePopExit(animationScale: Float): ExitTransition =
        if (animationScale <= 0f) ExitTransition.None
        else fadeOut(tween(scaledMs(100, animationScale))) +
            scaleOut(targetScale = 0.88f, animationSpec = tween(scaledMs(100, animationScale)))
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
