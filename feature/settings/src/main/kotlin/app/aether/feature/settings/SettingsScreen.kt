package app.aether.feature.settings

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherMotion
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppFontFamily
import app.aether.core.model.WallpaperPresets
import app.aether.core.system.notifications.NotificationBadgeStore

private enum class SettingsPage {
    HUB, HOME_DRAWER, APP_MANAGEMENT, THEME, WALLPAPERS, FONTS, ICONS, EFFECTS, GESTURES, BACKUP, ABOUT, DIAGNOSTICS
}

/**
 * Redesigned Aether Aurora Settings Hub — open atmospheric deep-navy canvas,
 * zero repetitive boxed cards, colorful icon badges, and smooth transitions.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenWidgets: () -> Unit = {},
    appVersion: String = "1.0.0",
    appVersionCode: Int = 4,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var page by remember { mutableStateOf(SettingsPage.HUB) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler(enabled = page != SettingsPage.HUB && state.wallpaperPreview == null) {
        page = if (page == SettingsPage.DIAGNOSTICS) SettingsPage.ABOUT else SettingsPage.HUB
    }

    val reduceAnim = state.prefs.reduceAnimations
    val isDarkBg = MaterialTheme.colorScheme.background == AetherColors.DarkBackground

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (isDarkBg) {
                        listOf(Color(0xFF0C1433), Color(0xFF060A18), Color(0xFF0E0D28))
                    } else {
                        listOf(Color(0xFFECF2FF), Color(0xFFF3F6FF), Color(0xFFEDE9FE))
                    },
                ),
            ),
    ) {
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                if (reduceAnim) fadeIn(tween(0)) togetherWith fadeOut(tween(0))
                else fadeIn(tween(AetherMotion.SURFACE_ENTER_MS)) togetherWith
                    fadeOut(tween(AetherMotion.SURFACE_EXIT_MS))
            },
            label = "settings_page",
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) { activePage ->
            when (activePage) {
                SettingsPage.HOME_DRAWER -> HomeDrawerSettingsPane(state, viewModel, onBack = { page = SettingsPage.HUB })
                SettingsPage.APP_MANAGEMENT -> AppManagementPane(state, viewModel, onBack = { page = SettingsPage.HUB })
                SettingsPage.THEME -> ThemePickerPane(state, viewModel, onBack = { page = SettingsPage.HUB })
                SettingsPage.WALLPAPERS -> WallpaperCustomizerPane(state, viewModel, onBack = { page = SettingsPage.HUB })
                SettingsPage.FONTS -> FontPickerPane(state, viewModel, onBack = { page = SettingsPage.HUB })
                SettingsPage.ICONS -> IconsCustomizerPane(state, viewModel, onBack = { page = SettingsPage.HUB })
                SettingsPage.EFFECTS -> VisualEffectsPane(state, viewModel, onBack = { page = SettingsPage.HUB })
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

                    val appearanceKeywords = "home drawer clock stacked minimal inline grid list columns sort folders spacing labels theme color accent palette aurora cyan violet lavender wallpaper wallpapers gallery blur dim opacity recent library jpg png webp crop font fonts typography weight ttf otf google fontshare icons pack override shape label effects stars twinkle glow"
                    val homeKeywords = "home widgets focus timer calendar favorites hidden restore rename labels icons animation reduce search ranking"
                    val interactionKeywords = "gestures swipe double tap long press two finger quick settings notification dots"
                    val systemKeywords = "backup restore export import about licenses version"

                    val wallpaperLabel = when (state.prefs.wallpaperId) {
                        WallpaperPresets.GALLERY -> "Gallery"
                        WallpaperPresets.AURORA_NEBULA -> "Aurora Nebula"
                        WallpaperPresets.MIDNIGHT_IRIS -> "Midnight Iris"
                        WallpaperPresets.ELECTRIC_HORIZON -> "Electric Horizon"
                        WallpaperPresets.SOLID -> "Solid"
                        else -> "Obsidian Ridge"
                    }
                    val fontLabel = if (state.prefs.fontFamily == AppFontFamily.CUSTOM) {
                        state.prefs.customFontName ?: "Custom Font"
                    } else state.prefs.fontFamily.displayName
                    val activeEffectsCount = listOf(
                        state.prefs.starParticlesEnabled,
                        state.prefs.twinkleEnabled,
                        state.prefs.glowEffectsEnabled,
                        state.prefs.clockAnimationsEnabled,
                        state.prefs.listAnimationsEnabled,
                        state.prefs.ambientBackgroundEffectsEnabled,
                    ).count { it }
                    val hiddenCount = remember(state.allApps) { state.allApps.count { it.isHidden } }

                    Column(modifier = Modifier.fillMaxSize()) {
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
                        ) {
                            Spacer(modifier = Modifier.height(4.dp))
                            AetherSearchPill(
                                placeholder = "Search settings…",
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                onClear = { searchQuery = "" },
                            )
                            Spacer(modifier = Modifier.height(18.dp))

                            if (q.isEmpty() || appearanceKeywords.contains(q)) {
                                AetherSectionHeader(title = "Personalize")
                                AetherSettingsRow(
                                    title = "Home & Drawer",
                                    subtitle = "${state.prefs.homeClockStyle.label} clock · ${state.prefs.drawerLayoutMode.label} drawer · ${state.prefs.folderStyle.label} folders",
                                    leadingIconRes = DsR.drawable.ic_aether_apps,
                                    leadingTint = AetherThemeTokens.colors.accent,
                                    onClick = { page = SettingsPage.HOME_DRAWER },
                                )
                                AetherHairlineDivider()
                                AetherSettingsRow(
                                    title = "Wallpapers & Appearance",
                                    subtitle = "Home: $wallpaperLabel · ${state.wallpaperLibrary.size} saved · blur & colors",
                                    leadingIconRes = DsR.drawable.ic_aether_apps,
                                    leadingTint = AetherThemeTokens.colors.cyan,
                                    onClick = { page = SettingsPage.WALLPAPERS },
                                )
                                AetherHairlineDivider()
                                AetherSettingsRow(
                                    title = "Fonts & Typography",
                                    subtitle = "$fontLabel · ${state.prefs.fontWeight.label} · Download & import",
                                    leadingIconRes = DsR.drawable.ic_aether_edit,
                                    leadingTint = AetherThemeTokens.colors.lavender,
                                    onClick = { page = SettingsPage.FONTS },
                                )
                                AetherHairlineDivider()
                                AetherSettingsRow(
                                    title = "Icons & Packs",
                                    subtitle = "${state.prefs.iconMaskShape.name.lowercase().replaceFirstChar { it.uppercase() }} · ${state.installedIconPacks.size} packs · ${state.prefs.iconOverrides.size} overrides",
                                    leadingIconRes = DsR.drawable.ic_aether_apps,
                                    leadingTint = AetherThemeTokens.colors.violet,
                                    onClick = { page = SettingsPage.ICONS },
                                )
                                AetherHairlineDivider()
                                AetherSettingsRow(
                                    title = "Theme & Colors",
                                    subtitle = "${if (state.prefs.useWallpaperAccent) "Wallpaper Match" else state.prefs.accentPalette.displayName} · ${state.prefs.themePolarity.name.lowercase().replaceFirstChar { it.uppercase() }}",
                                    leadingIconRes = DsR.drawable.ic_aether_settings,
                                    leadingTint = AetherThemeTokens.colors.accent,
                                    onClick = { page = SettingsPage.THEME },
                                )
                                AetherHairlineDivider()
                                AetherSettingsRow(
                                    title = "Visual Effects",
                                    subtitle = "$activeEffectsCount independent effects active",
                                    leadingIconRes = DsR.drawable.ic_aether_settings,
                                    leadingTint = AetherThemeTokens.colors.indigo,
                                    onClick = { page = SettingsPage.EFFECTS },
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                            }

                            if (q.isEmpty() || homeKeywords.contains(q)) {
                                AetherSectionHeader(title = "Experience")
                                AetherSettingsRow(
                                    title = "App Management",
                                    subtitle = "$hiddenCount hidden · manage labels, favorites & restore",
                                    leadingIconRes = DsR.drawable.ic_aether_eye_off,
                                    leadingTint = AetherThemeTokens.colors.lavender,
                                    onClick = { page = SettingsPage.APP_MANAGEMENT },
                                )
                                AetherHairlineDivider()
                                AetherSettingsRow(
                                    title = "Widgets Hub",
                                    subtitle = "Device pulse, focus timer & mini calendar",
                                    leadingIconRes = DsR.drawable.ic_aether_folder,
                                    leadingTint = AetherThemeTokens.colors.cyan,
                                    onClick = onOpenWidgets,
                                )
                                AetherHairlineDivider()
                                AetherSettingsRow(
                                    title = "Reduce animations",
                                    subtitle = "Instant crisp transitions across screens.",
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
                                    subtitle = "Boost frequent apps offline.",
                                    trailingContent = {
                                        AetherSwitch(
                                            checked = state.prefs.searchHistoryBoost,
                                            onCheckedChange = viewModel::setSearchHistoryBoost,
                                        )
                                    },
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                            }

                            if (q.isEmpty() || interactionKeywords.contains(q)) {
                                AetherSectionHeader(title = "Interaction")
                                AetherSettingsRow(
                                    title = "Gestures & Shortcuts",
                                    subtitle = "${state.gestures.size} triggers configured",
                                    leadingIconRes = DsR.drawable.ic_aether_edit,
                                    leadingTint = AetherThemeTokens.colors.accent,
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
                                Spacer(modifier = Modifier.height(18.dp))
                            }

                            if (q.isEmpty() || systemKeywords.contains(q)) {
                                AetherSectionHeader(title = "System")
                                AetherSettingsRow(
                                    title = "Backup & Restore",
                                    subtitle = "Local versioned JSON snapshot",
                                    leadingIconRes = DsR.drawable.ic_aether_folder,
                                    leadingTint = AetherThemeTokens.colors.lavender,
                                    onClick = { page = SettingsPage.BACKUP },
                                )
                                AetherHairlineDivider()
                                AetherSettingsRow(
                                    title = "About Aether",
                                    subtitle = "Version, licenses & privacy pledge",
                                    leadingIconRes = DsR.drawable.ic_aether_lock,
                                    leadingTint = AetherThemeTokens.colors.cyan,
                                    onClick = { page = SettingsPage.ABOUT },
                                )
                                Spacer(modifier = Modifier.height(22.dp))
                            }

                            Text(
                                text = "Offline-first · Zero tracking · Network used only for font downloads",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherThemeTokens.colors.disabledContent,
                                modifier = Modifier.padding(bottom = 28.dp, start = 4.dp),
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.wallpaperPreview != null,
            enter = if (reduceAnim) fadeIn(tween(0))
            else fadeIn(tween(200)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220)),
            exit = if (reduceAnim) fadeOut(tween(0))
            else fadeOut(tween(160)) + scaleOut(targetScale = 0.97f, animationSpec = tween(160)),
            modifier = Modifier.fillMaxSize(),
        ) {
            state.wallpaperPreview?.let { session ->
                FullScreenWallpaperPreview(
                    session = session,
                    prefs = state.prefs,
                    onApply = { applyTarget, mode, zoom, ox, oy, alpha, tone, blurDp, opacity, vignette, shadow ->
                        viewModel.applyWallpaperPreview(
                            applyTarget = applyTarget,
                            scaleMode = mode,
                            zoom = zoom,
                            offsetX = ox,
                            offsetY = oy,
                            scrimAlpha = alpha,
                            scrimTone = tone,
                            blurDp = blurDp,
                            opacity = opacity,
                            gradientVignetteEnabled = vignette,
                            textShadowEnabled = shadow,
                        )
                    },
                    onCancel = viewModel::cancelWallpaperPreview,
                )
            }
        }
    }
}
