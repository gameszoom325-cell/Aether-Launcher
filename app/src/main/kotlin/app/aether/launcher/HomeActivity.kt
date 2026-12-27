package app.aether.launcher

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontFamily
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.aether.core.data.PreferencesRepository
import app.aether.core.designsystem.component.AetherIconLoader
import app.aether.core.designsystem.component.LocalAetherIconLoader
import app.aether.core.designsystem.effects.AetherTransitions
import app.aether.core.designsystem.effects.LocalAetherAnimationScale
import app.aether.core.designsystem.effects.LocalCustomWallpaperBitmap
import app.aether.core.designsystem.effects.LocalDrawerWallpaperBitmap
import app.aether.core.designsystem.effects.rememberSystemAnimatorScale
import app.aether.core.designsystem.theme.AetherAccentOption
import app.aether.core.designsystem.theme.AetherFontOption
import app.aether.core.designsystem.theme.AetherTheme
import app.aether.core.model.AccentPalette
import app.aether.core.model.AppFontFamily
import app.aether.core.model.FontApplyScope
import app.aether.core.model.IconCacheKey
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.ThemePolarity
import app.aether.core.system.fonts.CustomFontStorageManager
import app.aether.core.system.icons.AetherIconEngine
import app.aether.core.system.wallpaper.WallpaperStorageManager
import app.aether.feature.drawer.AppDrawerScreen
import app.aether.feature.home.HomeScreen
import app.aether.feature.onboarding.OnboardingScreen
import app.aether.feature.search.SearchScreen
import app.aether.feature.settings.SettingsScreen
import app.aether.feature.widgets.WidgetsScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
data object HomeRoute

@Serializable
data object OnboardingRoute

@Serializable
data object DrawerRoute

@Serializable
data object SearchRoute

@Serializable
data object WidgetsRoute

@Serializable
data object SettingsRoute

/**
 * Single-activity HOME entry point for Aether Launcher.
 * Provides zero-flash LRU icon peek(), independent Home & Drawer wallpapers,
 * and live Google/Fontshare/Custom TTF+OTF fonts across all screens.
 */
@AndroidEntryPoint
class HomeActivity : ComponentActivity() {

    @Inject
    lateinit var iconEngine: AetherIconEngine

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    @Inject
    lateinit var wallpaperStorageManager: WallpaperStorageManager

    @Inject
    lateinit var wallpaperLibraryManager: app.aether.core.system.wallpaper.WallpaperLibraryManager

    @Inject
    lateinit var customFontStorageManager: CustomFontStorageManager

    @Inject
    lateinit var fontLibraryManager: app.aether.core.system.fonts.FontLibraryManager

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        var prefsLoaded = false
        splashScreen.setKeepOnScreenCondition { !prefsLoaded }

        val metrics = resources.displayMetrics
        val displayMaxEdge = maxOf(metrics.widthPixels, metrics.heightPixels).coerceIn(1280, WallpaperStorageManager.DEFAULT_MAX_EDGE_PX)
        var lastDarkTheme: Boolean? = null

        setContent {
            val prefsState by preferencesRepository.preferences.collectAsStateWithLifecycle(
                initialValue = null,
            )
            if (prefsState == null) return@setContent
            val prefs = prefsState!!
            prefsLoaded = true

            val darkTheme = when (prefs.themePolarity) {
                ThemePolarity.DARK -> true
                ThemePolarity.LIGHT -> false
                ThemePolarity.SYSTEM -> isSystemInDarkTheme()
            }
            val accentOption = remember(prefs.accentPalette) {
                when (prefs.accentPalette) {
                    AccentPalette.AURORA_BLUE -> AetherAccentOption.AURORA_BLUE
                    AccentPalette.CYBER_CYAN -> AetherAccentOption.CYBER_CYAN
                    AccentPalette.ELECTRIC_VIOLET -> AetherAccentOption.ELECTRIC_VIOLET
                    AccentPalette.SOFT_LAVENDER -> AetherAccentOption.SOFT_LAVENDER
                }
            }
            val fontOption = remember(prefs.fontFamily) { prefs.fontFamily.toAetherFontOption() }
            val clockFontOption = remember(prefs.clockFontFamily) { prefs.clockFontFamily?.toAetherFontOption() }
            val headingFontOption = remember(prefs.headingFontFamily) { prefs.headingFontFamily?.toAetherFontOption() }
            val bodyFontOption = remember(prefs.uiFontFamily) { prefs.uiFontFamily?.toAetherFontOption() }
            val clockOnlyFont = prefs.fontApplyScope == FontApplyScope.CLOCK_ONLY

            var homeWallpaperBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
            LaunchedEffect(prefs.customWallpaperPath, prefs.customWallpaperVersion, prefs.wallpaperId) {
                homeWallpaperBitmap = if (prefs.wallpaperId == "gallery" && !prefs.customWallpaperPath.isNullOrBlank()) {
                    runCatching {
                        val bmp = wallpaperLibraryManager.loadFullBitmap(
                            path = prefs.customWallpaperPath,
                            maxEdgePx = displayMaxEdge,
                        ) ?: wallpaperStorageManager.loadBitmap(
                            path = prefs.customWallpaperPath,
                            version = prefs.customWallpaperVersion,
                            slot = WallpaperStorageManager.SLOT_HOME,
                            maxEdgePx = displayMaxEdge,
                        )
                        bmp?.asImageBitmap()
                    }.getOrNull()
                } else {
                    null
                }
            }

            var drawerWallpaperBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
            LaunchedEffect(
                prefs.drawerSameAsHome,
                prefs.drawerWallpaperId,
                prefs.drawerCustomWallpaperPath,
                prefs.drawerCustomWallpaperVersion,
            ) {
                drawerWallpaperBitmap = if (
                    !prefs.drawerSameAsHome &&
                    prefs.drawerWallpaperId == "gallery" &&
                    !prefs.drawerCustomWallpaperPath.isNullOrBlank()
                ) {
                    runCatching {
                        val bmp = wallpaperLibraryManager.loadFullBitmap(
                            path = prefs.drawerCustomWallpaperPath,
                            maxEdgePx = displayMaxEdge,
                        ) ?: wallpaperStorageManager.loadBitmap(
                            path = prefs.drawerCustomWallpaperPath,
                            version = prefs.drawerCustomWallpaperVersion,
                            slot = WallpaperStorageManager.SLOT_DRAWER,
                            maxEdgePx = displayMaxEdge,
                        )
                        bmp?.asImageBitmap()
                    }.getOrNull()
                } else {
                    null
                }
            }

            val fontWeight = remember(prefs.fontWeight) {
                when (prefs.fontWeight) {
                    app.aether.core.model.AppFontWeight.REGULAR -> androidx.compose.ui.text.font.FontWeight.Normal
                    app.aether.core.model.AppFontWeight.MEDIUM -> androidx.compose.ui.text.font.FontWeight.Medium
                    app.aether.core.model.AppFontWeight.SEMIBOLD -> androidx.compose.ui.text.font.FontWeight.SemiBold
                    app.aether.core.model.AppFontWeight.BOLD -> androidx.compose.ui.text.font.FontWeight.Bold
                }
            }

            var customFontFamily by remember { mutableStateOf<FontFamily?>(null) }
            LaunchedEffect(prefs.customFontPath, prefs.customFontVersion) {
                customFontFamily = if (!prefs.customFontPath.isNullOrBlank()) {
                    val tf = fontLibraryManager.loadTypeface(prefs.customFontPath)
                        ?: customFontStorageManager.loadTypeface(
                            path = prefs.customFontPath,
                            version = prefs.customFontVersion,
                        )
                    tf?.let { FontFamily(it) }
                } else {
                    null
                }
            }

            LaunchedEffect(darkTheme) {
                if (lastDarkTheme == darkTheme) return@LaunchedEffect
                lastDarkTheme = darkTheme
                val style = if (darkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            val iconLoader = remember(prefs.iconPackMode, prefs.iconMaskShape, prefs.iconPackPackage, prefs.iconOverrides) {
                object : AetherIconLoader {
                    override fun peek(
                        appKey: String,
                        versionCode: Long,
                        sizePx: Int,
                    ): ImageBitmap? = iconEngine.getFromMemory(
                        IconCacheKey(
                            appKey = appKey,
                            packMode = prefs.iconPackMode,
                            maskShape = prefs.iconMaskShape,
                            sizePx = sizePx,
                            versionCode = versionCode,
                            externalPackPackage = prefs.iconPackPackage,
                            overrideDrawableKey = prefs.iconOverrides[appKey],
                        ),
                    )?.asImageBitmap()

                    override suspend fun load(
                        appKey: String,
                        packageName: String,
                        activityName: String,
                        userSerial: Long,
                        versionCode: Long,
                        sizePx: Int,
                    ): ImageBitmap? = iconEngine.loadIcon(
                        key = IconCacheKey(
                            appKey = appKey,
                            packMode = prefs.iconPackMode,
                            maskShape = prefs.iconMaskShape,
                            sizePx = sizePx,
                            versionCode = versionCode,
                            externalPackPackage = prefs.iconPackPackage,
                            overrideDrawableKey = prefs.iconOverrides[appKey],
                        ),
                        packageName = packageName,
                        activityName = activityName,
                        userSerial = userSerial,
                    )?.asImageBitmap()
                }
            }

            val startDest: Any = remember(prefs.onboardingCompleted) {
                if (prefs.onboardingCompleted) HomeRoute else OnboardingRoute
            }

            val customAccentColor = remember(prefs.useWallpaperAccent, prefs.extractedAccentArgb) {
                if (prefs.useWallpaperAccent) prefs.extractedAccentArgb?.let { androidx.compose.ui.graphics.Color(it) }
                else null
            }
            val customSecondaryColor = remember(prefs.useWallpaperAccent, prefs.extractedSecondaryArgb) {
                if (prefs.useWallpaperAccent) prefs.extractedSecondaryArgb?.let { androidx.compose.ui.graphics.Color(it) }
                else null
            }

            val systemAnimatorScale = rememberSystemAnimatorScale()
            val effectiveAnimationScale = remember(
                prefs.reduceAnimations,
                prefs.animationIntensity,
                systemAnimatorScale,
            ) {
                if (prefs.reduceAnimations || systemAnimatorScale <= 0f) 0f
                else prefs.animationIntensity.scale * systemAnimatorScale
            }

            CompositionLocalProvider(
                LocalAetherIconLoader provides iconLoader,
                LocalCustomWallpaperBitmap provides homeWallpaperBitmap,
                LocalDrawerWallpaperBitmap provides drawerWallpaperBitmap,
                LocalAetherAnimationScale provides effectiveAnimationScale,
            ) {
                AetherTheme(
                    darkTheme = darkTheme,
                    accentOption = accentOption,
                    customAccentColor = customAccentColor,
                    customSecondaryColor = customSecondaryColor,
                    fontOption = fontOption,
                    fontWeight = fontWeight,
                    clockOnlyFont = clockOnlyFont,
                    customFontFamily = customFontFamily,
                    clockFontOption = clockFontOption,
                    headingFontOption = headingFontOption,
                    bodyFontOption = bodyFontOption,
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = startDest,
                        enterTransition = { AetherTransitions.screenEnter(effectiveAnimationScale) },
                        exitTransition = { AetherTransitions.screenExit(effectiveAnimationScale) },
                        popEnterTransition = { AetherTransitions.screenPopEnter(effectiveAnimationScale) },
                        popExitTransition = { AetherTransitions.screenPopExit(effectiveAnimationScale) },
                    ) {
                        composable<OnboardingRoute> {
                            OnboardingScreen(
                                onFinished = {
                                    navController.navigate(HomeRoute) {
                                        popUpTo<OnboardingRoute> { inclusive = true }
                                    }
                                },
                            )
                        }
                        composable<HomeRoute> {
                            HomeScreen(
                                onOpenDrawer = {
                                    navController.navigate(DrawerRoute) { launchSingleTop = true }
                                },
                                onOpenSearch = {
                                    navController.navigate(SearchRoute) { launchSingleTop = true }
                                },
                                onOpenWidgets = {
                                    navController.navigate(WidgetsRoute) { launchSingleTop = true }
                                },
                                onOpenSettings = {
                                    navController.navigate(SettingsRoute) { launchSingleTop = true }
                                },
                            )
                        }
                        composable<DrawerRoute> {
                            AppDrawerScreen(
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable<SearchRoute> {
                            SearchScreen(
                                onBack = { navController.popBackStack() },
                                onOpenSettings = {
                                    navController.navigate(SettingsRoute) { launchSingleTop = true }
                                },
                                onOpenWidgets = {
                                    navController.navigate(WidgetsRoute) { launchSingleTop = true }
                                },
                            )
                        }
                        composable<WidgetsRoute> {
                            WidgetsScreen(
                                onBack = { navController.popBackStack() },
                                onOpenSearch = {
                                    navController.navigate(SearchRoute) { launchSingleTop = true }
                                },
                                onOpenDrawer = {
                                    navController.navigate(DrawerRoute) { launchSingleTop = true }
                                },
                                onOpenSettings = {
                                    navController.navigate(SettingsRoute) { launchSingleTop = true }
                                },
                            )
                        }
                        composable<SettingsRoute> {
                            SettingsScreen(
                                onBack = { navController.popBackStack() },
                                onOpenWidgets = {
                                    navController.navigate(WidgetsRoute) { launchSingleTop = true }
                                },
                                appVersion = BuildConfig.VERSION_NAME,
                                appVersionCode = BuildConfig.VERSION_CODE,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun AppFontFamily.toAetherFontOption(): AetherFontOption = when (this) {
    AppFontFamily.AETHER_DEFAULT -> AetherFontOption.AETHER_DEFAULT
    AppFontFamily.PLUS_JAKARTA_SANS -> AetherFontOption.PLUS_JAKARTA_SANS
    AppFontFamily.SATOSHI -> AetherFontOption.SATOSHI
    AppFontFamily.SYSTEM -> AetherFontOption.SYSTEM
    AppFontFamily.ROBOTO -> AetherFontOption.ROBOTO
    AppFontFamily.SPACE_GROTESK -> AetherFontOption.SPACE_GROTESK
    AppFontFamily.OUTFIT -> AetherFontOption.OUTFIT
    AppFontFamily.SORA -> AetherFontOption.SORA
    AppFontFamily.CLASH_DISPLAY -> AetherFontOption.CLASH_DISPLAY
    AppFontFamily.SYNE -> AetherFontOption.SYNE
    AppFontFamily.JETBRAINS_MONO -> AetherFontOption.JETBRAINS_MONO
    AppFontFamily.GRENZE_GOTISCH -> AetherFontOption.GRENZE_GOTISCH
    AppFontFamily.JERSEY_15 -> AetherFontOption.JERSEY_15
    AppFontFamily.METAL_MANIA -> AetherFontOption.METAL_MANIA
    AppFontFamily.PLAYWRITE_FR_TRAD_GUIDES -> AetherFontOption.PLAYWRITE_FR_TRAD_GUIDES
    AppFontFamily.BEBAS_NEUE -> AetherFontOption.BEBAS_NEUE
    AppFontFamily.CAVEAT -> AetherFontOption.CAVEAT
    AppFontFamily.CORINTHIA -> AetherFontOption.CORINTHIA
    AppFontFamily.EDU_VIC_WA_NT_HAND -> AetherFontOption.EDU_VIC_WA_NT_HAND
    AppFontFamily.LOBSTER_TWO -> AetherFontOption.LOBSTER_TWO
    AppFontFamily.PLAYWRITE_NZ_GUIDES -> AetherFontOption.PLAYWRITE_NZ_GUIDES
    AppFontFamily.SMOOCH_SANS -> AetherFontOption.SMOOCH_SANS
    AppFontFamily.CUSTOM -> AetherFontOption.CUSTOM
}
