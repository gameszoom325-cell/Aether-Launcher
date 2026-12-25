package app.aether.feature.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Placeholder entry for the Widgets stack screen.
 * Weather stays disabled/offline in MVP; RAM, Focus Timer, Calendar, and AppWidgetHost land in v1.x.
 */
@Composable
fun WidgetsScreen(
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = "Widgets")
    }
}
