package app.aether.feature.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherCard
import app.aether.core.designsystem.component.AetherChip
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherPrimaryButton
import app.aether.core.designsystem.component.AetherSecondaryButton
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSegmentedControl
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.effects.AetherAmbientEffectsOverlay
import app.aether.core.designsystem.effects.AetherClockDisplay
import app.aether.core.designsystem.effects.LocalCustomWallpaperBitmap
import app.aether.core.designsystem.effects.ScrimToneOption
import app.aether.core.designsystem.effects.VisualEffectsConfig
import app.aether.core.designsystem.effects.WallpaperLayer
import app.aether.core.designsystem.effects.WallpaperLayerConfig
import app.aether.core.designsystem.effects.WallpaperScaleOption
import app.aether.core.designsystem.effects.rememberEffectiveDarkBackdrop
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperPresets
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
import kotlinx.collections.immutable.persistentListOf
import java.util.Locale

private data class PresetOption(
    val id: String,
    val label: String,
)

private val BUILT_IN_PRESETS = listOf(
    PresetOption(WallpaperPresets.OBSIDIAN_RIDGE, "Default"),
    PresetOption(WallpaperPresets.MONOCHROME_HORIZON, "Horizon"),
    PresetOption(WallpaperPresets.DEEP_VOID, "Deep Void"),
    PresetOption(WallpaperPresets.SOLID, "Solid"),
)

/**
 * Full-featured independent Wallpaper & Visual Effects Customizer.
 * Features:
 * - Live interactive preview with pinch-to-zoom & drag-to-pan framing
 * - Zero-permission gallery import via Android Photo Picker (persisted internally)
 * - Built-in default & procedural monochrome presets
 * - Separate scaling, zoom, X/Y position, scrim tone/opacity, vignette, and shadow controls
 * - Individual toggles for every visual effect (stars, twinkle, glow, clock, list, ambient aura)
 */
@Composable
internal fun WallpaperCustomizerPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val prefs = state.prefs
    val customBitmap = LocalCustomWallpaperBitmap.current

    val isDarkTheme = when (prefs.themePolarity) {
        ThemePolarity.DARK -> true
        ThemePolarity.LIGHT -> false
        ThemePolarity.SYSTEM -> isSystemInDarkTheme()
    }
    val scrimToneOption = when (prefs.scrimTone) {
        WallpaperScrimTone.AUTO -> ScrimToneOption.AUTO
        WallpaperScrimTone.DARK -> ScrimToneOption.DARK
        WallpaperScrimTone.LIGHT -> ScrimToneOption.LIGHT
    }
    val scaleOption = when (prefs.wallpaperScaleMode) {
        WallpaperScaleMode.CROP -> WallpaperScaleOption.CROP
        WallpaperScaleMode.FIT -> WallpaperScaleOption.FIT
        WallpaperScaleMode.FILL_WIDTH -> WallpaperScaleOption.FILL_WIDTH
    }
    val isDarkBackdrop = rememberEffectiveDarkBackdrop(scrimToneOption, isDarkTheme)

    val previewConfig = remember(prefs, customBitmap) {
        WallpaperLayerConfig(
            wallpaperId = prefs.wallpaperId,
            customBitmap = customBitmap,
            scaleMode = scaleOption,
            zoom = prefs.wallpaperZoom,
            offsetX = prefs.wallpaperOffsetX,
            offsetY = prefs.wallpaperOffsetY,
            scrimAlpha = prefs.scrimAlpha,
            scrimTone = scrimToneOption,
            gradientVignetteEnabled = prefs.gradientVignetteEnabled,
        )
    }
    val previewEffects = remember(prefs) {
        VisualEffectsConfig(
            starParticlesEnabled = prefs.starParticlesEnabled,
            twinkleEnabled = prefs.twinkleEnabled,
            glowEffectsEnabled = prefs.glowEffectsEnabled,
            clockAnimationsEnabled = prefs.clockAnimationsEnabled,
            listAnimationsEnabled = prefs.listAnimationsEnabled,
            ambientBackgroundEffectsEnabled = prefs.ambientBackgroundEffectsEnabled,
            textShadowEnabled = prefs.textShadowEnabled,
            reduceAnimations = prefs.reduceAnimations,
        )
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.importWallpaperFromUri(uri)
        }
    }

    val fallbackDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importWallpaperFromUri(uri)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(
            title = "Wallpaper & Effects",
            onBack = onBack,
            trailingAction = {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = viewModel::resetWallpaperToDefault)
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
            // Live interactive preview with pinch-to-zoom & drag-to-pan
            val previewPrimary = if (isDarkBackdrop) Color(0xFFF6F7F8) else Color(0xFF14171C)
            val previewSecondary = if (isDarkBackdrop) Color(0xFFB5BDC7) else Color(0xFF424A56)
            val previewShadow = if (prefs.textShadowEnabled && prefs.wallpaperId != WallpaperPresets.SOLID) {
                Shadow(
                    color = if (isDarkBackdrop) Color.Black.copy(alpha = 0.58f) else Color.White.copy(alpha = 0.72f),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 8f,
                )
            } else {
                null
            }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(256.dp)
                    .clip(AetherShapes.large)
                    .pointerInput(prefs.wallpaperZoom, prefs.wallpaperOffsetX, prefs.wallpaperOffsetY) {
                        detectTransformGestures { _, pan, gestureZoom, _ ->
                            val newZoom = (prefs.wallpaperZoom * gestureZoom).coerceIn(1.0f, 3.0f)
                            val newX = (prefs.wallpaperOffsetX + pan.x / 220f).coerceIn(-1f, 1f)
                            val newY = (prefs.wallpaperOffsetY + pan.y / 220f).coerceIn(-1f, 1f)
                            viewModel.setWallpaperTransform(newZoom, newX, newY)
                        }
                    },
                shape = AetherShapes.large,
                border = BorderStroke(AetherSize.Hairline, AetherThemeTokens.colors.divider),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    WallpaperLayer(config = previewConfig, isDarkTheme = isDarkTheme)
                    AetherAmbientEffectsOverlay(config = previewEffects, isDarkBackdrop = isDarkBackdrop)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        AetherClockDisplay(
                            hoursText = "09",
                            minutesText = "41",
                            dateText = "SAT · DEC 26",
                            primaryColor = previewPrimary,
                            secondaryColor = previewSecondary,
                            animationsEnabled = prefs.clockAnimationsEnabled && !prefs.reduceAnimations,
                            textShadowEnabled = prefs.textShadowEnabled && prefs.wallpaperId != WallpaperPresets.SOLID,
                            isDarkBackdrop = isDarkBackdrop,
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Messages", "Camera").forEach { sample ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isDarkBackdrop) Color.White.copy(alpha = 0.16f)
                                                else Color.Black.copy(alpha = 0.12f),
                                            ),
                                    )
                                    Text(
                                        text = sample,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.sp,
                                            shadow = previewShadow,
                                        ),
                                        color = previewPrimary,
                                    )
                                }
                            }
                        }
                    }

                    // Subtle gesture hint chip in top-right of preview
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.42f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp),
                    ) {
                        Text(
                            text = "Pinch / drag to frame",
                            style = AetherThemeTokens.extraTypography.monoSmall.copy(fontSize = 10.sp),
                            color = Color.White.copy(alpha = 0.88f),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            // Gallery selection actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
            ) {
                AetherPrimaryButton(
                    text = "Choose from gallery",
                    onClick = {
                        runCatching {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        }.onFailure {
                            fallbackDocLauncher.launch(arrayOf("image/*"))
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                if (prefs.customWallpaperPath != null) {
                    AetherSecondaryButton(
                        text = "Remove",
                        onClick = viewModel::removeCustomWallpaper,
                        modifier = Modifier.weight(0.42f),
                    )
                }
            }

            state.wallpaperMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherThemeTokens.colors.accent,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
            }

            // Wallpaper presets row
            AetherSectionHeader(title = "Presets")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
            ) {
                BUILT_IN_PRESETS.forEach { preset ->
                    val selected = prefs.wallpaperId == preset.id
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(0.76f)
                            .clip(AetherShapes.medium)
                            .clickable(role = Role.Button) { viewModel.setWallpaper(preset.id) },
                        shape = AetherShapes.medium,
                        border = BorderStroke(
                            if (selected) 1.5.dp else AetherSize.Hairline,
                            if (selected) AetherThemeTokens.colors.accent else AetherThemeTokens.colors.divider,
                        ),
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            WallpaperLayer(
                                config = WallpaperLayerConfig(
                                    wallpaperId = preset.id,
                                    scrimAlpha = 0.2f,
                                    gradientVignetteEnabled = false,
                                ),
                                isDarkTheme = isDarkTheme,
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .background(Color.Black.copy(alpha = 0.56f))
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (selected) {
                                Icon(
                                    painter = painterResource(DsR.drawable.ic_aether_check),
                                    contentDescription = "Selected",
                                    tint = AetherThemeTokens.colors.accent,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(14.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (customBitmap != null) {
                val gallerySelected = prefs.wallpaperId == WallpaperPresets.GALLERY
                AetherCard(
                    selected = gallerySelected,
                    onClick = { viewModel.setWallpaper(WallpaperPresets.GALLERY) },
                ) {
                    AetherSettingsRow(
                        title = "Saved gallery photo",
                        subtitle = "Stored locally inside Aether · persists across restarts",
                        trailingContent = {
                            if (gallerySelected) {
                                Icon(
                                    painter = painterResource(DsR.drawable.ic_aether_check),
                                    contentDescription = "Active",
                                    tint = AetherThemeTokens.colors.accent,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        },
                    )
                }
            }

            // Independent Scaling, Cropping & Positioning
            AetherSectionHeader(title = "Scaling & Position")
            AetherCard {
                Column(
                    modifier = Modifier.padding(AetherSpacing.Md),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val modes = WallpaperScaleMode.entries
                    AetherSegmentedControl(
                        options = persistentListOf("Crop", "Fit", "Width"),
                        selectedIndex = modes.indexOf(prefs.wallpaperScaleMode).coerceAtLeast(0),
                        onSelect = { idx -> viewModel.setWallpaperScaleMode(modes[idx]) },
                    )

                    LabeledSlider(
                        label = "Zoom",
                        valueText = String.format(Locale.US, "%.2fx", prefs.wallpaperZoom),
                        value = prefs.wallpaperZoom,
                        valueRange = 1.0f..3.0f,
                        onValueChange = viewModel::setWallpaperZoom,
                    )

                    LabeledSlider(
                        label = "Horizontal position",
                        valueText = "${(prefs.wallpaperOffsetX * 100).toInt()}%",
                        value = prefs.wallpaperOffsetX,
                        valueRange = -1.0f..1.0f,
                        onValueChange = { x -> viewModel.setWallpaperOffset(x, prefs.wallpaperOffsetY) },
                    )

                    LabeledSlider(
                        label = "Vertical position",
                        valueText = "${(prefs.wallpaperOffsetY * 100).toInt()}%",
                        value = prefs.wallpaperOffsetY,
                        valueRange = -1.0f..1.0f,
                        onValueChange = { y -> viewModel.setWallpaperOffset(prefs.wallpaperOffsetX, y) },
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
                    ) {
                        AetherChip(
                            label = "Top",
                            selected = prefs.wallpaperOffsetY <= -0.8f,
                            onClick = { viewModel.setWallpaperOffset(0f, -0.9f) },
                        )
                        AetherChip(
                            label = "Center",
                            selected = prefs.wallpaperOffsetX == 0f && prefs.wallpaperOffsetY == 0f && prefs.wallpaperZoom == 1.0f,
                            onClick = viewModel::resetWallpaperFraming,
                        )
                        AetherChip(
                            label = "Bottom",
                            selected = prefs.wallpaperOffsetY >= 0.8f,
                            onClick = { viewModel.setWallpaperOffset(0f, 0.9f) },
                        )
                    }
                }
            }

            // Readability & Contrast controls
            AetherSectionHeader(title = "Readability")
            AetherCard {
                Column(
                    modifier = Modifier.padding(AetherSpacing.Md),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val tones = WallpaperScrimTone.entries
                    AetherSegmentedControl(
                        options = persistentListOf("Auto", "Dark scrim", "Light scrim"),
                        selectedIndex = tones.indexOf(prefs.scrimTone).coerceAtLeast(0),
                        onSelect = { idx -> viewModel.setScrimTone(tones[idx]) },
                    )
                    LabeledSlider(
                        label = "Readability scrim",
                        valueText = "${(prefs.scrimAlpha * 100).toInt()}%",
                        value = prefs.scrimAlpha,
                        valueRange = 0f..0.95f,
                        onValueChange = viewModel::setScrimAlpha,
                    )
                }
                AetherHairlineDivider()
                AetherSettingsRow(
                    title = "Edge gradient vignette",
                    subtitle = "Darkens behind clock and favorites while keeping center clear.",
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
                    subtitle = "Improves clock and app label contrast on bright wallpapers.",
                    trailingContent = {
                        AetherSwitch(
                            checked = prefs.textShadowEnabled,
                            onCheckedChange = viewModel::setTextShadowEnabled,
                        )
                    },
                )
            }

            // Independent Visual Effects toggles
            AetherSectionHeader(title = "Visual Effects (Independent)")
            AetherCard {
                EffectToggleRow(
                    title = "Star particles",
                    subtitle = "Optional subtle drifting dust and star points.",
                    checked = prefs.starParticlesEnabled,
                    onCheckedChange = viewModel::setStarParticlesEnabled,
                )
                AetherHairlineDivider()
                EffectToggleRow(
                    title = "Twinkling effects",
                    subtitle = "Soft ambient shimmer highlights.",
                    checked = prefs.twinkleEnabled,
                    onCheckedChange = viewModel::setTwinkleEnabled,
                )
                AetherHairlineDivider()
                EffectToggleRow(
                    title = "Glow effects",
                    subtitle = "Subtle radial halo behind clock and letter indicator.",
                    checked = prefs.glowEffectsEnabled,
                    onCheckedChange = viewModel::setGlowEffectsEnabled,
                )
                AetherHairlineDivider()
                EffectToggleRow(
                    title = "Clock animations",
                    subtitle = "Smooth rolling digit transitions and breathing colon.",
                    checked = prefs.clockAnimationsEnabled,
                    onCheckedChange = viewModel::setClockAnimationsEnabled,
                )
                AetherHairlineDivider()
                EffectToggleRow(
                    title = "App list animations",
                    subtitle = "Fluid entrance and placement motion in Home & Drawer.",
                    checked = prefs.listAnimationsEnabled,
                    onCheckedChange = viewModel::setListAnimationsEnabled,
                )
                AetherHairlineDivider()
                EffectToggleRow(
                    title = "Subtle background effects",
                    subtitle = "Restrained atmospheric depth wash over any wallpaper.",
                    checked = prefs.ambientBackgroundEffectsEnabled,
                    onCheckedChange = viewModel::setAmbientBackgroundEffectsEnabled,
                )
            }

            Spacer(modifier = Modifier.height(AetherSpacing.Lg))
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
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
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = AetherThemeTokens.colors.accent,
                activeTrackColor = AetherThemeTokens.colors.accent,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        )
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
        trailingContent = {
            AetherSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        },
    )
}
