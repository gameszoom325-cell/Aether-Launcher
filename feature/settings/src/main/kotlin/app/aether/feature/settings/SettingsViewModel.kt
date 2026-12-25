package app.aether.feature.settings

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aether.core.data.AppCatalogRepository
import app.aether.core.data.BackupRepository
import app.aether.core.data.GestureRepository
import app.aether.core.data.PreferencesRepository
import app.aether.core.domain.backup.BackupCodec
import app.aether.core.model.GestureActionType
import app.aether.core.model.GestureBinding
import app.aether.core.model.GestureTrigger
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
import app.aether.core.system.icons.AetherIconEngine
import app.aether.core.system.perf.DiagnosticsSnapshot
import app.aether.core.system.perf.PerformanceMonitor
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
data class SettingsUiState(
    val prefs: LauncherPreferences = LauncherPreferences(),
    val gestures: ImmutableList<GestureBinding> = persistentListOf(),
    val indexedAppCount: Int = 0,
    val backupMessage: String? = null,
    val diagnostics: DiagnosticsSnapshot? = null,
    val iconCacheMb: Double = 0.0,
    val iconCacheCount: Int = 0,
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository,
    private val gestureRepository: GestureRepository,
    private val backupRepository: BackupRepository,
    private val appCatalogRepository: AppCatalogRepository,
    private val iconEngine: AetherIconEngine,
    private val performanceMonitor: PerformanceMonitor,
) : ViewModel() {

    private val backupMessageFlow = MutableStateFlow<String?>(null)
    private val diagnosticsFlow = MutableStateFlow<DiagnosticsSnapshot?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        preferencesRepository.preferences,
        gestureRepository.bindings,
        appCatalogRepository.indexedCount,
        backupMessageFlow,
        diagnosticsFlow,
    ) { prefs, gestures, count, msg, diag ->
        SettingsUiState(
            prefs = prefs,
            gestures = gestures.toImmutableList(),
            indexedAppCount = count,
            backupMessage = msg,
            diagnostics = diag,
            iconCacheMb = iconEngine.memoryByteSize() / (1024.0 * 1024.0),
            iconCacheCount = iconEngine.memoryCount(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun setThemePolarity(polarity: ThemePolarity) {
        viewModelScope.launch { preferencesRepository.setThemePolarity(polarity) }
    }

    fun setSurfaceTheme(theme: SurfaceTheme) {
        viewModelScope.launch { preferencesRepository.setSurfaceTheme(theme) }
    }

    fun setIconPackMode(mode: IconPackMode) {
        viewModelScope.launch { preferencesRepository.setIconPackMode(mode) }
    }

    fun setIconMaskShape(shape: IconMaskShape) {
        viewModelScope.launch { preferencesRepository.setIconMaskShape(shape) }
    }

    fun setWallpaper(id: String) {
        viewModelScope.launch { preferencesRepository.setWallpaper(id) }
    }

    fun setScrimAlpha(alpha: Float) {
        viewModelScope.launch { preferencesRepository.setScrimAlpha(alpha) }
    }

    fun setShowIconsOnHome(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setShowIconsOnHome(enabled) }
    }

    fun setReduceAnimations(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setReduceAnimations(enabled) }
    }

    fun setSearchHistoryBoost(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSearchHistoryBoost(enabled) }
    }

    fun setNotificationDotsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotificationDotsEnabled(enabled) }
    }

    fun setInlinePreviewsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setInlinePreviewsEnabled(enabled) }
    }

    fun setHapticGesturesEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticGesturesEnabled(enabled) }
    }

    fun cycleGestureAction(trigger: GestureTrigger, current: GestureActionType) {
        val actions = GestureActionType.entries
        val next = actions[(actions.indexOf(current) + 1) % actions.size]
        viewModelScope.launch {
            gestureRepository.updateBinding(GestureBinding(trigger = trigger, actionType = next))
        }
    }

    fun resetGestures() {
        viewModelScope.launch { gestureRepository.resetToDefaults() }
    }

    suspend fun exportBackupJson(appVersion: String): String =
        backupRepository.exportJson(appVersion)

    fun setBackupMessage(message: String?) {
        backupMessageFlow.value = message
    }

    fun importBackupBytes(bytes: ByteArray) {
        viewModelScope.launch {
            when (val res = backupRepository.importJson(bytes)) {
                is BackupCodec.DecodeResult.Success ->
                    backupMessageFlow.value = "Restored backup (schema v${res.backup.schemaVersion})."
                is BackupCodec.DecodeResult.Error ->
                    backupMessageFlow.value = res.reason
            }
        }
    }

    fun resetLauncherToDefaults() {
        viewModelScope.launch {
            backupRepository.resetToDefaults()
            appCatalogRepository.seedInitialFavoritesIfNeeded()
            backupMessageFlow.value = "Launcher reset to defaults."
        }
    }

    fun refreshDiagnostics() {
        diagnosticsFlow.value = performanceMonitor.snapshot()
    }

    fun clearIconCache() {
        iconEngine.clearAllCaches()
        refreshDiagnostics()
    }
}
