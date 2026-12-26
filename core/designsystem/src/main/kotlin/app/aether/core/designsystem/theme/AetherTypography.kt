package app.aether.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.R

/**
 * Bundled static font families from Stitch (no Play Services font latency at startup).
 */
val RedHatDisplayFamily = FontFamily(
    Font(resId = R.font.red_hat_display_medium, weight = FontWeight.Medium),
    Font(resId = R.font.red_hat_display_semibold, weight = FontWeight.SemiBold),
)

val CommissionerFamily = FontFamily(
    Font(resId = R.font.commissioner_regular, weight = FontWeight.Normal),
    Font(resId = R.font.commissioner_medium, weight = FontWeight.Medium),
    Font(resId = R.font.commissioner_semibold, weight = FontWeight.SemiBold),
)

val RedHatMonoFamily = FontFamily(
    Font(resId = R.font.red_hat_mono_medium, weight = FontWeight.Medium),
)

/**
 * Extended typography styles matching Stitch's desktop/mobile clock & monospaced metadata slots.
 */
@Immutable
data class AetherExtraTypography(
    val displayLargeTall: TextStyle = TextStyle(
        fontFamily = RedHatDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        letterSpacing = (-1.0).sp,
        fontFeatureSettings = "tnum",
    ),
    val monoSmall: TextStyle = TextStyle(
        fontFamily = RedHatMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
    val monoMedium: TextStyle = TextStyle(
        fontFamily = RedHatMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
    val sectionLabel: TextStyle = TextStyle(
        fontFamily = CommissionerFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
    ),
    val clockDisplayHero: TextStyle = TextStyle(
        fontFamily = RedHatDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 58.sp,
        lineHeight = 62.sp,
        letterSpacing = (-1.8).sp,
        fontFeatureSettings = "tnum",
    ),
    val editorialDate: TextStyle = TextStyle(
        fontFamily = CommissionerFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.6.sp,
    ),
)

val LocalAetherExtraTypography = staticCompositionLocalOf { AetherExtraTypography() }

val AetherTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = RedHatDisplayFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum",
    ),
    headlineLarge = TextStyle(
        fontFamily = RedHatDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = RedHatDisplayFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = CommissionerFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = CommissionerFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = CommissionerFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = CommissionerFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp,
    ),
)
