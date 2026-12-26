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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry

private enum class AppMgmtTab(val label: String) {
    HIDDEN("Hidden"),
    FAVORITES("Favorites"),
    ALL("All Apps"),
}

@Composable
internal fun AppManagementPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    var tab by remember { mutableStateOf(AppMgmtTab.HIDDEN) }
    var renameTarget by remember { mutableStateOf<AppEntry?>(null) }
    var renameDraft by remember { mutableStateOf("") }

    val hiddenApps = remember(state.allApps) { state.allApps.filter { it.isHidden } }
    val favoriteApps = remember(state.allApps) { state.allApps.filter { it.isPinnedHome && !it.isHidden } }
    val visibleList = when (tab) {
        AppMgmtTab.HIDDEN -> hiddenApps
        AppMgmtTab.FAVORITES -> favoriteApps
        AppMgmtTab.ALL -> state.allApps
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(
            title = "App Management",
            onBack = onBack,
            trailingAction = if (tab == AppMgmtTab.HIDDEN && hiddenApps.isNotEmpty()) {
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
            } else null,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AetherSpacing.PageMargin, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            AppMgmtTab.entries.forEach { t ->
                val count = when (t) {
                    AppMgmtTab.HIDDEN -> hiddenApps.size
                    AppMgmtTab.FAVORITES -> favoriteApps.size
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
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = if (selected) MaterialTheme.colorScheme.onBackground
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .height(2.5.dp)
                            .width(if (selected) 36.dp else 0.dp)
                            .clip(CircleShape)
                            .background(AetherThemeTokens.colors.accentBrush),
                    )
                }
            }
        }

        AetherHairlineDivider()

        if (visibleList.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = AetherSpacing.PageMargin),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = when (tab) {
                        AppMgmtTab.HIDDEN -> "No hidden apps. Long-press any app in Home or Drawer to hide it."
                        AppMgmtTab.FAVORITES -> "No pinned favorites yet. Pin apps from App Drawer or All Apps."
                        AppMgmtTab.ALL -> "No indexed apps yet."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = AetherSpacing.PageMargin),
            ) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    AetherSectionHeader(
                        title = when (tab) {
                            AppMgmtTab.HIDDEN -> "Hidden from App Drawer"
                            AppMgmtTab.FAVORITES -> "Pinned on Home"
                            AppMgmtTab.ALL -> "Manage Labels, Pins & Visibility"
                        },
                    )
                }
                items(items = visibleList, key = { it.key }) { app ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp, horizontal = 4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = app.displayLabel,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (app.customLabel != null) "Original: ${app.label}" else app.packageName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                text = "Rename",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = AetherThemeTokens.colors.accent,
                                modifier = Modifier.clickable {
                                    renameTarget = app
                                    renameDraft = app.customLabel ?: app.label
                                },
                            )
                            Text(
                                text = if (app.isPinnedHome) "Unpin Home" else "Pin Home",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = AetherThemeTokens.colors.cyan,
                                modifier = Modifier.clickable {
                                    viewModel.setAppHomePin(app.key, !app.isPinnedHome)
                                },
                            )
                            Text(
                                text = if (app.isHidden) "Restore" else "Hide",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (app.isHidden) AetherThemeTokens.colors.success
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clickable {
                                    viewModel.setAppHidden(app.key, !app.isHidden)
                                },
                            )
                        }
                    }
                    AetherHairlineDivider()
                }
                item { Spacer(modifier = Modifier.height(AetherSpacing.Xl)) }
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
