package app.aether.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Surface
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
 * Rounded squircle/circle/sharp icon container matching Stitch's 44dp icon tiles.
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
    borderColor: Color? = AetherThemeTokens.colors.divider,
) {
    val border = borderColor?.let { BorderStroke(AetherSize.Hairline, it) }
    Surface(
        modifier = modifier.size(size),
        shape = shape,
        color = containerColor,
        border = border,
    ) {
        Box(contentAlignment = Alignment.Center) {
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
}

/**
 * Minimal mineral-slate unread indicator dot used on Home & Drawer rows.
 */
@Composable
fun AetherNotificationDot(
    modifier: Modifier = Modifier,
    color: Color = AetherThemeTokens.colors.notificationDot,
    size: Dp = AetherSize.NotificationDot,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color),
    )
}

/**
 * One-handed Home Screen favorite app or folder row matching Stitch `home_screen`.
 * Minimum 48dp touch height, crisp single-line ellipsis for long app labels,
 * wallpaper-independent foreground colors, and optional text legibility shadow.
 */
@Composable
fun AetherFavoriteAppRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    iconBitmap: ImageBitmap? = null,
    @DrawableRes fallbackIconRes: Int? = null,
    iconTint: Color = MaterialTheme.colorScheme.onSurface,
    iconContainerColor: Color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.85f),
    iconBorderColor: Color = AetherThemeTokens.colors.divider.copy(alpha = 0.85f),
    labelColor: Color = MaterialTheme.colorScheme.onBackground,
    secondaryColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    textShadow: Shadow? = null,
    iconShape: Shape = CircleShape,
    hasNotification: Boolean = false,
    trailingCount: Int? = null,
    trailingHint: String? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = AetherSize.TouchTargetMin)
            .clip(AetherShapes.medium)
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = AetherSpacing.Sm, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AetherIconTile(
            size = AetherSize.HomeIcon,
            shape = iconShape,
            bitmap = iconBitmap,
            iconRes = fallbackIconRes,
            iconTint = iconTint,
            containerColor = iconContainerColor,
            borderColor = iconBorderColor,
        )
        Spacer(modifier = Modifier.width(18.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 17.sp,
                letterSpacing = (-0.15).sp,
                shadow = textShadow,
            ),
            color = labelColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        when {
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
                    style = MaterialTheme.typography.labelSmall.copy(shadow = textShadow),
                    color = secondaryColor,
                )
            }
        }
    }
}

/**
 * Compact square icon + single-line label tile used in Drawer Recent row & Folder grid.
 */
@Composable
fun AetherAppTile(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    iconBitmap: ImageBitmap? = null,
    @DrawableRes fallbackIconRes: Int? = null,
    iconShape: Shape = AetherShapes.medium,
) {
    Column(
        modifier = modifier
            .clip(AetherShapes.medium)
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(vertical = AetherSpacing.Sm, horizontal = AetherSpacing.Xs),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        AetherIconTile(
            size = AetherSize.IconTile,
            shape = iconShape,
            bitmap = iconBitmap,
            iconRes = fallbackIconRes,
        )
        Spacer(modifier = Modifier.padding(top = 6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}
