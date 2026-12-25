package app.aether.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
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
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherMotion
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry
import app.aether.core.model.FolderInfo
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TIME_FMT = DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())
private val DATE_FMT = DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault())

/**
 * Calm, one-handed Niagara-inspired Home Screen matching Stitch `home_screen`.
 * Wallpaper + readability scrim, top clock/date/battery anchor, thumb-zone favorites
 * with long-press drag-and-drop reorder, folders, and bottom search/drawer controls.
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
    val haptics = LocalHapticFeedback.current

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
            .background(AetherColors.DarkBackground)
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
        // Wallpaper + readability scrim (zero blur overhead!)
        if (state.wallpaperId != "solid") {
            Image(
                painter = painterResource(DsR.drawable.wallpaper_obsidian_ridge),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AetherColors.DarkBackground.copy(alpha = state.scrimAlpha)),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = AetherSpacing.PageMargin),
        ) {
            Spacer(modifier = Modifier.height(AetherSpacing.Lg))

            // Top anchor: Clock + Date + Battery pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = state.clock.time.format(TIME_FMT),
                        style = AetherThemeTokens.extraTypography.displayLargeTall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = state.clock.date.format(DATE_FMT),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Battery pill matching Stitch top-right indicator
                Surface(
                    shape = AetherShapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f),
                    border = BorderStroke(AetherSize.Hairline, AetherThemeTokens.colors.divider),
                    modifier = Modifier
                        .clip(AetherShapes.small)
                        .clickable(role = Role.Button, onClick = onOpenSettings),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.battery.isCharging) AetherColors.Success
                                    else if (state.battery.percent <= 20) AetherColors.Warning
                                    else AetherColors.Success,
                                ),
                        )
                        Text(
                            text = "${state.battery.percent}%",
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = MaterialTheme.colorScheme.onSurface,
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
                ) { _, folder ->
                    AetherFavoriteAppRow(
                        label = folder.title,
                        fallbackIconRes = DsR.drawable.ic_aether_folder,
                        iconTint = AetherThemeTokens.colors.accent,
                        iconShape = AetherShapes.medium,
                        trailingCount = folder.itemKeys.size,
                        onClick = { activeFolderId = folder.id },
                        modifier = Modifier.animateItem(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(AetherSpacing.Md))

            // Bottom thumb bar: Search pill + App drawer button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = AetherSpacing.Md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
            ) {
                AetherSearchPill(
                    placeholder = "Search apps or swipe up",
                    onClick = onOpenSearch,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    modifier = Modifier
                        .size(AetherSize.SearchPillHeight)
                        .clip(AetherShapes.medium)
                        .clickable(role = Role.Button, onClick = onOpenDrawer),
                    shape = AetherShapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(AetherSize.Hairline, AetherThemeTokens.colors.divider),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(DsR.drawable.ic_aether_apps),
                            contentDescription = "Open app drawer",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }

        // Folder Bottom Sheet overlay
        AnimatedVisibility(
            visible = activeFolder != null,
            enter = fadeIn(tween(AetherMotion.SURFACE_ENTER_MS)) +
                slideInVertically(tween(AetherMotion.SURFACE_ENTER_MS, easing = AetherMotion.SurfaceEnterEasing)) { it / 4 },
            exit = fadeOut(tween(AetherMotion.SURFACE_EXIT_MS)) +
                slideOutVertically(tween(AetherMotion.SURFACE_EXIT_MS, easing = AetherMotion.SurfaceExitEasing)) { it / 4 },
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
