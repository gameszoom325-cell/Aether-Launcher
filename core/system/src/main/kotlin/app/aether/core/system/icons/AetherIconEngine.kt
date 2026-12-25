package app.aether.core.system.icons

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import app.aether.core.domain.cache.ByteBoundedLruCache
import app.aether.core.model.IconCacheKey
import app.aether.core.model.IconMaskShape
import app.aether.core.model.IconPackMode
import app.aether.core.system.apps.AppDiscoverySource
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pluggable icon-pack interface prepared for future v1.1 external appfilter.xml icon packs.
 */
interface IconPackSource {
    val id: String
    fun loadRawDrawable(
        packageName: String,
        activityName: String,
        userSerial: Long,
        densityDpi: Int,
    ): Drawable?
}

/**
 * Aether Icon Engine with strict two-layer caching:
 * - Layer 1: Bounded in-memory LRU cache (default 6 MB, keyed by [IconCacheKey.memoryKey]).
 * - Layer 2: Bounded disk PNG cache under cacheDir/icons/ (default 24 MB).
 *
 * Raw bitmaps are NEVER stored in Room. Icons are decoded lazily on demand and trimmed
 * immediately on background/memory-pressure signals.
 */
@Singleton
class AetherIconEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val discoverySource: AppDiscoverySource,
) {
    private val memoryCache = ByteBoundedLruCache<String, Bitmap>(
        maxBytes = DEFAULT_MEMORY_CACHE_BYTES,
        sizeOf = { it.allocationByteCount },
    )

    private val diskCacheDir: File = File(context.cacheDir, "icons").apply { mkdirs() }
    private val diskWriteMutex = Mutex()
    private val externalPackSources = LinkedHashMap<String, IconPackSource>()

    /**
     * Registers an external [IconPackSource] (used starting in v1.1).
     */
    fun registerIconPack(source: IconPackSource) {
        externalPackSources[source.id] = source
    }

    /**
     * Checks Layer 1 memory cache without blocking or touching disk.
     */
    fun getFromMemory(key: IconCacheKey): Bitmap? = memoryCache.get(key.memoryKey)

    /**
     * Lazily resolves an icon bitmap from memory LRU -> disk cache -> OS LauncherApps render.
     */
    suspend fun loadIcon(
        key: IconCacheKey,
        packageName: String,
        activityName: String,
        userSerial: Long,
        densityDpi: Int = context.resources.displayMetrics.densityDpi,
    ): Bitmap? {
        memoryCache.get(key.memoryKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val diskFile = diskFileFor(key)
            if (diskFile.exists() && diskFile.length() > 0L) {
                diskFile.setLastModified(System.currentTimeMillis())
                BitmapFactory.decodeFile(diskFile.absolutePath)?.let { decoded ->
                    memoryCache.put(key.memoryKey, decoded)
                    return@withContext decoded
                }
            }

            withContext(Dispatchers.Default) {
                val drawable = resolveDrawable(key, packageName, activityName, userSerial, densityDpi)
                    ?: return@withContext null
                val rendered = renderMaskedBitmap(
                    drawable = drawable,
                    sizePx = key.sizePx.coerceIn(24, 512),
                    packMode = key.packMode,
                    maskShape = key.maskShape,
                )
                memoryCache.put(key.memoryKey, rendered)
                persistToDisk(diskFile, rendered)
                rendered
            }
        }
    }

    fun memoryByteSize(): Int = memoryCache.byteSize()

    fun memoryCount(): Int = memoryCache.count()

    /**
     * Trims in-memory bitmaps in response to Activity/Application.onTrimMemory().
     */
    fun onTrimMemory(aggressive: Boolean) {
        if (aggressive) {
            memoryCache.evictAll()
        } else {
            memoryCache.trimToSize(DEFAULT_MEMORY_CACHE_BYTES / 2)
        }
    }

    fun clearAllCaches() {
        memoryCache.evictAll()
        diskCacheDir.listFiles()?.forEach { it.delete() }
    }

    private fun resolveDrawable(
        key: IconCacheKey,
        packageName: String,
        activityName: String,
        userSerial: Long,
        densityDpi: Int,
    ): Drawable? {
        val extId = key.externalPackPackage
        if (!extId.isNullOrBlank()) {
            externalPackSources[extId]?.loadRawDrawable(packageName, activityName, userSerial, densityDpi)
                ?.let { return it }
        }
        val info = discoverySource.resolveActivityInfo(packageName, activityName, userSerial) ?: return null
        return runCatching { info.getBadgedIcon(densityDpi) }.getOrNull()
    }

    private fun renderMaskedBitmap(
        drawable: Drawable,
        sizePx: Int,
        packMode: IconPackMode,
        maskShape: IconMaskShape,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val bounds = RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat())
        val clipPath = Path().apply {
            when (maskShape) {
                IconMaskShape.SQUIRCLE -> {
                    val r = sizePx * 0.27f // Matches Stitch 12dp on 44dp (~27% radius)
                    addRoundRect(bounds, r, r, Path.Direction.CW)
                }
                IconMaskShape.CIRCLE -> addOval(bounds, Path.Direction.CW)
                IconMaskShape.SHARP -> {
                    val r = sizePx * 0.09f
                    addRoundRect(bounds, r, r, Path.Direction.CW)
                }
            }
        }

        if (packMode == IconPackMode.AETHER_MONOCHROME) {
            canvas.save()
            canvas.clipPath(clipPath)
            // Calm Obsidian surface chip background matching Stitch icon containers
            canvas.drawColor(Color.rgb(28, 32, 37))

            val monoDrawable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && drawable is AdaptiveIconDrawable) {
                drawable.monochrome
            } else {
                null
            }

            if (monoDrawable != null) {
                val inset = (sizePx * 0.08f).toInt()
                monoDrawable.mutate()
                monoDrawable.setTint(Color.rgb(245, 245, 244))
                monoDrawable.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                monoDrawable.draw(canvas)
            } else {
                val inset = (sizePx * 0.14f).toInt()
                val sat = ColorMatrix().apply { setSaturation(0f) }
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    colorFilter = ColorMatrixColorFilter(sat)
                    alpha = 235
                }
                val layer = canvas.saveLayer(bounds, paint)
                drawable.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                drawable.draw(canvas)
                canvas.restoreToCount(layer)
            }
            canvas.restore()
        } else {
            canvas.save()
            canvas.clipPath(clipPath)
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(canvas)
            canvas.restore()
        }

        return bitmap
    }

    private suspend fun persistToDisk(file: File, bitmap: Bitmap) {
        diskWriteMutex.withLock {
            runCatching {
                val tmp = File(file.parentFile, "${file.name}.tmp")
                FileOutputStream(tmp).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                if (!tmp.renameTo(file)) {
                    tmp.delete()
                }
                trimDiskCacheIfNeeded()
            }
        }
    }

    private fun trimDiskCacheIfNeeded() {
        val files = diskCacheDir.listFiles() ?: return
        var totalBytes = files.sumOf { it.length() }
        if (totalBytes <= DEFAULT_DISK_CACHE_BYTES) return
        val sortedOldestFirst = files.sortedBy { it.lastModified() }
        for (f in sortedOldestFirst) {
            if (totalBytes <= (DEFAULT_DISK_CACHE_BYTES * 0.75).toLong()) break
            val len = f.length()
            if (f.delete()) totalBytes -= len
        }
    }

    private fun diskFileFor(key: IconCacheKey): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(key.memoryKey.toByteArray(Charsets.UTF_8))
        val hex = digest.joinToString("") { "%02x".format(it) }.take(32)
        return File(diskCacheDir, "$hex.png")
    }

    companion object {
        const val DEFAULT_MEMORY_CACHE_BYTES = 6 * 1024 * 1024 // 6 MB strict cap
        const val DEFAULT_DISK_CACHE_BYTES = 24L * 1024L * 1024L // 24 MB bounded disk cache
    }
}
