package app.aether.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Exact Obsidian Ridge (Dark) & Swiss Paper (Light) color tokens extracted from Stitch.
 */
object AetherColors {
    // Shared restrained accents & semantic indicators
    val MineralSlate = Color(0xFF5B8FB9)
    val Success = Color(0xFF4E9A76)
    val Warning = Color(0xFFD8A158)

    // Dark — Obsidian Neutral / Obsidian Ridge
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
    val DarkDisabledContent = Color(0xFF5A6169)
    val DarkDisabledContainer = Color(0xFF181C21)
    val DarkScrim = Color(0xBF0D0F12) // 75% default readability scrim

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
    val LightDisabledContent = Color(0xFF9AA1A9)
    val LightDisabledContainer = Color(0xFFE4E6EB)
    val LightScrim = Color(0xBF191C1F)
}

/**
 * Extended semantic tokens not represented directly in Material 3 ColorScheme.
 */
@Immutable
data class AetherExtendedColors(
    val accent: Color,
    val success: Color,
    val warning: Color,
    val divider: Color,
    val disabledContent: Color,
    val disabledContainer: Color,
    val iconChipContainer: Color,
    val notificationDot: Color,
    val scrimOverlay: Color,
    val destructiveButton: Color,
    val onDestructiveButton: Color,
)

val DarkExtendedColors = AetherExtendedColors(
    accent = AetherColors.MineralSlate,
    success = AetherColors.Success,
    warning = AetherColors.Warning,
    divider = AetherColors.DarkOutlineVariant,
    disabledContent = AetherColors.DarkDisabledContent,
    disabledContainer = AetherColors.DarkDisabledContainer,
    iconChipContainer = AetherColors.DarkSurfaceContainer,
    notificationDot = AetherColors.MineralSlate,
    scrimOverlay = AetherColors.DarkScrim,
    destructiveButton = AetherColors.DarkErrorContainer,
    onDestructiveButton = AetherColors.DarkOnErrorContainer,
)

val LightExtendedColors = AetherExtendedColors(
    accent = AetherColors.MineralSlate,
    success = AetherColors.Success,
    warning = AetherColors.Warning,
    divider = AetherColors.LightOutlineVariant,
    disabledContent = AetherColors.LightDisabledContent,
    disabledContainer = AetherColors.LightDisabledContainer,
    iconChipContainer = AetherColors.LightSurfaceContainer,
    notificationDot = AetherColors.LightPrimary,
    scrimOverlay = AetherColors.LightScrim,
    destructiveButton = AetherColors.LightError,
    onDestructiveButton = AetherColors.LightOnError,
)

val LocalAetherColors = staticCompositionLocalOf { DarkExtendedColors }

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
