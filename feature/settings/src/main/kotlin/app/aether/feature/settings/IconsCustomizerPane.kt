package app.aether.feature.settings

import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSegmentedControl
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import kotlinx.collections.immutable.persistentListOf

/**
 * Dedicated, box-free Icon Customization screen with live Aurora icon preview strip,
 * shape mask selector, icon pack mode, Home icon toggle, and label scale slider.
 */
@Composable
internal fun IconsCustomizerPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val prefs = state.prefs
    val activeShape = when (prefs.iconMaskShape) {
        IconMaskShape.SQUIRCLE -> RoundedCornerShape(16.dp)
        IconMaskShape.CIRCLE -> CircleShape
        IconMaskShape.SHARP -> RectangleShape
    }
    val sampleIcons = listOf(
        Triple(DsR.drawable.ic_aether_apps, "Drawer", AetherThemeTokens.colors.accent),
        Triple(DsR.drawable.ic_aether_search, "Search", AetherThemeTokens.colors.cyan),
        Triple(DsR.drawable.ic_aether_folder, "Files", AetherThemeTokens.colors.violet),
        Triple(DsR.drawable.ic_aether_settings, "Settings", AetherThemeTokens.colors.lavender),
    )

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(title = "Icons", onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
        ) {
            // Live interactive preview row (zero boxes)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                AetherColors.Indigo.copy(alpha = 0.16f),
                                Color.Transparent,
                            ),
                        ),
                    )
                    .padding(vertical = 26.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                sampleIcons.forEach { (iconRes, label, color) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(activeShape)
                                .background(
                                    if (prefs.iconPackMode == IconPackMode.AETHER_MONOCHROME) {
                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                    } else {
                                        color.copy(alpha = 0.22f)
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                painter = painterResource(iconRes),
                                contentDescription = label,
                                tint = if (prefs.iconPackMode == IconPackMode.AETHER_MONOCHROME) {
                                    MaterialTheme.colorScheme.onSurface
                                } else color,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = (12f * prefs.iconLabelScale).sp,
                                fontWeight = FontWeight.Medium,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            AetherSectionHeader(title = "Style")
            val modes = IconPackMode.entries
            AetherSegmentedControl(
                options = persistentListOf("Monochrome", "Adaptive Color"),
                selectedIndex = modes.indexOf(prefs.iconPackMode).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setIconPackMode(modes[idx]) },
            )

            Spacer(modifier = Modifier.height(20.dp))
            AetherSectionHeader(title = "Shape")
            val shapes = IconMaskShape.entries
            AetherSegmentedControl(
                options = persistentListOf("Squircle", "Circle", "Sharp"),
                selectedIndex = shapes.indexOf(prefs.iconMaskShape).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setIconMaskShape(shapes[idx]) },
            )

            Spacer(modifier = Modifier.height(20.dp))
            AetherHairlineDivider()

            AetherSettingsRow(
                title = "Show icons on Home",
                subtitle = "Switch between icon+text or ultra-minimal text-only Home.",
                trailingContent = {
                    AetherSwitch(
                        checked = prefs.showIconsOnHome,
                        onCheckedChange = viewModel::setShowIconsOnHome,
                    )
                },
            )

            AetherHairlineDivider()
            Column(modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Label size",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${(prefs.iconLabelScale * 100).toInt()}%",
                        style = AetherThemeTokens.extraTypography.monoSmall,
                        color = AetherThemeTokens.colors.cyan,
                    )
                }
                Slider(
                    value = prefs.iconLabelScale,
                    onValueChange = viewModel::setIconLabelScale,
                    valueRange = 0.85f..1.25f,
                    colors = SliderDefaults.colors(
                        thumbColor = AetherThemeTokens.colors.cyan,
                        activeTrackColor = AetherThemeTokens.colors.accent,
                        inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f),
                    ),
                )
            }

            Spacer(modifier = Modifier.height(AetherSpacing.Xl))
        }
    }
}
