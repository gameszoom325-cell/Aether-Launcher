package app.aether.core.domain.search

import app.aether.core.model.AppEntry
import app.aether.core.model.AppUsageStat
import app.aether.core.model.SearchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FuzzySearchEngineTest {
    private val now = 1_766_700_000_000L
    private val engine = FuzzySearchEngine(nowProvider = { now })

    private fun app(
        name: String,
        pkg: String = "com.example.${name.lowercase().replace(" ", "")}",
        hidden: Boolean = false,
    ) = AppEntry(
        key = "$pkg/.Main#0",
        packageName = pkg,
        activityName = ".Main",
        userSerial = 0L,
        label = name,
        normalizedLabel = TextNormalizer.normalize(name),
        isHidden = hidden,
    )

    private val sampleApps = listOf(
        app("Chrome"),
        app("Camera"),
        app("Calculator"),
        app("Firefox"),
        app("Firefox Focus"),
        app("Proton Mail"),
        app("Signal"),
        app("Termux"),
        app("Obsidian"),
        app("Secret Vault", hidden = true),
    )

    @Test
    fun prefixMatchesChrome() {
        val index = engine.buildIndex(sampleApps)
        val results = engine.search("chr", index).filterIsInstance<SearchResult.AppMatch>()
        assertEquals("Chrome", results.first().app.label)
    }

    @Test
    fun typoToleranceFindsCameraAndChrome() {
        val index = engine.buildIndex(sampleApps)
        val camResults = engine.search("camra", index).filterIsInstance<SearchResult.AppMatch>()
        assertEquals("Camera", camResults.first().app.label)

        val chrResults = engine.search("chorme", index).filterIsInstance<SearchResult.AppMatch>()
        assertEquals("Chrome", chrResults.first().app.label)
    }

    @Test
    fun acronymAndSubsequenceMatching() {
        val index = engine.buildIndex(sampleApps)
        val pm = engine.search("pm", index).filterIsInstance<SearchResult.AppMatch>()
        assertEquals("Proton Mail", pm.first().app.label)

        val ff = engine.search("ff", index).filterIsInstance<SearchResult.AppMatch>()
        assertTrue(ff.any { it.app.label == "Firefox" })
    }

    @Test
    fun filtersHiddenAppsUnlessRequested() {
        val index = engine.buildIndex(sampleApps)
        assertTrue(engine.search("secret", index, includeHidden = false).isEmpty())
        val shown = engine.search("secret", index, includeHidden = true)
            .filterIsInstance<SearchResult.AppMatch>()
        assertEquals("Secret Vault", shown.first().app.label)
    }

    @Test
    fun usageStatsBoostRanking() {
        val apps = listOf(app("Alpha Note"), app("Alpha News"))
        val index = engine.buildIndex(apps)
        val stats = mapOf(
            apps[1].key to AppUsageStat(
                appKey = apps[1].key,
                launchCount = 12,
                lastLaunchedMs = now - 10_000L,
            ),
        )
        val results = engine.search("alpha", index, usageStats = stats)
            .filterIsInstance<SearchResult.AppMatch>()
        assertEquals("Alpha News", results.first().app.label)
    }

    @Test
    fun quickCalcAppearsAtTop() {
        val index = engine.buildIndex(sampleApps)
        val results = engine.search("240 * 1.15", index)
        val first = results.first() as SearchResult.QuickCalc
        assertEquals("276", first.formattedResult)
    }

    @Test
    fun searchOver250AppsCompletesWellUnder50Ms() {
        val largeCatalog = (1..250).map { i -> app("Application Item $i", "com.test.app$i") } + app("Camera")
        val index = engine.buildIndex(largeCatalog)
        // Warm up JIT once
        engine.search("camra", index)

        val startNs = System.nanoTime()
        repeat(20) {
            val out = engine.search("camra", index)
            assertTrue(out.isNotEmpty())
        }
        val avgMs = ((System.nanoTime() - startNs) / 20.0) / 1_000_000.0
        assertTrue("Expected avg search < 50ms, was ${avgMs}ms", avgMs < 50.0)
        println("BENCHMARK: FuzzySearch(251 apps, typo='camra') avg = %.3f ms".format(avgMs))
    }
}
