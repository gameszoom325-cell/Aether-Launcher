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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.designsystem.theme.LocalAetherDisplayFont

/**
 * Luminous floating A–Z scrubbing indicator with Aurora radial halo and zero boxy borders.
 */
@Composable
fun FloatingLetterIndicator(
    letter: String?,
    modifier: Modifier = Modifier,
    glowEnabled: Boolean = true,
    animationsEnabled: Boolean = true,
) {
    AnimatedVisibility(
        visible = letter != null,
        enter = if (animationsEnabled) {
            fadeIn(tween(110)) + scaleIn(
                initialScale = 0.72f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        } else fadeIn(tween(0)),
        exit = if (animationsEnabled) {
            fadeOut(tween(140)) + scaleOut(targetScale = 0.80f, animationSpec = tween(140))
        } else fadeOut(tween(0)),
        modifier = modifier,
    ) {
        val displayed = letter.orEmpty()
        val accent = AetherThemeTokens.colors.accent
        val displayFont = LocalAetherDisplayFont.current
        Box(contentAlignment = Alignment.Center) {
            if (glowEnabled) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.34f),
                                    AetherColors.Violet.copy(alpha = 0.16f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
            }
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.92f),
                                AetherColors.Violet.copy(alpha = 0.92f),
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (animationsEnabled) {
                    AnimatedContent(
                        targetState = displayed,
                        transitionSpec = {
                            fadeIn(tween(80)) + scaleIn(initialScale = 0.84f, animationSpec = tween(80)) togetherWith
                                fadeOut(tween(60))
                        },
                        label = "floating_letter",
                    ) { ch ->
                        Text(
                            text = ch,
                            fontFamily = displayFont,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                } else {
                    Text(
                        text = displayed,
                        fontFamily = displayFont,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 28.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}
