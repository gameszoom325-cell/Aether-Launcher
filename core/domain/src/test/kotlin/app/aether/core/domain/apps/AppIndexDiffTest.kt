package app.aether.core.domain.apps

import app.aether.core.model.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppIndexDiffTest {
    @Test
    fun reconcilePreservesCustomizationsAndDetectsAddUpdateDelete() {
        val existing = mapOf(
            "pkg.a/.Main#0" to AppEntry(
                key = "pkg.a/.Main#0",
                packageName = "pkg.a",
                activityName = ".Main",
                userSerial = 0L,
                label = "Old Name",
                normalizedLabel = "old name",
                customLabel = "My App",
                isPinnedHome = true,
                homeRank = 0,
                isHidden = false,
                lastUpdatedMs = 100L,
            ),
            "pkg.removed/.Main#0" to AppEntry(
                key = "pkg.removed/.Main#0",
                packageName = "pkg.removed",
                activityName = ".Main",
                userSerial = 0L,
                label = "Removed",
                normalizedLabel = "removed",
                lastUpdatedMs = 100L,
            ),
        )

        val discovered = listOf(
            AppIndexDiff.DiscoveredApp(
                key = "pkg.a/.Main#0",
                packageName = "pkg.a",
                activityName = ".Main",
                userSerial = 0L,
                label = "New Name",
                isWorkProfile = false,
                lastUpdatedMs = 200L,
            ),
            AppIndexDiff.DiscoveredApp(
                key = "pkg.new/.Main#10",
                packageName = "pkg.new",
                activityName = ".Main",
                userSerial = 10L,
                label = "Work Slack",
                isWorkProfile = true,
                lastUpdatedMs = 250L,
            ),
        )

        val diff = AppIndexDiff.reconcile(existing, discovered)
        assertEquals(listOf("pkg.removed/.Main#0"), diff.toDeleteKeys)
        assertEquals(2, diff.toUpsert.size)

        val updatedA = diff.toUpsert.first { it.key == "pkg.a/.Main#0" }
        assertEquals("New Name", updatedA.label)
        assertEquals("My App", updatedA.customLabel)
        assertTrue(updatedA.isPinnedHome)
        assertEquals(0, updatedA.homeRank)

        val addedWork = diff.toUpsert.first { it.key == "pkg.new/.Main#10" }
        assertTrue(addedWork.isWorkProfile)
        assertEquals(10L, addedWork.userSerial)
    }
}
