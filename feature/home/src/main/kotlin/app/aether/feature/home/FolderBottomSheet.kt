package app.aether.feature.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.zIndex
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherAppTile
import app.aether.core.designsystem.component.AetherBottomSheetCard
import app.aether.core.designsystem.component.AetherEmptyState
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherIconTile
import app.aether.core.designsystem.component.AetherPrimaryButton
import app.aether.core.designsystem.component.AetherSecondaryButton
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry
import app.aether.core.model.FolderInfo
import kotlinx.collections.immutable.ImmutableList

private val AURORA_SCRIM = Color(0xFF000000)

/**
 * Redesigned Aether Aurora Folder Sheet — open velvety navy surface,
 * luminous drag pill, borderless tonal input, and lazy icon pickers.
 */
@Composable
fun FolderBottomSheetOverlay(
    folder: FolderInfo,
    allApps: ImmutableList<AppEntry>,
    onDismiss: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onRenameFolder: (String) -> Unit,
    onDeleteFolder: () -> Unit,
    onAddApp: (String) -> Unit,
    onRemoveApp: (String) -> Unit,
    onReorderApps: (List<String>) -> Unit = {},
    hapticEnabled: Boolean = true,
    animationScale: Float = 1.0f,
    modifier: Modifier = Modifier,
) {
    val appByKey = remember(allApps) { allApps.associateBy { it.key } }
    val folderApps = remember(folder.itemKeys, appByKey) {
        folder.itemKeys.mapNotNull { appByKey[it] }
    }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    var showRename by remember { mutableStateOf(false) }
    var showAddPicker by remember { mutableStateOf(false) }
    var reorderMode by remember { mutableStateOf(false) }
    val dragOffsetY = remember { Animatable(0f) }

    BackHandler(enabled = showRename || showAddPicker || reorderMode) {
        when {
            showRename -> showRename = false
            showAddPicker -> showAddPicker = false
            reorderMode -> reorderMode = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AURORA_SCRIM.copy(alpha = 0.64f))
            .clickable(onClick = onDismiss)
            .safeDrawingPadding()
            .imePadding()
            .padding(horizontal = AetherSpacing.PageMargin, vertical = AetherSpacing.Md),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AetherBottomSheetCard(
            title = folder.title,
            subtitleMono = "${folderApps.size} ${if (folderApps.size == 1) "app" else "apps"}",
            onClose = onDismiss,
            headerActions = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (folderApps.size > 1) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (reorderMode) AetherThemeTokens.colors.accent
                                    else AetherThemeTokens.colors.cyan.copy(alpha = 0.14f),
                                )
                                .clickable(role = Role.Button) {
                                    if (hapticEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    reorderMode = !reorderMode
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (reorderMode) "Done" else "Reorder",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (reorderMode) MaterialTheme.colorScheme.onPrimary
                                else AetherThemeTokens.colors.cyan,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(AetherThemeTokens.colors.accent.copy(alpha = 0.14f))
                            .clickable(role = Role.Button) { showRename = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(DsR.drawable.ic_aether_edit),
                            contentDescription = "Rename folder",
                            tint = AetherThemeTokens.colors.accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            },
            footerHint = if (reorderMode) "Hold & drag or tap arrows to rearrange" else "Long-press app to remove · Swipe down to close",
            modifier = Modifier
                .graphicsLayer { translationY = dragOffsetY.value.coerceAtLeast(0f) }
                .clickable(enabled = false) {}
                .pointerInput(onDismiss, animationScale) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragOffsetY.value > 140f) {
                                onDismiss()
                            } else {
                                scope.launch {
                                    if (animationScale > 0f) {
                                        dragOffsetY.animateTo(
                                            0f,
                                            animationSpec = spring(
                                                dampingRatio = Spring.DampingRatioNoBouncy,
                                                stiffness = Spring.StiffnessMediumLow,
                                            ),
                                        )
                                    } else {
                                        dragOffsetY.snapTo(0f)
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                if (animationScale > 0f) {
                                    dragOffsetY.animateTo(0f, spring(stiffness = Spring.StiffnessMedium))
                                } else {
                                    dragOffsetY.snapTo(0f)
                                }
                            }
                        },
                        onVerticalDrag = { _, delta ->
                            val next = (dragOffsetY.value + delta).coerceAtLeast(0f)
                            scope.launch { dragOffsetY.snapTo(next) }
                        },
                    )
                },
        ) {
            if (folderApps.isEmpty()) {
                AetherEmptyState(
                    title = "Empty folder",
                    message = "Add apps to keep your home screen calm.",
                    iconRes = DsR.drawable.ic_aether_folder,
                )
            } else if (reorderMode) {
                val draftApps = remember(folderApps) {
                    mutableStateListOf<AppEntry>().apply { addAll(folderApps) }
                }
                var draggingIdx by remember { mutableStateOf<Int?>(null) }
                var dragOffsetPx by remember { mutableFloatStateOf(0f) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                ) {
                    itemsIndexed(
                        items = draftApps,
                        key = { _, app -> app.key },
                    ) { idx, app ->
                        val isDragging = draggingIdx == idx
                        val icon = rememberLazyAppIcon(
                            appKey = app.key,
                            packageName = app.packageName,
                            activityName = app.activityName,
                            userSerial = app.userSerial,
                            versionCode = app.lastUpdatedMs,
                            size = 30.dp,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .zIndex(if (isDragging) 1f else 0f)
                                .graphicsLayer {
                                    translationY = if (isDragging) dragOffsetPx else 0f
                                    scaleX = if (isDragging) 1.03f else 1f
                                    scaleY = if (isDragging) 1.03f else 1f
                                }
                                .pointerInput(app.key) {
                                    val rowHeightPx = 48.dp.toPx()
                                    detectDragGesturesAfterLongPress(
                                        onDragStart = {
                                            val cur = draftApps.indexOfFirst { it.key == app.key }
                                            if (cur >= 0) {
                                                if (hapticEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                draggingIdx = cur
                                                dragOffsetPx = 0f
                                            }
                                        },
                                        onDragEnd = {
                                            draggingIdx = null
                                            dragOffsetPx = 0f
                                            onReorderApps(draftApps.map { it.key })
                                        },
                                        onDragCancel = {
                                            draggingIdx = null
                                            dragOffsetPx = 0f
                                        },
                                        onDrag = { change, amount ->
                                            change.consume()
                                            val cur = draggingIdx ?: return@detectDragGesturesAfterLongPress
                                            dragOffsetPx += amount.y
                                            if (dragOffsetPx > rowHeightPx * 0.6f && cur < draftApps.lastIndex) {
                                                val moved = draftApps.removeAt(cur)
                                                draftApps.add(cur + 1, moved)
                                                draggingIdx = cur + 1
                                                dragOffsetPx -= rowHeightPx
                                                if (hapticEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            } else if (dragOffsetPx < -rowHeightPx * 0.6f && cur > 0) {
                                                val moved = draftApps.removeAt(cur)
                                                draftApps.add(cur - 1, moved)
                                                draggingIdx = cur - 1
                                                dragOffsetPx += rowHeightPx
                                                if (hapticEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        },
                                    )
                                }
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AetherIconTile(
                                size = 30.dp,
                                shape = AetherShapes.small,
                                bitmap = icon,
                                iconRes = if (icon == null) DsR.drawable.ic_aether_apps else null,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = app.displayLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "↑",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (idx > 0) AetherThemeTokens.colors.cyan
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(enabled = idx > 0) {
                                        if (hapticEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val moved = draftApps.removeAt(idx)
                                        draftApps.add(idx - 1, moved)
                                        onReorderApps(draftApps.map { it.key })
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                            Text(
                                text = "↓",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (idx < draftApps.lastIndex) AetherThemeTokens.colors.cyan
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(enabled = idx < draftApps.lastIndex) {
                                        if (hapticEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val moved = draftApps.removeAt(idx)
                                        draftApps.add(idx + 1, moved)
                                        onReorderApps(draftApps.map { it.key })
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                            Text(
                                text = "✕",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable {
                                        if (hapticEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onRemoveApp(app.key)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                        AetherHairlineDivider()
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(AetherSpacing.SmMd),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                ) {
                    items(
                        items = folderApps,
                        key = { it.key },
                        contentType = { "folder_tile" },
                    ) { app ->
                        val icon = rememberLazyAppIcon(
                            appKey = app.key,
                            packageName = app.packageName,
                            activityName = app.activityName,
                            userSerial = app.userSerial,
                            versionCode = app.lastUpdatedMs,
                            size = AetherSize.IconTile,
                        )
                        AetherAppTile(
                            label = app.displayLabel,
                            iconBitmap = icon,
                            fallbackIconRes = if (icon == null) DsR.drawable.ic_aether_apps else null,
                            onClick = {
                                onLaunchApp(app)
                                onDismiss()
                            },
                            onLongClick = { onRemoveApp(app.key) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(AetherSpacing.Md))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(AetherSpacing.Sm))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                    .clickable(role = Role.Button) { showAddPicker = true }
                    .padding(horizontal = 6.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(AetherThemeTokens.colors.cyan.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_add),
                        contentDescription = null,
                        tint = AetherThemeTokens.colors.cyan,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = "Add app to folder",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = AetherThemeTokens.colors.cyan,
                )
            }
        }
    }

    if (showRename) {
        FolderNameDialog(
            title = "Rename folder",
            initialName = folder.title,
            confirmText = "Save",
            secondaryActionText = "Delete",
            onSecondaryAction = {
                showRename = false
                onDeleteFolder()
                onDismiss()
            },
            onConfirm = { newName ->
                onRenameFolder(newName)
                showRename = false
            },
            onDismiss = { showRename = false },
        )
    }

    if (showAddPicker) {
        val candidates = remember(allApps, folder.itemKeys) {
            allApps.filter { it.key !in folder.itemKeys }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AURORA_SCRIM.copy(alpha = 0.72f))
                .clickable { showAddPicker = false }
                .safeDrawingPadding()
                .imePadding()
                .padding(AetherSpacing.PageMargin),
            contentAlignment = Alignment.BottomCenter,
        ) {
            AetherBottomSheetCard(
                title = "Add to ${folder.title}",
                subtitleMono = "${candidates.size} available",
                onClose = { showAddPicker = false },
                modifier = Modifier.clickable(enabled = false) {},
            ) {
                LazyColumn(modifier = Modifier.heightIn(max = 340.dp)) {
                    items(
                        items = candidates,
                        key = { it.key },
                        contentType = { "picker_app" },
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
                                    onAddApp(app.key)
                                    showAddPicker = false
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
                                contentDescription = null,
                                tint = AetherThemeTokens.colors.accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        AetherHairlineDivider()
                    }
                }
            }
        }
    }
}

@Composable
fun FolderNameDialog(
    title: String,
    initialName: String,
    confirmText: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    var text by remember(initialName) { mutableStateOf(initialName) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AURORA_SCRIM.copy(alpha = 0.72f))
            .clickable(onClick = onDismiss)
            .safeDrawingPadding()
            .imePadding()
            .padding(AetherSpacing.Lg),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(MaterialTheme.colorScheme.surface)
                .clickable(enabled = false) {}
                .padding(24.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(AetherSpacing.Md))

            // Open borderless tonal pill input with luminous Aurora underline (zero rectangular box border)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AetherShapes.large)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)),
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = { text = it.take(28) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(AetherThemeTokens.colors.cyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(AetherThemeTokens.colors.accentBrush),
                )
            }

            Spacer(modifier = Modifier.height(AetherSpacing.Lg))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AetherSecondaryButton(
                    text = secondaryActionText ?: "Cancel",
                    onClick = { onSecondaryAction?.invoke() ?: onDismiss() },
                    modifier = Modifier.weight(1f),
                )
                AetherPrimaryButton(
                    text = confirmText,
                    enabled = text.isNotBlank(),
                    onClick = { onConfirm(text.trim()) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
