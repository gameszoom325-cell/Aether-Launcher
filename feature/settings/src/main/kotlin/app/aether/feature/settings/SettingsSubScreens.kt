package app.aether.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import app.aether.core.designsystem.R as DsR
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
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.data.GestureRepository
import app.aether.core.designsystem.effects.rememberSystemAnimatorScale
import app.aether.core.model.AccentPalette
import app.aether.core.model.AnimationIntensity
import app.aether.core.model.GestureActionType
import app.aether.core.model.GestureTrigger
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
import androidx.compose.runtime.mutableStateMapOf
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.Locale

@Composable
internal fun ThemePickerPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val palettes = AccentPalette.entries
    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(title = "Theme & Colors", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
        ) {
            // Clean Swiss OLED live palette preview card
            val isDark = MaterialTheme.colorScheme.background == AetherColors.DarkBackground
            val previewShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(previewShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, AetherThemeTokens.colors.divider, previewShape)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "ACTIVE PALETTE",
                            style = AetherThemeTokens.extraTypography.monoSmall.copy(
                                fontSize = 10.sp,
                                letterSpacing = 1.4.sp,
                            ),
                            color = AetherThemeTokens.colors.accent,
                        )
                        Text(
                            text = state.prefs.accentPalette.displayName,
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = if (isDark) "Pure OLED · #000000" else "Swiss Paper · #FFFFFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(AetherThemeTokens.colors.accent),
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            AetherSectionHeader(title = "Polarity")
            Spacer(modifier = Modifier.height(6.dp))
            val polarities = ThemePolarity.entries
            AetherSegmentedControl(
                options = persistentListOf("Pure Black", "Pure White", "System"),
                selectedIndex = polarities.indexOf(state.prefs.themePolarity).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setThemePolarity(polarities[idx]) },
            )

            Spacer(modifier = Modifier.height(22.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(10.dp))

            AetherSettingsRow(
                title = "Match wallpaper colors",
                subtitle = "Uses contrast-safe accents extracted from your active wallpaper.",
                trailingContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        state.prefs.extractedAccentArgb?.let { argb ->
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb)),
                            )
                        }
                        AetherSwitch(
                            checked = state.prefs.useWallpaperAccent,
                            onCheckedChange = viewModel::setUseWallpaperAccent,
                        )
                    }
                },
            )
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(10.dp))

            AetherSectionHeader(title = "Monochrome Tone")
            palettes.forEachIndexed { idx, palette ->
                val selected = !state.prefs.useWallpaperAccent && state.prefs.accentPalette == palette
                val swatch = when (palette) {
                    AccentPalette.AURORA_BLUE -> if (isDark) Color(0xFFFFFFFF) else Color(0xFF0A0A0A)
                    AccentPalette.CYBER_CYAN -> if (isDark) Color(0xFFD4D4D4) else Color(0xFF3F3F46)
                    AccentPalette.ELECTRIC_VIOLET -> if (isDark) Color(0xFFA3A3A3) else Color(0xFF525252)
                    AccentPalette.SOFT_LAVENDER -> if (isDark) Color(0xFF737373) else Color(0xFF71717A)
                }
                AetherSettingsRow(
                    title = palette.displayName,
                    subtitle = palette.hexLabel,
                    onClick = { viewModel.setAccentPalette(palette) },
                    trailingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(30.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    if (selected) {
                                        drawCircle(color = swatch.copy(alpha = 0.24f), radius = size.minDimension / 2f)
                                    }
                                    drawCircle(color = swatch, radius = size.minDimension * 0.34f)
                                }
                            }
                            if (selected) {
                                Icon(
                                    painter = painterResource(DsR.drawable.ic_aether_check),
                                    contentDescription = "Selected",
                                    tint = swatch,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    },
                )
                if (idx < palettes.lastIndex) AetherHairlineDivider()
            }

            Spacer(modifier = Modifier.height(14.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(10.dp))

            AetherSectionHeader(title = "Surface Style")
            AetherSettingsRow(
                title = "Obsidian OLED",
                subtitle = "#08090B · True dark architectural canvas",
                leadingIconRes = DsR.drawable.ic_aether_layers,
                leadingTint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = { viewModel.setSurfaceTheme(SurfaceTheme.OBSIDIAN_NEUTRAL) },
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
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Swiss Paper",
                subtitle = "#FAFAFA · Crisp daylight editorial canvas",
                leadingIconRes = DsR.drawable.ic_aether_sun,
                leadingTint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = { viewModel.setSurfaceTheme(SurfaceTheme.SWISS_PAPER) },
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
            Spacer(modifier = Modifier.height(18.dp))
        }
        Box(modifier = Modifier.padding(AetherSpacing.PageMargin)) {
            AetherPrimaryButton(text = "Done", onClick = onBack)
        }
    }
}

@Composable
internal fun GestureSettingsPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val tints = remember {
        listOf(
            AetherColors.CyberCyan,
            AetherColors.ElectricBlue,
            AetherColors.Violet,
            AetherColors.Lavender,
            AetherColors.Indigo,
        )
    }
    val allTriggers = GestureTrigger.entries
    val bindingMap = remember(state.gestures) { state.gestures.associateBy { it.trigger } }
    val appLabelMap = remember(state.allApps) { state.allApps.associate { it.key to it.displayLabel } }
    val rememberedActions = remember { mutableStateMapOf<GestureTrigger, Pair<GestureActionType, String?>>() }
    val systemAnimatorScale = rememberSystemAnimatorScale()
    var editingTrigger by remember { mutableStateOf<GestureTrigger?>(null) }
    var pickingAppForTrigger by remember { mutableStateOf<GestureTrigger?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(
            title = "Gestures & Interaction",
            onBack = onBack,
            trailingAction = {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelLarge,
                    color = AetherThemeTokens.colors.accent,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = viewModel::resetGestures)
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                )
            },
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
        ) {
            AetherSettingsRow(
                title = "Enable home gestures",
                subtitle = if (state.prefs.gesturesEnabled) {
                    "Canvas swipes and multi-finger shortcuts active."
                } else {
                    "Paused — buttons, dock, and TalkBack actions remain active."
                },
                trailingContent = {
                    AetherSwitch(
                        checked = state.prefs.gesturesEnabled,
                        onCheckedChange = viewModel::setGesturesEnabled,
                    )
                },
            )
            Spacer(modifier = Modifier.height(10.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            AetherSectionHeader(
                title = "Home Screen Gestures",
                trailingMono = "${allTriggers.size} triggers",
            )
            Text(
                text = "Tap a row to pick its exact action, or toggle it off individually. Top/bottom 32 dp and left/right 36 dp edges stay reserved for Android system navigation & Back gestures.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
            )
            allTriggers.forEachIndexed { idx, trigger ->
                val binding = bindingMap[trigger]
                val action = binding?.actionType ?: GestureRepository.defaultActionFor(trigger)
                val target = binding?.actionTarget
                val enabled = action != GestureActionType.NONE
                val subtitle = if (!enabled) {
                    "Disabled"
                } else if (action == GestureActionType.LAUNCH_APP && target != null) {
                    "Launch: ${appLabelMap[target] ?: "App"}"
                } else {
                    action.prettyLabel()
                }
                AetherSettingsRow(
                    title = trigger.prettyLabel(),
                    subtitle = subtitle,
                    leadingIconRes = DsR.drawable.ic_aether_edit,
                    leadingTint = if (state.prefs.gesturesEnabled && enabled) tints[idx % tints.size]
                    else AetherThemeTokens.colors.disabledContent,
                    onClick = { editingTrigger = trigger },
                    trailingContent = {
                        AetherSwitch(
                            checked = enabled,
                            enabled = state.prefs.gesturesEnabled,
                            onCheckedChange = { turnOn ->
                                if (!turnOn) {
                                    if (action != GestureActionType.NONE) {
                                        rememberedActions[trigger] = action to target
                                    }
                                    viewModel.setGestureBinding(trigger, GestureActionType.NONE, null)
                                } else {
                                    val saved = rememberedActions[trigger]
                                    val restoreAction = saved?.first?.takeIf { it != GestureActionType.NONE }
                                        ?: GestureRepository.defaultActionFor(trigger)
                                    viewModel.setGestureBinding(trigger, restoreAction, saved?.second)
                                }
                            },
                        )
                    },
                )
                AetherHairlineDivider()
            }

            Spacer(modifier = Modifier.height(22.dp))
            AetherSectionHeader(title = "Motion & Animation Intensity")
            Spacer(modifier = Modifier.height(6.dp))
            val intensities = AnimationIntensity.entries
            AetherSegmentedControl(
                options = persistentListOf("Off", "Subtle", "Smooth", "Expressive"),
                selectedIndex = intensities.indexOf(state.prefs.animationIntensity).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setAnimationIntensity(intensities[idx]) },
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (systemAnimatorScale <= 0f) {
                    "Android's 'Remove animations' accessibility setting is ON — launcher transitions are automatically paused."
                } else {
                    "Controls transition springs & durations across Home, Drawer, Search, and Settings. Automatically respects Android's 'Remove animations' setting."
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (systemAnimatorScale <= 0f) AetherThemeTokens.colors.cyan
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )

            Spacer(modifier = Modifier.height(18.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(10.dp))

            AetherSectionHeader(title = "Feedback")
            AetherSettingsRow(
                title = "Haptic feedback",
                subtitle = "Subtle tactile confirmation for gestures, reordering, copying, and A–Z rail jumps.",
                trailingContent = {
                    AetherSwitch(
                        checked = state.prefs.hapticGesturesEnabled,
                        onCheckedChange = viewModel::setHapticGesturesEnabled,
                    )
                },
            )
            Spacer(modifier = Modifier.height(20.dp))
            AetherSecondaryButton(
                text = "Restore default gestures",
                onClick = viewModel::resetGestures,
            )
            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    editingTrigger?.let { trigger ->
        Dialog(onDismissRequest = { editingTrigger = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(20.dp),
            ) {
                Text(
                    text = trigger.prettyLabel(),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    GestureActionType.entries.forEach { action ->
                        Text(
                            text = action.prettyLabel(),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (bindingMap[trigger]?.actionType == action) AetherThemeTokens.colors.accent
                            else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (action == GestureActionType.LAUNCH_APP) {
                                        pickingAppForTrigger = trigger
                                        editingTrigger = null
                                    } else {
                                        viewModel.setGestureBinding(trigger, action, null)
                                        editingTrigger = null
                                    }
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                        )
                        AetherHairlineDivider()
                    }
                }
            }
        }
    }

    pickingAppForTrigger?.let { trigger ->
        Dialog(onDismissRequest = { pickingAppForTrigger = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(20.dp),
            ) {
                Text(
                    text = "Launch app for ${trigger.prettyLabel()}",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(8.dp))
                androidx.compose.foundation.lazy.LazyColumn(
                    modifier = Modifier.heightIn(max = 320.dp),
                ) {
                    items(state.allApps.size) { idx ->
                        val app = state.allApps[idx]
                        Text(
                            text = app.displayLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setGestureBinding(trigger, GestureActionType.LAUNCH_APP, app.key)
                                    pickingAppForTrigger = null
                                }
                                .padding(vertical = 11.dp, horizontal = 4.dp),
                        )
                        AetherHairlineDivider()
                    }
                }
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
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.encodeToByteArray())
                        }
                    }.isSuccess
                }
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
            scope.launch {
                val bytes = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    }.getOrNull()
                }
                if (bytes != null) {
                    viewModel.previewBackupBytes(bytes)
                } else {
                    viewModel.setBackupMessage("Could not read selected backup file.")
                }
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
        ) {
            AetherSectionHeader(title = "Local Snapshot")
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Export or restore favorites, folders, gestures, icon packs & overrides, custom labels, themes, fonts, and wallpaper preferences as a validated JSON file. Existing settings are never overwritten without confirmation.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AetherPrimaryButton(
                    text = "Export backup",
                    onClick = { exportLauncher.launch("aether_${LocalDate.now()}.json") },
                    modifier = Modifier.weight(1f),
                )
                AetherSecondaryButton(
                    text = "Import",
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.weight(0.68f),
                )
            }

            state.backupMessage?.let { msg ->
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = AetherThemeTokens.colors.cyan,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(AetherThemeTokens.colors.cyan.copy(alpha = 0.12f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }

            Spacer(modifier = Modifier.height(28.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))
            AetherSectionHeader(title = "What Is Included")
            AetherSettingsRow(
                title = "Favorites, labels & folders",
                subtitle = "Pinned apps, custom labels, order, and folder groups.",
                leadingIconRes = DsR.drawable.ic_aether_folder,
                leadingTint = AetherColors.Violet,
            )
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Appearance, icons & typography",
                subtitle = "Polarity, accent, icon packs/overrides, wallpaper settings, and font choice.",
                leadingIconRes = DsR.drawable.ic_aether_edit,
                leadingTint = AetherColors.Lavender,
            )
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Gestures & behavior",
                subtitle = "All gesture actions, target apps, haptics, dots, and animations.",
                leadingIconRes = DsR.drawable.ic_aether_settings,
                leadingTint = AetherColors.CyberCyan,
            )
        }

        Box(modifier = Modifier.padding(AetherSpacing.PageMargin)) {
            AetherDestructiveButton(
                text = "Reset launcher to defaults",
                onClick = { showResetConfirm = true },
            )
        }
    }

    // Safe confirmation dialog before overwriting existing settings!
    state.pendingBackupRestore?.let { pending ->
        AetherDialog(
            title = "Restore backup?",
            body = "Schema v${pending.schemaVersion} exported on ${pending.exportedAtIso.take(10)}.\n\nIncludes ${pending.appCustomizations.size} app customizations, ${pending.folders.size} folders, ${pending.gestures.size} gesture bindings, ${pending.preferences.iconOverrides.size} icon overrides, and font \"${pending.preferences.fontFamily.displayName}\".\n\nRestore will replace your current settings.",
            confirmText = "Restore",
            dismissText = "Cancel",
            onConfirm = viewModel::confirmBackupRestore,
            onDismiss = viewModel::dismissPendingBackup,
        )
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
    var showPrivacy by remember { mutableStateOf(false) }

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
        ) {
            // Clean Swiss OLED brand header (tap 7x for diagnostics)
            val brandShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(brandShape)
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, AetherThemeTokens.colors.divider, brandShape)
                    .clickable {
                        versionTaps++
                        if (versionTaps >= 7) {
                            versionTaps = 0
                            onOpenDiagnostics()
                        }
                    }
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AetherThemeTokens.colors.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_apps),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Aether Launcher",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "v$appVersion ($appVersionCode) · ${diag?.refreshRateHz ?: 60} Hz",
                        style = AetherThemeTokens.extraTypography.monoSmall,
                        color = AetherThemeTokens.colors.cyan,
                    )
                }
                if (versionTaps in 3..6) {
                    Text(
                        text = "${7 - versionTaps}",
                        style = AetherThemeTokens.extraTypography.monoMedium,
                        color = AetherThemeTokens.colors.lavender,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            AetherSectionHeader(title = "At a Glance")
            Spacer(modifier = Modifier.height(8.dp))
            // Open borderless KPI row (zero card boxes!)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                AboutMetric(
                    label = "TELEMETRY",
                    value = "Zero",
                    detail = "100% private",
                    accent = AetherThemeTokens.colors.success,
                )
                AboutMetric(
                    label = "MEMORY",
                    value = diag?.let { String.format(Locale.US, "%.0f MB", it.totalPssMb) } ?: "—",
                    detail = "Total PSS",
                    accent = AetherThemeTokens.colors.cyan,
                )
                AboutMetric(
                    label = "APPS",
                    value = state.indexedAppCount.toString(),
                    detail = "Indexed",
                    accent = AetherThemeTokens.colors.lavender,
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(10.dp))

            AetherSectionHeader(title = "Legal & Privacy")
            AetherSettingsRow(
                title = "Open-source licenses",
                subtitle = "Apache License 2.0 · SIL OFL 1.1 Fonts",
                leadingIconRes = DsR.drawable.ic_aether_edit,
                leadingTint = AetherColors.Lavender,
                onClick = { showLicenses = true },
            )
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Privacy policy & permissions",
                subtitle = "Zero tracking or analytics. Tap to review data handling.",
                leadingIconRes = DsR.drawable.ic_aether_lock,
                leadingTint = AetherColors.CyberCyan,
                onClick = { showPrivacy = true },
            )
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showPrivacy) {
        Dialog(onDismissRequest = { showPrivacy = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, AetherThemeTokens.colors.divider, RoundedCornerShape(24.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
            ) {
                Text(
                    text = "Privacy Policy",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "• Installed apps (QUERY_ALL_PACKAGES): Used strictly on-device to display, search, organize, and launch your apps and detect icon packs. Never transmitted or sold.\n\n" +
                        "• Notification dots (optional Notification Access): Counts active notifications per package in memory only. Message text is never read, saved, or sent anywhere.\n\n" +
                        "• Internet (INTERNET): Used strictly via HTTPS when you tap Download on an optional Google Font. Zero ads, analytics, crash trackers, or background requests.\n\n" +
                        "• Photos, fonts & backups: Accessed only through Android's system Photo Picker and Document Picker — zero storage permissions requested. All settings and backups stay on your device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(20.dp))
                AetherPrimaryButton(
                    text = "Close",
                    onClick = { showPrivacy = false },
                )
            }
        }
    }

    if (showLicenses) {
        Dialog(onDismissRequest = { showLicenses = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(24.dp),
            ) {
                Text(
                    text = "Open-source licenses",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Aether Launcher is licensed under Apache 2.0. Built with Kotlin, Jetpack Compose, AndroidX, Dagger Hilt, Room, and DataStore. Bundled Google Fonts and Fontshare typefaces are licensed under SIL Open Font License 1.1.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.height(22.dp))
                AetherPrimaryButton(
                    text = "Close",
                    onClick = { showLicenses = false },
                )
            }
        }
    }
}

@Composable
private fun AboutMetric(
    label: String,
    value: String,
    detail: String,
    accent: Color,
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = AetherThemeTokens.extraTypography.monoSmall.copy(
                fontSize = 10.sp,
                letterSpacing = 1.2.sp,
            ),
            color = accent,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 22.sp,
            ),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
        AetherTopBar(title = "Diagnostics", onBack = onBack, trailingMono = "LIVE")
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
        ) {
            AetherSectionHeader(title = "Runtime Metrics")
            DiagRow("Total PSS", diag?.let { String.format(Locale.US, "%.1f MB", it.totalPssMb) } ?: "—", AetherThemeTokens.colors.cyan)
            AetherHairlineDivider()
            DiagRow("Java Heap Used", diag?.let { String.format(Locale.US, "%.1f MB", it.javaHeapMb) } ?: "—", MaterialTheme.colorScheme.onSurface)
            AetherHairlineDivider()
            DiagRow("Native Heap Allocated", diag?.let { String.format(Locale.US, "%.1f MB", it.nativeHeapMb) } ?: "—", MaterialTheme.colorScheme.onSurface)
            AetherHairlineDivider()
            DiagRow("Display Refresh Rate", "${diag?.refreshRateHz ?: 60} Hz", AetherThemeTokens.colors.lavender)
            AetherHairlineDivider()
            DiagRow("Indexed Apps", state.indexedAppCount.toString(), MaterialTheme.colorScheme.onSurface)
            AetherHairlineDivider()
            DiagRow("Icon Memory LRU", String.format(Locale.US, "%d · %.2f MB", state.iconCacheCount, state.iconCacheMb), AetherThemeTokens.colors.accent)

            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AetherPrimaryButton(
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
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DiagRow(label: String, value: String, valueColor: Color) {
    AetherSettingsRow(
        title = label,
        trailingContent = {
            Text(
                text = value,
                style = AetherThemeTokens.extraTypography.monoSmall,
                color = valueColor,
            )
        },
    )
}

private fun GestureTrigger.prettyLabel(): String = when (this) {
    GestureTrigger.SWIPE_UP -> "Swipe up"
    GestureTrigger.SWIPE_DOWN -> "Swipe down"
    GestureTrigger.SWIPE_LEFT -> "Swipe left"
    GestureTrigger.SWIPE_RIGHT -> "Swipe right"
    GestureTrigger.DOUBLE_TAP -> "Double tap"
    GestureTrigger.LONG_PRESS -> "Long press (empty space)"
    GestureTrigger.PINCH_IN -> "Pinch in"
    GestureTrigger.TWO_FINGER_TAP -> "Two-finger tap"
}

private fun GestureActionType.prettyLabel(): String = when (this) {
    GestureActionType.NONE -> "Disabled"
    GestureActionType.OPEN_APP_DRAWER -> "Open App Drawer"
    GestureActionType.EXPAND_NOTIFICATIONS -> "Notifications hint (restricted by OS)"
    GestureActionType.OPEN_QUICK_SETTINGS -> "Quick Settings hint (restricted by OS)"
    GestureActionType.LOCK_SCREEN -> "Lock / Settings"
    GestureActionType.OPEN_SEARCH -> "Instant Global Search"
    GestureActionType.OPEN_WIDGETS -> "Open Widgets Hub"
    GestureActionType.OPEN_SETTINGS -> "Open Launcher Settings"
    GestureActionType.LAUNCH_APP -> "Launch selected app…"
}
