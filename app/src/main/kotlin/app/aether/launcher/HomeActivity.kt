package app.aether.launcher

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.aether.core.data.PreferencesRepository
import app.aether.core.designsystem.component.AetherIconLoader
import app.aether.core.designsystem.component.LocalAetherIconLoader
import app.aether.core.designsystem.theme.AetherMotion
import app.aether.core.designsystem.theme.AetherTheme
import app.aether.core.model.IconCacheKey
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.ThemePolarity
import app.aether.core.system.icons.AetherIconEngine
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

            CompositionLocalProvider(LocalAetherIconLoader provides iconLoader) {
                AetherTheme(darkTheme = darkTheme) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = startDest,
                        enterTransition = {
                            if (prefs.reduceAnimations) EnterTransition.None
                            else fadeIn(tween(AetherMotion.SURFACE_ENTER_MS)) +
                                slideInVertically(
                                    tween(AetherMotion.SURFACE_ENTER_MS, easing = AetherMotion.SurfaceEnterEasing),
                                ) { it / 10 }
                        },
                        exitTransition = {
                            if (prefs.reduceAnimations) ExitTransition.None
                            else fadeOut(tween(AetherMotion.SURFACE_EXIT_MS))
                        },
                        popEnterTransition = {
                            if (prefs.reduceAnimations) EnterTransition.None
                            else fadeIn(tween(AetherMotion.STATE_CHANGE_MS))
                        },
                        popExitTransition = {
                            if (prefs.reduceAnimations) ExitTransition.None
                            else fadeOut(tween(AetherMotion.SURFACE_EXIT_MS)) +
                                slideOutVertically(
                                    tween(AetherMotion.SURFACE_EXIT_MS, easing = AetherMotion.SurfaceExitEasing),
                                ) { it / 10 }
                        },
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
