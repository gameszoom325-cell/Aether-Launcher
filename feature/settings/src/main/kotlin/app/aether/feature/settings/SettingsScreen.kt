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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherDialog
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.effects.AetherTransitions
import app.aether.core.designsystem.effects.LocalAetherAnimationScale
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppFontFamily
import app.aether.core.model.GestureActionType
import app.aether.core.model.WallpaperPresets
import app.aether.core.system.notifications.NotificationBadgeStore
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private enum class SettingsPage {
    HUB, APPEARANCE, HOME_DRAWER, APP_MANAGEMENT, THEME, WALLPAPERS, FONTS, ICONS, EFFECTS, GESTURES, BACKUP, ABOUT, DIAGNOSTICS
}

/**
 * Handcrafted "Aether System" Settings Hub matching the Stitch Swiss OLED reference:
 * editorial masthead, inline live typography/icon/OLED previews, crisp 1px hairlines,
 * zero rainbow icon pills or nested card boxes.
 */
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onOpenWidgets: () -> Unit = {},
    appVersion: String = "2.1.0",
    appVersionCode: Int = 6,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var page by rememberSaveable { mutableStateOf(SettingsPage.HUB) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showNotifDisclosure by remember { mutableStateOf(false) }
    var notifGranted by remember(context) { mutableStateOf(NotificationBadgeStore.isAccessGranted(context)) }
    // Hoisted outside AnimatedContent so returning from any sub-page restores exact scroll position.
    val hubScrollState = rememberScrollState()

    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifGranted = NotificationBadgeStore.isAccessGranted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(
        enabled = showNotifDisclosure || ((page != SettingsPage.HUB || searchQuery.isNotEmpty()) && state.wallpaperPreview == null),
    ) {
        when {
            showNotifDisclosure -> showNotifDisclosure = false
            page == SettingsPage.DIAGNOSTICS -> page = SettingsPage.ABOUT
            page != SettingsPage.HUB -> page = SettingsPage.HUB
            searchQuery.isNotEmpty() -> searchQuery = ""
        }
    }

    val animationScale = LocalAetherAnimationScale.current
    val effectiveReduceAnim = state.prefs.reduceAnimations || animationScale <= 0f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        AnimatedContent(
            targetState = page,
            transitionSpec = {
                val forward = targetState.ordinal >= initialState.ordinal
                AetherTransitions.subPageEnter(animationScale, forward) togetherWith
                    AetherTransitions.subPageExit(animationScale, forward)
            },
            label = "settings_page",
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding(),
        ) { activePage ->
            when (activePage) {
                SettingsPage.APPEARANCE -> AppearanceStudioPane(
                    state = state,
                    viewModel = viewModel,
                    onBack = { page = SettingsPage.HUB },
                    onOpenFontsStudio = { page = SettingsPage.FONTS },
                    onOpenIconPacks = { page = SettingsPage.ICONS },
                )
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
                    val q = searchQuery.trim().lowercase()
                    val previewClock = remember { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }

                    val wallpaperLabel = when (state.prefs.wallpaperId) {
                        WallpaperPresets.GALLERY -> "Gallery"
                        WallpaperPresets.SOLID -> "Pure OLED"
                        WallpaperPresets.AURORA_NEBULA -> "Nebula"
                        WallpaperPresets.MIDNIGHT_IRIS -> "Iris"
                        WallpaperPresets.ELECTRIC_HORIZON -> "Horizon"
                        else -> "Ridge"
                    }
                    val fontLabel = if (state.prefs.fontFamily == AppFontFamily.CUSTOM) {
                        state.prefs.customFontName ?: "Custom Font"
                    } else state.prefs.fontFamily.displayName
                    val hiddenCount = remember(state.allApps) { state.allApps.count { it.isHidden } }
                    val activeGestureCount = state.gestures.count { it.actionType != GestureActionType.NONE }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Top bar: ← Home      v2.0.0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AetherSpacing.PageMargin, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable(role = Role.Button, onClick = onBack)
                                    .padding(end = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    painter = painterResource(DsR.drawable.ic_aether_back),
                                    contentDescription = "Back to home",
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Home",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "Aether v$appVersion",
                                style = AetherThemeTokens.extraTypography.monoSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(hubScrollState)
                                .padding(horizontal = 24.dp),
                        ) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Aether System",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 32.sp,
                                    lineHeight = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-1.0).sp,
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Direct visual controls for typography, surfaces, and focus.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            AetherSearchPill(
                                placeholder = "Search settings…",
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                onClear = { searchQuery = "" },
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            // 0. Unified Appearance Studio (Icon Style, Shape, Size, Spacing, Fonts, Clock, Labels & Live Preview)
                            if (q.isEmpty() || "appearance style shape font icon clock label preview reset".contains(q)) {
                                EditorialSettingsSection(
                                    title = "Appearance",
                                    trailingMono = "${state.prefs.iconPackMode.label} · ${state.prefs.iconMaskShape.label}",
                                    description = "Live monochrome preview for icon styles, shapes, spacing, font roles, weight, and clock typography.",
                                    onClick = { page = SettingsPage.APPEARANCE },
                                )
                                AetherHairlineDivider()
                            }

                            // 1. Typography (with live inline clock preview)
                            if (q.isEmpty() || "typography fonts weight ttf otf google fontshare".contains(q)) {
                                EditorialSettingsSection(
                                    title = "Typography",
                                    trailingMono = "$fontLabel · ${state.prefs.fontWeight.weightValue}",
                                    description = "Adjust variable weight, optical scale, bundled Google Fonts, and custom TTF/OTF imports.",
                                    onClick = { page = SettingsPage.FONTS },
                                    preview = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = previewClock,
                                                style = AetherThemeTokens.extraTypography.clockDisplayHero.copy(
                                                    fontSize = 28.sp,
                                                    lineHeight = 32.sp,
                                                ),
                                                color = MaterialTheme.colorScheme.onBackground,
                                            )
                                            Text(
                                                text = if (state.prefs.fontApplyScope.name == "ALL") "Global typeface" else "Clock only",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    },
                                )
                                AetherHairlineDivider()
                            }

                            // 2. Iconography (with monochrome stroke strip preview)
                            if (q.isEmpty() || "iconography icons pack override shape label".contains(q)) {
                                EditorialSettingsSection(
                                    title = "Iconography",
                                    trailingMono = state.prefs.iconMaskShape.name.lowercase().replaceFirstChar { it.uppercase() },
                                    description = "Unified 1.75px stroke icons, external icon packs, and per-app overrides.",
                                    onClick = { page = SettingsPage.ICONS },
                                    preview = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                                listOf(
                                                    DsR.drawable.ic_aether_search,
                                                    DsR.drawable.ic_aether_folder,
                                                    DsR.drawable.ic_aether_compass,
                                                    DsR.drawable.ic_aether_clock,
                                                ).forEach { res ->
                                                    Icon(
                                                        painter = painterResource(res),
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.onSurface,
                                                        modifier = Modifier.size(19.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "${state.installedIconPacks.size} packs · ${state.prefs.iconOverrides.size} overrides",
                                                style = AetherThemeTokens.extraTypography.monoSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    },
                                )
                                AetherHairlineDivider()
                            }

                            // 3. Wallpaper & OLED (with 3 surface swatches)
                            if (q.isEmpty() || "wallpaper oled gallery blur dim opacity surface crop".contains(q)) {
                                EditorialSettingsSection(
                                    title = "Wallpaper & OLED",
                                    trailingMono = if (state.prefs.wallpaperId == WallpaperPresets.SOLID) "Pure OLED" else "${(state.prefs.scrimAlpha * 100).toInt()}% Dim",
                                    description = "Independent Home and Drawer wallpapers, gallery imports, dimming, and optical blur.",
                                    onClick = { page = SettingsPage.WALLPAPERS },
                                    preview = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                listOf(Color(0xFF000000), Color(0xFF141414), Color(0xFF262626)).forEach { swatch ->
                                                    Box(
                                                        modifier = Modifier
                                                            .size(30.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .background(swatch)
                                                            .border(1.dp, AetherThemeTokens.colors.divider, RoundedCornerShape(8.dp)),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "$wallpaperLabel · ${state.wallpaperLibrary.size} saved",
                                                style = AetherThemeTokens.extraTypography.monoSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    },
                                )
                                AetherHairlineDivider()
                            }

                            // 4. Widgets & Canvas
                            if (q.isEmpty() || "widgets canvas timer calendar pulse".contains(q)) {
                                EditorialSettingsSection(
                                    title = "Widgets & Canvas",
                                    trailingMono = state.prefs.homeWidgetPosition.label,
                                    description = "Live device pulse, focus countdown timer, and minimal calendar.",
                                    onClick = onOpenWidgets,
                                )
                                AetherHairlineDivider()
                            }

                            // 5. Home & Drawer
                            if (q.isEmpty() || "home drawer clock grid list columns sort categories spacing labels folders".contains(q)) {
                                EditorialSettingsSection(
                                    title = "Home & Drawer",
                                    trailingMono = state.prefs.drawerSortMode.label,
                                    description = "Clock styles, grid columns, text size, section spacing, categories, and folder previews.",
                                    onClick = { page = SettingsPage.HOME_DRAWER },
                                )
                                AetherHairlineDivider()
                            }

                            // 6. Theme & Colors
                            if (q.isEmpty() || "theme colors dark light system cobalt monochrome accent".contains(q)) {
                                EditorialSettingsSection(
                                    title = "Theme & Accent",
                                    trailingMono = state.prefs.themePolarity.name.lowercase().replaceFirstChar { it.uppercase() },
                                    description = "OLED Dark, Swiss Paper Light, and restrained single-accent palettes.",
                                    onClick = { page = SettingsPage.THEME },
                                )
                                AetherHairlineDivider()
                            }

                            // 7. Gestures & Interaction
                            if (q.isEmpty() || "gestures swipe double tap long press pinch motion animation haptic".contains(q)) {
                                EditorialSettingsSection(
                                    title = "Gestures & Interaction",
                                    trailingMono = if (!state.prefs.gesturesEnabled) "Paused" else "$activeGestureCount active",
                                    description = "8 configurable home gestures, edge-safe guards, animation intensity, and haptics.",
                                    onClick = { page = SettingsPage.GESTURES },
                                )
                                AetherHairlineDivider()
                            }

                            // 8. Visual Effects
                            if (q.isEmpty() || "effects stars twinkle glow shadow ambient".contains(q)) {
                                EditorialSettingsSection(
                                    title = "Visual Effects",
                                    trailingMono = "Optional",
                                    description = "Independent ambient washes, clock animations, and particle toggles.",
                                    onClick = { page = SettingsPage.EFFECTS },
                                )
                                AetherHairlineDivider()
                            }

                            // 9. App Management
                            if (q.isEmpty() || "app management hidden vault favorites custom order rename info uninstall".contains(q)) {
                                EditorialSettingsSection(
                                    title = "App Management",
                                    trailingMono = "$hiddenCount hidden",
                                    description = "Hidden vault, home & drawer favorite ordering, custom drawer order, labels, and app info.",
                                    onClick = { page = SettingsPage.APP_MANAGEMENT },
                                )
                                AetherHairlineDivider()
                            }

                            // 10. System & Privacy controls
                            if (q.isEmpty() || "notification dots search ranking backup restore about".contains(q)) {
                                AetherSettingsRow(
                                    title = "Notification dots",
                                    subtitle = if (notifGranted) "Active · in-memory only" else "Optional · tap to grant access",
                                    onClick = { showNotifDisclosure = true },
                                    trailingContent = {
                                        AetherSwitch(
                                            checked = state.prefs.notificationDotsEnabled,
                                            onCheckedChange = viewModel::setNotificationDotsEnabled,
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
                                AetherHairlineDivider()
                                AetherSettingsRow(
                                    title = "Backup & Restore",
                                    subtitle = "Validated local JSON snapshot.",
                                    onClick = { page = SettingsPage.BACKUP },
                                )
                                AetherHairlineDivider()
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                        }

                        // Clean footer bar matching Stitch reference: Hidden Vault (N)    About Aether
                        AetherHairlineDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 24.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable(role = Role.Button) { page = SettingsPage.APP_MANAGEMENT }
                                    .padding(end = 12.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Text(
                                    text = "Hidden Vault ($hiddenCount)",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clickable(role = Role.Button) { page = SettingsPage.ABOUT }
                                    .padding(start = 12.dp),
                                contentAlignment = Alignment.CenterEnd,
                            ) {
                                Text(
                                    text = "About Aether",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.wallpaperPreview != null,
            enter = if (effectiveReduceAnim) fadeIn(tween(0))
            else fadeIn(tween(AetherTransitions.scaledMs(200, animationScale))) +
                scaleIn(initialScale = 0.96f, animationSpec = tween(AetherTransitions.scaledMs(220, animationScale))),
            exit = if (effectiveReduceAnim) fadeOut(tween(0))
            else fadeOut(tween(AetherTransitions.scaledMs(160, animationScale))) +
                scaleOut(targetScale = 0.97f, animationSpec = tween(AetherTransitions.scaledMs(160, animationScale))),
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

        if (showNotifDisclosure) {
            AetherDialog(
                title = "Notification access",
                body = "Notification dots are completely optional. If enabled, Aether reads only the count of active notifications per app to draw a dot on Home. Message text is never read, saved to disk, or sent off your device.",
                confirmText = "Open settings",
                dismissText = "Not now",
                onConfirm = {
                    showNotifDisclosure = false
                    runCatching { context.startActivity(NotificationBadgeStore.createAccessSettingsIntent()) }
                },
                onDismiss = { showNotifDisclosure = false },
            )
        }
    }
}

@Composable
private fun EditorialSettingsSection(
    title: String,
    trailingMono: String,
    description: String,
    onClick: () -> Unit,
    preview: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = (-0.3).sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = trailingMono,
                style = AetherThemeTokens.extraTypography.monoSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (preview != null) {
            Spacer(modifier = Modifier.height(4.dp))
            preview()
        }
    }
}
