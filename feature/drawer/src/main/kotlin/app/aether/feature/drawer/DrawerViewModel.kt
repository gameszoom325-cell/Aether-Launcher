package app.aether.feature.drawer

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aether.core.data.AppCatalogRepository
import app.aether.core.data.PreferencesRepository
import app.aether.core.model.AppEntry
import app.aether.core.model.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
    val pinnedApps: ImmutableList<AppEntry> = persistentListOf(),
    val sections: ImmutableList<DrawerSection> = persistentListOf(),
    val sectionIndexByLetter: ImmutableMap<String, Int> = persistentMapOf(),
    val railLetters: ImmutableList<String> = persistentListOf(),
    val hiddenApps: ImmutableList<AppEntry> = persistentListOf(),
    val filteredApps: ImmutableList<AppEntry> = persistentListOf(),
    val totalAppCount: Int = 0,
    val hapticGesturesEnabled: Boolean = true,
    val glowEffectsEnabled: Boolean = true,
    val listAnimationsEnabled: Boolean = true,
    val reduceAnimations: Boolean = false,
)

@HiltViewModel
class DrawerViewModel @Inject constructor(
    private val appCatalogRepository: AppCatalogRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")
    private val hiddenVaultFlow = MutableStateFlow(false)

    val uiState: StateFlow<DrawerUiState> = combine(
        appCatalogRepository.allApps,
        appCatalogRepository.recentApps,
        appCatalogRepository.drawerPinned,
        queryFlow,
        hiddenVaultFlow,
        preferencesRepository.preferences,
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val all = args[0] as List<AppEntry>
        @Suppress("UNCHECKED_CAST")
        val recent = args[1] as List<AppEntry>
        @Suppress("UNCHECKED_CAST")
        val pinned = args[2] as List<AppEntry>
        val query = args[3] as String
        val showVault = args[4] as Boolean
        val prefs = args[5] as app.aether.core.model.LauncherPreferences

        val visible = all.filter { !it.isHidden }
        val hidden = all.filter { it.isHidden }

        val grouped = visible
            .groupBy { app ->
                val ch = app.displayLabel.trim().firstOrNull()?.uppercaseChar() ?: '#'
                if (ch in 'A'..'Z') ch.toString() else "#"
            }
            .toSortedMap(compareBy<String> { if (it == "#") 1 else 0 }.thenBy { it })

        val sections = grouped.map { (letter, list) ->
            DrawerSection(letter = letter, apps = list.toImmutableList())
        }

        // Compute flat LazyColumn item index for each alphabet rail letter
        val hasRecent = recent.isNotEmpty()
        val hasPinned = pinned.isNotEmpty()
        var cursor = 0
        if (hasRecent) cursor += 2 // header + row
        if (hasPinned) cursor += 1 + pinned.size // header + cards

        val indexMap = linkedMapOf<String, Int>()
        for (section in sections) {
            indexMap[section.letter] = cursor
            cursor += 1 + section.apps.size
        }

        val filtered = if (query.isBlank()) {
            emptyList()
        } else {
            appCatalogRepository.search(query, includeHidden = showVault)
                .filterIsInstance<SearchResult.AppMatch>()
                .map { it.app }
        }

        DrawerUiState(
            query = query,
            showHiddenVault = showVault,
            recentApps = recent.toImmutableList(),
            pinnedApps = pinned.filter { !it.isHidden }.toImmutableList(),
            sections = sections.toImmutableList(),
            sectionIndexByLetter = indexMap.toImmutableMap(),
            railLetters = sections.map { it.letter }.toImmutableList(),
            hiddenApps = hidden.toImmutableList(),
            filteredApps = filtered.toImmutableList(),
            totalAppCount = visible.size,
            hapticGesturesEnabled = prefs.hapticGesturesEnabled,
            glowEffectsEnabled = prefs.glowEffectsEnabled,
            listAnimationsEnabled = prefs.listAnimationsEnabled,
            reduceAnimations = prefs.reduceAnimations,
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

    fun launchApp(app: AppEntry) {
        viewModelScope.launch {
            appCatalogRepository.launchApp(app, queryText = queryFlow.value)
        }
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

    fun toggleHidden(app: AppEntry) {
        viewModelScope.launch {
            appCatalogRepository.setHidden(app.key, hidden = !app.isHidden)
        }
    }

    fun openAppInfo(app: AppEntry) = appCatalogRepository.openAppInfo(app)

    fun requestUninstall(app: AppEntry) = appCatalogRepository.requestUninstall(app)
}
