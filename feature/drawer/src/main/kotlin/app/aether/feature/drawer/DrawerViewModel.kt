package app.aether.feature.drawer

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aether.core.data.AppCatalogRepository
import app.aether.core.data.PreferencesRepository
import app.aether.core.domain.apps.AppCategorizer
import app.aether.core.model.AppEntry
import app.aether.core.model.DrawerLayoutMode
import app.aether.core.model.DrawerSortMode
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class DrawerSection(
    val letter: String,
    val apps: ImmutableList<AppEntry>,
)

@Immutable
data class DrawerUiState(
    val query: String = "",
    val showHiddenVault: Boolean = false,
    val recentApps: ImmutableList<AppEntry> = persistentListOf(),
    val recentInstalledApps: ImmutableList<AppEntry> = persistentListOf(),
    val pinnedApps: ImmutableList<AppEntry> = persistentListOf(),
    val sortedVisibleApps: ImmutableList<AppEntry> = persistentListOf(),
    val sections: ImmutableList<DrawerSection> = persistentListOf(),
    val sectionIndexByLetter: ImmutableMap<String, Int> = persistentMapOf(),
    val railLetters: ImmutableList<String> = persistentListOf(),
    val hiddenApps: ImmutableList<AppEntry> = persistentListOf(),
    val filteredApps: ImmutableList<AppEntry> = persistentListOf(),
    val totalAppCount: Int = 0,
    val prefs: LauncherPreferences = LauncherPreferences(),
) {
    val hapticGesturesEnabled: Boolean get() = prefs.hapticGesturesEnabled
    val glowEffectsEnabled: Boolean get() = prefs.glowEffectsEnabled
    val listAnimationsEnabled: Boolean get() = prefs.listAnimationsEnabled
    val reduceAnimations: Boolean get() = prefs.reduceAnimations
}

@OptIn(FlowPreview::class)
@HiltViewModel
class DrawerViewModel @Inject constructor(
    private val appCatalogRepository: AppCatalogRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val hiddenVaultFlow = MutableStateFlow(false)

    private val drawerOptionsFlow = preferencesRepository.preferences
        .map {
            DrawerGroupingOptions(
                sortMode = it.drawerSortMode,
                showRecent = it.drawerShowRecentSection,
                showFavorites = it.drawerShowFavoritesSection,
                showCategories = it.drawerShowCategories,
                customOrder = it.drawerCustomOrder,
            )
        }
        .distinctUntilChanged()

    private data class DrawerGroupingOptions(
        val sortMode: DrawerSortMode,
        val showRecent: Boolean,
        val showFavorites: Boolean,
        val showCategories: Boolean,
        val customOrder: List<String>,
    )

    // Precompute sorted/grouped sections off Main strictly when apps/usage/sort/section toggles change.
    private val groupedData = combine(
        appCatalogRepository.allApps,
        appCatalogRepository.recentApps,
        appCatalogRepository.drawerPinned,
        appCatalogRepository.usageStats,
        drawerOptionsFlow,
    ) { all, recent, pinned, usageStats, opts ->
        val visible = all.filter { !it.isHidden }
        val hidden = all.filter { it.isHidden }

        val customRankMap = if (opts.sortMode == DrawerSortMode.CUSTOM && opts.customOrder.isNotEmpty()) {
            opts.customOrder.withIndex().associate { (i, key) -> key to i }
        } else emptyMap()

        val sortedVisible = when (opts.sortMode) {
            DrawerSortMode.ALPHABETICAL -> visible.sortedBy { it.displayLabel.lowercase() }
            DrawerSortMode.REVERSE_ALPHA -> visible.sortedByDescending { it.displayLabel.lowercase() }
            DrawerSortMode.RECENTLY_UPDATED -> visible.sortedByDescending { it.lastUpdatedMs }
            DrawerSortMode.RECENTLY_USED -> visible.sortedWith(
                compareByDescending<AppEntry> { usageStats[it.key]?.lastLaunchedMs ?: 0L }
                    .thenByDescending { usageStats[it.key]?.launchCount ?: 0 }
                    .thenBy { it.displayLabel.lowercase() },
            )
            DrawerSortMode.CUSTOM -> visible.sortedWith(
                compareBy<AppEntry> { customRankMap[it.key] ?: Int.MAX_VALUE }
                    .thenBy { it.displayLabel.lowercase() },
            )
        }

        val recentInstalled = visible
            .filter { it.lastUpdatedMs > 0L }
            .sortedByDescending { it.lastUpdatedMs }
            .take(4)

        val cleanPinned = pinned.filter { !it.isHidden }.distinctBy { it.key }

        val sections: List<DrawerSection>
        val indexMap = linkedMapOf<String, Int>()
        val showAlphaRail: Boolean
        when {
            opts.showCategories && opts.sortMode != DrawerSortMode.CUSTOM -> {
                sections = AppCategorizer.groupByCategory(sortedVisible).map { (cat, list) ->
                    DrawerSection(letter = cat, apps = list.toImmutableList())
                }
                showAlphaRail = false
            }
            opts.sortMode == DrawerSortMode.RECENTLY_UPDATED -> {
                sections = if (sortedVisible.isEmpty()) emptyList()
                else listOf(DrawerSection(letter = "Recently Installed / Updated", apps = sortedVisible.toImmutableList()))
                showAlphaRail = false
            }
            opts.sortMode == DrawerSortMode.RECENTLY_USED -> {
                sections = if (sortedVisible.isEmpty()) emptyList()
                else listOf(DrawerSection(letter = "Most & Recently Used", apps = sortedVisible.toImmutableList()))
                showAlphaRail = false
            }
            opts.sortMode == DrawerSortMode.CUSTOM -> {
                sections = if (sortedVisible.isEmpty()) emptyList()
                else listOf(DrawerSection(letter = "Custom Order", apps = sortedVisible.toImmutableList()))
                showAlphaRail = false
            }
            else -> {
                val comparator = if (opts.sortMode == DrawerSortMode.REVERSE_ALPHA) {
                    compareBy<String> { if (it == "#") 1 else 0 }.thenByDescending { it }
                } else {
                    compareBy<String> { if (it == "#") 1 else 0 }.thenBy { it }
                }
                val grouped = sortedVisible
                    .groupBy { app ->
                        val ch = app.displayLabel.trim().firstOrNull()?.uppercaseChar() ?: '#'
                        if (ch in 'A'..'Z') ch.toString() else "#"
                    }
                    .toSortedMap(comparator)

                sections = grouped.map { (letter, list) ->
                    DrawerSection(letter = letter, apps = list.toImmutableList())
                }

                var cursor = 0
                if (opts.showRecent && (recent.isNotEmpty() || recentInstalled.isNotEmpty())) cursor += 2
                if (opts.showFavorites && cleanPinned.isNotEmpty()) cursor += 1 + cleanPinned.size
                for (section in sections) {
                    indexMap[section.letter] = cursor
                    cursor += 1 + section.apps.size
                }
                showAlphaRail = true
            }
        }

        GroupedDrawerData(
            recent = recent.toImmutableList(),
            recentInstalled = recentInstalled.toImmutableList(),
            pinned = cleanPinned.toImmutableList(),
            sortedVisible = sortedVisible.toImmutableList(),
            sections = sections.toImmutableList(),
            indexByLetter = indexMap.toImmutableMap(),
            railLetters = if (showAlphaRail) sections.map { it.letter }.toImmutableList() else persistentListOf(),
            hidden = hidden.toImmutableList(),
            totalVisible = visible.size,
        )
    }.flowOn(Dispatchers.Default)

    private val filteredAppsFlow = combine(
        queryFlow.debounce { if (it.isBlank()) 0L else 35L }.distinctUntilChanged(),
        hiddenVaultFlow,
        appCatalogRepository.indexedCount,
    ) { query, showVault, _ ->
        if (query.isBlank()) {
            persistentListOf()
        } else {
            appCatalogRepository.search(query, includeHidden = showVault)
                .filterIsInstance<SearchResult.AppMatch>()
                .map { it.app }
                .toImmutableList()
        }
    }.flowOn(Dispatchers.Default)

    private data class GroupedDrawerData(
        val recent: ImmutableList<AppEntry>,
        val recentInstalled: ImmutableList<AppEntry>,
        val pinned: ImmutableList<AppEntry>,
        val sortedVisible: ImmutableList<AppEntry>,
        val sections: ImmutableList<DrawerSection>,
        val indexByLetter: ImmutableMap<String, Int>,
        val railLetters: ImmutableList<String>,
        val hidden: ImmutableList<AppEntry>,
        val totalVisible: Int,
    )

    val uiState: StateFlow<DrawerUiState> = combine(
        groupedData,
        queryFlow,
        hiddenVaultFlow,
        filteredAppsFlow,
        preferencesRepository.preferences,
    ) { grouped, query, showVault, filtered, prefs ->
        DrawerUiState(
            query = query,
            showHiddenVault = showVault,
            recentApps = grouped.recent,
            recentInstalledApps = grouped.recentInstalled,
            pinnedApps = grouped.pinned,
            sortedVisibleApps = grouped.sortedVisible,
            sections = grouped.sections,
            sectionIndexByLetter = grouped.indexByLetter,
            railLetters = grouped.railLetters,
            hiddenApps = grouped.hidden,
            filteredApps = if (query.isBlank()) persistentListOf() else filtered,
            totalAppCount = grouped.totalVisible,
            prefs = prefs,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DrawerUiState(),
    )

    fun onQueryChange(newQuery: String) {
        queryFlow.value = newQuery
    }

    fun clearQuery() {
        queryFlow.value = ""
    }

    fun toggleHiddenVault() {
        hiddenVaultFlow.value = !hiddenVaultFlow.value
    }

    fun toggleLayoutMode() {
        val next = if (uiState.value.prefs.drawerLayoutMode == DrawerLayoutMode.LIST) {
            DrawerLayoutMode.GRID
        } else {
            DrawerLayoutMode.LIST
        }
        viewModelScope.launch { preferencesRepository.setDrawerLayoutMode(next) }
    }

    fun cycleSortMode() {
        val entries = DrawerSortMode.entries
        val current = uiState.value.prefs.drawerSortMode
        val next = entries[(entries.indexOf(current) + 1) % entries.size]
        viewModelScope.launch { preferencesRepository.setDrawerSortMode(next) }
    }

    fun launchTopFilteredMatch(): Boolean {
        val top = uiState.value.filteredApps.firstOrNull() ?: return false
        launchApp(top)
        return true
    }

    fun launchApp(app: AppEntry) {
        val q = queryFlow.value
        viewModelScope.launch {
            if (q.trim().length >= 2) preferencesRepository.recordSearchQuery(q)
            appCatalogRepository.launchApp(app, queryText = q)
        }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { preferencesRepository.clearSearchHistory() }
    }

    fun toggleHomePin(app: AppEntry) {
        viewModelScope.launch {
            val rank = if (app.isPinnedHome) -1 else 999
            appCatalogRepository.setHomePin(app.key, pinned = !app.isPinnedHome, rank = rank)
        }
    }

    fun toggleDrawerPin(app: AppEntry) {
        viewModelScope.launch {
            val rank = if (app.isPinnedDrawer) -1 else uiState.value.pinnedApps.size
            appCatalogRepository.setDrawerPin(app.key, pinned = !app.isPinnedDrawer, rank = rank)
        }
    }

    fun moveDrawerFavorite(appKey: String, delta: Int) {
        val current = uiState.value.pinnedApps.map { it.key }.toMutableList()
        val idx = current.indexOf(appKey)
        val target = idx + delta
        if (idx < 0 || target !in current.indices) return
        val item = current.removeAt(idx)
        current.add(target, item)
        viewModelScope.launch {
            appCatalogRepository.reorderDrawerFavorites(current)
        }
    }

    fun moveCustomApp(appKey: String, delta: Int) {
        val current = uiState.value.sortedVisibleApps.map { it.key }.toMutableList()
        val idx = current.indexOf(appKey)
        val target = idx + delta
        if (idx < 0 || target !in current.indices) return
        val item = current.removeAt(idx)
        current.add(target, item)
        viewModelScope.launch {
            preferencesRepository.setDrawerCustomOrder(current)
        }
    }

    fun toggleHidden(app: AppEntry) {
        viewModelScope.launch {
            appCatalogRepository.setHidden(app.key, hidden = !app.isHidden)
        }
    }

    fun openAppInfo(app: AppEntry) = appCatalogRepository.openAppInfo(app)

    fun requestUninstall(app: AppEntry) = appCatalogRepository.requestUninstall(app)
}
