package app.aether.core.system.perf

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Debug
import android.view.Display
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * On-demand runtime performance reader for Aether Launcher (zero background polling).
 * Supplies honest live values to Settings -> About and profiling hooks.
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
}
