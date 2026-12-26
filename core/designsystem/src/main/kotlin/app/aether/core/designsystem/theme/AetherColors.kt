package app.aether.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor

/**
 * Aether Swiss OLED Editorial Color System:
 * - True deep obsidian OLED canvas (#08090B) in dark mode, crisp paper (#FAFAFA) in light mode
 * - Single surgical cobalt accent (#2563EB) — zero neon purple/cyan rainbow noise
 * - Subtle 1px structural hairlines (#22252A / #E4E4E7) replacing heavy bordered boxes
 *
 * Legacy semantic property names (`cyan`, `violet`, `lavender`, `indigo`) map calmly to
 * zinc/cobalt tokens so every screen shares one disciplined, handcrafted editorial language.
 */
object AetherColors {
    // Primary surgical accent
    val Cobalt = Color(0xFF2563EB)
    val CobaltHover = Color(0xFF1D4ED8)
    val CobaltSoftDark = Color(0xFF12233D)
    val CobaltSoftLight = Color(0xFFEFF6FF)

    // Backwards-compatible semantic slots mapped calmly to the Swiss OLED palette
    val ElectricBlue = Cobalt
    val DeepBlue = CobaltHover
    val CyberCyan = Color(0xFF60A5FA)    // Muted steel-blue secondary indicator
    val Indigo = Color(0xFF9CA3AF)       // Quiet zinc neutral
    val DeepIndigo = Color(0xFF1D2126)
    val Violet = Color(0xFF9CA3AF)       // Quiet zinc neutral
    val DeepViolet = Color(0xFF16191D)
    val Lavender = Color(0xFF9CA3AF)     // Quiet zinc neutral

    // Semantic indicators
    val MineralSlate = Cobalt
    val Success = Color(0xFF22C55E)
    val Warning = Color(0xFFF59E0B)

    // Dark — Swiss OLED Editorial
    val DarkPrimary = Cobalt
    val DarkOnPrimary = Color(0xFFFFFFFF)
    val DarkPrimaryContainer = CobaltSoftDark
    val DarkOnPrimaryContainer = Color(0xFFDBEAFE)
    val DarkSecondary = Color(0xFF9CA3AF)
    val DarkOnSecondary = Color(0xFF08090B)
    val DarkSecondaryContainer = Color(0xFF16191D)
    val DarkOnSecondaryContainer = Color(0xFFF5F7FA)
    val DarkTertiary = Color(0xFF60A5FA)
    val DarkError = Color(0xFFEF4444)
    val DarkOnError = Color(0xFFFFFFFF)
    val DarkErrorContainer = Color(0xFF3A1216)
    val DarkOnErrorContainer = Color(0xFFFECACA)

    val DarkBackground = Color(0xFF08090B)
    val DarkSurface = Color(0xFF101214)
    val DarkSurfaceContainer = Color(0xFF16191D)
    val DarkSurfaceContainerHigh = Color(0xFF1D2126)
    val DarkOnSurface = Color(0xFFF5F7FA)
    val DarkOnSurfaceVariant = Color(0xFF9CA3AF)
    val DarkOutline = Color(0xFF343942)
    val DarkOutlineVariant = Color(0xFF22252A)
    val DarkDisabledContent = Color(0xFF667085)
    val DarkDisabledContainer = Color(0xFF101214)
    val DarkScrim = Color(0x9908090B)

    // Light — Swiss Paper
    val LightPrimary = Cobalt
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = CobaltSoftLight
    val LightOnPrimaryContainer = Color(0xFF1E3A8A)
    val LightSecondary = Color(0xFF52525B)
    val LightOnSecondary = Color(0xFFFFFFFF)
    val LightSecondaryContainer = Color(0xFFF4F4F5)
    val LightOnSecondaryContainer = Color(0xFF09090B)
    val LightTertiary = CobaltHover
    val LightError = Color(0xFFDC2626)
    val LightOnError = Color(0xFFFFFFFF)
    val LightErrorContainer = Color(0xFFFEE2E2)
    val LightOnErrorContainer = Color(0xFF7F1D1D)

    val LightBackground = Color(0xFFFAFAFA)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceContainer = Color(0xFFF4F4F5)
    val LightSurfaceContainerHigh = Color(0xFFE4E4E7)
    val LightOnSurface = Color(0xFF09090B)
    val LightOnSurfaceVariant = Color(0xFF52525B)
    val LightOutline = Color(0xFFD4D4D8)
    val LightOutlineVariant = Color(0xFFE4E4E7)
    val LightDisabledContent = Color(0xFF71717A)
    val LightDisabledContainer = Color(0xFFF4F4F5)
    val LightScrim = Color(0x99FAFAFA)
}

@Immutable
enum class AetherAccentOption {
    AURORA_BLUE,
    CYBER_CYAN,
    ELECTRIC_VIOLET,
    SOFT_LAVENDER,
}

fun AetherAccentOption.primaryColor(darkTheme: Boolean): Color = when (this) {
    AetherAccentOption.AURORA_BLUE -> AetherColors.Cobalt
    AetherAccentOption.CYBER_CYAN -> if (darkTheme) Color(0xFF0EA5E9) else Color(0xFF0284C7)
    AetherAccentOption.ELECTRIC_VIOLET -> if (darkTheme) Color(0xFF71717A) else Color(0xFF18181B) // Monochrome Graphite
    AetherAccentOption.SOFT_LAVENDER -> if (darkTheme) Color(0xFF10B981) else Color(0xFF059669)    // Forest Emerald
}

fun AetherAccentOption.secondaryGlow(darkTheme: Boolean): Color = primaryColor(darkTheme)

/**
 * Extended semantic tokens for the Swiss OLED Editorial system.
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
            indigo = Color(0xFF9CA3AF),
            violet = Color(0xFF9CA3AF),
            cyan = accent,
            lavender = Color(0xFF9CA3AF),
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
            indigo = Color(0xFF52525B),
            violet = Color(0xFF52525B),
            cyan = accent,
            lavender = Color(0xFF52525B),
            success = Color(0xFF16A34A),
            warning = Color(0xFFD97706),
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
