package app.aether.feature.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aether.core.data.AppCatalogRepository
import app.aether.core.data.FolderRepository
import app.aether.core.data.PreferencesRepository
import app.aether.core.model.AppEntry
import app.aether.core.model.FolderInfo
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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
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
    val notificationDotsEnabled: Boolean = true,
    val wallpaperId: String = "obsidian_ridge",
    val scrimAlpha: Float = 0.75f,
    val showIconsOnHome: Boolean = true,
    val hapticGesturesEnabled: Boolean = true,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val appCatalogRepository: AppCatalogRepository,
    private val folderRepository: FolderRepository,
    private val preferencesRepository: PreferencesRepository,
    private val deviceStatusMonitor: DeviceStatusMonitor,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        combine(
            deviceStatusMonitor.observeClock(),
            deviceStatusMonitor.observeBattery(),
            NotificationBadgeStore.state,
        ) { clock, battery, notifs -> Triple(clock, battery, notifs) },
        appCatalogRepository.homeFavorites,
        folderRepository.folders,
        appCatalogRepository.allApps,
        preferencesRepository.preferences,
    ) { (clock, battery, notifs), favs, folders, all, prefs ->
        HomeUiState(
            clock = clock,
            battery = battery,
            favorites = favs.filter { !it.isHidden }.toImmutableList(),
            folders = folders.toImmutableList(),
            allApps = all.filter { !it.isHidden }.toImmutableList(),
            notificationCounts = notifs.countsByPackage.toImmutableMap(),
            notificationDotsEnabled = prefs.notificationDotsEnabled,
            wallpaperId = prefs.wallpaperId,
            scrimAlpha = prefs.scrimAlpha,
            showIconsOnHome = prefs.showIconsOnHome,
            hapticGesturesEnabled = prefs.hapticGesturesEnabled,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun launchApp(app: AppEntry) {
        viewModelScope.launch {
            appCatalogRepository.launchApp(app)
        }
    }

    fun expandNotificationShade() {
        deviceStatusMonitor.expandNotificationShade()
    }

    fun unpinFromHome(app: AppEntry) {
        viewModelScope.launch {
            appCatalogRepository.setHomePin(app.key, pinned = false, rank = -1)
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
}
