package app.aether.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.aether.core.designsystem.theme.AetherTheme
import app.aether.feature.drawer.AppDrawerScreen
import app.aether.feature.home.HomeScreen
import app.aether.feature.onboarding.OnboardingScreen
import app.aether.feature.search.SearchScreen
import app.aether.feature.settings.SettingsScreen
import app.aether.feature.widgets.WidgetsScreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.Serializable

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

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            AetherTheme(darkTheme = true) {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = HomeRoute,
                ) {
                    composable<HomeRoute> { HomeScreen() }
                    composable<OnboardingRoute> { OnboardingScreen() }
                    composable<DrawerRoute> { AppDrawerScreen() }
                    composable<SearchRoute> { SearchScreen() }
                    composable<WidgetsRoute> { WidgetsScreen() }
                    composable<SettingsRoute> { SettingsScreen() }
                }
            }
        }
    }
}
