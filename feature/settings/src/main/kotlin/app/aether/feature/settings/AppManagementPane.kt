package app.aether.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherIconTile
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry

private enum class AppMgmtTab(val label: String) {
    HIDDEN("Hidden"),
    FAVORITES("Favorites"),
    ORDER("Order"),
    ALL("All"),
}

@Composable
internal fun AppManagementPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    var tab by remember { mutableStateOf(AppMgmtTab.HIDDEN) }
    var filterQuery by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<AppEntry?>(null) }
    var renameDraft by remember { mutableStateOf("") }

    val q = filterQuery.trim().lowercase()
    val hiddenApps = remember(state.allApps, q) {
        state.allApps.filter { it.isHidden && (q.isEmpty() || matchesQuery(it, q)) }
    }
    val totalHiddenCount = remember(state.allApps) { state.allApps.count { it.isHidden } }

    val homeFavorites = remember(state.allApps, q) {
        state.allApps
            .filter { it.isPinnedHome && !it.isHidden && (q.isEmpty() || matchesQuery(it, q)) }
            .sortedWith(compareBy<AppEntry> { it.homeRank }.thenBy { it.displayLabel.lowercase() })
    }
    val drawerFavorites = remember(state.allApps, q) {
        state.allApps
            .filter { it.isPinnedDrawer && !it.isHidden && (q.isEmpty() || matchesQuery(it, q)) }
            .sortedWith(compareBy<AppEntry> { it.drawerRank }.thenBy { it.displayLabel.lowercase() })
    }
    val totalFavoritesCount = remember(state.allApps) {
        state.allApps.count { (it.isPinnedHome || it.isPinnedDrawer) && !it.isHidden }
    }

    val customOrderedApps = remember(state.allApps, state.prefs.drawerCustomOrder, q) {
        val rankMap = state.prefs.drawerCustomOrder.withIndex().associate { (i, k) -> k to i }
        state.allApps
            .filter { !it.isHidden && (q.isEmpty() || matchesQuery(it, q)) }
            .sortedWith(
                compareBy<AppEntry> { rankMap[it.key] ?: Int.MAX_VALUE }
                    .thenBy { it.displayLabel.lowercase() },
            )
    }

    val filteredAllApps = remember(state.allApps, q) {
        if (q.isEmpty()) state.allApps else state.allApps.filter { matchesQuery(it, q) }
    }

    Column(modifier = Modifier.fillMaxSize().imePadding()) {
        AetherTopBar(
            title = "App Management",
            onBack = onBack,
            trailingAction = when {
                tab == AppMgmtTab.HIDDEN && totalHiddenCount > 0 -> {
                    {
                        Text(
                            text = "Restore all",
                            style = MaterialTheme.typography.labelLarge,
                            color = AetherThemeTokens.colors.accent,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = viewModel::restoreAllHiddenApps)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                tab == AppMgmtTab.ORDER && state.prefs.drawerCustomOrder.isNotEmpty() -> {
                    {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelLarge,
                            color = AetherThemeTokens.colors.accent,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(role = Role.Button, onClick = viewModel::resetDrawerCustomOrder)
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
                else -> null
            },
        )

        Box(modifier = Modifier.padding(horizontal = AetherSpacing.PageMargin, vertical = 6.dp)) {
            AetherSearchPill(
                placeholder = "Filter installed apps…",
                query = filterQuery,
                onQueryChange = { filterQuery = it },
                onClear = { filterQuery = "" },
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            AppMgmtTab.entries.forEach { t ->
                val count = when (t) {
                    AppMgmtTab.HIDDEN -> totalHiddenCount
                    AppMgmtTab.FAVORITES -> totalFavoritesCount
                    AppMgmtTab.ORDER -> customOrderedApps.size
                    AppMgmtTab.ALL -> state.allApps.size
                }
                val selected = tab == t
                Column(
                    modifier = Modifier
                        .clickable(role = Role.Tab) { tab = t }
                        .padding(vertical = 4.dp),
                ) {
                    Text(
                        text = "${t.label} ($count)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = if (selected) MaterialTheme.colorScheme.onBackground
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .height(2.5.dp)
                            .width(if (selected) 32.dp else 0.dp)
                            .clip(CircleShape)
                            .background(AetherThemeTokens.colors.accentBrush),
                    )
                }
            }
        }

        AetherHairlineDivider()

        when (tab) {
            AppMgmtTab.HIDDEN -> {
                if (hiddenApps.isEmpty()) {
                    EmptyMgmtMessage(
                        text = if (q.isNotEmpty()) "No hidden apps match \"$filterQuery\"."
                        else "No hidden apps. Long-press any app in Home or Drawer to hide it. Hidden apps remain installed and accessible in Android Settings.",
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = AetherSpacing.PageMargin),
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            AetherSectionHeader(title = "Hidden from App Drawer")
                            Text(
                                text = "Hidden apps stay installed and accessible through Android Settings — launcher hiding never modifies package security.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            )
                        }
                        itemsIndexed(items = hiddenApps, key = { _, it -> "hid:${it.key}" }) { _, app ->
                            ManagedAppRow(
                                app = app,
                                viewModel = viewModel,
                                onRename = {
                                    renameTarget = app
                                    renameDraft = app.customLabel ?: app.label
                                },
                            )
                            AetherHairlineDivider()
                        }
                        item { Spacer(modifier = Modifier.height(AetherSpacing.Xl)) }
                    }
                }
            }

            AppMgmtTab.FAVORITES -> {
                if (homeFavorites.isEmpty() && drawerFavorites.isEmpty()) {
                    EmptyMgmtMessage(
                        text = if (q.isNotEmpty()) "No favorites match \"$filterQuery\"."
                        else "No favorite apps yet. Star apps in the All tab or long-press any app in the Drawer.",
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = AetherSpacing.PageMargin),
                    ) {
                        if (homeFavorites.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(8.dp))
                                AetherSectionHeader(title = "Home Favorites", trailingMono = "${homeFavorites.size}")
                            }
                            itemsIndexed(items = homeFavorites, key = { _, it -> "hfav:${it.key}" }) { idx, app ->
                                ReorderableAppRow(
                                    app = app,
                                    canMoveUp = idx > 0 && q.isEmpty(),
                                    canMoveDown = idx < homeFavorites.lastIndex && q.isEmpty(),
                                    onMoveUp = { viewModel.moveHomeFavorite(app.key, -1) },
                                    onMoveDown = { viewModel.moveHomeFavorite(app.key, 1) },
                                    trailingLabel = "Unpin",
                                    onTrailingClick = { viewModel.setAppHomePin(app.key, false) },
                                    onInfo = { viewModel.openAppInfo(app) },
                                )
                                AetherHairlineDivider()
                            }
                        }

                        if (drawerFavorites.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(14.dp))
                                AetherSectionHeader(title = "Drawer Favorites", trailingMono = "${drawerFavorites.size}")
                            }
                            itemsIndexed(items = drawerFavorites, key = { _, it -> "dfav:${it.key}" }) { idx, app ->
                                ReorderableAppRow(
                                    app = app,
                                    canMoveUp = idx > 0 && q.isEmpty(),
                                    canMoveDown = idx < drawerFavorites.lastIndex && q.isEmpty(),
                                    onMoveUp = { viewModel.moveDrawerFavorite(app.key, -1) },
                                    onMoveDown = { viewModel.moveDrawerFavorite(app.key, 1) },
                                    trailingLabel = "Unstar",
                                    onTrailingClick = { viewModel.setAppDrawerPin(app.key, false) },
                                    onInfo = { viewModel.openAppInfo(app) },
                                )
                                AetherHairlineDivider()
                            }
                        }
                        item { Spacer(modifier = Modifier.height(AetherSpacing.Xl)) }
                    }
                }
            }

            AppMgmtTab.ORDER -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = AetherSpacing.PageMargin),
                ) {
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        AetherSectionHeader(title = "Custom Drawer Order")
                        Text(
                            text = "Reorder apps below, then pick \"Custom\" sorting in Home & Drawer (or cycle Sort in the Drawer footer).",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                        )
                    }
                    itemsIndexed(items = customOrderedApps, key = { _, it -> "ord:${it.key}" }) { idx, app ->
                        ReorderableAppRow(
                            app = app,
                            canMoveUp = idx > 0 && q.isEmpty(),
                            canMoveDown = idx < customOrderedApps.lastIndex && q.isEmpty(),
                            onMoveUp = { viewModel.moveCustomDrawerApp(app.key, -1) },
                            onMoveDown = { viewModel.moveCustomDrawerApp(app.key, 1) },
                            trailingLabel = "#${idx + 1}",
                            onTrailingClick = null,
                            onInfo = { viewModel.openAppInfo(app) },
                        )
                        AetherHairlineDivider()
                    }
                    item { Spacer(modifier = Modifier.height(AetherSpacing.Xl)) }
                }
            }

            AppMgmtTab.ALL -> {
                if (filteredAllApps.isEmpty()) {
                    EmptyMgmtMessage(
                        text = "No apps match \"$filterQuery\".",
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = AetherSpacing.PageMargin),
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(8.dp))
                            AetherSectionHeader(title = "All Installed Apps", trailingMono = "${filteredAllApps.size}")
                        }
                        itemsIndexed(items = filteredAllApps, key = { _, it -> "all:${it.key}" }) { _, app ->
                            ManagedAppRow(
                                app = app,
                                viewModel = viewModel,
                                onRename = {
                                    renameTarget = app
                                    renameDraft = app.customLabel ?: app.label
                                },
                            )
                            AetherHairlineDivider()
                        }
                        item { Spacer(modifier = Modifier.height(AetherSpacing.Xl)) }
                    }
                }
            }
        }
    }

    renameTarget?.let { target ->
        Dialog(onDismissRequest = { renameTarget = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Custom App Label",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it.take(36) },
                    singleLine = true,
                    label = { Text("Display label") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    if (target.customLabel != null) {
                        Text(
                            text = "Reset",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable {
                                    viewModel.renameAppLabel(target.key, null)
                                    renameTarget = null
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { renameTarget = null }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                    Text(
                        text = "Save",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = AetherThemeTokens.colors.accent,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                viewModel.renameAppLabel(target.key, renameDraft)
                                renameTarget = null
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

private fun matchesQuery(app: AppEntry, q: String): Boolean =
    app.displayLabel.lowercase().contains(q) ||
        app.label.lowercase().contains(q) ||
        app.packageName.lowercase().contains(q)

@Composable
private fun EmptyMgmtMessage(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AetherSpacing.PageMargin),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ManagedAppRow(
    app: AppEntry,
    viewModel: SettingsViewModel,
    onRename: () -> Unit,
) {
    val icon = rememberLazyAppIcon(
        appKey = app.key,
        packageName = app.packageName,
        activityName = app.activityName,
        userSerial = app.userSerial,
        versionCode = app.lastUpdatedMs,
        size = 38.dp,
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AetherIconTile(
                size = 38.dp,
                shape = AetherShapes.medium,
                bitmap = icon,
                iconRes = if (icon == null) DsR.drawable.ic_aether_apps else null,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.displayLabel,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        if (app.customLabel != null) append("Original: ${app.label} · ")
                        append(app.packageName)
                        if (app.isWorkProfile) append(" · Work")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MiniActionText("Rename", AetherThemeTokens.colors.accent, onRename)
            MiniActionText(
                if (app.isPinnedHome) "Unpin" else "Home",
                AetherThemeTokens.colors.cyan,
            ) { viewModel.setAppHomePin(app.key, !app.isPinnedHome) }
            MiniActionText(
                if (app.isPinnedDrawer) "Unstar" else "Fav",
                AetherThemeTokens.colors.lavender,
            ) { viewModel.setAppDrawerPin(app.key, !app.isPinnedDrawer) }
            MiniActionText(
                if (app.isHidden) "Restore" else "Hide",
                if (app.isHidden) AetherThemeTokens.colors.success else MaterialTheme.colorScheme.onSurfaceVariant,
            ) { viewModel.setAppHidden(app.key, !app.isHidden) }
            MiniActionText("Info", MaterialTheme.colorScheme.onSurfaceVariant) { viewModel.openAppInfo(app) }
            MiniActionText("Uninstall", MaterialTheme.colorScheme.error) { viewModel.requestUninstall(app) }
        }
    }
}

@Composable
private fun ReorderableAppRow(
    app: AppEntry,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    trailingLabel: String,
    onTrailingClick: (() -> Unit)?,
    onInfo: () -> Unit,
) {
    val icon = rememberLazyAppIcon(
        appKey = app.key,
        packageName = app.packageName,
        activityName = app.activityName,
        userSerial = app.userSerial,
        versionCode = app.lastUpdatedMs,
        size = 34.dp,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onInfo)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        AetherIconTile(
            size = 34.dp,
            shape = AetherShapes.medium,
            bitmap = icon,
            iconRes = if (icon == null) DsR.drawable.ic_aether_apps else null,
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.displayLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = "↑",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (canMoveUp) AetherThemeTokens.colors.cyan
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
            modifier = Modifier
                .clip(CircleShape)
                .clickable(enabled = canMoveUp, onClick = onMoveUp)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
        Text(
            text = "↓",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = if (canMoveDown) AetherThemeTokens.colors.cyan
            else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.25f),
            modifier = Modifier
                .clip(CircleShape)
                .clickable(enabled = canMoveDown, onClick = onMoveDown)
                .padding(horizontal = 8.dp, vertical = 4.dp),
        )
        if (onTrailingClick != null) {
            MiniActionText(trailingLabel, AetherThemeTokens.colors.lavender, onTrailingClick)
        } else {
            Text(
                text = trailingLabel,
                style = AetherThemeTokens.extraTypography.monoSmall,
                color = AetherThemeTokens.colors.accent,
            )
        }
    }
}

@Composable
private fun MiniActionText(
    label: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
        color = color,
        modifier = Modifier
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 2.dp),
    )
}
