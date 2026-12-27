package app.aether.feature.settings

import android.graphics.Typeface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherChip
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherPrimaryButton
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSegmentedControl
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.theme.AetherFontOption
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.designsystem.theme.LocalCustomFontFamily
import app.aether.core.designsystem.theme.toDisplayFontFamily
import app.aether.core.model.AppFontFamily
import app.aether.core.model.AppFontWeight
import app.aether.core.model.FontApplyScope
import app.aether.core.model.FontCatalog
import app.aether.core.model.FontCategory
import app.aether.core.model.ManagedFontRecord
import app.aether.core.model.ManagedFontSource
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList

private enum class FontStudioTab(val label: String) {
    BROWSE("Browse"),
    INSTALLED("Installed"),
    CUSTOM("Custom"),
}

private sealed class FontPreviewTarget {
    abstract val title: String
    abstract val subtitle: String
    abstract val licenseLabel: String

    data class BuiltIn(val family: AppFontFamily) : FontPreviewTarget() {
        override val title: String = family.displayName
        override val subtitle: String = "${family.source} · ${family.category.label}"
        override val licenseLabel: String = family.license
    }

    data class Managed(val record: ManagedFontRecord) : FontPreviewTarget() {
        override val title: String = record.displayName
        override val subtitle: String = "${record.sourceLabel} · ${record.category}"
        override val licenseLabel: String = if (record.isVariable) "Variable font" else "Static font"
    }
}

private fun AppFontFamily.toFontOption(): AetherFontOption = when (this) {
    AppFontFamily.AETHER_DEFAULT -> AetherFontOption.AETHER_DEFAULT
    AppFontFamily.PLUS_JAKARTA_SANS -> AetherFontOption.PLUS_JAKARTA_SANS
    AppFontFamily.SATOSHI -> AetherFontOption.SATOSHI
    AppFontFamily.SYSTEM -> AetherFontOption.SYSTEM
    AppFontFamily.ROBOTO -> AetherFontOption.ROBOTO
    AppFontFamily.SPACE_GROTESK -> AetherFontOption.SPACE_GROTESK
    AppFontFamily.OUTFIT -> AetherFontOption.OUTFIT
    AppFontFamily.SORA -> AetherFontOption.SORA
    AppFontFamily.CLASH_DISPLAY -> AetherFontOption.CLASH_DISPLAY
    AppFontFamily.SYNE -> AetherFontOption.SYNE
    AppFontFamily.JETBRAINS_MONO -> AetherFontOption.JETBRAINS_MONO
    AppFontFamily.GRENZE_GOTISCH -> AetherFontOption.GRENZE_GOTISCH
    AppFontFamily.JERSEY_15 -> AetherFontOption.JERSEY_15
    AppFontFamily.METAL_MANIA -> AetherFontOption.METAL_MANIA
    AppFontFamily.PLAYWRITE_FR_TRAD_GUIDES -> AetherFontOption.PLAYWRITE_FR_TRAD_GUIDES
    AppFontFamily.BEBAS_NEUE -> AetherFontOption.BEBAS_NEUE
    AppFontFamily.CAVEAT -> AetherFontOption.CAVEAT
    AppFontFamily.CORINTHIA -> AetherFontOption.CORINTHIA
    AppFontFamily.EDU_VIC_WA_NT_HAND -> AetherFontOption.EDU_VIC_WA_NT_HAND
    AppFontFamily.LOBSTER_TWO -> AetherFontOption.LOBSTER_TWO
    AppFontFamily.PLAYWRITE_NZ_GUIDES -> AetherFontOption.PLAYWRITE_NZ_GUIDES
    AppFontFamily.SMOOCH_SANS -> AetherFontOption.SMOOCH_SANS
    AppFontFamily.CUSTOM -> AetherFontOption.CUSTOM
}

private fun AppFontWeight.toComposeWeight(): FontWeight = when (this) {
    AppFontWeight.REGULAR -> FontWeight.Normal
    AppFontWeight.MEDIUM -> FontWeight.Medium
    AppFontWeight.SEMIBOLD -> FontWeight.SemiBold
    AppFontWeight.BOLD -> FontWeight.Bold
}

@Composable
internal fun FontPickerPane(
    state: SettingsUiState,
    viewModel: SettingsViewModel,
    onBack: () -> Unit,
) {
    val activeFont = state.prefs.fontFamily
    val activeScope = state.prefs.fontApplyScope
    val activeWeight = state.prefs.fontWeight
    val activeManagedId = state.prefs.activeManagedFontId
    val customFontFamily = LocalCustomFontFamily.current

    var activeTab by remember { mutableStateOf(FontStudioTab.BROWSE) }
    var selectedCategory by remember { mutableStateOf(FontCategory.ALL) }
    var previewTarget by remember { mutableStateOf<FontPreviewTarget?>(null) }
    var renameTarget by remember { mutableStateOf<ManagedFontRecord?>(null) }
    var renameDraft by remember { mutableStateOf("") }

    val fontImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            viewModel.importCustomFontFromUri(uri)
        }
    }

    val builtInFonts = remember(selectedCategory) {
        AppFontFamily.entries.filter { font ->
            font != AppFontFamily.CUSTOM && (selectedCategory == FontCategory.ALL || font.category == selectedCategory)
        }
    }
    val downloadableFonts = remember(selectedCategory) {
        FontCatalog.downloadableFonts.filter { spec ->
            selectedCategory == FontCategory.ALL || spec.category == selectedCategory
        }
    }
    val downloadedRecordsById = remember(state.managedFonts) {
        state.managedFonts.filter { it.source == ManagedFontSource.DOWNLOADED }.associateBy { it.id }
    }
    val importedFonts = remember(state.managedFonts) {
        state.managedFonts.filter { it.source == ManagedFontSource.IMPORTED }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        AetherTopBar(
            title = "Fonts & Typography",
            onBack = onBack,
            trailingAction = {
                Text(
                    text = "Reset",
                    style = MaterialTheme.typography.labelLarge,
                    color = AetherThemeTokens.colors.accent,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = viewModel::resetFontToDefault)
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
            // Clean Swiss live preview header
            AnimatedContent(
                targetState = Triple(activeFont, activeWeight, state.prefs.customFontVersion),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "font_header_preview",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 18.dp),
            ) { (font, weight, _) ->
                val activeLabel = if (font == AppFontFamily.CUSTOM) {
                    state.prefs.customFontName ?: "Custom Font"
                } else font.displayName
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "09:41",
                        style = AetherThemeTokens.extraTypography.clockDisplayHero,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "$activeLabel · ${weight.label} · ${if (activeScope == FontApplyScope.CLOCK_ONLY) "Clock only" else "Global"}",
                        style = MaterialTheme.typography.labelLarge,
                        color = AetherThemeTokens.colors.accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "AaBbCcDdEeFf · Messages · Camera · 0123456789",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            state.fontMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherThemeTokens.colors.cyan,
                    modifier = Modifier.padding(bottom = 10.dp, start = 2.dp),
                )
            }

            // Clean underline tabs: Browse / Installed / Custom
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                FontStudioTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Column(
                        modifier = Modifier
                            .clickable(role = Role.Tab) { activeTab = tab }
                            .padding(vertical = 4.dp),
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 15.sp,
                            ),
                            color = if (selected) MaterialTheme.colorScheme.onBackground
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .height(2.5.dp)
                                .width(if (selected) 36.dp else 0.dp)
                                .clip(CircleShape)
                                .background(AetherThemeTokens.colors.accentBrush),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Global weight selector + scope toggle
            AetherSegmentedControl(
                options = AppFontWeight.entries.map { it.label }.toImmutableList(),
                selectedIndex = AppFontWeight.entries.indexOf(activeWeight).coerceAtLeast(0),
                onSelect = { idx -> viewModel.setFontWeight(AppFontWeight.entries[idx]) },
            )
            Spacer(modifier = Modifier.height(10.dp))
            AetherSegmentedControl(
                options = persistentListOf("Whole launcher", "Clock only"),
                selectedIndex = if (activeScope == FontApplyScope.ALL) 0 else 1,
                onSelect = { idx ->
                    viewModel.setFontApplyScope(if (idx == 0) FontApplyScope.ALL else FontApplyScope.CLOCK_ONLY)
                },
            )
            Spacer(modifier = Modifier.height(14.dp))

            when (activeTab) {
                FontStudioTab.BROWSE -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FontCategory.entries.filter { it != FontCategory.CUSTOM }.forEach { category ->
                            AetherChip(
                                label = category.label,
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    if (builtInFonts.isNotEmpty()) {
                        AetherSectionHeader(title = "Built-in · Offline Ready")
                        AetherHairlineDivider()
                        builtInFonts.forEachIndexed { idx, font ->
                            val selected = activeFont == font
                            val previewFamily = font.toFontOption().toDisplayFontFamily(customFontFamily)
                            val specimenSize = when (font) {
                                AppFontFamily.JERSEY_15 -> 24.sp
                                AppFontFamily.PLAYWRITE_FR_TRAD_GUIDES -> 17.sp
                                else -> 19.sp
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(role = Role.Button) {
                                        previewTarget = FontPreviewTarget.BuiltIn(font)
                                    }
                                    .padding(vertical = 14.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = font.displayName,
                                        fontFamily = previewFamily,
                                        fontSize = specimenSize,
                                        lineHeight = (specimenSize.value + 8f).sp,
                                        fontWeight = activeWeight.toComposeWeight(),
                                        color = if (selected) AetherThemeTokens.colors.accent
                                        else MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "${font.category.label} · ${font.source} · ${if (font.isVariable) "Variable" else font.license}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                if (selected) {
                                    ActiveBadge()
                                } else {
                                    Text(
                                        text = "Preview",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AetherThemeTokens.colors.cyan,
                                    )
                                }
                            }
                            if (idx < builtInFonts.lastIndex) AetherHairlineDivider()
                        }
                    }

                    if (downloadableFonts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(18.dp))
                        AetherSectionHeader(title = "Google Fonts · On-Demand Download")
                        AetherHairlineDivider()
                        downloadableFonts.forEachIndexed { idx, spec ->
                            val downloaded = downloadedRecordsById[spec.id]
                            val progress = state.downloadingFontIds[spec.id]
                            val error = state.downloadErrors[spec.id]
                            val isActive = downloaded != null && activeManagedId == downloaded.id

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = progress == null) {
                                        if (downloaded != null) {
                                            previewTarget = FontPreviewTarget.Managed(downloaded)
                                        } else {
                                            viewModel.downloadFont(spec)
                                        }
                                    }
                                    .padding(vertical = 14.dp, horizontal = 4.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = spec.displayName,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                                            color = if (isActive) AetherThemeTokens.colors.accent
                                            else MaterialTheme.colorScheme.onBackground,
                                        )
                                        Text(
                                            text = "${spec.category.label} · ${spec.styleHint} · ~${spec.approxSizeKb} KB",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    when {
                                        isActive -> ActiveBadge()
                                        progress != null -> Text(
                                            text = "${(progress * 100).toInt()}%",
                                            style = AetherThemeTokens.extraTypography.monoSmall,
                                            color = AetherThemeTokens.colors.cyan,
                                        )
                                        downloaded != null -> Text(
                                            text = "Preview",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = AetherThemeTokens.colors.success,
                                        )
                                        error != null -> Text(
                                            text = "Retry",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.error,
                                        )
                                        else -> Text(
                                            text = "Download",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = AetherThemeTokens.colors.accent,
                                        )
                                    }
                                }
                                if (progress != null) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape),
                                        color = AetherThemeTokens.colors.accent,
                                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    )
                                }
                                if (error != null && progress == null) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = error,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.error,
                                    )
                                }
                            }
                            if (idx < downloadableFonts.lastIndex) AetherHairlineDivider()
                        }
                    }
                }

                FontStudioTab.INSTALLED -> {
                    AetherSectionHeader(title = "Currently Applied")
                    val appliedLabel = if (activeFont == AppFontFamily.CUSTOM) {
                        state.prefs.customFontName ?: "Custom Font"
                    } else activeFont.displayName
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = appliedLabel,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                            Text(
                                text = "${activeWeight.label} · ${if (activeScope == FontApplyScope.CLOCK_ONLY) "Clock only" else "Global"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        ActiveBadge()
                    }
                    AetherHairlineDivider()

                    Spacer(modifier = Modifier.height(14.dp))
                    AetherSectionHeader(title = "Downloaded & Imported (${state.managedFonts.size})")
                    if (state.managedFonts.isEmpty()) {
                        Text(
                            text = "No downloaded or imported fonts yet. Visit Browse to download OFL fonts or Custom to import a .TTF / .OTF file.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp),
                        )
                    } else {
                        state.managedFonts.forEachIndexed { idx, record ->
                            val isActive = activeManagedId == record.id
                            ManagedFontRow(
                                record = record,
                                isActive = isActive,
                                onPreview = { previewTarget = FontPreviewTarget.Managed(record) },
                                onApply = { viewModel.applyManagedFont(record) },
                                onRename = {
                                    renameTarget = record
                                    renameDraft = record.displayName
                                },
                                onDelete = { viewModel.deleteManagedFont(record.id) },
                            )
                            if (idx < state.managedFonts.lastIndex) AetherHairlineDivider()
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    AetherPrimaryButton(
                        text = "Restore Default Font",
                        onClick = viewModel::resetFontToDefault,
                    )
                }

                FontStudioTab.CUSTOM -> {
                    AetherPrimaryButton(
                        text = "Import Custom Font (.TTF / .OTF)",
                        onClick = {
                            fontImportLauncher.launch(
                                arrayOf(
                                    "font/ttf",
                                    "font/otf",
                                    "application/x-font-ttf",
                                    "application/x-font-opentype",
                                    "application/octet-stream",
                                    "*/*",
                                ),
                            )
                        },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Files are validated locally before loading and stored privately inside Aether. Corrupted or unsupported files are safely rejected.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 4.dp),
                    )

                    Spacer(modifier = Modifier.height(18.dp))
                    AetherSectionHeader(title = "Imported Fonts (${importedFonts.size})")
                    if (importedFonts.isEmpty()) {
                        Text(
                            text = "Your imported .TTF and .OTF fonts will appear here for previewing, renaming, and applying.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp),
                        )
                    } else {
                        importedFonts.forEachIndexed { idx, record ->
                            ManagedFontRow(
                                record = record,
                                isActive = activeManagedId == record.id,
                                onPreview = { previewTarget = FontPreviewTarget.Managed(record) },
                                onApply = { viewModel.applyManagedFont(record) },
                                onRename = {
                                    renameTarget = record
                                    renameDraft = record.displayName
                                },
                                onDelete = { viewModel.deleteManagedFont(record.id) },
                            )
                            if (idx < importedFonts.lastIndex) AetherHairlineDivider()
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(AetherSpacing.Xl))
        }
    }

    // Rename dialog for downloaded/imported fonts
    renameTarget?.let { target ->
        Dialog(onDismissRequest = { renameTarget = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = "Rename Font",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it.take(40) },
                    singleLine = true,
                    label = { Text("Display name") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { renameTarget = null }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Save",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = AetherThemeTokens.colors.accent,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                viewModel.renameManagedFont(target.id, renameDraft)
                                renameTarget = null
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }

    // Full-screen Font Preview modal (all 6 required preview elements + Apply / Cancel)
    previewTarget?.let { target ->
        FontPreviewModal(
            target = target,
            initialWeight = activeWeight,
            viewModel = viewModel,
            onApply = { weight ->
                viewModel.setFontWeight(weight)
                when (target) {
                    is FontPreviewTarget.BuiltIn -> viewModel.setFontFamily(target.family)
                    is FontPreviewTarget.Managed -> viewModel.applyManagedFont(target.record)
                }
                previewTarget = null
            },
            onCancel = { previewTarget = null },
        )
    }
}

@Composable
private fun ActiveBadge() {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(AetherThemeTokens.colors.accentBrush),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(DsR.drawable.ic_aether_check),
            contentDescription = "Active",
            tint = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun ManagedFontRow(
    record: ManagedFontRecord,
    isActive: Boolean,
    onPreview: () -> Unit,
    onApply: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPreview)
            .padding(vertical = 13.dp, horizontal = 4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.displayName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (isActive) AetherThemeTokens.colors.accent else MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${record.sourceLabel} · ${(record.sizeBytes / 1024).coerceAtLeast(1)} KB${if (record.isVariable) " · Variable" else ""}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isActive) ActiveBadge()
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(
                text = "Preview",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = AetherThemeTokens.colors.cyan,
                modifier = Modifier.clickable(onClick = onPreview),
            )
            if (!isActive) {
                Text(
                    text = "Apply",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = AetherThemeTokens.colors.accent,
                    modifier = Modifier.clickable(onClick = onApply),
                )
            }
            Text(
                text = "Rename",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.clickable(onClick = onRename),
            )
            Text(
                text = if (isActive) "Active (can't delete)" else "Delete",
                style = MaterialTheme.typography.labelSmall,
                color = if (isActive) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                else MaterialTheme.colorScheme.error,
                modifier = Modifier.clickable(enabled = !isActive, onClick = onDelete),
            )
        }
    }
}

@Composable
private fun FontPreviewModal(
    target: FontPreviewTarget,
    initialWeight: AppFontWeight,
    viewModel: SettingsViewModel,
    onApply: (AppFontWeight) -> Unit,
    onCancel: () -> Unit,
) {
    var selectedWeight by remember { mutableStateOf(initialWeight) }
    var loadedTypeface by remember(target) { mutableStateOf<Typeface?>(null) }

    LaunchedEffect(target) {
        loadedTypeface = when (target) {
            is FontPreviewTarget.Managed -> viewModel.loadPreviewTypeface(target.record.filePath)
            is FontPreviewTarget.BuiltIn -> null
        }
    }

    val previewFamily = remember(target, loadedTypeface) {
        when (target) {
            is FontPreviewTarget.BuiltIn -> target.family.toFontOption().toDisplayFontFamily()
            is FontPreviewTarget.Managed -> loadedTypeface?.let { FontFamily(it) } ?: FontFamily.SansSerif
        }
    }
    val w = selectedWeight.toComposeWeight()

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = AetherSpacing.PageMargin, vertical = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = target.title,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${target.subtitle} · ${target.licenseLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // 1. Clock & numbers
                Column {
                    Text("CLOCK & NUMBERS", style = AetherThemeTokens.extraTypography.monoSmall, color = AetherThemeTokens.colors.cyan)
                    Text(
                        text = "09:41",
                        fontFamily = previewFamily,
                        fontWeight = w,
                        fontSize = 58.sp,
                        lineHeight = 64.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "SAT · DEC 26  ·  0123456789",
                        fontFamily = previewFamily,
                        fontWeight = w,
                        fontSize = 13.sp,
                        letterSpacing = 1.4.sp,
                        color = AetherThemeTokens.colors.lavender,
                    )
                }
                AetherHairlineDivider()

                // 2. Large heading + 3. Small subtitle
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("HEADING & SUBTITLE", style = AetherThemeTokens.extraTypography.monoSmall, color = AetherThemeTokens.colors.cyan)
                    Text(
                        text = "Personalize Aether",
                        fontFamily = previewFamily,
                        fontWeight = w,
                        fontSize = 28.sp,
                        lineHeight = 34.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "Calm, luminous typography crafted for daily focus.",
                        fontFamily = previewFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AetherHairlineDivider()

                // 4. Application names
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("APP NAMES", style = AetherThemeTokens.extraTypography.monoSmall, color = AetherThemeTokens.colors.cyan)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        listOf("Messages", "Camera", "Music", "Files").forEach { name ->
                            Text(
                                text = name,
                                fontFamily = previewFamily,
                                fontWeight = w,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    }
                }
                AetherHairlineDivider()

                // 5. Settings labels
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("SETTINGS LABELS", style = AetherThemeTokens.extraTypography.monoSmall, color = AetherThemeTokens.colors.cyan)
                    listOf("Wallpapers & Appearance", "Gestures & Shortcuts", "Notification Dots").forEach { lbl ->
                        Text(
                            text = lbl,
                            fontFamily = previewFamily,
                            fontWeight = w,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                }
                AetherHairlineDivider()

                // 6. Sample paragraph
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("SAMPLE PARAGRAPH", style = AetherThemeTokens.extraTypography.monoSmall, color = AetherThemeTokens.colors.cyan)
                    Text(
                        text = "The quick brown fox jumps over the lazy dog. Smooth gradients, crisp spacing, and responsive motion keep every glance effortless across both dark and light themes.",
                        fontFamily = previewFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.88f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            AetherSegmentedControl(
                options = AppFontWeight.entries.map { it.label }.toImmutableList(),
                selectedIndex = AppFontWeight.entries.indexOf(selectedWeight).coerceAtLeast(0),
                onSelect = { idx -> selectedWeight = AppFontWeight.entries[idx] },
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Cancel",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onCancel)
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(AetherThemeTokens.colors.accentBrush)
                        .clickable(role = Role.Button) { onApply(selectedWeight) }
                        .padding(horizontal = 28.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "Apply Font",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }
}
