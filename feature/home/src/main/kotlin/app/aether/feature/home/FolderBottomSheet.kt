package app.aether.feature.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherAppTile
import app.aether.core.designsystem.component.AetherBottomSheetCard
import app.aether.core.designsystem.component.AetherCard
import app.aether.core.designsystem.component.AetherEmptyState
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherPrimaryButton
import app.aether.core.designsystem.component.AetherSecondaryButton
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry
import app.aether.core.model.FolderInfo
import kotlinx.collections.immutable.ImmutableList

/**
 * Bottom-anchored Folder Sheet matching Stitch `folder_view`.
 * Supports launch, swipe-down to dismiss, rename, delete, and adding/removing apps.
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
    modifier: Modifier = Modifier,
) {
    val appByKey = remember(allApps) { allApps.associateBy { it.key } }
    val folderApps = remember(folder.itemKeys, appByKey) {
        folder.itemKeys.mapNotNull { appByKey[it] }
    }

    var showRename by remember { mutableStateOf(false) }
    var showAddPicker by remember { mutableStateOf(false) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.56f))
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
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { showRename = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_edit),
                        contentDescription = "Rename folder",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            },
            footerHint = "Swipe down to close",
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
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
                    verticalArrangement = Arrangement.spacedBy(AetherSpacing.SmMd),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                ) {
                    items(items = folderApps, key = { it.key }) { app ->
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
                            fallbackIconRes = DsR.drawable.ic_aether_apps,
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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(AetherShapes.small)
                    .clickable(role = Role.Button) { showAddPicker = true }
                    .padding(vertical = AetherSpacing.Sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(DsR.drawable.ic_aether_add),
                    contentDescription = null,
                    tint = AetherThemeTokens.colors.accent,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(AetherSpacing.Sm))
                Text(
                    text = "Add app",
                    style = MaterialTheme.typography.labelLarge,
                    color = AetherThemeTokens.colors.accent,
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
                .background(Color.Black.copy(alpha = 0.65f))
                .clickable { showAddPicker = false }
                .safeDrawingPadding()
                .padding(AetherSpacing.PageMargin),
            contentAlignment = Alignment.BottomCenter,
        ) {
            AetherBottomSheetCard(
                title = "Add to ${folder.title}",
                onClose = { showAddPicker = false },
                modifier = Modifier.clickable(enabled = false) {},
            ) {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(items = candidates, key = { it.key }) { app ->
                        AetherSettingsRow(
                            title = app.displayLabel,
                            leadingIconRes = DsR.drawable.ic_aether_add,
                            onClick = {
                                onAddApp(app.key)
                                showAddPicker = false
                            },
                        )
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
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(onClick = onDismiss)
            .padding(AetherSpacing.Lg),
        contentAlignment = Alignment.Center,
    ) {
        AetherCard(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier.clickable(enabled = false) {},
        ) {
            Column(modifier = Modifier.padding(AetherSpacing.Lg)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(AetherSpacing.Md))
                Surface(
                    shape = AetherShapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(AetherSize.Hairline, AetherThemeTokens.colors.accent),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it.take(28) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(AetherThemeTokens.colors.accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AetherSpacing.Md, vertical = 14.dp),
                    )
                }
                Spacer(modifier = Modifier.height(AetherSpacing.Md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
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
}
