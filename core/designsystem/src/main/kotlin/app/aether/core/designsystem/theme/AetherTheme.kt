package app.aether.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

/**
 * Convenience accessor for Aether Aurora semantic tokens alongside [MaterialTheme].
 */
object AetherThemeTokens {
    val colors: AetherExtendedColors
        @Composable @ReadOnlyComposable
        get() = LocalAetherColors.current

    val extraTypography: AetherExtraTypography
        @Composable @ReadOnlyComposable
        get() = LocalAetherExtraTypography.current
}

/**
 * Root theme for Aether Launcher — Aurora Midnight Navy (dark) & Polar Mist (light),
 * with dynamic accent palettes, optional wallpaper-derived color extraction,
 * and live customizable Google/Fontshare/Downloaded/Custom TTF+OTF fonts.
 */
@Composable
fun AetherTheme(
    darkTheme: Boolean = true,
    accentOption: AetherAccentOption = AetherAccentOption.AURORA_BLUE,
    customAccentColor: Color? = null,
    customSecondaryColor: Color? = null,
    fontOption: AetherFontOption = AetherFontOption.PLUS_JAKARTA_SANS,
    fontWeight: FontWeight = FontWeight.Medium,
    clockOnlyFont: Boolean = false,
    customFontFamily: FontFamily? = null,
    clockFontOption: AetherFontOption? = null,
    headingFontOption: AetherFontOption? = null,
    bodyFontOption: AetherFontOption? = null,
    content: @Composable () -> Unit,
) {
    val colorScheme = remember(darkTheme, accentOption, customAccentColor, customSecondaryColor) {
        if (darkTheme) buildObsidianAuroraColorScheme(accentOption, customAccentColor, customSecondaryColor)
        else buildPolarMistColorScheme(accentOption, customAccentColor, customSecondaryColor)
    }
    val extendedColors = remember(darkTheme, accentOption, customAccentColor, customSecondaryColor) {
        buildExtendedColors(darkTheme, accentOption, customAccentColor, customSecondaryColor)
    }
    val displayFont = remember(fontOption, clockFontOption, customFontFamily) {
        (clockFontOption ?: fontOption).toDisplayFontFamily(customFontFamily)
    }
    val typography = remember(fontOption, clockOnlyFont, customFontFamily, fontWeight, headingFontOption, bodyFontOption) {
        buildAetherTypography(fontOption, clockOnlyFont, customFontFamily, fontWeight, headingFontOption, bodyFontOption)
    }
    val extraTypography = remember(fontOption, clockOnlyFont, customFontFamily, fontWeight, clockFontOption, headingFontOption, bodyFontOption) {
        buildAetherExtraTypography(fontOption, clockOnlyFont, customFontFamily, fontWeight, clockFontOption, headingFontOption, bodyFontOption)
    }

    CompositionLocalProvider(
        LocalAetherColors provides extendedColors,
        LocalAetherDisplayFont provides displayFont,
        LocalCustomFontFamily provides customFontFamily,
        LocalAetherFontWeight provides fontWeight,
        LocalAetherExtraTypography provides extraTypography,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AetherShapes,
            content = content,
        )
    }
}
