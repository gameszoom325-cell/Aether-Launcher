package app.aether.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed as gridItemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherAppTile
import app.aether.core.designsystem.component.AetherBottomSheetCard
import app.aether.core.designsystem.component.AetherFavoriteAppRow
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherIconTile
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.effects.AetherAmbientEffectsOverlay
import app.aether.core.designsystem.effects.AetherClockDisplay
import app.aether.core.designsystem.effects.AetherTransitions
import app.aether.core.designsystem.effects.ClockStyleOption
import app.aether.core.designsystem.effects.LocalCustomWallpaperBitmap
import app.aether.core.designsystem.effects.ScrimToneOption
import app.aether.core.designsystem.effects.VisualEffectsConfig
import app.aether.core.designsystem.effects.WallpaperLayer
import app.aether.core.designsystem.effects.WallpaperLayerConfig
import app.aether.core.designsystem.effects.WallpaperScaleOption
import app.aether.core.designsystem.effects.rememberEffectiveDarkBackdrop
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry
import app.aether.core.model.FolderIconPreviewMode
import app.aether.core.model.FolderInfo
import app.aether.core.model.FolderStyle
import app.aether.core.model.GestureActionType
import app.aether.core.model.GestureTrigger
import app.aether.core.model.HomeClockStyle
import app.aether.core.model.HomeDateFormat
import app.aether.core.model.HomeLayoutMode
import app.aether.core.model.HomeWidgetPosition
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
import java.time.format.DateTimeFormatter
import java.util.Locale

private val HOUR_FMT = DateTimeFormatter.ofPattern("HH", Locale.getDefault())
private val MIN_FMT = DateTimeFormatter.ofPattern("mm", Locale.getDefault())
private val DATE_FMT_SHORT = DateTimeFormatter.ofPattern("EEE · MMM d", Locale.getDefault())
private val DATE_FMT_FULL = DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
private val DATE_FMT_NUMERIC = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault())

/**
 * Phase 3 Aether Aurora Home Screen:
 * - Selectable clock styles (Inline / Stacked / Minimal)
 * - Customizable List or 3–5 column Grid layout with icon size, spacing & label toggles
 * - Real configurable gestures (swipe up/down/right, double tap, pinch in) with system-edge safety
 * - Direct Add Shortcut, Reorder, Folder appearance styles, Hide, App Info & Uninstall
 * - Preserves every Phase 1 performance optimization
 */
@Composable
fun HomeScreen(
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenWidgets: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.prefs
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val customWallpaperBitmap = LocalCustomWallpaperBitmap.current

    val isDarkTheme = when (prefs.themePolarity) {
        ThemePolarity.DARK -> true
        ThemePolarity.LIGHT -> false
        ThemePolarity.SYSTEM -> isSystemInDarkTheme()
    }
    val scrimToneOption = when (prefs.scrimTone) {
        WallpaperScrimTone.AUTO -> ScrimToneOption.AUTO
        WallpaperScrimTone.DARK -> ScrimToneOption.DARK
        WallpaperScrimTone.LIGHT -> ScrimToneOption.LIGHT
    }
    val scaleOption = when (prefs.wallpaperScaleMode) {
        WallpaperScaleMode.CROP -> WallpaperScaleOption.CROP
        WallpaperScaleMode.FIT -> WallpaperScaleOption.FIT
        WallpaperScaleMode.FILL_WIDTH -> WallpaperScaleOption.FILL_WIDTH
    }
    val clockStyleOption = when (prefs.homeClockStyle) {
        HomeClockStyle.INLINE -> ClockStyleOption.INLINE
        HomeClockStyle.STACKED -> ClockStyleOption.STACKED
        HomeClockStyle.MINIMAL -> ClockStyleOption.MINIMAL
    }

    val isDarkBackdrop = rememberEffectiveDarkBackdrop(scrimToneOption, isDarkTheme)

    val primaryInk = if (isDarkBackdrop) Color(0xFFF4F7FF) else Color(0xFF0B1229)
    val secondaryInk = if (isDarkBackdrop) Color(0xFFC4B5FD) else Color(0xFF42517A)
    val chipSurface = if (isDarkBackdrop) {
        Color(0xFF0F1633).copy(alpha = 0.62f)
    } else {
        Color.White.copy(alpha = 0.72f)
    }
    val labelShadow = remember(prefs.textShadowEnabled, prefs.wallpaperId, isDarkBackdrop) {
        if (prefs.textShadowEnabled && prefs.wallpaperId != "solid") {
            Shadow(
                color = if (isDarkBackdrop) Color(0xFF02040E).copy(alpha = 0.62f) else Color.White.copy(alpha = 0.72f),
                offset = Offset(0f, 2f),
                blurRadius = 12f,
            )
        } else {
            null
        }
    }

    val folderShape = remember(prefs.folderStyle) {
        when (prefs.folderStyle) {
            FolderStyle.SQUIRCLE -> RoundedCornerShape(14.dp)
            FolderStyle.PILL -> CircleShape
            FolderStyle.MINIMAL -> RectangleShape
        }
    }
    val iconSize = prefs.homeIconSizeDp.dp
    val rowSpacing = prefs.homeRowSpacingDp.dp

    val wallpaperConfig = remember(
        prefs.wallpaperId,
        customWallpaperBitmap,
        scaleOption,
        prefs.wallpaperZoom,
        prefs.wallpaperOffsetX,
        prefs.wallpaperOffsetY,
        prefs.scrimAlpha,
        scrimToneOption,
        prefs.gradientVignetteEnabled,
        prefs.wallpaperBlurDp,
        prefs.wallpaperOpacity,
    ) {
        WallpaperLayerConfig(
            wallpaperId = prefs.wallpaperId,
            customBitmap = customWallpaperBitmap,
            scaleMode = scaleOption,
            zoom = prefs.wallpaperZoom,
            offsetX = prefs.wallpaperOffsetX,
            offsetY = prefs.wallpaperOffsetY,
            scrimAlpha = prefs.scrimAlpha,
            scrimTone = scrimToneOption,
            gradientVignetteEnabled = prefs.gradientVignetteEnabled,
            blurDp = prefs.wallpaperBlurDp,
            opacity = prefs.wallpaperOpacity,
        )
    }
    val effectsConfig = remember(
        prefs.starParticlesEnabled,
        prefs.twinkleEnabled,
        prefs.glowEffectsEnabled,
        prefs.clockAnimationsEnabled,
        prefs.listAnimationsEnabled,
        prefs.ambientBackgroundEffectsEnabled,
        prefs.textShadowEnabled,
        prefs.reduceAnimations,
    ) {
        VisualEffectsConfig(
            starParticlesEnabled = prefs.starParticlesEnabled,
            twinkleEnabled = prefs.twinkleEnabled,
            glowEffectsEnabled = prefs.glowEffectsEnabled,
            clockAnimationsEnabled = prefs.clockAnimationsEnabled,
            listAnimationsEnabled = prefs.listAnimationsEnabled,
            ambientBackgroundEffectsEnabled = prefs.ambientBackgroundEffectsEnabled,
            textShadowEnabled = prefs.textShadowEnabled,
            reduceAnimations = prefs.reduceAnimations,
        )
    }

    fun executeGesture(trigger: GestureTrigger, fallback: GestureActionType) {
        val action = state.gestureActions[trigger] ?: fallback
        if (action == GestureActionType.NONE) return
        if (state.hapticGesturesEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        when (action) {
            GestureActionType.OPEN_APP_DRAWER -> onOpenDrawer()
            GestureActionType.EXPAND_NOTIFICATIONS -> viewModel.expandNotificationShade()
            GestureActionType.OPEN_QUICK_SETTINGS -> viewModel.expandQuickSettings()
            GestureActionType.OPEN_SEARCH -> onOpenSearch()
            GestureActionType.OPEN_WIDGETS -> onOpenWidgets()
            GestureActionType.OPEN_SETTINGS -> onOpenSettings()
            GestureActionType.LOCK_SCREEN -> onOpenSettings()
            GestureActionType.LAUNCH_APP -> {
                if (!viewModel.launchAppByKey(state.gestureTargets[trigger])) {
                    onOpenDrawer()
                }
            }
            GestureActionType.NONE -> Unit
        }
    }

    var activeFolderId by remember { mutableStateOf<Long?>(null) }
    var contextApp by remember { mutableStateOf<AppEntry?>(null) }
    var renameTargetApp by remember { mutableStateOf<AppEntry?>(null) }
    var folderDialogTargetApp by remember { mutableStateOf<AppEntry?>(null) }
    var showShortcutPicker by remember { mutableStateOf(false) }
    var reorderMode by remember { mutableStateOf(false) }

    val draftFavorites = remember(state.favorites) {
        mutableStateListOf<AppEntry>().apply { addAll(state.favorites) }
    }
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var draggingOffsetY by remember { mutableFloatStateOf(0f) }

    val activeFolder: FolderInfo? = remember(activeFolderId, state.folders) {
        state.folders.firstOrNull { it.id == activeFolderId }
    }

    val topEdgeGuardPx = with(density) { 32.dp.toPx() }
    val bottomEdgeGuardPx = with(density) { 32.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDarkTheme) AetherColors.DarkBackground else AetherColors.LightBackground)
            .pointerInput(state.gestureActions, state.gestureTargets, onOpenDrawer, onOpenSearch, onOpenWidgets, onOpenSettings) {
                detectTapGestures(
                    onDoubleTap = { executeGesture(GestureTrigger.DOUBLE_TAP, GestureActionType.OPEN_SEARCH) },
                    onLongPress = { executeGesture(GestureTrigger.LONG_PRESS, GestureActionType.OPEN_SETTINGS) },
                )
            }
            .pointerInput(state.gestureActions, state.gestureTargets, onOpenDrawer, onOpenSearch, onOpenWidgets, onOpenSettings) {
                awaitPointerEventScope {
                    var twoFingerTriggered = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.count { it.pressed }
                        if (pressed == 2 && !twoFingerTriggered) {
                            twoFingerTriggered = true
                            executeGesture(GestureTrigger.TWO_FINGER_TAP, GestureActionType.OPEN_WIDGETS)
                        } else if (pressed == 0) {
                            twoFingerTriggered = false
                        }
                    }
                }
            }
            .pointerInput(state.gestureActions, state.gestureTargets, onOpenDrawer, onOpenSearch, onOpenWidgets, onOpenSettings) {
                var totalDrag = 0f
                var validStart = false
                detectVerticalDragGestures(
                    onDragStart = { start ->
                        totalDrag = 0f
                        validStart = start.y > topEdgeGuardPx && start.y < size.height - bottomEdgeGuardPx
                    },
                    onDragEnd = {
                        if (!validStart) return@detectVerticalDragGestures
                        if (totalDrag < -110f) executeGesture(GestureTrigger.SWIPE_UP, GestureActionType.OPEN_APP_DRAWER)
                        else if (totalDrag > 120f) executeGesture(GestureTrigger.SWIPE_DOWN, GestureActionType.EXPAND_NOTIFICATIONS)
                    },
                    onVerticalDrag = { _, delta -> if (validStart) totalDrag += delta },
                )
            }
            .pointerInput(state.gestureActions, state.gestureTargets, onOpenSearch, onOpenWidgets, onOpenSettings) {
                var totalH = 0f
                detectHorizontalDragGestures(
                    onDragStart = { totalH = 0f },
                    onDragEnd = {
                        if (totalH > 110f) executeGesture(GestureTrigger.SWIPE_RIGHT, GestureActionType.OPEN_SEARCH)
                        else if (totalH < -110f) onOpenWidgets()
                    },
                    onHorizontalDrag = { _, delta -> totalH += delta },
                )
            }
            .pointerInput(state.gestureActions, state.gestureTargets, onOpenWidgets, onOpenSettings) {
                var pinched = false
                detectTransformGestures { _, _, zoom, _ ->
                    if (!pinched && zoom < 0.78f) {
                        pinched = true
                        executeGesture(GestureTrigger.PINCH_IN, GestureActionType.OPEN_WIDGETS)
                    } else if (zoom > 0.96f) {
                        pinched = false
                    }
                }
            },
    ) {
        // Layer 1: Independent customizable Aurora/Gallery Wallpaper
        WallpaperLayer(config = wallpaperConfig, isDarkTheme = isDarkTheme)

        // Layer 2: Single-clock GPU-cached ambient effects
        AetherAmbientEffectsOverlay(config = effectsConfig, isDarkBackdrop = isDarkBackdrop)

        // Layer 3: Open, borderless Home UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(if (prefs.homeClockStyle == HomeClockStyle.MINIMAL) 18.dp else 28.dp))

            // Top anchor: Configurable Hero Aurora Clock + battery dot pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val hoursText = remember(state.clock.time) { state.clock.time.format(HOUR_FMT) }
                val minutesText = remember(state.clock.time) { state.clock.time.format(MIN_FMT) }
                val dateText = remember(state.clock.date, prefs.homeDateFormat) {
                    when (prefs.homeDateFormat) {
                        HomeDateFormat.SHORT_UPPER -> state.clock.date.format(DATE_FMT_SHORT)
                        HomeDateFormat.FULL -> state.clock.date.format(DATE_FMT_FULL)
                        HomeDateFormat.NUMERIC -> state.clock.date.format(DATE_FMT_NUMERIC)
                        HomeDateFormat.HIDDEN -> ""
                    }
                }
                AetherClockDisplay(
                    hoursText = hoursText,
                    minutesText = minutesText,
                    dateText = dateText,
                    primaryColor = primaryInk,
                    secondaryColor = secondaryInk,
                    accentColor = AetherThemeTokens.colors.cyan,
                    styleOption = clockStyleOption,
                    clockScale = prefs.homeClockScale,
                    showDate = prefs.homeDateFormat != HomeDateFormat.HIDDEN,
                    animationsEnabled = prefs.clockAnimationsEnabled && !prefs.reduceAnimations,
                    textShadowEnabled = prefs.textShadowEnabled && prefs.wallpaperId != "solid",
                    isDarkBackdrop = isDarkBackdrop,
                )

                Row(
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clip(CircleShape)
                        .background(chipSurface)
                        .clickable(role = Role.Button, onClick = onOpenSettings)
                        .padding(horizontal = 13.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    state.battery.isCharging -> AetherColors.CyberCyan
                                    state.battery.percent <= 20 -> AetherColors.Warning
                                    else -> AetherColors.Success
                                },
                            ),
                    )
                    Text(
                        text = "${state.battery.percent}%",
                        style = AetherThemeTokens.extraTypography.monoSmall,
                        color = primaryInk,
                    )
                }
            }

            // Quiet, open quick-navigation strip (Widgets · Drawer · + Add · Settings)
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                QuickNavLabel(
                    label = "Widgets",
                    accentColor = AetherThemeTokens.colors.cyan,
                    inkColor = secondaryInk,
                    shadow = labelShadow,
                    onClick = onOpenWidgets,
                )
                QuickNavLabel(
                    label = "Drawer",
                    accentColor = AetherThemeTokens.colors.accent,
                    inkColor = secondaryInk,
                    shadow = labelShadow,
                    onClick = onOpenDrawer,
                )
                QuickNavLabel(
                    label = "Add",
                    accentColor = AetherThemeTokens.colors.lavender,
                    inkColor = secondaryInk,
                    shadow = labelShadow,
                    onClick = { showShortcutPicker = true },
                )
                QuickNavLabel(
                    label = "Settings",
                    accentColor = AetherThemeTokens.colors.violet,
                    inkColor = secondaryInk,
                    shadow = labelShadow,
                    onClick = onOpenSettings,
                )
            }

            if (reorderMode) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AetherThemeTokens.colors.accentBrush)
                        .clickable {
                            reorderMode = false
                            viewModel.persistFavoriteOrder(draftFavorites.toList())
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "Drag to reorder · Tap when done",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            if (prefs.homeWidgetPosition == HomeWidgetPosition.ABOVE_APPS) {
                HomeCompactWidgetStrip(
                    batteryPercent = state.battery.percent,
                    isCharging = state.battery.isCharging,
                    appCount = state.allApps.size,
                    folderCount = state.folders.size,
                    chipSurface = chipSurface,
                    primaryInk = primaryInk,
                    secondaryInk = secondaryInk,
                    onClick = onOpenWidgets,
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Open thumb-zone favorites & folders — switchable List OR Grid!
            if (prefs.homeLayoutMode == HomeLayoutMode.GRID && !reorderMode) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(prefs.homeGridColumns.coerceIn(3, 5)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(rowSpacing + 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    gridItemsIndexed(
                        items = draftFavorites,
                        key = { _, app -> app.key },
                        contentType = { _, _ -> "fav_grid" },
                    ) { _, app ->
                        val icon = rememberLazyAppIcon(
                            appKey = app.key,
                            packageName = app.packageName,
                            activityName = app.activityName,
                            userSerial = app.userSerial,
                            versionCode = app.lastUpdatedMs,
                            size = iconSize,
                        )
                        AetherAppTile(
                            label = app.displayLabel,
                            iconBitmap = if (state.showIconsOnHome) icon else null,
                            fallbackIconRes = if (state.showIconsOnHome && icon == null) DsR.drawable.ic_aether_apps else null,
                            iconTint = AetherThemeTokens.colors.cyan,
                            containerColor = chipSurface,
                            labelColor = primaryInk,
                            iconSize = iconSize,
                            showLabel = prefs.homeShowLabels,
                            labelScale = prefs.iconLabelScale,
                            hasNotification = state.notificationDotsEnabled &&
                                (state.notificationCounts[app.packageName] ?: 0) > 0,
                            onClick = { viewModel.launchApp(app) },
                            onLongClick = {
                                if (state.hapticGesturesEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                contextApp = app
                            },
                            modifier = Modifier.animateItem(),
                        )
                    }

                    gridItemsIndexed(
                        items = state.folders,
                        key = { _, folder -> "folder:${folder.id}" },
                        contentType = { _, _ -> "folder_grid" },
                    ) { _, folder ->
                        Column(
                            modifier = Modifier
                                .animateItem()
                                .clip(AetherShapes.medium)
                                .clickable(role = Role.Button) { activeFolderId = folder.id }
                                .padding(vertical = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            FolderPreviewIcon(
                                folder = folder,
                                allApps = state.allApps,
                                previewMode = prefs.folderIconPreviewMode,
                                shape = folderShape,
                                size = iconSize,
                                containerColor = if (prefs.folderStyle == FolderStyle.MINIMAL) Color.Transparent
                                else AetherThemeTokens.colors.violet.copy(alpha = 0.22f),
                                tint = AetherThemeTokens.colors.violet,
                            )
                            if (prefs.homeShowLabels) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = folder.title,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = (12f * prefs.iconLabelScale).sp,
                                        shadow = labelShadow,
                                    ),
                                    color = primaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(rowSpacing),
                ) {
                    itemsIndexed(
                        items = draftFavorites,
                        key = { _, app -> app.key },
                        contentType = { _, _ -> "fav_app" },
                    ) { index, app ->
                        val isDragging = draggingIndex == index
                        val icon = rememberLazyAppIcon(
                            appKey = app.key,
                            packageName = app.packageName,
                            activityName = app.activityName,
                            userSerial = app.userSerial,
                            versionCode = app.lastUpdatedMs,
                            size = iconSize,
                        )

                        AetherFavoriteAppRow(
                            label = app.displayLabel,
                            iconBitmap = if (state.showIconsOnHome) icon else null,
                            fallbackIconRes = if (state.showIconsOnHome && icon == null) DsR.drawable.ic_aether_apps else null,
                            iconTint = AetherThemeTokens.colors.cyan,
                            iconContainerColor = chipSurface,
                            labelColor = primaryInk,
                            secondaryColor = secondaryInk,
                            textShadow = labelShadow,
                            iconSize = iconSize,
                            showLabel = prefs.homeShowLabels,
                            labelScale = prefs.iconLabelScale,
                            hasNotification = state.notificationDotsEnabled &&
                                (state.notificationCounts[app.packageName] ?: 0) > 0,
                            trailingHint = if (reorderMode) "Drag" else null,
                            onClick = { if (!reorderMode) viewModel.launchApp(app) },
                            onLongClick = {
                                if (!reorderMode) {
                                    if (state.hapticGesturesEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                    contextApp = app
                                }
                            },
                            modifier = Modifier
                                .animateItem()
                                .zIndex(if (isDragging) 1f else 0f)
                                .graphicsLayer {
                                    translationY = if (isDragging) draggingOffsetY else 0f
                                    scaleX = if (isDragging) 1.03f else 1f
                                    scaleY = if (isDragging) 1.03f else 1f
                                }
                                .then(
                                    if (reorderMode) {
                                        Modifier.pointerInput(app.key) {
                                            val rowHeightPx = 56.dp.toPx()
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    val currentIdx = draftFavorites.indexOfFirst { it.key == app.key }
                                                    if (currentIdx >= 0) {
                                                        draggingIndex = currentIdx
                                                        draggingOffsetY = 0f
                                                    }
                                                },
                                                onDragEnd = {
                                                    draggingIndex = null
                                                    draggingOffsetY = 0f
                                                    viewModel.persistFavoriteOrder(draftFavorites.toList())
                                                },
                                                onDragCancel = {
                                                    draggingIndex = null
                                                    draggingOffsetY = 0f
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    val cur = draggingIndex ?: return@detectDragGesturesAfterLongPress
                                                    draggingOffsetY += dragAmount.y
                                                    if (draggingOffsetY > rowHeightPx * 0.6f && cur < draftFavorites.lastIndex) {
                                                        val item = draftFavorites.removeAt(cur)
                                                        draftFavorites.add(cur + 1, item)
                                                        draggingIndex = cur + 1
                                                        draggingOffsetY -= rowHeightPx
                                                    } else if (draggingOffsetY < -rowHeightPx * 0.6f && cur > 0) {
                                                        val item = draftFavorites.removeAt(cur)
                                                        draftFavorites.add(cur - 1, item)
                                                        draggingIndex = cur - 1
                                                        draggingOffsetY += rowHeightPx
                                                    }
                                                },
                                            )
                                        }
                                    } else Modifier,
                                ),
                        )
                    }

                    itemsIndexed(
                        items = state.folders,
                        key = { _, folder -> "folder:${folder.id}" },
                        contentType = { _, _ -> "folder" },
                    ) { _, folder ->
                        Row(
                            modifier = Modifier
                                .animateItem()
                                .fillMaxWidth()
                                .clip(AetherShapes.medium)
                                .clickable(role = Role.Button) { activeFolderId = folder.id }
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FolderPreviewIcon(
                                folder = folder,
                                allApps = state.allApps,
                                previewMode = prefs.folderIconPreviewMode,
                                shape = folderShape,
                                size = iconSize,
                                containerColor = if (prefs.folderStyle == FolderStyle.MINIMAL) Color.Transparent
                                else AetherThemeTokens.colors.violet.copy(alpha = 0.20f),
                                tint = AetherThemeTokens.colors.violet,
                            )
                            if (prefs.homeShowLabels) {
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = folder.title,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = (16f * prefs.iconLabelScale).sp,
                                        shadow = labelShadow,
                                    ),
                                    color = primaryInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = folder.itemKeys.size.toString(),
                                    style = AetherThemeTokens.extraTypography.monoSmall,
                                    color = secondaryInk,
                                )
                            }
                        }
                    }
                }
            }

            if (prefs.homeWidgetPosition == HomeWidgetPosition.BOTTOM) {
                Spacer(modifier = Modifier.height(8.dp))
                HomeCompactWidgetStrip(
                    batteryPercent = state.battery.percent,
                    isCharging = state.battery.isCharging,
                    appCount = state.allApps.size,
                    folderCount = state.folders.size,
                    chipSurface = chipSurface,
                    primaryInk = primaryInk,
                    secondaryInk = secondaryInk,
                    onClick = onOpenWidgets,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Floating borderless Aurora bottom dock (Search pill + luminous Drawer button)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .clip(CircleShape)
                        .background(chipSurface)
                        .clickable(role = Role.Button, onClick = onOpenSearch)
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_search),
                        contentDescription = null,
                        tint = AetherThemeTokens.colors.cyan,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Search apps or swipe up",
                        style = MaterialTheme.typography.bodyMedium,
                        color = primaryInk.copy(alpha = 0.72f),
                    )
                }

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    AetherThemeTokens.colors.accent,
                                    AetherThemeTokens.colors.accentSecondary,
                                ),
                            ),
                        )
                        .clickable(role = Role.Button, onClick = onOpenDrawer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_apps),
                        contentDescription = "Open app drawer",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        // Folder Bottom Sheet
        AnimatedVisibility(
            visible = activeFolder != null,
            enter = AetherTransitions.overlayEnter(prefs.reduceAnimations),
            exit = AetherTransitions.overlayExit(prefs.reduceAnimations),
        ) {
            activeFolder?.let { folder ->
                FolderBottomSheetOverlay(
                    folder = folder,
                    allApps = state.allApps,
                    onDismiss = { activeFolderId = null },
                    onLaunchApp = { viewModel.launchApp(it) },
                    onRenameFolder = { viewModel.renameFolder(folder.id, it) },
                    onDeleteFolder = { viewModel.deleteFolder(folder.id) },
                    onAddApp = { viewModel.addAppToFolder(folder, it) },
                    onRemoveApp = { viewModel.removeAppFromFolder(folder.id, it) },
                    onReorderApps = { viewModel.reorderFolderApps(folder.id, it) },
                )
            }
        }

        // Add shortcut picker sheet (direct Home icon management!)
        if (showShortcutPicker) {
            val favoriteKeys = remember(state.favorites) { state.favorites.map { it.key }.toSet() }
            val candidates = remember(state.allApps, favoriteKeys) {
                state.allApps.filter { it.key !in favoriteKeys }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF040814).copy(alpha = 0.68f))
                    .clickable { showShortcutPicker = false }
                    .safeDrawingPadding()
                    .padding(AetherSpacing.PageMargin),
                contentAlignment = Alignment.BottomCenter,
            ) {
                AetherBottomSheetCard(
                    title = "Add to Home",
                    subtitleMono = "${candidates.size} apps",
                    onClose = { showShortcutPicker = false },
                    modifier = Modifier.clickable(enabled = false) {},
                ) {
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(
                            items = candidates,
                            key = { it.key },
                            contentType = { "shortcut_candidate" },
                        ) { app ->
                            val icon = rememberLazyAppIcon(
                                appKey = app.key,
                                packageName = app.packageName,
                                activityName = app.activityName,
                                userSerial = app.userSerial,
                                versionCode = app.lastUpdatedMs,
                                size = 36.dp,
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(AetherShapes.medium)
                                    .clickable(role = Role.Button) {
                                        viewModel.pinToHome(app)
                                        showShortcutPicker = false
                                    }
                                    .padding(horizontal = 4.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AetherIconTile(
                                    size = 36.dp,
                                    shape = AetherShapes.medium,
                                    bitmap = icon,
                                    iconRes = if (icon == null) DsR.drawable.ic_aether_apps else null,
                                    iconTint = AetherThemeTokens.colors.lavender,
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = app.displayLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    painter = painterResource(DsR.drawable.ic_aether_add),
                                    contentDescription = "Pin",
                                    tint = AetherThemeTokens.colors.cyan,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            AetherHairlineDivider()
                        }
                    }
                }
            }
        }

        // Long-press app actions sheet
        contextApp?.let { app ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF040814).copy(alpha = 0.65f))
                    .clickable { contextApp = null }
                    .safeDrawingPadding()
                    .padding(AetherSpacing.PageMargin),
                contentAlignment = Alignment.BottomCenter,
            ) {
                AetherBottomSheetCard(
                    title = app.displayLabel,
                    subtitleMono = app.packageName,
                    onClose = { contextApp = null },
                    modifier = Modifier.clickable(enabled = false) {},
                ) {
                    AetherSettingsRow(
                        title = "Reorder favorites",
                        leadingIconRes = DsR.drawable.ic_aether_settings,
                        onClick = {
                            contextApp = null
                            reorderMode = true
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "Add shortcut to home",
                        leadingIconRes = DsR.drawable.ic_aether_add,
                        leadingTint = AetherThemeTokens.colors.cyan,
                        onClick = {
                            contextApp = null
                            showShortcutPicker = true
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "Add to new folder",
                        leadingIconRes = DsR.drawable.ic_aether_folder,
                        leadingTint = AetherThemeTokens.colors.violet,
                        onClick = {
                            folderDialogTargetApp = app
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "Rename label",
                        subtitle = if (app.customLabel != null) "Custom: ${app.customLabel}" else "Set a custom Home/Drawer name",
                        leadingIconRes = DsR.drawable.ic_aether_edit,
                        leadingTint = AetherThemeTokens.colors.accent,
                        onClick = {
                            renameTargetApp = app
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "Remove from home",
                        leadingIconRes = DsR.drawable.ic_aether_pin,
                        leadingTint = AetherThemeTokens.colors.cyan,
                        onClick = {
                            viewModel.unpinFromHome(app)
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "Hide app",
                        leadingIconRes = DsR.drawable.ic_aether_eye_off,
                        leadingTint = AetherThemeTokens.colors.lavender,
                        onClick = {
                            viewModel.hideApp(app)
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "App info",
                        onClick = {
                            viewModel.openAppInfo(app)
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "Uninstall",
                        onClick = {
                            viewModel.requestUninstall(app)
                            contextApp = null
                        },
                    )
                }
            }
        }

        renameTargetApp?.let { targetApp ->
            FolderNameDialog(
                title = "Custom label",
                initialName = targetApp.customLabel ?: targetApp.label,
                confirmText = "Save",
                secondaryActionText = if (targetApp.customLabel != null) "Reset" else null,
                onSecondaryAction = {
                    viewModel.renameApp(targetApp, null)
                    renameTargetApp = null
                },
                onConfirm = { newLabel ->
                    viewModel.renameApp(targetApp, newLabel)
                    renameTargetApp = null
                },
                onDismiss = { renameTargetApp = null },
            )
        }

        folderDialogTargetApp?.let { targetApp ->
            FolderNameDialog(
                title = "New folder",
                initialName = "",
                confirmText = "Create",
                onConfirm = { name ->
                    viewModel.createFolder(name, targetApp.key)
                    folderDialogTargetApp = null
                },
                onDismiss = { folderDialogTargetApp = null },
            )
        }
    }
}

@Composable
private fun HomeCompactWidgetStrip(
    batteryPercent: Int,
    isCharging: Boolean,
    appCount: Int,
    folderCount: Int,
    chipSurface: Color,
    primaryInk: Color,
    secondaryInk: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(chipSurface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isCharging) AetherThemeTokens.colors.cyan else AetherThemeTokens.colors.success),
            )
            Text(
                text = if (isCharging) "$batteryPercent% Charging" else "$batteryPercent% Battery",
                style = AetherThemeTokens.extraTypography.monoSmall,
                color = primaryInk,
            )
        }
        Text(
            text = "$appCount apps · $folderCount folders · Widgets →",
            style = MaterialTheme.typography.labelSmall,
            color = secondaryInk,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuickNavLabel(
    label: String,
    accentColor: Color,
    inkColor: Color,
    shadow: Shadow?,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(accentColor),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.6.sp,
                shadow = shadow,
            ),
            color = inkColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun FolderPreviewIcon(
    folder: FolderInfo,
    allApps: List<AppEntry>,
    previewMode: FolderIconPreviewMode,
    shape: androidx.compose.ui.graphics.Shape,
    size: androidx.compose.ui.unit.Dp,
    containerColor: Color,
    tint: Color,
) {
    val previewApps = remember(folder.itemKeys, allApps) {
        val byKey = allApps.associateBy { it.key }
        folder.itemKeys.take(4).mapNotNull { byKey[it] }
    }

    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        when (previewMode) {
            FolderIconPreviewMode.LETTER -> {
                Text(
                    text = folder.title.firstOrNull()?.uppercase() ?: "F",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = tint,
                )
            }
            FolderIconPreviewMode.STACK -> {
                val first = previewApps.firstOrNull()
                if (first != null) {
                    val bmp = rememberLazyAppIcon(
                        appKey = first.key,
                        packageName = first.packageName,
                        activityName = first.activityName,
                        userSerial = first.userSerial,
                        versionCode = first.lastUpdatedMs,
                        size = size,
                    )
                    if (bmp != null) {
                        Box(
                            modifier = Modifier
                                .size(size * 0.68f)
                                .graphicsLayer { translationX = 3f; translationY = -3f; alpha = 0.35f }
                                .clip(RoundedCornerShape(8.dp))
                                .background(tint),
                        )
                        androidx.compose.foundation.Image(
                            bitmap = bmp,
                            contentDescription = folder.title,
                            modifier = Modifier
                                .size(size * 0.68f)
                                .clip(RoundedCornerShape(8.dp)),
                        )
                    } else {
                        Icon(
                            painter = painterResource(DsR.drawable.ic_aether_folder),
                            contentDescription = folder.title,
                            tint = tint,
                            modifier = Modifier.size(size * 0.50f),
                        )
                    }
                } else {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_folder),
                        contentDescription = folder.title,
                        tint = tint,
                        modifier = Modifier.size(size * 0.50f),
                    )
                }
            }
            FolderIconPreviewMode.GRID_2X2 -> {
                if (previewApps.isEmpty()) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_folder),
                        contentDescription = folder.title,
                        tint = tint,
                        modifier = Modifier.size(size * 0.50f),
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val cell = size * 0.30f
                        for (row in 0..1) {
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                for (col in 0..1) {
                                    val app = previewApps.getOrNull(row * 2 + col)
                                    if (app != null) {
                                        val bmp = rememberLazyAppIcon(
                                            appKey = app.key,
                                            packageName = app.packageName,
                                            activityName = app.activityName,
                                            userSerial = app.userSerial,
                                            versionCode = app.lastUpdatedMs,
                                            size = cell,
                                        )
                                        if (bmp != null) {
                                            androidx.compose.foundation.Image(
                                                bitmap = bmp,
                                                contentDescription = null,
                                                modifier = Modifier.size(cell).clip(RoundedCornerShape(4.dp)),
                                            )
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .size(cell)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(tint.copy(alpha = 0.45f)),
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.size(cell))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
