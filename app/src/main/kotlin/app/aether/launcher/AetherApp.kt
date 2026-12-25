package app.aether.launcher

import android.app.Application
import android.content.ComponentCallbacks2
import android.os.Trace
import app.aether.core.data.AppCatalogRepository
import app.aether.core.system.icons.AetherIconEngine
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application root for Aether Launcher.
 * Triggers non-blocking incremental app discovery and routes OS memory-trim signals
 * directly to [AetherIconEngine]. Zero foreground services or background polling.
 */
@HiltAndroidApp
class AetherApp : Application() {

    @Inject
    lateinit var appCatalogRepository: AppCatalogRepository

    @Inject
    lateinit var iconEngine: AetherIconEngine

    override fun onCreate() {
        Trace.beginSection("AetherApp.onCreate")
        super.onCreate()
        appCatalogRepository.ensureInitialized()
        Trace.endSection()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            iconEngine.onTrimMemory(aggressive = true)
        } else if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            iconEngine.onTrimMemory(aggressive = false)
        }
    }
}
