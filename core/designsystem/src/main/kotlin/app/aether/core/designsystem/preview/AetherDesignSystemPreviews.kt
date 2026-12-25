package app.aether.core.designsystem.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.aether.core.designsystem.R
import app.aether.core.designsystem.component.AetherAppTile
import app.aether.core.designsystem.component.AetherBottomSheetCard
import app.aether.core.designsystem.component.AetherCard
import app.aether.core.designsystem.component.AetherChip
import app.aether.core.designsystem.component.AetherEmptyState
import app.aether.core.designsystem.component.AetherFavoriteAppRow
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherPrimaryButton
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSegmentedControl
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.AetherSwitch
import app.aether.core.designsystem.component.AetherTopBar
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherTheme
import kotlinx.collections.immutable.persistentListOf

@Composable
private fun ShowcaseContent() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(AetherSpacing.PageMargin),
        verticalArrangement = Arrangement.spacedBy(AetherSpacing.SmMd),
    ) {
        AetherTopBar(title = "Settings", onBack = {}, trailingMono = "v0.1.0")
        AetherSearchPill(placeholder = "Search apps or swipe up", onClick = {})
        Row(horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm)) {
            AetherChip(label = "84%", mono = true, selected = true)
            AetherChip(label = "120Hz", mono = true)
            AetherChip(label = "Offline", leadingIconRes = R.drawable.ic_aether_lock)
        }
        AetherSegmentedControl(
            options = persistentListOf("Dark", "Light", "System"),
            selectedIndex = 0,
            onSelect = {},
        )
        AetherSectionHeader(title = "Appearance", trailingMono = "3")
        AetherCard {
            AetherSettingsRow(
                title = "Theme & Polarity",
                subtitle = "Obsidian Neutral · Dark",
                leadingIconRes = R.drawable.ic_aether_settings,
                onClick = {},
            )
            AetherHairlineDivider()
            AetherSettingsRow(
                title = "Haptic feedback on gesture",
                leadingIconRes = R.drawable.ic_aether_check,
                trailingContent = { AetherSwitch(checked = true, onCheckedChange = {}) },
            )
        }
        AetherSectionHeader(title = "Favorites")
        AetherFavoriteAppRow(
            label = "Signal",
            onClick = {},
            fallbackIconRes = R.drawable.ic_aether_search,
            hasNotification = true,
        )
        AetherFavoriteAppRow(
            label = "Dev Tools",
            onClick = {},
            fallbackIconRes = R.drawable.ic_aether_folder,
            trailingCount = 6,
        )
        AetherPrimaryButton(text = "Set as default launcher", onClick = {})
    }
}

@Preview(name = "DesignSystem — Dark Normal", showBackground = true, widthDp = 390, heightDp = 820)
@Composable
private fun DesignSystemDarkPreview() {
    AetherTheme(darkTheme = true) { ShowcaseContent() }
}

@Preview(name = "DesignSystem — Light Swiss Paper", showBackground = true, widthDp = 390, heightDp = 820)
@Composable
private fun DesignSystemLightPreview() {
    AetherTheme(darkTheme = false) { ShowcaseContent() }
}

@Preview(name = "States — Long App Names & Large Font", showBackground = true, widthDp = 360, fontScale = 1.6f)
@Composable
private fun LongNamesLargeFontPreview() {
    AetherTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(AetherSpacing.Md),
            verticalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
        ) {
            AetherFavoriteAppRow(
                label = "Very Long Enterprise Productivity Application Name",
                onClick = {},
                fallbackIconRes = R.drawable.ic_aether_apps,
                hasNotification = true,
            )
            AetherFavoriteAppRow(
                label = "Extremely Long Folder Label Example",
                onClick = {},
                fallbackIconRes = R.drawable.ic_aether_folder,
                trailingCount = 14,
            )
            AetherSearchPill(placeholder = "Filter 128 installed apps…", onClick = {})
        }
    }
}

@Preview(name = "States — Empty & Folder Sheet", showBackground = true, widthDp = 412)
@Composable
private fun EmptyAndFolderPreview() {
    AetherTheme(darkTheme = true) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .padding(AetherSpacing.PageMargin),
        ) {
            AetherEmptyState(
                title = "No matching apps",
                message = "Try a shorter prefix or clear your filter.",
                actionLabel = "Clear filter",
                onAction = {},
            )
            Spacer(modifier = Modifier.height(AetherSpacing.Md))
            AetherBottomSheetCard(
                title = "Dev Tools",
                subtitleMono = "6 apps",
                onClose = {},
                footerHint = "Swipe down to close",
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    AetherAppTile(label = "Termux", onClick = {}, fallbackIconRes = R.drawable.ic_aether_apps, modifier = Modifier.weight(1f))
                    AetherAppTile(label = "GitHub", onClick = {}, fallbackIconRes = R.drawable.ic_aether_folder, modifier = Modifier.weight(1f))
                    AetherAppTile(label = "Logcat", onClick = {}, fallbackIconRes = R.drawable.ic_aether_settings, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
