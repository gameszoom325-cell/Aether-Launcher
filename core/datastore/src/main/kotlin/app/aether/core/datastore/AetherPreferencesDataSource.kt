package app.aether.core.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import app.aether.core.model.AccentPalette
import app.aether.core.model.AnimationIntensity
import app.aether.core.model.AppFontFamily
import app.aether.core.model.AppFontWeight
import app.aether.core.model.DrawerLayoutMode
import app.aether.core.model.DrawerSortMode
import app.aether.core.model.FolderIconPreviewMode
import app.aether.core.model.FolderStyle
import app.aether.core.model.FontApplyScope
import app.aether.core.model.HomeClockStyle
import app.aether.core.model.HomeDateFormat
import app.aether.core.model.HomeLayoutMode
import app.aether.core.model.HomeWidgetPosition
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperPresets
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
import app.aether.core.model.WallpaperTarget
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.aetherDataStore: DataStore<Preferences> by preferencesDataStore(name = "aether_prefs")

@Singleton
class AetherPreferencesDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private object Keys {
        val THEME_POLARITY = stringPreferencesKey("theme_polarity")
        val SURFACE_THEME = stringPreferencesKey("surface_theme")
        val ACCENT_PALETTE = stringPreferencesKey("accent_palette")
        val ICON_PACK_MODE = stringPreferencesKey("icon_pack_mode")
        val ICON_MASK_SHAPE = stringPreferencesKey("icon_mask_shape")
        val ICON_LABEL_SCALE = floatPreferencesKey("icon_label_scale")
        val ICON_PACK_PACKAGE = stringPreferencesKey("icon_pack_package")
        val ICON_OVERRIDES_JSON = stringPreferencesKey("icon_overrides_json")
        val FONT_FAMILY = stringPreferencesKey("font_family")
        val CLOCK_FONT_FAMILY = stringPreferencesKey("clock_font_family")
        val HEADING_FONT_FAMILY = stringPreferencesKey("heading_font_family")
        val UI_FONT_FAMILY = stringPreferencesKey("ui_font_family")
        val FONT_APPLY_SCOPE = stringPreferencesKey("font_apply_scope")
        val FONT_WEIGHT = stringPreferencesKey("font_weight")
        val ACTIVE_MANAGED_FONT_ID = stringPreferencesKey("active_managed_font_id")
        val CUSTOM_FONT_PATH = stringPreferencesKey("custom_font_path")
        val CUSTOM_FONT_NAME = stringPreferencesKey("custom_font_name")
        val CUSTOM_FONT_VERSION = longPreferencesKey("custom_font_version")
        // Home wallpaper
        val WALLPAPER_ID = stringPreferencesKey("wallpaper_id")
        val ACTIVE_WALLPAPER_LIBRARY_ID = stringPreferencesKey("active_wallpaper_library_id")
        val CUSTOM_WALLPAPER_PATH = stringPreferencesKey("custom_wallpaper_path")
        val CUSTOM_WALLPAPER_VERSION = longPreferencesKey("custom_wallpaper_version")
        val WALLPAPER_SCALE_MODE = stringPreferencesKey("wallpaper_scale_mode")
        val WALLPAPER_ZOOM = floatPreferencesKey("wallpaper_zoom")
        val WALLPAPER_OFFSET_X = floatPreferencesKey("wallpaper_offset_x")
        val WALLPAPER_OFFSET_Y = floatPreferencesKey("wallpaper_offset_y")
        val SCRIM_ALPHA = floatPreferencesKey("scrim_alpha")
        val SCRIM_TONE = stringPreferencesKey("scrim_tone")
        val WALLPAPER_BLUR_DP = floatPreferencesKey("wallpaper_blur_dp")
        val WALLPAPER_OPACITY = floatPreferencesKey("wallpaper_opacity")
        // Drawer wallpaper
        val DRAWER_SAME_AS_HOME = booleanPreferencesKey("drawer_same_as_home")
        val DRAWER_WALLPAPER_ID = stringPreferencesKey("drawer_wallpaper_id")
        val DRAWER_ACTIVE_WALLPAPER_LIBRARY_ID = stringPreferencesKey("drawer_active_wallpaper_library_id")
        val DRAWER_CUSTOM_WALLPAPER_PATH = stringPreferencesKey("drawer_custom_wallpaper_path")
        val DRAWER_CUSTOM_WALLPAPER_VERSION = longPreferencesKey("drawer_custom_wallpaper_version")
        val DRAWER_WALLPAPER_SCALE_MODE = stringPreferencesKey("drawer_wallpaper_scale_mode")
        val DRAWER_WALLPAPER_ZOOM = floatPreferencesKey("drawer_wallpaper_zoom")
        val DRAWER_WALLPAPER_OFFSET_X = floatPreferencesKey("drawer_wallpaper_offset_x")
        val DRAWER_WALLPAPER_OFFSET_Y = floatPreferencesKey("drawer_wallpaper_offset_y")
        val DRAWER_SCRIM_ALPHA = floatPreferencesKey("drawer_scrim_alpha")
        val DRAWER_SCRIM_TONE = stringPreferencesKey("drawer_scrim_tone")
        val DRAWER_WALLPAPER_BLUR_DP = floatPreferencesKey("drawer_wallpaper_blur_dp")
        val DRAWER_WALLPAPER_OPACITY = floatPreferencesKey("drawer_wallpaper_opacity")
        // Wallpaper Library & Auto Color Theming (Phase 5)
        val RECENT_WALLPAPER_IDS = stringPreferencesKey("recent_wallpaper_ids")
        val USE_WALLPAPER_ACCENT = booleanPreferencesKey("use_wallpaper_accent")
        val EXTRACTED_ACCENT_ARGB = longPreferencesKey("extracted_accent_argb")
        val EXTRACTED_SECONDARY_ARGB = longPreferencesKey("extracted_secondary_argb")
        // Visual effects
        val GRADIENT_VIGNETTE = booleanPreferencesKey("gradient_vignette")
        val TEXT_SHADOW = booleanPreferencesKey("text_shadow")
        val STAR_PARTICLES = booleanPreferencesKey("star_particles")
        val TWINKLE_EFFECT = booleanPreferencesKey("twinkle_effect")
        val GLOW_EFFECTS = booleanPreferencesKey("glow_effects")
        val CLOCK_ANIMATIONS = booleanPreferencesKey("clock_animations")
        val LIST_ANIMATIONS = booleanPreferencesKey("list_animations")
        val AMBIENT_BG_EFFECTS = booleanPreferencesKey("ambient_bg_effects")
        // Home & Drawer customization (Phase 3 & Phase 7)
        val HOME_CLOCK_STYLE = stringPreferencesKey("home_clock_style")
        val HOME_CLOCK_SCALE = floatPreferencesKey("home_clock_scale")
        val HOME_DATE_FORMAT = stringPreferencesKey("home_date_format")
        val HOME_WIDGET_POSITION = stringPreferencesKey("home_widget_position")
        val HOME_LAYOUT_MODE = stringPreferencesKey("home_layout_mode")
        val HOME_GRID_COLUMNS = intPreferencesKey("home_grid_columns")
        val HOME_ICON_SIZE_DP = intPreferencesKey("home_icon_size_dp")
        val HOME_ROW_SPACING_DP = intPreferencesKey("home_row_spacing_dp")
        val HOME_SHOW_LABELS = booleanPreferencesKey("home_show_labels")
        val DRAWER_LAYOUT_MODE = stringPreferencesKey("drawer_layout_mode")
        val DRAWER_GRID_COLUMNS = intPreferencesKey("drawer_grid_columns")
        val DRAWER_ICON_SIZE_DP = intPreferencesKey("drawer_icon_size_dp")
        val DRAWER_SORT_MODE = stringPreferencesKey("drawer_sort_mode")
        val DRAWER_SHOW_LABELS = booleanPreferencesKey("drawer_show_labels")
        val DRAWER_LABEL_SCALE = floatPreferencesKey("drawer_label_scale")
        val DRAWER_SECTION_SPACING_DP = intPreferencesKey("drawer_section_spacing_dp")
        val DRAWER_SHOW_RECENT = booleanPreferencesKey("drawer_show_recent")
        val DRAWER_SHOW_FAVORITES = booleanPreferencesKey("drawer_show_favorites")
        val DRAWER_SHOW_CATEGORIES = booleanPreferencesKey("drawer_show_categories")
        val DRAWER_CUSTOM_ORDER = stringPreferencesKey("drawer_custom_order")
        val FOLDER_STYLE = stringPreferencesKey("folder_style")
        val FOLDER_ICON_PREVIEW_MODE = stringPreferencesKey("folder_icon_preview_mode")
        val RECENT_SEARCH_QUERIES = stringPreferencesKey("recent_search_queries")
        // Behavior
        val ONE_HANDED_MODE = booleanPreferencesKey("one_handed_mode")
        val SHOW_ICONS_ON_HOME = booleanPreferencesKey("show_icons_on_home")
        val REDUCE_ANIMATIONS = booleanPreferencesKey("reduce_animations")
        val SEARCH_HISTORY_BOOST = booleanPreferencesKey("search_history_boost")
        val NOTIFICATION_DOTS = booleanPreferencesKey("notification_dots")
        val INLINE_PREVIEWS = booleanPreferencesKey("inline_previews")
        val HAPTIC_GESTURES = booleanPreferencesKey("haptic_gestures")
        val GESTURES_ENABLED = booleanPreferencesKey("gestures_enabled")
        val ANIMATION_INTENSITY = stringPreferencesKey("animation_intensity")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    @Volatile
    private var lastIconOverridesPair: Pair<String, Map<String, String>>? = null

    @Volatile
    private var lastRecentWallpapersPair: Pair<String, List<String>>? = null

    @Volatile
    private var lastDrawerCustomOrderPair: Pair<String, List<String>>? = null

    @Volatile
    private var lastRecentSearchPair: Pair<String, List<String>>? = null

    private fun parseIconOverridesCached(raw: String?): Map<String, String> {
        if (raw.isNullOrBlank()) return emptyMap()
        lastIconOverridesPair?.let { (cachedRaw, cachedMap) ->
            if (cachedRaw == raw) return cachedMap
        }
        val parsed = runCatching { Json.decodeFromString<Map<String, String>>(raw) }.getOrNull().orEmpty()
        lastIconOverridesPair = raw to parsed
        return parsed
    }

    private fun splitDelimitedCached(
        raw: String?,
        cache: Pair<String, List<String>>?,
        limit: Int? = null,
        distinct: Boolean = false,
        store: (Pair<String, List<String>>) -> Unit,
    ): List<String> {
        if (raw.isNullOrEmpty()) return emptyList()
        cache?.let { (cachedRaw, cachedList) ->
            if (cachedRaw == raw) return cachedList
        }
        val base = raw.split("\u001F").map { it.trim() }.filter { it.isNotEmpty() }
        val result = when {
            distinct -> base.distinct()
            limit != null -> base.take(limit)
            else -> base
        }
        store(raw to result)
        return result
    }

    val preferences: Flow<LauncherPreferences> = context.aetherDataStore.data.map { prefs ->
        LauncherPreferences(
            themePolarity = prefs[Keys.THEME_POLARITY].toEnumOrDefault(ThemePolarity.DARK),
            surfaceTheme = prefs[Keys.SURFACE_THEME].toEnumOrDefault(SurfaceTheme.OBSIDIAN_NEUTRAL),
            accentPalette = prefs[Keys.ACCENT_PALETTE].toEnumOrDefault(AccentPalette.AURORA_BLUE),
            iconPackMode = prefs[Keys.ICON_PACK_MODE].toEnumOrDefault(IconPackMode.AETHER_MONOCHROME),
            iconMaskShape = prefs[Keys.ICON_MASK_SHAPE].toEnumOrDefault(IconMaskShape.SQUIRCLE),
            iconLabelScale = (prefs[Keys.ICON_LABEL_SCALE] ?: 1.0f).coerceIn(0.85f, 1.25f),
            iconPackPackage = prefs[Keys.ICON_PACK_PACKAGE]?.takeIf { it.isNotBlank() },
            iconOverrides = parseIconOverridesCached(prefs[Keys.ICON_OVERRIDES_JSON]),
            fontFamily = prefs[Keys.FONT_FAMILY].toEnumOrDefault(AppFontFamily.PLUS_JAKARTA_SANS),
            clockFontFamily = prefs[Keys.CLOCK_FONT_FAMILY]?.let { raw ->
                runCatching { AppFontFamily.valueOf(raw) }.getOrNull()
            },
            headingFontFamily = prefs[Keys.HEADING_FONT_FAMILY]?.let { raw ->
                runCatching { AppFontFamily.valueOf(raw) }.getOrNull()
            },
            uiFontFamily = prefs[Keys.UI_FONT_FAMILY]?.let { raw ->
                runCatching { AppFontFamily.valueOf(raw) }.getOrNull()
            },
            fontApplyScope = prefs[Keys.FONT_APPLY_SCOPE].toEnumOrDefault(FontApplyScope.ALL),
            fontWeight = prefs[Keys.FONT_WEIGHT].toEnumOrDefault(AppFontWeight.REGULAR),
            activeManagedFontId = prefs[Keys.ACTIVE_MANAGED_FONT_ID]?.takeIf { it.isNotBlank() },
            customFontPath = prefs[Keys.CUSTOM_FONT_PATH]?.takeIf { it.isNotBlank() },
            customFontName = prefs[Keys.CUSTOM_FONT_NAME]?.takeIf { it.isNotBlank() },
            customFontVersion = prefs[Keys.CUSTOM_FONT_VERSION] ?: 0L,
            wallpaperId = prefs[Keys.WALLPAPER_ID] ?: WallpaperPresets.DEFAULT,
            activeWallpaperLibraryId = prefs[Keys.ACTIVE_WALLPAPER_LIBRARY_ID]?.takeIf { it.isNotBlank() },
            customWallpaperPath = prefs[Keys.CUSTOM_WALLPAPER_PATH]?.takeIf { it.isNotBlank() },
            customWallpaperVersion = prefs[Keys.CUSTOM_WALLPAPER_VERSION] ?: 0L,
            wallpaperScaleMode = prefs[Keys.WALLPAPER_SCALE_MODE].toEnumOrDefault(WallpaperScaleMode.CROP),
            wallpaperZoom = (prefs[Keys.WALLPAPER_ZOOM] ?: 1.0f).coerceIn(1.0f, 3.0f),
            wallpaperOffsetX = (prefs[Keys.WALLPAPER_OFFSET_X] ?: 0f).coerceIn(-1f, 1f),
            wallpaperOffsetY = (prefs[Keys.WALLPAPER_OFFSET_Y] ?: 0f).coerceIn(-1f, 1f),
            scrimAlpha = (prefs[Keys.SCRIM_ALPHA] ?: 0.0f).coerceIn(0f, 1f),
            scrimTone = prefs[Keys.SCRIM_TONE].toEnumOrDefault(WallpaperScrimTone.AUTO),
            wallpaperBlurDp = (prefs[Keys.WALLPAPER_BLUR_DP] ?: 0f).coerceIn(0f, 24f),
            wallpaperOpacity = (prefs[Keys.WALLPAPER_OPACITY] ?: 1.0f).coerceIn(0.25f, 1.0f),
            drawerSameAsHome = prefs[Keys.DRAWER_SAME_AS_HOME] ?: true,
            drawerWallpaperId = prefs[Keys.DRAWER_WALLPAPER_ID] ?: WallpaperPresets.SOLID,
            drawerActiveWallpaperLibraryId = prefs[Keys.DRAWER_ACTIVE_WALLPAPER_LIBRARY_ID]?.takeIf { it.isNotBlank() },
            drawerCustomWallpaperPath = prefs[Keys.DRAWER_CUSTOM_WALLPAPER_PATH]?.takeIf { it.isNotBlank() },
            drawerCustomWallpaperVersion = prefs[Keys.DRAWER_CUSTOM_WALLPAPER_VERSION] ?: 0L,
            drawerWallpaperScaleMode = prefs[Keys.DRAWER_WALLPAPER_SCALE_MODE].toEnumOrDefault(WallpaperScaleMode.CROP),
            drawerWallpaperZoom = (prefs[Keys.DRAWER_WALLPAPER_ZOOM] ?: 1.0f).coerceIn(1.0f, 3.0f),
            drawerWallpaperOffsetX = (prefs[Keys.DRAWER_WALLPAPER_OFFSET_X] ?: 0f).coerceIn(-1f, 1f),
            drawerWallpaperOffsetY = (prefs[Keys.DRAWER_WALLPAPER_OFFSET_Y] ?: 0f).coerceIn(-1f, 1f),
            drawerScrimAlpha = (prefs[Keys.DRAWER_SCRIM_ALPHA] ?: 0.35f).coerceIn(0f, 1f),
            drawerScrimTone = prefs[Keys.DRAWER_SCRIM_TONE].toEnumOrDefault(WallpaperScrimTone.AUTO),
            drawerWallpaperBlurDp = (prefs[Keys.DRAWER_WALLPAPER_BLUR_DP] ?: 0f).coerceIn(0f, 24f),
            drawerWallpaperOpacity = (prefs[Keys.DRAWER_WALLPAPER_OPACITY] ?: 1.0f).coerceIn(0.25f, 1.0f),
            recentWallpaperIds = splitDelimitedCached(
                raw = prefs[Keys.RECENT_WALLPAPER_IDS],
                cache = lastRecentWallpapersPair,
                limit = 8,
            ) { lastRecentWallpapersPair = it },
            useWallpaperAccent = prefs[Keys.USE_WALLPAPER_ACCENT] ?: false,
            extractedAccentArgb = prefs[Keys.EXTRACTED_ACCENT_ARGB],
            extractedSecondaryArgb = prefs[Keys.EXTRACTED_SECONDARY_ARGB],
            gradientVignetteEnabled = prefs[Keys.GRADIENT_VIGNETTE] ?: false,
            textShadowEnabled = prefs[Keys.TEXT_SHADOW] ?: false,
            starParticlesEnabled = prefs[Keys.STAR_PARTICLES] ?: false,
            twinkleEnabled = prefs[Keys.TWINKLE_EFFECT] ?: false,
            glowEffectsEnabled = prefs[Keys.GLOW_EFFECTS] ?: false,
            clockAnimationsEnabled = prefs[Keys.CLOCK_ANIMATIONS] ?: true,
            listAnimationsEnabled = prefs[Keys.LIST_ANIMATIONS] ?: true,
            ambientBackgroundEffectsEnabled = prefs[Keys.AMBIENT_BG_EFFECTS] ?: false,
            homeClockStyle = prefs[Keys.HOME_CLOCK_STYLE].toEnumOrDefault(HomeClockStyle.INLINE),
            homeClockScale = (prefs[Keys.HOME_CLOCK_SCALE] ?: 1.0f).coerceIn(0.75f, 1.40f),
            homeDateFormat = prefs[Keys.HOME_DATE_FORMAT].toEnumOrDefault(HomeDateFormat.SHORT_UPPER),
            homeWidgetPosition = prefs[Keys.HOME_WIDGET_POSITION].toEnumOrDefault(HomeWidgetPosition.HIDDEN),
            homeLayoutMode = prefs[Keys.HOME_LAYOUT_MODE].toEnumOrDefault(HomeLayoutMode.LIST),
            homeGridColumns = (prefs[Keys.HOME_GRID_COLUMNS] ?: 4).coerceIn(3, 5),
            homeIconSizeDp = (prefs[Keys.HOME_ICON_SIZE_DP] ?: 40).coerceIn(32, 56),
            homeRowSpacingDp = (prefs[Keys.HOME_ROW_SPACING_DP] ?: 2).coerceIn(0, 12),
            homeShowLabels = prefs[Keys.HOME_SHOW_LABELS] ?: true,
            drawerLayoutMode = prefs[Keys.DRAWER_LAYOUT_MODE].toEnumOrDefault(DrawerLayoutMode.LIST),
            drawerGridColumns = (prefs[Keys.DRAWER_GRID_COLUMNS] ?: 4).coerceIn(3, 5),
            drawerIconSizeDp = (prefs[Keys.DRAWER_ICON_SIZE_DP] ?: 40).coerceIn(32, 56),
            drawerSortMode = prefs[Keys.DRAWER_SORT_MODE].toEnumOrDefault(DrawerSortMode.ALPHABETICAL),
            drawerShowLabels = prefs[Keys.DRAWER_SHOW_LABELS] ?: true,
            drawerLabelScale = (prefs[Keys.DRAWER_LABEL_SCALE] ?: 1.0f).coerceIn(0.80f, 1.35f),
            drawerSectionSpacingDp = (prefs[Keys.DRAWER_SECTION_SPACING_DP] ?: 16).coerceIn(4, 28),
            drawerShowRecentSection = prefs[Keys.DRAWER_SHOW_RECENT] ?: true,
            drawerShowFavoritesSection = prefs[Keys.DRAWER_SHOW_FAVORITES] ?: true,
            drawerShowCategories = prefs[Keys.DRAWER_SHOW_CATEGORIES] ?: false,
            drawerCustomOrder = splitDelimitedCached(
                raw = prefs[Keys.DRAWER_CUSTOM_ORDER],
                cache = lastDrawerCustomOrderPair,
                distinct = true,
            ) { lastDrawerCustomOrderPair = it },
            folderStyle = prefs[Keys.FOLDER_STYLE].toEnumOrDefault(FolderStyle.SQUIRCLE),
            folderIconPreviewMode = prefs[Keys.FOLDER_ICON_PREVIEW_MODE].toEnumOrDefault(FolderIconPreviewMode.GRID_2X2),
            recentSearchQueries = splitDelimitedCached(
                raw = prefs[Keys.RECENT_SEARCH_QUERIES],
                cache = lastRecentSearchPair,
                limit = 8,
            ) { lastRecentSearchPair = it },
            oneHandedMode = prefs[Keys.ONE_HANDED_MODE] ?: true,
            showIconsOnHome = prefs[Keys.SHOW_ICONS_ON_HOME] ?: true,
            reduceAnimations = prefs[Keys.REDUCE_ANIMATIONS] ?: false,
            searchHistoryBoost = prefs[Keys.SEARCH_HISTORY_BOOST] ?: true,
            notificationDotsEnabled = prefs[Keys.NOTIFICATION_DOTS] ?: true,
            inlinePreviewsEnabled = prefs[Keys.INLINE_PREVIEWS] ?: true,
            hapticGesturesEnabled = prefs[Keys.HAPTIC_GESTURES] ?: true,
            gesturesEnabled = prefs[Keys.GESTURES_ENABLED] ?: true,
            animationIntensity = prefs[Keys.ANIMATION_INTENSITY].toEnumOrDefault(AnimationIntensity.SMOOTH),
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
        )
    }.distinctUntilChanged()

    suspend fun getSnapshot(): LauncherPreferences = preferences.first()

    suspend fun setThemePolarity(polarity: ThemePolarity) {
        context.aetherDataStore.edit { it[Keys.THEME_POLARITY] = polarity.name }
    }

    suspend fun setSurfaceTheme(theme: SurfaceTheme) {
        context.aetherDataStore.edit { it[Keys.SURFACE_THEME] = theme.name }
    }

    suspend fun setAccentPalette(palette: AccentPalette) {
        context.aetherDataStore.edit {
            it[Keys.ACCENT_PALETTE] = palette.name
            it[Keys.USE_WALLPAPER_ACCENT] = false
        }
    }

    suspend fun setIconPackMode(mode: IconPackMode) {
        context.aetherDataStore.edit { it[Keys.ICON_PACK_MODE] = mode.name }
    }

    suspend fun setIconMaskShape(shape: IconMaskShape) {
        context.aetherDataStore.edit { it[Keys.ICON_MASK_SHAPE] = shape.name }
    }

    suspend fun setIconLabelScale(scale: Float) {
        context.aetherDataStore.edit { it[Keys.ICON_LABEL_SCALE] = scale.coerceIn(0.85f, 1.25f) }
    }

    suspend fun setIconPackPackage(packageName: String?) {
        context.aetherDataStore.edit { dst ->
            if (packageName.isNullOrBlank()) dst.remove(Keys.ICON_PACK_PACKAGE)
            else dst[Keys.ICON_PACK_PACKAGE] = packageName
        }
    }

    suspend fun setIconOverride(appKey: String, drawableKey: String?) {
        context.aetherDataStore.edit { dst ->
            val current = dst[Keys.ICON_OVERRIDES_JSON]?.let { raw ->
                runCatching { Json.decodeFromString<Map<String, String>>(raw) }.getOrNull()
            }.orEmpty().toMutableMap()
            if (drawableKey.isNullOrBlank()) current.remove(appKey)
            else current[appKey] = drawableKey
            if (current.isEmpty()) dst.remove(Keys.ICON_OVERRIDES_JSON)
            else dst[Keys.ICON_OVERRIDES_JSON] = Json.encodeToString(current)
        }
    }

    suspend fun clearAllIconOverrides() {
        context.aetherDataStore.edit { it.remove(Keys.ICON_OVERRIDES_JSON) }
    }

    suspend fun setFontFamily(fontFamily: AppFontFamily) {
        context.aetherDataStore.edit { dst ->
            dst[Keys.FONT_FAMILY] = fontFamily.name
            if (fontFamily != AppFontFamily.CUSTOM) {
                dst.remove(Keys.ACTIVE_MANAGED_FONT_ID)
            }
        }
    }

    suspend fun setClockFontFamily(fontFamily: AppFontFamily?) {
        context.aetherDataStore.edit { dst ->
            if (fontFamily == null) dst.remove(Keys.CLOCK_FONT_FAMILY)
            else dst[Keys.CLOCK_FONT_FAMILY] = fontFamily.name
        }
    }

    suspend fun setHeadingFontFamily(fontFamily: AppFontFamily?) {
        context.aetherDataStore.edit { dst ->
            if (fontFamily == null) dst.remove(Keys.HEADING_FONT_FAMILY)
            else dst[Keys.HEADING_FONT_FAMILY] = fontFamily.name
        }
    }

    suspend fun setUiFontFamily(fontFamily: AppFontFamily?) {
        context.aetherDataStore.edit { dst ->
            if (fontFamily == null) dst.remove(Keys.UI_FONT_FAMILY)
            else dst[Keys.UI_FONT_FAMILY] = fontFamily.name
        }
    }

    suspend fun resetAppearanceToDefaults() {
        context.aetherDataStore.edit { dst ->
            dst[Keys.ICON_PACK_MODE] = IconPackMode.AETHER_MONOCHROME.name
            dst[Keys.ICON_MASK_SHAPE] = IconMaskShape.SQUIRCLE.name
            dst[Keys.ICON_LABEL_SCALE] = 1.0f
            dst.remove(Keys.ICON_PACK_PACKAGE)
            dst.remove(Keys.ICON_OVERRIDES_JSON)
            dst[Keys.FONT_FAMILY] = AppFontFamily.PLUS_JAKARTA_SANS.name
            dst.remove(Keys.CLOCK_FONT_FAMILY)
            dst.remove(Keys.HEADING_FONT_FAMILY)
            dst.remove(Keys.UI_FONT_FAMILY)
            dst[Keys.FONT_APPLY_SCOPE] = FontApplyScope.ALL.name
            dst[Keys.FONT_WEIGHT] = AppFontWeight.REGULAR.name
            dst[Keys.HOME_CLOCK_STYLE] = HomeClockStyle.INLINE.name
            dst[Keys.HOME_CLOCK_SCALE] = 1.0f
            dst[Keys.HOME_DATE_FORMAT] = HomeDateFormat.SHORT_UPPER.name
            dst[Keys.HOME_ICON_SIZE_DP] = 40
            dst[Keys.HOME_ROW_SPACING_DP] = 2
            dst[Keys.DRAWER_ICON_SIZE_DP] = 40
            dst[Keys.DRAWER_LABEL_SCALE] = 1.0f
            dst[Keys.DRAWER_SECTION_SPACING_DP] = 16
            dst[Keys.SHOW_ICONS_ON_HOME] = true
            dst[Keys.HOME_SHOW_LABELS] = true
            dst[Keys.DRAWER_SHOW_LABELS] = true
        }
    }

    suspend fun setFontApplyScope(scope: FontApplyScope) {
        context.aetherDataStore.edit { it[Keys.FONT_APPLY_SCOPE] = scope.name }
    }

    suspend fun setFontWeight(weight: AppFontWeight) {
        context.aetherDataStore.edit { it[Keys.FONT_WEIGHT] = weight.name }
    }

    suspend fun setCustomFont(
        path: String?,
        name: String?,
        version: Long,
        managedId: String? = null,
    ) {
        context.aetherDataStore.edit { dst ->
            if (path.isNullOrBlank()) {
                dst.remove(Keys.CUSTOM_FONT_PATH)
                dst.remove(Keys.CUSTOM_FONT_NAME)
                dst.remove(Keys.ACTIVE_MANAGED_FONT_ID)
                dst[Keys.CUSTOM_FONT_VERSION] = 0L
                if (dst[Keys.FONT_FAMILY] == AppFontFamily.CUSTOM.name) {
                    dst[Keys.FONT_FAMILY] = AppFontFamily.PLUS_JAKARTA_SANS.name
                }
            } else {
                dst[Keys.CUSTOM_FONT_PATH] = path
                dst[Keys.CUSTOM_FONT_NAME] = name ?: "Custom Font"
                dst[Keys.CUSTOM_FONT_VERSION] = version
                if (managedId != null) dst[Keys.ACTIVE_MANAGED_FONT_ID] = managedId
                else dst.remove(Keys.ACTIVE_MANAGED_FONT_ID)
                dst[Keys.FONT_FAMILY] = AppFontFamily.CUSTOM.name
            }
        }
    }

    suspend fun setDrawerSameAsHome(same: Boolean) {
        context.aetherDataStore.edit { it[Keys.DRAWER_SAME_AS_HOME] = same }
    }

    suspend fun applyWallpaperConfig(
        target: WallpaperTarget,
        wallpaperId: String,
        customWallpaperPath: String?,
        customWallpaperVersion: Long,
        scaleMode: WallpaperScaleMode,
        zoom: Float,
        offsetX: Float,
        offsetY: Float,
        scrimAlpha: Float,
        scrimTone: WallpaperScrimTone,
        gradientVignetteEnabled: Boolean,
        textShadowEnabled: Boolean,
        blurDp: Float = 0f,
        opacity: Float = 1.0f,
        libraryId: String? = null,
        applyBoth: Boolean = false,
        extractedAccentArgb: Long? = null,
        extractedSecondaryArgb: Long? = null,
    ) {
        context.aetherDataStore.edit { dst ->
            val updateHome = applyBoth || target == WallpaperTarget.HOME
            val updateDrawer = applyBoth || target == WallpaperTarget.DRAWER

            if (updateHome) {
                dst[Keys.WALLPAPER_ID] = wallpaperId
                if (libraryId.isNullOrBlank()) dst.remove(Keys.ACTIVE_WALLPAPER_LIBRARY_ID)
                else dst[Keys.ACTIVE_WALLPAPER_LIBRARY_ID] = libraryId
                if (customWallpaperPath.isNullOrBlank()) {
                    dst.remove(Keys.CUSTOM_WALLPAPER_PATH)
                    dst[Keys.CUSTOM_WALLPAPER_VERSION] = 0L
                } else {
                    dst[Keys.CUSTOM_WALLPAPER_PATH] = customWallpaperPath
                    dst[Keys.CUSTOM_WALLPAPER_VERSION] = customWallpaperVersion
                }
                dst[Keys.WALLPAPER_SCALE_MODE] = scaleMode.name
                dst[Keys.WALLPAPER_ZOOM] = zoom.coerceIn(1.0f, 3.0f)
                dst[Keys.WALLPAPER_OFFSET_X] = offsetX.coerceIn(-1f, 1f)
                dst[Keys.WALLPAPER_OFFSET_Y] = offsetY.coerceIn(-1f, 1f)
                dst[Keys.SCRIM_ALPHA] = scrimAlpha.coerceIn(0f, 1f)
                dst[Keys.SCRIM_TONE] = scrimTone.name
                dst[Keys.WALLPAPER_BLUR_DP] = blurDp.coerceIn(0f, 24f)
                dst[Keys.WALLPAPER_OPACITY] = opacity.coerceIn(0.25f, 1.0f)
                if (extractedAccentArgb != null) dst[Keys.EXTRACTED_ACCENT_ARGB] = extractedAccentArgb
                else if (libraryId == null) dst.remove(Keys.EXTRACTED_ACCENT_ARGB)
                if (extractedSecondaryArgb != null) dst[Keys.EXTRACTED_SECONDARY_ARGB] = extractedSecondaryArgb
                else if (libraryId == null) dst.remove(Keys.EXTRACTED_SECONDARY_ARGB)
            }
            if (updateDrawer) {
                dst[Keys.DRAWER_SAME_AS_HOME] = false
                dst[Keys.DRAWER_WALLPAPER_ID] = wallpaperId
                if (libraryId.isNullOrBlank()) dst.remove(Keys.DRAWER_ACTIVE_WALLPAPER_LIBRARY_ID)
                else dst[Keys.DRAWER_ACTIVE_WALLPAPER_LIBRARY_ID] = libraryId
                if (customWallpaperPath.isNullOrBlank()) {
                    dst.remove(Keys.DRAWER_CUSTOM_WALLPAPER_PATH)
                    dst[Keys.DRAWER_CUSTOM_WALLPAPER_VERSION] = 0L
                } else {
                    dst[Keys.DRAWER_CUSTOM_WALLPAPER_PATH] = customWallpaperPath
                    dst[Keys.DRAWER_CUSTOM_WALLPAPER_VERSION] = customWallpaperVersion
                }
                dst[Keys.DRAWER_WALLPAPER_SCALE_MODE] = scaleMode.name
                dst[Keys.DRAWER_WALLPAPER_ZOOM] = zoom.coerceIn(1.0f, 3.0f)
                dst[Keys.DRAWER_WALLPAPER_OFFSET_X] = offsetX.coerceIn(-1f, 1f)
                dst[Keys.DRAWER_WALLPAPER_OFFSET_Y] = offsetY.coerceIn(-1f, 1f)
                dst[Keys.DRAWER_SCRIM_ALPHA] = if (applyBoth && target == WallpaperTarget.HOME) {
                    (scrimAlpha + 0.25f).coerceIn(0f, 0.90f)
                } else {
                    scrimAlpha.coerceIn(0f, 1f)
                }
                dst[Keys.DRAWER_SCRIM_TONE] = scrimTone.name
                dst[Keys.DRAWER_WALLPAPER_BLUR_DP] = blurDp.coerceIn(0f, 24f)
                dst[Keys.DRAWER_WALLPAPER_OPACITY] = opacity.coerceIn(0.25f, 1.0f)
            }

            val recentKey = if (wallpaperId == WallpaperPresets.GALLERY && !libraryId.isNullOrBlank()) {
                libraryId
            } else {
                wallpaperId
            }
            val currentRecents = dst[Keys.RECENT_WALLPAPER_IDS]
                ?.split("\u001F")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() && it != recentKey }
                .orEmpty()
            dst[Keys.RECENT_WALLPAPER_IDS] = (listOf(recentKey) + currentRecents).take(8).joinToString("\u001F")

            dst[Keys.GRADIENT_VIGNETTE] = gradientVignetteEnabled
            dst[Keys.TEXT_SHADOW] = textShadowEnabled
        }
    }

    suspend fun setWallpaper(wallpaperId: String) {
        context.aetherDataStore.edit { dst ->
            dst[Keys.WALLPAPER_ID] = wallpaperId
            if (wallpaperId != WallpaperPresets.GALLERY) {
                dst.remove(Keys.ACTIVE_WALLPAPER_LIBRARY_ID)
            }
            val currentRecents = dst[Keys.RECENT_WALLPAPER_IDS]
                ?.split("\u001F")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() && it != wallpaperId }
                .orEmpty()
            dst[Keys.RECENT_WALLPAPER_IDS] = (listOf(wallpaperId) + currentRecents).take(8).joinToString("\u001F")
        }
    }

    suspend fun setCustomWallpaper(path: String?, version: Long, target: WallpaperTarget = WallpaperTarget.HOME) {
        context.aetherDataStore.edit { dst ->
            if (target == WallpaperTarget.HOME) {
                if (path.isNullOrBlank()) {
                    dst.remove(Keys.CUSTOM_WALLPAPER_PATH)
                    dst.remove(Keys.ACTIVE_WALLPAPER_LIBRARY_ID)
                    dst[Keys.CUSTOM_WALLPAPER_VERSION] = 0L
                    if (dst[Keys.WALLPAPER_ID] == WallpaperPresets.GALLERY) {
                        dst[Keys.WALLPAPER_ID] = WallpaperPresets.DEFAULT
                    }
                } else {
                    dst[Keys.CUSTOM_WALLPAPER_PATH] = path
                    dst[Keys.CUSTOM_WALLPAPER_VERSION] = version
                    dst[Keys.WALLPAPER_ID] = WallpaperPresets.GALLERY
                }
            } else {
                if (path.isNullOrBlank()) {
                    dst.remove(Keys.DRAWER_CUSTOM_WALLPAPER_PATH)
                    dst.remove(Keys.DRAWER_ACTIVE_WALLPAPER_LIBRARY_ID)
                    dst[Keys.DRAWER_CUSTOM_WALLPAPER_VERSION] = 0L
                    if (dst[Keys.DRAWER_WALLPAPER_ID] == WallpaperPresets.GALLERY) {
                        dst[Keys.DRAWER_WALLPAPER_ID] = WallpaperPresets.MIDNIGHT_IRIS
                    }
                } else {
                    dst[Keys.DRAWER_SAME_AS_HOME] = false
                    dst[Keys.DRAWER_CUSTOM_WALLPAPER_PATH] = path
                    dst[Keys.DRAWER_CUSTOM_WALLPAPER_VERSION] = version
                    dst[Keys.DRAWER_WALLPAPER_ID] = WallpaperPresets.GALLERY
                }
            }
        }
    }

    suspend fun setWallpaperAppearance(
        target: WallpaperTarget,
        blurDp: Float,
        scrimAlpha: Float,
        opacity: Float,
        scrimTone: WallpaperScrimTone,
    ) {
        context.aetherDataStore.edit { dst ->
            if (target == WallpaperTarget.HOME) {
                dst[Keys.WALLPAPER_BLUR_DP] = blurDp.coerceIn(0f, 24f)
                dst[Keys.SCRIM_ALPHA] = scrimAlpha.coerceIn(0f, 1f)
                dst[Keys.WALLPAPER_OPACITY] = opacity.coerceIn(0.25f, 1.0f)
                dst[Keys.SCRIM_TONE] = scrimTone.name
            } else {
                dst[Keys.DRAWER_WALLPAPER_BLUR_DP] = blurDp.coerceIn(0f, 24f)
                dst[Keys.DRAWER_SCRIM_ALPHA] = scrimAlpha.coerceIn(0f, 1f)
                dst[Keys.DRAWER_WALLPAPER_OPACITY] = opacity.coerceIn(0.25f, 1.0f)
                dst[Keys.DRAWER_SCRIM_TONE] = scrimTone.name
            }
        }
    }

    suspend fun setUseWallpaperAccent(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.USE_WALLPAPER_ACCENT] = enabled }
    }

    suspend fun setExtractedWallpaperColors(accentArgb: Long?, secondaryArgb: Long?) {
        context.aetherDataStore.edit { dst ->
            if (accentArgb != null) dst[Keys.EXTRACTED_ACCENT_ARGB] = accentArgb
            else dst.remove(Keys.EXTRACTED_ACCENT_ARGB)
            if (secondaryArgb != null) dst[Keys.EXTRACTED_SECONDARY_ARGB] = secondaryArgb
            else dst.remove(Keys.EXTRACTED_SECONDARY_ARGB)
        }
    }

    suspend fun removeRecentWallpaperId(id: String) {
        context.aetherDataStore.edit { dst ->
            val filtered = dst[Keys.RECENT_WALLPAPER_IDS]
                ?.split("\u001F")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() && it != id }
                .orEmpty()
            if (filtered.isEmpty()) dst.remove(Keys.RECENT_WALLPAPER_IDS)
            else dst[Keys.RECENT_WALLPAPER_IDS] = filtered.joinToString("\u001F")
        }
    }

    suspend fun resetWallpaperFraming(target: WallpaperTarget = WallpaperTarget.HOME) {
        context.aetherDataStore.edit { dst ->
            if (target == WallpaperTarget.HOME) {
                dst[Keys.WALLPAPER_SCALE_MODE] = WallpaperScaleMode.CROP.name
                dst[Keys.WALLPAPER_ZOOM] = 1.0f
                dst[Keys.WALLPAPER_OFFSET_X] = 0f
                dst[Keys.WALLPAPER_OFFSET_Y] = 0f
                dst[Keys.SCRIM_ALPHA] = 0.15f
                dst[Keys.SCRIM_TONE] = WallpaperScrimTone.AUTO.name
                dst[Keys.WALLPAPER_BLUR_DP] = 0f
                dst[Keys.WALLPAPER_OPACITY] = 1.0f
            } else {
                dst[Keys.DRAWER_WALLPAPER_SCALE_MODE] = WallpaperScaleMode.CROP.name
                dst[Keys.DRAWER_WALLPAPER_ZOOM] = 1.0f
                dst[Keys.DRAWER_WALLPAPER_OFFSET_X] = 0f
                dst[Keys.DRAWER_WALLPAPER_OFFSET_Y] = 0f
                dst[Keys.DRAWER_SCRIM_ALPHA] = 0.42f
                dst[Keys.DRAWER_SCRIM_TONE] = WallpaperScrimTone.AUTO.name
                dst[Keys.DRAWER_WALLPAPER_BLUR_DP] = 0f
                dst[Keys.DRAWER_WALLPAPER_OPACITY] = 1.0f
            }
        }
    }

    suspend fun setScrimAlpha(alpha: Float) {
        context.aetherDataStore.edit { it[Keys.SCRIM_ALPHA] = alpha.coerceIn(0f, 1f) }
    }

    suspend fun setGradientVignetteEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.GRADIENT_VIGNETTE] = enabled }
    }

    suspend fun setTextShadowEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.TEXT_SHADOW] = enabled }
    }

    suspend fun setStarParticlesEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.STAR_PARTICLES] = enabled }
    }

    suspend fun setTwinkleEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.TWINKLE_EFFECT] = enabled }
    }

    suspend fun setGlowEffectsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.GLOW_EFFECTS] = enabled }
    }

    suspend fun setClockAnimationsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.CLOCK_ANIMATIONS] = enabled }
    }

    suspend fun setListAnimationsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.LIST_ANIMATIONS] = enabled }
    }

    suspend fun setAmbientBackgroundEffectsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.AMBIENT_BG_EFFECTS] = enabled }
    }

    suspend fun setOneHandedMode(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.ONE_HANDED_MODE] = enabled }
    }

    suspend fun setShowIconsOnHome(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.SHOW_ICONS_ON_HOME] = enabled }
    }

    suspend fun setReduceAnimations(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.REDUCE_ANIMATIONS] = enabled }
    }

    suspend fun setSearchHistoryBoost(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.SEARCH_HISTORY_BOOST] = enabled }
    }

    suspend fun setNotificationDotsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.NOTIFICATION_DOTS] = enabled }
    }

    suspend fun setInlinePreviewsEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.INLINE_PREVIEWS] = enabled }
    }

    suspend fun setHapticGesturesEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.HAPTIC_GESTURES] = enabled }
    }

    suspend fun setGesturesEnabled(enabled: Boolean) {
        context.aetherDataStore.edit { it[Keys.GESTURES_ENABLED] = enabled }
    }

    suspend fun setAnimationIntensity(intensity: AnimationIntensity) {
        context.aetherDataStore.edit {
            it[Keys.ANIMATION_INTENSITY] = intensity.name
            it[Keys.REDUCE_ANIMATIONS] = intensity == AnimationIntensity.OFF
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.aetherDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setHomeClockStyle(style: HomeClockStyle) {
        context.aetherDataStore.edit { it[Keys.HOME_CLOCK_STYLE] = style.name }
    }

    suspend fun setHomeClockScale(scale: Float) {
        context.aetherDataStore.edit { it[Keys.HOME_CLOCK_SCALE] = scale.coerceIn(0.75f, 1.40f) }
    }

    suspend fun setHomeDateFormat(format: HomeDateFormat) {
        context.aetherDataStore.edit { it[Keys.HOME_DATE_FORMAT] = format.name }
    }

    suspend fun setHomeWidgetPosition(position: HomeWidgetPosition) {
        context.aetherDataStore.edit { it[Keys.HOME_WIDGET_POSITION] = position.name }
    }

    suspend fun setHomeLayoutMode(mode: HomeLayoutMode) {
        context.aetherDataStore.edit { it[Keys.HOME_LAYOUT_MODE] = mode.name }
    }

    suspend fun setHomeGridColumns(columns: Int) {
        context.aetherDataStore.edit { it[Keys.HOME_GRID_COLUMNS] = columns.coerceIn(3, 5) }
    }

    suspend fun setHomeIconSizeDp(sizeDp: Int) {
        context.aetherDataStore.edit { it[Keys.HOME_ICON_SIZE_DP] = sizeDp.coerceIn(32, 56) }
    }

    suspend fun setHomeRowSpacingDp(spacingDp: Int) {
        context.aetherDataStore.edit { it[Keys.HOME_ROW_SPACING_DP] = spacingDp.coerceIn(0, 12) }
    }

    suspend fun setHomeShowLabels(show: Boolean) {
        context.aetherDataStore.edit { it[Keys.HOME_SHOW_LABELS] = show }
    }

    suspend fun setDrawerLayoutMode(mode: DrawerLayoutMode) {
        context.aetherDataStore.edit { it[Keys.DRAWER_LAYOUT_MODE] = mode.name }
    }

    suspend fun setDrawerGridColumns(columns: Int) {
        context.aetherDataStore.edit { it[Keys.DRAWER_GRID_COLUMNS] = columns.coerceIn(3, 5) }
    }

    suspend fun setDrawerIconSizeDp(sizeDp: Int) {
        context.aetherDataStore.edit { it[Keys.DRAWER_ICON_SIZE_DP] = sizeDp.coerceIn(32, 56) }
    }

    suspend fun setDrawerSortMode(mode: DrawerSortMode) {
        context.aetherDataStore.edit { it[Keys.DRAWER_SORT_MODE] = mode.name }
    }

    suspend fun setDrawerShowLabels(show: Boolean) {
        context.aetherDataStore.edit { it[Keys.DRAWER_SHOW_LABELS] = show }
    }

    suspend fun setDrawerShowRecentSection(show: Boolean) {
        context.aetherDataStore.edit { it[Keys.DRAWER_SHOW_RECENT] = show }
    }

    suspend fun setDrawerShowFavoritesSection(show: Boolean) {
        context.aetherDataStore.edit { it[Keys.DRAWER_SHOW_FAVORITES] = show }
    }

    suspend fun setDrawerLabelScale(scale: Float) {
        context.aetherDataStore.edit { it[Keys.DRAWER_LABEL_SCALE] = scale.coerceIn(0.80f, 1.35f) }
    }

    suspend fun setDrawerSectionSpacingDp(spacingDp: Int) {
        context.aetherDataStore.edit { it[Keys.DRAWER_SECTION_SPACING_DP] = spacingDp.coerceIn(4, 28) }
    }

    suspend fun setDrawerShowCategories(show: Boolean) {
        context.aetherDataStore.edit { it[Keys.DRAWER_SHOW_CATEGORIES] = show }
    }

    suspend fun setDrawerCustomOrder(orderedKeys: List<String>) {
        val clean = orderedKeys.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        context.aetherDataStore.edit { dst ->
            if (clean.isEmpty()) dst.remove(Keys.DRAWER_CUSTOM_ORDER)
            else dst[Keys.DRAWER_CUSTOM_ORDER] = clean.joinToString("\u001F")
        }
    }

    suspend fun setFolderStyle(style: FolderStyle) {
        context.aetherDataStore.edit { it[Keys.FOLDER_STYLE] = style.name }
    }

    suspend fun setFolderIconPreviewMode(mode: FolderIconPreviewMode) {
        context.aetherDataStore.edit { it[Keys.FOLDER_ICON_PREVIEW_MODE] = mode.name }
    }

    suspend fun recordSearchQuery(query: String) {
        val clean = query.trim().take(48)
        if (clean.length < 2) return
        context.aetherDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCH_QUERIES]
                ?.split("\u001F")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() && !it.equals(clean, ignoreCase = true) }
                .orEmpty()
            val updated = (listOf(clean) + current).take(8)
            prefs[Keys.RECENT_SEARCH_QUERIES] = updated.joinToString("\u001F")
        }
    }

    suspend fun clearSearchHistory() {
        context.aetherDataStore.edit { it.remove(Keys.RECENT_SEARCH_QUERIES) }
    }

    suspend fun replaceAll(prefs: LauncherPreferences) {
        context.aetherDataStore.edit { dst ->
            dst[Keys.THEME_POLARITY] = prefs.themePolarity.name
            dst[Keys.SURFACE_THEME] = prefs.surfaceTheme.name
            dst[Keys.ACCENT_PALETTE] = prefs.accentPalette.name
            dst[Keys.ICON_PACK_MODE] = prefs.iconPackMode.name
            dst[Keys.ICON_MASK_SHAPE] = prefs.iconMaskShape.name
            dst[Keys.ICON_LABEL_SCALE] = prefs.iconLabelScale.coerceIn(0.85f, 1.25f)
            val iconPackPkg = prefs.iconPackPackage
            if (iconPackPkg.isNullOrBlank()) dst.remove(Keys.ICON_PACK_PACKAGE)
            else dst[Keys.ICON_PACK_PACKAGE] = iconPackPkg
            if (prefs.iconOverrides.isEmpty()) dst.remove(Keys.ICON_OVERRIDES_JSON)
            else dst[Keys.ICON_OVERRIDES_JSON] = Json.encodeToString(prefs.iconOverrides)
            dst[Keys.FONT_FAMILY] = prefs.fontFamily.name
            dst[Keys.FONT_APPLY_SCOPE] = prefs.fontApplyScope.name
            dst[Keys.FONT_WEIGHT] = prefs.fontWeight.name
            val managedId = prefs.activeManagedFontId
            if (managedId.isNullOrBlank()) dst.remove(Keys.ACTIVE_MANAGED_FONT_ID)
            else dst[Keys.ACTIVE_MANAGED_FONT_ID] = managedId
            val customFontPath = prefs.customFontPath
            if (customFontPath.isNullOrBlank()) {
                dst.remove(Keys.CUSTOM_FONT_PATH)
                dst.remove(Keys.CUSTOM_FONT_NAME)
            } else {
                dst[Keys.CUSTOM_FONT_PATH] = customFontPath
                dst[Keys.CUSTOM_FONT_NAME] = prefs.customFontName ?: "Custom Font"
            }
            dst[Keys.CUSTOM_FONT_VERSION] = prefs.customFontVersion
            dst[Keys.WALLPAPER_ID] = prefs.wallpaperId
            val homeLibId = prefs.activeWallpaperLibraryId
            if (homeLibId.isNullOrBlank()) dst.remove(Keys.ACTIVE_WALLPAPER_LIBRARY_ID)
            else dst[Keys.ACTIVE_WALLPAPER_LIBRARY_ID] = homeLibId
            val customWallpaperPath = prefs.customWallpaperPath
            if (customWallpaperPath.isNullOrBlank()) dst.remove(Keys.CUSTOM_WALLPAPER_PATH)
            else dst[Keys.CUSTOM_WALLPAPER_PATH] = customWallpaperPath
            dst[Keys.CUSTOM_WALLPAPER_VERSION] = prefs.customWallpaperVersion
            dst[Keys.WALLPAPER_SCALE_MODE] = prefs.wallpaperScaleMode.name
            dst[Keys.WALLPAPER_ZOOM] = prefs.wallpaperZoom.coerceIn(1.0f, 3.0f)
            dst[Keys.WALLPAPER_OFFSET_X] = prefs.wallpaperOffsetX.coerceIn(-1f, 1f)
            dst[Keys.WALLPAPER_OFFSET_Y] = prefs.wallpaperOffsetY.coerceIn(-1f, 1f)
            dst[Keys.SCRIM_ALPHA] = prefs.scrimAlpha.coerceIn(0f, 1f)
            dst[Keys.SCRIM_TONE] = prefs.scrimTone.name
            dst[Keys.WALLPAPER_BLUR_DP] = prefs.wallpaperBlurDp.coerceIn(0f, 24f)
            dst[Keys.WALLPAPER_OPACITY] = prefs.wallpaperOpacity.coerceIn(0.25f, 1.0f)
            dst[Keys.DRAWER_SAME_AS_HOME] = prefs.drawerSameAsHome
            dst[Keys.DRAWER_WALLPAPER_ID] = prefs.drawerWallpaperId
            val drawerLibId = prefs.drawerActiveWallpaperLibraryId
            if (drawerLibId.isNullOrBlank()) dst.remove(Keys.DRAWER_ACTIVE_WALLPAPER_LIBRARY_ID)
            else dst[Keys.DRAWER_ACTIVE_WALLPAPER_LIBRARY_ID] = drawerLibId
            val drawerCustomWallpaperPath = prefs.drawerCustomWallpaperPath
            if (drawerCustomWallpaperPath.isNullOrBlank()) dst.remove(Keys.DRAWER_CUSTOM_WALLPAPER_PATH)
            else dst[Keys.DRAWER_CUSTOM_WALLPAPER_PATH] = drawerCustomWallpaperPath
            dst[Keys.DRAWER_CUSTOM_WALLPAPER_VERSION] = prefs.drawerCustomWallpaperVersion
            dst[Keys.DRAWER_WALLPAPER_SCALE_MODE] = prefs.drawerWallpaperScaleMode.name
            dst[Keys.DRAWER_WALLPAPER_ZOOM] = prefs.drawerWallpaperZoom.coerceIn(1.0f, 3.0f)
            dst[Keys.DRAWER_WALLPAPER_OFFSET_X] = prefs.drawerWallpaperOffsetX.coerceIn(-1f, 1f)
            dst[Keys.DRAWER_WALLPAPER_OFFSET_Y] = prefs.drawerWallpaperOffsetY.coerceIn(-1f, 1f)
            dst[Keys.DRAWER_SCRIM_ALPHA] = prefs.drawerScrimAlpha.coerceIn(0f, 1f)
            dst[Keys.DRAWER_SCRIM_TONE] = prefs.drawerScrimTone.name
            dst[Keys.DRAWER_WALLPAPER_BLUR_DP] = prefs.drawerWallpaperBlurDp.coerceIn(0f, 24f)
            dst[Keys.DRAWER_WALLPAPER_OPACITY] = prefs.drawerWallpaperOpacity.coerceIn(0.25f, 1.0f)
            val recentWalls = prefs.recentWallpaperIds.map { it.trim() }.filter { it.isNotEmpty() }.take(8)
            if (recentWalls.isEmpty()) dst.remove(Keys.RECENT_WALLPAPER_IDS)
            else dst[Keys.RECENT_WALLPAPER_IDS] = recentWalls.joinToString("\u001F")
            dst[Keys.USE_WALLPAPER_ACCENT] = prefs.useWallpaperAccent
            val accentArgb = prefs.extractedAccentArgb
            if (accentArgb != null) dst[Keys.EXTRACTED_ACCENT_ARGB] = accentArgb
            else dst.remove(Keys.EXTRACTED_ACCENT_ARGB)
            val secondaryArgb = prefs.extractedSecondaryArgb
            if (secondaryArgb != null) dst[Keys.EXTRACTED_SECONDARY_ARGB] = secondaryArgb
            else dst.remove(Keys.EXTRACTED_SECONDARY_ARGB)
            dst[Keys.GRADIENT_VIGNETTE] = prefs.gradientVignetteEnabled
            dst[Keys.TEXT_SHADOW] = prefs.textShadowEnabled
            dst[Keys.STAR_PARTICLES] = prefs.starParticlesEnabled
            dst[Keys.TWINKLE_EFFECT] = prefs.twinkleEnabled
            dst[Keys.GLOW_EFFECTS] = prefs.glowEffectsEnabled
            dst[Keys.CLOCK_ANIMATIONS] = prefs.clockAnimationsEnabled
            dst[Keys.LIST_ANIMATIONS] = prefs.listAnimationsEnabled
            dst[Keys.AMBIENT_BG_EFFECTS] = prefs.ambientBackgroundEffectsEnabled
            dst[Keys.HOME_CLOCK_STYLE] = prefs.homeClockStyle.name
            dst[Keys.HOME_CLOCK_SCALE] = prefs.homeClockScale.coerceIn(0.75f, 1.40f)
            dst[Keys.HOME_DATE_FORMAT] = prefs.homeDateFormat.name
            dst[Keys.HOME_WIDGET_POSITION] = prefs.homeWidgetPosition.name
            dst[Keys.HOME_LAYOUT_MODE] = prefs.homeLayoutMode.name
            dst[Keys.HOME_GRID_COLUMNS] = prefs.homeGridColumns.coerceIn(3, 5)
            dst[Keys.HOME_ICON_SIZE_DP] = prefs.homeIconSizeDp.coerceIn(32, 56)
            dst[Keys.HOME_ROW_SPACING_DP] = prefs.homeRowSpacingDp.coerceIn(0, 12)
            dst[Keys.HOME_SHOW_LABELS] = prefs.homeShowLabels
            dst[Keys.DRAWER_LAYOUT_MODE] = prefs.drawerLayoutMode.name
            dst[Keys.DRAWER_GRID_COLUMNS] = prefs.drawerGridColumns.coerceIn(3, 5)
            dst[Keys.DRAWER_ICON_SIZE_DP] = prefs.drawerIconSizeDp.coerceIn(32, 56)
            dst[Keys.DRAWER_SORT_MODE] = prefs.drawerSortMode.name
            dst[Keys.DRAWER_SHOW_LABELS] = prefs.drawerShowLabels
            dst[Keys.DRAWER_LABEL_SCALE] = prefs.drawerLabelScale.coerceIn(0.80f, 1.35f)
            dst[Keys.DRAWER_SECTION_SPACING_DP] = prefs.drawerSectionSpacingDp.coerceIn(4, 28)
            dst[Keys.DRAWER_SHOW_RECENT] = prefs.drawerShowRecentSection
            dst[Keys.DRAWER_SHOW_FAVORITES] = prefs.drawerShowFavoritesSection
            dst[Keys.DRAWER_SHOW_CATEGORIES] = prefs.drawerShowCategories
            val customOrder = prefs.drawerCustomOrder.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            if (customOrder.isEmpty()) dst.remove(Keys.DRAWER_CUSTOM_ORDER)
            else dst[Keys.DRAWER_CUSTOM_ORDER] = customOrder.joinToString("\u001F")
            dst[Keys.FOLDER_STYLE] = prefs.folderStyle.name
            dst[Keys.FOLDER_ICON_PREVIEW_MODE] = prefs.folderIconPreviewMode.name
            val queries = prefs.recentSearchQueries.map { it.trim() }.filter { it.isNotEmpty() }.take(8)
            if (queries.isEmpty()) dst.remove(Keys.RECENT_SEARCH_QUERIES)
            else dst[Keys.RECENT_SEARCH_QUERIES] = queries.joinToString("\u001F")
            dst[Keys.ONE_HANDED_MODE] = prefs.oneHandedMode
            dst[Keys.SHOW_ICONS_ON_HOME] = prefs.showIconsOnHome
            dst[Keys.REDUCE_ANIMATIONS] = prefs.reduceAnimations
            dst[Keys.SEARCH_HISTORY_BOOST] = prefs.searchHistoryBoost
            dst[Keys.NOTIFICATION_DOTS] = prefs.notificationDotsEnabled
            dst[Keys.INLINE_PREVIEWS] = prefs.inlinePreviewsEnabled
            dst[Keys.HAPTIC_GESTURES] = prefs.hapticGesturesEnabled
            dst[Keys.GESTURES_ENABLED] = prefs.gesturesEnabled
            dst[Keys.ANIMATION_INTENSITY] = prefs.animationIntensity.name
            dst[Keys.ONBOARDING_COMPLETED] = prefs.onboardingCompleted
        }
    }

    private inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T =
        this?.let { raw -> runCatching { enumValueOf<T>(raw) }.getOrNull() } ?: default
}
