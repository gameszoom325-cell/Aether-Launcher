package app.aether.core.domain.apps

import app.aether.core.domain.search.TextNormalizer
import app.aether.core.model.AppEntry

/**
 * Pure incremental diff helper for reconciling OS package events against persisted Room rows.
 * Always preserves user customizations (pins, ranks, hidden flags, custom labels).
 */
object AppIndexDiff {

    data class DiscoveredApp(
        val key: String,
        val packageName: String,
        val activityName: String,
        val userSerial: Long,
        val label: String,
        val isWorkProfile: Boolean,
        val lastUpdatedMs: Long,
    )

    data class DiffResult(
        val toUpsert: List<AppEntry>,
        val toDeleteKeys: List<String>,
    )

    fun reconcile(
        existing: Map<String, AppEntry>,
        discovered: List<DiscoveredApp>,
    ): DiffResult {
        val seenKeys = HashSet<String>(discovered.size)
        val upserts = ArrayList<AppEntry>()

        for (item in discovered) {
            seenKeys.add(item.key)
            val prev = existing[item.key]
            val normalized = TextNormalizer.normalize(item.label)
            if (prev == null) {
                upserts.add(
                    AppEntry(
                        key = item.key,
                        packageName = item.packageName,
                        activityName = item.activityName,
                        userSerial = item.userSerial,
                        label = item.label,
                        normalizedLabel = normalized,
                        isWorkProfile = item.isWorkProfile,
                        lastUpdatedMs = item.lastUpdatedMs,
                    ),
                )
            } else if (
                prev.label != item.label ||
                prev.isWorkProfile != item.isWorkProfile ||
                prev.lastUpdatedMs != item.lastUpdatedMs
            ) {
                upserts.add(
                    prev.copy(
                        label = item.label,
                        normalizedLabel = normalized,
                        isWorkProfile = item.isWorkProfile,
                        lastUpdatedMs = item.lastUpdatedMs,
                    ),
                )
            }
        }

        val deletes = existing.keys.filter { it !in seenKeys }
        return DiffResult(toUpsert = upserts, toDeleteKeys = deletes)
    }

    fun mergePackageUpdate(
        existing: Map<String, AppEntry>,
        packageName: String,
        userSerial: Long,
        discoveredForPackage: List<DiscoveredApp>,
    ): DiffResult {
        val existingKeysForPkg = existing.values
            .filter { it.packageName == packageName && it.userSerial == userSerial }
            .map { it.key }
            .toSet()

        val seenKeys = HashSet<String>(discoveredForPackage.size)
        val upserts = ArrayList<AppEntry>()

        for (item in discoveredForPackage) {
            seenKeys.add(item.key)
            val prev = existing[item.key]
            val normalized = TextNormalizer.normalize(item.label)
            if (prev == null) {
                upserts.add(
                    AppEntry(
                        key = item.key,
                        packageName = item.packageName,
                        activityName = item.activityName,
                        userSerial = item.userSerial,
                        label = item.label,
                        normalizedLabel = normalized,
                        isWorkProfile = item.isWorkProfile,
                        lastUpdatedMs = item.lastUpdatedMs,
                    ),
                )
            } else {
                upserts.add(
                    prev.copy(
                        label = item.label,
                        normalizedLabel = normalized,
                        isWorkProfile = item.isWorkProfile,
                        lastUpdatedMs = item.lastUpdatedMs,
                    ),
                )
            }
        }

        val deletes = existingKeysForPkg.filter { it !in seenKeys }
        return DiffResult(toUpsert = upserts, toDeleteKeys = deletes)
    }
}
