package app.aether.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSegmentedControl
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.DrawerLayoutMode
import app.aether.core.model.DrawerSortMode
import app.aether.core.model.FolderStyle
import app.aether.core.model.HomeClockStyle
import app.aether.core.model.HomeLayoutMode
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.roundToInt

/**
 * Open, borderless Aurora customization pane for Home Screen, App Drawer,
 * Folders, and Search History — every toggle and slider persists to DataStore.
 */
@Composable
internal fun HomeDrawerSettingsPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val prefs = state.prefs

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(title = "Home & Drawer", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
        ) {
            // === HOME SCREEN ===
            AetherSectionHeader(title = "Home Screen")

            Text(
                text = "Clock style",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp, start = 4.dp),
            )
            val clockStyles = HomeClockStyle.entries
            AetherSegmentedControl(
                options = persistentListOf("Inline", "Stacked", "Minimal"),
                selectedIndex = clockStyles.indexOf(prefs.homeClockStyle).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setHomeClockStyle(clockStyles[idx]) },
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Home layout",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
            )
            val homeLayouts = HomeLayoutMode.entries
            AetherSegmentedControl(
                options = persistentListOf("List", "Grid"),
                selectedIndex = homeLayouts.indexOf(prefs.homeLayoutMode).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setHomeLayoutMode(homeLayouts[idx]) },
            )

            if (prefs.homeLayoutMode == HomeLayoutMode.GRID) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Home grid columns",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
                )
                AetherSegmentedControl(
                    options = persistentListOf("3", "4", "5"),
                    selectedIndex = (prefs.homeGridColumns - 3).coerceIn(0, 2),
                    onSelect = { idx -> viewModel.setHomeGridColumns(idx + 3) },
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            SettingSliderRow(
                label = "Home icon size",
                valueText = "${prefs.homeIconSizeDp} dp",
                value = prefs.homeIconSizeDp.toFloat(),
                range = 32f..56f,
                onValueChange = { viewModel.setHomeIconSizeDp(it.roundToInt()) },
            )
            SettingSliderRow(
                label = "Home spacing",
                valueText = "${prefs.homeRowSpacingDp} dp",
                value = prefs.homeRowSpacingDp.toFloat(),
                range = 0f..12f,
                onValueChange = { viewModel.setHomeRowSpacingDp(it.roundToInt()) },
            )

            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Show icons on Home",
                subtitle = "Disable for an ultra-minimal text-only Home.",
                trailingContent = {
                    AetherSwitch(
                        checked = prefs.showIconsOnHome,
                        onCheckedChange = viewModel::setShowIconsOnHome,
                    )
                },
            )
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Show labels on Home",
                subtitle = "Hide names for a clean icon-only layout.",
                trailingContent = {
                    AetherSwitch(
                        checked = prefs.homeShowLabels,
                        onCheckedChange = viewModel::setHomeShowLabels,
                    )
                },
            )

            Spacer(modifier = Modifier.height(24.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // === APP DRAWER ===
            AetherSectionHeader(title = "App Drawer")

            Text(
                text = "Drawer layout",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp, start = 4.dp),
            )
            val drawerLayouts = DrawerLayoutMode.entries
            AetherSegmentedControl(
                options = persistentListOf("List", "Grid"),
                selectedIndex = drawerLayouts.indexOf(prefs.drawerLayoutMode).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setDrawerLayoutMode(drawerLayouts[idx]) },
            )

            if (prefs.drawerLayoutMode == DrawerLayoutMode.GRID) {
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Drawer grid columns",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
                )
                AetherSegmentedControl(
                    options = persistentListOf("3", "4", "5"),
                    selectedIndex = (prefs.drawerGridColumns - 3).coerceIn(0, 2),
                    onSelect = { idx -> viewModel.setDrawerGridColumns(idx + 3) },
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "App sorting",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
            )
            val sorts = DrawerSortMode.entries
            AetherSegmentedControl(
                options = persistentListOf("A–Z", "Recent", "Z–A"),
                selectedIndex = sorts.indexOf(prefs.drawerSortMode).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setDrawerSortMode(sorts[idx]) },
            )

            Spacer(modifier = Modifier.height(8.dp))
            SettingSliderRow(
                label = "Drawer icon size",
                valueText = "${prefs.drawerIconSizeDp} dp",
                value = prefs.drawerIconSizeDp.toFloat(),
                range = 32f..56f,
                onValueChange = { viewModel.setDrawerIconSizeDp(it.roundToInt()) },
            )

            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Show labels in Drawer",
                trailingContent = {
                    AetherSwitch(
                        checked = prefs.drawerShowLabels,
                        onCheckedChange = viewModel::setDrawerShowLabels,
                    )
                },
            )
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Show Recent section",
                subtitle = "Recent or recently updated apps at the top.",
                trailingContent = {
                    AetherSwitch(
                        checked = prefs.drawerShowRecentSection,
                        onCheckedChange = viewModel::setDrawerShowRecentSection,
                    )
                },
            )
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Show Favorites section",
                subtitle = "Apps starred in the drawer appear first.",
                trailingContent = {
                    AetherSwitch(
                        checked = prefs.drawerShowFavoritesSection,
                        onCheckedChange = viewModel::setDrawerShowFavoritesSection,
                    )
                },
            )

            Spacer(modifier = Modifier.height(24.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // === FOLDERS & SEARCH ===
            AetherSectionHeader(title = "Folders & Search")
            Text(
                text = "Folder appearance",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp, bottom = 8.dp, start = 4.dp),
            )
            val folderStyles = FolderStyle.entries
            AetherSegmentedControl(
                options = persistentListOf("Squircle", "Pill", "Minimal"),
                selectedIndex = folderStyles.indexOf(prefs.folderStyle).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setFolderStyle(folderStyles[idx]) },
            )

            Spacer(modifier = Modifier.height(14.dp))
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Clear recent search history",
                subtitle = "${prefs.recentSearchQueries.size} saved local queries",
                enabled = prefs.recentSearchQueries.isNotEmpty(),
                onClick = viewModel::clearSearchHistory,
            )

            Spacer(modifier = Modifier.height(AetherSpacing.Xl))
        }
    }
}

@Composable
private fun SettingSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = valueText,
                style = AetherThemeTokens.extraTypography.monoSmall,
                color = AetherThemeTokens.colors.cyan,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = AetherThemeTokens.colors.cyan,
                activeTrackColor = AetherThemeTokens.colors.accent,
                inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
            ),
        )
    }
}
