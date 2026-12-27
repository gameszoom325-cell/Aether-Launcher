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
                    val (drawable, appLabel) = resolveDrawableAndLabel(key, packageName, activityName, userSerial, densityDpi)
                    if (drawable == null) return@withContext null
                    val rendered = renderMaskedBitmap(
                        drawable = drawable,
                        sizePx = key.sizePx.coerceIn(24, 512),
                        packMode = key.packMode,
                        maskShape = key.maskShape,
                        appLabel = appLabel.ifBlank { packageName },
                        appKey = key.appKey,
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

    private fun resolveDrawableAndLabel(
        key: IconCacheKey,
        packageName: String,
        activityName: String,
        userSerial: Long,
        densityDpi: Int,
    ): Pair<Drawable?, String> {
        val info = discoverySource.resolveActivityInfo(packageName, activityName, userSerial)
        val label = runCatching { info?.label?.toString().orEmpty() }.getOrDefault("")
        // 1. Highest priority: explicit individual app icon override ("packPkg:drawableName")
        val overrideKey = key.overrideDrawableKey
        if (!overrideKey.isNullOrBlank()) {
            iconPackManager.loadDrawableByOverrideKey(overrideKey)?.let { return it to label }
        }
        // 2. Active global external Android icon pack (ADW / Nova / Apex / Lawnchair)
        val extId = key.externalPackPackage
        if (!extId.isNullOrBlank()) {
            externalPackSources[extId]?.loadRawDrawable(packageName, activityName, userSerial, densityDpi)
                ?.let { return it to label }
            iconPackManager.loadDrawableForComponent(extId, packageName, activityName)?.let { return it to label }
        }
        // 3. Fallback: OS LauncherApps icon
        val osDrawable = info?.let { runCatching { it.getBadgedIcon(densityDpi) }.getOrNull() }
        return osDrawable to label
    }

    private val strokePaint: Paint by lazy {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = Color.rgb(235, 235, 235)
        }
    }

    private val filledBgPaint: Paint by lazy {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.rgb(245, 245, 245)
        }
    }

    private val invertedMonoPaint: Paint by lazy {
        // High-contrast monochrome inversion so dark glyphs pop crisply on Filled white plaques
        val invert = ColorMatrix(
            floatArrayOf(
                -0.30f, -0.59f, -0.11f, 0f, 255f,
                -0.30f, -0.59f, -0.11f, 0f, 255f,
                -0.30f, -0.59f, -0.11f, 0f, 255f,
                0f, 0f, 0f, 1f, 0f,
            ),
        )
        Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = ColorMatrixColorFilter(invert) }
    }

    private val monogramPaint: Paint by lazy {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 245, 245)
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
    }

    private fun buildMaskPath(maskShape: IconMaskShape, bounds: RectF, sizeF: Float): Path = Path().apply {
        when (maskShape) {
            IconMaskShape.SQUIRCLE -> {
                val r = sizeF * 0.27f
                addRoundRect(bounds, r, r, Path.Direction.CW)
            }
            IconMaskShape.ROUNDED_SQUARE -> {
                val r = sizeF * 0.18f
                addRoundRect(bounds, r, r, Path.Direction.CW)
            }
            IconMaskShape.CIRCLE -> addOval(bounds, Path.Direction.CW)
            IconMaskShape.SHARP -> {
                val r = sizeF * 0.08f
                addRoundRect(bounds, r, r, Path.Direction.CW)
            }
        }
    }

    private fun renderMaskedBitmap(
        drawable: Drawable,
        sizePx: Int,
        packMode: IconPackMode,
        maskShape: IconMaskShape,
        appLabel: String,
        appKey: String,
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val sizeF = sizePx.toFloat()
        val bounds = RectF(0f, 0f, sizeF, sizeF)
        val clipPath = buildMaskPath(maskShape, bounds, sizeF)

        when (packMode) {
            IconPackMode.ANDROID_DEFAULT -> {
                // Native system appearance with minimal safe padding
                val inset = (sizeF * 0.04f).toInt()
                drawable.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                drawable.draw(canvas)
            }
            IconPackMode.SYSTEM_ADAPTIVE -> {
                // Full-bleed adaptive drawable clipped strictly to chosen shape mask
                canvas.save()
                canvas.clipPath(clipPath)
                drawable.setBounds(0, 0, sizePx, sizePx)
                drawable.draw(canvas)
                canvas.restore()
            }
            IconPackMode.AETHER_MONOCHROME -> {
                canvas.save()
                canvas.clipPath(clipPath)
                canvas.drawColor(Color.rgb(20, 20, 20))

                val monoDrawable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && drawable is AdaptiveIconDrawable) {
                    drawable.monochrome
                } else {
                    null
                }

                if (monoDrawable != null) {
                    val inset = (sizeF * 0.09f).toInt()
                    monoDrawable.mutate()
                    monoDrawable.setTint(Color.rgb(245, 245, 245))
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
            }
            IconPackMode.OUTLINE -> {
                // Pure black transparent-feeling frame with crisp hairline white border & centered glyph
                val strokeW = (sizeF * 0.036f).coerceAtLeast(1.75f)
                val borderBounds = RectF(strokeW, strokeW, sizeF - strokeW, sizeF - strokeW)
                val borderPath = buildMaskPath(maskShape, borderBounds, sizeF - strokeW * 2f)

                canvas.save()
                canvas.clipPath(borderPath)
                canvas.drawColor(Color.rgb(8, 8, 8))
                val monoDrawable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && drawable is AdaptiveIconDrawable) {
                    drawable.monochrome
                } else {
                    null
                }
                if (monoDrawable != null) {
                    val inset = (sizeF * 0.16f).toInt()
                    monoDrawable.mutate()
                    monoDrawable.setTint(Color.rgb(240, 240, 240))
                    monoDrawable.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                    monoDrawable.draw(canvas)
                } else {
                    val inset = (sizeF * 0.21f).toInt()
                    val layer = canvas.saveLayer(bounds, grayscalePaint)
                    drawable.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                    drawable.draw(canvas)
                    canvas.restoreToCount(layer)
                }
                canvas.restore()

                val p = Paint(strokePaint).apply { strokeWidth = strokeW }
                canvas.drawPath(borderPath, p)
            }
            IconPackMode.FILLED -> {
                // Solid crisp white plaque with dark knocked-out silhouette/inverted glyph
                canvas.save()
                canvas.clipPath(clipPath)
                canvas.drawPaint(filledBgPaint)
                val monoDrawable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && drawable is AdaptiveIconDrawable) {
                    drawable.monochrome
                } else {
                    null
                }
                if (monoDrawable != null) {
                    val inset = (sizeF * 0.11f).toInt()
                    monoDrawable.mutate()
                    monoDrawable.setTint(Color.rgb(12, 12, 12))
                    monoDrawable.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                    monoDrawable.draw(canvas)
                } else {
                    val inset = (sizeF * 0.18f).toInt()
                    val layer = canvas.saveLayer(bounds, invertedMonoPaint)
                    drawable.setBounds(inset, inset, sizePx - inset, sizePx - inset)
                    drawable.draw(canvas)
                    canvas.restoreToCount(layer)
                }
                canvas.restore()
            }
            IconPackMode.MINIMAL_GEOMETRIC -> {
                // Architectural geometric monogram tile with deterministic motif per app
                val strokeW = (sizeF * 0.028f).coerceAtLeast(1.4f)
                val inner = RectF(strokeW, strokeW, sizeF - strokeW, sizeF - strokeW)
                val innerPath = buildMaskPath(maskShape, inner, sizeF - strokeW * 2f)
                canvas.save()
                canvas.clipPath(innerPath)
                canvas.drawColor(Color.rgb(16, 16, 16))

                val motif = (appKey.hashCode() and 0x7FFFFFFF) % 3
                val accentLine = Paint(strokePaint).apply {
                    strokeWidth = (sizeF * 0.022f).coerceAtLeast(1f)
                    color = Color.argb(72, 255, 255, 255)
                }
                when (motif) {
                    0 -> canvas.drawCircle(sizeF * 0.5f, sizeF * 0.5f, sizeF * 0.34f, accentLine)
                    1 -> {
                        val diamond = Path().apply {
                            moveTo(sizeF * 0.5f, sizeF * 0.14f)
                            lineTo(sizeF * 0.86f, sizeF * 0.5f)
                            lineTo(sizeF * 0.5f, sizeF * 0.86f)
                            lineTo(sizeF * 0.14f, sizeF * 0.5f)
                            close()
                        }
                        canvas.drawPath(diamond, accentLine)
                    }
                    else -> canvas.drawRect(sizeF * 0.20f, sizeF * 0.20f, sizeF * 0.80f, sizeF * 0.80f, accentLine)
                }

                val initial = appLabel.trim().firstOrNull { it.isLetterOrDigit() }?.uppercaseChar()?.toString() ?: "A"
                val tp = Paint(monogramPaint).apply { textSize = sizeF * 0.44f }
                val baseline = sizeF * 0.5f - (tp.descent() + tp.ascent()) * 0.5f
                canvas.drawText(initial, sizeF * 0.5f, baseline, tp)
                canvas.restore()

                val border = Paint(strokePaint).apply {
                    strokeWidth = strokeW
                    color = Color.argb(120, 255, 255, 255)
                }
                canvas.drawPath(innerPath, border)
            }
            IconPackMode.LINE_ART -> {
                // Real 3x3 Sobel edge-detection contour pass rendered ONCE off-thread & cached
                val edgeBitmap = renderSobelLineArt(drawable, sizePx)
                canvas.save()
                canvas.clipPath(clipPath)
                canvas.drawColor(Color.rgb(10, 10, 10))
                canvas.drawBitmap(edgeBitmap, 0f, 0f, null)
                canvas.restore()
                edgeBitmap.recycle()

                val strokeW = (sizeF * 0.022f).coerceAtLeast(1.2f)
                val borderBounds = RectF(strokeW, strokeW, sizeF - strokeW, sizeF - strokeW)
                val borderPath = buildMaskPath(maskShape, borderBounds, sizeF - strokeW * 2f)
                val border = Paint(strokePaint).apply {
                    strokeWidth = strokeW
                    color = Color.argb(90, 255, 255, 255)
                }
                canvas.drawPath(borderPath, border)
            }
        }

        return bitmap
    }

    private fun renderSobelLineArt(drawable: Drawable, sizePx: Int): Bitmap {
        val work = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val c = Canvas(work)
        val inset = (sizePx * 0.14f).toInt()
        drawable.setBounds(inset, inset, sizePx - inset, sizePx - inset)
        drawable.draw(c)

        val src = IntArray(sizePx * sizePx)
        val dst = IntArray(sizePx * sizePx)
        val lum = IntArray(sizePx * sizePx)
        work.getPixels(src, 0, sizePx, 0, 0, sizePx, sizePx)

        for (i in src.indices) {
            val px = src[i]
            val a = (px ushr 24) and 0xFF
            if (a < 24) {
                lum[i] = 0
            } else {
                val r = (px ushr 16) and 0xFF
                val g = (px ushr 8) and 0xFF
                val b = px and 0xFF
                lum[i] = (r * 30 + g * 59 + b * 11) / 100
            }
        }

        for (y in 1 until sizePx - 1) {
            val row = y * sizePx
            for (x in 1 until sizePx - 1) {
                val idx = row + x
                val tl = lum[idx - sizePx - 1]
                val tc = lum[idx - sizePx]
                val tr = lum[idx - sizePx + 1]
                val ml = lum[idx - 1]
                val mr = lum[idx + 1]
                val bl = lum[idx + sizePx - 1]
                val bc = lum[idx + sizePx]
                val br = lum[idx + sizePx + 1]

                val gx = -tl + tr - 2 * ml + 2 * mr - bl + br
                val gy = -tl - 2 * tc - tr + bl + 2 * bc + br
                val mag = (kotlin.math.abs(gx) + kotlin.math.abs(gy)).coerceAtMost(510)
                if (mag > 48) {
                    val alpha = ((mag - 48) * 255 / 260).coerceIn(0, 255)
                    dst[idx] = (alpha shl 24) or 0x00F5F5F5
                }
            }
        }

        work.setPixels(dst, 0, sizePx, 0, 0, sizePx, sizePx)
        return work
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
