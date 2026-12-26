package app.aether.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherBottomSheetCard
import app.aether.core.designsystem.component.AetherFavoriteAppRow
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.effects.AetherAmbientEffectsOverlay
import app.aether.core.designsystem.effects.AetherClockDisplay
import app.aether.core.designsystem.effects.AetherTransitions
import app.aether.core.designsystem.effects.LocalCustomWallpaperBitmap
import app.aether.core.designsystem.effects.ScrimToneOption
import app.aether.core.designsystem.effects.VisualEffectsConfig
import app.aether.core.designsystem.effects.WallpaperLayer
import app.aether.core.designsystem.effects.WallpaperLayerConfig
import app.aether.core.designsystem.effects.WallpaperScaleOption
import app.aether.core.designsystem.effects.aetherListEntrance
import app.aether.core.designsystem.effects.rememberEffectiveDarkBackdrop
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry
import app.aether.core.model.FolderInfo
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
import java.time.format.DateTimeFormatter
import java.util.Locale

private val HOUR_FMT = DateTimeFormatter.ofPattern("HH", Locale.getDefault())
private val MIN_FMT = DateTimeFormatter.ofPattern("mm", Locale.getDefault())
private val DATE_FMT = DateTimeFormatter.ofPattern("EEE · MMM d", Locale.getDefault())

/**
 * Calm, minimalist one-handed Home Screen with complete separation between:
 * 1. Independent WallpaperLayer (gallery photo, built-in presets, solid, framing & scrim)
 * 2. Independent AetherAmbientEffectsOverlay (optional stars, twinkle, glow, aura)
 * 3. Independent monochrome UI layer (animated clock, favorites, folders, search pill)
 */
@Composable
fun HomeScreen(
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.prefs
    val haptics = LocalHapticFeedback.current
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

    val isDarkBackdrop = rememberEffectiveDarkBackdrop(scrimToneOption, isDarkTheme)

    // Contrast-aware foreground tokens stay readable over any wallpaper and scrim combination.
    val primaryInk = if (isDarkBackdrop) Color(0xFFF6F7F8) else Color(0xFF14171C)
    val secondaryInk = if (isDarkBackdrop) Color(0xFFB5BDC7) else Color(0xFF424A56)
    val chipSurface = if (isDarkBackdrop) {
        Color(0xFF171B21).copy(alpha = 0.78f)
    } else {
        Color(0xFFF4F6FA).copy(alpha = 0.82f)
    }
    val chipBorder = if (isDarkBackdrop) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color(0xFF181C22).copy(alpha = 0.14f)
    }
    val labelShadow = if (prefs.textShadowEnabled && prefs.wallpaperId != "solid") {
        Shadow(
            color = if (isDarkBackdrop) Color.Black.copy(alpha = 0.58f) else Color.White.copy(alpha = 0.72f),
            offset = Offset(0f, 1.5f),
            blurRadius = 10f,
        )
    } else {
        null
    }

    val wallpaperConfig = remember(prefs, customWallpaperBitmap) {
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
        )
    }
    val effectsConfig = remember(prefs) {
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

    var activeFolderId by remember { mutableStateOf<Long?>(null) }
    var contextApp by remember { mutableStateOf<AppEntry?>(null) }
    var folderDialogTargetApp by remember { mutableStateOf<AppEntry?>(null) }
    var reorderMode by remember { mutableStateOf(false) }

    // Mutable shadow list used solely while actively dragging to avoid Room writes per frame.
    val draftFavorites = remember(state.favorites) {
        mutableStateListOf<AppEntry>().apply { addAll(state.favorites) }
    }
    var draggingIndex by remember { mutableStateOf<Int?>(null) }
    var draggingOffsetY by remember { mutableFloatStateOf(0f) }

    val activeFolder: FolderInfo? = remember(activeFolderId, state.folders) {
        state.folders.firstOrNull { it.id == activeFolderId }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDarkTheme) AetherColors.DarkBackground else AetherColors.LightBackground)
            .pointerInput(onOpenDrawer) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onDragEnd = {
                        if (totalDrag < -110f) onOpenDrawer()
                        else if (totalDrag > 120f) viewModel.expandNotificationShade()
                    },
                    onVerticalDrag = { _, delta -> totalDrag += delta },
                )
            }
            .pointerInput(onOpenSearch) {
                var totalH = 0f
                detectHorizontalDragGestures(
                    onDragStart = { totalH = 0f },
                    onDragEnd = { if (totalH > 110f) onOpenSearch() },
                    onHorizontalDrag = { _, delta -> totalH += delta },
                )
            },
    ) {
        // Layer 1: Completely independent customizable wallpaper + readability scrim
        WallpaperLayer(
            config = wallpaperConfig,
            isDarkTheme = isDarkTheme,
        )

        // Layer 2: Independent toggleable ambient visual effects
        AetherAmbientEffectsOverlay(
            config = effectsConfig,
            isDarkBackdrop = isDarkBackdrop,
        )

        // Layer 3: Independent minimalist UI layer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = AetherSpacing.Lg),
        ) {
            Spacer(modifier = Modifier.height(AetherSpacing.Xl))

            // Top anchor: Elevated animated clock + minimalist battery/settings pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AetherClockDisplay(
                    hoursText = state.clock.time.format(HOUR_FMT),
                    minutesText = state.clock.time.format(MIN_FMT),
                    dateText = state.clock.date.format(DATE_FMT),
                    primaryColor = primaryInk,
                    secondaryColor = secondaryInk,
                    animationsEnabled = prefs.clockAnimationsEnabled && !prefs.reduceAnimations,
                    textShadowEnabled = prefs.textShadowEnabled && prefs.wallpaperId != "solid",
                    isDarkBackdrop = isDarkBackdrop,
                )

                // Minimal frosted monochrome battery pill -> taps into Settings
                Surface(
                    shape = CircleShape,
                    color = chipSurface,
                    border = BorderStroke(AetherSize.Hairline, chipBorder),
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onOpenSettings),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        state.battery.isCharging -> AetherColors.Success
                                        state.battery.percent <= 20 -> AetherColors.Warning
                                        else -> if (isDarkBackdrop) Color(0xFFD5DCE4) else Color(0xFF39424E)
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
            }

            // Reorder mode helper chip
            if (reorderMode) {
                Spacer(modifier = Modifier.height(AetherSpacing.SmMd))
                Surface(
                    shape = AetherShapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(AetherSize.Hairline, AetherThemeTokens.colors.accent),
                    modifier = Modifier
                        .clip(AetherShapes.small)
                        .clickable {
                            reorderMode = false
                            viewModel.persistFavoriteOrder(draftFavorites.toList())
                        },
                ) {
                    Text(
                        text = "Drag favorites to reorder · Tap when done",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Thumb-zone favorites + folder shortcuts
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(vertical = AetherSpacing.Sm),
                verticalArrangement = Arrangement.spacedBy(2.dp),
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
                        size = AetherSize.HomeIcon,
                    )

                    AetherFavoriteAppRow(
                        label = app.displayLabel,
                        iconBitmap = if (state.showIconsOnHome) icon else null,
                        fallbackIconRes = if (state.showIconsOnHome) DsR.drawable.ic_aether_apps else null,
                        iconTint = primaryInk,
                        iconContainerColor = chipSurface,
                        iconBorderColor = chipBorder,
                        labelColor = primaryInk,
                        secondaryColor = secondaryInk,
                        textShadow = labelShadow,
                        hasNotification = state.notificationDotsEnabled &&
                            (state.notificationCounts[app.packageName] ?: 0) > 0,
                        trailingHint = if (reorderMode) "Drag" else null,
                        onClick = {
                            if (!reorderMode) viewModel.launchApp(app)
                        },
                        onLongClick = {
                            if (!reorderMode) {
                                if (state.hapticGesturesEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                contextApp = app
                            }
                        },
                        modifier = Modifier
                            .aetherListEntrance(
                                index = index,
                                enabled = prefs.listAnimationsEnabled && !prefs.reduceAnimations,
                            )
                            .animateItem()
                            .zIndex(if (isDragging) 1f else 0f)
                            .graphicsLayer {
                                translationY = if (isDragging) draggingOffsetY else 0f
                                scaleX = if (isDragging) 1.02f else 1f
                                scaleY = if (isDragging) 1.02f else 1f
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
                                } else {
                                    Modifier
                                }
                            ),
                    )
                }

                itemsIndexed(
                    items = state.folders,
                    key = { _, folder -> "folder:${folder.id}" },
                    contentType = { _, _ -> "folder" },
                ) { idx, folder ->
                    AetherFavoriteAppRow(
                        label = folder.title,
                        fallbackIconRes = DsR.drawable.ic_aether_folder,
                        iconTint = AetherThemeTokens.colors.accent,
                        iconContainerColor = chipSurface,
                        iconBorderColor = chipBorder,
                        labelColor = primaryInk,
                        secondaryColor = secondaryInk,
                        textShadow = labelShadow,
                        iconShape = AetherShapes.medium,
                        trailingCount = folder.itemKeys.size,
                        onClick = { activeFolderId = folder.id },
                        modifier = Modifier
                            .aetherListEntrance(
                                index = draftFavorites.size + idx,
                                enabled = prefs.listAnimationsEnabled && !prefs.reduceAnimations,
                            )
                            .animateItem(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(AetherSpacing.Md))

            // Bottom thumb bar: Frosted wallpaper-independent Search pill + Drawer trigger
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = AetherSpacing.Md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(AetherSize.SearchPillHeight)
                        .clip(AetherShapes.medium)
                        .clickable(role = Role.Button, onClick = onOpenSearch),
                    shape = AetherShapes.medium,
                    color = chipSurface,
                    border = BorderStroke(AetherSize.Hairline, chipBorder),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = AetherSpacing.Md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AetherSpacing.SmMd),
                    ) {
                        Icon(
                            painter = painterResource(DsR.drawable.ic_aether_search),
                            contentDescription = null,
                            tint = secondaryInk,
                            modifier = Modifier.size(AetherSize.IconGlyph),
                        )
                        Text(
                            text = "Search apps or swipe up",
                            style = MaterialTheme.typography.bodyMedium,
                            color = secondaryInk,
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .size(AetherSize.SearchPillHeight)
                        .clip(AetherShapes.medium)
                        .clickable(role = Role.Button, onClick = onOpenDrawer),
                    shape = AetherShapes.medium,
                    color = chipSurface,
                    border = BorderStroke(AetherSize.Hairline, chipBorder),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(DsR.drawable.ic_aether_apps),
                            contentDescription = "Open app drawer",
                            tint = primaryInk,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Folder Bottom Sheet overlay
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
                )
            }
        }

        // Long-press app actions sheet
        contextApp?.let { app ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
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
                        title = "Add to new folder",
                        leadingIconRes = DsR.drawable.ic_aether_folder,
                        onClick = {
                            folderDialogTargetApp = app
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "Remove from home",
                        leadingIconRes = DsR.drawable.ic_aether_pin,
                        onClick = {
                            viewModel.unpinFromHome(app)
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "Hide app",
                        leadingIconRes = DsR.drawable.ic_aether_eye_off,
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
                        title = "Aether settings",
                        leadingIconRes = DsR.drawable.ic_aether_settings,
                        onClick = {
                            contextApp = null
                            onOpenSettings()
                        },
                    )
                }
            }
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
