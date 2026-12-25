package app.aether.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.aether.core.designsystem.R
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import kotlinx.collections.immutable.ImmutableList

/**
 * Stitch search pill (52dp height, 12dp radius, 1dp outline-variant hairline).
 * Supports both passive click mode (Home screen) and editable query mode (Drawer/Search).
 */
@Composable
fun AetherSearchPill(
    placeholder: String,
    modifier: Modifier = Modifier,
    query: String = "",
    onQueryChange: ((String) -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    focused: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val borderColor = if (focused) {
        AetherThemeTokens.colors.accent
    } else {
        AetherThemeTokens.colors.divider
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AetherSize.SearchPillHeight)
            .clip(AetherShapes.medium)
            .then(
                if (onClick != null && onQueryChange == null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            ),
        shape = AetherShapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(AetherSize.Hairline, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AetherSpacing.Md, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_aether_search),
                contentDescription = null,
                tint = if (focused) AetherThemeTokens.colors.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(AetherSize.IconGlyph),
            )
            Spacer(modifier = Modifier.width(AetherSpacing.SmMd))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (onQueryChange != null) {
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(AetherThemeTokens.colors.accent),
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (query.isNotEmpty() && onClear != null) {
                Spacer(modifier = Modifier.width(AetherSpacing.Sm))
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClick = onClear),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_aether_close),
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

/**
 * Calm Stitch pill toggle switch matching `onboarding` and `gesture_settings`.
 */
@Composable
fun AetherSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val trackColor = when {
        !enabled -> AetherThemeTokens.colors.disabledContainer
        checked -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val thumbColor = when {
        !enabled -> AetherThemeTokens.colors.disabledContent
        checked -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val borderColor = if (checked && enabled) {
        AetherThemeTokens.colors.accent.copy(alpha = 0.6f)
    } else {
        AetherThemeTokens.colors.divider
    }

    Box(
        modifier = modifier
            .size(width = 48.dp, height = 28.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(AetherSize.Hairline, borderColor, CircleShape)
            .clickable(
                enabled = enabled,
                role = Role.Switch,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { onCheckedChange(!checked) },
            )
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(thumbColor),
        )
    }
}

/**
 * Segmented control matching Stitch `theme_picker` (Polarity) & `icon_pack_manager` (Adaptive Mask).
 */
@Composable
fun AetherSegmentedControl(
    options: ImmutableList<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = AetherShapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(AetherSize.Hairline, AetherThemeTokens.colors.divider),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AetherSpacing.Xs),
            horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Xs),
        ) {
            options.forEachIndexed { index, label ->
                val selected = index == selectedIndex
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .clip(AetherShapes.small)
                        .clickable(role = Role.Tab) { onSelect(index) },
                    shape = AetherShapes.small,
                    color = if (selected) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent,
                    border = if (selected) {
                        BorderStroke(AetherSize.Hairline, AetherThemeTokens.colors.accent)
                    } else {
                        null
                    },
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = AetherSpacing.Sm, vertical = AetherSpacing.Sm),
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact status/filter chip (e.g., battery pill on Home, active count, metadata chip).
 */
@Composable
fun AetherChip(
    label: String,
    modifier: Modifier = Modifier,
    @DrawableRes leadingIconRes: Int? = null,
    selected: Boolean = false,
    mono: Boolean = false,
    tint: Color = if (selected) AetherThemeTokens.colors.accent else MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: (() -> Unit)? = null,
) {
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surfaceContainer
    val border = if (selected) AetherThemeTokens.colors.accent else AetherThemeTokens.colors.divider
    Surface(
        modifier = modifier
            .clip(AetherShapes.small)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier),
        shape = AetherShapes.small,
        color = bg,
        border = BorderStroke(AetherSize.Hairline, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (leadingIconRes != null) {
                Icon(
                    painter = painterResource(leadingIconRes),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = label,
                style = if (mono) AetherThemeTokens.extraTypography.monoSmall else MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun AetherPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AetherSize.TouchTargetMin)
            .clip(AetherShapes.medium)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        shape = AetherShapes.medium,
        color = if (enabled) MaterialTheme.colorScheme.primary else AetherThemeTokens.colors.disabledContainer,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = AetherSpacing.Md)) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) MaterialTheme.colorScheme.onPrimary else AetherThemeTokens.colors.disabledContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun AetherSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AetherSize.TouchTargetMin)
            .clip(AetherShapes.medium)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        shape = AetherShapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(AetherSize.Hairline, AetherThemeTokens.colors.divider),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = AetherSpacing.Md)) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else AetherThemeTokens.colors.disabledContent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun AetherDestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AetherSize.TouchTargetMin)
            .clip(AetherShapes.medium)
            .clickable(role = Role.Button, onClick = onClick),
        shape = AetherShapes.medium,
        color = AetherThemeTokens.colors.destructiveButton,
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = AetherSpacing.Md)) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = AetherThemeTokens.colors.onDestructiveButton,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
