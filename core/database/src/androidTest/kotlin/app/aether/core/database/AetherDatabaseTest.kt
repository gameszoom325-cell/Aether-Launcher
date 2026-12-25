package app.aether.core.database

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AetherDatabaseTest {
    private lateinit var db: AetherDatabase

    @get:Rule
    val migrationHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AetherDatabase::class.java,
    )

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AetherDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun appFavoritesHiddenAndOrderingWork() = runTest {
        val dao = db.appEntryDao()
        dao.upsertAll(
            listOf(
                AppEntryEntity("a/.M#0", "a", ".M", 0L, "Alpha", "alpha", isPinnedHome = true, homeRank = 1),
                AppEntryEntity("b/.M#0", "b", ".M", 0L, "Beta", "beta", isPinnedHome = true, homeRank = 0),
                AppEntryEntity("c/.M#0", "c", ".M", 0L, "Gamma", "gamma", isHidden = true),
            ),
        )
        val favs = dao.observeHomeFavorites().first()
        assertEquals(listOf("Beta", "Alpha"), favs.map { it.label })

        val hidden = dao.observeHidden().first()
        assertEquals(listOf("Gamma"), hidden.map { it.label })
    }

    @Test
    fun folderForeignKeyCascadeDeletesItems() = runTest {
        val appDao = db.appEntryDao()
        val folderDao = db.folderDao()
        appDao.upsertAll(
            listOf(AppEntryEntity("termux/.M#0", "termux", ".M", 0L, "Termux", "termux")),
        )
        val folderId = folderDao.upsertFolder(FolderEntity(title = "Dev Tools", homeRank = 0, createdAtMs = 1L))
        folderDao.upsertFolderItems(listOf(FolderItemEntity(folderId, "termux/.M#0", 0)))

        val before = folderDao.getFoldersSnapshot()
        assertEquals(1, before.first().items.size)

        folderDao.deleteFolder(folderId)
        assertTrue(folderDao.getFoldersSnapshot().isEmpty())
    }

    @Test
    fun launchHistoryAggregatesAndPrunes() = runTest {
        val historyDao = db.launchHistoryDao()
        historyDao.insert(LaunchHistoryEntity(appKey = "a/.M#0", queryText = "al", launchedAtMs = 100L))
        historyDao.insert(LaunchHistoryEntity(appKey = "a/.M#0", queryText = "a", launchedAtMs = 500L))
        historyDao.insert(LaunchHistoryEntity(appKey = "old/.M#0", queryText = "o", launchedAtMs = 10L))

        val deleted = historyDao.pruneOlderThan(cutoffMs = 50L)
        assertEquals(1, deleted)

        val stats = historyDao.getAggregatedStats()
        assertEquals(1, stats.size)
        assertEquals("a/.M#0", stats.first().appKey)
        assertEquals(2, stats.first().launchCount)
        assertEquals(500L, stats.first().lastLaunchedMs)
    }

    @Test
    fun migration1To2CreatesGestureBindingsTable() {
        val legacyDb = migrationHelper.createDatabase("migration-test.db", 1)
        legacyDb.close()
        val migrated = migrationHelper.runMigrationsAndValidate(
            "migration-test.db",
            2,
            true,
            AetherDatabase.MIGRATION_1_2,
        )
        migrated.close()
    }
}
