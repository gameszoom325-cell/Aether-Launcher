package app.aether.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

/**
 * Aether Minimal Monochrome Color System:
 * - Pure black (#000000) canvas in dark mode, crisp white (#FFFFFF) in light mode
 * - Strict grayscale hierarchy inspired by Nothing OS and Swiss editorial typography
 * - Subtle 1px structural hairlines (#262626 / #E5E5E5) replacing heavy bordered boxes
 *
 * Legacy semantic property names (`cyan`, `violet`, `lavender`, `indigo`) map calmly to
 * neutral grayscale tokens so every screen shares one disciplined monochrome language.
 */
object AetherColors {
    // Primary monochrome accent
    val Cobalt = Color(0xFFFFFFFF)
    val CobaltHover = Color(0xFFE5E5E5)
    val CobaltSoftDark = Color(0xFF1F1F1F)
    val CobaltSoftLight = Color(0xFFF4F4F5)

    // Backwards-compatible semantic slots mapped strictly to grayscale
    val ElectricBlue = Cobalt
    val DeepBlue = Color(0xFFD4D4D4)
    val CyberCyan = Color(0xFFD4D4D4)
    val Indigo = Color(0xFFA3A3A3)
    val DeepIndigo = Color(0xFF1F1F1F)
    val Violet = Color(0xFFA3A3A3)
    val DeepViolet = Color(0xFF141414)
    val Lavender = Color(0xFF737373)

    // Semantic indicators (restrained)
    val MineralSlate = Color(0xFFA3A3A3)
    val Success = Color(0xFFD4D4D4)
    val Warning = Color(0xFFA3A3A3)

    // Dark — Pure OLED Monochrome
    val DarkPrimary = Color(0xFFFFFFFF)
    val DarkOnPrimary = Color(0xFF000000)
    val DarkPrimaryContainer = Color(0xFF1F1F1F)
    val DarkOnPrimaryContainer = Color(0xFFFFFFFF)
    val DarkSecondary = Color(0xFFA3A3A3)
    val DarkOnSecondary = Color(0xFF000000)
    val DarkSecondaryContainer = Color(0xFF141414)
    val DarkOnSecondaryContainer = Color(0xFFFFFFFF)
    val DarkTertiary = Color(0xFFD4D4D4)
    val DarkError = Color(0xFFDC2626)
    val DarkOnError = Color(0xFFFFFFFF)
    val DarkErrorContainer = Color(0xFF2B1111)
    val DarkOnErrorContainer = Color(0xFFFCA5A5)

    val DarkBackground = Color(0xFF000000)
    val DarkSurface = Color(0xFF0A0A0A)
    val DarkSurfaceContainer = Color(0xFF141414)
    val DarkSurfaceContainerHigh = Color(0xFF1F1F1F)
    val DarkOnSurface = Color(0xFFFFFFFF)
    val DarkOnSurfaceVariant = Color(0xFFA3A3A3)
    val DarkOutline = Color(0xFF3A3A3A)
    val DarkOutlineVariant = Color(0xFF262626)
    val DarkDisabledContent = Color(0xFF525252)
    val DarkDisabledContainer = Color(0xFF141414)
    val DarkScrim = Color(0xA6000000)

    // Light — Pure Swiss Paper Monochrome
    val LightPrimary = Color(0xFF0A0A0A)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFF4F4F5)
    val LightOnPrimaryContainer = Color(0xFF0A0A0A)
    val LightSecondary = Color(0xFF525252)
    val LightOnSecondary = Color(0xFFFFFFFF)
    val LightSecondaryContainer = Color(0xFFF4F4F5)
    val LightOnSecondaryContainer = Color(0xFF0A0A0A)
    val LightTertiary = Color(0xFF3F3F46)
    val LightError = Color(0xFFB91C1C)
    val LightOnError = Color(0xFFFFFFFF)
    val LightErrorContainer = Color(0xFFFEE2E2)
    val LightOnErrorContainer = Color(0xFF7F1D1D)

    val LightBackground = Color(0xFFFFFFFF)
    val LightSurface = Color(0xFFFAFAFA)
    val LightSurfaceContainer = Color(0xFFF4F4F5)
    val LightSurfaceContainerHigh = Color(0xFFE4E4E7)
    val LightOnSurface = Color(0xFF0A0A0A)
    val LightOnSurfaceVariant = Color(0xFF525252)
    val LightOutline = Color(0xFFD4D4D4)
    val LightOutlineVariant = Color(0xFFE5E5E5)
    val LightDisabledContent = Color(0xFFA3A3A3)
    val LightDisabledContainer = Color(0xFFF4F4F5)
    val LightScrim = Color(0xA6FFFFFF)
}

@Immutable
enum class AetherAccentOption {
    AURORA_BLUE,
    CYBER_CYAN,
    ELECTRIC_VIOLET,
    SOFT_LAVENDER,
}

fun AetherAccentOption.primaryColor(darkTheme: Boolean): Color = when (this) {
    AetherAccentOption.AURORA_BLUE -> if (darkTheme) Color(0xFFFFFFFF) else Color(0xFF0A0A0A)    // Monochrome
    AetherAccentOption.CYBER_CYAN -> if (darkTheme) Color(0xFFD4D4D4) else Color(0xFF3F3F46)     // Ash
    AetherAccentOption.ELECTRIC_VIOLET -> if (darkTheme) Color(0xFFA3A3A3) else Color(0xFF525252) // Graphite
    AetherAccentOption.SOFT_LAVENDER -> if (darkTheme) Color(0xFF737373) else Color(0xFF71717A)   // Slate
}

fun AetherAccentOption.secondaryGlow(darkTheme: Boolean): Color = primaryColor(darkTheme)

/**
 * Extended semantic tokens for the Minimal Monochrome system.
 */
@Immutable
data class AetherExtendedColors(
    val accent: Color,
    val accentSecondary: Color,
    val indigo: Color,
    val violet: Color,
    val cyan: Color,
    val lavender: Color,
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
    val accentBrush: Brush,
    val ambientHeaderBrush: Brush,
)

private fun ensureContrastAccent(raw: Color, darkTheme: Boolean): Color {
    val lum = 0.2126f * raw.red + 0.7152f * raw.green + 0.0722f * raw.blue
    return if (darkTheme) {
        if (lum < 0.24f) {
            Color(
                red = (raw.red + (1f - raw.red) * 0.35f).coerceIn(0f, 1f),
                green = (raw.green + (1f - raw.green) * 0.35f).coerceIn(0f, 1f),
                blue = (raw.blue + (1f - raw.blue) * 0.35f).coerceIn(0f, 1f),
                alpha = 1f,
            )
        } else raw
    } else {
        if (lum > 0.50f) {
            Color(
                red = (raw.red * 0.60f).coerceIn(0f, 1f),
                green = (raw.green * 0.60f).coerceIn(0f, 1f),
                blue = (raw.blue * 0.60f).coerceIn(0f, 1f),
                alpha = 1f,
            )
        } else raw
    }
}

fun buildExtendedColors(
    darkTheme: Boolean,
    accentOption: AetherAccentOption = AetherAccentOption.AURORA_BLUE,
    customAccentColor: Color? = null,
    customSecondaryColor: Color? = null,
): AetherExtendedColors {
    val accent = customAccentColor?.let { ensureContrastAccent(it, darkTheme) } ?: accentOption.primaryColor(darkTheme)
    val secondary = customSecondaryColor?.let { ensureContrastAccent(it, darkTheme) } ?: accent
    return if (darkTheme) {
        AetherExtendedColors(
            accent = accent,
            accentSecondary = secondary,
            indigo = Color(0xFFA3A3A3),
            violet = Color(0xFFA3A3A3),
            cyan = Color(0xFFFFFFFF),
            lavender = Color(0xFFA3A3A3),
            success = AetherColors.Success,
            warning = AetherColors.Warning,
            divider = AetherColors.DarkOutlineVariant,
            disabledContent = AetherColors.DarkDisabledContent,
            disabledContainer = AetherColors.DarkDisabledContainer,
            iconChipContainer = AetherColors.DarkSurfaceContainer,
            notificationDot = accent,
            scrimOverlay = AetherColors.DarkScrim,
            destructiveButton = AetherColors.DarkError,
            onDestructiveButton = Color.White,
            accentBrush = SolidColor(accent),
            ambientHeaderBrush = SolidColor(Color.Transparent),
        )
    } else {
        AetherExtendedColors(
            accent = accent,
            accentSecondary = secondary,
            indigo = Color(0xFF525252),
            violet = Color(0xFF525252),
            cyan = Color(0xFF0A0A0A),
            lavender = Color(0xFF525252),
            success = Color(0xFF3F3F46),
            warning = Color(0xFF525252),
            divider = AetherColors.LightOutlineVariant,
            disabledContent = AetherColors.LightDisabledContent,
            disabledContainer = AetherColors.LightDisabledContainer,
            iconChipContainer = AetherColors.LightSurfaceContainer,
            notificationDot = accent,
            scrimOverlay = AetherColors.LightScrim,
            destructiveButton = AetherColors.LightError,
            onDestructiveButton = Color.White,
            accentBrush = SolidColor(accent),
            ambientHeaderBrush = SolidColor(Color.Transparent),
        )
    }
}

val DarkExtendedColors = buildExtendedColors(darkTheme = true)
val LightExtendedColors = buildExtendedColors(darkTheme = false)

val LocalAetherColors = staticCompositionLocalOf { DarkExtendedColors }

fun buildObsidianAuroraColorScheme(
    accentOption: AetherAccentOption = AetherAccentOption.AURORA_BLUE,
    customAccentColor: Color? = null,
    customSecondaryColor: Color? = null,
) = darkColorScheme(
    primary = customAccentColor?.let { ensureContrastAccent(it, darkTheme = true) } ?: accentOption.primaryColor(darkTheme = true),
    onPrimary = AetherColors.DarkOnPrimary,
    primaryContainer = AetherColors.DarkPrimaryContainer,
    onPrimaryContainer = AetherColors.DarkOnPrimaryContainer,
    secondary = customSecondaryColor?.let { ensureContrastAccent(it, darkTheme = true) } ?: AetherColors.DarkSecondary,
    onSecondary = AetherColors.DarkOnSecondary,
    secondaryContainer = AetherColors.DarkSecondaryContainer,
    onSecondaryContainer = AetherColors.DarkOnSecondaryContainer,
    tertiary = AetherColors.DarkTertiary,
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

fun buildPolarMistColorScheme(
    accentOption: AetherAccentOption = AetherAccentOption.AURORA_BLUE,
    customAccentColor: Color? = null,
    customSecondaryColor: Color? = null,
) = lightColorScheme(
    primary = customAccentColor?.let { ensureContrastAccent(it, darkTheme = false) } ?: accentOption.primaryColor(darkTheme = false),
    onPrimary = AetherColors.LightOnPrimary,
    primaryContainer = AetherColors.LightPrimaryContainer,
    onPrimaryContainer = AetherColors.LightOnPrimaryContainer,
    secondary = customSecondaryColor?.let { ensureContrastAccent(it, darkTheme = false) } ?: AetherColors.LightSecondary,
    onSecondary = AetherColors.LightOnSecondary,
    secondaryContainer = AetherColors.LightSecondaryContainer,
    onSecondaryContainer = AetherColors.LightOnSecondaryContainer,
    tertiary = AetherColors.LightTertiary,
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

val ObsidianDarkColorScheme = buildObsidianAuroraColorScheme()
val SwissPaperLightColorScheme = buildPolarMistColorScheme()
