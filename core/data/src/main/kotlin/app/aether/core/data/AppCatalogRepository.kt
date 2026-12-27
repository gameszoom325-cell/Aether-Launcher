package app.aether.core.data

import android.graphics.Rect
import androidx.room.withTransaction
import app.aether.core.data.di.ApplicationScope
import app.aether.core.database.AetherDatabase
import app.aether.core.database.AppEntryDao
import app.aether.core.database.LaunchHistoryDao
import app.aether.core.database.LaunchHistoryEntity
import app.aether.core.domain.apps.AppIndexDiff
import app.aether.core.domain.search.FuzzySearchEngine
import app.aether.core.model.AppEntry
import app.aether.core.model.AppUsageStat
import app.aether.core.model.SearchResult
import app.aether.core.system.apps.AppDiscoverySource
import app.aether.core.system.apps.PackageChangeEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for installed apps, incremental OS delta syncing,
 * launch history ranking stats, and in-memory KISS-inspired fuzzy search.
 */
@Singleton
class AppCatalogRepository @Inject constructor(
    private val database: AetherDatabase,
    private val appEntryDao: AppEntryDao,
    private val launchHistoryDao: LaunchHistoryDao,
    private val discoverySource: AppDiscoverySource,
    @ApplicationScope private val appScope: CoroutineScope,
) {
    private val searchEngine = FuzzySearchEngine()
    private val syncMutex = Mutex()
    private val initialized = AtomicBoolean(false)

    private val _searchIndex = MutableStateFlow<List<FuzzySearchEngine.IndexedApp>>(emptyList())
    private val _indexedCount = MutableStateFlow(0)
    val indexedCount: StateFlow<Int> = _indexedCount.asStateFlow()

    @Volatile
    private var usageStatsCache: Map<String, AppUsageStat> = emptyMap()

    // Single shared Room mapping off the main thread (eliminates 4x duplicate row-to-model mapping).
    val allApps: Flow<List<AppEntry>> = appEntryDao.observeAll()
        .map { rows -> rows.map { it.toModel() } }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()
        .shareIn(
            scope = appScope,
            started = SharingStarted.WhileSubscribed(5_000),
            replay = 1,
        )

    val homeFavorites: Flow<List<AppEntry>> = appEntryDao.observeHomeFavorites()
        .map { rows -> rows.map { it.toModel() } }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    val drawerPinned: Flow<List<AppEntry>> = appEntryDao.observeDrawerPinned()
        .map { rows -> rows.map { it.toModel() } }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    val hiddenApps: Flow<List<AppEntry>> = appEntryDao.observeHidden()
        .map { rows -> rows.map { it.toModel() } }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    val recentApps: Flow<List<AppEntry>> = combine(
        launchHistoryDao.observeRecentAppKeys(limit = 8),
        allApps,
    ) { recentRows, apps ->
        val byKey = apps.associateBy { it.key }
        recentRows.mapNotNull { row ->
            byKey[row.appKey]?.takeIf { !it.isHidden }
        }.take(4)
    }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    val usageStats: Flow<Map<String, AppUsageStat>> = launchHistoryDao.observeAggregatedStats()
        .map { rows ->
            rows.associate { row ->
                row.appKey to AppUsageStat(
                    appKey = row.appKey,
                    launchCount = row.launchCount,
                    lastLaunchedMs = row.lastLaunchedMs,
                )
            }
        }
        .flowOn(Dispatchers.Default)
        .distinctUntilChanged()

    suspend fun reorderHomeFavorites(orderedKeys: List<String>) {
        withContext(Dispatchers.IO) {
            val clean = orderedKeys.filter { it.isNotBlank() }.distinct()
            database.withTransaction {
                clean.forEachIndexed { index, key ->
                    appEntryDao.updateHomePin(key, pinned = true, rank = index)
                }
            }
        }
    }

    suspend fun reorderDrawerFavorites(orderedKeys: List<String>) {
        withContext(Dispatchers.IO) {
            val clean = orderedKeys.filter { it.isNotBlank() }.distinct()
            database.withTransaction {
                clean.forEachIndexed { index, key ->
                    appEntryDao.updateDrawerPin(key, pinned = true, rank = index)
                }
            }
        }
    }

    /**
     * Intentionally a no-op: Aether never auto-populates the Home screen with installed apps.
     * Users manually add, arrange, and remove Home shortcuts via Edit Home Screen / Add App,
     * while all installed apps remain accessible in the App Drawer.
     * Existing user-pinned Home layouts persisted in Room are always preserved.
     */
    suspend fun seedInitialFavoritesIfNeeded() = Unit

    /**
     * Starts observing Room cache, performs one initial delta reconciliation against
     * [LauncherApps], and listens solely for incremental package events thereafter.
     */
    fun ensureInitialized() {
        if (!initialized.compareAndSet(false, true)) return

        discoverySource.startListening()

        // Keep pre-tokenized in-memory search index aligned with Room updates,
        // skipping full rebuilds when only pin/rank flags changed (drag, pin, reorder).
        appScope.launch(Dispatchers.Default) {
            var lastSearchSignature = 0
            var hasBuiltOnce = false
            appEntryDao.observeAll()
                .distinctUntilChanged()
                .collect { rows ->
                    _indexedCount.value = rows.size
                    var sig = rows.size
                    for (r in rows) {
                        sig = 31 * sig + r.key.hashCode()
                        sig = 31 * sig + (r.customLabel ?: r.label).hashCode()
                        sig = 31 * sig + r.packageName.hashCode()
                        sig = 31 * sig + if (r.isHidden) 1231 else 1237
                    }
                    if (!hasBuiltOnce || sig != lastSearchSignature) {
                        lastSearchSignature = sig
                        hasBuiltOnce = true
                        val models = rows.map { it.toModel() }
                        _searchIndex.value = searchEngine.buildIndex(models)
                    }
                }
        }

        // Hydrate launch history stats once off the main thread.
        appScope.launch(Dispatchers.IO) {
            refreshUsageStats()
            initialReconcile()
            seedInitialFavoritesIfNeeded()
        }

        // Coalesce burst package add/remove/update callbacks (e.g., Play Store updating 20 apps)
        // into one Room snapshot read and one transaction instead of 20 separate commits.
        appScope.launch(Dispatchers.IO) {
            val batch = ArrayList<PackageChangeEvent>(16)
            val queue = kotlinx.coroutines.channels.Channel<PackageChangeEvent>(
                capacity = kotlinx.coroutines.channels.Channel.UNLIMITED,
            )
            val collectorJob = launch {
                discoverySource.packageChanges.collect { event ->
                    queue.trySend(event)
                }
            }
            try {
                for (first in queue) {
                    batch.clear()
                    batch.add(first)
                    kotlinx.coroutines.delay(PACKAGE_BATCH_WINDOW_MS)
                    while (true) {
                        val next = queue.tryReceive().getOrNull() ?: break
                        batch.add(next)
                    }
                    handlePackageBatch(batch)
                }
            } finally {
                collectorJob.cancel()
            }
        }
    }

    /**
     * Runs instant offline fuzzy search strictly over the in-memory normalized index.
     */
    fun search(
        query: String,
        includeHidden: Boolean = false,
        maxResults: Int = 24,
    ): List<SearchResult> = searchEngine.search(
        query = query,
        index = _searchIndex.value,
        usageStats = usageStatsCache,
        includeHidden = includeHidden,
        maxResults = maxResults,
    )

    suspend fun launchApp(app: AppEntry, queryText: String = "", sourceBounds: Rect? = null): Boolean {
        val launched = discoverySource.launchApp(
            packageName = app.packageName,
            activityName = app.activityName,
            userSerial = app.userSerial,
            sourceBounds = sourceBounds,
        )
        if (launched) {
            appScope.launch(Dispatchers.IO) {
                recordLaunch(app.key, queryText)
            }
        }
        return launched
    }

    suspend fun setHomePin(appKey: String, pinned: Boolean, rank: Int) {
        withContext(Dispatchers.IO) {
            appEntryDao.updateHomePin(appKey, pinned, if (pinned) rank else -1)
        }
    }

    suspend fun setDrawerPin(appKey: String, pinned: Boolean, rank: Int) {
        withContext(Dispatchers.IO) {
            appEntryDao.updateDrawerPin(appKey, pinned, if (pinned) rank else -1)
        }
    }

    suspend fun setHidden(appKey: String, hidden: Boolean) {
        withContext(Dispatchers.IO) {
            appEntryDao.updateHidden(appKey, hidden)
        }
    }

    suspend fun setCustomLabel(appKey: String, customLabel: String?) {
        withContext(Dispatchers.IO) {
            appEntryDao.updateCustomLabel(appKey, customLabel?.trim()?.takeIf { it.isNotEmpty() })
        }
    }

    fun openAppInfo(app: AppEntry) = discoverySource.openAppInfo(app.packageName, app.userSerial)

    fun requestUninstall(app: AppEntry) = discoverySource.requestUninstall(app.packageName, app.userSerial)

    private suspend fun initialReconcile() = syncMutex.withLock {
        val existing = appEntryDao.getAllSnapshot().associate { it.key to it.toModel() }
        val discovered = discoverySource.loadAllLaunchableApps()
        val diff = AppIndexDiff.reconcile(existing, discovered)
        if (diff.toUpsert.isNotEmpty() || diff.toDeleteKeys.isNotEmpty()) {
            database.withTransaction {
                if (diff.toUpsert.isNotEmpty()) appEntryDao.upsertAll(diff.toUpsert.map { it.toEntity() })
                if (diff.toDeleteKeys.isNotEmpty()) appEntryDao.deleteByKeys(diff.toDeleteKeys)
            }
        }
    }

    private suspend fun handlePackageBatch(events: List<PackageChangeEvent>) = syncMutex.withLock {
        if (events.isEmpty()) return@withLock
        val working = appEntryDao.getAllSnapshot().associateTo(LinkedHashMap()) { it.key to it.toModel() }
        val toUpsert = LinkedHashMap<String, AppEntry>()
        val toDelete = LinkedHashSet<String>()

        for (event in events) {
            when (event) {
                is PackageChangeEvent.Added -> applyPackageDeltaInMemory(working, toUpsert, toDelete, event.packageName, event.userSerial)
                is PackageChangeEvent.Changed -> applyPackageDeltaInMemory(working, toUpsert, toDelete, event.packageName, event.userSerial)
                is PackageChangeEvent.Available -> {
                    for (pkg in event.packageNames) {
                        applyPackageDeltaInMemory(working, toUpsert, toDelete, pkg, event.userSerial)
                    }
                }
                is PackageChangeEvent.Removed -> {
                    val keys = working.values
                        .filter { it.packageName == event.packageName && it.userSerial == event.userSerial }
                        .map { it.key }
                    for (k in keys) {
                        working.remove(k)
                        toUpsert.remove(k)
                        toDelete.add(k)
                    }
                }
                is PackageChangeEvent.Unavailable -> {
                    val pkgSet = event.packageNames.toSet()
                    val keys = working.values
                        .filter { it.packageName in pkgSet && it.userSerial == event.userSerial }
                        .map { it.key }
                    for (k in keys) {
                        working.remove(k)
                        toUpsert.remove(k)
                        toDelete.add(k)
                    }
                }
            }
        }

        if (toUpsert.isNotEmpty() || toDelete.isNotEmpty()) {
            database.withTransaction {
                if (toUpsert.isNotEmpty()) appEntryDao.upsertAll(toUpsert.values.map { it.toEntity() })
                if (toDelete.isNotEmpty()) appEntryDao.deleteByKeys(toDelete.toList())
            }
        }
    }

    private fun applyPackageDeltaInMemory(
        working: MutableMap<String, AppEntry>,
        toUpsert: MutableMap<String, AppEntry>,
        toDelete: MutableSet<String>,
        packageName: String,
        userSerial: Long,
    ) {
        val discovered = discoverySource.loadAppsForPackage(packageName, userSerial)
        val diff = AppIndexDiff.mergePackageUpdate(working, packageName, userSerial, discovered)
        for (entry in diff.toUpsert) {
            working[entry.key] = entry
            toUpsert[entry.key] = entry
            toDelete.remove(entry.key)
        }
        for (key in diff.toDeleteKeys) {
            working.remove(key)
            toUpsert.remove(key)
            toDelete.add(key)
        }
    }

    private suspend fun recordLaunch(appKey: String, queryText: String) {
        val now = System.currentTimeMillis()
        launchHistoryDao.insert(
            LaunchHistoryEntity(
                appKey = appKey,
                queryText = queryText.take(64),
                launchedAtMs = now,
            ),
        )
        // Update in-memory stat immediately for snappy next-search ranking.
        val prev = usageStatsCache[appKey]
        val updated = AppUsageStat(
            appKey = appKey,
            launchCount = (prev?.launchCount ?: 0) + 1,
            lastLaunchedMs = now,
        )
        usageStatsCache = usageStatsCache + (appKey to updated)

        // KISS-inspired probabilistic pruning (~1% of launches purge history > 90 days).
        if (Random.nextInt(100) == 0) {
            val cutoff = now - NINETY_DAYS_MS
            launchHistoryDao.pruneOlderThan(cutoff)
        }
    }

    private suspend fun refreshUsageStats() {
        val rows = launchHistoryDao.getAggregatedStats()
        usageStatsCache = rows.associate { row ->
            row.appKey to AppUsageStat(
                appKey = row.appKey,
                launchCount = row.launchCount,
                lastLaunchedMs = row.lastLaunchedMs,
            )
        }
    }

    companion object {
        private const val NINETY_DAYS_MS = 90L * 24L * 60L * 60L * 1000L
        private const val PACKAGE_BATCH_WINDOW_MS = 200L
    }
}
