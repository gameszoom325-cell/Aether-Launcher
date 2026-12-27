package app.aether.feature.settings

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherPrimaryButton
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSegmentedControl
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.effects.AetherAmbientEffectsOverlay
import app.aether.core.designsystem.effects.AetherClockDisplay
import app.aether.core.designsystem.effects.LocalCustomWallpaperBitmap
import app.aether.core.designsystem.effects.LocalDrawerWallpaperBitmap
import app.aether.core.designsystem.effects.ScrimToneOption
import app.aether.core.designsystem.effects.VisualEffectsConfig
import app.aether.core.designsystem.effects.WallpaperLayer
import app.aether.core.designsystem.effects.WallpaperLayerConfig
import app.aether.core.designsystem.effects.WallpaperScaleOption
import app.aether.core.designsystem.effects.rememberEffectiveDarkBackdrop
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperLibraryItem
import app.aether.core.model.WallpaperPresets
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
import app.aether.core.model.WallpaperTarget
import kotlinx.collections.immutable.persistentListOf

private data class PresetOption(val id: String, val label: String)

private val BUILT_IN_PRESETS = listOf(
    PresetOption(WallpaperPresets.SOLID, "Pure OLED"),
    PresetOption(WallpaperPresets.OBSIDIAN_RIDGE, "Ridge"),
    PresetOption(WallpaperPresets.ELECTRIC_HORIZON, "Horizon"),
    PresetOption(WallpaperPresets.MIDNIGHT_IRIS, "Iris"),
    PresetOption(WallpaperPresets.AURORA_NEBULA, "Nebula"),
)

private val PRESET_MAP = BUILT_IN_PRESETS.associateBy { it.id }

/**
 * Phase 5: Wallpapers & Appearance studio.
 * Supports:
 * - Separate Home & App Drawer wallpapers
 * - Native Android Photo Picker import (JPG, JPEG, PNG, WebP — zero storage permissions)
 * - My Wallpapers library with cached thumbnails, preview, apply, delete
 * - Recent Wallpapers strip
 * - Aurora presets & Default restoration
 * - Live Background Blur, Dim, Opacity, Overlay Tint, Vignette & Shadow controls
 * - Automatic wallpaper accent color extraction & manual restore
 */
@Composable
internal fun WallpaperCustomizerPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val prefs = state.prefs
    var target by remember { mutableStateOf(WallpaperTarget.HOME) }
    val homeBmp = LocalCustomWallpaperBitmap.current
    val drawerBmp = LocalDrawerWallpaperBitmap.current

    val isDarkTheme = when (prefs.themePolarity) {
        ThemePolarity.DARK -> true
        ThemePolarity.LIGHT -> false
        ThemePolarity.SYSTEM -> isSystemInDarkTheme()
    }

    val isDrawer = target == WallpaperTarget.DRAWER
    val useSame = isDrawer && prefs.drawerSameAsHome
    val activeWallpaperId = if (!isDrawer || useSame) prefs.wallpaperId else prefs.drawerWallpaperId
    val activeLibId = if (!isDrawer || useSame) prefs.activeWallpaperLibraryId else prefs.drawerActiveWallpaperLibraryId
    val activeBmp = if (!isDrawer || useSame) homeBmp else drawerBmp
    val activeScale = when (if (!isDrawer || useSame) prefs.wallpaperScaleMode else prefs.drawerWallpaperScaleMode) {
        WallpaperScaleMode.CROP -> WallpaperScaleOption.CROP
        WallpaperScaleMode.FIT -> WallpaperScaleOption.FIT
        WallpaperScaleMode.FILL_WIDTH -> WallpaperScaleOption.FILL_WIDTH
    }
    val activeToneEnum = if (!isDrawer || useSame) prefs.scrimTone else prefs.drawerScrimTone
    val activeTone = when (activeToneEnum) {
        WallpaperScrimTone.AUTO -> ScrimToneOption.AUTO
        WallpaperScrimTone.DARK -> ScrimToneOption.DARK
        WallpaperScrimTone.LIGHT -> ScrimToneOption.LIGHT
    }
    val activeScrim = if (!isDrawer) prefs.scrimAlpha else if (useSame) (prefs.scrimAlpha + 0.27f).coerceAtMost(0.84f) else prefs.drawerScrimAlpha
    val activeBlur = if (!isDrawer || useSame) prefs.wallpaperBlurDp else prefs.drawerWallpaperBlurDp
    val activeOpacity = if (!isDrawer || useSame) prefs.wallpaperOpacity else prefs.drawerWallpaperOpacity
    val activeZoom = if (!isDrawer || useSame) prefs.wallpaperZoom else prefs.drawerWallpaperZoom
    val activeOffsetX = if (!isDrawer || useSame) prefs.wallpaperOffsetX else prefs.drawerWallpaperOffsetX
    val activeOffsetY = if (!isDrawer || useSame) prefs.wallpaperOffsetY else prefs.drawerWallpaperOffsetY
    val isDarkBackdrop = rememberEffectiveDarkBackdrop(activeTone, isDarkTheme)

    var draftBlur by remember(target, activeBlur) { mutableStateOf(activeBlur) }
    var draftScrim by remember(target, activeScrim) { mutableStateOf(activeScrim) }
    var draftOpacity by remember(target, activeOpacity) { mutableStateOf(activeOpacity) }

    val previewConfig = remember(
        activeWallpaperId,
        activeBmp,
        activeScale,
        draftScrim,
        activeTone,
        draftBlur,
        draftOpacity,
        activeZoom,
        activeOffsetX,
        activeOffsetY,
        prefs.gradientVignetteEnabled,
    ) {
        WallpaperLayerConfig(
            wallpaperId = activeWallpaperId,
            customBitmap = activeBmp,
            scaleMode = activeScale,
            zoom = activeZoom,
            offsetX = activeOffsetX,
            offsetY = activeOffsetY,
            scrimAlpha = draftScrim,
            scrimTone = activeTone,
            gradientVignetteEnabled = prefs.gradientVignetteEnabled,
            blurDp = draftBlur,
            opacity = draftOpacity,
        )
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.stageGalleryWallpaperForPreview(uri, target = target)
        }
    }

    val docFallbackLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.stageGalleryWallpaperForPreview(uri, target = target)
        }
    }

    val libraryById = remember(state.wallpaperLibrary) {
        state.wallpaperLibrary.associateBy { it.id }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(
            title = "Wallpapers & Appearance",
            onBack = onBack,
            trailingAction = {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelLarge,
                    color = AetherThemeTokens.colors.accent,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { viewModel.resetWallpaperToDefault(target) }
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
            AetherSegmentedControl(
                options = persistentListOf("Home Screen", "App Drawer"),
                selectedIndex = if (target == WallpaperTarget.HOME) 0 else 1,
                onSelect = { idx ->
                    target = if (idx == 0) WallpaperTarget.HOME else WallpaperTarget.DRAWER
                },
            )

            if (isDrawer) {
                AetherSettingsRow(
                    title = "Use Home wallpaper",
                    subtitle = "Automatically matches Home with a deeper reading tint.",
                    trailingContent = {
                        AetherSwitch(
                            checked = prefs.drawerSameAsHome,
                            onCheckedChange = viewModel::setDrawerSameAsHome,
                        )
                    },
                )
            }

            // Immersive live preview hero — tap to open full-screen crop, zoom, blur & target preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(AetherShapes.extraLarge)
                    .clickable(role = Role.Button) {
                        val libItem = activeLibId?.let { libraryById[it] }
                        if (libItem != null) {
                            viewModel.openWallpaperPreviewForLibraryItem(libItem, target = target)
                        } else {
                            viewModel.openWallpaperPreviewForPreset(activeWallpaperId, target = target)
                        }
                    },
            ) {
                WallpaperLayer(config = previewConfig, isDarkTheme = isDarkTheme)
                if (!isDrawer) {
                    AetherAmbientEffectsOverlay(
                        config = VisualEffectsConfig(
                            starParticlesEnabled = prefs.starParticlesEnabled,
                            twinkleEnabled = prefs.twinkleEnabled,
                            glowEffectsEnabled = prefs.glowEffectsEnabled,
                            clockAnimationsEnabled = prefs.clockAnimationsEnabled,
                            ambientBackgroundEffectsEnabled = prefs.ambientBackgroundEffectsEnabled,
                            reduceAnimations = prefs.reduceAnimations,
                        ),
                        isDarkBackdrop = isDarkBackdrop,
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.58f to Color.Transparent,
                                1f to Color(0xFF000000).copy(alpha = 0.58f),
                            ),
                        ),
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    if (!isDrawer) {
                        AetherClockDisplay(
                            hoursText = "09",
                            minutesText = "41",
                            dateText = "SAT · DEC 26",
                            primaryColor = if (isDarkBackdrop) Color(0xFFFFFFFF) else Color(0xFF0A0A0A),
                            secondaryColor = if (isDarkBackdrop) Color(0xFFA3A3A3) else Color(0xFF525252),
                            animationsEnabled = prefs.clockAnimationsEnabled && !prefs.reduceAnimations,
                            textShadowEnabled = prefs.textShadowEnabled && activeWallpaperId != WallpaperPresets.SOLID,
                            isDarkBackdrop = isDarkBackdrop,
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("A", "Calendar", "Camera", "Chrome").forEachIndexed { idx, txt ->
                                Text(
                                    text = txt,
                                    style = if (idx == 0) AetherThemeTokens.extraTypography.monoSmall
                                    else MaterialTheme.typography.titleMedium,
                                    color = if (idx == 0) AetherThemeTokens.colors.cyan
                                    else if (isDarkBackdrop) Color(0xFFFFFFFF) else Color(0xFF0A0A0A),
                                )
                            }
                        }
                    }

                    Text(
                        text = "Tap for full-screen preview, crop & Home/Drawer/Both apply",
                        style = AetherThemeTokens.extraTypography.monoSmall.copy(fontSize = 11.sp),
                        color = Color.White.copy(alpha = 0.88f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Native Android Photo Picker import
            AetherPrimaryButton(
                text = "Choose from Gallery",
                onClick = {
                    runCatching {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    }.onFailure {
                        docFallbackLauncher.launch(arrayOf("image/jpeg", "image/png", "image/webp", "image/*"))
                    }
                },
            )

            Text(
                text = "Native Photo Picker · JPG, JPEG, PNG & WebP · Zero storage permission",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            state.wallpaperMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherThemeTokens.colors.cyan,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            // My Wallpapers (Personal imported collection with cached thumbnails)
            AetherHairlineDivider()
            AetherSectionHeader(title = "My Wallpapers (${state.wallpaperLibrary.size})")
            if (state.wallpaperLibrary.isEmpty()) {
                Text(
                    text = "Imported photos appear here as cached thumbnails so you can switch, re-crop, or delete anytime.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    state.wallpaperLibrary.forEach { item ->
                        LibraryWallpaperThumb(
                            item = item,
                            isSelected = activeLibId == item.id,
                            viewModel = viewModel,
                            onPreview = { viewModel.openWallpaperPreviewForLibraryItem(item, target = target) },
                            onDelete = { viewModel.deleteLibraryWallpaper(item) },
                        )
                    }
                }
            }

            // Recent Wallpapers (mix of presets & library items)
            if (prefs.recentWallpaperIds.isNotEmpty()) {
                AetherHairlineDivider()
                AetherSectionHeader(title = "Recent Wallpapers")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    prefs.recentWallpaperIds.forEach { id ->
                        val preset = PRESET_MAP[id]
                        val libItem = libraryById[id]
                        if (preset != null) {
                            PresetMiniTile(
                                preset = preset,
                                selected = activeWallpaperId == preset.id,
                                isDarkTheme = isDarkTheme,
                                onClick = { viewModel.openWallpaperPreviewForPreset(preset.id, target = target) },
                            )
                        } else if (libItem != null) {
                            LibraryWallpaperThumb(
                                item = libItem,
                                isSelected = activeLibId == libItem.id,
                                viewModel = viewModel,
                                onPreview = { viewModel.openWallpaperPreviewForLibraryItem(libItem, target = target) },
                                onDelete = { viewModel.deleteLibraryWallpaper(libItem) },
                                compact = true,
                            )
                        }
                    }
                }
            }

            // Built-in Presets & Default
            AetherHairlineDivider()
            AetherSectionHeader(title = "Default & Presets")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BUILT_IN_PRESETS.forEach { preset ->
                    Box(modifier = Modifier.weight(1f)) {
                        PresetMiniTile(
                            preset = preset,
                            selected = activeWallpaperId == preset.id,
                            isDarkTheme = isDarkTheme,
                            fillWidth = true,
                            onClick = { viewModel.openWallpaperPreviewForPreset(preset.id, target = target) },
                        )
                    }
                }
            }

            // Live Appearance controls (Blur, Dim, Opacity, Vignette, Text Shadow)
            if (!useSame) {
                AetherHairlineDivider()
                AetherSectionHeader(
                    title = if (isDrawer) "Drawer Appearance" else "Home Appearance",
                )
                AppearanceSliderRow(
                    label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "Background blur" else "Background blur (Android 12+)",
                    value = draftBlur,
                    range = 0f..24f,
                    valueText = "${draftBlur.toInt()} dp",
                    onValueChange = { draftBlur = it },
                    onValueChangeFinished = {
                        viewModel.setWallpaperAppearance(target, draftBlur, draftScrim, draftOpacity, activeToneEnum)
                    },
                )
                AppearanceSliderRow(
                    label = "Background dimming",
                    value = draftScrim,
                    range = 0f..0.95f,
                    valueText = "${(draftScrim * 100).toInt()}%",
                    onValueChange = { draftScrim = it },
                    onValueChangeFinished = {
                        viewModel.setWallpaperAppearance(target, draftBlur, draftScrim, draftOpacity, activeToneEnum)
                    },
                )
                AppearanceSliderRow(
                    label = "Wallpaper opacity",
                    value = draftOpacity,
                    range = 0.25f..1.0f,
                    valueText = "${(draftOpacity * 100).toInt()}%",
                    onValueChange = { draftOpacity = it },
                    onValueChangeFinished = {
                        viewModel.setWallpaperAppearance(target, draftBlur, draftScrim, draftOpacity, activeToneEnum)
                    },
                )
            }

            // Automatic Color Theming from Wallpaper
            AetherHairlineDivider()
            AetherSectionHeader(title = "Automatic Color Theming")
            AetherSettingsRow(
                title = "Match wallpaper colors",
                subtitle = "Applies contrast-safe accent hues extracted from your active wallpaper.",
                trailingContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        prefs.extractedAccentArgb?.let { argb ->
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(argb)),
                            )
                        }
                        AetherSwitch(
                            checked = prefs.useWallpaperAccent,
                            onCheckedChange = viewModel::setUseWallpaperAccent,
                        )
                    }
                },
            )
            if (prefs.useWallpaperAccent) {
                Text(
                    text = "Restore default Monochrome accent",
                    style = MaterialTheme.typography.labelLarge,
                    color = AetherThemeTokens.colors.cyan,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = viewModel::restoreDefaultAccent)
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                )
            }

            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Edge gradient vignette",
                subtitle = "Softens top and bottom behind clock and favorites.",
                trailingContent = {
                    AetherSwitch(
                        checked = prefs.gradientVignetteEnabled,
                        onCheckedChange = viewModel::setGradientVignetteEnabled,
                    )
                },
            )
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Text legibility shadow",
                subtitle = "Improves readability across bright gallery photos.",
                trailingContent = {
                    AetherSwitch(
                        checked = prefs.textShadowEnabled,
                        onCheckedChange = viewModel::setTextShadowEnabled,
                    )
                },
            )

            Spacer(modifier = Modifier.height(AetherSpacing.Xl))
        }
    }
}

@Composable
private fun LibraryWallpaperThumb(
    item: WallpaperLibraryItem,
    isSelected: Boolean,
    viewModel: SettingsViewModel,
    onPreview: () -> Unit,
    onDelete: () -> Unit,
    compact: Boolean = false,
) {
    var thumbBitmap by remember(item.id, item.thumbnailPath) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(item.id, item.thumbnailPath) {
        thumbBitmap = viewModel.loadWallpaperThumbnail(item)?.asImageBitmap()
    }
    val thumbWidth = if (compact) 74.dp else 96.dp

    Column(
        modifier = Modifier.width(thumbWidth),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(AetherShapes.medium)
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable(role = Role.Button, onClick = onPreview),
        ) {
            thumbBitmap?.let { bmp ->
                Image(
                    bitmap = bmp,
                    contentDescription = item.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(AetherThemeTokens.colors.accentBrush),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_check),
                        contentDescription = "Active",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
            if (!compact) {
                item.accentColorArgb?.let { argb ->
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(argb)),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = item.displayName,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (isSelected) AetherThemeTokens.colors.cyan else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (!compact) {
            Text(
                text = "Delete",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.85f),
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onDelete)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun PresetMiniTile(
    preset: PresetOption,
    selected: Boolean,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    fillWidth: Boolean = false,
) {
    Column(
        modifier = (if (fillWidth) Modifier.fillMaxWidth() else Modifier.width(72.dp))
            .clip(AetherShapes.medium)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(AetherShapes.medium),
        ) {
            WallpaperLayer(
                config = WallpaperLayerConfig(
                    wallpaperId = preset.id,
                    scrimAlpha = 0.08f,
                    gradientVignetteEnabled = false,
                ),
                isDarkTheme = isDarkTheme,
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(AetherThemeTokens.colors.accentBrush),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_check),
                        contentDescription = "Active",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(11.dp),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = preset.label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            ),
            color = if (selected) AetherThemeTokens.colors.cyan else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AppearanceSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueText: String,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = valueText,
                style = AetherThemeTokens.extraTypography.monoSmall,
                color = AetherThemeTokens.colors.accent,
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = AetherThemeTokens.colors.accent,
                activeTrackColor = AetherThemeTokens.colors.accent,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        )
    }
}

@Composable
internal fun VisualEffectsPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val prefs = state.prefs

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(title = "Visual Effects", onBack = onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AetherSpacing.PageMargin),
        ) {
            Text(
                text = "Every effect runs independently on a single optimized GPU clock and works over any wallpaper.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = AetherSpacing.Md),
            )

            AetherHairlineDivider()
            EffectToggleRow("Star particles", "Subtle drifting dust and star points.", prefs.starParticlesEnabled, viewModel::setStarParticlesEnabled)
            AetherHairlineDivider()
            EffectToggleRow("Twinkling effects", "Soft cyan & lavender shimmer highlights.", prefs.twinkleEnabled, viewModel::setTwinkleEnabled)
            AetherHairlineDivider()
            EffectToggleRow("Glow effects", "Subtle halo behind clock and letter badge.", prefs.glowEffectsEnabled, viewModel::setGlowEffectsEnabled)
            AetherHairlineDivider()
            EffectToggleRow("Clock animations", "Rolling digit transitions and breathing cyan colon.", prefs.clockAnimationsEnabled, viewModel::setClockAnimationsEnabled)
            AetherHairlineDivider()
            EffectToggleRow("App list animations", "Smooth placement and reorder motion.", prefs.listAnimationsEnabled, viewModel::setListAnimationsEnabled)
            AetherHairlineDivider()
            EffectToggleRow("Subtle background wash", "Gentle indigo top aura over any photo.", prefs.ambientBackgroundEffectsEnabled, viewModel::setAmbientBackgroundEffectsEnabled)
            Spacer(modifier = Modifier.height(AetherSpacing.Xl))
        }
    }
}

@Composable
private fun EffectToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    AetherSettingsRow(
        title = title,
        subtitle = subtitle,
        trailingContent = { AetherSwitch(checked = checked, onCheckedChange = onCheckedChange) },
    )
}
