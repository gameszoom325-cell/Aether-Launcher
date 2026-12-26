package app.aether.core.data

import androidx.room.withTransaction
import app.aether.core.database.AetherDatabase
import app.aether.core.database.FolderEntity
import app.aether.core.database.FolderItemEntity
import app.aether.core.domain.backup.BackupCodec
import app.aether.core.model.AetherBackup
import app.aether.core.model.BackupAppCustomization
import app.aether.core.model.BackupFolder
import app.aether.core.model.LauncherPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Versioned JSON backup/restore repository.
 * Checkpoints WAL before export and applies restores atomically in one Room transaction.
 * Never exports app binaries, icons, or temporary cache files.
 */
@Singleton
class BackupRepository @Inject constructor(
    private val database: AetherDatabase,
    private val preferencesRepository: PreferencesRepository,
) {
    suspend fun exportJson(appVersion: String): String = withContext(Dispatchers.IO) {
        database.checkpointWal()

        val prefs = preferencesRepository.getSnapshot()
        val apps = database.appEntryDao().getAllSnapshot()
        val customizations = apps
            .filter {
                it.isPinnedHome || it.isPinnedDrawer || it.isHidden || it.customLabel != null
            }
            .map {
                BackupAppCustomization(
                    key = it.key,
                    customLabel = it.customLabel,
                    isPinnedHome = it.isPinnedHome,
                    homeRank = it.homeRank,
                    isPinnedDrawer = it.isPinnedDrawer,
                    drawerRank = it.drawerRank,
                    isHidden = it.isHidden,
                )
            }

        val folders = database.folderDao().getFoldersSnapshot().map { rel ->
            BackupFolder(
                title = rel.folder.title,
                homeRank = rel.folder.homeRank,
                itemKeys = rel.items.sortedBy { it.rank }.map { it.appKey },
            )
        }

        val gestures = database.gestureBindingDao().getAllSnapshot().mapNotNull { it.toModel() }

        val backup = AetherBackup(
            schemaVersion = AetherBackup.CURRENT_SCHEMA_VERSION,
            appVersion = appVersion,
            exportedAtIso = Instant.now().toString(),
            preferences = prefs,
            appCustomizations = customizations,
            folders = folders,
            gestures = gestures,
        )
        BackupCodec.encode(backup)
    }

    suspend fun validateBackup(rawBytes: ByteArray): BackupCodec.DecodeResult =
        withContext(Dispatchers.IO) {
            BackupCodec.decode(rawBytes)
        }

    suspend fun applyValidatedBackup(backup: AetherBackup) =
        withContext(Dispatchers.IO) {
            applyBackup(backup)
        }

    suspend fun importJson(rawBytes: ByteArray): BackupCodec.DecodeResult =
        withContext(Dispatchers.IO) {
            val decoded = BackupCodec.decode(rawBytes)
            if (decoded is BackupCodec.DecodeResult.Success) {
                applyBackup(decoded.backup)
            }
            decoded
        }

    suspend fun resetToDefaults() = withContext(Dispatchers.IO) {
        database.withTransaction {
            database.appEntryDao().clearCustomizations()
            database.folderDao().deleteAllFolderItems()
            database.folderDao().deleteAllFolders()
            database.gestureBindingDao().clearAll()
            database.launchHistoryDao().clearAll()
        }
        preferencesRepository.replaceAll(LauncherPreferences(onboardingCompleted = true))
    }

    private suspend fun applyBackup(backup: AetherBackup) {
        database.withTransaction {
            val appDao = database.appEntryDao()
            val folderDao = database.folderDao()
            val gestureDao = database.gestureBindingDao()

            val existingKeys = appDao.getAllSnapshot().map { it.key }.toSet()
            appDao.clearCustomizations()

            for (cust in backup.appCustomizations) {
                if (cust.key !in existingKeys) continue
                appDao.updateHomePin(cust.key, cust.isPinnedHome, cust.homeRank)
                appDao.updateDrawerPin(cust.key, cust.isPinnedDrawer, cust.drawerRank)
                appDao.updateHidden(cust.key, cust.isHidden)
                appDao.updateCustomLabel(cust.key, cust.customLabel)
            }

            folderDao.deleteAllFolderItems()
            folderDao.deleteAllFolders()
            val now = System.currentTimeMillis()
            for (folder in backup.folders) {
                val id = folderDao.upsertFolder(
                    FolderEntity(title = folder.title, homeRank = folder.homeRank, createdAtMs = now),
                )
                val items = folder.itemKeys
                    .filter { it in existingKeys }
                    .mapIndexed { idx, appKey -> FolderItemEntity(id, appKey, idx) }
                if (items.isNotEmpty()) {
                    folderDao.upsertFolderItems(items)
                }
            }

            if (backup.gestures.isNotEmpty()) {
                gestureDao.clearAll()
                gestureDao.upsertAll(backup.gestures.map { it.toEntity() })
            }
        }
        preferencesRepository.replaceAll(backup.preferences)
    }
}
