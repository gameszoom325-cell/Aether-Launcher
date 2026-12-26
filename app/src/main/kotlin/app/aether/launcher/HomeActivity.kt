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
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.aether.core.data.PreferencesRepository
import app.aether.core.designsystem.component.AetherIconLoader
import app.aether.core.designsystem.component.LocalAetherIconLoader
import app.aether.core.designsystem.effects.AetherTransitions
import app.aether.core.designsystem.effects.LocalCustomWallpaperBitmap
import app.aether.core.designsystem.theme.AetherTheme
import app.aether.core.model.IconCacheKey
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.ThemePolarity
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
 * Configured with launchMode="singleTask" and stateNotNeeded="true" per Launcher3 conventions.
 */
@AndroidEntryPoint
class HomeActivity : ComponentActivity() {

    @Inject
    lateinit var iconEngine: AetherIconEngine

    @Inject
    lateinit var preferencesRepository: PreferencesRepository

    @Inject
    lateinit var wallpaperStorageManager: WallpaperStorageManager

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )

        setContent {
            val prefs by preferencesRepository.preferences.collectAsStateWithLifecycle(
                initialValue = LauncherPreferences(),
            )
            val darkTheme = when (prefs.themePolarity) {
                ThemePolarity.DARK -> true
                ThemePolarity.LIGHT -> false
                ThemePolarity.SYSTEM -> isSystemInDarkTheme()
            }

            var customWallpaperBitmap by remember { mutableStateOf<ImageBitmap?>(null) }
            LaunchedEffect(prefs.customWallpaperPath, prefs.customWallpaperVersion) {
                customWallpaperBitmap = wallpaperStorageManager.loadBitmap(
                    path = prefs.customWallpaperPath,
                    version = prefs.customWallpaperVersion,
                )?.asImageBitmap()
            }

            LaunchedEffect(darkTheme) {
                val style = if (darkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }

            val iconLoader = remember(prefs.iconPackMode, prefs.iconMaskShape) {
                AetherIconLoader { appKey, pkg, activity, userSerial, versionCode, sizePx ->
                    iconEngine.loadIcon(
                        key = IconCacheKey(
                            appKey = appKey,
                            packMode = prefs.iconPackMode,
                            maskShape = prefs.iconMaskShape,
                            sizePx = sizePx,
                            versionCode = versionCode,
                        ),
                        packageName = pkg,
                        activityName = activity,
                        userSerial = userSerial,
                    )?.asImageBitmap()
                }
            }

            val startDest: Any = if (prefs.onboardingCompleted) HomeRoute else OnboardingRoute

            CompositionLocalProvider(
                LocalAetherIconLoader provides iconLoader,
                LocalCustomWallpaperBitmap provides customWallpaperBitmap,
            ) {
                AetherTheme(darkTheme = darkTheme) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = startDest,
                        enterTransition = { AetherTransitions.screenEnter(prefs.reduceAnimations) },
                        exitTransition = { AetherTransitions.screenExit(prefs.reduceAnimations) },
                        popEnterTransition = { AetherTransitions.screenPopEnter(prefs.reduceAnimations) },
                        popExitTransition = { AetherTransitions.screenPopExit(prefs.reduceAnimations) },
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
                            )
                        }
                        composable<WidgetsRoute> { WidgetsScreen() }
                        composable<SettingsRoute> {
                            SettingsScreen(
                                onBack = { navController.popBackStack() },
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
