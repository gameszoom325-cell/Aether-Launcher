package app.aether.feature.search

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aether.core.data.AppCatalogRepository
import app.aether.core.model.AppEntry
import app.aether.core.model.SearchResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
)

private val BUILTIN_SETTING_SHORTCUTS = listOf(
    SearchResult.SettingShortcut("settings_hub", "Settings", "Preferences & system", "settings", 400),
    SearchResult.SettingShortcut("settings_theme", "Theme & Polarity", "Obsidian Neutral · Swiss Paper", "settings", 380),
    SearchResult.SettingShortcut("settings_gestures", "Gesture Settings", "Swipe, double tap, pinch", "settings", 380),
    SearchResult.SettingShortcut("settings_wallpaper", "Wallpaper & Effects", "Gallery, framing & visual effects", "settings", 380),
    SearchResult.SettingShortcut("settings_backup", "Backup & Restore", "Local JSON snapshot", "settings", 360),
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val appCatalogRepository: AppCatalogRepository,
) : ViewModel() {

    private val queryFlow = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState> = combine(
        queryFlow,
        appCatalogRepository.recentApps,
        appCatalogRepository.indexedCount,
    ) { query, recent, _ ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            SearchUiState(
                query = query,
                recentApps = recent.toImmutableList(),
            )
        } else {
            val hits = appCatalogRepository.search(trimmed, includeHidden = false, maxResults = 20)
            val calc = hits.filterIsInstance<SearchResult.QuickCalc>().firstOrNull()
            val apps = hits.filterIsInstance<SearchResult.AppMatch>()
            val qLower = trimmed.lowercase()
            val settings = BUILTIN_SETTING_SHORTCUTS.filter {
                it.title.lowercase().contains(qLower) || it.subtitle.lowercase().contains(qLower)
            }
            SearchUiState(
                query = query,
                calcResult = calc,
                appMatches = apps.toImmutableList(),
                settingMatches = settings.toImmutableList(),
                recentApps = recent.toImmutableList(),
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

    fun launchApp(app: AppEntry) {
        viewModelScope.launch {
            appCatalogRepository.launchApp(app, queryText = queryFlow.value)
        }
    }

    fun launchTopMatch(): Boolean {
        val top = uiState.value.appMatches.firstOrNull() ?: return false
        launchApp(top.app)
        return true
    }
}
