package app.aether.feature.search

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherEmptyState
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherIconTile
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry
import kotlinx.coroutines.delay

/**
 * Redesigned Aether Aurora Search & Quick Calc screen.
 * Open, borderless, ambient indigo/navy wash, instant fuzzy matches,
 * luminous Quick Calc result strip, and contentType-optimized LazyColumn.
 */
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWidgets: () -> Unit = onOpenSettings,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }
    val isDarkBg = MaterialTheme.colorScheme.background == AetherColors.DarkBackground
    var copiedFlash by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }
    LaunchedEffect(copiedFlash) {
        if (copiedFlash) {
            delay(1400)
            copiedFlash = false
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding(),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            ) {
                if (state.calcResult != null) {
                    val calc = state.calcResult!!
                    item(key = "header_calc", contentType = "header") {
                        AetherSectionHeader(
                            title = "Quick Calc",
                            trailingMono = if (copiedFlash) "Copied" else "Tap to copy",
                        )
                    }
                    item(key = "card_calc", contentType = "calc") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 18.dp)
                                .clickable {
                                    if (state.hapticGesturesEnabled) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                    cm?.setPrimaryClip(ClipData.newPlainText("Aether Calc", calc.formattedResult))
                                    copiedFlash = true
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(34.dp)
                                    .background(AetherThemeTokens.colors.accent),
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = calc.expression,
                                style = AetherThemeTokens.extraTypography.monoMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = calc.formattedResult,
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 30.sp,
                                    fontFeatureSettings = "tnum",
                                ),
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        AetherHairlineDivider()
                    }
                }

                if (state.query.isBlank()) {
                    if (state.recentQueries.isNotEmpty()) {
                        item(key = "header_recent_q", contentType = "header") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                AetherSectionHeader(
                                    title = "Recent Searches",
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = "Clear",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AetherThemeTokens.colors.accent,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable(role = Role.Button, onClick = viewModel::clearSearchHistory)
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                        item(key = "row_recent_q", contentType = "recent_queries") {
                            androidx.compose.foundation.lazy.LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 14.dp),
                            ) {
                                items(
                                    count = state.recentQueries.size,
                                    key = { idx -> "rq:${state.recentQueries[idx]}" },
                                ) { idx ->
                                    val q = state.recentQueries[idx]
                                    app.aether.core.designsystem.component.AetherChip(
                                        label = q,
                                        onClick = { viewModel.onQueryChange(q) },
                                    )
                                }
                            }
                        }
                    }
                    if (state.recentApps.isNotEmpty()) {
                        item(key = "header_recent", contentType = "header") {
                            AetherSectionHeader(title = "Recent")
                        }
                        itemsIndexed(
                            items = state.recentApps,
                            key = { _, app -> "recent:${app.key}" },
                            contentType = { _, _ -> "app_row" },
                        ) { _, app ->
                            SearchAppRow(
                                app = app,
                                isTopMatch = false,
                                onClick = {
                                    viewModel.launchApp(app)
                                    onBack()
                                },
                            )
                        }
                    } else if (state.recentQueries.isEmpty()) {
                        item(key = "empty_hint", contentType = "empty") {
                            AetherEmptyState(
                                title = "Instant offline search",
                                message = "Type prefixes like \"chr\", typos like \"camra\", or math like \"250*4\".",
                            )
                        }
                    }
                } else if (state.appMatches.isEmpty() && state.settingMatches.isEmpty() && state.calcResult == null) {
                    item(key = "empty_results", contentType = "empty") {
                        AetherEmptyState(
                            title = "No results for \"${state.query}\"",
                            message = "Try a shorter prefix or check hidden apps in the drawer.",
                            actionLabel = "Clear search",
                            onAction = viewModel::clearQuery,
                        )
                    }
                } else {
                    if (state.appMatches.isNotEmpty()) {
                        item(key = "header_apps", contentType = "header") {
                            AetherSectionHeader(title = "Apps")
                        }
                        itemsIndexed(
                            items = state.appMatches,
                            key = { _, match -> match.stableKey },
                            contentType = { _, _ -> "app_row" },
                        ) { index, match ->
                            SearchAppRow(
                                app = match.app,
                                isTopMatch = index == 0,
                                onClick = {
                                    viewModel.launchApp(match.app)
                                    onBack()
                                },
                            )
                        }
                    }

                    if (state.settingMatches.isNotEmpty()) {
                        item(key = "header_actions", contentType = "header") {
                            Spacer(modifier = Modifier.height(10.dp))
                            AetherSectionHeader(title = "Actions & Settings")
                        }
                        itemsIndexed(
                            items = state.settingMatches,
                            key = { _, item -> item.stableKey },
                            contentType = { _, _ -> "setting_row" },
                        ) { _, item ->
                            AetherSettingsRow(
                                title = item.title,
                                subtitle = item.subtitle,
                                leadingIconRes = DsR.drawable.ic_aether_settings,
                                leadingTint = AetherThemeTokens.colors.lavender,
                                onClick = {
                                if (item.routeKey == "widgets") onOpenWidgets() else onOpenSettings()
                            },
                            )
                            AetherHairlineDivider()
                        }
                    }
                }
            }

            // Bottom thumb-zone glowing Aurora search pill
            AetherSearchPill(
                placeholder = "Search apps or calculate…",
                query = state.query,
                onQueryChange = viewModel::onQueryChange,
                onClear = viewModel::clearQuery,
                focused = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(
                    onGo = { if (viewModel.launchTopMatch()) onBack() },
                ),
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 16.dp)
                    .focusRequester(focusRequester),
            )
        }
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
        size = 40.dp,
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(AetherShapes.large)
            .then(
                if (isTopMatch) Modifier.background(AetherThemeTokens.colors.accent.copy(alpha = 0.14f))
                else Modifier,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = if (isTopMatch) 12.dp else 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AetherIconTile(
            size = 40.dp,
            shape = AetherShapes.medium,
            bitmap = icon,
            iconRes = if (icon == null) DsR.drawable.ic_aether_apps else null,
        )
        Spacer(modifier = Modifier.width(14.dp))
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
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AetherThemeTokens.colors.accentBrush)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
            ) {
                Text(
                    text = "Launch",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}
