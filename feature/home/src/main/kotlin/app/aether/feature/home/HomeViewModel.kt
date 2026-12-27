package app.aether.feature.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aether.core.data.AppCatalogRepository
import app.aether.core.data.FolderRepository
import app.aether.core.data.GestureRepository
import app.aether.core.data.PreferencesRepository
import app.aether.core.model.AppEntry
import app.aether.core.model.FolderInfo
import app.aether.core.model.GestureActionType
import app.aether.core.model.GestureTrigger
import app.aether.core.model.LauncherPreferences
import app.aether.core.system.device.BatteryStatus
import app.aether.core.system.device.ClockTick
import app.aether.core.system.device.DeviceStatusMonitor
import app.aether.core.system.notifications.NotificationBadgeStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

@Immutable
data class HomeUiState(
    val clock: ClockTick = ClockTick(LocalTime.now(), LocalDate.now()),
    val battery: BatteryStatus = BatteryStatus(percent = 100, isCharging = false),
    val favorites: ImmutableList<AppEntry> = persistentListOf(),
    val folders: ImmutableList<FolderInfo> = persistentListOf(),
    val allApps: ImmutableList<AppEntry> = persistentListOf(),
    val notificationCounts: ImmutableMap<String, Int> = persistentMapOf(),
    val gestureActions: ImmutableMap<GestureTrigger, GestureActionType> = persistentMapOf(),
    val gestureTargets: ImmutableMap<GestureTrigger, String> = persistentMapOf(),
    val prefs: LauncherPreferences = LauncherPreferences(),
) {
    val notificationDotsEnabled: Boolean get() = prefs.notificationDotsEnabled
    val showIconsOnHome: Boolean get() = prefs.showIconsOnHome
    val hapticGesturesEnabled: Boolean get() = prefs.hapticGesturesEnabled
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val appCatalogRepository: AppCatalogRepository,
    private val folderRepository: FolderRepository,
    private val gestureRepository: GestureRepository,
    private val preferencesRepository: PreferencesRepository,
    private val deviceStatusMonitor: DeviceStatusMonitor,
) : ViewModel() {

    private val favoritesFlow = appCatalogRepository.homeFavorites
        .map { list -> list.filter { !it.isHidden }.toImmutableList() }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    private val foldersFlow = folderRepository.folders
        .map { it.toImmutableList() }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    private val visibleAppsFlow = appCatalogRepository.allApps
        .map { list -> list.filter { !it.isHidden }.toImmutableList() }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    private val notificationsFlow = NotificationBadgeStore.state
        .map { it.countsByPackage.toImmutableMap() }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    private val gesturesFlow = gestureRepository.bindings
        .map { list ->
            val actions = list.associate { it.trigger to it.actionType }.toImmutableMap()
            val targets = list.mapNotNull { b -> b.actionTarget?.let { b.trigger to it } }.toMap().toImmutableMap()
            actions to targets
        }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    private val statusFlow = combine(
        deviceStatusMonitor.observeClock(),
        deviceStatusMonitor.observeBattery(),
        notificationsFlow,
        gesturesFlow,
    ) { clock, battery, notifs, (gestures, targets) ->
        StatusBundle(clock, battery, notifs, gestures, targets)
    }

    private data class StatusBundle(
        val clock: ClockTick,
        val battery: BatteryStatus,
        val notifs: ImmutableMap<String, Int>,
        val gestures: ImmutableMap<GestureTrigger, GestureActionType>,
        val targets: ImmutableMap<GestureTrigger, String>,
    )

    val uiState: StateFlow<HomeUiState> = combine(
        statusFlow,
        favoritesFlow,
        foldersFlow,
        visibleAppsFlow,
        preferencesRepository.preferences,
    ) { status, favs, folders, all, prefs ->
        HomeUiState(
            clock = status.clock,
            battery = status.battery,
            favorites = favs,
            folders = folders,
            allApps = all,
            notificationCounts = status.notifs,
            gestureActions = status.gestures,
            gestureTargets = status.targets,
            prefs = prefs,
        )
    }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(),
        )

    fun launchApp(app: AppEntry) {
        viewModelScope.launch {
            appCatalogRepository.launchApp(app)
        }
    }

    fun launchAppByKey(appKey: String?): Boolean {
        if (appKey.isNullOrBlank()) return false
        val target = uiState.value.allApps.firstOrNull { it.key == appKey } ?: return false
        launchApp(target)
        return true
    }

    fun expandNotificationShade(): Boolean = deviceStatusMonitor.expandNotificationShade()

    fun expandQuickSettings(): Boolean = deviceStatusMonitor.expandQuickSettings()

    fun pinToHome(app: AppEntry) {
        viewModelScope.launch {
            appCatalogRepository.setHomePin(app.key, pinned = true, rank = uiState.value.favorites.size)
        }
    }

    fun unpinFromHome(app: AppEntry) {
        viewModelScope.launch {
            appCatalogRepository.setHomePin(app.key, pinned = false, rank = -1)
        }
    }

    fun renameApp(app: AppEntry, newLabel: String?) {
        viewModelScope.launch {
            appCatalogRepository.setCustomLabel(app.key, newLabel)
        }
    }

    fun hideApp(app: AppEntry) {
        viewModelScope.launch {
            appCatalogRepository.setHidden(app.key, hidden = true)
        }
    }

    fun openAppInfo(app: AppEntry) {
        appCatalogRepository.openAppInfo(app)
    }

    fun requestUninstall(app: AppEntry) {
        appCatalogRepository.requestUninstall(app)
    }

    fun persistFavoriteOrder(orderedApps: List<AppEntry>) {
        viewModelScope.launch {
            appCatalogRepository.reorderHomeFavorites(orderedApps.map { it.key })
        }
    }

    fun createFolder(title: String, initialAppKey: String? = null) {
        val clean = title.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val rank = uiState.value.folders.size
            val id = folderRepository.createFolder(clean, rank)
            if (initialAppKey != null) {
                folderRepository.addAppToFolder(id, initialAppKey, 0)
            }
        }
    }

    fun renameFolder(folderId: Long, newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            folderRepository.renameFolder(folderId, clean)
        }
    }

    fun deleteFolder(folderId: Long) {
        viewModelScope.launch {
            folderRepository.deleteFolder(folderId)
        }
    }

    fun addAppToFolder(folder: FolderInfo, appKey: String) {
        if (appKey in folder.itemKeys) return
        viewModelScope.launch {
            folderRepository.addAppToFolder(folder.id, appKey, folder.itemKeys.size)
        }
    }

    fun removeAppFromFolder(folderId: Long, appKey: String) {
        viewModelScope.launch {
            folderRepository.removeAppFromFolder(folderId, appKey)
        }
    }

    fun reorderFolderApps(folderId: Long, orderedAppKeys: List<String>) {
        viewModelScope.launch {
            folderRepository.reorderFolderApps(folderId, orderedAppKeys)
        }
    }
}
