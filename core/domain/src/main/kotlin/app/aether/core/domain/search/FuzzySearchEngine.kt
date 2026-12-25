package app.aether.core.domain.search

import app.aether.core.model.AppEntry
import app.aether.core.model.AppUsageStat
import app.aether.core.model.SearchResult
import kotlin.math.abs
import kotlin.math.min

/**
 * Offline, zero-allocation-friendly KISS-inspired fuzzy search & ranking engine.
 *
 * Scoring tiers (higher = better):
 * - Exact label match:        1000
 * - Full prefix match ("chr"): 800
 * - Word-token prefix match:   650
 * - Substring match:           500
 * - Acronym / initials ("pm"): 450
 * - Sequential fuzzy ("ff"):   300..420
 * - Typo tolerant ("camra"):   180..280 (bounded Damerau-Levenshtein)
 * Plus lightweight recency & frequency boost from [AppUsageStat].
 */
class FuzzySearchEngine(
    private val nowProvider: () -> Long = { System.currentTimeMillis() },
) {
    /**
     * Pre-tokenized search candidate to avoid splitting labels on every keystroke.
     */
    data class IndexedApp(
        val app: AppEntry,
        val normalizedLabel: String,
        val tokens: List<String>,
        val initials: String,
    )

    fun buildIndex(apps: List<AppEntry>): List<IndexedApp> =
        apps.map { app ->
            val label = app.displayLabel
            val normalized = TextNormalizer.normalize(label)
            val tokens = TextNormalizer.tokenize(label)
            val initials = buildString(tokens.size) {
                for (t in tokens) append(t[0])
            }
            IndexedApp(app = app, normalizedLabel = normalized, tokens = tokens, initials = initials)
        }

    fun search(
        query: String,
        index: List<IndexedApp>,
        usageStats: Map<String, AppUsageStat> = emptyMap(),
        includeHidden: Boolean = false,
        maxResults: Int = 24,
    ): List<SearchResult> {
        val raw = query.trim()
        if (raw.isEmpty()) return emptyList()

        val results = ArrayList<SearchResult>(min(maxResults + 4, 32))

        // Quick inline calculator (e.g., "240 * 1.15" -> "276")
        QuickCalcEvaluator.evaluate(raw)?.let { calcResult ->
            results.add(SearchResult.QuickCalc(expression = raw, formattedResult = calcResult))
        }

        val normalizedQuery = TextNormalizer.normalize(raw)
        if (normalizedQuery.isEmpty()) return results

        val now = nowProvider()
        val matches = ArrayList<SearchResult.AppMatch>(min(index.size, 32))

        for (i in index.indices) {
            val item = index[i]
            if (!includeHidden && item.app.isHidden) continue

            val scored = scoreApp(normalizedQuery, item) ?: continue
            val usageBoost = computeUsageBoost(usageStats[item.app.key], now)
            matches.add(
                SearchResult.AppMatch(
                    app = item.app,
                    score = scored.score + usageBoost,
                    matchIndices = scored.indices,
                ),
            )
        }

        matches.sortWith(
            compareByDescending<SearchResult.AppMatch> { it.score }
                .thenBy { it.app.displayLabel.lowercase() },
        )

        val limit = min(matches.size, maxResults)
        for (i in 0 until limit) {
            results.add(matches[i])
        }

        return results
    }

    private data class MatchScore(val score: Int, val indices: List<Int>)

    private fun scoreApp(query: String, item: IndexedApp): MatchScore? {
        val label = item.normalizedLabel
        if (label.isEmpty()) return null

        // 1. Exact match
        if (label == query) {
            return MatchScore(1000, IntArray(query.length) { it }.toList())
        }

        // 2. Direct prefix ("chr" -> "chrome")
        if (label.startsWith(query)) {
            val lengthBonus = (40 - (label.length - query.length)).coerceIn(0, 40)
            return MatchScore(800 + lengthBonus, IntArray(query.length) { it }.toList())
        }

        // 3. Token prefix ("foc" -> "firefox focus")
        for (token in item.tokens) {
            if (token.startsWith(query)) {
                val idx = label.indexOf(token)
                val indices = if (idx >= 0) List(query.length) { idx + it } else emptyList()
                return MatchScore(650 + (20 - (token.length - query.length)).coerceIn(0, 20), indices)
            }
        }

        // 4. Substring match
        val subIdx = label.indexOf(query)
        if (subIdx >= 0) {
            return MatchScore(500 + (30 - subIdx).coerceIn(0, 30), List(query.length) { subIdx + it })
        }

        // 5. Initials / acronym match ("pm" -> "Proton Mail")
        if (query.length >= 2 && item.initials.startsWith(query)) {
            return MatchScore(450, emptyList())
        }

        // 6. Ordered subsequence match ("ff" -> "Firefox", "cmr" -> "Camera")
        val subseq = subsequenceMatch(query, label)
        if (subseq != null) {
            val compactness = (60 - (subseq.last() - subseq.first() - query.length) * 4).coerceIn(0, 60)
            return MatchScore(300 + compactness, subseq)
        }

        // 7. Typo tolerance ("camra" -> "camera", "chorme" -> "chrome")
        if (query.length >= 3) {
            val maxDist = if (query.length <= 4) 1 else 2
            var bestDist = maxDist + 1
            for (token in item.tokens) {
                if (abs(token.length - query.length) > maxDist) continue
                val d = boundedDamerauLevenshtein(query, token, maxDist)
                if (d < bestDist) bestDist = d
            }
            if (bestDist <= maxDist) {
                return MatchScore(260 - bestDist * 50, emptyList())
            }
        }

        return null
    }

    private fun subsequenceMatch(query: String, target: String): List<Int>? {
        if (query.length > target.length) return null
        val indices = ArrayList<Int>(query.length)
        var qi = 0
        for (ti in target.indices) {
            if (target[ti] == query[qi]) {
                indices.add(ti)
                qi++
                if (qi == query.length) return indices
            }
        }
        return null
    }

    /**
     * Bounded optimal string alignment (Damerau-Levenshtein) supporting adjacent transpositions
     * ("chorme" -> "chrome"), deletions ("camra" -> "camera"), insertions, and substitutions.
     */
    internal fun boundedDamerauLevenshtein(a: String, b: String, maxDist: Int): Int {
        val n = a.length
        val m = b.length
        if (abs(n - m) > maxDist) return maxDist + 1
        val dp = Array(n + 1) { IntArray(m + 1) }
        for (i in 0..n) dp[i][0] = i
        for (j in 0..m) dp[0][j] = j

        for (i in 1..n) {
            var rowMin = Int.MAX_VALUE
            for (j in 1..m) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var v = min(
                    min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost,
                )
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    v = min(v, dp[i - 2][j - 2] + 1)
                }
                dp[i][j] = v
                if (v < rowMin) rowMin = v
            }
            if (rowMin > maxDist) return maxDist + 1
        }
        return dp[n][m]
    }

    private fun computeUsageBoost(stat: AppUsageStat?, nowMs: Long): Int {
        if (stat == null || stat.launchCount <= 0) return 0
        val freqBoost = (stat.launchCount * 4).coerceAtMost(60)
        val ageHours = ((nowMs - stat.lastLaunchedMs).coerceAtLeast(0L)) / 3_600_000L
        val recencyBoost = when {
            ageHours < 6 -> 40
            ageHours < 24 -> 28
            ageHours < 24 * 7 -> 16
            ageHours < 24 * 30 -> 8
            else -> 0
        }
        return freqBoost + recencyBoost
    }
}
