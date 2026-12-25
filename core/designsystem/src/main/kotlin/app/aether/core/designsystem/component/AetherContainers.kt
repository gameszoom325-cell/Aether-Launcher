package app.aether.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.aether.core.designsystem.R
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens

@Composable
fun AetherHairlineDivider(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(AetherSize.Hairline)
            .background(AetherThemeTokens.colors.divider),
    )
}

/**
 * Flat tonal card matching Stitch (zero blur, zero glass, crisp 1dp border).
 */
@Composable
fun AetherCard(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val borderColor = if (selected) AetherThemeTokens.colors.accent else AetherThemeTokens.colors.divider
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(AetherShapes.medium)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
        shape = AetherShapes.medium,
        color = containerColor,
        border = BorderStroke(AetherSize.Hairline, borderColor),
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

/**
 * Uppercase tracked section header matching Stitch (`APPEARANCE`, `INTERACTION & LAYOUT`, `RECENT`, `QUICK CALC`).
 */
@Composable
fun AetherSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailingMono: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AetherSpacing.Xs, vertical = AetherSpacing.Sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title.uppercase(),
            style = AetherThemeTokens.extraTypography.sectionLabel,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (trailingMono != null) {
            Text(
                text = trailingMono,
                style = AetherThemeTokens.extraTypography.monoSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Settings / gesture / action list row matching Stitch `settings` and `gesture_settings`.
 */
@Composable
fun AetherSettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    @DrawableRes leadingIconRes: Int? = null,
    leadingTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val titleColor = if (enabled) MaterialTheme.colorScheme.onSurface else AetherThemeTokens.colors.disabledContent
    val subtitleColor = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else AetherThemeTokens.colors.disabledContent

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .then(
                if (onClick != null) {
                    Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            )
            .padding(horizontal = AetherSpacing.Md, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIconRes != null) {
            Icon(
                painter = painterResource(leadingIconRes),
                contentDescription = null,
                tint = if (enabled) leadingTint else AetherThemeTokens.colors.disabledContent,
                modifier = Modifier.size(AetherSize.IconGlyph),
            )
            Spacer(modifier = Modifier.width(AetherSpacing.Md))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = subtitleColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(modifier = Modifier.width(AetherSpacing.Sm))
        if (trailingContent != null) {
            trailingContent()
        } else if (onClick != null) {
            Icon(
                painter = painterResource(R.drawable.ic_aether_chevron_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * Clean minimal top bar matching Stitch sub-screens (`← Settings  v2.4.0`).
 */
@Composable
fun AetherTopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailingMono: String? = null,
    trailingAction: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AetherSize.TouchTargetMin)
            .padding(horizontal = AetherSpacing.PageMargin, vertical = AetherSpacing.Sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Surface(
                modifier = Modifier
                    .size(AetherSize.TopBarButton)
                    .clip(AetherShapes.medium)
                    .clickable(role = Role.Button, onClick = onBack),
                shape = AetherShapes.medium,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(AetherSize.Hairline, AetherThemeTokens.colors.divider),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(R.drawable.ic_aether_back),
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.width(AetherSpacing.SmMd))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        when {
            trailingAction != null -> trailingAction()
            trailingMono != null -> Text(
                text = trailingMono,
                style = AetherThemeTokens.extraTypography.monoSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
