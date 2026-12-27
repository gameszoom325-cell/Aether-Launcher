package app.aether.core.model

import kotlinx.serialization.Serializable

/**
 * Immutable representation of a launchable app installed on the device.
 */
@Serializable
data class AppEntry(
    val key: String,
    val packageName: String,
    val activityName: String,
    val userSerial: Long,
    val label: String,
    val normalizedLabel: String,
    val customLabel: String? = null,
    val isPinnedHome: Boolean = false,
    val homeRank: Int = -1,
    val isPinnedDrawer: Boolean = false,
    val drawerRank: Int = -1,
    val isHidden: Boolean = false,
    val isWorkProfile: Boolean = false,
    val lastUpdatedMs: Long = 0L,
) {
    val displayLabel: String get() = customLabel?.takeIf { it.isNotBlank() } ?: label
}

/**
 * A minimal home-screen folder grouping multiple apps.
 */
@Serializable
data class FolderInfo(
    val id: Long,
    val title: String,
    val homeRank: Int,
    val itemKeys: List<String> = emptyList(),
)

/**
 * Theme polarity and surface tokens.
 */
enum class ThemePolarity { DARK, LIGHT, SYSTEM }

enum class SurfaceTheme { OBSIDIAN_NEUTRAL, SWISS_PAPER }

enum class AccentPalette(val displayName: String, val hexLabel: String) {
    AURORA_BLUE("Monochrome", "#FFFFFF / #0A0A0A"),
    CYBER_CYAN("Ash", "#D4D4D4 / #3F3F46"),
    ELECTRIC_VIOLET("Graphite", "#A3A3A3 / #525252"),
    SOFT_LAVENDER("Slate", "#737373 / #71717A"),
}

enum class IconMaskShape(val label: String) {
    SQUIRCLE("Squircle"),
    ROUNDED_SQUARE("Rounded"),
    CIRCLE("Circle"),
    SHARP("Sharp"),
}

enum class IconPackMode(val label: String, val subtitle: String) {
    ANDROID_DEFAULT("Default", "Original Android icons"),
    AETHER_MONOCHROME("Monochrome", "High-contrast neutral glyphs"),
    OUTLINE("Outline", "Hairline bordered frames"),
    FILLED("Filled", "Solid plaque, knocked-out glyph"),
    MINIMAL_GEOMETRIC("Geometric", "Architectural monogram tiles"),
    LINE_ART("Line-Art", "Edge-detected stroke contours"),
    SYSTEM_ADAPTIVE("Adaptive", "Full-bleed shaped layers"),
}

enum class GestureTrigger {
    SWIPE_UP,
    SWIPE_DOWN,
    SWIPE_LEFT,
    SWIPE_RIGHT,
    DOUBLE_TAP,
    LONG_PRESS,
    PINCH_IN,
    TWO_FINGER_TAP,
}

enum class AnimationIntensity(val label: String, val scale: Float) {
    OFF("Off", 0f),
    SUBTLE("Subtle", 0.6f),
    SMOOTH("Smooth", 1.0f),
    EXPRESSIVE("Expressive", 1.25f),
}

enum class GestureActionType {
    NONE,
    OPEN_APP_DRAWER,
    EXPAND_NOTIFICATIONS,
    OPEN_QUICK_SETTINGS,
    LOCK_SCREEN,
    OPEN_SEARCH,
    OPEN_WIDGETS,
    OPEN_SETTINGS,
    LAUNCH_APP,
}

@Serializable
data class GestureBinding(
    val trigger: GestureTrigger,
    val actionType: GestureActionType,
    val actionTarget: String? = null,
)

enum class WallpaperScaleMode { CROP, FIT, FILL_WIDTH }

enum class WallpaperScrimTone { AUTO, DARK, LIGHT }

enum class WallpaperTarget { HOME, DRAWER }

enum class WallpaperApplyTarget(val label: String) {
    HOME("Home"),
    DRAWER("Drawer"),
    BOTH("Both"),
}

@Serializable
data class WallpaperLibraryItem(
    val id: String,
    val displayName: String,
    val filePath: String,
    val thumbnailPath: String,
    val formatLabel: String = "JPEG",
    val widthPx: Int = 0,
    val heightPx: Int = 0,
    val sizeBytes: Long = 0L,
    val accentColorArgb: Long? = null,
    val secondaryColorArgb: Long? = null,
    val addedAtMs: Long = 0L,
    val lastAppliedAtMs: Long = 0L,
)

enum class FontCategory(val label: String) {
    ALL("All"),
    MINIMAL("Minimal"),
    MODERN("Modern"),
    ROUNDED("Rounded"),
    ELEGANT("Elegant"),
    FUTURISTIC("Futuristic"),
    GEOMETRIC("Geometric"),
    BOLD("Bold"),
    SANS("Sans Serif"),
    MONO("Mono"),
    SERIF("Serif"),
    CUSTOM("Custom"),
}

enum class AppFontWeight(val label: String, val weightValue: Int) {
    REGULAR("Regular", 400),
    MEDIUM("Medium", 500),
    SEMIBOLD("SemiBold", 600),
    BOLD("Bold", 700),
}

enum class ManagedFontSource {
    DOWNLOADED,
    IMPORTED,
}

@Serializable
data class ManagedFontRecord(
    val id: String,
    val displayName: String,
    val category: String,
    val source: ManagedFontSource,
    val sourceLabel: String,
    val filePath: String,
    val sizeBytes: Long,
    val isVariable: Boolean = false,
    val addedAtMs: Long = 0L,
)

data class DownloadableFontSpec(
    val id: String,
    val displayName: String,
    val styleHint: String,
    val category: FontCategory,
    val source: String,
    val license: String,
    val downloadUrl: String,
    val approxSizeKb: Int,
    val isVariable: Boolean = true,
)

/**
 * Verified SIL OFL 1.1 fonts hosted on Google Fonts' official GitHub repository.
 * Downloaded ONLY when explicitly requested by the user — never auto-fetched.
 */
object FontCatalog {
    val downloadableFonts: List<DownloadableFontSpec> = listOf(
        DownloadableFontSpec(
            id = "dl_dm_sans",
            displayName = "DM Sans",
            styleHint = "Crisp low-contrast minimal sans",
            category = FontCategory.MINIMAL,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/dmsans/DMSans%5Bopsz,wght%5D.ttf",
            approxSizeKb = 190,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_inter",
            displayName = "Inter",
            styleHint = "Industry-standard screen UI sans",
            category = FontCategory.SANS,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/inter/Inter%5Bopsz,wght%5D.ttf",
            approxSizeKb = 820,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_manrope",
            displayName = "Manrope",
            styleHint = "Semi-rounded modern geometric",
            category = FontCategory.MODERN,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/manrope/Manrope%5Bwght%5D.ttf",
            approxSizeKb = 160,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_urbanist",
            displayName = "Urbanist",
            styleHint = "Low-contrast modern geometric",
            category = FontCategory.MODERN,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/urbanist/Urbanist%5Bwght%5D.ttf",
            approxSizeKb = 130,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_nunito",
            displayName = "Nunito",
            styleHint = "Warm balanced rounded terminals",
            category = FontCategory.ROUNDED,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/nunito/Nunito%5Bwght%5D.ttf",
            approxSizeKb = 280,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_quicksand",
            displayName = "Quicksand",
            styleHint = "Friendly rounded display sans",
            category = FontCategory.ROUNDED,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/quicksand/Quicksand%5Bwght%5D.ttf",
            approxSizeKb = 120,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_comfortaa",
            displayName = "Comfortaa",
            styleHint = "Sculpted geometric rounded",
            category = FontCategory.ROUNDED,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/comfortaa/Comfortaa%5Bwght%5D.ttf",
            approxSizeKb = 160,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_playfair",
            displayName = "Playfair Display",
            styleHint = "High-contrast editorial serif",
            category = FontCategory.ELEGANT,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/playfairdisplay/PlayfairDisplay%5Bwght%5D.ttf",
            approxSizeKb = 310,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_cormorant",
            displayName = "Cormorant Garamond",
            styleHint = "Delicate classic display serif",
            category = FontCategory.ELEGANT,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/cormorantgaramond/CormorantGaramond%5Bwght%5D.ttf",
            approxSizeKb = 460,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_orbitron",
            displayName = "Orbitron",
            styleHint = "Geometric sci-fi display",
            category = FontCategory.FUTURISTIC,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/orbitron/Orbitron%5Bwght%5D.ttf",
            approxSizeKb = 80,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_lexend",
            displayName = "Lexend",
            styleHint = "Readability-tuned geometric sans",
            category = FontCategory.GEOMETRIC,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/lexend/Lexend%5Bwght%5D.ttf",
            approxSizeKb = 175,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_archivo_black",
            displayName = "Archivo Black",
            styleHint = "Heavy grotesque headline punch",
            category = FontCategory.BOLD,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/archivoblack/ArchivoBlack-Regular.ttf",
            approxSizeKb = 85,
            isVariable = false,
        ),
        DownloadableFontSpec(
            id = "dl_montserrat",
            displayName = "Montserrat",
            styleHint = "Classic geometric urban sans",
            category = FontCategory.GEOMETRIC,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/montserrat/Montserrat%5Bwght%5D.ttf",
            approxSizeKb = 340,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_poppins",
            displayName = "Poppins",
            styleHint = "Balanced pure geometric sans",
            category = FontCategory.GEOMETRIC,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/poppins/Poppins-Regular.ttf",
            approxSizeKb = 155,
            isVariable = false,
        ),
        DownloadableFontSpec(
            id = "dl_ibm_plex_sans",
            displayName = "IBM Plex Sans",
            styleHint = "Crisp technical neo-grotesque",
            category = FontCategory.FUTURISTIC,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/ibmplexsans/IBMPlexSans%5Bwdth,wght%5D.ttf",
            approxSizeKb = 410,
            isVariable = true,
        ),
        DownloadableFontSpec(
            id = "dl_ibm_plex_mono",
            displayName = "IBM Plex Mono",
            styleHint = "Engineered technical monospace",
            category = FontCategory.FUTURISTIC,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/ibmplexmono/IBMPlexMono-Regular.ttf",
            approxSizeKb = 120,
            isVariable = false,
        ),
        DownloadableFontSpec(
            id = "dl_space_mono",
            displayName = "Space Mono",
            styleHint = "Retro-futuristic fixed-width mono",
            category = FontCategory.FUTURISTIC,
            source = "Google Fonts",
            license = "SIL OFL 1.1",
            downloadUrl = "https://github.com/google/fonts/raw/main/ofl/spacemono/SpaceMono-Regular.ttf",
            approxSizeKb = 90,
            isVariable = false,
        ),
    )
}

enum class AppFontFamily(
    val displayName: String,
    val styleHint: String,
    val source: String,
    val category: FontCategory,
    val license: String = "SIL OFL 1.1",
    val isVariable: Boolean = false,
) {
    AETHER_DEFAULT("Aether Default", "Red Hat Display · Commissioner", "Built-in", FontCategory.MINIMAL, isVariable = false),
    PLUS_JAKARTA_SANS("Plus Jakarta Sans", "Clean modern neo-grotesk", "Google Fonts", FontCategory.MODERN, isVariable = true),
    SATOSHI("Satoshi", "Crisp editorial Swiss sans", "Fontshare", FontCategory.MINIMAL, license = "ITF FFL", isVariable = false),
    SYSTEM("System Sans", "Native device typography", "System", FontCategory.SANS, license = "System", isVariable = false),
    ROBOTO("Roboto", "Android native modern sans", "System", FontCategory.MODERN, license = "Apache 2.0", isVariable = false),
    SPACE_GROTESK("Space Grotesk", "Sharp technical geometric", "Google Fonts", FontCategory.GEOMETRIC, isVariable = true),
    OUTFIT("Outfit", "Balanced rounded geometric", "Google Fonts", FontCategory.ROUNDED, isVariable = true),
    SORA("Sora", "Wide futuristic clarity", "Google Fonts", FontCategory.FUTURISTIC, isVariable = true),
    CLASH_DISPLAY("Clash Display", "Iconic expressive grotesque", "Fontshare", FontCategory.BOLD, license = "ITF FFL", isVariable = false),
    SYNE("Syne", "Sculptural avant-garde display", "Google Fonts", FontCategory.FUTURISTIC, isVariable = true),
    JETBRAINS_MONO("JetBrains Mono", "Precision developer mono", "Google Fonts", FontCategory.MONO, isVariable = true),
    GRENZE_GOTISCH("Grenze Gotisch", "Modern gothic serif", "Google Fonts", FontCategory.SERIF, isVariable = false),
    JERSEY_15("Jersey 15", "Sharp retro pixel display", "Google Fonts", FontCategory.BOLD, isVariable = false),
    METAL_MANIA("Metal Mania", "Bold dramatic display", "Google Fonts", FontCategory.BOLD, isVariable = false),
    PLAYWRITE_FR_TRAD_GUIDES("Playwrite FR Trad", "Guided French cursive", "Google Fonts", FontCategory.ELEGANT, isVariable = false),
    BEBAS_NEUE("Bebas Neue", "Tall condensed editorial display", "Google Fonts", FontCategory.BOLD, isVariable = false),
    CAVEAT("Caveat", "Natural handwritten script", "Google Fonts", FontCategory.ELEGANT, isVariable = true),
    CORINTHIA("Corinthia", "Graceful formal calligraphy", "Google Fonts", FontCategory.ELEGANT, isVariable = false),
    EDU_VIC_WA_NT_HAND("Edu VIC Hand", "Clean legible handwriting", "Google Fonts", FontCategory.ROUNDED, isVariable = true),
    LOBSTER_TWO("Lobster Two", "Warm retro brush script", "Google Fonts", FontCategory.ELEGANT, isVariable = false),
    PLAYWRITE_NZ_GUIDES("Playwrite NZ Guides", "Guided New Zealand cursive", "Google Fonts", FontCategory.ELEGANT, isVariable = false),
    SMOOCH_SANS("Smooch Sans", "Crisp narrow geometric sans", "Google Fonts", FontCategory.MINIMAL, isVariable = true),
    CUSTOM("Custom Font", "Imported or downloaded typeface", "Library", FontCategory.CUSTOM, license = "User / OFL", isVariable = false),
}

enum class FontApplyScope {
    ALL,
    CLOCK_ONLY,
}

object WallpaperPresets {
    const val AURORA_NEBULA = "aurora_nebula"
    const val MIDNIGHT_IRIS = "midnight_iris"
    const val ELECTRIC_HORIZON = "electric_horizon"
    const val OBSIDIAN_RIDGE = "obsidian_ridge"
    const val SOLID = "solid"
    const val GALLERY = "gallery"
    const val DEFAULT = SOLID
}

enum class HomeClockStyle(val label: String) {
    INLINE("Inline"),
    STACKED("Stacked"),
    MINIMAL("Minimal"),
}

enum class HomeLayoutMode(val label: String) {
    LIST("List"),
    GRID("Grid"),
}

enum class DrawerLayoutMode(val label: String) {
    LIST("List"),
    GRID("Grid"),
}

enum class DrawerSortMode(val label: String) {
    ALPHABETICAL("A–Z"),
    RECENTLY_UPDATED("Recent"),
    RECENTLY_USED("Most Used"),
    CUSTOM("Custom"),
    REVERSE_ALPHA("Z–A"),
}

enum class FolderStyle(val label: String) {
    SQUIRCLE("Squircle"),
    PILL("Pill"),
    MINIMAL("Minimal"),
}

enum class FolderIconPreviewMode(val label: String) {
    GRID_2X2("2×2 Grid"),
    STACK("Stack"),
    LETTER("Letter"),
}

enum class HomeDateFormat(val label: String) {
    SHORT_UPPER("SAT · DEC 26"),
    FULL("Saturday, Dec 26"),
    NUMERIC("26/12/2026"),
    HIDDEN("Hidden"),
}

enum class HomeWidgetPosition(val label: String) {
    HIDDEN("Hidden"),
    ABOVE_APPS("Above Apps"),
    BOTTOM("Bottom Bar"),
}

/**
 * Snapshot of user preferences persisted via Jetpack DataStore.
 */
@Serializable
data class LauncherPreferences(
    val themePolarity: ThemePolarity = ThemePolarity.DARK,
    val surfaceTheme: SurfaceTheme = SurfaceTheme.OBSIDIAN_NEUTRAL,
    val accentPalette: AccentPalette = AccentPalette.AURORA_BLUE,
    val iconPackMode: IconPackMode = IconPackMode.AETHER_MONOCHROME,
    val iconMaskShape: IconMaskShape = IconMaskShape.SQUIRCLE,
    val iconLabelScale: Float = 1.0f,
    val iconPackPackage: String? = null,
    val iconOverrides: Map<String, String> = emptyMap(),
    val fontFamily: AppFontFamily = AppFontFamily.PLUS_JAKARTA_SANS,
    val clockFontFamily: AppFontFamily? = null,
    val headingFontFamily: AppFontFamily? = null,
    val uiFontFamily: AppFontFamily? = null,
    val fontApplyScope: FontApplyScope = FontApplyScope.ALL,
    val fontWeight: AppFontWeight = AppFontWeight.REGULAR,
    val activeManagedFontId: String? = null,
    val customFontPath: String? = null,
    val customFontName: String? = null,
    val customFontVersion: Long = 0L,
    // Home Wallpaper
    val wallpaperId: String = WallpaperPresets.DEFAULT,
    val activeWallpaperLibraryId: String? = null,
    val customWallpaperPath: String? = null,
    val customWallpaperVersion: Long = 0L,
    val wallpaperScaleMode: WallpaperScaleMode = WallpaperScaleMode.CROP,
    val wallpaperZoom: Float = 1.0f,
    val wallpaperOffsetX: Float = 0f,
    val wallpaperOffsetY: Float = 0f,
    val scrimAlpha: Float = 0.0f,
    val scrimTone: WallpaperScrimTone = WallpaperScrimTone.AUTO,
    val wallpaperBlurDp: Float = 0f,
    val wallpaperOpacity: Float = 1.0f,
    // App Drawer Wallpaper (independent!)
    val drawerSameAsHome: Boolean = true,
    val drawerWallpaperId: String = WallpaperPresets.SOLID,
    val drawerActiveWallpaperLibraryId: String? = null,
    val drawerCustomWallpaperPath: String? = null,
    val drawerCustomWallpaperVersion: Long = 0L,
    val drawerWallpaperScaleMode: WallpaperScaleMode = WallpaperScaleMode.CROP,
    val drawerWallpaperZoom: Float = 1.0f,
    val drawerWallpaperOffsetX: Float = 0f,
    val drawerWallpaperOffsetY: Float = 0f,
    val drawerScrimAlpha: Float = 0.35f,
    val drawerScrimTone: WallpaperScrimTone = WallpaperScrimTone.AUTO,
    val drawerWallpaperBlurDp: Float = 0f,
    val drawerWallpaperOpacity: Float = 1.0f,
    // Wallpaper Library & Auto Color Theming (Phase 5)
    val recentWallpaperIds: List<String> = emptyList(),
    val useWallpaperAccent: Boolean = false,
    val extractedAccentArgb: Long? = null,
    val extractedSecondaryArgb: Long? = null,
    // Independent Visual Effects (off by default for calm Swiss OLED clarity)
    val gradientVignetteEnabled: Boolean = false,
    val textShadowEnabled: Boolean = false,
    val starParticlesEnabled: Boolean = false,
    val twinkleEnabled: Boolean = false,
    val glowEffectsEnabled: Boolean = false,
    val clockAnimationsEnabled: Boolean = true,
    val listAnimationsEnabled: Boolean = true,
    val ambientBackgroundEffectsEnabled: Boolean = false,
    // Home & Drawer Customization (Phase 3, Phase 7 & Phase 11)
    val homeClockStyle: HomeClockStyle = HomeClockStyle.INLINE,
    val homeClockScale: Float = 1.0f,
    val homeDateFormat: HomeDateFormat = HomeDateFormat.SHORT_UPPER,
    val homeWidgetPosition: HomeWidgetPosition = HomeWidgetPosition.HIDDEN,
    val homeLayoutMode: HomeLayoutMode = HomeLayoutMode.LIST,
    val homeGridColumns: Int = 4,
    val homeIconSizeDp: Int = 40,
    val homeRowSpacingDp: Int = 2,
    val homeShowLabels: Boolean = true,
    val drawerLayoutMode: DrawerLayoutMode = DrawerLayoutMode.LIST,
    val drawerGridColumns: Int = 4,
    val drawerIconSizeDp: Int = 40,
    val drawerSortMode: DrawerSortMode = DrawerSortMode.ALPHABETICAL,
    val drawerShowLabels: Boolean = true,
    val drawerLabelScale: Float = 1.0f,
    val drawerSectionSpacingDp: Int = 16,
    val drawerShowRecentSection: Boolean = true,
    val drawerShowFavoritesSection: Boolean = true,
    val drawerShowCategories: Boolean = false,
    val drawerCustomOrder: List<String> = emptyList(),
    val folderStyle: FolderStyle = FolderStyle.SQUIRCLE,
    val folderIconPreviewMode: FolderIconPreviewMode = FolderIconPreviewMode.GRID_2X2,
    val recentSearchQueries: List<String> = emptyList(),
    // Behavior
    val oneHandedMode: Boolean = true,
    val showIconsOnHome: Boolean = true,
    val reduceAnimations: Boolean = false,
    val searchHistoryBoost: Boolean = true,
    val notificationDotsEnabled: Boolean = true,
    val inlinePreviewsEnabled: Boolean = true,
    val hapticGesturesEnabled: Boolean = true,
    val gesturesEnabled: Boolean = true,
    val animationIntensity: AnimationIntensity = AnimationIntensity.SMOOTH,
    val onboardingCompleted: Boolean = false,
)

/**
 * Optional weather snapshot contract — weather remains disabled/offline
 * with zero background network calls.
 */
data class WeatherSnapshot(
    val locationLabel: String,
    val temperatureCelsius: Int,
    val conditionLabel: String,
    val highCelsius: Int,
    val lowCelsius: Int,
)
