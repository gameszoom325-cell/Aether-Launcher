package app.aether.feature.drawer

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherAppTile
import app.aether.core.designsystem.component.AetherBottomSheetCard
import app.aether.core.designsystem.component.AetherCard
import app.aether.core.designsystem.component.AetherEmptyState
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherIconTile
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.effects.FloatingLetterIndicator
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Aether App Drawer matching Stitch `app_drawer`.
 * Includes Recent row, Pinned cards, alphabetical list, touch-and-drag A-Z rail with haptics,
 * Hidden Apps Vault toggle, and long-press actions.
 */
@Composable
fun AppDrawerScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DrawerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var activeRailLetter by remember { mutableStateOf<String?>(null) }
    var contextApp by remember { mutableStateOf<AppEntry?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding(),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar: Filter pill + Hidden apps vault button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AetherSpacing.PageMargin, vertical = AetherSpacing.Md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
            ) {
                AetherSearchPill(
                    placeholder = if (state.showHiddenVault) "Search hidden apps…" else "Filter ${state.totalAppCount} apps…",
                    query = state.query,
                    onQueryChange = viewModel::onQueryChange,
                    onClear = viewModel::clearQuery,
                    focused = state.query.isNotEmpty(),
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    modifier = Modifier
                        .size(AetherSize.SearchPillHeight)
                        .clip(AetherShapes.medium)
                        .clickable(role = Role.Button) { viewModel.toggleHiddenVault() },
                    shape = AetherShapes.medium,
                    color = if (state.showHiddenVault) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(
                        AetherSize.Hairline,
                        if (state.showHiddenVault) AetherThemeTokens.colors.accent
                        else AetherThemeTokens.colors.divider,
                    ),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(
                                if (state.showHiddenVault) DsR.drawable.ic_aether_lock
                                else DsR.drawable.ic_aether_eye_off,
                            ),
                            contentDescription = "Toggle hidden apps",
                            tint = if (state.showHiddenVault) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Main content area + right-edge A-Z rail
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when {
                    state.showHiddenVault -> {
                        HiddenAppsList(
                            apps = if (state.query.isBlank()) state.hiddenApps else state.filteredApps,
                            onLaunch = {
                                viewModel.launchApp(it)
                                onBack()
                            },
                            onLongClick = { contextApp = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    state.query.isNotBlank() -> {
                        FilteredDrawerList(
                            apps = state.filteredApps,
                            onLaunch = {
                                viewModel.launchApp(it)
                                onBack()
                            },
                            onLongClick = { contextApp = it },
                            onClear = viewModel::clearQuery,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    else -> {
                        AlphabeticalDrawerList(
                            state = state,
                            listState = listState,
                            onLaunch = {
                                viewModel.launchApp(it)
                                onBack()
                            },
                            onLongClick = { contextApp = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // Touch-and-drag A-Z alphabet rail
                if (!state.showHiddenVault && state.query.isBlank() && state.railLetters.isNotEmpty()) {
                    AlphabetRail(
                        letters = state.railLetters,
                        activeLetter = activeRailLetter,
                        onSelectLetter = { letter ->
                            if (letter != activeRailLetter) {
                                activeRailLetter = letter
                                if (state.hapticGesturesEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                state.sectionIndexByLetter[letter]?.let { targetIdx ->
                                    scope.launch { listState.scrollToItem(targetIdx) }
                                }
                            }
                        },
                        onRelease = { activeRailLetter = null },
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(end = 6.dp, top = AetherSpacing.Sm, bottom = AetherSpacing.Sm),
                    )
                }
            }

            // Footer matching Stitch (`4 hidden apps    64 total`)
            AetherHairlineDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button) { viewModel.toggleHiddenVault() }
                    .padding(horizontal = AetherSpacing.PageMargin, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
                ) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_lock),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = if (state.showHiddenVault) "Back to all apps"
                        else "${state.hiddenApps.size} hidden apps",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = "${state.totalAppCount} total",
                    style = AetherThemeTokens.extraTypography.monoSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Independent floating letter indicator while scrubbing the A-Z rail
        FloatingLetterIndicator(
            letter = activeRailLetter,
            glowEnabled = state.glowEffectsEnabled,
            animationsEnabled = state.listAnimationsEnabled && !state.reduceAnimations,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 52.dp),
        )

        // Long-press app actions sheet
        contextApp?.let { app ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable { contextApp = null }
                    .padding(AetherSpacing.PageMargin),
                contentAlignment = Alignment.BottomCenter,
            ) {
                AetherBottomSheetCard(
                    title = app.displayLabel,
                    subtitleMono = app.packageName,
                    onClose = { contextApp = null },
                    modifier = Modifier.clickable(enabled = false) {},
                ) {
                    AetherSettingsRow(
                        title = if (app.isPinnedHome) "Unpin from home" else "Pin to home",
                        leadingIconRes = DsR.drawable.ic_aether_pin,
                        onClick = {
                            viewModel.toggleHomePin(app)
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = if (app.isPinnedDrawer) "Unpin in drawer" else "Pin in drawer",
                        leadingIconRes = DsR.drawable.ic_aether_apps,
                        onClick = {
                            viewModel.toggleDrawerPin(app)
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = if (app.isHidden) "Unhide app" else "Hide app",
                        leadingIconRes = DsR.drawable.ic_aether_eye_off,
                        onClick = {
                            viewModel.toggleHidden(app)
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "App info",
                        onClick = {
                            viewModel.openAppInfo(app)
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = "Uninstall",
                        onClick = {
                            viewModel.requestUninstall(app)
                            contextApp = null
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun AlphabeticalDrawerList(
    state: DrawerUiState,
    listState: LazyListState,
    onLaunch: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(start = AetherSpacing.PageMargin, end = AetherSpacing.Sm, bottom = AetherSpacing.Md),
    ) {
        if (state.recentApps.isNotEmpty()) {
            item(key = "header_recent", contentType = "header") {
                AetherSectionHeader(title = "Recent")
            }
            item(key = "row_recent", contentType = "recent_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = AetherSpacing.Md),
                    horizontalArrangement = Arrangement.spacedBy(AetherSpacing.Sm),
                ) {
                    state.recentApps.forEach { app ->
                        val icon = rememberLazyAppIcon(
                            appKey = app.key,
                            packageName = app.packageName,
                            activityName = app.activityName,
                            userSerial = app.userSerial,
                            versionCode = app.lastUpdatedMs,
                        )
                        AetherAppTile(
                            label = app.displayLabel,
                            iconBitmap = icon,
                            fallbackIconRes = DsR.drawable.ic_aether_apps,
                            onClick = { onLaunch(app) },
                            onLongClick = { onLongClick(app) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        if (state.pinnedApps.isNotEmpty()) {
            item(key = "header_pinned", contentType = "header") {
                AetherSectionHeader(title = "Pinned", trailingMono = state.pinnedApps.size.toString())
            }
            items(
                items = state.pinnedApps,
                key = { "pinned:${it.key}" },
                contentType = { "pinned_card" },
            ) { app ->
                AetherCard(
                    modifier = Modifier.padding(bottom = AetherSpacing.Sm),
                    onClick = { onLaunch(app) },
                ) {
                    DrawerAppRow(
                        app = app,
                        isPinned = true,
                        onLaunch = { onLaunch(app) },
                        onLongClick = { onLongClick(app) },
                        modifier = Modifier.padding(horizontal = AetherSpacing.SmMd),
                    )
                }
            }
        }

        state.sections.forEach { section ->
            item(key = "letter:${section.letter}", contentType = "letter") {
                Text(
                    text = section.letter,
                    style = AetherThemeTokens.extraTypography.monoSmall,
                    color = AetherThemeTokens.colors.accent,
                    modifier = Modifier.padding(top = AetherSpacing.SmMd, bottom = AetherSpacing.Xs, start = AetherSpacing.Xs),
                )
            }
            items(
                items = section.apps,
                key = { it.key },
                contentType = { "app_row" },
            ) { app ->
                Column {
                    DrawerAppRow(
                        app = app,
                        isPinned = false,
                        onLaunch = { onLaunch(app) },
                        onLongClick = { onLongClick(app) },
                    )
                    AetherHairlineDivider(modifier = Modifier.padding(start = 56.dp))
                }
            }
        }
    }
}

@Composable
private fun FilteredDrawerList(
    apps: ImmutableList<AppEntry>,
    onLaunch: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (apps.isEmpty()) {
        AetherEmptyState(
            title = "No matching apps",
            message = "Try a shorter prefix or clear your filter.",
            actionLabel = "Clear filter",
            onAction = onClear,
            modifier = modifier,
        )
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = AetherSpacing.PageMargin),
        ) {
            items(items = apps, key = { it.key }) { app ->
                DrawerAppRow(
                    app = app,
                    isPinned = app.isPinnedDrawer,
                    onLaunch = { onLaunch(app) },
                    onLongClick = { onLongClick(app) },
                )
                AetherHairlineDivider(modifier = Modifier.padding(start = 56.dp))
            }
        }
    }
}

@Composable
private fun HiddenAppsList(
    apps: ImmutableList<AppEntry>,
    onLaunch: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (apps.isEmpty()) {
        AetherEmptyState(
            title = "No hidden apps",
            message = "Long-press any app to hide it from the drawer and home screen.",
            iconRes = DsR.drawable.ic_aether_lock,
            modifier = modifier,
        )
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = AetherSpacing.PageMargin),
        ) {
            item(key = "vault_hdr") {
                AetherSectionHeader(title = "Hidden Apps", trailingMono = apps.size.toString())
            }
            items(items = apps, key = { it.key }) { app ->
                DrawerAppRow(
                    app = app,
                    isPinned = false,
                    onLaunch = { onLaunch(app) },
                    onLongClick = { onLongClick(app) },
                )
                AetherHairlineDivider(modifier = Modifier.padding(start = 56.dp))
            }
        }
    }
}

@Composable
private fun DrawerAppRow(
    app: AppEntry,
    isPinned: Boolean,
    onLaunch: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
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
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Button, onClick = onLaunch)
            .pointerInput(app.key) {
                detectTapGestures(
                    onTap = { onLaunch() },
                    onLongPress = { onLongClick() },
                )
            }
            .padding(vertical = AetherSpacing.Sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AetherIconTile(
            size = 38.dp,
            shape = AetherShapes.medium,
            bitmap = icon,
            iconRes = DsR.drawable.ic_aether_apps,
        )
        Spacer(modifier = Modifier.width(AetherSpacing.Md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.displayLabel,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (app.isWorkProfile) {
                Text(
                    text = "Work",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherThemeTokens.colors.accent,
                )
            }
        }
        if (isPinned) {
            Icon(
                painter = painterResource(DsR.drawable.ic_aether_pin),
                contentDescription = "Pinned",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun AlphabetRail(
    letters: ImmutableList<String>,
    activeLetter: String?,
    onSelectLetter: (String) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var railHeightPx by remember { mutableStateOf(1f) }

    Column(
        modifier = modifier
            .width(26.dp)
            .onSizeChanged { if (it.height > 0) railHeightPx = it.height.toFloat() }
            .pointerInput(letters) {
                detectTapGestures { offset ->
                    val idx = ((offset.y / railHeightPx) * letters.size).toInt().coerceIn(0, letters.lastIndex)
                    onSelectLetter(letters[idx])
                    onRelease()
                }
            }
            .pointerInput(letters) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val idx = ((offset.y / railHeightPx) * letters.size).toInt().coerceIn(0, letters.lastIndex)
                        onSelectLetter(letters[idx])
                    },
                    onDragEnd = onRelease,
                    onDragCancel = onRelease,
                    onDrag = { change, _ ->
                        change.consume()
                        val idx = ((change.position.y / railHeightPx) * letters.size).toInt().coerceIn(0, letters.lastIndex)
                        onSelectLetter(letters[idx])
                    },
                )
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        letters.forEachIndexed { index, letter ->
            val activeIndex = activeLetter?.let { letters.indexOf(it) } ?: -1
            val distance = if (activeIndex >= 0) abs(index - activeIndex) else 99
            val selected = distance == 0
            val targetScale = when (distance) {
                0 -> 1.38f
                1 -> 1.18f
                2 -> 1.06f
                else -> 1f
            }
            val targetShiftX = when (distance) {
                0 -> -18f
                1 -> -9f
                2 -> -3f
                else -> 0f
            }
            val scale by animateFloatAsState(
                targetValue = targetScale,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "rail_scale",
            )
            val shiftX by animateFloatAsState(
                targetValue = targetShiftX,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "rail_shift",
            )
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(vertical = 1.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = shiftX
                    }
                    .clip(CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = letter,
                    style = AetherThemeTokens.extraTypography.monoSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    ),
                    color = when {
                        selected -> AetherThemeTokens.colors.accent
                        distance == 1 -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                )
            }
        }
    }
}
