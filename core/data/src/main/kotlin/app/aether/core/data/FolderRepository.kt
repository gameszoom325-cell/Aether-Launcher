package app.aether.core.data

import androidx.room.withTransaction
import app.aether.core.database.AetherDatabase
import app.aether.core.database.FolderDao
import app.aether.core.database.FolderEntity
import app.aether.core.database.FolderItemEntity
import app.aether.core.model.FolderInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FolderRepository @Inject constructor(
    private val database: AetherDatabase,
    private val folderDao: FolderDao,
) {
    val folders: Flow<List<FolderInfo>> = folderDao.observeFoldersWithItems()
        .map { relations ->
            relations.map { rel ->
                rel.folder.toModel(
                    rel.items.sortedBy { it.rank }.map { it.appKey }.distinct(),
                )
            }
        }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    suspend fun createFolder(title: String, homeRank: Int): Long = withContext(Dispatchers.IO) {
        val clean = title.trim()
        require(clean.isNotEmpty()) { "Folder title must not be blank" }
        folderDao.upsertFolder(
            FolderEntity(
                title = clean,
                homeRank = homeRank,
                createdAtMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun renameFolder(folderId: Long, title: String) = withContext(Dispatchers.IO) {
        val clean = title.trim()
        if (clean.isEmpty()) return@withContext
        folderDao.renameFolder(folderId, clean)
    }

    suspend fun deleteFolder(folderId: Long) = withContext(Dispatchers.IO) {
        folderDao.deleteFolder(folderId)
    }

    suspend fun addAppToFolder(folderId: Long, appKey: String, rank: Int) =
        withContext(Dispatchers.IO) {
            if (appKey.isBlank()) return@withContext
            folderDao.upsertFolderItems(listOf(FolderItemEntity(folderId, appKey, rank)))
        }

    suspend fun removeAppFromFolder(folderId: Long, appKey: String) =
        withContext(Dispatchers.IO) {
            folderDao.deleteFolderItem(folderId, appKey)
        }

    suspend fun reorderFolderApps(folderId: Long, orderedAppKeys: List<String>) =
        withContext(Dispatchers.IO) {
            val cleanKeys = orderedAppKeys.filter { it.isNotBlank() }.distinct()
            val items = cleanKeys.mapIndexed { idx, appKey ->
                FolderItemEntity(folderId = folderId, appKey = appKey, rank = idx)
            }
            database.withTransaction {
                folderDao.deleteFolderItems(folderId)
                if (items.isNotEmpty()) {
                    folderDao.upsertFolderItems(items)
                }
            }
        }
}
