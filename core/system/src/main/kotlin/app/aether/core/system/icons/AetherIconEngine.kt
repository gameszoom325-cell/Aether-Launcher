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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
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
 * Includes in-flight request deduplication, throttled disk-cache pruning,
 * reusable ColorMatrix/Paint instances, and zero blocking writes on cache hits.
 */
@Singleton
class AetherIconEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val discoverySource: AppDiscoverySource,
    private val iconPackManager: AndroidIconPackManager,
) {
    private val memoryCache = ByteBoundedLruCache<String, Bitmap>(
        maxBytes = DEFAULT_MEMORY_CACHE_BYTES,
        sizeOf = { it.allocationByteCount },
    )

    private val diskCacheDir: File = File(context.cacheDir, "icons").apply { mkdirs() }
    private val diskWriteMutex = Mutex()
    private val diskWritesSinceTrim = AtomicInteger(0)
    private val inFlight = ConcurrentHashMap<String, CompletableDeferred<Bitmap?>>()
    private val externalPackSources = ConcurrentHashMap<String, IconPackSource>()

    private val sha256Local = ThreadLocal.withInitial { MessageDigest.getInstance("SHA-256") }

    private val grayscalePaint: Paint by lazy {
        val sat = ColorMatrix().apply { setSaturation(0f) }
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(sat)
            alpha = 235
        }
    }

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
     * Lazily resolves an icon bitmap from memory LRU -> in-flight -> disk cache -> OS LauncherApps render.
     */
    suspend fun loadIcon(
        key: IconCacheKey,
        packageName: String,
        activityName: String,
        userSerial: Long,
        densityDpi: Int = context.resources.displayMetrics.densityDpi,
    ): Bitmap? {
        val memKey = key.memoryKey
        memoryCache.get(memKey)?.let { return it }

        val newDeferred = CompletableDeferred<Bitmap?>()
        val existing = inFlight.putIfAbsent(memKey, newDeferred)
        if (existing != null) {
            return existing.await()
        }

        return try {
            val resolved = withContext(Dispatchers.IO) {
                val diskFile = diskFileFor(memKey)
                if (diskFile.exists() && diskFile.length() > 0L) {
                    BitmapFactory.decodeFile(diskFile.absolutePath)?.let { decoded ->
                        memoryCache.put(memKey, decoded)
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
                    memoryCache.put(memKey, rendered)
                    persistToDisk(diskFile, rendered)
                    rendered
                }
            }
            newDeferred.complete(resolved)
            resolved
        } catch (t: Throwable) {
            newDeferred.completeExceptionally(t)
            throw t
        } finally {
            inFlight.remove(memKey, newDeferred)
        }
    }

    fun memoryByteSize(): Int = memoryCache.byteSize()

    fun memoryCount(): Int = memoryCache.count()

    /**
     * Trims in-memory bitmaps in response to Activity/Application.onTrimMemory().
     */
    fun onTrimMemory(aggressive: Boolean) {
        iconPackManager.onTrimMemory(aggressive)
        if (aggressive) {
            memoryCache.evictAll()
        } else {
            memoryCache.trimToSize(DEFAULT_MEMORY_CACHE_BYTES / 2)
        }
    }

    fun clearAllCaches() {
        memoryCache.evictAll()
        diskCacheDir.listFiles()?.forEach { it.delete() }
        diskWritesSinceTrim.set(0)
    }

    private fun resolveDrawable(
        key: IconCacheKey,
        packageName: String,
        activityName: String,
        userSerial: Long,
        densityDpi: Int,
    ): Drawable? {
        // 1. Highest priority: explicit individual app icon override ("packPkg:drawableName")
        val overrideKey = key.overrideDrawableKey
        if (!overrideKey.isNullOrBlank()) {
            iconPackManager.loadDrawableByOverrideKey(overrideKey)?.let { return it }
        }
        // 2. Active global external Android icon pack (ADW / Nova / Apex / Lawnchair)
        val extId = key.externalPackPackage
        if (!extId.isNullOrBlank()) {
            externalPackSources[extId]?.loadRawDrawable(packageName, activityName, userSerial, densityDpi)
                ?.let { return it }
            iconPackManager.loadDrawableForComponent(extId, packageName, activityName)?.let { return it }
        }
        // 3. Fallback: OS LauncherApps icon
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
        val sizeF = sizePx.toFloat()
        val bounds = RectF(0f, 0f, sizeF, sizeF)
        val clipPath = Path().apply {
            when (maskShape) {
                IconMaskShape.SQUIRCLE -> {
                    val r = sizeF * 0.27f // Matches Stitch 12dp on 44dp (~27% radius)
                    addRoundRect(bounds, r, r, Path.Direction.CW)
                }
                IconMaskShape.CIRCLE -> addOval(bounds, Path.Direction.CW)
                IconMaskShape.SHARP -> {
                    val r = sizeF * 0.09f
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
                val inset = (sizeF * 0.08f).toInt()
                monoDrawable.mutate()
                monoDrawable.setTint(Color.rgb(245, 245, 244))
                monoDrawable.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                monoDrawable.draw(canvas)
            } else {
                val inset = (sizeF * 0.14f).toInt()
                val layer = canvas.saveLayer(bounds, grayscalePaint)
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
                if (diskWritesSinceTrim.incrementAndGet() >= TRIM_EVERY_N_WRITES) {
                    diskWritesSinceTrim.set(0)
                    trimDiskCacheIfNeeded()
                }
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

    private fun diskFileFor(memKey: String): File {
        val md = sha256Local.get()!!
        md.reset()
        val digest = md.digest(memKey.toByteArray(Charsets.UTF_8))
        val chars = CharArray(32)
        for (i in 0 until 16) {
            val v = digest[i].toInt() and 0xFF
            chars[i * 2] = HEX_CHARS[v ushr 4]
            chars[i * 2 + 1] = HEX_CHARS[v and 0x0F]
        }
        return File(diskCacheDir, "${String(chars)}.png")
    }

    companion object {
        const val DEFAULT_MEMORY_CACHE_BYTES = 6 * 1024 * 1024 // 6 MB strict cap
        const val DEFAULT_DISK_CACHE_BYTES = 24L * 1024L * 1024L // 24 MB bounded disk cache
        private const val TRIM_EVERY_N_WRITES = 24
        private val HEX_CHARS = "0123456789abcdef".toCharArray()
    }
}
