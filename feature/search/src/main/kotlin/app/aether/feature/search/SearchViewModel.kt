package app.aether.feature.search

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aether.core.data.AppCatalogRepository
import app.aether.core.data.PreferencesRepository
import app.aether.core.model.AppEntry
import app.aether.core.model.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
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
data class SearchUiState(
    val query: String = "",
    val calcResult: SearchResult.QuickCalc? = null,
    val appMatches: ImmutableList<SearchResult.AppMatch> = persistentListOf(),
    val settingMatches: ImmutableList<SearchResult.SettingShortcut> = persistentListOf(),
    val recentApps: ImmutableList<AppEntry> = persistentListOf(),
    val recentQueries: ImmutableList<String> = persistentListOf(),
    val hapticGesturesEnabled: Boolean = true,
)

private data class IndexedSettingShortcut(
    val shortcut: SearchResult.SettingShortcut,
    val searchKey: String,
)

private val BUILTIN_SETTING_SHORTCUTS = listOf(
    SearchResult.SettingShortcut("settings_hub", "Settings", "Preferences & system", "settings", 400),
    SearchResult.SettingShortcut("settings_theme", "Theme & Colors", "OLED Dark · Swiss Light", "settings", 380),
    SearchResult.SettingShortcut("settings_gestures", "Gesture Settings", "Swipe, double tap, pinch", "settings", 380),
    SearchResult.SettingShortcut("settings_wallpaper", "Wallpapers", "Separate Home & Drawer · gallery", "settings", 385),
    SearchResult.SettingShortcut("settings_fonts", "Fonts", "Google Fonts, Fontshare & TTF/OTF", "settings", 382),
    SearchResult.SettingShortcut("settings_icons", "Icons", "Shape, style & label size", "settings", 381),
    SearchResult.SettingShortcut("settings_widgets", "Widgets", "Device pulse, focus timer & calendar", "widgets", 380),
    SearchResult.SettingShortcut("settings_backup", "Backup & Restore", "Local JSON snapshot", "settings", 360),
).map { IndexedSettingShortcut(it, "${it.title} ${it.subtitle}".lowercase()) }

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    private val appCatalogRepository: AppCatalogRepository,
    private val preferencesRepository: PreferencesRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")

    private val searchPrefsFlow = preferencesRepository.preferences
        .map { it.recentSearchQueries.toImmutableList() to it.hapticGesturesEnabled }
        .distinctUntilChanged()

    private val searchResultsFlow = combine(
        queryFlow.debounce { if (it.isBlank()) 0L else 35L }.distinctUntilChanged(),
        appCatalogRepository.indexedCount,
    ) { query, _ ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            SearchHitBundle(
                calcResult = null,
                appMatches = persistentListOf(),
                settingMatches = persistentListOf(),
            )
        } else {
            val hits = appCatalogRepository.search(trimmed, includeHidden = false, maxResults = 20)
            val calc = hits.filterIsInstance<SearchResult.QuickCalc>().firstOrNull()
            val apps = hits.filterIsInstance<SearchResult.AppMatch>()
            val qLower = trimmed.lowercase()
            val settings = BUILTIN_SETTING_SHORTCUTS
                .filter { it.searchKey.contains(qLower) }
                .map { it.shortcut }
            SearchHitBundle(
                calcResult = calc,
                appMatches = apps.toImmutableList(),
                settingMatches = settings.toImmutableList(),
            )
        }
    }.flowOn(Dispatchers.Default)

    private data class SearchHitBundle(
        val calcResult: SearchResult.QuickCalc?,
        val appMatches: ImmutableList<SearchResult.AppMatch>,
        val settingMatches: ImmutableList<SearchResult.SettingShortcut>,
    )

    val uiState: StateFlow<SearchUiState> = combine(
        queryFlow,
        searchResultsFlow,
        appCatalogRepository.recentApps,
        searchPrefsFlow,
    ) { query, hits, recent, (recentQueries, hapticsEnabled) ->
        if (query.isBlank()) {
            SearchUiState(
                query = query,
                recentApps = recent.toImmutableList(),
                recentQueries = recentQueries,
                hapticGesturesEnabled = hapticsEnabled,
            )
        } else {
            SearchUiState(
                query = query,
                calcResult = hits.calcResult,
                appMatches = hits.appMatches,
                settingMatches = hits.settingMatches,
                recentApps = recent.toImmutableList(),
                recentQueries = recentQueries,
                hapticGesturesEnabled = hapticsEnabled,
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun onQueryChange(value: String) {
        queryFlow.value = value
    }

    fun clearQuery() {
        queryFlow.value = ""
    }

    fun clearSearchHistory() {
        viewModelScope.launch {
            preferencesRepository.clearSearchHistory()
        }
    }

    fun launchApp(app: AppEntry) {
        val q = queryFlow.value
        viewModelScope.launch {
            if (q.trim().length >= 2) preferencesRepository.recordSearchQuery(q)
            appCatalogRepository.launchApp(app, queryText = q)
        }
    }

    fun launchTopMatch(): Boolean {
        val top = uiState.value.appMatches.firstOrNull() ?: return false
        launchApp(top.app)
        return true
    }
}
