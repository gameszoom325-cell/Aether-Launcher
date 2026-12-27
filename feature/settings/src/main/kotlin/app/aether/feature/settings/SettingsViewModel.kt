package app.aether.feature.settings

import android.graphics.Bitmap
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.aether.core.data.AppCatalogRepository
import app.aether.core.data.BackupRepository
import app.aether.core.data.GestureRepository
import app.aether.core.data.PreferencesRepository
import app.aether.core.domain.backup.BackupCodec
import app.aether.core.model.AccentPalette
import app.aether.core.model.AppFontFamily
import app.aether.core.model.AppFontWeight
import app.aether.core.model.DownloadableFontSpec
import app.aether.core.model.FontApplyScope
import app.aether.core.model.GestureActionType
import app.aether.core.model.GestureBinding
import app.aether.core.model.GestureTrigger
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.model.LauncherPreferences
import app.aether.core.model.ManagedFontRecord
import app.aether.core.model.SurfaceTheme
import app.aether.core.model.ThemePolarity
import app.aether.core.model.WallpaperApplyTarget
import app.aether.core.model.WallpaperLibraryItem
import app.aether.core.model.WallpaperPresets
import app.aether.core.model.WallpaperScaleMode
import app.aether.core.model.WallpaperScrimTone
import app.aether.core.model.WallpaperTarget
import app.aether.core.system.fonts.CustomFontStorageManager
import app.aether.core.system.fonts.FontLibraryManager
import app.aether.core.system.icons.AetherIconEngine
import app.aether.core.system.perf.DiagnosticsSnapshot
import app.aether.core.system.perf.PerformanceMonitor
import app.aether.core.system.wallpaper.WallpaperLibraryManager
import app.aether.core.system.wallpaper.WallpaperStorageManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.persistentMapOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
data class WallpaperPreviewSession(
    val target: WallpaperTarget,
    val wallpaperId: String,
    val stagedDraft: WallpaperStorageManager.StagedWallpaper? = null,
    val stagedDisplayName: String? = null,
    val libraryItem: WallpaperLibraryItem? = null,
    val libraryBitmap: Bitmap? = null,
    val isBusy: Boolean = false,
)

@Immutable
data class SettingsUiState(
    val prefs: LauncherPreferences = LauncherPreferences(),
    val gestures: ImmutableList<GestureBinding> = persistentListOf(),
    val indexedAppCount: Int = 0,
    val allApps: ImmutableList<app.aether.core.model.AppEntry> = persistentListOf(),
    val installedIconPacks: ImmutableList<app.aether.core.system.icons.InstalledIconPack> = persistentListOf(),
    val pendingBackupRestore: app.aether.core.model.AetherBackup? = null,
    val backupMessage: String? = null,
    val wallpaperMessage: String? = null,
    val fontMessage: String? = null,
    val wallpaperPreview: WallpaperPreviewSession? = null,
    val wallpaperLibrary: ImmutableList<WallpaperLibraryItem> = persistentListOf(),
    val managedFonts: ImmutableList<ManagedFontRecord> = persistentListOf(),
    val downloadingFontIds: ImmutableMap<String, Float> = persistentMapOf(),
    val downloadErrors: ImmutableMap<String, String> = persistentMapOf(),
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
    private val wallpaperStorageManager: WallpaperStorageManager,
    private val wallpaperLibraryManager: WallpaperLibraryManager,
    private val customFontStorageManager: CustomFontStorageManager,
    private val fontLibraryManager: FontLibraryManager,
    private val iconEngine: AetherIconEngine,
    private val iconPackManager: app.aether.core.system.icons.AndroidIconPackManager,
    private val performanceMonitor: PerformanceMonitor,
) : ViewModel() {

    private val backupMessageFlow = MutableStateFlow<String?>(null)
    private val pendingBackupFlow = MutableStateFlow<app.aether.core.model.AetherBackup?>(null)
    private val installedIconPacksFlow = MutableStateFlow<List<app.aether.core.system.icons.InstalledIconPack>>(emptyList())
    private val wallpaperMessageFlow = MutableStateFlow<String?>(null)
    private val fontMessageFlow = MutableStateFlow<String?>(null)
    private val wallpaperPreviewFlow = MutableStateFlow<WallpaperPreviewSession?>(null)
    private val diagnosticsFlow = MutableStateFlow<DiagnosticsSnapshot?>(null)
    private val downloadingFontIdsFlow = MutableStateFlow<Map<String, Float>>(emptyMap())
    private val downloadErrorsFlow = MutableStateFlow<Map<String, String>>(emptyMap())

    init {
        viewModelScope.launch { fontLibraryManager.ensureLoaded() }
        viewModelScope.launch { wallpaperLibraryManager.ensureLoaded() }
        refreshInstalledIconPacks()
    }

    private val fontStateFlow = combine(
        fontLibraryManager.records,
        downloadingFontIdsFlow,
        downloadErrorsFlow,
    ) { records, progress, errors -> Triple(records, progress, errors) }

    private val phase7StateFlow = combine(
        appCatalogRepository.allApps,
        installedIconPacksFlow,
        pendingBackupFlow,
    ) { apps, packs, pending -> Triple(apps, packs, pending) }

    val uiState: StateFlow<SettingsUiState> = combine(
        combine(
            preferencesRepository.preferences,
            gestureRepository.bindings,
            appCatalogRepository.indexedCount,
        ) { prefs, gestures, count -> Triple(prefs, gestures, count) },
        combine(
            backupMessageFlow,
            wallpaperMessageFlow,
            fontMessageFlow,
        ) { backupMsg, wallMsg, fontMsg -> Triple(backupMsg, wallMsg, fontMsg) },
        combine(
            wallpaperPreviewFlow,
            wallpaperLibraryManager.items,
            diagnosticsFlow,
        ) { preview, library, diag -> Triple(preview, library, diag) },
        fontStateFlow,
        phase7StateFlow,
    ) { (prefs, gestures, count), (msg, wallMsg, fontMsg), (preview, library, diag), (fonts, dlMap, errMap), (apps, packs, pending) ->
        SettingsUiState(
            prefs = prefs,
            gestures = gestures.toImmutableList(),
            indexedAppCount = count,
            allApps = apps.toImmutableList(),
            installedIconPacks = packs.toImmutableList(),
            pendingBackupRestore = pending,
            backupMessage = msg,
            wallpaperMessage = wallMsg,
            fontMessage = fontMsg,
            wallpaperPreview = preview,
            wallpaperLibrary = library.toImmutableList(),
            managedFonts = fonts.toImmutableList(),
            downloadingFontIds = dlMap.toImmutableMap(),
            downloadErrors = errMap.toImmutableMap(),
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

    fun setAccentPalette(palette: AccentPalette) {
        viewModelScope.launch { preferencesRepository.setAccentPalette(palette) }
    }

    fun setUseWallpaperAccent(enabled: Boolean) {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            if (enabled && prefs.extractedAccentArgb == null) {
                val (accent, secondary) = presetAccentColors(prefs.wallpaperId)
                preferencesRepository.setExtractedWallpaperColors(accent, secondary)
            }
            preferencesRepository.setUseWallpaperAccent(enabled)
        }
    }

    fun restoreDefaultAccent() {
        viewModelScope.launch {
            preferencesRepository.setAccentPalette(AccentPalette.AURORA_BLUE)
            preferencesRepository.setUseWallpaperAccent(false)
        }
    }

    fun setIconPackMode(mode: IconPackMode) {
        viewModelScope.launch { preferencesRepository.setIconPackMode(mode) }
    }

    fun setIconMaskShape(shape: IconMaskShape) {
        viewModelScope.launch { preferencesRepository.setIconMaskShape(shape) }
    }

    fun setIconLabelScale(scale: Float) {
        viewModelScope.launch { preferencesRepository.setIconLabelScale(scale) }
    }

    // -------------------------------------------------------------------------
    // Phase 4: Fonts & Typography
    // -------------------------------------------------------------------------

    fun setFontFamily(fontFamily: AppFontFamily) {
        viewModelScope.launch {
            preferencesRepository.setFontFamily(fontFamily)
            fontMessageFlow.value = "Applied ${fontFamily.displayName}."
        }
    }

    fun setClockFontFamily(fontFamily: AppFontFamily?) {
        viewModelScope.launch {
            preferencesRepository.setClockFontFamily(fontFamily)
            fontMessageFlow.value = if (fontFamily == null) "Clock follows global font." else "Clock font set to ${fontFamily.displayName}."
        }
    }

    fun setHeadingFontFamily(fontFamily: AppFontFamily?) {
        viewModelScope.launch {
            preferencesRepository.setHeadingFontFamily(fontFamily)
            fontMessageFlow.value = if (fontFamily == null) "Headings follow global font." else "Heading font set to ${fontFamily.displayName}."
        }
    }

    fun setUiFontFamily(fontFamily: AppFontFamily?) {
        viewModelScope.launch {
            preferencesRepository.setUiFontFamily(fontFamily)
            fontMessageFlow.value = if (fontFamily == null) "UI text follows global font." else "UI font set to ${fontFamily.displayName}."
        }
    }

    fun resetAppearanceToDefaults() {
        viewModelScope.launch {
            preferencesRepository.resetAppearanceToDefaults()
            fontMessageFlow.value = "Appearance reset to monochrome defaults."
        }
    }

    fun setFontApplyScope(scope: FontApplyScope) {
        viewModelScope.launch { preferencesRepository.setFontApplyScope(scope) }
    }

    fun setFontWeight(weight: AppFontWeight) {
        viewModelScope.launch { preferencesRepository.setFontWeight(weight) }
    }

    fun downloadFont(spec: DownloadableFontSpec) {
        if (downloadingFontIdsFlow.value.containsKey(spec.id)) return
        viewModelScope.launch {
            downloadErrorsFlow.value = downloadErrorsFlow.value - spec.id
            downloadingFontIdsFlow.value = downloadingFontIdsFlow.value + (spec.id to 0.05f)
            fontMessageFlow.value = "Downloading ${spec.displayName}…"

            fontLibraryManager.downloadFont(spec) { progress ->
                downloadingFontIdsFlow.value = downloadingFontIdsFlow.value + (spec.id to progress)
            }.onSuccess { record ->
                downloadingFontIdsFlow.value = downloadingFontIdsFlow.value - spec.id
                fontMessageFlow.value = "Downloaded ${record.displayName}. Tap to preview or apply."
            }.onFailure { err ->
                downloadingFontIdsFlow.value = downloadingFontIdsFlow.value - spec.id
                val reason = err.message ?: "Download failed. Check your connection."
                downloadErrorsFlow.value = downloadErrorsFlow.value + (spec.id to reason)
                fontMessageFlow.value = "${spec.displayName}: $reason"
            }
        }
    }

    fun importCustomFontFromUri(uri: Uri) {
        viewModelScope.launch {
            fontMessageFlow.value = "Importing font…"
            fontLibraryManager.importFontFromUri(uri)
                .onSuccess { record ->
                    preferencesRepository.setCustomFont(
                        path = record.filePath,
                        name = record.displayName,
                        version = record.addedAtMs,
                        managedId = record.id,
                    )
                    fontMessageFlow.value = "Imported \"${record.displayName}\" and applied globally."
                }
                .onFailure { error ->
                    fontMessageFlow.value = error.message ?: "Could not import font file."
                }
        }
    }

    fun applyManagedFont(record: ManagedFontRecord) {
        viewModelScope.launch {
            preferencesRepository.setCustomFont(
                path = record.filePath,
                name = record.displayName,
                version = record.addedAtMs,
                managedId = record.id,
            )
            fontMessageFlow.value = "Applied \"${record.displayName}\"."
        }
    }

    fun renameManagedFont(id: String, newName: String) {
        viewModelScope.launch {
            fontLibraryManager.renameFont(id, newName)
                .onSuccess { updated ->
                    if (uiState.value.prefs.activeManagedFontId == id) {
                        preferencesRepository.setCustomFont(
                            path = updated.filePath,
                            name = updated.displayName,
                            version = System.currentTimeMillis(),
                            managedId = updated.id,
                        )
                    }
                    fontMessageFlow.value = "Renamed font to \"${updated.displayName}\"."
                }
                .onFailure { err ->
                    fontMessageFlow.value = err.message ?: "Could not rename font."
                }
        }
    }

    fun deleteManagedFont(id: String) {
        if (uiState.value.prefs.activeManagedFontId == id) {
            fontMessageFlow.value = "Select another font before deleting the active font."
            return
        }
        viewModelScope.launch {
            fontLibraryManager.deleteFont(id)
                .onSuccess { fontMessageFlow.value = "Removed font from library." }
                .onFailure { err -> fontMessageFlow.value = err.message ?: "Could not delete font." }
        }
    }

    suspend fun loadPreviewTypeface(path: String?): Typeface? =
        fontLibraryManager.loadTypeface(path)

    fun removeCustomFont() {
        val activeId = uiState.value.prefs.activeManagedFontId
        viewModelScope.launch {
            customFontStorageManager.clearCustomFont()
            preferencesRepository.setCustomFont(null, null, 0L, null)
            if (activeId != null) fontLibraryManager.deleteFont(activeId)
            fontMessageFlow.value = "Custom font removed. Restored default font."
        }
    }

    fun resetFontToDefault() {
        viewModelScope.launch {
            preferencesRepository.setFontFamily(AppFontFamily.PLUS_JAKARTA_SANS)
            preferencesRepository.setFontApplyScope(FontApplyScope.ALL)
            preferencesRepository.setFontWeight(AppFontWeight.MEDIUM)
            fontMessageFlow.value = "Font reset to Plus Jakarta Sans · Medium."
        }
    }

    // -------------------------------------------------------------------------
    // Phase 5: Wallpaper Gallery, Library, Appearance & Dynamic Accents
    // -------------------------------------------------------------------------

    fun setDrawerSameAsHome(same: Boolean) {
        viewModelScope.launch { preferencesRepository.setDrawerSameAsHome(same) }
    }

    fun setWallpaperAppearance(
        target: WallpaperTarget,
        blurDp: Float,
        scrimAlpha: Float,
        opacity: Float,
        scrimTone: WallpaperScrimTone,
    ) {
        viewModelScope.launch {
            preferencesRepository.setWallpaperAppearance(
                target = target,
                blurDp = blurDp,
                scrimAlpha = scrimAlpha,
                opacity = opacity,
                scrimTone = scrimTone,
            )
        }
    }

    fun openWallpaperPreviewForPreset(wallpaperId: String, target: WallpaperTarget = WallpaperTarget.HOME) {
        wallpaperMessageFlow.value = null
        wallpaperPreviewFlow.value = WallpaperPreviewSession(
            target = target,
            wallpaperId = wallpaperId,
        )
    }

    fun openWallpaperPreviewForLibraryItem(
        item: WallpaperLibraryItem,
        target: WallpaperTarget = WallpaperTarget.HOME,
    ) {
        viewModelScope.launch {
            wallpaperMessageFlow.value = "Opening preview…"
            val bmp = wallpaperLibraryManager.loadFullBitmap(item.filePath)
            if (bmp == null) {
                wallpaperMessageFlow.value = "Saved wallpaper file could not be opened."
                return@launch
            }
            wallpaperMessageFlow.value = null
            wallpaperPreviewFlow.value = WallpaperPreviewSession(
                target = target,
                wallpaperId = WallpaperPresets.GALLERY,
                libraryItem = item,
                libraryBitmap = bmp,
            )
        }
    }

    fun stageGalleryWallpaperForPreview(uri: Uri, target: WallpaperTarget = WallpaperTarget.HOME) {
        viewModelScope.launch {
            wallpaperMessageFlow.value = "Opening preview…"
            val previous = wallpaperPreviewFlow.value?.stagedDraft
            if (previous != null) wallpaperStorageManager.discardDraft(previous)

            val nameHint = wallpaperLibraryManager.queryDisplayNameForUri(uri)
            wallpaperStorageManager.stageDraftFromUri(uri)
                .onSuccess { draft ->
                    wallpaperMessageFlow.value = null
                    wallpaperPreviewFlow.value = WallpaperPreviewSession(
                        target = target,
                        wallpaperId = WallpaperPresets.GALLERY,
                        stagedDraft = draft,
                        stagedDisplayName = nameHint,
                    )
                }
                .onFailure { error ->
                    wallpaperMessageFlow.value = error.message
                        ?: "Could not load selected image. Try JPG, PNG, JPEG, or WebP."
                }
        }
    }

    fun applyWallpaperPreview(
        applyTarget: WallpaperApplyTarget,
        scaleMode: WallpaperScaleMode,
        zoom: Float,
        offsetX: Float,
        offsetY: Float,
        scrimAlpha: Float,
        scrimTone: WallpaperScrimTone,
        blurDp: Float,
        opacity: Float,
        gradientVignetteEnabled: Boolean,
        textShadowEnabled: Boolean,
    ) {
        val session = wallpaperPreviewFlow.value ?: return
        if (session.isBusy) return
        viewModelScope.launch {
            wallpaperPreviewFlow.value = session.copy(isBusy = true)
            val applyBoth = applyTarget == WallpaperApplyTarget.BOTH
            val effectiveTarget = when (applyTarget) {
                WallpaperApplyTarget.HOME -> WallpaperTarget.HOME
                WallpaperApplyTarget.DRAWER -> WallpaperTarget.DRAWER
                WallpaperApplyTarget.BOTH -> WallpaperTarget.HOME
            }
            val targetName = when (applyTarget) {
                WallpaperApplyTarget.HOME -> "Home"
                WallpaperApplyTarget.DRAWER -> "App Drawer"
                WallpaperApplyTarget.BOTH -> "Home & App Drawer"
            }

            when {
                session.stagedDraft != null -> {
                    wallpaperLibraryManager.saveStagedDraftToLibrary(
                        draft = session.stagedDraft,
                        displayNameHint = session.stagedDisplayName,
                    ).onSuccess { item ->
                        preferencesRepository.applyWallpaperConfig(
                            target = effectiveTarget,
                            wallpaperId = WallpaperPresets.GALLERY,
                            customWallpaperPath = item.filePath,
                            customWallpaperVersion = item.addedAtMs,
                            scaleMode = scaleMode,
                            zoom = zoom,
                            offsetX = offsetX,
                            offsetY = offsetY,
                            scrimAlpha = scrimAlpha,
                            scrimTone = scrimTone,
                            gradientVignetteEnabled = gradientVignetteEnabled,
                            textShadowEnabled = textShadowEnabled,
                            blurDp = blurDp,
                            opacity = opacity,
                            libraryId = item.id,
                            applyBoth = applyBoth,
                            extractedAccentArgb = item.accentColorArgb,
                            extractedSecondaryArgb = item.secondaryColorArgb,
                        )
                        wallpaperPreviewFlow.value = null
                        wallpaperMessageFlow.value = "$targetName ${item.formatLabel} wallpaper saved to My Wallpapers."
                    }.onFailure { error ->
                        wallpaperPreviewFlow.value = session.copy(isBusy = false)
                        wallpaperMessageFlow.value = error.message ?: "Failed to save wallpaper."
                    }
                }
                session.libraryItem != null -> {
                    val item = wallpaperLibraryManager.markApplied(session.libraryItem.id) ?: session.libraryItem
                    preferencesRepository.applyWallpaperConfig(
                        target = effectiveTarget,
                        wallpaperId = WallpaperPresets.GALLERY,
                        customWallpaperPath = item.filePath,
                        customWallpaperVersion = item.lastAppliedAtMs.coerceAtLeast(item.addedAtMs),
                        scaleMode = scaleMode,
                        zoom = zoom,
                        offsetX = offsetX,
                        offsetY = offsetY,
                        scrimAlpha = scrimAlpha,
                        scrimTone = scrimTone,
                        gradientVignetteEnabled = gradientVignetteEnabled,
                        textShadowEnabled = textShadowEnabled,
                        blurDp = blurDp,
                        opacity = opacity,
                        libraryId = item.id,
                        applyBoth = applyBoth,
                        extractedAccentArgb = item.accentColorArgb,
                        extractedSecondaryArgb = item.secondaryColorArgb,
                    )
                    wallpaperPreviewFlow.value = null
                    wallpaperMessageFlow.value = "Applied \"${item.displayName}\" to $targetName."
                }
                else -> {
                    val currentPrefs = uiState.value.prefs
                    val isGalleryPreset = session.wallpaperId == WallpaperPresets.GALLERY
                    val existingPath = if (isGalleryPreset) {
                        if (effectiveTarget == WallpaperTarget.HOME) currentPrefs.customWallpaperPath
                        else currentPrefs.drawerCustomWallpaperPath
                    } else null
                    val existingVer = if (isGalleryPreset) {
                        if (effectiveTarget == WallpaperTarget.HOME) currentPrefs.customWallpaperVersion
                        else currentPrefs.drawerCustomWallpaperVersion
                    } else 0L
                    val existingLibId = if (isGalleryPreset) {
                        if (effectiveTarget == WallpaperTarget.HOME) currentPrefs.activeWallpaperLibraryId
                        else currentPrefs.drawerActiveWallpaperLibraryId
                    } else null
                    val (accent, secondary) = if (isGalleryPreset) {
                        currentPrefs.extractedAccentArgb to currentPrefs.extractedSecondaryArgb
                    } else {
                        presetAccentColors(session.wallpaperId)
                    }

                    preferencesRepository.applyWallpaperConfig(
                        target = effectiveTarget,
                        wallpaperId = session.wallpaperId,
                        customWallpaperPath = existingPath,
                        customWallpaperVersion = existingVer,
                        scaleMode = scaleMode,
                        zoom = zoom,
                        offsetX = offsetX,
                        offsetY = offsetY,
                        scrimAlpha = scrimAlpha,
                        scrimTone = scrimTone,
                        gradientVignetteEnabled = gradientVignetteEnabled,
                        textShadowEnabled = textShadowEnabled,
                        blurDp = blurDp,
                        opacity = opacity,
                        libraryId = existingLibId,
                        applyBoth = applyBoth,
                        extractedAccentArgb = accent,
                        extractedSecondaryArgb = secondary,
                    )
                    wallpaperPreviewFlow.value = null
                    wallpaperMessageFlow.value = "$targetName wallpaper updated."
                }
            }
        }
    }

    fun cancelWallpaperPreview() {
        val session = wallpaperPreviewFlow.value ?: return
        wallpaperPreviewFlow.value = null
        viewModelScope.launch { wallpaperStorageManager.discardDraft(session.stagedDraft) }
    }

    fun deleteLibraryWallpaper(item: WallpaperLibraryItem) {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            wallpaperLibraryManager.deleteWallpaper(item.id)
                .onSuccess {
                    preferencesRepository.removeRecentWallpaperId(item.id)
                    if (prefs.activeWallpaperLibraryId == item.id || prefs.customWallpaperPath == item.filePath) {
                        preferencesRepository.setCustomWallpaper(null, 0L, WallpaperTarget.HOME)
                        val (accent, secondary) = presetAccentColors(WallpaperPresets.DEFAULT)
                        preferencesRepository.setExtractedWallpaperColors(accent, secondary)
                    }
                    if (prefs.drawerActiveWallpaperLibraryId == item.id || prefs.drawerCustomWallpaperPath == item.filePath) {
                        preferencesRepository.setCustomWallpaper(null, 0L, WallpaperTarget.DRAWER)
                    }
                    wallpaperMessageFlow.value = "Deleted \"${item.displayName}\"."
                }
                .onFailure { err ->
                    wallpaperMessageFlow.value = err.message ?: "Could not delete wallpaper."
                }
        }
    }

    suspend fun loadWallpaperThumbnail(item: WallpaperLibraryItem): Bitmap? =
        wallpaperLibraryManager.loadThumbnail(item)

    fun removeCustomWallpaper(target: WallpaperTarget = WallpaperTarget.HOME) {
        viewModelScope.launch {
            val prefs = uiState.value.prefs
            val activeLibId = if (target == WallpaperTarget.HOME) prefs.activeWallpaperLibraryId
            else prefs.drawerActiveWallpaperLibraryId
            val slot = if (target == WallpaperTarget.HOME) WallpaperStorageManager.SLOT_HOME
            else WallpaperStorageManager.SLOT_DRAWER
            wallpaperStorageManager.clearCustomWallpaper(slot)
            preferencesRepository.setCustomWallpaper(null, 0L, target)
            if (activeLibId != null) {
                wallpaperLibraryManager.deleteWallpaper(activeLibId)
                preferencesRepository.removeRecentWallpaperId(activeLibId)
            }
            wallpaperMessageFlow.value = if (target == WallpaperTarget.HOME) {
                "Home custom wallpaper removed."
            } else {
                "App Drawer custom wallpaper removed."
            }
        }
    }

    fun resetWallpaperToDefault(target: WallpaperTarget = WallpaperTarget.HOME) {
        viewModelScope.launch {
            if (target == WallpaperTarget.HOME) {
                preferencesRepository.setWallpaper(WallpaperPresets.DEFAULT)
                val (accent, secondary) = presetAccentColors(WallpaperPresets.DEFAULT)
                preferencesRepository.setExtractedWallpaperColors(accent, secondary)
            } else {
                preferencesRepository.setDrawerSameAsHome(true)
            }
            preferencesRepository.resetWallpaperFraming(target)
            wallpaperMessageFlow.value = "Reset to default Pure OLED wallpaper."
        }
    }

    private fun presetAccentColors(wallpaperId: String): Pair<Long, Long> = when (wallpaperId) {
        WallpaperPresets.MIDNIGHT_IRIS -> 0xFFD4D4D4L to 0xFFA3A3A3L
        WallpaperPresets.ELECTRIC_HORIZON -> 0xFFE5E5E5L to 0xFFA3A3A3L
        WallpaperPresets.OBSIDIAN_RIDGE -> 0xFFD4D4D4L to 0xFF737373L
        WallpaperPresets.SOLID -> 0xFFFFFFFFL to 0xFFA3A3A3L
        else -> 0xFFFFFFFFL to 0xFFA3A3A3L
    }

    fun setGradientVignetteEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setGradientVignetteEnabled(enabled) }
    }

    fun setTextShadowEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setTextShadowEnabled(enabled) }
    }

    fun setStarParticlesEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setStarParticlesEnabled(enabled) }
    }

    fun setTwinkleEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setTwinkleEnabled(enabled) }
    }

    fun setGlowEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setGlowEffectsEnabled(enabled) }
    }

    fun setClockAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setClockAnimationsEnabled(enabled) }
    }

    fun setListAnimationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setListAnimationsEnabled(enabled) }
    }

    fun setAmbientBackgroundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setAmbientBackgroundEffectsEnabled(enabled) }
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

    fun setGesturesEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setGesturesEnabled(enabled) }
    }

    fun setAnimationIntensity(intensity: app.aether.core.model.AnimationIntensity) {
        viewModelScope.launch { preferencesRepository.setAnimationIntensity(intensity) }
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
            wallpaperStorageManager.clearCustomWallpaper(null)
            wallpaperLibraryManager.clearAll()
            customFontStorageManager.clearCustomFont()
            backupRepository.resetToDefaults()
            appCatalogRepository.seedInitialFavoritesIfNeeded()
            backupMessageFlow.value = "Launcher reset to defaults."
        }
    }

    fun setHomeClockStyle(style: app.aether.core.model.HomeClockStyle) {
        viewModelScope.launch { preferencesRepository.setHomeClockStyle(style) }
    }

    fun setHomeLayoutMode(mode: app.aether.core.model.HomeLayoutMode) {
        viewModelScope.launch { preferencesRepository.setHomeLayoutMode(mode) }
    }

    fun setHomeGridColumns(columns: Int) {
        viewModelScope.launch { preferencesRepository.setHomeGridColumns(columns) }
    }

    fun setHomeIconSizeDp(sizeDp: Int) {
        viewModelScope.launch { preferencesRepository.setHomeIconSizeDp(sizeDp) }
    }

    fun setHomeRowSpacingDp(spacingDp: Int) {
        viewModelScope.launch { preferencesRepository.setHomeRowSpacingDp(spacingDp) }
    }

    fun setHomeShowLabels(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setHomeShowLabels(show) }
    }

    fun setDrawerLayoutMode(mode: app.aether.core.model.DrawerLayoutMode) {
        viewModelScope.launch { preferencesRepository.setDrawerLayoutMode(mode) }
    }

    fun setDrawerGridColumns(columns: Int) {
        viewModelScope.launch { preferencesRepository.setDrawerGridColumns(columns) }
    }

    fun setDrawerIconSizeDp(sizeDp: Int) {
        viewModelScope.launch { preferencesRepository.setDrawerIconSizeDp(sizeDp) }
    }

    fun setDrawerSortMode(mode: app.aether.core.model.DrawerSortMode) {
        viewModelScope.launch { preferencesRepository.setDrawerSortMode(mode) }
    }

    fun setDrawerShowLabels(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setDrawerShowLabels(show) }
    }

    fun setDrawerShowRecentSection(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setDrawerShowRecentSection(show) }
    }

    fun setDrawerShowFavoritesSection(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setDrawerShowFavoritesSection(show) }
    }

    fun setFolderStyle(style: app.aether.core.model.FolderStyle) {
        viewModelScope.launch { preferencesRepository.setFolderStyle(style) }
    }

    fun setFolderIconPreviewMode(mode: app.aether.core.model.FolderIconPreviewMode) {
        viewModelScope.launch { preferencesRepository.setFolderIconPreviewMode(mode) }
    }

    fun setHomeClockScale(scale: Float) {
        viewModelScope.launch { preferencesRepository.setHomeClockScale(scale) }
    }

    fun setHomeDateFormat(format: app.aether.core.model.HomeDateFormat) {
        viewModelScope.launch { preferencesRepository.setHomeDateFormat(format) }
    }

    fun setHomeWidgetPosition(position: app.aether.core.model.HomeWidgetPosition) {
        viewModelScope.launch { preferencesRepository.setHomeWidgetPosition(position) }
    }

    // Phase 7: Real Android Icon Packs & Per-App Overrides
    fun refreshInstalledIconPacks() {
        viewModelScope.launch(Dispatchers.IO) {
            installedIconPacksFlow.value = iconPackManager.discoverInstalledIconPacks()
        }
    }

    fun setIconPackPackage(packageName: String?) {
        viewModelScope.launch {
            preferencesRepository.setIconPackPackage(packageName)
            iconEngine.clearAllCaches()
        }
    }

    fun setIconOverride(appKey: String, drawableKey: String?) {
        viewModelScope.launch {
            preferencesRepository.setIconOverride(appKey, drawableKey)
            iconEngine.clearAllCaches()
        }
    }

    fun clearAllIconOverrides() {
        viewModelScope.launch {
            preferencesRepository.clearAllIconOverrides()
            preferencesRepository.setIconPackPackage(null)
            iconEngine.clearAllCaches()
        }
    }

    suspend fun loadIconPackPreviews(packPackage: String, maxCount: Int = 5): List<Bitmap> =
        iconPackManager.loadPreviewBitmaps(packPackage, maxCount)

    suspend fun loadIconPackDrawables(packPackage: String, limit: Int = 60): List<Pair<String, Bitmap>> =
        iconPackManager.loadSelectableDrawables(packPackage, limit)

    // Phase 7: Explicit Gesture Action & Target App Binding
    fun setGestureBinding(trigger: GestureTrigger, action: GestureActionType, targetAppKey: String? = null) {
        viewModelScope.launch {
            gestureRepository.updateBinding(GestureBinding(trigger, action, targetAppKey))
        }
    }

    // Phase 7: App Management (Hide / Restore / Pin / Custom Labels)
    fun setAppHidden(appKey: String, hidden: Boolean) {
        viewModelScope.launch { appCatalogRepository.setHidden(appKey, hidden) }
    }

    fun restoreAllHiddenApps() {
        viewModelScope.launch {
            uiState.value.allApps.filter { it.isHidden }.forEach { app ->
                appCatalogRepository.setHidden(app.key, false)
            }
        }
    }

    fun setAppHomePin(appKey: String, pinned: Boolean) {
        viewModelScope.launch {
            val rank = if (pinned) uiState.value.allApps.count { it.isPinnedHome } else -1
            appCatalogRepository.setHomePin(appKey, pinned, rank)
        }
    }

    fun setAppDrawerPin(appKey: String, pinned: Boolean) {
        viewModelScope.launch {
            val rank = if (pinned) uiState.value.allApps.count { it.isPinnedDrawer } else -1
            appCatalogRepository.setDrawerPin(appKey, pinned, rank)
        }
    }

    fun moveHomeFavorite(appKey: String, delta: Int) {
        val current = uiState.value.allApps
            .filter { it.isPinnedHome && !it.isHidden }
            .sortedWith(compareBy<app.aether.core.model.AppEntry> { it.homeRank }.thenBy { it.displayLabel.lowercase() })
            .map { it.key }
            .toMutableList()
        val idx = current.indexOf(appKey)
        val target = idx + delta
        if (idx < 0 || target !in current.indices) return
        val moved = current.removeAt(idx)
        current.add(target, moved)
        viewModelScope.launch { appCatalogRepository.reorderHomeFavorites(current) }
    }

    fun moveDrawerFavorite(appKey: String, delta: Int) {
        val current = uiState.value.allApps
            .filter { it.isPinnedDrawer && !it.isHidden }
            .sortedWith(compareBy<app.aether.core.model.AppEntry> { it.drawerRank }.thenBy { it.displayLabel.lowercase() })
            .map { it.key }
            .toMutableList()
        val idx = current.indexOf(appKey)
        val target = idx + delta
        if (idx < 0 || target !in current.indices) return
        val moved = current.removeAt(idx)
        current.add(target, moved)
        viewModelScope.launch { appCatalogRepository.reorderDrawerFavorites(current) }
    }

    fun setDrawerLabelScale(scale: Float) {
        viewModelScope.launch { preferencesRepository.setDrawerLabelScale(scale) }
    }

    fun setDrawerSectionSpacingDp(spacingDp: Int) {
        viewModelScope.launch { preferencesRepository.setDrawerSectionSpacingDp(spacingDp) }
    }

    fun setDrawerShowCategories(show: Boolean) {
        viewModelScope.launch { preferencesRepository.setDrawerShowCategories(show) }
    }

    fun moveCustomDrawerApp(appKey: String, delta: Int) {
        val saved = uiState.value.prefs.drawerCustomOrder
        val rankMap = saved.withIndex().associate { (i, k) -> k to i }
        val current = uiState.value.allApps
            .filter { !it.isHidden }
            .sortedWith(
                compareBy<app.aether.core.model.AppEntry> { rankMap[it.key] ?: Int.MAX_VALUE }
                    .thenBy { it.displayLabel.lowercase() },
            )
            .map { it.key }
            .toMutableList()
        val idx = current.indexOf(appKey)
        val target = idx + delta
        if (idx < 0 || target !in current.indices) return
        val moved = current.removeAt(idx)
        current.add(target, moved)
        viewModelScope.launch { preferencesRepository.setDrawerCustomOrder(current) }
    }

    fun resetDrawerCustomOrder() {
        viewModelScope.launch { preferencesRepository.setDrawerCustomOrder(emptyList()) }
    }

    fun openAppInfo(app: app.aether.core.model.AppEntry) = appCatalogRepository.openAppInfo(app)

    fun requestUninstall(app: app.aether.core.model.AppEntry) = appCatalogRepository.requestUninstall(app)

    fun renameAppLabel(appKey: String, customLabel: String?) {
        viewModelScope.launch { appCatalogRepository.setCustomLabel(appKey, customLabel) }
    }

    // Phase 7: Safe Backup Import Preview + User Confirmation (NEVER overwrites blindly)
    fun previewBackupBytes(bytes: ByteArray) {
        viewModelScope.launch {
            when (val res = backupRepository.validateBackup(bytes)) {
                is BackupCodec.DecodeResult.Success -> {
                    pendingBackupFlow.value = res.backup
                    backupMessageFlow.value = null
                }
                is BackupCodec.DecodeResult.Error -> {
                    pendingBackupFlow.value = null
                    backupMessageFlow.value = res.reason
                }
            }
        }
    }

    fun confirmBackupRestore() {
        val pending = pendingBackupFlow.value ?: return
        pendingBackupFlow.value = null
        viewModelScope.launch {
            backupRepository.applyValidatedBackup(pending)
            iconEngine.clearAllCaches()
            backupMessageFlow.value = "Restored backup v${pending.schemaVersion} (${pending.folders.size} folders, ${pending.appCustomizations.size} customized apps)."
        }
    }

    fun dismissPendingBackup() {
        pendingBackupFlow.value = null
        backupMessageFlow.value = "Backup import cancelled. Existing settings were kept."
    }

    fun clearSearchHistory() {
        viewModelScope.launch { preferencesRepository.clearSearchHistory() }
    }

    fun refreshDiagnostics() {
        viewModelScope.launch(Dispatchers.Default) {
            diagnosticsFlow.value = performanceMonitor.snapshot()
        }
    }

    fun clearIconCache() {
        viewModelScope.launch(Dispatchers.IO) {
            iconEngine.clearAllCaches()
            diagnosticsFlow.value = performanceMonitor.snapshot()
        }
    }
}
