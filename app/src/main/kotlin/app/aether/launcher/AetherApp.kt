package app.aether.launcher

import android.app.Application
import android.content.ComponentCallbacks2
import dagger.hilt.android.HiltAndroidApp

/**
 * Application root for Aether Launcher.
 * Keeps startup lean — zero blocking initialization or background polling on process start.
 */
@HiltAndroidApp
class AetherApp : Application() {

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            // Icon & bitmap caches hook into trim signals here starting in Phase 1.
        }
    }
}
