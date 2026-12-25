package app.aether.feature.search

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherCard
import app.aether.core.designsystem.component.AetherEmptyState
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherIconTile
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry

/**
 * Bottom-anchored, one-handed instant Search & Quick Calc screen matching Stitch `search`.
 * Connected directly to Aether's offline FuzzySearchEngine (< 1 ms average latency).
 */
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .imePadding(),
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = AetherSpacing.PageMargin, vertical = AetherSpacing.Md),
        ) {
            if (state.calcResult != null) {
                val calc = state.calcResult!!
                item(key = "header_calc") {
                    AetherSectionHeader(title = "Quick Calc")
                }
                item(key = "card_calc") {
                    AetherCard(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Aether Calc", calc.formattedResult))
                        },
                        modifier = Modifier.padding(bottom = AetherSpacing.Md),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AetherSpacing.Md, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = calc.expression,
                                style = AetherThemeTokens.extraTypography.monoMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(AetherSpacing.Md))
                            Text(
                                text = calc.formattedResult,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            if (state.query.isBlank()) {
                if (state.recentApps.isNotEmpty()) {
                    item(key = "header_recent") {
                        AetherSectionHeader(title = "Recent")
                    }
                    itemsIndexed(
                        items = state.recentApps,
                        key = { _, app -> "recent:${app.key}" },
                    ) { _, app ->
                        SearchAppRow(
                            app = app,
                            isTopMatch = false,
                            onClick = {
                                viewModel.launchApp(app)
                                onBack()
                            },
                        )
                        AetherHairlineDivider(modifier = Modifier.padding(start = 56.dp))
                    }
                } else {
                    item(key = "empty_hint") {
                        AetherEmptyState(
                            title = "Instant offline search",
                            message = "Type app prefixes like \"chr\", typos like \"camra\", or math like \"250*4\".",
                        )
                    }
                }
            } else if (state.appMatches.isEmpty() && state.settingMatches.isEmpty() && state.calcResult == null) {
                item(key = "empty_results") {
                    AetherEmptyState(
                        title = "No results for \"${state.query}\"",
                        message = "Try a shorter prefix or check hidden apps in the drawer.",
                        actionLabel = "Clear search",
                        onAction = viewModel::clearQuery,
                    )
                }
            } else {
                if (state.appMatches.isNotEmpty()) {
                    item(key = "header_apps") {
                        AetherSectionHeader(title = "Apps")
                    }
                    itemsIndexed(
                        items = state.appMatches,
                        key = { _, match -> match.stableKey },
                    ) { index, match ->
                        SearchAppRow(
                            app = match.app,
                            isTopMatch = index == 0,
                            onClick = {
                                viewModel.launchApp(match.app)
                                onBack()
                            },
                        )
                        AetherHairlineDivider(modifier = Modifier.padding(start = 56.dp))
                    }
                }

                if (state.settingMatches.isNotEmpty()) {
                    item(key = "header_actions") {
                        Spacer(modifier = Modifier.height(AetherSpacing.Sm))
                        AetherSectionHeader(title = "Actions & Settings")
                    }
                    itemsIndexed(
                        items = state.settingMatches,
                        key = { _, item -> item.stableKey },
                    ) { _, item ->
                        AetherSettingsRow(
                            title = item.title,
                            subtitle = item.subtitle,
                            leadingIconRes = DsR.drawable.ic_aether_settings,
                            onClick = onOpenSettings,
                        )
                        AetherHairlineDivider()
                    }
                }
            }
        }

        // Bottom thumb-zone search bar matching Stitch `search`
        AetherSearchPill(
            placeholder = "Search apps or calculate…",
            query = state.query,
            onQueryChange = viewModel::onQueryChange,
            onClear = viewModel::clearQuery,
            focused = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(
                onGo = {
                    if (viewModel.launchTopMatch()) onBack()
                },
            ),
            modifier = Modifier
                .padding(horizontal = AetherSpacing.PageMargin, vertical = AetherSpacing.Md)
                .focusRequester(focusRequester),
        )
    }
}

@Composable
private fun SearchAppRow(
    app: AppEntry,
    isTopMatch: Boolean,
    onClick: () -> Unit,
) {
    val icon = rememberLazyAppIcon(
        appKey = app.key,
        packageName = app.packageName,
        activityName = app.activityName,
        userSerial = app.userSerial,
        versionCode = app.lastUpdatedMs,
        size = 38.dp,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = AetherSpacing.Sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AetherIconTile(
            size = 38.dp,
            shape = AetherShapes.medium,
            bitmap = icon,
            iconRes = DsR.drawable.ic_aether_apps,
            borderColor = if (isTopMatch) AetherThemeTokens.colors.accent else AetherThemeTokens.colors.divider,
        )
        Spacer(modifier = Modifier.width(AetherSpacing.Md))
        Text(
            text = app.displayLabel,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = if (isTopMatch) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (isTopMatch) {
            Text(
                text = "Launch",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
