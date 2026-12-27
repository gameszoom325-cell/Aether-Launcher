package app.aether.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherChip
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherIconTile
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSegmentedControl
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppFontFamily
import app.aether.core.model.AppFontWeight
import app.aether.core.model.HomeClockStyle
import app.aether.core.model.HomeDateFormat
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import kotlinx.collections.immutable.persistentListOf
import kotlin.math.roundToInt

private enum class AppearancePreviewMode(val label: String) {
    HOME("Home"),
    DRAWER("Drawer"),
    BOTH("Both"),
}

private enum class FontRoleTab(val label: String) {
    GLOBAL("Global"),
    CLOCK("Clock"),
    HEADINGS("Headings"),
    UI("UI Text"),
}

private val CURATED_APPEARANCE_FONTS = listOf(
    AppFontFamily.PLUS_JAKARTA_SANS,
    AppFontFamily.ROBOTO,
    AppFontFamily.OUTFIT,
    AppFontFamily.SPACE_GROTESK,
    AppFontFamily.SATOSHI,
    AppFontFamily.JETBRAINS_MONO,
    AppFontFamily.SYSTEM,
    AppFontFamily.SORA,
    AppFontFamily.CLASH_DISPLAY,
    AppFontFamily.SYNE,
)

internal fun IconMaskShape.toComposeShape(): Shape = when (this) {
    IconMaskShape.SQUIRCLE -> RoundedCornerShape(14.dp)
    IconMaskShape.ROUNDED_SQUARE -> RoundedCornerShape(9.dp)
    IconMaskShape.CIRCLE -> CircleShape
    IconMaskShape.SHARP -> RectangleShape
}

/**
 * Unified Minimal Monochrome Appearance Studio:
 * - Live Preview Stage (Home / Drawer / Both) using real installed app icons
 * - All 7 distinct Icon Styles + 4 Icon Shapes
 * - Draft-buffered Icon Size, Icon Spacing, Clock Scale & Label Size sliders (zero 60Hz DataStore writes)
 * - Independent Global / Clock / Headings / UI Text font roles + Font Weight + Clock Style
 * - Direct shortcuts to third-party Icon Packs and full Fonts Library (Inter, Montserrat, Poppins,
 *   Manrope, DM Sans, Urbanist, IBM Plex Sans/Mono, Space Mono + custom TTF/OTF)
 * - One-tap Reset to Default
 */
@Composable
internal fun AppearanceStudioPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
    onOpenFontsStudio: () -> Unit,
    onOpenIconPacks: () -> Unit,
) {
    val prefs = state.prefs
    var previewMode by remember { mutableStateOf(AppearancePreviewMode.BOTH) }
    var fontRole by remember { mutableStateOf(FontRoleTab.GLOBAL) }
    var confirmReset by remember { mutableStateOf(false) }

    val sampleApps = remember(state.allApps) {
        state.allApps.filter { !it.isHidden }.take(4)
    }

    val activeRoleFont: AppFontFamily? = when (fontRole) {
        FontRoleTab.GLOBAL -> prefs.fontFamily
        FontRoleTab.CLOCK -> prefs.clockFontFamily
        FontRoleTab.HEADINGS -> prefs.headingFontFamily
        FontRoleTab.UI -> prefs.uiFontFamily
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(
            title = "Appearance",
            onBack = onBack,
            trailingAction = {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { confirmReset = true }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                )
            },
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
        ) {
            // === LIVE PREVIEW STAGE ===
            AetherSegmentedControl(
                options = persistentListOf("Home", "Drawer", "Both"),
                selectedIndex = previewMode.ordinal,
                onSelect = { previewMode = AppearancePreviewMode.entries[it] },
            )
            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, AetherThemeTokens.colors.divider, RoundedCornerShape(16.dp))
                    .padding(18.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (previewMode != AppearancePreviewMode.DRAWER) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "09:41",
                                style = AetherThemeTokens.extraTypography.clockDisplayHero.copy(
                                    fontSize = (42f * prefs.homeClockScale.coerceIn(0.75f, 1.3f)).sp,
                                    lineHeight = (46f * prefs.homeClockScale.coerceIn(0.75f, 1.3f)).sp,
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            if (prefs.homeDateFormat != HomeDateFormat.HIDDEN) {
                                Text(
                                    text = when (prefs.homeDateFormat) {
                                        HomeDateFormat.SHORT_UPPER -> "SAT · DEC 26"
                                        HomeDateFormat.FULL -> "Saturday, December 26"
                                        HomeDateFormat.NUMERIC -> "26/12/2026"
                                        HomeDateFormat.HIDDEN -> ""
                                    },
                                    style = AetherThemeTokens.extraTypography.editorialDate,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    if (previewMode == AppearancePreviewMode.BOTH) {
                        AetherHairlineDivider()
                    }

                    if (previewMode != AppearancePreviewMode.HOME) {
                        Text(
                            text = "App Drawer",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    // Live real-app icon preview strip reflecting active Icon Style, Shape, Size, Spacing & Labels
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val iconDp = prefs.homeIconSizeDp.coerceIn(32, 52).dp
                        val shape = prefs.iconMaskShape.toComposeShape()
                        if (sampleApps.isEmpty()) {
                            listOf("M" to "Messages", "C" to "Camera", "F" to "Files", "S" to "Settings").forEach { (ch, name) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    StyleBadgePreviewGlyph(
                                        mode = prefs.iconPackMode,
                                        shape = shape,
                                        letter = ch,
                                        sizeDp = iconDp.value.roundToInt(),
                                    )
                                    if (prefs.homeShowLabels) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = (11f * prefs.iconLabelScale).sp,
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        } else {
                            sampleApps.forEach { app ->
                                val bmp = rememberLazyAppIcon(
                                    appKey = app.key,
                                    packageName = app.packageName,
                                    activityName = app.activityName,
                                    userSerial = app.userSerial,
                                    versionCode = app.lastUpdatedMs,
                                    size = iconDp,
                                )
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    if (prefs.showIconsOnHome || previewMode == AppearancePreviewMode.DRAWER) {
                                        AetherIconTile(
                                            size = iconDp,
                                            shape = shape,
                                            bitmap = bmp,
                                            iconRes = if (bmp == null) DsR.drawable.ic_aether_apps else null,
                                            containerColor = Color.Transparent,
                                            iconTint = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    if ((previewMode == AppearancePreviewMode.DRAWER && prefs.drawerShowLabels) ||
                                        (previewMode != AppearancePreviewMode.DRAWER && prefs.homeShowLabels)
                                    ) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = app.displayLabel,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = (11f * prefs.iconLabelScale).sp,
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        text = "${prefs.iconPackMode.label} · ${prefs.iconMaskShape.label} · ${prefs.fontWeight.label}",
                        style = AetherThemeTokens.extraTypography.monoSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // === ICON STYLE (7 genuinely distinct rendering treatments) ===
            AetherSectionHeader(title = "Icon Style", trailingMono = prefs.iconPackMode.label)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                IconPackMode.entries.forEach { mode ->
                    val selected = prefs.iconPackMode == mode
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.onBackground else AetherThemeTokens.colors.divider,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable(role = Role.RadioButton) { viewModel.setIconPackMode(mode) }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                    ) {
                        StyleBadgePreviewGlyph(
                            mode = mode,
                            shape = prefs.iconMaskShape.toComposeShape(),
                            letter = "A",
                            sizeDp = 36,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            // === ICON SHAPE ===
            Spacer(modifier = Modifier.height(12.dp))
            AetherSectionHeader(title = "Icon Shape", trailingMono = prefs.iconMaskShape.label)
            val shapes = IconMaskShape.entries
            AetherSegmentedControl(
                options = persistentListOf("Squircle", "Rounded", "Circle", "Sharp"),
                selectedIndex = shapes.indexOf(prefs.iconMaskShape).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setIconMaskShape(shapes[idx]) },
            )

            // === ICON SIZE & SPACING (Draft-buffered — zero 60Hz DataStore writes!) ===
            Spacer(modifier = Modifier.height(10.dp))
            DraftAppearanceSlider(
                label = "Icon size",
                value = prefs.homeIconSizeDp.toFloat(),
                range = 32f..56f,
                format = { "${it.roundToInt()} dp" },
                onCommit = {
                    val v = it.roundToInt()
                    viewModel.setHomeIconSizeDp(v)
                    viewModel.setDrawerIconSizeDp(v)
                },
            )
            DraftAppearanceSlider(
                label = "Icon spacing",
                value = prefs.homeRowSpacingDp.toFloat(),
                range = 0f..12f,
                format = { "${it.roundToInt()} dp" },
                onCommit = { viewModel.setHomeRowSpacingDp(it.roundToInt()) },
            )

            Spacer(modifier = Modifier.height(8.dp))
            AetherSettingsRow(
                title = "Third-party icon packs & overrides",
                subtitle = "${state.installedIconPacks.size} installed · ${prefs.iconOverrides.size} app overrides",
                onClick = onOpenIconPacks,
            )

            Spacer(modifier = Modifier.height(16.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // === FONT FAMILY & ROLES (Global / Clock / Headings / UI Text) ===
            AetherSectionHeader(title = "Font Family & Roles")
            AetherSegmentedControl(
                options = persistentListOf("Global", "Clock", "Headings", "UI Text"),
                selectedIndex = fontRole.ordinal,
                onSelect = { fontRole = FontRoleTab.entries[it] },
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (fontRole != FontRoleTab.GLOBAL) {
                    AetherChip(
                        label = "Inherit Global",
                        selected = activeRoleFont == null,
                        onClick = {
                            when (fontRole) {
                                FontRoleTab.CLOCK -> viewModel.setClockFontFamily(null)
                                FontRoleTab.HEADINGS -> viewModel.setHeadingFontFamily(null)
                                FontRoleTab.UI -> viewModel.setUiFontFamily(null)
                                FontRoleTab.GLOBAL -> Unit
                            }
                        },
                    )
                }
                CURATED_APPEARANCE_FONTS.forEach { family ->
                    val selected = activeRoleFont == family
                    AetherChip(
                        label = family.displayName,
                        selected = selected,
                        onClick = {
                            when (fontRole) {
                                FontRoleTab.GLOBAL -> viewModel.setFontFamily(family)
                                FontRoleTab.CLOCK -> viewModel.setClockFontFamily(family)
                                FontRoleTab.HEADINGS -> viewModel.setHeadingFontFamily(family)
                                FontRoleTab.UI -> viewModel.setUiFontFamily(family)
                            }
                        },
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            AetherSettingsRow(
                title = "Browse all fonts & custom TTF/OTF",
                subtitle = "Inter, Manrope, Montserrat, Poppins, DM Sans, Urbanist, IBM Plex, Space Mono…",
                onClick = onOpenFontsStudio,
            )

            // === FONT WEIGHT ===
            Spacer(modifier = Modifier.height(10.dp))
            AetherSectionHeader(title = "Font Weight", trailingMono = prefs.fontWeight.label)
            val weights = AppFontWeight.entries
            AetherSegmentedControl(
                options = persistentListOf("Regular", "Medium", "SemiBold", "Bold"),
                selectedIndex = weights.indexOf(prefs.fontWeight).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setFontWeight(weights[idx]) },
            )

            Spacer(modifier = Modifier.height(16.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // === CLOCK TYPOGRAPHY ===
            AetherSectionHeader(title = "Clock Typography", trailingMono = prefs.homeClockStyle.label)
            val clockStyles = HomeClockStyle.entries
            AetherSegmentedControl(
                options = persistentListOf("Inline", "Stacked", "Minimal"),
                selectedIndex = clockStyles.indexOf(prefs.homeClockStyle).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setHomeClockStyle(clockStyles[idx]) },
            )
            Spacer(modifier = Modifier.height(8.dp))
            DraftAppearanceSlider(
                label = "Clock size",
                value = prefs.homeClockScale,
                range = 0.75f..1.40f,
                format = { "${(it * 100).roundToInt()}%" },
                onCommit = viewModel::setHomeClockScale,
            )

            Spacer(modifier = Modifier.height(12.dp))
            AetherHairlineDivider()
            Spacer(modifier = Modifier.height(14.dp))

            // === APP LABEL APPEARANCE ===
            AetherSectionHeader(title = "App Label Appearance")
            AetherSettingsRow(
                title = "Show icons on Home",
                trailingContent = {
                    AetherSwitch(checked = prefs.showIconsOnHome, onCheckedChange = viewModel::setShowIconsOnHome)
                },
            )
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Show labels on Home",
                trailingContent = {
                    AetherSwitch(checked = prefs.homeShowLabels, onCheckedChange = viewModel::setHomeShowLabels)
                },
            )
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Show labels in App Drawer",
                trailingContent = {
                    AetherSwitch(checked = prefs.drawerShowLabels, onCheckedChange = viewModel::setDrawerShowLabels)
                },
            )
            DraftAppearanceSlider(
                label = "Label size",
                value = prefs.iconLabelScale,
                range = 0.85f..1.25f,
                format = { "${(it * 100).roundToInt()}%" },
                onCommit = viewModel::setIconLabelScale,
            )

            Spacer(modifier = Modifier.height(24.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .border(1.dp, AetherThemeTokens.colors.divider, CircleShape)
                    .clickable(role = Role.Button) { confirmReset = true },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Reset Appearance to Default",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (confirmReset) {
        app.aether.core.designsystem.component.AetherDialog(
            title = "Reset Appearance?",
            body = "Restores Monochrome icons, Squircle shape, Plus Jakarta Sans font, and default icon/label sizes. Your Home apps and wallpapers will be kept.",
            confirmText = "Reset",
            dismissText = "Cancel",
            onConfirm = {
                confirmReset = false
                viewModel.resetAppearanceToDefaults()
            },
            onDismiss = { confirmReset = false },
        )
    }
}

@Composable
internal fun StyleBadgePreviewGlyph(
    mode: IconPackMode,
    shape: Shape,
    letter: String,
    sizeDp: Int = 36,
) {
    val size = sizeDp.dp
    when (mode) {
        IconPackMode.ANDROID_DEFAULT -> Box(
            modifier = Modifier
                .size(size)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF3F3F46)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(DsR.drawable.ic_aether_apps),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.55f),
            )
        }
        IconPackMode.AETHER_MONOCHROME -> Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Color(0xFF141414)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(DsR.drawable.ic_aether_apps),
                contentDescription = null,
                tint = Color(0xFFF5F5F5),
                modifier = Modifier.size(size * 0.52f),
            )
        }
        IconPackMode.OUTLINE -> Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Color(0xFF080808))
                .border(1.5.dp, Color(0xFFE5E5E5), shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(DsR.drawable.ic_aether_apps),
                contentDescription = null,
                tint = Color(0xFFE5E5E5),
                modifier = Modifier.size(size * 0.48f),
            )
        }
        IconPackMode.FILLED -> Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Color(0xFFF5F5F5)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(DsR.drawable.ic_aether_apps),
                contentDescription = null,
                tint = Color(0xFF0A0A0A),
                modifier = Modifier.size(size * 0.52f),
            )
        }
        IconPackMode.MINIMAL_GEOMETRIC -> Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Color(0xFF101010))
                .border(1.dp, Color(0xFF737373), shape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = letter,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = (sizeDp * 0.42f).sp,
                ),
                color = Color(0xFFF5F5F5),
            )
        }
        IconPackMode.LINE_ART -> Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Color(0xFF0A0A0A))
                .border(1.dp, Color(0xFF525252), shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(DsR.drawable.ic_aether_compass),
                contentDescription = null,
                tint = Color(0xFFE5E5E5),
                modifier = Modifier.size(size * 0.56f),
            )
        }
        IconPackMode.SYSTEM_ADAPTIVE -> Box(
            modifier = Modifier
                .size(size)
                .clip(shape)
                .background(Color(0xFF262626)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(DsR.drawable.ic_aether_grid),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.54f),
            )
        }
    }
}

@Composable
private fun DraftAppearanceSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    format: (Float) -> String,
    onCommit: (Float) -> Unit,
) {
    var dragging by remember { mutableStateOf(false) }
    var draft by remember(value) { mutableStateOf(value) }
    val shown = if (dragging) draft else value

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = format(shown),
                style = AetherThemeTokens.extraTypography.monoSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = shown,
            onValueChange = {
                dragging = true
                draft = it
            },
            onValueChangeFinished = {
                dragging = false
                onCommit(draft)
            },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.onBackground,
                activeTrackColor = MaterialTheme.colorScheme.onBackground,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
        )
    }
}
