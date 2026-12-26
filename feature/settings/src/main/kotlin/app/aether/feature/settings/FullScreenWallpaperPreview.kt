package app.aether.feature.settings

import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperApplyTarget
import app.aether.core.model.WallpaperPresets
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
import app.aether.core.model.WallpaperTarget
import java.util.Locale

private enum class PreviewControlTab(val label: String) {
    FRAME("Frame & Position"),
    APPEARANCE("Blur & Overlay"),
}

@Composable
internal fun FullScreenWallpaperPreview(
    session: WallpaperPreviewSession,
    prefs: LauncherPreferences,
    onApply: (
        applyTarget: WallpaperApplyTarget,
        scaleMode: WallpaperScaleMode,
        zoom: Float,
        offsetX: Float,
        offsetY: Float,
        scrimAlpha: Float,
        scrimTone: WallpaperScrimTone,
        blurDp: Float,
        opacity: Float,
        gradientVignetteEnabled: Boolean,
        textShadowEnabled: Boolean,
    ) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(enabled = !session.isBusy) { onCancel() }

    val initialDrawer = session.target == WallpaperTarget.DRAWER
    var applyTarget by remember(session) {
        mutableStateOf(if (initialDrawer) WallpaperApplyTarget.DRAWER else WallpaperApplyTarget.HOME)
    }
    val previewingDrawer = applyTarget == WallpaperApplyTarget.DRAWER

    val savedBitmap = if (initialDrawer) LocalDrawerWallpaperBitmap.current else LocalCustomWallpaperBitmap.current
    val previewBitmap = remember(session.stagedDraft, session.libraryBitmap, savedBitmap) {
        session.stagedDraft?.previewBitmap?.asImageBitmap()
            ?: session.libraryBitmap?.asImageBitmap()
            ?: savedBitmap
    }

    var scaleMode by remember(session) {
        mutableStateOf(if (initialDrawer) prefs.drawerWallpaperScaleMode else prefs.wallpaperScaleMode)
    }
    var zoom by remember(session) {
        mutableFloatStateOf(if (initialDrawer) prefs.drawerWallpaperZoom else prefs.wallpaperZoom)
    }
    var offsetX by remember(session) {
        mutableFloatStateOf(if (initialDrawer) prefs.drawerWallpaperOffsetX else prefs.wallpaperOffsetX)
    }
    var offsetY by remember(session) {
        mutableFloatStateOf(if (initialDrawer) prefs.drawerWallpaperOffsetY else prefs.wallpaperOffsetY)
    }
    var scrimAlpha by remember(session) {
        mutableFloatStateOf(if (initialDrawer) prefs.drawerScrimAlpha else prefs.scrimAlpha)
    }
    var scrimTone by remember(session) {
        mutableStateOf(if (initialDrawer) prefs.drawerScrimTone else prefs.scrimTone)
    }
    var blurDp by remember(session) {
        mutableFloatStateOf(if (initialDrawer) prefs.drawerWallpaperBlurDp else prefs.wallpaperBlurDp)
    }
    var opacity by remember(session) {
        mutableFloatStateOf(if (initialDrawer) prefs.drawerWallpaperOpacity else prefs.wallpaperOpacity)
    }
    var controlTab by remember { mutableStateOf(PreviewControlTab.FRAME) }

    val isDarkTheme = when (prefs.themePolarity) {
        ThemePolarity.DARK -> true
        ThemePolarity.LIGHT -> false
        ThemePolarity.SYSTEM -> isSystemInDarkTheme()
    }
    val toneOption = when (scrimTone) {
        WallpaperScrimTone.AUTO -> ScrimToneOption.AUTO
        WallpaperScrimTone.DARK -> ScrimToneOption.DARK
        WallpaperScrimTone.LIGHT -> ScrimToneOption.LIGHT
    }
    val scaleOption = when (scaleMode) {
        WallpaperScaleMode.CROP -> WallpaperScaleOption.CROP
        WallpaperScaleMode.FIT -> WallpaperScaleOption.FIT
        WallpaperScaleMode.FILL_WIDTH -> WallpaperScaleOption.FILL_WIDTH
    }
    val isDarkBackdrop = rememberEffectiveDarkBackdrop(toneOption, isDarkTheme)

    val primaryInk = if (isDarkBackdrop) Color(0xFFF4F7FF) else Color(0xFF0B1229)
    val secondaryInk = if (isDarkBackdrop) Color(0xFFC4B5FD) else Color(0xFF42517A)
    val labelShadow = if (prefs.textShadowEnabled && session.wallpaperId != WallpaperPresets.SOLID) {
        Shadow(
            color = if (isDarkBackdrop) Color(0xFF02040E).copy(alpha = 0.62f) else Color.White.copy(alpha = 0.72f),
            offset = Offset(0f, 1.5f),
            blurRadius = 10f,
        )
    } else null

    val wallpaperConfig = remember(
        session.wallpaperId,
        previewBitmap,
        scaleOption,
        zoom,
        offsetX,
        offsetY,
        scrimAlpha,
        toneOption,
        blurDp,
        opacity,
        prefs.gradientVignetteEnabled,
    ) {
        WallpaperLayerConfig(
            wallpaperId = session.wallpaperId,
            customBitmap = previewBitmap,
            scaleMode = scaleOption,
            zoom = zoom,
            offsetX = offsetX,
            offsetY = offsetY,
            scrimAlpha = scrimAlpha,
            scrimTone = toneOption,
            gradientVignetteEnabled = prefs.gradientVignetteEnabled,
            blurDp = blurDp,
            opacity = opacity,
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = {
                    zoom = 1.0f
                    offsetX = 0f
                    offsetY = 0f
                })
            }
            .pointerInput(Unit) {
                detectTransformGestures { _, pan, gestureZoom, _ ->
                    zoom = (zoom * gestureZoom).coerceIn(1.0f, 3.0f)
                    val sens = 1f / (size.width.coerceAtLeast(1) * 0.5f)
                    offsetX = (offsetX + pan.x * sens).coerceIn(-1f, 1f)
                    offsetY = (offsetY + pan.y * sens).coerceIn(-1f, 1f)
                }
            },
    ) {
        WallpaperLayer(config = wallpaperConfig, isDarkTheme = isDarkTheme)

        if (!previewingDrawer) {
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

        // Live simulated launcher chrome
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = AetherSpacing.Lg),
        ) {
            Spacer(modifier = Modifier.height(AetherSpacing.Lg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                if (!previewingDrawer) {
                    AetherClockDisplay(
                        hoursText = "09",
                        minutesText = "41",
                        dateText = "SAT · DEC 26",
                        primaryColor = primaryInk,
                        secondaryColor = secondaryInk,
                        animationsEnabled = prefs.clockAnimationsEnabled && !prefs.reduceAnimations,
                        textShadowEnabled = prefs.textShadowEnabled && session.wallpaperId != WallpaperPresets.SOLID,
                        isDarkBackdrop = isDarkBackdrop,
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "APP DRAWER",
                            style = AetherThemeTokens.extraTypography.monoSmall.copy(letterSpacing = 1.6.sp),
                            color = AetherThemeTokens.colors.cyan,
                        )
                        listOf("Calendar", "Camera", "Chrome", "Files").forEach { app ->
                            Text(
                                text = app,
                                style = MaterialTheme.typography.titleMedium.copy(shadow = labelShadow),
                                color = primaryInk,
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = session.stagedDraft?.formatLabel
                            ?: session.libraryItem?.formatLabel
                            ?: applyTarget.label.uppercase(Locale.US),
                        style = AetherThemeTokens.extraTypography.monoSmall.copy(
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            shadow = labelShadow,
                        ),
                        color = AetherThemeTokens.colors.cyan,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = String.format(Locale.US, "%.1fx", zoom),
                        style = AetherThemeTokens.extraTypography.monoSmall.copy(shadow = labelShadow),
                        color = primaryInk.copy(alpha = 0.85f),
                    )
                }
            }

            if (!previewingDrawer) {
                Spacer(modifier = Modifier.height(26.dp))
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    listOf("Messages", "Phone", "Camera").forEach { sample ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isDarkBackdrop) Color(0xFFE0E7FF).copy(alpha = 0.16f)
                                        else Color(0xFF132A54).copy(alpha = 0.12f),
                                    ),
                            )
                            Text(
                                text = sample,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 16.sp,
                                    shadow = labelShadow,
                                ),
                                color = primaryInk,
                            )
                        }
                    }
                }
            }
        }

        // Bottom floating adjustment sheet — gradient scrim only, zero card box borders!
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.18f to Color(0xFF040814).copy(alpha = 0.68f),
                        1f to Color(0xFF040814).copy(alpha = 0.96f),
                    ),
                )
                .safeDrawingPadding()
                .padding(horizontal = AetherSpacing.Lg, vertical = AetherSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Apply target row: Home / Drawer / Both
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "APPLY TO",
                    style = AetherThemeTokens.extraTypography.monoSmall.copy(fontSize = 10.sp, letterSpacing = 1.2.sp),
                    color = Color.White.copy(alpha = 0.56f),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    WallpaperApplyTarget.entries.forEach { tgt ->
                        val active = applyTarget == tgt
                        Text(
                            text = tgt.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 13.sp,
                            ),
                            color = if (active) AetherThemeTokens.colors.cyan else Color.White.copy(alpha = 0.54f),
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable(role = Role.Tab) { applyTarget = tgt }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            // Tab switcher between Frame & Position / Blur & Overlay
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                PreviewControlTab.entries.forEach { tab ->
                    val selected = controlTab == tab
                    Column(
                        modifier = Modifier
                            .clickable(role = Role.Tab) { controlTab = tab }
                            .padding(vertical = 2.dp),
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.50f),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .height(2.dp)
                                .width(if (selected) 32.dp else 0.dp)
                                .clip(CircleShape)
                                .background(AetherThemeTokens.colors.accentBrush),
                        )
                    }
                }
            }

            when (controlTab) {
                PreviewControlTab.FRAME -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        listOf(
                            WallpaperScaleMode.CROP to "Center Crop",
                            WallpaperScaleMode.FIT to "Fit",
                            WallpaperScaleMode.FILL_WIDTH to "Fill Width",
                        ).forEach { (mode, label) ->
                            val active = scaleMode == mode
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                                color = if (active) AetherThemeTokens.colors.cyan else Color.White.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(role = Role.Tab) { scaleMode = mode }
                                    .padding(vertical = 2.dp, horizontal = 2.dp),
                            )
                        }
                    }

                    PreviewSliderRow(
                        label = "Zoom",
                        value = zoom,
                        range = 1.0f..3.0f,
                        displayValue = String.format(Locale.US, "%.1fx", zoom),
                        onValueChange = { zoom = it },
                    )
                    PreviewSliderRow(
                        label = "Pos X",
                        value = offsetX,
                        range = -1f..1f,
                        displayValue = "${(offsetX * 100).toInt()}%",
                        onValueChange = { offsetX = it },
                    )
                    PreviewSliderRow(
                        label = "Pos Y",
                        value = offsetY,
                        range = -1f..1f,
                        displayValue = "${(offsetY * 100).toInt()}%",
                        onValueChange = { offsetY = it },
                    )
                }

                PreviewControlTab.APPEARANCE -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Overlay tint",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            listOf(
                                WallpaperScrimTone.AUTO to "Auto",
                                WallpaperScrimTone.DARK to "Dark",
                                WallpaperScrimTone.LIGHT to "Light",
                            ).forEach { (tone, label) ->
                                val active = scrimTone == tone
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                    ),
                                    color = if (active) AetherThemeTokens.colors.lavender else Color.White.copy(alpha = 0.50f),
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable(role = Role.Tab) { scrimTone = tone }
                                        .padding(horizontal = 2.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    PreviewSliderRow(
                        label = "Dim",
                        value = scrimAlpha,
                        range = 0f..0.95f,
                        displayValue = "${(scrimAlpha * 100).toInt()}%",
                        onValueChange = { scrimAlpha = it },
                    )
                    PreviewSliderRow(
                        label = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) "Blur" else "Blur*",
                        value = blurDp,
                        range = 0f..24f,
                        displayValue = "${blurDp.toInt()}dp",
                        onValueChange = { blurDp = it },
                    )
                    PreviewSliderRow(
                        label = "Opacity",
                        value = opacity,
                        range = 0.25f..1.0f,
                        displayValue = "${(opacity * 100).toInt()}%",
                        onValueChange = { opacity = it },
                    )
                }
            }

            // Footer action buttons: Cancel / Reset / Apply
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = !session.isBusy, role = Role.Button, onClick = onCancel)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                )

                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Normal),
                    color = Color(0xFFC4B5FD),
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(enabled = !session.isBusy, role = Role.Button) {
                            scaleMode = WallpaperScaleMode.CROP
                            zoom = 1.0f
                            offsetX = 0f
                            offsetY = 0f
                            scrimAlpha = if (previewingDrawer) 0.42f else 0.15f
                            scrimTone = WallpaperScrimTone.AUTO
                            blurDp = 0f
                            opacity = 1.0f
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AetherThemeTokens.colors.accentBrush)
                        .clickable(enabled = !session.isBusy, role = Role.Button) {
                            onApply(
                                applyTarget,
                                scaleMode,
                                zoom,
                                offsetX,
                                offsetY,
                                scrimAlpha,
                                scrimTone,
                                blurDp,
                                opacity,
                                prefs.gradientVignetteEnabled,
                                prefs.textShadowEnabled,
                            )
                        }
                        .padding(horizontal = 24.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = if (session.isBusy) "Saving…" else "Apply",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                        ),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewSliderRow(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    displayValue: String,
    onValueChange: (Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(30.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.72f),
            modifier = Modifier.width(50.dp),
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = AetherThemeTokens.colors.cyan,
                activeTrackColor = AetherThemeTokens.colors.accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.22f),
            ),
        )
        Text(
            text = displayValue,
            style = AetherThemeTokens.extraTypography.monoSmall,
            color = AetherThemeTokens.colors.cyan,
            modifier = Modifier.width(42.dp),
        )
    }
}
