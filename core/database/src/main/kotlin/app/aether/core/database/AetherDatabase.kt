package app.aether.core.database

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Relation
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteQuery
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "app_entries")
data class AppEntryEntity(
    @PrimaryKey val key: String,
    val packageName: String,
    val activityName: String,
    val userSerial: Long,
    val label: String,
    val normalizedLabel: String,
    val customLabel: String? = null,
    val isPinnedHome: Boolean = false,
    val homeRank: Int = -1,
    val isPinnedDrawer: Boolean = false,
    val drawerRank: Int = -1,
    val isHidden: Boolean = false,
    val isWorkProfile: Boolean = false,
    val lastUpdatedMs: Long = 0L,
)

@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val homeRank: Int,
    val createdAtMs: Long,
)

@Entity(
    tableName = "folder_items",
    primaryKeys = ["folderId", "appKey"],
    foreignKeys = [
        ForeignKey(
            entity = FolderEntity::class,
            parentColumns = ["id"],
            childColumns = ["folderId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = AppEntryEntity::class,
            parentColumns = ["key"],
            childColumns = ["appKey"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("folderId"), Index("appKey")],
)
data class FolderItemEntity(
    val folderId: Long,
    val appKey: String,
    val rank: Int,
)

@Entity(
    tableName = "launch_history",
    indices = [Index("appKey"), Index("launchedAtMs")],
)
data class LaunchHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val appKey: String,
    val queryText: String,
    val launchedAtMs: Long,
)

@Entity(tableName = "gesture_bindings")
data class GestureBindingEntity(
    @PrimaryKey val trigger: String,
    val actionType: String,
    val actionTarget: String? = null,
)

data class FolderWithItemsRelation(
    @Embedded val folder: FolderEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "folderId",
    )
    val items: List<FolderItemEntity>,
)

data class AggregatedLaunchStatRow(
    val appKey: String,
    val launchCount: Int,
    val lastLaunchedMs: Long,
)

@Dao
interface AppEntryDao {
    @Query("SELECT * FROM app_entries ORDER BY normalizedLabel ASC")
    fun observeAll(): Flow<List<AppEntryEntity>>

    @Query("SELECT * FROM app_entries WHERE isPinnedHome = 1 ORDER BY homeRank ASC, normalizedLabel ASC")
    fun observeHomeFavorites(): Flow<List<AppEntryEntity>>

    @Query("SELECT * FROM app_entries WHERE isPinnedDrawer = 1 ORDER BY drawerRank ASC, normalizedLabel ASC")
    fun observeDrawerPinned(): Flow<List<AppEntryEntity>>

    @Query("SELECT * FROM app_entries WHERE isHidden = 1 ORDER BY normalizedLabel ASC")
    fun observeHidden(): Flow<List<AppEntryEntity>>

    @Query("SELECT * FROM app_entries")
    suspend fun getAllSnapshot(): List<AppEntryEntity>

    @Upsert
    suspend fun upsertAll(entries: List<AppEntryEntity>)

    @Query("UPDATE app_entries SET isPinnedHome = :pinned, homeRank = :rank WHERE `key` = :key")
    suspend fun updateHomePin(key: String, pinned: Boolean, rank: Int)

    @Query("UPDATE app_entries SET isPinnedDrawer = :pinned, drawerRank = :rank WHERE `key` = :key")
    suspend fun updateDrawerPin(key: String, pinned: Boolean, rank: Int)

    @Query("UPDATE app_entries SET isHidden = :hidden WHERE `key` = :key")
    suspend fun updateHidden(key: String, hidden: Boolean)

    @Query("UPDATE app_entries SET customLabel = :customLabel WHERE `key` = :key")
    suspend fun updateCustomLabel(key: String, customLabel: String?)

    @Query("UPDATE app_entries SET isPinnedHome = 0, homeRank = -1, isPinnedDrawer = 0, drawerRank = -1, isHidden = 0, customLabel = NULL")
    suspend fun clearCustomizations()

    @Query("DELETE FROM app_entries WHERE `key` IN (:keys)")
    suspend fun deleteByKeys(keys: List<String>)
}

@Dao
interface FolderDao {
    @Transaction
    @Query("SELECT * FROM folders ORDER BY homeRank ASC")
    fun observeFoldersWithItems(): Flow<List<FolderWithItemsRelation>>

    @Transaction
    @Query("SELECT * FROM folders ORDER BY homeRank ASC")
    suspend fun getFoldersSnapshot(): List<FolderWithItemsRelation>

    @Upsert
    suspend fun upsertFolder(folder: FolderEntity): Long

    @Query("UPDATE folders SET title = :title WHERE id = :folderId")
    suspend fun renameFolder(folderId: Long, title: String)

    @Query("DELETE FROM folders WHERE id = :folderId")
    suspend fun deleteFolder(folderId: Long)

    @Query("DELETE FROM folders")
    suspend fun deleteAllFolders()

    @Upsert
    suspend fun upsertFolderItems(items: List<FolderItemEntity>)

    @Query("DELETE FROM folder_items WHERE folderId = :folderId AND appKey = :appKey")
    suspend fun deleteFolderItem(folderId: Long, appKey: String)

    @Query("DELETE FROM folder_items WHERE folderId = :folderId")
    suspend fun deleteFolderItems(folderId: Long)

    @Query("DELETE FROM folder_items")
    suspend fun deleteAllFolderItems()
}

@Dao
interface LaunchHistoryDao {
    @Upsert
    suspend fun insert(entry: LaunchHistoryEntity)

    @Query(
        """
        SELECT appKey, COUNT(*) AS launchCount, MAX(launchedAtMs) AS lastLaunchedMs
        FROM launch_history
        GROUP BY appKey
        """,
    )
    suspend fun getAggregatedStats(): List<AggregatedLaunchStatRow>

    @Query(
        """
        SELECT appKey, COUNT(*) AS launchCount, MAX(launchedAtMs) AS lastLaunchedMs
        FROM launch_history
        GROUP BY appKey
        """,
    )
    fun observeAggregatedStats(): Flow<List<AggregatedLaunchStatRow>>

    @Query("SELECT * FROM launch_history GROUP BY appKey ORDER BY MAX(launchedAtMs) DESC LIMIT :limit")
    fun observeRecentAppKeys(limit: Int): Flow<List<LaunchHistoryEntity>>

    @Query("DELETE FROM launch_history WHERE launchedAtMs < :cutoffMs")
    suspend fun pruneOlderThan(cutoffMs: Long): Int

    @Query("DELETE FROM launch_history")
    suspend fun clearAll()
}

@Dao
interface GestureBindingDao {
    @Query("SELECT * FROM gesture_bindings")
    fun observeAll(): Flow<List<GestureBindingEntity>>

    @Query("SELECT * FROM gesture_bindings")
    suspend fun getAllSnapshot(): List<GestureBindingEntity>

    @Upsert
    suspend fun upsertAll(bindings: List<GestureBindingEntity>)

    @Query("DELETE FROM gesture_bindings")
    suspend fun clearAll()
}

@Dao
interface MaintenanceDao {
    @RawQuery
    suspend fun checkpoint(supportSQLiteQuery: SupportSQLiteQuery): Int
}

/**
 * Primary Room database for Aether Launcher.
 * Strictly stores structured metadata only — NEVER icons, bitmaps, or temp caches.
 */
@Database(
    entities = [
        AppEntryEntity::class,
        FolderEntity::class,
        FolderItemEntity::class,
        LaunchHistoryEntity::class,
        GestureBindingEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class AetherDatabase : RoomDatabase() {
    abstract fun appEntryDao(): AppEntryDao
    abstract fun folderDao(): FolderDao
    abstract fun launchHistoryDao(): LaunchHistoryDao
    abstract fun gestureBindingDao(): GestureBindingDao
    abstract fun maintenanceDao(): MaintenanceDao

    suspend fun checkpointWal() {
        maintenanceDao().checkpoint(SimpleSQLiteQuery("PRAGMA wal_checkpoint(FULL)"))
    }

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `gesture_bindings` (
                        `trigger` TEXT NOT NULL,
                        `actionType` TEXT NOT NULL,
                        `actionTarget` TEXT,
                        PRIMARY KEY(`trigger`)
                    )
                    """.trimIndent(),
                )
            }
        }
    }
}
