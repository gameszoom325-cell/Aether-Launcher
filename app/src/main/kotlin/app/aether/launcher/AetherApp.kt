package app.aether.launcher

import android.app.Application
import android.content.ComponentCallbacks2
import android.os.Trace
import app.aether.core.data.AppCatalogRepository
import app.aether.core.system.fonts.CustomFontStorageManager
import app.aether.core.system.fonts.FontLibraryManager
import app.aether.core.system.icons.AetherIconEngine
import app.aether.core.system.wallpaper.WallpaperLibraryManager
import app.aether.core.system.wallpaper.WallpaperStorageManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Application root for Aether Launcher.
 * Triggers non-blocking incremental app discovery and routes OS memory-trim signals
 * directly to icon, wallpaper, library, and font caches. Zero foreground services or background polling.
 */
@HiltAndroidApp
class AetherApp : Application() {

    @Inject
    lateinit var appCatalogRepository: AppCatalogRepository

    @Inject
    lateinit var iconEngine: AetherIconEngine

    @Inject
    lateinit var wallpaperStorageManager: WallpaperStorageManager

    @Inject
    lateinit var wallpaperLibraryManager: WallpaperLibraryManager

    @Inject
    lateinit var customFontStorageManager: CustomFontStorageManager

    @Inject
    lateinit var fontLibraryManager: FontLibraryManager

    override fun onCreate() {
        Trace.beginSection("AetherApp.onCreate")
        try {
            super.onCreate()
            appCatalogRepository.ensureInitialized()
        } finally {
            Trace.endSection()
        }
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            iconEngine.onTrimMemory(aggressive = true)
            wallpaperStorageManager.onTrimMemory(aggressive = true)
            wallpaperLibraryManager.onTrimMemory(aggressive = true)
            customFontStorageManager.onTrimMemory(aggressive = true)
            fontLibraryManager.onTrimMemory(aggressive = true)
        } else if (level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN) {
            iconEngine.onTrimMemory(aggressive = false)
            wallpaperStorageManager.onTrimMemory(aggressive = false)
            wallpaperLibraryManager.onTrimMemory(aggressive = false)
        }
    }
}
