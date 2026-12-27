package app.aether.feature.home

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.activity.compose.BackHandler
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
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
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.effects.AetherAmbientEffectsOverlay
import app.aether.core.designsystem.effects.AetherClockDisplay
import app.aether.core.designsystem.effects.AetherTransitions
import app.aether.core.designsystem.effects.ClockStyleOption
import app.aether.core.designsystem.effects.LocalAetherAnimationScale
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

    val primaryInk = if (isDarkBackdrop) Color(0xFFFFFFFF) else Color(0xFF0A0A0A)
    val secondaryInk = if (isDarkBackdrop) Color(0xFFA3A3A3) else Color(0xFF525252)
    val chipSurface = if (isDarkBackdrop) {
        Color(0xFF141414).copy(alpha = 0.78f)
    } else {
        Color(0xFFF4F4F5).copy(alpha = 0.88f)
    }
    val labelShadow = remember(prefs.textShadowEnabled, prefs.wallpaperId, isDarkBackdrop) {
        if (prefs.textShadowEnabled && prefs.wallpaperId != "solid") {
            Shadow(
                color = if (isDarkBackdrop) Color(0xFF000000).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.75f),
                offset = Offset(0f, 2f),
                blurRadius = 10f,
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
    val animationScale = LocalAetherAnimationScale.current
    val effectiveReduceAnimations = prefs.reduceAnimations || animationScale <= 0f
    val effectsConfig = remember(
        prefs.starParticlesEnabled,
        prefs.twinkleEnabled,
        prefs.glowEffectsEnabled,
        prefs.clockAnimationsEnabled,
        prefs.listAnimationsEnabled,
        prefs.ambientBackgroundEffectsEnabled,
        prefs.textShadowEnabled,
        effectiveReduceAnimations,
    ) {
        VisualEffectsConfig(
            starParticlesEnabled = prefs.starParticlesEnabled,
            twinkleEnabled = prefs.twinkleEnabled,
            glowEffectsEnabled = prefs.glowEffectsEnabled,
            clockAnimationsEnabled = prefs.clockAnimationsEnabled,
            listAnimationsEnabled = prefs.listAnimationsEnabled,
            ambientBackgroundEffectsEnabled = prefs.ambientBackgroundEffectsEnabled,
            textShadowEnabled = prefs.textShadowEnabled,
            reduceAnimations = effectiveReduceAnimations,
        )
    }

    val context = LocalContext.current
    val currentOpenDrawer by rememberUpdatedState(onOpenDrawer)
    val currentOpenSearch by rememberUpdatedState(onOpenSearch)
    val currentOpenWidgets by rememberUpdatedState(onOpenWidgets)
    val currentOpenSettings by rememberUpdatedState(onOpenSettings)
    val currentGestureActions by rememberUpdatedState(state.gestureActions)
    val currentGestureTargets by rememberUpdatedState(state.gestureTargets)
    val currentGesturesEnabled by rememberUpdatedState(prefs.gesturesEnabled)
    val currentHapticsEnabled by rememberUpdatedState(state.hapticGesturesEnabled)

    val appByKey = remember(state.allApps) {
        state.allApps.associateBy { it.key }
    }

    fun executeGesture(trigger: GestureTrigger, fallback: GestureActionType) {
        if (!currentGesturesEnabled) return
        val action = currentGestureActions[trigger] ?: fallback
        if (action == GestureActionType.NONE) return
        if (currentHapticsEnabled) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        when (action) {
            GestureActionType.OPEN_APP_DRAWER -> currentOpenDrawer()
            GestureActionType.EXPAND_NOTIFICATIONS -> {
                if (!viewModel.expandNotificationShade()) {
                    Toast.makeText(context, "Swipe down from the top status bar to view notifications", Toast.LENGTH_SHORT).show()
                }
            }
            GestureActionType.OPEN_QUICK_SETTINGS -> {
                if (!viewModel.expandQuickSettings()) {
                    Toast.makeText(context, "Swipe down from the top status bar for Quick Settings", Toast.LENGTH_SHORT).show()
                }
            }
            GestureActionType.OPEN_SEARCH -> currentOpenSearch()
            GestureActionType.OPEN_WIDGETS -> currentOpenWidgets()
            GestureActionType.OPEN_SETTINGS -> currentOpenSettings()
            GestureActionType.LOCK_SCREEN -> currentOpenSettings()
            GestureActionType.LAUNCH_APP -> {
                if (!viewModel.launchAppByKey(currentGestureTargets[trigger])) {
                    currentOpenDrawer()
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
    var addAppQuery by remember { mutableStateOf("") }
    var reorderMode by remember { mutableStateOf(false) }

    val draftFavorites = remember { mutableStateListOf<AppEntry>() }
    LaunchedEffect(state.favorites, reorderMode) {
        if (!reorderMode) {
            draftFavorites.clear()
            draftFavorites.addAll(state.favorites)
        } else {
            val liveByKey = state.favorites.associateBy { it.key }
            val retained = draftFavorites.mapNotNull { liveByKey[it.key] }
            val retainedKeys = retained.map { it.key }.toSet()
            val added = state.favorites.filter { it.key !in retainedKeys }
            draftFavorites.clear()
            draftFavorites.addAll(retained)
            draftFavorites.addAll(added)
        }
    }
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var draggingOffsetY by remember { mutableFloatStateOf(0f) }

    BackHandler(
        enabled = renameTargetApp != null || folderDialogTargetApp != null ||
            contextApp != null || showShortcutPicker || activeFolderId != null || reorderMode,
    ) {
        when {
            renameTargetApp != null -> renameTargetApp = null
            folderDialogTargetApp != null -> folderDialogTargetApp = null
            contextApp != null -> contextApp = null
            showShortcutPicker -> {
                showShortcutPicker = false
                addAppQuery = ""
            }
            activeFolderId != null -> activeFolderId = null
            reorderMode -> {
                reorderMode = false
                viewModel.persistFavoriteOrder(draftFavorites.toList())
            }
        }
    }

    val activeFolder: FolderInfo? = remember(activeFolderId, state.folders) {
        state.folders.firstOrNull { it.id == activeFolderId }
    }

    // Reserve top status bar, bottom navigation bar, and gesture Back edges so buttons never conflict with Home gestures.
    val topEdgeGuardPx = with(density) { 72.dp.toPx() }
    val bottomEdgeGuardPx = with(density) { 88.dp.toPx() }
    val sideEdgeGuardPx = with(density) { 36.dp.toPx() }
    val swipeThresholdPx = with(density) { 52.dp.toPx() }
    val tapSlopPx = with(density) { 24.dp.toPx() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDarkTheme) AetherColors.DarkBackground else AetherColors.LightBackground)
            .semantics {
                customActions = listOf(
                    CustomAccessibilityAction("Open app drawer") { currentOpenDrawer(); true },
                    CustomAccessibilityAction("Search apps") { currentOpenSearch(); true },
                    CustomAccessibilityAction("Open widgets") { currentOpenWidgets(); true },
                    CustomAccessibilityAction("Open launcher settings") { currentOpenSettings(); true },
                    CustomAccessibilityAction("Add shortcut to home") { showShortcutPicker = true; true },
                )
            }
            .pointerInput(prefs.gesturesEnabled) {
                if (!prefs.gesturesEnabled) return@pointerInput
                detectTapGestures(
                    onDoubleTap = { executeGesture(GestureTrigger.DOUBLE_TAP, GestureActionType.OPEN_SEARCH) },
                    onLongPress = { executeGesture(GestureTrigger.LONG_PRESS, GestureActionType.OPEN_SETTINGS) },
                )
            }
            .pointerInput(prefs.gesturesEnabled) {
                if (!prefs.gesturesEnabled) return@pointerInput
                awaitPointerEventScope {
                    var maxPointersInGesture = 0
                    var movedTooFar = false
                    var id0 = -1L
                    var id1 = -1L
                    var start0 = Offset.Zero
                    var start1 = Offset.Zero
                    while (true) {
                        val event = awaitPointerEvent()
                        var pressedCount = 0
                        val changes = event.changes
                        for (i in changes.indices) {
                            if (changes[i].pressed) pressedCount++
                        }
                        if (pressedCount == 2 && maxPointersInGesture < 2) {
                            maxPointersInGesture = 2
                            movedTooFar = false
                            var found = 0
                            for (i in changes.indices) {
                                val c = changes[i]
                                if (!c.pressed) continue
                                if (found == 0) {
                                    id0 = c.id.value
                                    start0 = c.position
                                } else if (found == 1) {
                                    id1 = c.id.value
                                    start1 = c.position
                                }
                                found++
                            }
                        } else if (pressedCount > 2) {
                            maxPointersInGesture = pressedCount
                        } else if (pressedCount == 2 && maxPointersInGesture == 2 && !movedTooFar) {
                            for (i in changes.indices) {
                                val c = changes[i]
                                if (!c.pressed) continue
                                val origin = when (c.id.value) {
                                    id0 -> start0
                                    id1 -> start1
                                    else -> continue
                                }
                                if ((c.position - origin).getDistance() > tapSlopPx) {
                                    movedTooFar = true
                                }
                            }
                        } else if (pressedCount == 0) {
                            if (maxPointersInGesture == 2 && !movedTooFar) {
                                executeGesture(GestureTrigger.TWO_FINGER_TAP, GestureActionType.OPEN_QUICK_SETTINGS)
                            }
                            maxPointersInGesture = 0
                            movedTooFar = false
                            id0 = -1L
                            id1 = -1L
                        }
                    }
                }
            }
            .pointerInput(prefs.gesturesEnabled, reorderMode) {
                if (!prefs.gesturesEnabled || reorderMode) return@pointerInput
                var totalDrag = 0f
                var validStart = false
                detectVerticalDragGestures(
                    onDragStart = { start ->
                        totalDrag = 0f
                        validStart = start.y > topEdgeGuardPx && start.y < size.height - bottomEdgeGuardPx
                    },
                    onDragCancel = { validStart = false; totalDrag = 0f },
                    onDragEnd = {
                        if (!validStart) return@detectVerticalDragGestures
                        if (totalDrag < -swipeThresholdPx) executeGesture(GestureTrigger.SWIPE_UP, GestureActionType.OPEN_APP_DRAWER)
                        else if (totalDrag > swipeThresholdPx) executeGesture(GestureTrigger.SWIPE_DOWN, GestureActionType.EXPAND_NOTIFICATIONS)
                    },
                    onVerticalDrag = { _, delta -> if (validStart) totalDrag += delta },
                )
            }
            .pointerInput(prefs.gesturesEnabled, reorderMode) {
                if (!prefs.gesturesEnabled || reorderMode) return@pointerInput
                var totalH = 0f
                var validStart = false
                detectHorizontalDragGestures(
                    onDragStart = { start ->
                        totalH = 0f
                        validStart = start.x > sideEdgeGuardPx && start.x < size.width - sideEdgeGuardPx &&
                            start.y > topEdgeGuardPx && start.y < size.height - bottomEdgeGuardPx
                    },
                    onDragCancel = { validStart = false; totalH = 0f },
                    onDragEnd = {
                        if (!validStart) return@detectHorizontalDragGestures
                        if (totalH > swipeThresholdPx) executeGesture(GestureTrigger.SWIPE_RIGHT, GestureActionType.OPEN_SEARCH)
                        else if (totalH < -swipeThresholdPx) executeGesture(GestureTrigger.SWIPE_LEFT, GestureActionType.OPEN_WIDGETS)
                    },
                    onHorizontalDrag = { _, delta -> if (validStart) totalH += delta },
                )
            }
            .pointerInput(prefs.gesturesEnabled, reorderMode) {
                if (!prefs.gesturesEnabled || reorderMode) return@pointerInput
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

        // Layer 3: Swiss OLED Editorial Home UI
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 24.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Quiet editorial top status bar (● Aether      🔍  88%)
            val batteryContentDesc = "Battery ${state.battery.percent} percent${if (state.battery.isCharging) ", charging" else ""}. Open launcher settings"
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(AetherThemeTokens.colors.accent),
                    )
                    Text(
                        text = "Aether",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp,
                        ),
                        color = primaryInk,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .semantics { contentDescription = "Search apps" }
                            .clickable(role = Role.Button, onClick = onOpenSearch),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(DsR.drawable.ic_aether_search),
                            contentDescription = null,
                            tint = secondaryInk,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(
                        text = "${state.battery.percent}%",
                        style = AetherThemeTokens.extraTypography.monoSmall.copy(
                            fontSize = 12.sp,
                            fontWeight = if (state.battery.percent <= 20) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = primaryInk,
                        modifier = Modifier
                            .semantics { contentDescription = batteryContentDesc }
                            .clickable(role = Role.Button, onClick = onOpenSettings)
                            .padding(vertical = 8.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (prefs.homeClockStyle == HomeClockStyle.MINIMAL) 12.dp else 22.dp))

            // Hero tabular clock + date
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
            val periodLabel = remember(state.clock.time.hour) {
                when (state.clock.time.hour) {
                    in 5..11 -> "Morning"
                    in 12..16 -> "Afternoon"
                    in 17..20 -> "Evening"
                    else -> "Night"
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AetherClockDisplay(
                    hoursText = hoursText,
                    minutesText = minutesText,
                    dateText = dateText,
                    primaryColor = primaryInk,
                    secondaryColor = secondaryInk,
                    accentColor = AetherThemeTokens.colors.accent,
                    styleOption = clockStyleOption,
                    clockScale = prefs.homeClockScale,
                    showDate = prefs.homeDateFormat != HomeDateFormat.HIDDEN,
                    animationsEnabled = prefs.clockAnimationsEnabled && !effectiveReduceAnimations,
                    textShadowEnabled = prefs.textShadowEnabled && prefs.wallpaperId != "solid",
                    isDarkBackdrop = isDarkBackdrop,
                )
                Text(
                    text = periodLabel,
                    style = AetherThemeTokens.extraTypography.monoSmall,
                    color = secondaryInk,
                )
            }

            // Quiet cobalt vertical-bar context line
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onOpenWidgets)
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(18.dp)
                        .background(AetherThemeTokens.colors.accent),
                )
                Text(
                    text = "${if (state.battery.isCharging) "Charging · " else ""}${state.allApps.size} apps · ${state.folders.size} folders",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.5.sp,
                        shadow = labelShadow,
                    ),
                    color = primaryInk.copy(alpha = 0.86f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (reorderMode) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AetherThemeTokens.colors.divider, AetherShapes.medium)
                        .clip(AetherShapes.medium)
                        .background(chipSurface)
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Editing Home",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                        color = primaryInk,
                        maxLines = 1,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .heightIn(min = 34.dp)
                                .clip(CircleShape)
                                .border(1.dp, primaryInk.copy(alpha = 0.28f), CircleShape)
                                .clickable(role = Role.Button) {
                                    addAppQuery = ""
                                    showShortcutPicker = true
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Add App",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                color = primaryInk,
                                maxLines = 1,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 34.dp)
                                .clip(CircleShape)
                                .background(primaryInk)
                                .clickable(role = Role.Button) {
                                    reorderMode = false
                                    viewModel.persistFavoriteOrder(draftFavorites.toList())
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Done",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isDarkBackdrop) Color.Black else Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bounded thumb-zone favorites & folders: sits at the bottom when short, scrolls smoothly when tall,
            // and NEVER pushes or overlaps the clock or bottom navigation bar!
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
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

                    if (draftFavorites.isEmpty() && state.folders.isEmpty()) {
                        // Clean monochrome empty Home state — never auto-populated!
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = "No apps on Home yet.",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Normal,
                                    shadow = labelShadow,
                                ),
                                color = primaryInk,
                            )
                            Text(
                                text = "Swipe up or tap Apps to browse all installed apps.",
                                style = MaterialTheme.typography.bodySmall.copy(shadow = labelShadow),
                                color = secondaryInk,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, primaryInk.copy(alpha = 0.32f), CircleShape)
                                    .background(chipSurface)
                                    .clickable(role = Role.Button) {
                                        addAppQuery = ""
                                        showShortcutPicker = true
                                    }
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        painter = painterResource(DsR.drawable.ic_aether_add),
                                        contentDescription = null,
                                        tint = primaryInk,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Text(
                                        text = "Add App",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                                        color = primaryInk,
                                    )
                                }
                            }
                        }
                    } else if (prefs.homeLayoutMode == HomeLayoutMode.GRID && !reorderMode) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(prefs.homeGridColumns.coerceIn(3, 5)),
                            modifier = Modifier.fillMaxWidth(),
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
                                    iconTint = primaryInk,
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
                                        appByKey = appByKey,
                                        previewMode = prefs.folderIconPreviewMode,
                                        shape = folderShape,
                                        size = iconSize,
                                        containerColor = if (prefs.folderStyle == FolderStyle.MINIMAL) Color.Transparent
                                        else primaryInk.copy(alpha = 0.12f),
                                        tint = primaryInk,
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
                            iconTint = primaryInk,
                            iconContainerColor = chipSurface,
                            labelColor = primaryInk,
                            secondaryColor = secondaryInk,
                            textShadow = labelShadow,
                            iconSize = iconSize,
                            showLabel = prefs.homeShowLabels,
                            labelScale = prefs.iconLabelScale,
                            hasNotification = !reorderMode && state.notificationDotsEnabled &&
                                (state.notificationCounts[app.packageName] ?: 0) > 0,
                            trailingContent = if (reorderMode) {
                                {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .semantics { contentDescription = "Move ${app.displayLabel} up" }
                                                .clickable(enabled = index > 0, role = Role.Button) {
                                                    val cur = draftFavorites.indexOfFirst { it.key == app.key }
                                                    if (cur > 0) {
                                                        val item = draftFavorites.removeAt(cur)
                                                        draftFavorites.add(cur - 1, item)
                                                        viewModel.persistFavoriteOrder(draftFavorites.toList())
                                                    }
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(DsR.drawable.ic_aether_chevron_up),
                                                contentDescription = null,
                                                tint = if (index > 0) primaryInk else secondaryInk.copy(alpha = 0.28f),
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .semantics { contentDescription = "Move ${app.displayLabel} down" }
                                                .clickable(enabled = index < draftFavorites.lastIndex, role = Role.Button) {
                                                    val cur = draftFavorites.indexOfFirst { it.key == app.key }
                                                    if (cur in 0 until draftFavorites.lastIndex) {
                                                        val item = draftFavorites.removeAt(cur)
                                                        draftFavorites.add(cur + 1, item)
                                                        viewModel.persistFavoriteOrder(draftFavorites.toList())
                                                    }
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(DsR.drawable.ic_aether_chevron_down),
                                                contentDescription = null,
                                                tint = if (index < draftFavorites.lastIndex) primaryInk else secondaryInk.copy(alpha = 0.28f),
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .semantics { contentDescription = "Remove ${app.displayLabel} from Home" }
                                                .clickable(role = Role.Button) {
                                                    draftFavorites.removeAll { it.key == app.key }
                                                    viewModel.unpinFromHome(app)
                                                },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                painter = painterResource(DsR.drawable.ic_aether_close),
                                                contentDescription = null,
                                                tint = primaryInk.copy(alpha = 0.85f),
                                                modifier = Modifier.size(15.dp),
                                            )
                                        }
                                    }
                                }
                            } else null,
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
                                                        if (state.hapticGesturesEnabled) {
                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        }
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
                                                        if (state.hapticGesturesEnabled) {
                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        }
                                                    } else if (draggingOffsetY < -rowHeightPx * 0.6f && cur > 0) {
                                                        val item = draftFavorites.removeAt(cur)
                                                        draftFavorites.add(cur - 1, item)
                                                        draggingIndex = cur - 1
                                                        draggingOffsetY += rowHeightPx
                                                        if (state.hapticGesturesEnabled) {
                                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        }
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
                                appByKey = appByKey,
                                previewMode = prefs.folderIconPreviewMode,
                                shape = folderShape,
                                size = iconSize,
                                containerColor = if (prefs.folderStyle == FolderStyle.MINIMAL) Color.Transparent
                                else primaryInk.copy(alpha = 0.12f),
                                tint = primaryInk,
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

            Spacer(modifier = Modifier.height(8.dp))

            // Minimal Swiss OLED bottom navigation bar — always pinned, 48dp touch targets, never overlapped!
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .semantics { contentDescription = "Open app drawer" }
                        .clickable(role = Role.Button, onClick = onOpenDrawer)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_chevron_up),
                        contentDescription = null,
                        tint = secondaryInk,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Apps",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.5.sp,
                            shadow = labelShadow,
                        ),
                        color = secondaryInk,
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    QuickNavLabel(
                        label = "Add",
                        accentColor = Color.Transparent,
                        inkColor = secondaryInk,
                        shadow = labelShadow,
                        onClick = {
                            addAppQuery = ""
                            showShortcutPicker = true
                        },
                    )
                    QuickNavLabel(
                        label = if (reorderMode) "Done" else "Edit",
                        accentColor = Color.Transparent,
                        inkColor = if (reorderMode) primaryInk else secondaryInk,
                        shadow = labelShadow,
                        onClick = {
                            if (reorderMode) {
                                reorderMode = false
                                viewModel.persistFavoriteOrder(draftFavorites.toList())
                            } else {
                                reorderMode = true
                            }
                        },
                    )
                    QuickNavLabel(
                        label = "Settings",
                        accentColor = Color.Transparent,
                        inkColor = secondaryInk,
                        shadow = labelShadow,
                        onClick = onOpenSettings,
                    )
                }
            }
        }

        // Folder Bottom Sheet
        AnimatedVisibility(
            visible = activeFolder != null,
            enter = AetherTransitions.overlayEnter(animationScale),
            exit = AetherTransitions.overlayExit(animationScale),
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
                    hapticEnabled = state.hapticGesturesEnabled,
                    animationScale = animationScale,
                )
            }
        }

        // Searchable Add / Remove Home apps sheet (never uninstalls apps)
        if (showShortcutPicker) {
            val favoriteKeys = remember(state.favorites) { state.favorites.map { it.key }.toSet() }
            val filteredApps = remember(state.allApps, addAppQuery) {
                val q = addAppQuery.trim().lowercase(Locale.getDefault())
                if (q.isEmpty()) {
                    state.allApps
                } else {
                    state.allApps.filter { app ->
                        app.displayLabel.lowercase(Locale.getDefault()).contains(q) ||
                            app.packageName.lowercase(Locale.getDefault()).contains(q)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF000000).copy(alpha = 0.72f))
                    .clickable {
                        showShortcutPicker = false
                        addAppQuery = ""
                    }
                    .safeDrawingPadding()
                    .imePadding()
                    .padding(AetherSpacing.PageMargin),
                contentAlignment = Alignment.BottomCenter,
            ) {
                AetherBottomSheetCard(
                    title = "Add to Home",
                    subtitleMono = "${favoriteKeys.size} on Home · ${filteredApps.size} shown",
                    onClose = {
                        showShortcutPicker = false
                        addAppQuery = ""
                    },
                    modifier = Modifier.clickable(enabled = false) {},
                ) {
                    AetherSearchPill(
                        placeholder = "Search installed apps…",
                        query = addAppQuery,
                        onQueryChange = { addAppQuery = it },
                        onClear = { addAppQuery = "" },
                        focused = addAppQuery.isNotEmpty(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                        items(
                            items = filteredApps,
                            key = { it.key },
                            contentType = { "shortcut_candidate" },
                        ) { app ->
                            val isOnHome = app.key in favoriteKeys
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
                                        if (isOnHome) {
                                            draftFavorites.removeAll { it.key == app.key }
                                            viewModel.unpinFromHome(app)
                                        } else {
                                            viewModel.pinToHome(app)
                                        }
                                    }
                                    .padding(horizontal = 4.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AetherIconTile(
                                    size = 36.dp,
                                    shape = AetherShapes.medium,
                                    bitmap = icon,
                                    iconRes = if (icon == null) DsR.drawable.ic_aether_apps else null,
                                    iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = app.displayLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Box(
                                    modifier = Modifier
                                        .heightIn(min = 32.dp)
                                        .clip(CircleShape)
                                        .then(
                                            if (isOnHome) {
                                                Modifier.border(1.dp, AetherThemeTokens.colors.divider, CircleShape)
                                            } else {
                                                Modifier.background(MaterialTheme.colorScheme.primary)
                                            },
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = if (isOnHome) "Remove" else "Add",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                        color = if (isOnHome) MaterialTheme.colorScheme.onSurfaceVariant
                                        else MaterialTheme.colorScheme.onPrimary,
                                        maxLines = 1,
                                    )
                                }
                            }
                            AetherHairlineDivider()
                        }
                    }
                }
            }
        }

        // Long-press app actions sheet
        contextApp?.let { app ->
            val appIcon = rememberLazyAppIcon(
                appKey = app.key,
                packageName = app.packageName,
                activityName = app.activityName,
                userSerial = app.userSerial,
                versionCode = app.lastUpdatedMs,
                size = 36.dp,
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF000000).copy(alpha = 0.72f))
                    .clickable { contextApp = null }
                    .safeDrawingPadding()
                    .imePadding()
                    .padding(AetherSpacing.PageMargin),
                contentAlignment = Alignment.BottomCenter,
            ) {
                AetherBottomSheetCard(
                    title = app.displayLabel,
                    subtitleMono = app.packageName,
                    onClose = { contextApp = null },
                    headerActions = {
                        AetherIconTile(
                            size = 36.dp,
                            shape = AetherShapes.medium,
                            bitmap = appIcon,
                            iconRes = if (appIcon == null) DsR.drawable.ic_aether_apps else null,
                        )
                    },
                    modifier = Modifier.clickable(enabled = false) {},
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                    AetherSettingsRow(
                        title = "Edit home screen",
                        leadingIconRes = DsR.drawable.ic_aether_edit,
                        onClick = {
                            contextApp = null
                            reorderMode = true
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "Add app to home",
                        leadingIconRes = DsR.drawable.ic_aether_add,
                        leadingTint = AetherThemeTokens.colors.cyan,
                        onClick = {
                            contextApp = null
                            addAppQuery = ""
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
            .heightIn(min = 48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (accentColor != Color.Transparent) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(accentColor),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                shadow = shadow,
            ),
            color = inkColor,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun FolderPreviewIcon(
    folder: FolderInfo,
    appByKey: Map<String, AppEntry>,
    previewMode: FolderIconPreviewMode,
    shape: androidx.compose.ui.graphics.Shape,
    size: androidx.compose.ui.unit.Dp,
    containerColor: Color,
    tint: Color,
) {
    val previewApps = remember(folder.itemKeys, appByKey) {
        folder.itemKeys.take(4).mapNotNull { appByKey[it] }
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
