package app.aether.core.designsystem.effects

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.theme.AetherMotion
import app.aether.core.designsystem.theme.AetherThemeTokens

/**
 * Refined minimalist clock component with optional animated digit transitions,
 * gentle breathing separator pulse, and contrast-aware legibility shadow.
 * Completely independent of the wallpaper behind it.
 */
@Composable
fun AetherClockDisplay(
    hoursText: String,
    minutesText: String,
    dateText: String,
    primaryColor: Color,
    secondaryColor: Color,
    animationsEnabled: Boolean,
    textShadowEnabled: Boolean,
    isDarkBackdrop: Boolean,
    modifier: Modifier = Modifier,
) {
    val shadow = if (textShadowEnabled) {
        Shadow(
            color = if (isDarkBackdrop) Color.Black.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.72f),
            offset = Offset(0f, 2f),
            blurRadius = 14f,
        )
    } else {
        null
    }

    val colonAlpha = if (animationsEnabled) {
        val transition = rememberInfiniteTransition(label = "clock_colon")
        val value by transition.animateFloat(
            initialValue = 1.0f,
            targetValue = 0.38f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1_600, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "colon_pulse",
        )
        value
    } else {
        0.92f
    }

    val heroStyle = AetherThemeTokens.extraTypography.clockDisplayHero.copy(shadow = shadow)
    val dateStyle = AetherThemeTokens.extraTypography.editorialDate.copy(shadow = shadow)

    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AnimatedClockSegment(
                text = hoursText,
                style = heroStyle,
                color = primaryColor,
                animated = animationsEnabled,
            )
            Text(
                text = ":",
                style = heroStyle.copy(fontWeight = FontWeight.Medium),
                color = primaryColor,
                modifier = Modifier.graphicsLayer { alpha = colonAlpha },
            )
            AnimatedClockSegment(
                text = minutesText,
                style = heroStyle,
                color = primaryColor,
                animated = animationsEnabled,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = dateText.uppercase(),
            style = dateStyle.copy(letterSpacing = 1.6.sp, fontSize = 12.sp),
            color = secondaryColor,
        )
    }
}

@Composable
private fun AnimatedClockSegment(
    text: String,
    style: androidx.compose.ui.text.TextStyle,
    color: Color,
    animated: Boolean,
) {
    if (!animated) {
        Text(text = text, style = style, color = color)
        return
    }
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            (fadeIn(tween(AetherMotion.SURFACE_ENTER_MS)) +
                slideInVertically(tween(AetherMotion.SURFACE_ENTER_MS, easing = AetherMotion.SurfaceEnterEasing)) { it / 3 })
                .togetherWith(
                    fadeOut(tween(AetherMotion.SURFACE_EXIT_MS)) +
                        slideOutVertically(tween(AetherMotion.SURFACE_EXIT_MS, easing = AetherMotion.SurfaceExitEasing)) { -it / 3 },
                )
        },
        label = "clock_digit",
    ) { segment ->
        Text(text = segment, style = style, color = color)
    }
}
