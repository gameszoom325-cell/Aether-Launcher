package app.aether.core.designsystem.effects

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.theme.AetherMotion
import app.aether.core.designsystem.theme.AetherThemeTokens

@Immutable
enum class ClockStyleOption {
    INLINE,
    STACKED,
    MINIMAL,
}

/**
 * Battery-efficient hero clock display supporting Inline, Stacked, and Minimal styles.
 * Keeps crisp once-per-minute rolling digit transitions with ZERO continuous idle frame loops
 * (0 FPS while idle on Home instead of waking Choreographer/GPU at 60–120 Hz nonstop).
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
    accentColor: Color = AetherThemeTokens.colors.cyan,
    styleOption: ClockStyleOption = ClockStyleOption.INLINE,
    clockScale: Float = 1.0f,
    showDate: Boolean = true,
) {
    val safeScale = clockScale.coerceIn(0.75f, 1.40f)
    val isResumed = rememberIsLifecycleResumed()
    val animateDigits = animationsEnabled && isResumed
    val shadow = remember(textShadowEnabled, isDarkBackdrop) {
        if (textShadowEnabled) {
            Shadow(
                color = if (isDarkBackdrop) Color.Black.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.72f),
                offset = Offset(0f, 3f),
                blurRadius = 18f,
            )
        } else {
            null
        }
    }

    val baseHero = AetherThemeTokens.extraTypography.clockDisplayHero
    val baseDate = AetherThemeTokens.extraTypography.editorialDate
    val heroStyle = remember(baseHero, shadow, styleOption, safeScale) {
        when (styleOption) {
            ClockStyleOption.INLINE -> baseHero.copy(
                fontSize = (baseHero.fontSize.value * safeScale).sp,
                lineHeight = (baseHero.lineHeight.value * safeScale).sp,
                shadow = shadow,
            )
            ClockStyleOption.STACKED -> baseHero.copy(
                fontSize = (72f * safeScale).sp,
                lineHeight = (68f * safeScale).sp,
                letterSpacing = (-2.5f * safeScale).sp,
                shadow = shadow,
            )
            ClockStyleOption.MINIMAL -> baseHero.copy(
                fontSize = (44f * safeScale).sp,
                lineHeight = (46f * safeScale).sp,
                letterSpacing = (-1.2f * safeScale).sp,
                shadow = shadow,
            )
        }
    }
    val colonStyle = remember(heroStyle) { heroStyle.copy(fontWeight = FontWeight.Light) }
    val colonColor = remember(primaryColor) { primaryColor.copy(alpha = 0.76f) }
    val dateStyle = remember(baseDate, shadow) {
        baseDate.copy(
            shadow = shadow,
            letterSpacing = 0.sp,
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
        )
    }

    Column(modifier = modifier) {
        when (styleOption) {
            ClockStyleOption.STACKED -> {
                AnimatedClockSegment(
                    text = hoursText,
                    style = heroStyle,
                    color = primaryColor,
                    animated = animateDigits,
                )
                AnimatedClockSegment(
                    text = minutesText,
                    style = heroStyle,
                    color = accentColor,
                    animated = animateDigits,
                )
            }
            ClockStyleOption.INLINE, ClockStyleOption.MINIMAL -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AnimatedClockSegment(
                        text = hoursText,
                        style = heroStyle,
                        color = primaryColor,
                        animated = animateDigits,
                    )
                    Text(
                        text = ":",
                        style = colonStyle,
                        color = colonColor,
                    )
                    AnimatedClockSegment(
                        text = minutesText,
                        style = heroStyle,
                        color = primaryColor,
                        animated = animateDigits,
                    )
                }
            }
        }
        if (showDate && dateText.isNotBlank()) {
            Spacer(modifier = Modifier.height(if (styleOption == ClockStyleOption.MINIMAL) 2.dp else 4.dp))
            Text(
                text = dateText,
                style = dateStyle,
                color = secondaryColor,
            )
        }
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
