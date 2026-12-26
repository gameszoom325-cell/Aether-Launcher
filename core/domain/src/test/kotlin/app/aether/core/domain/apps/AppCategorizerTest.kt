package app.aether.core.domain.apps

import app.aether.core.model.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Test

class AppCategorizerTest {

    private fun app(pkg: String, label: String) = AppEntry(
        key = "$pkg/.Main#0",
        packageName = pkg,
        activityName = ".Main",
        userSerial = 0L,
        label = label,
        normalizedLabel = label.lowercase(),
    )

    @Test
    fun categorizesCommonAppsDeterministically() {
        assertEquals("Communication", AppCategorizer.categorize(app("org.thoughtcrime.securesms", "Signal")))
        assertEquals("Browsers & Web", AppCategorizer.categorize(app("org.mozilla.firefox", "Firefox")))
        assertEquals("Media & Audio", AppCategorizer.categorize(app("com.spotify.music", "Spotify")))
        assertEquals("Social", AppCategorizer.categorize(app("com.reddit.frontpage", "Reddit")))
        assertEquals("Productivity", AppCategorizer.categorize(app("com.google.android.keep", "Notes")))
        assertEquals("Tools & System", AppCategorizer.categorize(app("com.termux", "Termux")))
        assertEquals("Finance & Shopping", AppCategorizer.categorize(app("com.paypal.android.p2pmobile", "PayPal")))
        assertEquals("Games", AppCategorizer.categorize(app("com.chess", "Chess")))
        assertEquals("Other", AppCategorizer.categorize(app("com.example.mystery", "Zorp")))
    }

    @Test
    fun groupsAppsInStableCategoryOrderAndOmitsEmptyCategories() {
        val grouped = AppCategorizer.groupByCategory(
            listOf(
                app("com.example.mystery", "Zorp"),
                app("org.thoughtcrime.securesms", "Signal"),
                app("com.termux", "Termux"),
            ),
        )
        assertEquals(listOf("Communication", "Tools & System", "Other"), grouped.map { it.first })
        assertEquals(1, grouped[0].second.size)
        assertEquals(1, grouped[1].second.size)
        assertEquals(1, grouped[2].second.size)
    }
}
