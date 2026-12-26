package app.aether.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * Aether Aurora color system:
 * Rich deep navy canvases paired with intelligent accents across indigo, electric blue,
 * violet, cyan, and lavender — zero boring black-and-white flatness.
 */
object AetherColors {
    // Signature Aurora Spectrum
    val ElectricBlue = Color(0xFF4F9EFF)
    val DeepBlue = Color(0xFF2563EB)
    val CyberCyan = Color(0xFF22D3EE)
    val Indigo = Color(0xFF6366F1)
    val DeepIndigo = Color(0xFF3730A3)
    val Violet = Color(0xFF8B5CF6)
    val DeepViolet = Color(0xFF5B21B6)
    val Lavender = Color(0xFFC4B5FD)

    // Semantic indicators
    val MineralSlate = ElectricBlue
    val Success = Color(0xFF2DD4BF) // Luminous teal-mint
    val Warning = Color(0xFFFBBF24) // Warm amber

    // Dark — Midnight Aurora (Deep Navy canvas, never flat black)
    val DarkPrimary = ElectricBlue
    val DarkOnPrimary = Color(0xFF041024)
    val DarkPrimaryContainer = Color(0xFF132A54)
    val DarkOnPrimaryContainer = Color(0xFFDBEAFE)
    val DarkSecondary = Lavender
    val DarkOnSecondary = Color(0xFF120E2D)
    val DarkSecondaryContainer = Color(0xFF1C1F3E)
    val DarkOnSecondaryContainer = Color(0xFFEDE9FE)
    val DarkTertiary = CyberCyan
    val DarkError = Color(0xFFFB7185)
    val DarkOnError = Color(0xFF4C0519)
    val DarkErrorContainer = Color(0xFF6A102B)
    val DarkOnErrorContainer = Color(0xFFFFE4E6)

    val DarkBackground = Color(0xFF060A18)
    val DarkSurface = Color(0xFF0B1126)
    val DarkSurfaceContainer = Color(0xFF121936)
    val DarkSurfaceContainerHigh = Color(0xFF1B244B)
    val DarkOnSurface = Color(0xFFF1F5FF)
    val DarkOnSurfaceVariant = Color(0xFFA5B4D4)
    val DarkOutline = Color(0xFF3B4A7A)
    val DarkOutlineVariant = Color(0xFF1F2B52)
    val DarkDisabledContent = Color(0xFF52628D)
    val DarkDisabledContainer = Color(0xFF101730)
    val DarkScrim = Color(0x7A060A18)

    // Light — Polar Mist (Crisp periwinkle-tinted daylight canvas)
    val LightPrimary = Color(0xFF2563EB)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFDBEAFE)
    val LightOnPrimaryContainer = Color(0xFF0B2559)
    val LightSecondary = Color(0xFF5B21B6)
    val LightOnSecondary = Color(0xFFFFFFFF)
    val LightSecondaryContainer = Color(0xFFEDE9FE)
    val LightOnSecondaryContainer = Color(0xFF2E1065)
    val LightTertiary = Color(0xFF0891B2)
    val LightError = Color(0xFFE11D48)
    val LightOnError = Color(0xFFFFFFFF)
    val LightErrorContainer = Color(0xFFFFE4E6)
    val LightOnErrorContainer = Color(0xFF881337)

    val LightBackground = Color(0xFFF3F6FF)
    val LightSurface = Color(0xFFEAEEFA)
    val LightSurfaceContainer = Color(0xFFE1E7F7)
    val LightSurfaceContainerHigh = Color(0xFFD5DEF5)
    val LightOnSurface = Color(0xFF0B1229)
    val LightOnSurfaceVariant = Color(0xFF42517A)
    val LightOutline = Color(0xFF7B8AB5)
    val LightOutlineVariant = Color(0xFFCBD5F0)
    val LightDisabledContent = Color(0xFF8A97BA)
    val LightDisabledContainer = Color(0xFFE3E8F6)
    val LightScrim = Color(0x88EBF0FF)
}

@Immutable
enum class AetherAccentOption {
    AURORA_BLUE,
    CYBER_CYAN,
    ELECTRIC_VIOLET,
    SOFT_LAVENDER,
}

fun AetherAccentOption.primaryColor(darkTheme: Boolean): Color = when (this) {
    AetherAccentOption.AURORA_BLUE -> if (darkTheme) AetherColors.ElectricBlue else Color(0xFF2563EB)
    AetherAccentOption.CYBER_CYAN -> if (darkTheme) AetherColors.CyberCyan else Color(0xFF0891B2)
    AetherAccentOption.ELECTRIC_VIOLET -> if (darkTheme) AetherColors.Violet else Color(0xFF7C3AED)
    AetherAccentOption.SOFT_LAVENDER -> if (darkTheme) AetherColors.Lavender else Color(0xFF6D28D9)
}

fun AetherAccentOption.secondaryGlow(darkTheme: Boolean): Color = when (this) {
    AetherAccentOption.AURORA_BLUE -> if (darkTheme) AetherColors.CyberCyan else AetherColors.Indigo
    AetherAccentOption.CYBER_CYAN -> if (darkTheme) AetherColors.ElectricBlue else AetherColors.DeepBlue
    AetherAccentOption.ELECTRIC_VIOLET -> if (darkTheme) AetherColors.Lavender else AetherColors.Indigo
    AetherAccentOption.SOFT_LAVENDER -> if (darkTheme) AetherColors.CyberCyan else AetherColors.Violet
}

/**
 * Extended Aurora semantic tokens not represented directly in Material 3 ColorScheme.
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
        if (lum < 0.32f) {
            Color(
                red = (raw.red + (1f - raw.red) * 0.42f).coerceIn(0f, 1f),
                green = (raw.green + (1f - raw.green) * 0.42f).coerceIn(0f, 1f),
                blue = (raw.blue + (1f - raw.blue) * 0.42f).coerceIn(0f, 1f),
                alpha = 1f,
            )
        } else raw
    } else {
        if (lum > 0.48f) {
            Color(
                red = (raw.red * 0.62f).coerceIn(0f, 1f),
                green = (raw.green * 0.62f).coerceIn(0f, 1f),
                blue = (raw.blue * 0.62f).coerceIn(0f, 1f),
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
    val secondary = customSecondaryColor?.let { ensureContrastAccent(it, darkTheme) } ?: accentOption.secondaryGlow(darkTheme)
    return if (darkTheme) {
        AetherExtendedColors(
            accent = accent,
            accentSecondary = secondary,
            indigo = AetherColors.Indigo,
            violet = AetherColors.Violet,
            cyan = AetherColors.CyberCyan,
            lavender = AetherColors.Lavender,
            success = AetherColors.Success,
            warning = AetherColors.Warning,
            divider = Color.White.copy(alpha = 0.085f),
            disabledContent = AetherColors.DarkDisabledContent,
            disabledContainer = AetherColors.DarkDisabledContainer,
            iconChipContainer = Color(0xFF131B3A).copy(alpha = 0.72f),
            notificationDot = accent,
            scrimOverlay = AetherColors.DarkScrim,
            destructiveButton = AetherColors.DarkErrorContainer,
            onDestructiveButton = AetherColors.DarkOnErrorContainer,
            accentBrush = Brush.horizontalGradient(listOf(accent, secondary)),
            ambientHeaderBrush = Brush.linearGradient(
                listOf(
                    accent.copy(alpha = 0.24f),
                    secondary.copy(alpha = 0.14f),
                    Color.Transparent,
                ),
            ),
        )
    } else {
        AetherExtendedColors(
            accent = accent,
            accentSecondary = secondary,
            indigo = Color(0xFF4F46E5),
            violet = Color(0xFF7C3AED),
            cyan = Color(0xFF0891B2),
            lavender = Color(0xFF6D28D9),
            success = Color(0xFF0D9488),
            warning = Color(0xFFD97706),
            divider = Color(0xFF1E2B55).copy(alpha = 0.10f),
            disabledContent = AetherColors.LightDisabledContent,
            disabledContainer = AetherColors.LightDisabledContainer,
            iconChipContainer = Color.White.copy(alpha = 0.80f),
            notificationDot = accent,
            scrimOverlay = AetherColors.LightScrim,
            destructiveButton = AetherColors.LightError,
            onDestructiveButton = AetherColors.LightOnError,
            accentBrush = Brush.horizontalGradient(listOf(accent, secondary)),
            ambientHeaderBrush = Brush.linearGradient(
                listOf(
                    accent.copy(alpha = 0.12f),
                    secondary.copy(alpha = 0.08f),
                    Color.Transparent,
                ),
            ),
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
    secondary = customSecondaryColor?.let { ensureContrastAccent(it, darkTheme = true) } ?: AetherColors.Lavender,
    onSecondary = AetherColors.DarkOnSecondary,
    secondaryContainer = AetherColors.DarkSecondaryContainer,
    onSecondaryContainer = AetherColors.DarkOnSecondaryContainer,
    tertiary = AetherColors.CyberCyan,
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
