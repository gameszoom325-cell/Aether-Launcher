package app.aether.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherCard
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.system.notifications.NotificationBadgeStore

private enum class SettingsPage {
    HUB, THEME, WALLPAPER, GESTURES, BACKUP, ABOUT, DIAGNOSTICS
}

/**
 * Complete Settings Hub matching Stitch `settings` and its linked sub-screens.
 * Debug Diagnostics are hidden by default and unlocked by tapping Version 7 times in About.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    appVersion: String = "0.1.1",
    appVersionCode: Int = 2,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var page by remember { mutableStateOf(SettingsPage.HUB) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = page != SettingsPage.HUB) {
        page = if (page == SettingsPage.DIAGNOSTICS) SettingsPage.ABOUT else SettingsPage.HUB
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        when (page) {
            SettingsPage.THEME -> ThemePickerPane(state, viewModel, onBack = { page = SettingsPage.HUB })
            SettingsPage.WALLPAPER -> WallpaperCustomizerPane(state, viewModel, onBack = { page = SettingsPage.HUB })
            SettingsPage.GESTURES -> GestureSettingsPane(state, viewModel, onBack = { page = SettingsPage.HUB })
            SettingsPage.BACKUP -> BackupRestorePane(state, appVersion, viewModel, onBack = { page = SettingsPage.HUB })
            SettingsPage.ABOUT -> AboutPane(
                state = state,
                appVersion = appVersion,
                appVersionCode = appVersionCode,
                viewModel = viewModel,
                onBack = { page = SettingsPage.HUB },
                onOpenDiagnostics = { page = SettingsPage.DIAGNOSTICS },
            )
            SettingsPage.DIAGNOSTICS -> DebugDiagnosticsPane(state, viewModel, onBack = { page = SettingsPage.ABOUT })
            SettingsPage.HUB -> {
                val notifGranted = remember { NotificationBadgeStore.isAccessGranted(context) }
                val q = searchQuery.trim().lowercase()
                val appearanceKeywords = "theme polarity accent wallpaper gallery crop scale position scrim effects stars twinkle glow clock animations appearance icon"

                AetherTopBar(
                    title = "Settings",
                    onBack = onBack,
                    trailingMono = "v$appVersion",
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = AetherSpacing.PageMargin),
                    verticalArrangement = Arrangement.spacedBy(AetherSpacing.SmMd),
                ) {
                    AetherSearchPill(
                        placeholder = "Search settings…",
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        onClear = { searchQuery = "" },
                    )

                    if (q.isEmpty() || appearanceKeywords.contains(q)) {
                        val wallpaperLabel = when (state.prefs.wallpaperId) {
                            "gallery" -> "Gallery photo"
                            "monochrome_horizon" -> "Monochrome Horizon"
                            "deep_void" -> "Deep Void"
                            "solid" -> "Solid"
                            else -> "Default"
                        }
                        AetherSectionHeader(title = "Appearance")
                        AetherCard {
                            AetherSettingsRow(
                                title = "Theme & Polarity",
                                subtitle = "${state.prefs.surfaceTheme.name.replace('_', ' ')} · ${state.prefs.themePolarity.name}",
                                leadingIconRes = DsR.drawable.ic_aether_settings,
                                onClick = { page = SettingsPage.THEME },
                            )
                            AetherHairlineDivider()
                            AetherSettingsRow(
                                title = "Wallpaper & Effects",
                                subtitle = "$wallpaperLabel · ${(state.prefs.scrimAlpha * 100).toInt()}% scrim",
                                leadingIconRes = DsR.drawable.ic_aether_apps,
                                onClick = { page = SettingsPage.WALLPAPER },
                            )
                        }
                    }

                    if (q.isEmpty() || q in "home favorites icons animation search ranking") {
                        AetherSectionHeader(title = "Home & Search")
                        AetherCard {
                            AetherSettingsRow(
                                title = "Show icons on home",
                                subtitle = "Toggle minimalist text-only or monochrome icons.",
                                trailingContent = {
                                    AetherSwitch(
                                        checked = state.prefs.showIconsOnHome,
                                        onCheckedChange = viewModel::setShowIconsOnHome,
                                    )
                                },
                            )
                            AetherHairlineDivider()
                            AetherSettingsRow(
                                title = "Reduce animations",
                                subtitle = "Prefer crisp instant transitions.",
                                trailingContent = {
                                    AetherSwitch(
                                        checked = state.prefs.reduceAnimations,
                                        onCheckedChange = viewModel::setReduceAnimations,
                                    )
                                },
                            )
                            AetherHairlineDivider()
                            AetherSettingsRow(
                                title = "Usage-based search ranking",
                                subtitle = "Boost frequently launched apps offline.",
                                trailingContent = {
                                    AetherSwitch(
                                        checked = state.prefs.searchHistoryBoost,
                                        onCheckedChange = viewModel::setSearchHistoryBoost,
                                    )
                                },
                            )
                        }
                    }

                    if (q.isEmpty() || q in "gestures swipe double tap notification dots") {
                        AetherSectionHeader(title = "Interaction & Notifications")
                        AetherCard {
                            AetherSettingsRow(
                                title = "Gestures & Shortcuts",
                                subtitle = "${state.gestures.size} triggers configured",
                                leadingIconRes = DsR.drawable.ic_aether_edit,
                                onClick = { page = SettingsPage.GESTURES },
                            )
                            AetherHairlineDivider()
                            AetherSettingsRow(
                                title = "Notification Dots",
                                subtitle = if (notifGranted) "Listener active · in-memory only" else "Optional · tap to grant access",
                                onClick = {
                                    context.startActivity(NotificationBadgeStore.createAccessSettingsIntent())
                                },
                                trailingContent = {
                                    AetherSwitch(
                                        checked = state.prefs.notificationDotsEnabled,
                                        onCheckedChange = viewModel::setNotificationDotsEnabled,
                                    )
                                },
                            )
                        }
                    }

                    if (q.isEmpty() || q in "backup restore export import about licenses version") {
                        AetherSectionHeader(title = "System")
                        AetherCard {
                            AetherSettingsRow(
                                title = "Backup & Restore",
                                subtitle = "Local versioned JSON snapshot",
                                leadingIconRes = DsR.drawable.ic_aether_folder,
                                onClick = { page = SettingsPage.BACKUP },
                            )
                            AetherHairlineDivider()
                            AetherSettingsRow(
                                title = "About Aether",
                                subtitle = "Version, licenses & privacy pledge",
                                leadingIconRes = DsR.drawable.ic_aether_lock,
                                onClick = { page = SettingsPage.ABOUT },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(AetherSpacing.Md))
                    Text(
                        text = "Offline-first · Zero tracking · Zero INTERNET permission",
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherThemeTokens.colors.disabledContent,
                        modifier = Modifier.padding(bottom = AetherSpacing.Lg),
                    )
                }
            }
        }
    }
}
