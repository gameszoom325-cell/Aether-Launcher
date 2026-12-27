package app.aether.feature.drawer

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import app.aether.core.designsystem.effects.LocalAetherAnimationScale
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.aether.core.designsystem.R as DsR
import app.aether.core.designsystem.component.AetherAppTile
import app.aether.core.designsystem.component.AetherBottomSheetCard
import app.aether.core.designsystem.component.AetherChip
import app.aether.core.designsystem.component.AetherEmptyState
import app.aether.core.designsystem.component.AetherHairlineDivider
import app.aether.core.designsystem.component.AetherIconTile
import app.aether.core.designsystem.component.AetherSearchPill
import app.aether.core.designsystem.component.AetherSectionHeader
import app.aether.core.designsystem.component.AetherSettingsRow
import app.aether.core.designsystem.component.rememberLazyAppIcon
import app.aether.core.designsystem.effects.FloatingLetterIndicator
import app.aether.core.designsystem.effects.LocalCustomWallpaperBitmap
import app.aether.core.designsystem.effects.LocalDrawerWallpaperBitmap
import app.aether.core.designsystem.effects.ScrimToneOption
import app.aether.core.designsystem.effects.WallpaperLayer
import app.aether.core.designsystem.effects.WallpaperLayerConfig
import app.aether.core.designsystem.effects.WallpaperScaleOption
import app.aether.core.designsystem.effects.rememberEffectiveDarkBackdrop
import app.aether.core.designsystem.theme.AetherColors
import app.aether.core.designsystem.theme.AetherShapes
import app.aether.core.designsystem.theme.AetherSize
import app.aether.core.designsystem.theme.AetherSpacing
import app.aether.core.designsystem.theme.AetherThemeTokens
import app.aether.core.model.AppEntry
import app.aether.core.model.DrawerLayoutMode
import app.aether.core.model.DrawerSortMode
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
import kotlinx.collections.immutable.ImmutableList
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Phase 3 Aether Aurora App Drawer:
 * - Independent customizable Drawer wallpaper (or shares Home seamlessly)
 * - Live List / Grid mode (adjustable 3–5 columns, icon size & label visibility)
 * - Real sorting (A–Z / Recent / Z–A) + Recent, Recently Updated & Favorites sections
 * - Inline search with IME launch, recent search chips & clear button
 * - Fast O(1) wave-scaled A-Z navigation rail + glowing Aurora FloatingLetterIndicator
 */
@Composable
fun AppDrawerScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DrawerViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs = state.prefs
    val listState = rememberLazyListState()
    val gridState = rememberLazyGridState()
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val keyboard = LocalSoftwareKeyboardController.current
    val animationScale = LocalAetherAnimationScale.current

    val homeBmp = LocalCustomWallpaperBitmap.current
    val drawerBmp = LocalDrawerWallpaperBitmap.current

    val isDarkTheme = when (prefs.themePolarity) {
        ThemePolarity.DARK -> true
        ThemePolarity.LIGHT -> false
        ThemePolarity.SYSTEM -> isSystemInDarkTheme()
    }

    val useSame = prefs.drawerSameAsHome
    val effectiveWallpaperId = if (useSame) prefs.wallpaperId else prefs.drawerWallpaperId
    val effectiveBmp = if (useSame) homeBmp else drawerBmp
    val effectiveScale = when (if (useSame) prefs.wallpaperScaleMode else prefs.drawerWallpaperScaleMode) {
        WallpaperScaleMode.CROP -> WallpaperScaleOption.CROP
        WallpaperScaleMode.FIT -> WallpaperScaleOption.FIT
        WallpaperScaleMode.FILL_WIDTH -> WallpaperScaleOption.FILL_WIDTH
    }
    val effectiveTone = when (if (useSame) prefs.scrimTone else prefs.drawerScrimTone) {
        WallpaperScrimTone.AUTO -> ScrimToneOption.AUTO
        WallpaperScrimTone.DARK -> ScrimToneOption.DARK
        WallpaperScrimTone.LIGHT -> ScrimToneOption.LIGHT
    }
    val effectiveScrim = if (useSame) (prefs.scrimAlpha + 0.38f).coerceAtMost(0.84f) else prefs.drawerScrimAlpha
    val isDarkBackdrop = rememberEffectiveDarkBackdrop(effectiveTone, isDarkTheme)

    val primaryInk = if (isDarkBackdrop) Color(0xFFFFFFFF) else Color(0xFF0A0A0A)
    val secondaryInk = if (isDarkBackdrop) Color(0xFFA3A3A3) else Color(0xFF525252)
    val iconSize = prefs.drawerIconSizeDp.dp
    val showLabels = prefs.drawerShowLabels
    val isGrid = prefs.drawerLayoutMode == DrawerLayoutMode.GRID

    val drawerWallpaperConfig = remember(
        effectiveWallpaperId,
        effectiveBmp,
        effectiveScale,
        effectiveScrim,
        effectiveTone,
        prefs.drawerWallpaperZoom,
        prefs.drawerWallpaperOffsetX,
        prefs.drawerWallpaperOffsetY,
        prefs.wallpaperZoom,
        prefs.wallpaperOffsetX,
        prefs.wallpaperOffsetY,
        prefs.wallpaperBlurDp,
        prefs.wallpaperOpacity,
        prefs.drawerWallpaperBlurDp,
        prefs.drawerWallpaperOpacity,
        useSame,
    ) {
        WallpaperLayerConfig(
            wallpaperId = effectiveWallpaperId,
            customBitmap = effectiveBmp,
            scaleMode = effectiveScale,
            zoom = if (useSame) prefs.wallpaperZoom else prefs.drawerWallpaperZoom,
            offsetX = if (useSame) prefs.wallpaperOffsetX else prefs.drawerWallpaperOffsetX,
            offsetY = if (useSame) prefs.wallpaperOffsetY else prefs.drawerWallpaperOffsetY,
            scrimAlpha = effectiveScrim,
            scrimTone = effectiveTone,
            gradientVignetteEnabled = prefs.gradientVignetteEnabled,
            blurDp = if (useSame) prefs.wallpaperBlurDp.coerceAtLeast(0f) else prefs.drawerWallpaperBlurDp,
            opacity = if (useSame) prefs.wallpaperOpacity else prefs.drawerWallpaperOpacity,
        )
    }

    var activeRailLetter by remember { mutableStateOf<String?>(null) }
    var railScrollJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    var contextApp by remember { mutableStateOf<AppEntry?>(null) }

    BackHandler(enabled = contextApp != null || state.query.isNotEmpty() || state.showHiddenVault) {
        when {
            contextApp != null -> contextApp = null
            state.query.isNotEmpty() -> viewModel.clearQuery()
            state.showHiddenVault -> viewModel.toggleHiddenVault()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isDarkTheme) AetherColors.DarkBackground else AetherColors.LightBackground),
    ) {
        // Independent Drawer wallpaper layer
        WallpaperLayer(config = drawerWallpaperConfig, isDarkTheme = isDarkTheme)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding(),
        ) {
            // Top search bar + Layout toggle + Vault toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AetherSpacing.PageMargin, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AetherSearchPill(
                    placeholder = if (state.showHiddenVault) "Search hidden apps…" else "Filter ${state.totalAppCount} apps…",
                    query = state.query,
                    onQueryChange = viewModel::onQueryChange,
                    onClear = viewModel::clearQuery,
                    focused = state.query.isNotEmpty(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            if (viewModel.launchTopFilteredMatch()) {
                                keyboard?.hide()
                                onBack()
                            }
                        },
                    ),
                    modifier = Modifier.weight(1f),
                )

                // One-tap List / Grid pill toggle
                Box(
                    modifier = Modifier
                        .size(AetherSize.SearchPillHeight)
                        .semantics {
                            contentDescription = if (isGrid) "Switch drawer to list view" else "Switch drawer to grid view"
                        }
                        .clip(CircleShape)
                        .background(
                            if (isGrid) AetherThemeTokens.colors.accent.copy(alpha = 0.24f)
                            else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                        )
                        .clickable(role = Role.Button) {
                            if (state.hapticGesturesEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.toggleLayoutMode()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (isGrid) "GRID" else "LIST",
                        style = AetherThemeTokens.extraTypography.monoSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = if (isGrid) AetherThemeTokens.colors.cyan else secondaryInk,
                    )
                }

                // Hidden vault toggle
                Box(
                    modifier = Modifier
                        .size(AetherSize.SearchPillHeight)
                        .clip(CircleShape)
                        .background(
                            if (state.showHiddenVault) AetherThemeTokens.colors.violet.copy(alpha = 0.26f)
                            else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f),
                        )
                        .clickable(role = Role.Button) {
                            if (state.hapticGesturesEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.toggleHiddenVault()
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(
                            if (state.showHiddenVault) DsR.drawable.ic_aether_lock
                            else DsR.drawable.ic_aether_eye_off,
                        ),
                        contentDescription = if (state.showHiddenVault) "Show all apps" else "Show hidden apps vault",
                        tint = if (state.showHiddenVault) AetherThemeTokens.colors.lavender else secondaryInk,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            // Recent search history chips (only when user has saved searches & query is empty)
            if (!state.showHiddenVault && state.query.isBlank() && prefs.recentSearchQueries.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = AetherSpacing.PageMargin, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = prefs.recentSearchQueries,
                        key = { "dsq:$it" },
                    ) { q ->
                        AetherChip(
                            label = q,
                            onClick = { viewModel.onQueryChange(q) },
                        )
                    }
                }
            }

            // Main app list or grid + fast A-Z rail
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                when {
                    state.showHiddenVault -> HiddenAppsList(
                        apps = if (state.query.isBlank()) state.hiddenApps else state.filteredApps,
                        primaryInk = primaryInk,
                        secondaryInk = secondaryInk,
                        iconSize = iconSize,
                        showLabels = showLabels,
                        labelScale = prefs.drawerLabelScale,
                        onLaunch = {
                            viewModel.launchApp(it)
                            onBack()
                        },
                        onLongClick = {
                            if (state.hapticGesturesEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            contextApp = it
                        },
                        modifier = Modifier.weight(1f),
                    )
                    state.query.isNotBlank() -> FilteredDrawerList(
                        apps = state.filteredApps,
                        primaryInk = primaryInk,
                        secondaryInk = secondaryInk,
                        iconSize = iconSize,
                        showLabels = showLabels,
                        labelScale = prefs.drawerLabelScale,
                        onLaunch = {
                            viewModel.launchApp(it)
                            onBack()
                        },
                        onLongClick = {
                            if (state.hapticGesturesEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            contextApp = it
                        },
                        onClear = viewModel::clearQuery,
                        modifier = Modifier.weight(1f),
                    )
                    isGrid -> DrawerGridView(
                        state = state,
                        gridState = gridState,
                        columns = prefs.drawerGridColumns.coerceIn(3, 5),
                        primaryInk = primaryInk,
                        secondaryInk = secondaryInk,
                        iconSize = iconSize,
                        showLabels = showLabels,
                        labelScale = prefs.drawerLabelScale,
                        sectionSpacing = prefs.drawerSectionSpacingDp.dp,
                        onLaunch = {
                            viewModel.launchApp(it)
                            onBack()
                        },
                        onLongClick = {
                            if (state.hapticGesturesEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            contextApp = it
                        },
                        modifier = Modifier.weight(1f),
                    )
                    else -> AlphabeticalDrawerList(
                        state = state,
                        listState = listState,
                        primaryInk = primaryInk,
                        secondaryInk = secondaryInk,
                        iconSize = iconSize,
                        showLabels = showLabels,
                        labelScale = prefs.drawerLabelScale,
                        sectionSpacing = prefs.drawerSectionSpacingDp.dp,
                        onLaunch = {
                            viewModel.launchApp(it)
                            onBack()
                        },
                        onLongClick = {
                            if (state.hapticGesturesEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            contextApp = it
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                if (!state.showHiddenVault && !isGrid && state.query.isBlank() && state.railLetters.isNotEmpty()) {
                    AlphabetRail(
                        letters = state.railLetters,
                        activeLetter = activeRailLetter,
                        secondaryInk = secondaryInk,
                        onSelectLetter = { letter ->
                            if (letter != activeRailLetter) {
                                activeRailLetter = letter
                                if (state.hapticGesturesEnabled) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                state.sectionIndexByLetter[letter]?.let { targetIdx ->
                                    railScrollJob?.cancel()
                                    railScrollJob = scope.launch { listState.scrollToItem(targetIdx) }
                                }
                            }
                        },
                        onRelease = { activeRailLetter = null },
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(end = 6.dp, top = 8.dp, bottom = 8.dp),
                    )
                }
            }

            // Clean open footer (Hidden vault + Sort cycle + count)
            AetherHairlineDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AetherSpacing.PageMargin, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button) { viewModel.toggleHiddenVault() }
                        .padding(horizontal = 6.dp),
                ) {
                    Icon(
                        painter = painterResource(DsR.drawable.ic_aether_lock),
                        contentDescription = null,
                        tint = AetherThemeTokens.colors.lavender,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = if (state.showHiddenVault) "All apps"
                        else "${state.hiddenApps.size} hidden",
                        style = MaterialTheme.typography.labelSmall,
                        color = secondaryInk,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (!state.showHiddenVault) {
                        val sortLabel = if (prefs.drawerShowCategories && prefs.drawerSortMode != DrawerSortMode.CUSTOM) {
                            "Sort: ${prefs.drawerSortMode.label} · Cat."
                        } else {
                            "Sort: ${prefs.drawerSortMode.label}"
                        }
                        Box(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) {
                                    if (state.hapticGesturesEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    viewModel.cycleSortMode()
                                }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = sortLabel,
                                style = AetherThemeTokens.extraTypography.monoSmall,
                                color = AetherThemeTokens.colors.lavender,
                                maxLines = 1,
                            )
                        }
                    }
                    Text(
                        text = "${state.totalAppCount} apps",
                        style = AetherThemeTokens.extraTypography.monoSmall,
                        color = AetherThemeTokens.colors.cyan,
                    )
                }
            }
        }

        // Luminous floating Aurora letter badge
        FloatingLetterIndicator(
            letter = activeRailLetter,
            glowEnabled = state.glowEffectsEnabled,
            animationsEnabled = state.listAnimationsEnabled && !state.reduceAnimations,
            animationScale = animationScale,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 56.dp),
        )

        // Long-press app actions sheet
        contextApp?.let { app ->
            val appIcon = rememberLazyAppIcon(
                appKey = app.key,
                packageName = app.packageName,
                activityName = app.activityName,
                userSerial = app.userSerial,
                versionCode = app.lastUpdatedMs,
                size = 36.dp,
            )
            val favIdx = remember(app.key, state.pinnedApps) { state.pinnedApps.indexOfFirst { it.key == app.key } }
            val customIdx = remember(app.key, state.sortedVisibleApps, prefs.drawerSortMode) {
                if (prefs.drawerSortMode == DrawerSortMode.CUSTOM) {
                    state.sortedVisibleApps.indexOfFirst { it.key == app.key }
                } else -1
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF000000).copy(alpha = 0.72f))
                    .clickable { contextApp = null }
                    .safeDrawingPadding()
                    .padding(AetherSpacing.PageMargin),
                contentAlignment = Alignment.BottomCenter,
            ) {
                AetherBottomSheetCard(
                    title = app.displayLabel,
                    subtitleMono = app.packageName,
                    onClose = { contextApp = null },
                    headerActions = {
                        AetherIconTile(
                            size = 36.dp,
                            shape = AetherShapes.medium,
                            bitmap = appIcon,
                            iconRes = if (appIcon == null) DsR.drawable.ic_aether_apps else null,
                        )
                    },
                    modifier = Modifier.clickable(enabled = false) {},
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                    AetherSettingsRow(
                        title = if (app.isPinnedHome) "Unpin from home" else "Pin to home",
                        leadingIconRes = DsR.drawable.ic_aether_pin,
                        leadingTint = AetherThemeTokens.colors.cyan,
                        onClick = {
                            viewModel.toggleHomePin(app)
                            contextApp = null
                        },
                    )
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = if (app.isPinnedDrawer) "Unpin favorite" else "Favorite in drawer",
                        leadingIconRes = DsR.drawable.ic_aether_apps,
                        leadingTint = AetherThemeTokens.colors.accent,
                        onClick = {
                            viewModel.toggleDrawerPin(app)
                            contextApp = null
                        },
                    )
                    if (favIdx >= 0 && state.pinnedApps.size > 1) {
                        AetherHairlineDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Favorite order",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "Move up",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (favIdx > 0) AetherThemeTokens.colors.cyan
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(enabled = favIdx > 0) {
                                        viewModel.moveDrawerFavorite(app.key, -1)
                                        contextApp = null
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                            Text(
                                text = "Move down",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (favIdx < state.pinnedApps.lastIndex) AetherThemeTokens.colors.cyan
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(enabled = favIdx < state.pinnedApps.lastIndex) {
                                        viewModel.moveDrawerFavorite(app.key, 1)
                                        contextApp = null
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                    if (customIdx >= 0 && state.sortedVisibleApps.size > 1) {
                        AetherHairlineDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Custom order",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = "Earlier",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (customIdx > 0) AetherThemeTokens.colors.accent
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(enabled = customIdx > 0) {
                                        viewModel.moveCustomApp(app.key, -1)
                                        contextApp = null
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                            Text(
                                text = "Later",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (customIdx < state.sortedVisibleApps.lastIndex) AetherThemeTokens.colors.accent
                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(enabled = customIdx < state.sortedVisibleApps.lastIndex) {
                                        viewModel.moveCustomApp(app.key, 1)
                                        contextApp = null
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                    AetherHairlineDivider()
                    AetherSettingsRow(
                        title = if (app.isHidden) "Unhide app" else "Hide app",
                        leadingIconRes = DsR.drawable.ic_aether_eye_off,
                        leadingTint = AetherThemeTokens.colors.lavender,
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
}

@Composable
private fun DrawerGridView(
    state: DrawerUiState,
    gridState: LazyGridState,
    columns: Int,
    primaryInk: Color,
    secondaryInk: Color,
    iconSize: Dp,
    showLabels: Boolean,
    labelScale: Float,
    sectionSpacing: Dp,
    onLaunch: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefs = state.prefs
    val recentRow = if (state.recentApps.isNotEmpty()) state.recentApps else state.recentInstalledApps
    val recentTitle = if (state.recentApps.isNotEmpty()) "Recent" else "Recently Updated"

    LazyVerticalGrid(
        state = gridState,
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = AetherSpacing.PageMargin, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (prefs.drawerShowRecentSection && recentRow.isNotEmpty()) {
            item(
                key = "g_hdr_recent",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "header",
            ) {
                AetherSectionHeader(title = recentTitle)
            }
            gridItems(
                items = recentRow,
                key = { "g_rec:${it.key}" },
                contentType = { "app_tile" },
            ) { app ->
                DrawerGridTile(app, primaryInk, secondaryInk, iconSize, showLabels, labelScale, onLaunch, onLongClick)
            }
        }

        if (prefs.drawerShowFavoritesSection && state.pinnedApps.isNotEmpty()) {
            item(
                key = "g_hdr_fav",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "header",
            ) {
                AetherSectionHeader(
                    title = "Favorites",
                    trailingMono = state.pinnedApps.size.toString(),
                    modifier = Modifier.padding(top = sectionSpacing),
                )
            }
            gridItems(
                items = state.pinnedApps,
                key = { "g_fav:${it.key}" },
                contentType = { "app_tile" },
            ) { app ->
                DrawerGridTile(app, primaryInk, secondaryInk, iconSize, showLabels, labelScale, onLaunch, onLongClick)
            }
        }

        if (prefs.drawerShowCategories && prefs.drawerSortMode != DrawerSortMode.CUSTOM) {
            state.sections.forEach { section ->
                item(
                    key = "g_cat:${section.letter}",
                    span = { GridItemSpan(maxLineSpan) },
                    contentType = "header",
                ) {
                    AetherSectionHeader(
                        title = section.letter,
                        trailingMono = section.apps.size.toString(),
                        modifier = Modifier.padding(top = sectionSpacing),
                    )
                }
                gridItems(
                    items = section.apps,
                    key = { "g_cat:${section.letter}:${it.key}" },
                    contentType = { "app_tile" },
                ) { app ->
                    DrawerGridTile(app, primaryInk, secondaryInk, iconSize, showLabels, labelScale, onLaunch, onLongClick)
                }
            }
        } else {
            item(
                key = "g_hdr_all",
                span = { GridItemSpan(maxLineSpan) },
                contentType = "header",
            ) {
                AetherSectionHeader(
                    title = when (prefs.drawerSortMode) {
                        DrawerSortMode.ALPHABETICAL -> "All Apps · A–Z"
                        DrawerSortMode.REVERSE_ALPHA -> "All Apps · Z–A"
                        DrawerSortMode.RECENTLY_UPDATED -> "Recently Installed / Updated"
                        DrawerSortMode.RECENTLY_USED -> "Most & Recently Used"
                        DrawerSortMode.CUSTOM -> "Custom Order"
                    },
                    trailingMono = state.sortedVisibleApps.size.toString(),
                    modifier = Modifier.padding(top = sectionSpacing),
                )
            }
            gridItems(
                items = state.sortedVisibleApps,
                key = { "g_all:${it.key}" },
                contentType = { "app_tile" },
            ) { app ->
                DrawerGridTile(app, primaryInk, secondaryInk, iconSize, showLabels, labelScale, onLaunch, onLongClick)
            }
        }
    }
}

@Composable
private fun DrawerGridTile(
    app: AppEntry,
    primaryInk: Color,
    secondaryInk: Color,
    iconSize: Dp,
    showLabels: Boolean,
    labelScale: Float,
    onLaunch: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit,
) {
    val icon = rememberLazyAppIcon(
        appKey = app.key,
        packageName = app.packageName,
        activityName = app.activityName,
        userSerial = app.userSerial,
        versionCode = app.lastUpdatedMs,
        size = iconSize,
    )
    AetherAppTile(
        label = app.displayLabel,
        iconBitmap = icon,
        fallbackIconRes = if (icon == null) DsR.drawable.ic_aether_apps else null,
        iconTint = secondaryInk,
        labelColor = primaryInk,
        iconSize = iconSize,
        showLabel = showLabels,
        labelScale = labelScale,
        onClick = { onLaunch(app) },
        onLongClick = { onLongClick(app) },
    )
}

@Composable
private fun AlphabeticalDrawerList(
    state: DrawerUiState,
    listState: LazyListState,
    primaryInk: Color,
    secondaryInk: Color,
    iconSize: Dp,
    showLabels: Boolean,
    labelScale: Float,
    sectionSpacing: Dp,
    onLaunch: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefs = state.prefs
    val recentRow = if (state.recentApps.isNotEmpty()) state.recentApps else state.recentInstalledApps
    val recentTitle = if (state.recentApps.isNotEmpty()) "Recent" else "Recently Updated"

    LazyColumn(
        state = listState,
        modifier = modifier,
        contentPadding = PaddingValues(start = 20.dp, end = 6.dp, bottom = 16.dp),
    ) {
        if (prefs.drawerShowRecentSection && recentRow.isNotEmpty()) {
            item(key = "header_recent", contentType = "header") {
                AetherSectionHeader(title = recentTitle)
            }
            item(key = "row_recent", contentType = "recent_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    recentRow.forEach { app ->
                        val icon = rememberLazyAppIcon(
                            appKey = app.key,
                            packageName = app.packageName,
                            activityName = app.activityName,
                            userSerial = app.userSerial,
                            versionCode = app.lastUpdatedMs,
                            size = iconSize,
                        )
                        AetherAppTile(
                            label = app.displayLabel,
                            iconBitmap = icon,
                            fallbackIconRes = if (icon == null) DsR.drawable.ic_aether_apps else null,
                            labelColor = primaryInk,
                            iconSize = iconSize,
                            showLabel = showLabels,
                            labelScale = labelScale,
                            onClick = { onLaunch(app) },
                            onLongClick = { onLongClick(app) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat((4 - recentRow.size).coerceAtLeast(0)) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        if (prefs.drawerShowFavoritesSection && state.pinnedApps.isNotEmpty()) {
            item(key = "header_pinned", contentType = "header") {
                AetherSectionHeader(
                    title = "Favorites",
                    trailingMono = state.pinnedApps.size.toString(),
                    modifier = Modifier.padding(top = sectionSpacing / 2),
                )
            }
            items(
                items = state.pinnedApps,
                key = { "pinned:${it.key}" },
                contentType = { "app_row" },
            ) { app ->
                DrawerAppRow(
                    app = app,
                    isPinned = true,
                    primaryInk = primaryInk,
                    secondaryInk = secondaryInk,
                    iconSize = iconSize,
                    showLabels = showLabels,
                    labelScale = labelScale,
                    onLaunch = { onLaunch(app) },
                    onLongClick = { onLongClick(app) },
                )
            }
        }

        state.sections.forEach { section ->
            item(key = "letter:${section.letter}", contentType = "letter") {
                Text(
                    text = section.letter,
                    style = AetherThemeTokens.extraTypography.monoMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    ),
                    color = AetherThemeTokens.colors.cyan,
                    modifier = Modifier.padding(top = sectionSpacing, bottom = 4.dp, start = 4.dp),
                )
            }
            items(
                items = section.apps,
                key = { it.key },
                contentType = { "app_row" },
            ) { app ->
                DrawerAppRow(
                    app = app,
                    isPinned = false,
                    primaryInk = primaryInk,
                    secondaryInk = secondaryInk,
                    iconSize = iconSize,
                    showLabels = showLabels,
                    labelScale = labelScale,
                    onLaunch = { onLaunch(app) },
                    onLongClick = { onLongClick(app) },
                )
            }
        }
    }
}

@Composable
private fun FilteredDrawerList(
    apps: ImmutableList<AppEntry>,
    primaryInk: Color,
    secondaryInk: Color,
    iconSize: Dp,
    showLabels: Boolean,
    labelScale: Float,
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
            items(items = apps, key = { it.key }, contentType = { "app_row" }) { app ->
                DrawerAppRow(
                    app = app,
                    isPinned = app.isPinnedDrawer,
                    primaryInk = primaryInk,
                    secondaryInk = secondaryInk,
                    iconSize = iconSize,
                    showLabels = showLabels,
                    labelScale = labelScale,
                    onLaunch = { onLaunch(app) },
                    onLongClick = { onLongClick(app) },
                )
            }
        }
    }
}

@Composable
private fun HiddenAppsList(
    apps: ImmutableList<AppEntry>,
    primaryInk: Color,
    secondaryInk: Color,
    iconSize: Dp,
    showLabels: Boolean,
    labelScale: Float,
    onLaunch: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (apps.isEmpty()) {
        AetherEmptyState(
            title = "Vault is empty",
            message = "Long-press any app to tuck it away from the drawer and home screen.",
            iconRes = DsR.drawable.ic_aether_lock,
            modifier = modifier,
        )
    } else {
        LazyColumn(
            modifier = modifier,
            contentPadding = PaddingValues(horizontal = AetherSpacing.PageMargin),
        ) {
            item(key = "vault_hdr", contentType = "header") {
                AetherSectionHeader(title = "Hidden Vault", trailingMono = apps.size.toString())
            }
            items(items = apps, key = { it.key }, contentType = { "app_row" }) { app ->
                DrawerAppRow(
                    app = app,
                    isPinned = false,
                    primaryInk = primaryInk,
                    secondaryInk = secondaryInk,
                    iconSize = iconSize,
                    showLabels = showLabels,
                    labelScale = labelScale,
                    onLaunch = { onLaunch(app) },
                    onLongClick = { onLongClick(app) },
                )
            }
        }
    }
}

@Composable
private fun DrawerAppRow(
    app: AppEntry,
    isPinned: Boolean,
    primaryInk: Color,
    secondaryInk: Color,
    iconSize: Dp,
    showLabels: Boolean,
    labelScale: Float,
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
        size = iconSize,
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = (iconSize + 14.dp).coerceAtLeast(52.dp))
            .clip(AetherShapes.medium)
            .combinedClickable(
                role = Role.Button,
                onClick = onLaunch,
                onLongClick = onLongClick,
            )
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AetherIconTile(
            size = iconSize,
            shape = AetherShapes.medium,
            bitmap = icon,
            iconRes = if (icon == null) DsR.drawable.ic_aether_apps else null,
            iconTint = secondaryInk,
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            if (showLabels) {
                Text(
                    text = app.displayLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = (16f * labelScale).sp,
                    ),
                    color = primaryInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (app.isWorkProfile) {
                Text(
                    text = "Work",
                    style = MaterialTheme.typography.labelSmall,
                    color = AetherThemeTokens.colors.cyan,
                )
            }
        }
        if (isPinned) {
            Box(
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(AetherThemeTokens.colors.cyan),
            )
        }
    }
}

/**
 * Optimized O(1)-lookup Alphabet Rail — zero per-tick Spring allocation churn!
 */
@Composable
private fun AlphabetRail(
    letters: ImmutableList<String>,
    activeLetter: String?,
    secondaryInk: Color,
    onSelectLetter: (String) -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var railHeightPx by remember { mutableFloatStateOf(1f) }
    val activeIndex = remember(activeLetter, letters) {
        activeLetter?.let { letters.indexOf(it) } ?: -1
    }

    val baseMono = AetherThemeTokens.extraTypography.monoSmall
    val normalStyle = remember(baseMono) {
        baseMono.copy(fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium)
    }
    val selectedStyle = remember(baseMono) {
        baseMono.copy(fontSize = 10.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold)
    }
    val unselectedColor = remember(secondaryInk) { secondaryInk.copy(alpha = 0.72f) }
    val selectedColor = AetherThemeTokens.colors.cyan
    val neighborColor = AetherThemeTokens.colors.accent

    Column(
        modifier = modifier
            .width(32.dp)
            .semantics { contentDescription = "Alphabet index" }
            .onSizeChanged { if (it.height > 0) railHeightPx = it.height.toFloat() }
            .pointerInput(letters) {
                if (letters.isEmpty()) return@pointerInput
                detectTapGestures { offset ->
                    val idx = ((offset.y / railHeightPx) * letters.size).toInt().coerceIn(0, letters.lastIndex)
                    onSelectLetter(letters[idx])
                    onRelease()
                }
            }
            .pointerInput(letters) {
                if (letters.isEmpty()) return@pointerInput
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
            val distance = if (activeIndex >= 0) abs(index - activeIndex) else 99
            val selected = distance == 0
            val scale = when (distance) {
                0 -> 1.45f
                1 -> 1.20f
                2 -> 1.06f
                else -> 1f
            }
            val shiftX = when (distance) {
                0 -> -16f
                1 -> -8f
                2 -> -2f
                else -> 0f
            }
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .padding(vertical = 1.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = shiftX
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = letter,
                    style = if (selected) selectedStyle else normalStyle,
                    color = when {
                        selected -> selectedColor
                        distance == 1 -> neighborColor
                        else -> unselectedColor
                    },
                )
            }
        }
    }
}
