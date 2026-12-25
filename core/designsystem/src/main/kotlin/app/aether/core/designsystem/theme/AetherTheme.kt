package app.aether.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Convenience accessor matching Stitch semantic tokens alongside [MaterialTheme].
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
 * Root theme for Aether Launcher — Obsidian Ridge dark first, Swiss Paper light supported.
 */
@Composable
fun AetherTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) ObsidianDarkColorScheme else SwissPaperLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val extraTypography = AetherExtraTypography()

    CompositionLocalProvider(
        LocalAetherColors provides extendedColors,
        LocalAetherExtraTypography provides extraTypography,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AetherTypography,
            shapes = AetherShapes,
            content = content,
        )
    }
}
