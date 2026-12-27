package app.aether.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens

/**
 * Clean borderless icon tile (eliminates repetitive gray outline boxes).
 */
@Composable
fun AetherIconTile(
    modifier: Modifier = Modifier,
    size: Dp = AetherSize.IconTile,
    shape: Shape = AetherShapes.medium,
    bitmap: ImageBitmap? = null,
    @DrawableRes iconRes: Int? = null,
    contentDescription: String? = null,
    containerColor: Color = AetherThemeTokens.colors.iconChipContainer,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    @Suppress("UNUSED_PARAMETER") borderColor: Color? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        when {
            bitmap != null -> Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(size),
            )
            iconRes != null -> Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(AetherSize.IconGlyph),
            )
        }
    }
}

@Composable
fun AetherNotificationDot(
    modifier: Modifier = Modifier,
    color: Color = AetherThemeTokens.colors.notificationDot,
    size: Dp = 6.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
    )
}

@Composable
fun AetherFavoriteAppRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    iconBitmap: ImageBitmap? = null,
    @DrawableRes fallbackIconRes: Int? = null,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    iconContainerColor: Color = Color.Transparent,
    iconBorderColor: Color = Color.Transparent,
    labelColor: Color = MaterialTheme.colorScheme.onBackground,
    secondaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    textShadow: Shadow? = null,
    iconShape: Shape = AetherShapes.small,
    iconSize: Dp = 32.dp,
    showLabel: Boolean = true,
    labelScale: Float = 1.0f,
    hasNotification: Boolean = false,
    trailingCount: Int? = null,
    trailingHint: String? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = (iconSize + 24.dp).coerceAtLeast(56.dp))
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 4.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iconBitmap != null || fallbackIconRes != null) {
            AetherIconTile(
                size = iconSize,
                shape = iconShape,
                bitmap = iconBitmap,
                iconRes = fallbackIconRes,
                iconTint = iconTint,
                containerColor = iconContainerColor,
                borderColor = iconBorderColor,
            )
            if (showLabel) Spacer(modifier = Modifier.width(18.dp))
        }
        if (showLabel) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = (18.5f * labelScale).sp,
                    letterSpacing = (-0.25).sp,
                    shadow = textShadow,
                ),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
        when {
            trailingContent != null -> {
                Spacer(modifier = Modifier.width(AetherSpacing.Sm))
                trailingContent()
            }
            hasNotification -> {
                Spacer(modifier = Modifier.width(AetherSpacing.Sm))
                AetherNotificationDot()
            }
            trailingCount != null -> {
                Spacer(modifier = Modifier.width(AetherSpacing.Sm))
                Text(
                    text = trailingCount.toString(),
                    style = AetherThemeTokens.extraTypography.monoSmall.copy(shadow = textShadow),
                    color = secondaryColor,
                )
            }
            trailingHint != null -> {
                Spacer(modifier = Modifier.width(AetherSpacing.Sm))
                Text(
                    text = trailingHint,
                    style = AetherThemeTokens.extraTypography.monoSmall.copy(shadow = textShadow),
                    color = secondaryColor,
                )
            }
            else -> {
                Spacer(modifier = Modifier.width(AetherSpacing.Sm))
                Icon(
                    painter = painterResource(app.aether.core.designsystem.R.drawable.ic_aether_chevron_right),
                    contentDescription = null,
                    tint = secondaryColor.copy(alpha = 0.48f),
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun AetherAppTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    iconBitmap: ImageBitmap? = null,
    @DrawableRes fallbackIconRes: Int? = null,
    iconShape: Shape = AetherShapes.medium,
    iconSize: Dp = 48.dp,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    containerColor: Color = AetherThemeTokens.colors.iconChipContainer,
    labelColor: Color = MaterialTheme.colorScheme.onSurface,
    showLabel: Boolean = true,
    labelScale: Float = 1.0f,
    hasNotification: Boolean = false,
) {
    Column(
        modifier = modifier
            .clip(AetherShapes.large)
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            AetherIconTile(
                size = iconSize,
                shape = iconShape,
                bitmap = iconBitmap,
                iconRes = fallbackIconRes,
                iconTint = iconTint,
                containerColor = containerColor,
            )
            if (hasNotification) {
                AetherNotificationDot(size = 6.dp)
            }
        }
        if (showLabel) {
            Spacer(modifier = Modifier.padding(top = 6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = (11.5f * labelScale).sp,
                ),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}
