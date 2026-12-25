package app.aether.core.system.perf

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Debug
import android.view.Display
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

data class DiagnosticsSnapshot(
    val totalPssMb: Double,
    val javaHeapMb: Double,
    val nativeHeapMb: Double,
    val refreshRateHz: Int,
)

/**
 * On-demand runtime performance reader for Aether Launcher (zero background polling).
 * Supplies honest live values to Settings -> About and hidden debug diagnostics.
 */
@Singleton
class PerformanceMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun currentPssMb(): Double = Debug.getPss() / 1024.0

    fun activeRefreshRateHz(): Int {
        val dm = context.getSystemService(DisplayManager::class.java)
        val display = dm?.getDisplay(Display.DEFAULT_DISPLAY) ?: return 60
        return display.refreshRate.toInt().coerceAtLeast(60)
    }

    fun snapshot(): DiagnosticsSnapshot {
        val memInfo = Debug.MemoryInfo().also { Debug.getMemoryInfo(it) }
        val runtime = Runtime.getRuntime()
        val javaUsedMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024.0 * 1024.0)
        val nativeUsedMb = Debug.getNativeHeapAllocatedSize() / (1024.0 * 1024.0)
        return DiagnosticsSnapshot(
            totalPssMb = memInfo.totalPss / 1024.0,
            javaHeapMb = javaUsedMb,
            nativeHeapMb = nativeUsedMb,
            refreshRateHz = activeRefreshRateHz(),
        )
    }
}
