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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.designsystem.theme.RedHatDisplayFamily

/**
 * Independent floating letter indicator shown during A–Z rail scrubbing.
 * Features spring enter/exit motion, animated letter crossfade, and an optional
 * subtle glow halo decoupled from the rest of the drawer UI.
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
            fadeIn(tween(120)) + scaleIn(
                initialScale = 0.72f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        } else {
            fadeIn(tween(0))
        },
        exit = if (animationsEnabled) {
            fadeOut(tween(160)) + scaleOut(targetScale = 0.80f, animationSpec = tween(160))
        } else {
            fadeOut(tween(0))
        },
        modifier = modifier,
    ) {
        val displayed = letter.orEmpty()
        val accent = AetherThemeTokens.colors.accent
        Box(contentAlignment = Alignment.Center) {
            if (glowEnabled) {
                Box(
                    modifier = Modifier
                        .size(104.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    accent.copy(alpha = 0.24f),
                                    accent.copy(alpha = 0.06f),
                                    Color.Transparent,
                                ),
                            ),
                        ),
                )
            }
            Surface(
                modifier = Modifier.size(64.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                border = BorderStroke(
                    AetherSize.Hairline,
                    accent.copy(alpha = 0.7f),
                ),
                shadowElevation = 6.dp,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (animationsEnabled) {
                        AnimatedContent(
                            targetState = displayed,
                            transitionSpec = {
                                fadeIn(tween(90)) + scaleIn(initialScale = 0.82f, animationSpec = tween(90)) togetherWith
                                    fadeOut(tween(70))
                            },
                            label = "floating_letter",
                        ) { ch ->
                            Text(
                                text = ch,
                                fontFamily = RedHatDisplayFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 28.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    } else {
                        Text(
                            text = displayed,
                            fontFamily = RedHatDisplayFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 28.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        }
    }
}
