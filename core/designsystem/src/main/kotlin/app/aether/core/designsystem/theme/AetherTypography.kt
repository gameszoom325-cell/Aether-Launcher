package app.aether.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.R

@OptIn(ExperimentalTextApi::class)
private fun variableFamily(resId: Int): FontFamily = FontFamily(
    Font(resId = resId, weight = FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(resId = resId, weight = FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(resId = resId, weight = FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(resId = resId, weight = FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
)

/**
 * Bundled Google Fonts, Fontshare, and OFL font families (zero network latency).
 * Variable TTFs expose real OpenType Regular/Medium/SemiBold/Bold weight axes.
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

val PlusJakartaSansFamily = variableFamily(R.font.plus_jakarta_sans)
val SatoshiFamily = FontFamily(Font(resId = R.font.satoshi))
val SpaceGroteskFamily = variableFamily(R.font.space_grotesk)
val OutfitFamily = variableFamily(R.font.outfit)
val SoraFamily = variableFamily(R.font.sora)
val ClashDisplayFamily = FontFamily(Font(resId = R.font.clash_display))
val SyneFamily = variableFamily(R.font.syne)
val JetBrainsMonoFamily = variableFamily(R.font.jetbrains_mono)

val GrenzeGotischFamily = FontFamily(
    Font(resId = R.font.grenze_gotisch_regular, weight = FontWeight.Normal),
    Font(resId = R.font.grenze_gotisch_medium, weight = FontWeight.Medium),
    Font(resId = R.font.grenze_gotisch_semibold, weight = FontWeight.SemiBold),
)

val Jersey15Family = FontFamily(Font(resId = R.font.jersey_15_regular))
val MetalManiaFamily = FontFamily(Font(resId = R.font.metal_mania_regular))
val PlaywriteFrTradGuidesFamily = FontFamily(Font(resId = R.font.playwrite_fr_trad_guides_regular))

val BebasNeueFamily = FontFamily(Font(resId = R.font.bebas_neue_regular))
val CaveatFamily = variableFamily(R.font.caveat)
val CorinthiaFamily = FontFamily(
    Font(resId = R.font.corinthia_regular, weight = FontWeight.Normal),
    Font(resId = R.font.corinthia_bold, weight = FontWeight.Bold),
)
val EduVicWaNtHandFamily = variableFamily(R.font.edu_vic_wa_nt_hand)
val LobsterTwoFamily = FontFamily(
    Font(resId = R.font.lobster_two_regular, weight = FontWeight.Normal),
    Font(resId = R.font.lobster_two_bold, weight = FontWeight.Bold),
)
val PlaywriteNzGuidesFamily = FontFamily(Font(resId = R.font.playwrite_nz_guides_regular))
val SmoochSansFamily = variableFamily(R.font.smooch_sans)

/**
 * Pure UI-layer font selector decoupled from persistence/domain models.
 */
@Immutable
enum class AetherFontOption {
    AETHER_DEFAULT,
    PLUS_JAKARTA_SANS,
    SATOSHI,
    SYSTEM,
    ROBOTO,
    SPACE_GROTESK,
    OUTFIT,
    SORA,
    CLASH_DISPLAY,
    SYNE,
    JETBRAINS_MONO,
    GRENZE_GOTISCH,
    JERSEY_15,
    METAL_MANIA,
    PLAYWRITE_FR_TRAD_GUIDES,
    BEBAS_NEUE,
    CAVEAT,
    CORINTHIA,
    EDU_VIC_WA_NT_HAND,
    LOBSTER_TWO,
    PLAYWRITE_NZ_GUIDES,
    SMOOCH_SANS,
    CUSTOM,
}

fun AetherFontOption.toDisplayFontFamily(customFont: FontFamily? = null): FontFamily = when (this) {
    AetherFontOption.AETHER_DEFAULT -> RedHatDisplayFamily
    AetherFontOption.PLUS_JAKARTA_SANS -> PlusJakartaSansFamily
    AetherFontOption.SATOSHI -> SatoshiFamily
    AetherFontOption.SYSTEM -> FontFamily.SansSerif
    AetherFontOption.ROBOTO -> FontFamily.SansSerif
    AetherFontOption.SPACE_GROTESK -> SpaceGroteskFamily
    AetherFontOption.OUTFIT -> OutfitFamily
    AetherFontOption.SORA -> SoraFamily
    AetherFontOption.CLASH_DISPLAY -> ClashDisplayFamily
    AetherFontOption.SYNE -> SyneFamily
    AetherFontOption.JETBRAINS_MONO -> JetBrainsMonoFamily
    AetherFontOption.GRENZE_GOTISCH -> GrenzeGotischFamily
    AetherFontOption.JERSEY_15 -> Jersey15Family
    AetherFontOption.METAL_MANIA -> MetalManiaFamily
    AetherFontOption.PLAYWRITE_FR_TRAD_GUIDES -> PlaywriteFrTradGuidesFamily
    AetherFontOption.BEBAS_NEUE -> BebasNeueFamily
    AetherFontOption.CAVEAT -> CaveatFamily
    AetherFontOption.CORINTHIA -> CorinthiaFamily
    AetherFontOption.EDU_VIC_WA_NT_HAND -> EduVicWaNtHandFamily
    AetherFontOption.LOBSTER_TWO -> LobsterTwoFamily
    AetherFontOption.PLAYWRITE_NZ_GUIDES -> PlaywriteNzGuidesFamily
    AetherFontOption.SMOOCH_SANS -> SmoochSansFamily
    AetherFontOption.CUSTOM -> customFont ?: PlusJakartaSansFamily
}

fun AetherFontOption.toBodyFontFamily(
    clockOnly: Boolean,
    customFont: FontFamily? = null,
): FontFamily =
    if (clockOnly) PlusJakartaSansFamily
    else when (this) {
        AetherFontOption.AETHER_DEFAULT -> CommissionerFamily
        else -> toDisplayFontFamily(customFont)
    }

val LocalAetherDisplayFont = staticCompositionLocalOf<FontFamily> { PlusJakartaSansFamily }
val LocalCustomFontFamily = staticCompositionLocalOf<FontFamily?> { null }
val LocalAetherFontWeight = staticCompositionLocalOf { FontWeight.Medium }

/**
 * Extended typography styles matching Aether Aurora clock & monospaced metadata slots.
 */
@Immutable
data class AetherExtraTypography(
    val displayLargeTall: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 48.sp,
        lineHeight = 52.sp,
        letterSpacing = (-1.5).sp,
        fontFeatureSettings = "tnum",
    ),
    val monoSmall: TextStyle = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        fontFeatureSettings = "tnum",
    ),
    val monoMedium: TextStyle = TextStyle(
        fontFamily = JetBrainsMonoFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp,
        fontFeatureSettings = "tnum",
    ),
    val sectionLabel: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.4.sp,
    ),
    val clockDisplayHero: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 64.sp,
        lineHeight = 68.sp,
        letterSpacing = (-2.4).sp,
        fontFeatureSettings = "tnum",
    ),
    val editorialDate: TextStyle = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.8.sp,
    ),
)

val LocalAetherExtraTypography = staticCompositionLocalOf { AetherExtraTypography() }

fun buildAetherExtraTypography(
    fontOption: AetherFontOption,
    clockOnly: Boolean,
    customFont: FontFamily? = null,
    selectedWeight: FontWeight = FontWeight.Medium,
    clockFontOption: AetherFontOption? = null,
    headingFontOption: AetherFontOption? = null,
    bodyFontOption: AetherFontOption? = null,
): AetherExtraTypography {
    val effectiveClock = clockFontOption ?: fontOption
    val effectiveHeading = headingFontOption ?: fontOption
    val display = effectiveClock.toDisplayFontFamily(customFont)
    val headingDisplay = effectiveHeading.toDisplayFontFamily(customFont)
    val body = bodyFontOption?.toDisplayFontFamily(customFont) ?: fontOption.toBodyFontFamily(clockOnly, customFont)

    val clockSize = when (effectiveClock) {
        AetherFontOption.JERSEY_15 -> 78.sp
        AetherFontOption.GRENZE_GOTISCH -> 68.sp
        AetherFontOption.METAL_MANIA -> 66.sp
        AetherFontOption.CLASH_DISPLAY -> 64.sp
        AetherFontOption.SYNE -> 56.sp
        AetherFontOption.SORA -> 56.sp
        AetherFontOption.JETBRAINS_MONO -> 54.sp
        AetherFontOption.PLAYWRITE_FR_TRAD_GUIDES -> 50.sp
        else -> 64.sp
    }
    val clockLineHeight = when (effectiveClock) {
        AetherFontOption.PLAYWRITE_FR_TRAD_GUIDES -> 70.sp
        AetherFontOption.JERSEY_15 -> 78.sp
        AetherFontOption.GRENZE_GOTISCH -> 74.sp
        else -> 68.sp
    }
    val clockTracking = when (effectiveClock) {
        AetherFontOption.PLUS_JAKARTA_SANS,
        AetherFontOption.SATOSHI,
        AetherFontOption.AETHER_DEFAULT,
        AetherFontOption.OUTFIT,
        AetherFontOption.SPACE_GROTESK -> (-2.0).sp
        AetherFontOption.SYSTEM,
        AetherFontOption.ROBOTO -> (-1.6).sp
        AetherFontOption.JERSEY_15 -> 1.0.sp
        AetherFontOption.JETBRAINS_MONO -> (-1.0).sp
        else -> (-0.5).sp
    }
    val bodyBoost = if (!clockOnly && fontOption == AetherFontOption.JERSEY_15) 2f else 0f

    return AetherExtraTypography(
        displayLargeTall = TextStyle(
            fontFamily = headingDisplay,
            fontWeight = selectedWeight,
            fontSize = 46.sp,
            lineHeight = 52.sp,
            letterSpacing = clockTracking,
            fontFeatureSettings = "tnum",
        ),
        monoSmall = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.2.sp,
            fontFeatureSettings = "tnum",
        ),
        monoMedium = TextStyle(
            fontFamily = JetBrainsMonoFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.sp,
            fontFeatureSettings = "tnum",
        ),
        sectionLabel = TextStyle(
            fontFamily = body,
            fontWeight = if (selectedWeight == FontWeight.Bold) FontWeight.Bold else FontWeight.SemiBold,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 1.4.sp,
        ),
        clockDisplayHero = TextStyle(
            fontFamily = display,
            fontWeight = selectedWeight,
            fontSize = clockSize,
            lineHeight = clockLineHeight,
            letterSpacing = clockTracking,
            fontFeatureSettings = "tnum",
        ),
        editorialDate = TextStyle(
            fontFamily = body,
            fontWeight = selectedWeight,
            fontSize = (12f + bodyBoost).sp,
            lineHeight = 18.sp,
            letterSpacing = if (fontOption == AetherFontOption.PLAYWRITE_FR_TRAD_GUIDES && !clockOnly) 0.4.sp else 1.6.sp,
        ),
    )
}

fun buildAetherTypography(
    fontOption: AetherFontOption,
    clockOnly: Boolean,
    customFont: FontFamily? = null,
    selectedWeight: FontWeight = FontWeight.Medium,
    headingFontOption: AetherFontOption? = null,
    bodyFontOption: AetherFontOption? = null,
): Typography {
    val display = (headingFontOption ?: fontOption).toDisplayFontFamily(customFont)
    val body = bodyFontOption?.toDisplayFontFamily(customFont) ?: fontOption.toBodyFontFamily(clockOnly, customFont)
    val bump = when {
        clockOnly -> 0f
        fontOption == AetherFontOption.JERSEY_15 -> 2.5f
        fontOption == AetherFontOption.GRENZE_GOTISCH -> 1.5f
        else -> 0f
    }
    val playwriteBody = !clockOnly && fontOption == AetherFontOption.PLAYWRITE_FR_TRAD_GUIDES
    val monoShrink = if (!clockOnly && fontOption == AetherFontOption.JETBRAINS_MONO) -1f else 0f

    val headingWeight = when (selectedWeight) {
        FontWeight.Normal -> FontWeight.Medium
        FontWeight.Medium -> FontWeight.SemiBold
        FontWeight.SemiBold -> FontWeight.SemiBold
        else -> FontWeight.Bold
    }
    val bodyWeight = if (clockOnly) FontWeight.Normal else when (selectedWeight) {
        FontWeight.Bold -> FontWeight.Medium
        FontWeight.SemiBold -> FontWeight.Medium
        else -> FontWeight.Normal
    }
    val titleWeight = if (clockOnly) FontWeight.Medium else selectedWeight

    return Typography(
        displayLarge = TextStyle(
            fontFamily = display,
            fontWeight = headingWeight,
            fontSize = (32f + bump + monoShrink).sp,
            lineHeight = (38f + bump + if (playwriteBody) 8f else 0f).sp,
            letterSpacing = (-0.5).sp,
            fontFeatureSettings = "tnum",
        ),
        headlineLarge = TextStyle(
            fontFamily = display,
            fontWeight = headingWeight,
            fontSize = (24f + bump + monoShrink).sp,
            lineHeight = (32f + bump + if (playwriteBody) 6f else 0f).sp,
            letterSpacing = (-0.25).sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = display,
            fontWeight = headingWeight,
            fontSize = (20f + bump + monoShrink).sp,
            lineHeight = (28f + bump + if (playwriteBody) 6f else 0f).sp,
            letterSpacing = (-0.15).sp,
        ),
        titleMedium = TextStyle(
            fontFamily = body,
            fontWeight = titleWeight,
            fontSize = (16f + bump + monoShrink).sp,
            lineHeight = (23f + bump + if (playwriteBody) 6f else 0f).sp,
            letterSpacing = 0.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = body,
            fontWeight = bodyWeight,
            fontSize = (14f + bump + monoShrink).sp,
            lineHeight = (21f + bump + if (playwriteBody) 5f else 0f).sp,
            letterSpacing = 0.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = body,
            fontWeight = titleWeight,
            fontSize = (14f + bump + monoShrink).sp,
            lineHeight = (20f + bump + if (playwriteBody) 4f else 0f).sp,
            letterSpacing = 0.1.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = body,
            fontWeight = titleWeight,
            fontSize = (12f + if (!clockOnly && fontOption == AetherFontOption.JERSEY_15) 1.5f else 0f + monoShrink).sp,
            lineHeight = (16f + if (playwriteBody) 4f else 0f).sp,
            letterSpacing = if (playwriteBody) 0.sp else 0.25.sp,
        ),
    )
}

val AetherTypography = buildAetherTypography(AetherFontOption.PLUS_JAKARTA_SANS, clockOnly = false)
