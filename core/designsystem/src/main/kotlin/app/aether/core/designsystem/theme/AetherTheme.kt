package app.aether.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Exact color tokens extracted from the Stitch Aether Launcher design system.
 */
object AetherColors {
    val MineralSlate = Color(0xFF5B8FB9)
    val Success = Color(0xFF4E9A76)
    val Warning = Color(0xFFD8A158)

    // Dark — Obsidian Neutral
    val DarkPrimary = Color(0xFF98CCF9)
    val DarkOnPrimary = Color(0xFF003350)
    val DarkPrimaryContainer = Color(0xFF054B71)
    val DarkOnPrimaryContainer = Color(0xFFCCE5FF)
    val DarkSecondary = Color(0xFFA8B0B8)
    val DarkOnSecondary = Color(0xFF15181D)
    val DarkSecondaryContainer = Color(0xFF1C2025)
    val DarkOnSecondaryContainer = Color(0xFFF5F5F4)
    val DarkError = Color(0xFFFFB4AB)
    val DarkOnError = Color(0xFF690005)
    val DarkErrorContainer = Color(0xFF93000A)
    val DarkOnErrorContainer = Color(0xFFFFDAD6)
    val DarkBackground = Color(0xFF0D0F12)
    val DarkSurface = Color(0xFF15181D)
    val DarkSurfaceContainer = Color(0xFF1C2025)
    val DarkSurfaceContainerHigh = Color(0xFF252A30)
    val DarkOnSurface = Color(0xFFF5F5F4)
    val DarkOnSurfaceVariant = Color(0xFFA8B0B8)
    val DarkOutline = Color(0xFF6B727B)
    val DarkOutlineVariant = Color(0xFF2B3137)

    // Light — Swiss Paper
    val LightPrimary = Color(0xFF286088)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFD1E5F9)
    val LightOnPrimaryContainer = Color(0xFF001E31)
    val LightSecondary = Color(0xFF4E6071)
    val LightOnSecondary = Color(0xFFFFFFFF)
    val LightSecondaryContainer = Color(0xFFE7F2FF)
    val LightOnSecondaryContainer = Color(0xFF203242)
    val LightError = Color(0xFFBA1A1A)
    val LightOnError = Color(0xFFFFFFFF)
    val LightErrorContainer = Color(0xFFFFDAD6)
    val LightOnErrorContainer = Color(0xFF93000A)
    val LightBackground = Color(0xFFF9F9FD)
    val LightSurface = Color(0xFFF3F3F7)
    val LightSurfaceContainer = Color(0xFFEDEEF1)
    val LightSurfaceContainerHigh = Color(0xFFE7E8EC)
    val LightOnSurface = Color(0xFF191C1F)
    val LightOnSurfaceVariant = Color(0xFF41474E)
    val LightOutline = Color(0xFF71787F)
    val LightOutlineVariant = Color(0xFFC1C7CF)
}

object AetherSpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 16.dp
    val Lg = 24.dp
    val Xl = 32.dp
    val Section = 40.dp
    val PageMargin = 20.dp
}

object AetherMotion {
    const val STATE_CHANGE_MS = 100
    const val SURFACE_ENTER_MS = 220
    const val SURFACE_EXIT_MS = 150
    val StateChangeEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
    val SurfaceEnterEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val SurfaceExitEasing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
}

val ObsidianDarkColorScheme = darkColorScheme(
    primary = AetherColors.DarkPrimary,
    onPrimary = AetherColors.DarkOnPrimary,
    primaryContainer = AetherColors.DarkPrimaryContainer,
    onPrimaryContainer = AetherColors.DarkOnPrimaryContainer,
    secondary = AetherColors.DarkSecondary,
    onSecondary = AetherColors.DarkOnSecondary,
    secondaryContainer = AetherColors.DarkSecondaryContainer,
    onSecondaryContainer = AetherColors.DarkOnSecondaryContainer,
    error = AetherColors.DarkError,
    onError = AetherColors.DarkOnError,
    errorContainer = AetherColors.DarkErrorContainer,
    onErrorContainer = AetherColors.DarkOnErrorContainer,
    background = AetherColors.DarkBackground,
    onBackground = AetherColors.DarkOnSurface,
    surface = AetherColors.DarkSurface,
    onSurface = AetherColors.DarkOnSurface,
    surfaceVariant = AetherColors.DarkSurfaceContainer,
    onSurfaceVariant = AetherColors.DarkOnSurfaceVariant,
    surfaceContainerLowest = AetherColors.DarkBackground,
    surfaceContainerLow = AetherColors.DarkSurface,
    surfaceContainer = AetherColors.DarkSurfaceContainer,
    surfaceContainerHigh = AetherColors.DarkSurfaceContainerHigh,
    outline = AetherColors.DarkOutline,
    outlineVariant = AetherColors.DarkOutlineVariant,
)

val SwissPaperLightColorScheme = lightColorScheme(
    primary = AetherColors.LightPrimary,
    onPrimary = AetherColors.LightOnPrimary,
    primaryContainer = AetherColors.LightPrimaryContainer,
    onPrimaryContainer = AetherColors.LightOnPrimaryContainer,
    secondary = AetherColors.LightSecondary,
    onSecondary = AetherColors.LightOnSecondary,
    secondaryContainer = AetherColors.LightSecondaryContainer,
    onSecondaryContainer = AetherColors.LightOnSecondaryContainer,
    error = AetherColors.LightError,
    onError = AetherColors.LightOnError,
    errorContainer = AetherColors.LightErrorContainer,
    onErrorContainer = AetherColors.LightOnErrorContainer,
    background = AetherColors.LightBackground,
    onBackground = AetherColors.LightOnSurface,
    surface = AetherColors.LightSurface,
    onSurface = AetherColors.LightOnSurface,
    surfaceVariant = AetherColors.LightSurfaceContainer,
    onSurfaceVariant = AetherColors.LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = AetherColors.LightSurface,
    surfaceContainer = AetherColors.LightSurfaceContainer,
    surfaceContainerHigh = AetherColors.LightSurfaceContainerHigh,
    outline = AetherColors.LightOutline,
    outlineVariant = AetherColors.LightOutlineVariant,
)

val AetherShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

// Bundled Red Hat Display, Commissioner, and Red Hat Mono font files land in Phase 2.
val AetherTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.25).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp,
    ),
)

@Composable
fun AetherTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) ObsidianDarkColorScheme else SwissPaperLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AetherTypography,
        shapes = AetherShapes,
        content = content,
    )
}
