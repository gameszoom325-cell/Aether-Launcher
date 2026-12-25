package app.aether.feature.settings

import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherCard
import app.aether.core.designsystem.component.AetherDestructiveButton
import app.aether.core.designsystem.component.AetherDialog
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherPrimaryButton
import app.aether.core.designsystem.component.AetherSecondaryButton
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSegmentedControl
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.GestureActionType
import app.aether.core.model.GestureTrigger
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
import app.aether.core.system.notifications.NotificationBadgeStore
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

@Composable
internal fun ThemePickerPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(title = "Theme Picker", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
            verticalArrangement = Arrangement.spacedBy(AetherSpacing.Md),
        ) {
            AetherSectionHeader(title = "Polarity")
            val polarities = ThemePolarity.entries
            AetherSegmentedControl(
                options = persistentListOf("Dark", "Light", "System"),
                selectedIndex = polarities.indexOf(state.prefs.themePolarity).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setThemePolarity(polarities[idx]) },
            )

            AetherSectionHeader(title = "Neutral Surfaces")
            AetherCard(
                selected = state.prefs.surfaceTheme == SurfaceTheme.OBSIDIAN_NEUTRAL,
                onClick = { viewModel.setSurfaceTheme(SurfaceTheme.OBSIDIAN_NEUTRAL) },
            ) {
                AetherSettingsRow(
                    title = "Obsidian Neutral",
                    subtitle = "#0D0F12 · #1C2025",
                    trailingContent = {
                        if (state.prefs.surfaceTheme == SurfaceTheme.OBSIDIAN_NEUTRAL) {
                            Icon(
                                painter = painterResource(DsR.drawable.ic_aether_check),
                                contentDescription = "Selected",
                                tint = AetherThemeTokens.colors.accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                )
            }
            AetherCard(
                selected = state.prefs.surfaceTheme == SurfaceTheme.SWISS_PAPER,
                onClick = { viewModel.setSurfaceTheme(SurfaceTheme.SWISS_PAPER) },
            ) {
                AetherSettingsRow(
                    title = "Swiss Paper",
                    subtitle = "#F9F9FD · #EDEEF1",
                    trailingContent = {
                        if (state.prefs.surfaceTheme == SurfaceTheme.SWISS_PAPER) {
                            Icon(
                                painter = painterResource(DsR.drawable.ic_aether_check),
                                contentDescription = "Selected",
                                tint = AetherThemeTokens.colors.accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    },
                )
            }

            AetherSectionHeader(title = "Restrained Accent")
            AetherCard {
                AetherSettingsRow(
                    title = "Mineral Slate",
                    subtitle = "#5B8FB9",
                    trailingContent = {
                        Text(
                            text = "Active",
                            style = MaterialTheme.typography.labelSmall,
                            color = AetherThemeTokens.colors.accent,
                        )
                    },
                )
            }

            AetherSectionHeader(title = "Icon Style (MVP)")
            val modes = IconPackMode.entries
            AetherSegmentedControl(
                options = persistentListOf("Monochrome", "Adaptive"),
                selectedIndex = modes.indexOf(state.prefs.iconPackMode).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setIconPackMode(modes[idx]) },
            )
            val shapes = IconMaskShape.entries
            AetherSegmentedControl(
                options = persistentListOf("Squircle", "Circle", "Sharp"),
                selectedIndex = shapes.indexOf(state.prefs.iconMaskShape).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setIconMaskShape(shapes[idx]) },
            )
            Text(
                text = "External ADW/Nova icon pack support is scheduled for v1.1.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Box(modifier = Modifier.padding(AetherSpacing.PageMargin)) {
            AetherPrimaryButton(text = "Done", onClick = onBack)
        }
    }
}

@Composable
internal fun WallpaperPickerPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(title = "Wallpaper & Scrim", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
            verticalArrangement = Arrangement.spacedBy(AetherSpacing.Md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AetherSpacing.SmMd),
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(190.dp)
                        .clip(AetherShapes.medium)
                        .clickable { viewModel.setWallpaper("obsidian_ridge") },
                    shape = AetherShapes.medium,
                    border = BorderStroke(
                        AetherSize.Hairline,
                        if (state.prefs.wallpaperId == "obsidian_ridge") AetherThemeTokens.colors.accent
                        else AetherThemeTokens.colors.divider,
                    ),
                ) {
                    Box {
                        Image(
                            painter = painterResource(DsR.drawable.wallpaper_obsidian_ridge),
                            contentDescription = "Obsidian Ridge",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .fillMaxWidth()
                                .background(AetherColors.DarkBackground.copy(alpha = 0.72f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text(
                                text = "Obsidian Ridge",
                                style = MaterialTheme.typography.labelSmall,
                                color = AetherColors.DarkOnSurface,
                            )
                        }
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(190.dp)
                        .clip(AetherShapes.medium)
                        .clickable { viewModel.setWallpaper("solid") },
                    shape = AetherShapes.medium,
                    color = AetherColors.DarkBackground,
                    border = BorderStroke(
                        AetherSize.Hairline,
                        if (state.prefs.wallpaperId == "solid") AetherThemeTokens.colors.accent
                        else AetherThemeTokens.colors.divider,
                    ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Solid #0D0F12",
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = AetherColors.DarkOnSurfaceVariant,
                        )
                    }
                }
            }

            AetherCard {
                Column(modifier = Modifier.padding(AetherSpacing.Md)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Readability scrim",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${(state.prefs.scrimAlpha * 100).toInt()}%",
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = AetherThemeTokens.colors.accent,
                        )
                    }
                    Slider(
                        value = state.prefs.scrimAlpha,
                        onValueChange = viewModel::setScrimAlpha,
                        valueRange = 0f..0.95f,
                        colors = SliderDefaults.colors(
                            thumbColor = AetherThemeTokens.colors.accent,
                            activeTrackColor = AetherThemeTokens.colors.accent,
                            inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                    )
                    Text(
                        text = "Ensures clock and app labels stay legible over any photo.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
internal fun GestureSettingsPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(
            title = "Gesture Settings",
            onBack = onBack,
            trailingAction = {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = viewModel::resetGestures)
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
            verticalArrangement = Arrangement.spacedBy(AetherSpacing.Md),
        ) {
            AetherSectionHeader(title = "Home Screen Gestures")
            AetherCard {
                state.gestures.forEachIndexed { idx, binding ->
                    AetherSettingsRow(
                        title = binding.trigger.prettyLabel(),
                        subtitle = binding.actionType.prettyLabel(),
                        onClick = { viewModel.cycleGestureAction(binding.trigger, binding.actionType) },
                    )
                    if (idx < state.gestures.lastIndex) AetherHairlineDivider()
                }
            }
            AetherCard {
                AetherSettingsRow(
                    title = "Haptic feedback on gesture",
                    trailingContent = {
                        AetherSwitch(
                            checked = state.prefs.hapticGesturesEnabled,
                            onCheckedChange = viewModel::setHapticGesturesEnabled,
                        )
                    },
                )
            }
        }
    }
}

@Composable
internal fun BackupRestorePane(
    state: SettingsUiState,
    appVersion: String,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showResetConfirm by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = viewModel.exportBackupJson(appVersion)
                val ok = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.encodeToByteArray())
                    }
                }.isSuccess
                viewModel.setBackupMessage(
                    if (ok) "Backup exported successfully." else "Failed to write backup file.",
                )
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            val bytes = runCatching {
                context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            }.getOrNull()
            if (bytes != null) {
                viewModel.importBackupBytes(bytes)
            } else {
                viewModel.setBackupMessage("Could not read selected backup file.")
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(title = "Backup & Restore", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
            verticalArrangement = Arrangement.spacedBy(AetherSpacing.Md),
        ) {
            AetherCard {
                Column(modifier = Modifier.padding(AetherSpacing.Md)) {
                    Text(
                        text = "Create local snapshot",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Includes favorites, folders, gestures, themes & preferences. Never includes binaries or icons.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(AetherSpacing.Md))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
                    ) {
                        AetherPrimaryButton(
                            text = "Export backup",
                            onClick = { exportLauncher.launch("aether_${LocalDate.now()}.json") },
                            modifier = Modifier.weight(1f),
                        )
                        AetherSecondaryButton(
                            text = "Import",
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(0.65f),
                        )
                    }
                }
            }

            state.backupMessage?.let { msg ->
                AetherCard {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelSmall,
                        color = AetherThemeTokens.colors.accent,
                        modifier = Modifier.padding(AetherSpacing.Md),
                    )
                }
            }
        }

        Box(modifier = Modifier.padding(AetherSpacing.PageMargin)) {
            AetherDestructiveButton(
                text = "Reset launcher to defaults",
                onClick = { showResetConfirm = true },
            )
        }
    }

    if (showResetConfirm) {
        AetherDialog(
            title = "Reset launcher?",
            body = "This clears custom favorites, folders, gestures, and settings. Installed apps on your device are not affected.",
            confirmText = "Reset",
            dismissText = "Cancel",
            destructive = true,
            onConfirm = {
                viewModel.resetLauncherToDefaults()
                showResetConfirm = false
            },
            onDismiss = { showResetConfirm = false },
        )
    }
}

@Composable
internal fun AboutPane(
    state: SettingsUiState,
    appVersion: String,
    appVersionCode: Int,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpenDiagnostics: () -> Unit,
) {
    var versionTaps by remember { mutableIntStateOf(0) }
    var showLicenses by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.refreshDiagnostics()
    }

    val diag = state.diagnostics

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(title = "About Aether", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
            verticalArrangement = Arrangement.spacedBy(AetherSpacing.Md),
        ) {
            AetherCard(
                onClick = {
                    versionTaps++
                    if (versionTaps >= 7) {
                        versionTaps = 0
                        onOpenDiagnostics()
                    }
                },
            ) {
                AetherSettingsRow(
                    title = "Aether Launcher",
                    subtitle = "v$appVersion ($appVersionCode) · ${diag?.refreshRateHz ?: 60}Hz",
                    leadingIconRes = DsR.drawable.ic_aether_apps,
                    trailingContent = {
                        if (versionTaps in 3..6) {
                            Text(
                                text = "${7 - versionTaps}",
                                style = AetherThemeTokens.extraTypography.monoSmall,
                                color = AetherThemeTokens.colors.accent,
                            )
                        }
                    },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AetherSpacing.SmMd),
            ) {
                AetherCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(AetherSpacing.Md)) {
                        Text("Telemetry", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Zero tracking", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                AetherCard(modifier = Modifier.weight(1f)) {
                    Column(modifier = Modifier.padding(AetherSpacing.Md)) {
                        Text("Memory footprint", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        val pssText = diag?.let { String.format(Locale.US, "%.1f MB", it.totalPssMb) } ?: "—"
                        Text(pssText, style = AetherThemeTokens.extraTypography.monoMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            AetherCard {
                AetherSettingsRow(
                    title = "Open-source licenses",
                    subtitle = "Apache License 2.0",
                    onClick = { showLicenses = true },
                )
                AetherHairlineDivider()
                AetherSettingsRow(
                    title = "Offline-first privacy pledge",
                    subtitle = "Core launcher requests zero INTERNET permission.",
                )
            }
        }
    }

    if (showLicenses) {
        AetherDialog(
            title = "Open-source licenses",
            body = "Aether Launcher is licensed under Apache 2.0. Built with Kotlin, Jetpack Compose, AndroidX, Dagger Hilt, Room, DataStore, and Coil 3.",
            confirmText = "Close",
            dismissText = "OK",
            onConfirm = { showLicenses = false },
            onDismiss = { showLicenses = false },
        )
    }
}

@Composable
internal fun DebugDiagnosticsPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    LaunchedEffect(Unit) { viewModel.refreshDiagnostics() }
    val diag = state.diagnostics

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(title = "Diagnostics", onBack = onBack, trailingMono = "DEBUG")
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
            verticalArrangement = Arrangement.spacedBy(AetherSpacing.Md),
        ) {
            AetherCard {
                AetherSettingsRow(
                    title = "Total PSS",
                    trailingContent = {
                        Text(
                            text = diag?.let { String.format(Locale.US, "%.1f MB", it.totalPssMb) } ?: "—",
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = AetherThemeTokens.colors.accent,
                        )
                    },
                )
                AetherHairlineDivider()
                AetherSettingsRow(
                    title = "Java Heap Used",
                    trailingContent = {
                        Text(
                            text = diag?.let { String.format(Locale.US, "%.1f MB", it.javaHeapMb) } ?: "—",
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                )
                AetherHairlineDivider()
                AetherSettingsRow(
                    title = "Native Heap Allocated",
                    trailingContent = {
                        Text(
                            text = diag?.let { String.format(Locale.US, "%.1f MB", it.nativeHeapMb) } ?: "—",
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                )
                AetherHairlineDivider()
                AetherSettingsRow(
                    title = "Display Refresh Rate",
                    trailingContent = {
                        Text(
                            text = "${diag?.refreshRateHz ?: 60} Hz",
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                )
                AetherHairlineDivider()
                AetherSettingsRow(
                    title = "Indexed Apps",
                    trailingContent = {
                        Text(
                            text = state.indexedAppCount.toString(),
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                )
                AetherHairlineDivider()
                AetherSettingsRow(
                    title = "Icon Memory LRU",
                    trailingContent = {
                        Text(
                            text = String.format(Locale.US, "%d · %.2f MB", state.iconCacheCount, state.iconCacheMb),
                            style = AetherThemeTokens.extraTypography.monoSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
            ) {
                AetherSecondaryButton(
                    text = "Refresh",
                    onClick = viewModel::refreshDiagnostics,
                    modifier = Modifier.weight(1f),
                )
                AetherSecondaryButton(
                    text = "Clear icon cache",
                    onClick = viewModel::clearIconCache,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun GestureTrigger.prettyLabel(): String = when (this) {
    GestureTrigger.SWIPE_UP -> "Swipe up"
    GestureTrigger.SWIPE_DOWN -> "Swipe down"
    GestureTrigger.DOUBLE_TAP -> "Double tap"
    GestureTrigger.SWIPE_RIGHT -> "Swipe right"
    GestureTrigger.PINCH_IN -> "Pinch in"
}

private fun GestureActionType.prettyLabel(): String = when (this) {
    GestureActionType.NONE -> "Disabled"
    GestureActionType.OPEN_APP_DRAWER -> "Open App Drawer"
    GestureActionType.EXPAND_NOTIFICATIONS -> "Expand notification shade"
    GestureActionType.LOCK_SCREEN -> "Lock screen (optional v1.x)"
    GestureActionType.OPEN_SEARCH -> "Instant Global Search"
    GestureActionType.OPEN_WIDGETS -> "Open Widgets stack"
    GestureActionType.LAUNCH_APP -> "Launch app"
}
