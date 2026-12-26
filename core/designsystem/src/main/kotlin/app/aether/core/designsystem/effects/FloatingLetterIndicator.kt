package app.aether.core.designsystem.effects

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.designsystem.theme.LocalAetherDisplayFont

/**
 * Crisp Swiss floating A–Z scrubbing indicator (no neon radial halos).
 */
@Composable
fun FloatingLetterIndicator(
    letter: String?,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") glowEnabled: Boolean = false,
    animationsEnabled: Boolean = true,
    animationScale: Float = LocalAetherAnimationScale.current,
) {
    val activeMotion = animationsEnabled && animationScale > 0f
    AnimatedVisibility(
        visible = letter != null,
        enter = if (activeMotion) {
            fadeIn(tween(AetherTransitions.scaledMs(100, animationScale))) + scaleIn(
                initialScale = 0.80f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        } else fadeIn(tween(0)),
        exit = if (activeMotion) {
            val outMs = AetherTransitions.scaledMs(120, animationScale)
            fadeOut(tween(outMs)) + scaleOut(targetScale = 0.85f, animationSpec = tween(outMs))
        } else fadeOut(tween(0)),
        modifier = modifier,
    ) {
        val displayed = letter.orEmpty()
        val displayFont = LocalAetherDisplayFont.current
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, AetherThemeTokens.colors.accent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (activeMotion) {
                AnimatedContent(
                    targetState = displayed,
                    transitionSpec = {
                        val inMs = AetherTransitions.scaledMs(70, animationScale)
                        val outMs = AetherTransitions.scaledMs(50, animationScale)
                        fadeIn(tween(inMs)) togetherWith fadeOut(tween(outMs))
                    },
                    label = "floating_letter",
                ) { ch ->
                    Text(
                        text = ch,
                        fontFamily = displayFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            } else {
                Text(
                    text = displayed,
                    fontFamily = displayFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 24.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
