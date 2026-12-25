package app.aether.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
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

@Dao
interface AppEntryDao {
    @Query("SELECT * FROM app_entries ORDER BY normalizedLabel ASC")
    fun observeAll(): Flow<List<AppEntryEntity>>

    @Query("SELECT * FROM app_entries WHERE isPinnedHome = 1 ORDER BY homeRank ASC")
    fun observeHomeFavorites(): Flow<List<AppEntryEntity>>

    @Upsert
    suspend fun upsertAll(entries: List<AppEntryEntity>)

    @Query("DELETE FROM app_entries WHERE key IN (:keys)")
    suspend fun deleteByKeys(keys: List<String>)
}

/**
 * Primary Room database for Aether Launcher.
 * Schemas are exported to core/database/schemas for deterministic migrations.
 */
@Database(
    entities = [
        AppEntryEntity::class,
        FolderEntity::class,
        FolderItemEntity::class,
        LaunchHistoryEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AetherDatabase : RoomDatabase() {
    abstract fun appEntryDao(): AppEntryDao
}
