package app.aether.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import app.aether.core.designsystem.theme.AetherSpacing

/**
 * Minimal Phase 0 home shell using Stitch Obsidian Neutral tokens.
 * Full home screen, clock, glance strip, favorites, and folder sheet land in Phase 3.
 */
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = AetherSpacing.PageMargin, vertical = AetherSpacing.Lg),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Aether",
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(modifier = Modifier.height(AetherSpacing.Sm))
        Text(
            text = "Calm, one-handed Android launcher · Scaffold v0.1.0",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
