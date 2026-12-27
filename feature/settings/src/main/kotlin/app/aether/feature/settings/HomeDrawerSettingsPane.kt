package app.aether.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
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
            // Live Personalization Preview (font, clock style/scale, date, icons, colors, wallpaper, folder style)
            val previewShape = when (prefs.folderStyle) {
                FolderStyle.SQUIRCLE -> RoundedCornerShape(14.dp)
                FolderStyle.PILL -> CircleShape
                FolderStyle.MINIMAL -> RectangleShape
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .clip(RoundedCornerShape(22.dp)),
            ) {
                val isDark = when (prefs.themePolarity) {
                    app.aether.core.model.ThemePolarity.DARK -> true
                    app.aether.core.model.ThemePolarity.LIGHT -> false
                    app.aether.core.model.ThemePolarity.SYSTEM -> isSystemInDarkTheme()
                }
                val homeBmp = app.aether.core.designsystem.effects.LocalCustomWallpaperBitmap.current
                app.aether.core.designsystem.effects.WallpaperLayer(
                    config = app.aether.core.designsystem.effects.WallpaperLayerConfig(
                        wallpaperId = prefs.wallpaperId,
                        customBitmap = homeBmp,
                        scrimAlpha = prefs.scrimAlpha,
                        blurDp = prefs.wallpaperBlurDp,
                        opacity = prefs.wallpaperOpacity,
                        gradientVignetteEnabled = prefs.gradientVignetteEnabled,
                    ),
                    isDarkTheme = isDark,
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    app.aether.core.designsystem.effects.AetherClockDisplay(
                        hoursText = "09",
                        minutesText = "41",
                        dateText = when (prefs.homeDateFormat) {
                            app.aether.core.model.HomeDateFormat.SHORT_UPPER -> "SAT · DEC 26"
                            app.aether.core.model.HomeDateFormat.FULL -> "Saturday, December 26"
                            app.aether.core.model.HomeDateFormat.NUMERIC -> "26/12/2026"
                            app.aether.core.model.HomeDateFormat.HIDDEN -> ""
                        },
                        primaryColor = Color.White,
                        secondaryColor = AetherThemeTokens.colors.lavender,
                        accentColor = AetherThemeTokens.colors.cyan,
                        styleOption = when (prefs.homeClockStyle) {
                            HomeClockStyle.INLINE -> app.aether.core.designsystem.effects.ClockStyleOption.INLINE
                            HomeClockStyle.STACKED -> app.aether.core.designsystem.effects.ClockStyleOption.STACKED
                            HomeClockStyle.MINIMAL -> app.aether.core.designsystem.effects.ClockStyleOption.MINIMAL
                        },
                        clockScale = (prefs.homeClockScale * 0.62f).coerceIn(0.45f, 0.90f),
                        showDate = prefs.homeDateFormat != app.aether.core.model.HomeDateFormat.HIDDEN,
                        animationsEnabled = false,
                        textShadowEnabled = prefs.textShadowEnabled,
                        isDarkBackdrop = true,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        repeat(minOf(prefs.homeGridColumns, 4)) { idx ->
                            Box(
                                modifier = Modifier
                                    .size((prefs.homeIconSizeDp * 0.62f).dp)
                                    .clip(previewShape)
                                    .background(
                                        if (idx == 3) AetherThemeTokens.colors.violet.copy(alpha = 0.40f)
                                        else AetherThemeTokens.colors.accent.copy(alpha = 0.28f),
                                    ),
                            )
                        }
                        if (prefs.homeShowLabels) {
                            Text(
                                text = "${prefs.homeGridColumns} cols · ${prefs.homeIconSizeDp}dp",
                                style = AetherThemeTokens.extraTypography.monoSmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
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

            SettingSliderRow(
                label = "Clock size",
                valueText = "${(prefs.homeClockScale * 100).toInt()}%",
                value = prefs.homeClockScale,
                range = 0.75f..1.40f,
                onValueChange = viewModel::setHomeClockScale,
            )

            Text(
                text = "Date display",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 8.dp, bottom = 8.dp, start = 4.dp),
            )
            val dateFormats = app.aether.core.model.HomeDateFormat.entries
            AetherSegmentedControl(
                options = persistentListOf("Short", "Full", "Numeric", "Hidden"),
                selectedIndex = dateFormats.indexOf(prefs.homeDateFormat).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setHomeDateFormat(dateFormats[idx]) },
            )

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Home widget strip position",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
            )
            val widgetPositions = app.aether.core.model.HomeWidgetPosition.entries
            AetherSegmentedControl(
                options = persistentListOf("Hidden", "Above", "Bottom"),
                selectedIndex = widgetPositions.indexOf(prefs.homeWidgetPosition).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setHomeWidgetPosition(widgetPositions[idx]) },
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
            androidx.compose.foundation.layout.FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                DrawerSortMode.entries.forEach { mode ->
                    app.aether.core.designsystem.component.AetherChip(
                        label = mode.label,
                        selected = prefs.drawerSortMode == mode,
                        onClick = { viewModel.setDrawerSortMode(mode) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            SettingSliderRow(
                label = "Drawer icon size",
                valueText = "${prefs.drawerIconSizeDp} dp",
                value = prefs.drawerIconSizeDp.toFloat(),
                range = 32f..56f,
                onValueChange = { viewModel.setDrawerIconSizeDp(it.roundToInt()) },
            )
            SettingSliderRow(
                label = "App name text size",
                valueText = "${(prefs.drawerLabelScale * 100).roundToInt()}%",
                value = prefs.drawerLabelScale,
                range = 0.80f..1.35f,
                onValueChange = viewModel::setDrawerLabelScale,
            )
            SettingSliderRow(
                label = "Section spacing",
                valueText = "${prefs.drawerSectionSpacingDp} dp",
                value = prefs.drawerSectionSpacingDp.toFloat(),
                range = 4f..28f,
                onValueChange = { viewModel.setDrawerSectionSpacingDp(it.roundToInt()) },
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
                title = "Categorized app sections",
                subtitle = "Group apps offline (Communication, Media, Tools, etc.).",
                trailingContent = {
                    AetherSwitch(
                        checked = prefs.drawerShowCategories,
                        onCheckedChange = viewModel::setDrawerShowCategories,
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
            Text(
                text = "Folder icon preview",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 8.dp, start = 4.dp),
            )
            val previewModes = app.aether.core.model.FolderIconPreviewMode.entries
            AetherSegmentedControl(
                options = persistentListOf("2×2 Grid", "Stack", "Letter"),
                selectedIndex = previewModes.indexOf(prefs.folderIconPreviewMode).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setFolderIconPreviewMode(previewModes[idx]) },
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
    var isDragging by remember { mutableStateOf(false) }
    var draftValue by remember(value) { mutableStateOf(value) }
    val displayText = if (isDragging) {
        when {
            valueText.endsWith("%") -> "${(draftValue * 100).roundToInt()}%"
            valueText.endsWith(" dp") -> "${draftValue.roundToInt()} dp"
            else -> valueText
        }
    } else {
        valueText
    }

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
                text = displayText,
                style = AetherThemeTokens.extraTypography.monoSmall,
                color = AetherThemeTokens.colors.cyan,
            )
        }
        Slider(
            value = if (isDragging) draftValue else value,
            onValueChange = {
                isDragging = true
                draftValue = it
            },
            onValueChangeFinished = {
                isDragging = false
                onValueChange(draftValue)
            },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = AetherThemeTokens.colors.cyan,
                activeTrackColor = AetherThemeTokens.colors.accent,
                inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
            ),
        )
    }
}
