package app.aether.feature.settings

import android.graphics.Bitmap
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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
import app.aether.core.model.AppEntry
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.system.icons.InstalledIconPack
import kotlinx.collections.immutable.persistentListOf

/**
 * Phase 7 Icon Customization studio with:
 * - Real installed Android icon pack detection (ADW / Nova / Apex / Lawnchair)
 * - Live icon previews loaded directly from each pack's appfilter.xml
 * - Global pack application & one-tap restore defaults
 * - Per-app individual icon override picker & reset
 */
@Composable
internal fun IconsCustomizerPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val prefs = state.prefs
    val activeShape = prefs.iconMaskShape.toComposeShape()
    val sampleIcons = listOf(
        Triple(DsR.drawable.ic_aether_apps, "Drawer", AetherThemeTokens.colors.accent),
        Triple(DsR.drawable.ic_aether_search, "Search", AetherThemeTokens.colors.cyan),
        Triple(DsR.drawable.ic_aether_folder, "Files", AetherThemeTokens.colors.violet),
        Triple(DsR.drawable.ic_aether_settings, "Settings", AetherThemeTokens.colors.lavender),
    )

    var showAppPickerForOverride by remember { mutableStateOf(false) }
    var overrideAppTarget by remember { mutableStateOf<AppEntry?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(
            title = "Icons & Packs",
            onBack = onBack,
            trailingAction = {
                Text(
                    text = "Restore",
                    style = MaterialTheme.typography.labelLarge,
                    color = AetherThemeTokens.colors.accent,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = viewModel::clearAllIconOverrides)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
        ) {
            // Live interactive preview strip showing active icon style + shape
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 22.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                sampleIcons.forEach { (_, label, _) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        StyleBadgePreviewGlyph(
                            mode = prefs.iconPackMode,
                            shape = activeShape,
                            letter = label.first().uppercase(),
                            sizeDp = 50,
                        )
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

            AetherSectionHeader(title = "Icon Style", trailingMono = prefs.iconPackMode.label)
            IconPackMode.entries.forEach { mode ->
                val selected = prefs.iconPackMode == mode
                AetherSettingsRow(
                    title = mode.label,
                    subtitle = mode.subtitle,
                    onClick = { viewModel.setIconPackMode(mode) },
                    trailingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StyleBadgePreviewGlyph(
                                mode = mode,
                                shape = activeShape,
                                letter = "A",
                                sizeDp = 28,
                            )
                            if (selected) {
                                Icon(
                                    painter = painterResource(DsR.drawable.ic_aether_check),
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.onBackground,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                )
                AetherHairlineDivider()
            }

            Spacer(modifier = Modifier.height(16.dp))
            AetherSectionHeader(title = "Shape", trailingMono = prefs.iconMaskShape.label)
            val shapes = IconMaskShape.entries
            AetherSegmentedControl(
                options = persistentListOf("Squircle", "Rounded", "Circle", "Sharp"),
                selectedIndex = shapes.indexOf(prefs.iconMaskShape).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setIconMaskShape(shapes[idx]) },
            )

            Spacer(modifier = Modifier.height(18.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(12.dp))

            // REAL INSTALLED ANDROID ICON PACKS
            AetherSectionHeader(
                title = "Installed Icon Packs (${state.installedIconPacks.size})",
            )
            AetherSettingsRow(
                title = "System Default Icons",
                subtitle = "Uses native app icons with your chosen shape mask.",
                onClick = { viewModel.setIconPackPackage(null) },
                trailingContent = {
                    if (prefs.iconPackPackage == null) {
                        Icon(
                            painter = painterResource(DsR.drawable.ic_aether_check),
                            contentDescription = "Active",
                            tint = AetherThemeTokens.colors.accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                },
            )
            if (state.installedIconPacks.isEmpty()) {
                Text(
                    text = "No compatible icon packs detected. Install any ADW, Nova, Apex, or Lawnchair icon pack to preview and apply it globally.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                )
            } else {
                state.installedIconPacks.forEach { pack ->
                    AetherHairlineDivider()
                    IconPackPreviewRow(
                        pack = pack,
                        isSelected = prefs.iconPackPackage == pack.packageName,
                        viewModel = viewModel,
                        onSelect = { viewModel.setIconPackPackage(pack.packageName) },
                    )
                }
            }

            // PER-APP ICON OVERRIDES
            Spacer(modifier = Modifier.height(14.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(12.dp))
            AetherSectionHeader(title = "Individual Icon Overrides (${prefs.iconOverrides.size})")
            AetherSettingsRow(
                title = "Override a specific app icon",
                subtitle = if (state.installedIconPacks.isEmpty()) "Install a compatible icon pack first."
                else "Pick any app and choose a custom drawable from an installed pack.",
                onClick = {
                    if (state.installedIconPacks.isNotEmpty()) showAppPickerForOverride = true
                },
            )
            if (prefs.iconOverrides.isNotEmpty()) {
                val appMap = remember(state.allApps) { state.allApps.associateBy { it.key } }
                prefs.iconOverrides.entries.forEach { (appKey, drawableKey) ->
                    val appLabel = appMap[appKey]?.displayLabel ?: appKey.substringBefore('/')
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = appLabel,
                        subtitle = drawableKey.substringAfter(':'),
                        trailingContent = {
                            Text(
                                text = "Reset",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable { viewModel.setIconOverride(appKey, null) }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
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
            var isDraggingScale by remember { mutableStateOf(false) }
            var draftLabelScale by remember(prefs.iconLabelScale) { mutableStateOf(prefs.iconLabelScale) }
            val shownScale = if (isDraggingScale) draftLabelScale else prefs.iconLabelScale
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
                        text = "${(shownScale * 100).toInt()}%",
                        style = AetherThemeTokens.extraTypography.monoSmall,
                        color = AetherThemeTokens.colors.cyan,
                    )
                }
                Slider(
                    value = shownScale,
                    onValueChange = {
                        isDraggingScale = true
                        draftLabelScale = it
                    },
                    onValueChangeFinished = {
                        isDraggingScale = false
                        viewModel.setIconLabelScale(draftLabelScale)
                    },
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

    if (showAppPickerForOverride) {
        Dialog(onDismissRequest = { showAppPickerForOverride = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(20.dp),
            ) {
                Text(
                    text = "Select app to override",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(items = state.allApps, key = { it.key }) { app ->
                        Text(
                            text = app.displayLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    overrideAppTarget = app
                                    showAppPickerForOverride = false
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                        )
                        AetherHairlineDivider()
                    }
                }
            }
        }
    }

    overrideAppTarget?.let { targetApp ->
        val packPkg = prefs.iconPackPackage ?: state.installedIconPacks.firstOrNull()?.packageName
        if (packPkg != null) {
            IconOverridePickerDialog(
                app = targetApp,
                packPackage = packPkg,
                viewModel = viewModel,
                onSelect = { drawableName ->
                    viewModel.setIconOverride(targetApp.key, "$packPkg:$drawableName")
                    overrideAppTarget = null
                },
                onReset = {
                    viewModel.setIconOverride(targetApp.key, null)
                    overrideAppTarget = null
                },
                onDismiss = { overrideAppTarget = null },
            )
        }
    }
}

@Composable
private fun IconPackPreviewRow(
    pack: InstalledIconPack,
    isSelected: Boolean,
    viewModel: SettingsViewModel,
    onSelect: () -> Unit,
) {
    var previews by remember(pack.packageName) { mutableStateOf<List<Bitmap>>(emptyList()) }
    LaunchedEffect(pack.packageName) {
        previews = viewModel.loadIconPackPreviews(pack.packageName, maxCount = 5)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.RadioButton, onClick = onSelect)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pack.label,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (isSelected) AetherThemeTokens.colors.accent else MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${pack.iconCount} icons mapped · ${pack.packageName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isSelected) {
                Icon(
                    painter = painterResource(DsR.drawable.ic_aether_check),
                    contentDescription = "Active",
                    tint = AetherThemeTokens.colors.accent,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        if (previews.isNotEmpty()) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                previews.forEach { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun IconOverridePickerDialog(
    app: AppEntry,
    packPackage: String,
    viewModel: SettingsViewModel,
    onSelect: (String) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit,
) {
    var drawables by remember(packPackage) { mutableStateOf<List<Pair<String, Bitmap>>>(emptyList()) }
    LaunchedEffect(packPackage) {
        drawables = viewModel.loadIconPackDrawables(packPackage, limit = 60)
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp),
        ) {
            Text(
                text = "Icon for ${app.displayLabel}",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(10.dp))
            if (drawables.isEmpty()) {
                Text(
                    text = "Loading icons from pack…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 20.dp),
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.heightIn(max = 280.dp),
                ) {
                    items(drawables, key = { it.first }) { (name, bmp) ->
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .clickable { onSelect(name) }
                                .padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = name,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Reset icon",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onReset)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        }
    }
}
