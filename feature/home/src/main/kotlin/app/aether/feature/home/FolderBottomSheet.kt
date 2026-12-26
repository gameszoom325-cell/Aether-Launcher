package app.aether.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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

private val AURORA_SCRIM = Color(0xFF040814)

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
    modifier: Modifier = Modifier,
) {
    val appByKey = remember(allApps) { allApps.associateBy { it.key } }
    val folderApps = remember(folder.itemKeys, appByKey) {
        folder.itemKeys.mapNotNull { appByKey[it] }
    }

    var showRename by remember { mutableStateOf(false) }
    var showAddPicker by remember { mutableStateOf(false) }
    var reorderMode by remember { mutableStateOf(false) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AURORA_SCRIM.copy(alpha = 0.64f))
            .clickable(onClick = onDismiss)
            .safeDrawingPadding()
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
                                .clickable(role = Role.Button) { reorderMode = !reorderMode }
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
            footerHint = if (reorderMode) "Tap arrows to rearrange · Swipe down to close" else "Long-press app to remove · Swipe down to close",
            modifier = Modifier
                .graphicsLayer { translationY = dragOffsetY.coerceAtLeast(0f) }
                .clickable(enabled = false) {}
                .pointerInput(onDismiss) {
                    detectVerticalDragGestures(
                        onDragEnd = {
                            if (dragOffsetY > 140f) onDismiss() else dragOffsetY = 0f
                        },
                        onDragCancel = { dragOffsetY = 0f },
                        onVerticalDrag = { _, delta ->
                            if (dragOffsetY + delta >= 0f) dragOffsetY += delta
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
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                ) {
                    items(
                        items = folderApps,
                        key = { it.key },
                    ) { app ->
                        val idx = folderApps.indexOfFirst { it.key == app.key }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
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
                                        val mutable = folderApps.map { it.key }.toMutableList()
                                        val moved = mutable.removeAt(idx)
                                        mutable.add(idx - 1, moved)
                                        onReorderApps(mutable)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                            Text(
                                text = "↓",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (idx < folderApps.lastIndex) AetherThemeTokens.colors.cyan
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(enabled = idx < folderApps.lastIndex) {
                                        val mutable = folderApps.map { it.key }.toMutableList()
                                        val moved = mutable.removeAt(idx)
                                        mutable.add(idx + 1, moved)
                                        onReorderApps(mutable)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                            Text(
                                text = "✕",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { onRemoveApp(app.key) }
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
