package app.aether.core.system.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import app.aether.core.model.WallpaperLibraryItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.util.Collections
import java.util.LinkedHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.max

/**
 * Full personal wallpaper library manager for Phase 5:
 * - Zero storage permissions required (uses Android Photo Picker / SAF URIs)
 * - Copies imported JPG, JPEG, PNG, and WebP photos safely into app-private storage
 * - Generates cached 360px JPEG thumbnails off the main thread
 * - Extracts vibrant, contrast-safe primary & secondary accent colors in pure Kotlin
 * - Maintains bounded LRU memory caches for thumbnails and full-resolution bitmaps
 * - Migrates legacy slot-based wallpapers automatically on first load
 */
@Singleton
class WallpaperLibraryManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val libraryDir: File
        get() = File(context.filesDir, "wallpaper_library").apply { if (!exists()) mkdirs() }

    private val thumbsDir: File
        get() = File(libraryDir, "thumbs").apply { if (!exists()) mkdirs() }

    private val indexFile: File
        get() = File(libraryDir, "library.json")

    private val mutex = Mutex()

    private val thumbnailCache: MutableMap<String, Bitmap> = Collections.synchronizedMap(
        object : LinkedHashMap<String, Bitmap>(24, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean =
                size > MAX_CACHED_THUMBS
        },
    )

    private val fullBitmapCache: MutableMap<String, Bitmap> = Collections.synchronizedMap(
        object : LinkedHashMap<String, Bitmap>(4, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Bitmap>?): Boolean =
                size > MAX_CACHED_FULL
        },
    )

    private val _items = MutableStateFlow<List<WallpaperLibraryItem>>(emptyList())
    val items: StateFlow<List<WallpaperLibraryItem>> = _items.asStateFlow()

    @Volatile
    private var loaded = false

    suspend fun ensureLoaded() = withContext(Dispatchers.IO) {
        if (loaded) return@withContext
        mutex.withLock {
            if (loaded) return@withLock
            val existing = readIndexInternal().toMutableList()
            val migrated = migrateLegacySlotWallpapers(existing)
            if (migrated) {
                writeIndexInternal(existing)
            }
            _items.value = existing.sortedByDescending { max(it.lastAppliedAtMs, it.addedAtMs) }
            loaded = true
        }
    }

    suspend fun saveStagedDraftToLibrary(
        draft: WallpaperStorageManager.StagedWallpaper,
        displayNameHint: String? = null,
    ): Result<WallpaperLibraryItem> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            ensureLoaded()
            val source = File(draft.draftPath)
            require(source.exists() && source.isFile) { "Preview image file no longer exists." }

            val now = System.currentTimeMillis()
            val id = "wp_$now"
            val target = File(libraryDir, "$id.${draft.extension}")

            source.inputStream().use { input ->
                FileOutputStream(target).use { out ->
                    input.copyTo(out)
                    out.flush()
                }
            }
            source.delete()

            val thumbFile = File(thumbsDir, "$id.jpg")
            writeThumbnail(draft.previewBitmap, thumbFile)
            val (accentArgb, secondaryArgb) = extractAccentColors(draft.previewBitmap)

            val cleanName = displayNameHint
                ?.substringBeforeLast('.')
                ?.replace('_', ' ')
                ?.replace('-', ' ')
                ?.trim()
                ?.take(36)
                ?.ifBlank { null }
                ?: "Gallery ${draft.formatLabel}"

            val item = WallpaperLibraryItem(
                id = id,
                displayName = cleanName,
                filePath = target.absolutePath,
                thumbnailPath = thumbFile.absolutePath,
                formatLabel = draft.formatLabel,
                widthPx = draft.previewBitmap.width,
                heightPx = draft.previewBitmap.height,
                sizeBytes = target.length(),
                accentColorArgb = accentArgb,
                secondaryColorArgb = secondaryArgb,
                addedAtMs = now,
                lastAppliedAtMs = now,
            )

            fullBitmapCache[target.absolutePath] = draft.previewBitmap
            upsertItem(item)
            item
        }
    }

    suspend fun importUriToLibrary(
        uri: Uri,
        maxEdgePx: Int = WallpaperStorageManager.DEFAULT_MAX_EDGE_PX,
    ): Result<WallpaperLibraryItem> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            ensureLoaded()
            val rawName = queryDisplayName(uri)
            val format = detectImageFormat(uri)

            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: error("Unable to open selected image.")

            require(bounds.outWidth > 0 && bounds.outHeight > 0) {
                "Unsupported image. Please choose a valid JPG, PNG, JPEG, or WebP image."
            }

            val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxEdgePx)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opts)
                }
            } catch (_: OutOfMemoryError) {
                val retryOpts = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize * 2
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, retryOpts)
                }
            } ?: error("Unable to decode selected image.")

            val rotated = try {
                val deg = readExifRotation(uri)
                if (deg != 0f) {
                    val m = Matrix().apply { postRotate(deg) }
                    Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, m, true)
                        .also { if (it !== decoded) decoded.recycle() }
                } else decoded
            } catch (_: Throwable) {
                decoded
            }

            val scaled = scaleDownIfNeeded(rotated, maxEdgePx)
            if (scaled !== rotated) rotated.recycle()

            val now = System.currentTimeMillis()
            val id = "wp_$now"
            val target = File(libraryDir, "$id.${format.extension}")
            val temp = File(libraryDir, "$id.tmp")

            try {
                FileOutputStream(temp).use { out ->
                    check(scaled.compress(format.compressFormat, format.quality, out)) {
                        "Failed to process ${format.label} image."
                    }
                    out.flush()
                }
                check(temp.renameTo(target)) { "Failed to save wallpaper to library." }
            } finally {
                if (temp.exists()) temp.delete()
            }

            val thumbFile = File(thumbsDir, "$id.jpg")
            writeThumbnail(scaled, thumbFile)
            val (accentArgb, secondaryArgb) = extractAccentColors(scaled)

            val cleanName = rawName
                ?.substringBeforeLast('.')
                ?.replace('_', ' ')
                ?.replace('-', ' ')
                ?.trim()
                ?.take(36)
                ?.ifBlank { null }
                ?: "Gallery ${format.label}"

            val item = WallpaperLibraryItem(
                id = id,
                displayName = cleanName,
                filePath = target.absolutePath,
                thumbnailPath = thumbFile.absolutePath,
                formatLabel = format.label,
                widthPx = scaled.width,
                heightPx = scaled.height,
                sizeBytes = target.length(),
                accentColorArgb = accentArgb,
                secondaryColorArgb = secondaryArgb,
                addedAtMs = now,
                lastAppliedAtMs = 0L,
            )

            fullBitmapCache[target.absolutePath] = scaled
            upsertItem(item)
            item
        }
    }

    suspend fun markApplied(id: String): WallpaperLibraryItem? = withContext(Dispatchers.IO) {
        ensureLoaded()
        mutex.withLock {
            val current = _items.value.toMutableList()
            val idx = current.indexOfFirst { it.id == id }
            if (idx < 0) return@withContext null
            val updated = current[idx].copy(lastAppliedAtMs = System.currentTimeMillis())
            current[idx] = updated
            val sorted = current.sortedByDescending { max(it.lastAppliedAtMs, it.addedAtMs) }
            writeIndexInternal(sorted)
            _items.value = sorted
            updated
        }
    }

    suspend fun renameWallpaper(id: String, newName: String): Result<WallpaperLibraryItem> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            ensureLoaded()
            val clean = newName.trim().take(36)
            require(clean.isNotEmpty()) { "Wallpaper name cannot be empty." }
            mutex.withLock {
                val current = _items.value.toMutableList()
                val idx = current.indexOfFirst { it.id == id }
                require(idx >= 0) { "Wallpaper not found." }
                val updated = current[idx].copy(displayName = clean)
                current[idx] = updated
                writeIndexInternal(current)
                _items.value = current
                updated
            }
        }
    }

    suspend fun deleteWallpaper(id: String): Result<WallpaperLibraryItem?> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            ensureLoaded()
            mutex.withLock {
                val current = _items.value.toMutableList()
                val idx = current.indexOfFirst { it.id == id }
                if (idx < 0) return@withLock null
                val removed = current.removeAt(idx)
                thumbnailCache.remove(removed.thumbnailPath)
                fullBitmapCache.remove(removed.filePath)
                runCatchingCancellable { File(removed.filePath).delete() }
                runCatchingCancellable { File(removed.thumbnailPath).delete() }
                writeIndexInternal(current)
                _items.value = current
                removed
            }
        }
    }

    suspend fun loadThumbnail(item: WallpaperLibraryItem): Bitmap? = withContext(Dispatchers.IO) {
        thumbnailCache[item.thumbnailPath]?.takeIf { !it.isRecycled }?.let { return@withContext it }
        val thumbFile = File(item.thumbnailPath)
        if (thumbFile.exists() && thumbFile.isFile) {
            val bmp = runCatching { BitmapFactory.decodeFile(thumbFile.absolutePath) }.getOrNull()
            if (bmp != null) {
                thumbnailCache[item.thumbnailPath] = bmp
                return@withContext bmp
            }
        }
        // Regenerate thumbnail lazily if missing
        val srcFile = File(item.filePath)
        if (!srcFile.exists()) return@withContext null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(srcFile.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
        val opts = BitmapFactory.Options().apply {
            inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, THUMB_MAX_EDGE_PX)
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        val decoded = runCatching { BitmapFactory.decodeFile(srcFile.absolutePath, opts) }.getOrNull() ?: return@withContext null
        val thumb = scaleDownIfNeeded(decoded, THUMB_MAX_EDGE_PX)
        if (thumb !== decoded) decoded.recycle()
        runCatching { writeThumbnail(thumb, thumbFile) }
        thumbnailCache[item.thumbnailPath] = thumb
        thumb
    }

    suspend fun loadFullBitmap(
        path: String?,
        maxEdgePx: Int = WallpaperStorageManager.DEFAULT_MAX_EDGE_PX,
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        fullBitmapCache[path]?.takeIf { !it.isRecycled }?.let { return@withContext it }
        val file = File(path)
        if (!file.exists() || !file.isFile) return@withContext null

        val bmp = runCatching {
            val source = ImageDecoder.createSource(file)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = false
                val w = info.size.width
                val h = info.size.height
                val longest = max(w, h)
                if (longest > maxEdgePx && maxEdgePx > 0) {
                    val ratio = maxEdgePx.toFloat() / longest.toFloat()
                    decoder.setTargetSize(
                        (w * ratio).toInt().coerceAtLeast(1),
                        (h * ratio).toInt().coerceAtLeast(1),
                    )
                }
            }
        }.getOrNull() ?: run {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null
            val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxEdgePx)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            try {
                BitmapFactory.decodeFile(file.absolutePath, opts)
            } catch (_: OutOfMemoryError) {
                runCatching {
                    BitmapFactory.decodeFile(
                        file.absolutePath,
                        BitmapFactory.Options().apply {
                            inSampleSize = sampleSize * 2
                            inPreferredConfig = Bitmap.Config.RGB_565
                        },
                    )
                }.getOrNull()
            } catch (_: Throwable) {
                null
            }
        }
        if (bmp != null) fullBitmapCache[path] = bmp
        bmp
    }

    fun queryDisplayNameForUri(uri: Uri): String? = queryDisplayName(uri)

    fun extractColorsFromBitmap(bitmap: Bitmap): Pair<Long, Long> = extractAccentColors(bitmap)

    fun onTrimMemory(aggressive: Boolean) {
        if (aggressive) {
            thumbnailCache.clear()
            fullBitmapCache.clear()
        } else {
            fullBitmapCache.clear()
        }
    }

    suspend fun clearAll() = withContext(Dispatchers.IO) {
        mutex.withLock {
            thumbnailCache.clear()
            fullBitmapCache.clear()
            libraryDir.deleteRecursively()
            _items.value = emptyList()
            loaded = true
        }
    }

    private suspend fun upsertItem(item: WallpaperLibraryItem) {
        mutex.withLock {
            val current = _items.value.filterNot { it.id == item.id }.toMutableList()
            current.add(0, item)
            val sorted = current.sortedByDescending { max(it.lastAppliedAtMs, it.addedAtMs) }
            writeIndexInternal(sorted)
            _items.value = sorted
        }
    }

    private fun readIndexInternal(): List<WallpaperLibraryItem> {
        val file = indexFile
        if (!file.exists() || !file.isFile) return emptyList()
        return runCatching {
            json.decodeFromString<List<WallpaperLibraryItem>>(file.readText())
                .filter { File(it.filePath).exists() }
        }.getOrDefault(emptyList())
    }

    private fun writeIndexInternal(list: List<WallpaperLibraryItem>) {
        val tmp = File(libraryDir, "library.json.tmp")
        tmp.writeText(json.encodeToString(list))
        if (!tmp.renameTo(indexFile)) {
            indexFile.writeText(json.encodeToString(list))
            tmp.delete()
        }
    }

    private fun migrateLegacySlotWallpapers(existing: MutableList<WallpaperLibraryItem>): Boolean {
        val legacyRoot = File(context.filesDir, "wallpapers")
        if (!legacyRoot.exists()) return false
        var changed = false
        listOf("home", "drawer").forEach { slot ->
            val dir = File(legacyRoot, slot)
            dir.listFiles()?.forEach { file ->
                if (file.isFile && existing.none { it.filePath == file.absolutePath }) {
                    val id = "legacy_${slot}_${file.lastModified()}"
                    val ext = file.extension.lowercase().ifBlank { "jpg" }
                    val target = File(libraryDir, "$id.$ext")
                    runCatching {
                        file.copyTo(target, overwrite = true)
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        BitmapFactory.decodeFile(target.absolutePath, bounds)
                        val opts = BitmapFactory.Options().apply {
                            inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, THUMB_MAX_EDGE_PX)
                            inPreferredConfig = Bitmap.Config.RGB_565
                        }
                        val bmp = BitmapFactory.decodeFile(target.absolutePath, opts)
                        val thumbFile = File(thumbsDir, "$id.jpg")
                        val colors = if (bmp != null) {
                            writeThumbnail(bmp, thumbFile)
                            val extracted = extractAccentColors(bmp)
                            bmp.recycle()
                            extracted
                        } else null to null
                        existing.add(
                            WallpaperLibraryItem(
                                id = id,
                                displayName = if (slot == "home") "Saved Home Photo" else "Saved Drawer Photo",
                                filePath = target.absolutePath,
                                thumbnailPath = thumbFile.absolutePath,
                                formatLabel = ext.uppercase(),
                                widthPx = bounds.outWidth,
                                heightPx = bounds.outHeight,
                                sizeBytes = target.length(),
                                accentColorArgb = colors.first,
                                secondaryColorArgb = colors.second,
                                addedAtMs = file.lastModified(),
                                lastAppliedAtMs = file.lastModified(),
                            ),
                        )
                        changed = true
                    }
                }
            }
        }
        return changed
    }

    private fun writeThumbnail(source: Bitmap, target: File) {
        val thumb = scaleDownIfNeeded(source, THUMB_MAX_EDGE_PX)
        val tmp = File(thumbsDir, "${target.name}.tmp")
        try {
            FileOutputStream(tmp).use { out ->
                thumb.compress(Bitmap.CompressFormat.JPEG, 82, out)
                out.flush()
            }
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
        } finally {
            if (tmp.exists()) tmp.delete()
            if (thumb !== source && !thumb.isRecycled) thumb.recycle()
        }
    }

    /**
     * Pure-Kotlin vibrancy-weighted hue histogram color extractor.
     * Samples a tiny 48x48 grid and returns two harmonious, high-contrast ARGB Long accents.
     */
    private fun extractAccentColors(bitmap: Bitmap): Pair<Long, Long> {
        val sampleSize = 48
        val tiny = runCatching {
            Bitmap.createScaledBitmap(bitmap, sampleSize, sampleSize, true)
        }.getOrNull() ?: return DEFAULT_ACCENT_ARGB to DEFAULT_SECONDARY_ARGB

        val pixels = IntArray(tiny.width * tiny.height)
        tiny.getPixels(pixels, 0, tiny.width, 0, 0, tiny.width, tiny.height)
        if (tiny !== bitmap) tiny.recycle()

        val bins = 24 // 15 deg per bucket
        val weights = FloatArray(bins)
        val satSums = FloatArray(bins)
        val valSums = FloatArray(bins)
        val counts = IntArray(bins)
        val hsv = FloatArray(3)

        for (px in pixels) {
            AndroidColor.colorToHSV(px, hsv)
            val s = hsv[1]
            val v = hsv[2]
            if (s < 0.16f || v < 0.16f || v > 0.96f) continue
            val bin = ((hsv[0] / 360f) * bins).toInt().coerceIn(0, bins - 1)
            val w = s * (1f - abs(v - 0.62f))
            weights[bin] += w
            satSums[bin] += s
            valSums[bin] += v
            counts[bin]++
        }

        val topBin = weights.indices.maxByOrNull { weights[it] } ?: 0
        if (weights[topBin] <= 0.01f || counts[topBin] == 0) {
            return DEFAULT_ACCENT_ARGB to DEFAULT_SECONDARY_ARGB
        }

        val primaryHue = (topBin + 0.5f) * (360f / bins)
        val primarySat = (satSums[topBin] / counts[topBin]).coerceIn(0.48f, 0.85f)
        val primaryVal = (valSums[topBin] / counts[topBin]).coerceIn(0.76f, 0.96f)
        val primaryColor = AndroidColor.HSVToColor(floatArrayOf(primaryHue, primarySat, primaryVal))

        // Pick best distinct secondary bin (>= 35 deg away), fallback to +40 deg analogous shift
        var secondBin = -1
        var secondWeight = 0f
        for (i in 0 until bins) {
            val hueDiff = minHueDiff(i, topBin, bins)
            if (hueDiff >= 3 && weights[i] > secondWeight) {
                secondWeight = weights[i]
                secondBin = i
            }
        }
        val secondaryColor = if (secondBin >= 0 && secondWeight > weights[topBin] * 0.25f) {
            val secHue = (secondBin + 0.5f) * (360f / bins)
            val secSat = (satSums[secondBin] / counts[secondBin]).coerceIn(0.46f, 0.84f)
            AndroidColor.HSVToColor(floatArrayOf(secHue, secSat, 0.90f))
        } else {
            val secHue = (primaryHue + 40f) % 360f
            AndroidColor.HSVToColor(floatArrayOf(secHue, (primarySat * 0.92f).coerceIn(0.42f, 0.80f), 0.92f))
        }

        return (primaryColor.toLong() and 0xFFFFFFFFL) to (secondaryColor.toLong() and 0xFFFFFFFFL)
    }

    private fun minHueDiff(a: Int, b: Int, bins: Int): Int {
        val d = abs(a - b)
        return minOf(d, bins - d)
    }

    private data class FormatSpec(
        val extension: String,
        val label: String,
        val compressFormat: Bitmap.CompressFormat,
        val quality: Int,
    )

    private fun detectImageFormat(uri: Uri): FormatSpec {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()?.lowercase().orEmpty()
        val path = uri.lastPathSegment?.lowercase().orEmpty()
        return when {
            mime.contains("png") || path.endsWith(".png") -> FormatSpec(
                "png", "PNG", Bitmap.CompressFormat.PNG, 100,
            )
            mime.contains("webp") || path.endsWith(".webp") -> FormatSpec(
                "webp",
                "WebP",
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Bitmap.CompressFormat.WEBP_LOSSY
                else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                },
                92,
            )
            else -> FormatSpec("jpg", "JPEG", Bitmap.CompressFormat.JPEG, 94)
        }
    }

    private fun readExifRotation(uri: Uri): Float =
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
    }.getOrNull()

    private fun computeInSampleSize(width: Int, height: Int, maxEdge: Int): Int {
        var sample = 1
        var longest = max(width, height)
        while (longest / 2 >= maxEdge) {
            sample *= 2
            longest /= 2
        }
        return sample
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxEdge: Int): Bitmap {
        val longest = max(bitmap.width, bitmap.height)
        if (longest <= maxEdge) return bitmap
        val ratio = maxEdge.toFloat() / longest.toFloat()
        val w = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val h = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, w, h, true)
    }

    private inline fun <T> runCatchingCancellable(block: () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (ce: CancellationException) {
            throw ce
        } catch (t: Throwable) {
            Result.failure(t)
        }

    companion object {
        private const val THUMB_MAX_EDGE_PX = 360
        private const val MAX_CACHED_THUMBS = 16
        private const val MAX_CACHED_FULL = 2
        const val DEFAULT_ACCENT_ARGB = 0xFF4F9EFFL
        const val DEFAULT_SECONDARY_ARGB = 0xFF22D3EEL
    }
}
