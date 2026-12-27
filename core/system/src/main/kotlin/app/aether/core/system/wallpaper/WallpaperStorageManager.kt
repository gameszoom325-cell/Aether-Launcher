package app.aether.core.system.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

/**
 * Offline-first internal storage manager supporting separate Home & App Drawer
 * custom wallpapers (JPG, JPEG, PNG, WebP, and HEIC/HEIF via ImageDecoder).
 *
 * Key reliability guarantees:
 * - Copies the selected content URI into app-private cache in ONE single stream read
 *   (fixes multi-open failures on Google Photos, cloud, and ephemeral Photo Picker URIs).
 * - Uses Android's native ImageDecoder (API 29+) with software allocation for EXIF orientation,
 *   color spaces, WebP/PNG/JPEG/HEIC, and safe downsampling; falls back to BitmapFactory on the
 *   local copied file (never re-opens the URI).
 * - Cleans old drafts strictly AFTER the new draft is written and verified.
 */
@Singleton
class WallpaperStorageManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    data class ImportedWallpaper(
        val path: String,
        val version: Long,
        val formatLabel: String = "JPEG",
    )

    data class StagedWallpaper(
        val draftPath: String,
        val extension: String,
        val formatLabel: String,
        val previewBitmap: Bitmap,
    )

    private val draftsDir: File
        get() = File(context.cacheDir, "wallpaper_drafts").apply { if (!exists()) mkdirs() }

    private fun slotDir(slot: String): File =
        File(context.filesDir, "wallpapers/$slot").apply { if (!exists()) mkdirs() }

    private val bitmapCache = ConcurrentHashMap<String, Pair<String, Bitmap>>()

    suspend fun stageDraftFromUri(
        uri: Uri,
        maxEdgePx: Int = DEFAULT_MAX_EDGE_PX,
    ): Result<StagedWallpaper> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            val dir = draftsDir
            val ts = System.currentTimeMillis()
            val rawTempFile = File(dir, "raw_$ts.tmp")
            val format = detectImageFormat(uri)

            // 1. Copy the content URI ONCE into app-private storage to avoid multi-open URI failures
            //    and survive temporary grant expiration on Photo Picker / cloud gallery providers.
            val copiedBytes = try {
                val input = try {
                    context.contentResolver.openInputStream(uri)
                } catch (se: SecurityException) {
                    error("Permission denied while reading the selected image. Please try choosing it again.")
                } ?: error("Unable to open the selected image. It may have been moved or deleted.")

                input.use { stream ->
                    FileOutputStream(rawTempFile).use { out ->
                        val count = stream.copyTo(out, bufferSize = 32 * 1024)
                        out.flush()
                        count
                    }
                }
            } catch (ce: CancellationException) {
                if (rawTempFile.exists()) rawTempFile.delete()
                throw ce
            } catch (t: Throwable) {
                if (rawTempFile.exists()) rawTempFile.delete()
                throw t
            }

            if (copiedBytes <= 0L || !rawTempFile.exists() || rawTempFile.length() == 0L) {
                if (rawTempFile.exists()) rawTempFile.delete()
                error("Selected image file is empty or inaccessible.")
            }

            // 2. Decode safely from the local file using ImageDecoder (handles EXIF, flips, WebP, HEIC)
            //    with a BitmapFactory fallback.
            val decoded = try {
                decodeWithImageDecoder(rawTempFile, maxEdgePx)
                    ?: decodeWithBitmapFactory(rawTempFile, maxEdgePx)
            } finally {
                if (rawTempFile.exists()) rawTempFile.delete()
            } ?: error("Unsupported or corrupted image. Please choose a valid JPG, JPEG, PNG, or WebP image.")

            val scaled = scaleDownIfNeeded(decoded, maxEdgePx)
            if (scaled !== decoded) decoded.recycle()

            // 3. Persist verified draft atomically, then remove stale previous drafts.
            val draftFile = File(dir, "draft_$ts.${format.extension}")
            val tempFile = File(dir, "draft_$ts.tmp")
            try {
                FileOutputStream(tempFile).use { out ->
                    check(scaled.compress(format.compressFormat, format.quality, out)) {
                        "Failed to encode ${format.label} wallpaper."
                    }
                    out.flush()
                }
                if (!tempFile.renameTo(draftFile)) {
                    tempFile.copyTo(draftFile, overwrite = true)
                    tempFile.delete()
                }
            } finally {
                if (tempFile.exists()) tempFile.delete()
            }

            dir.listFiles()?.forEach { file ->
                if (file.absolutePath != draftFile.absolutePath) {
                    runCatching { file.delete() }
                }
            }

            StagedWallpaper(
                draftPath = draftFile.absolutePath,
                extension = format.extension,
                formatLabel = format.label,
                previewBitmap = scaled,
            )
        }
    }

    suspend fun commitDraft(
        draft: StagedWallpaper,
        slot: String = SLOT_HOME,
    ): Result<ImportedWallpaper> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            val source = File(draft.draftPath)
            require(source.exists() && source.isFile) { "Preview file no longer exists." }

            val dir = slotDir(slot)
            val version = System.currentTimeMillis()
            val target = File(dir, "wallpaper_$version.${draft.extension}")

            source.inputStream().use { input ->
                FileOutputStream(target).use { output ->
                    input.copyTo(output)
                    output.flush()
                }
            }
            source.delete()

            dir.listFiles()?.forEach { file ->
                if (file.absolutePath != target.absolutePath) file.delete()
            }

            bitmapCache.remove(slot)
            ImportedWallpaper(
                path = target.absolutePath,
                version = version,
                formatLabel = draft.formatLabel,
            )
        }
    }

    suspend fun discardDraft(draft: StagedWallpaper?) = withContext(Dispatchers.IO) {
        if (draft != null) runCatching { File(draft.draftPath).delete() }
        draftsDir.listFiles()?.forEach { runCatching { it.delete() } }
    }

    suspend fun loadBitmap(
        path: String?,
        version: Long,
        slot: String = SLOT_HOME,
        maxEdgePx: Int = DEFAULT_MAX_EDGE_PX,
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        val file = File(path)
        if (!file.exists() || !file.isFile || file.length() == 0L) return@withContext null

        val key = "${file.absolutePath}|$version|${file.lastModified()}"
        bitmapCache[slot]?.let { (cachedKey, cachedBmp) ->
            if (cachedKey == key && !cachedBmp.isRecycled) return@withContext cachedBmp
        }

        val decoded = decodeWithImageDecoder(file, maxEdgePx)
            ?: decodeWithBitmapFactory(file, maxEdgePx)
        if (decoded != null) {
            bitmapCache[slot] = key to decoded
        }
        decoded
    }

    fun onTrimMemory(aggressive: Boolean) {
        if (aggressive) {
            bitmapCache.clear()
        } else {
            bitmapCache.remove(SLOT_DRAWER)
        }
    }

    suspend fun clearCustomWallpaper(slot: String? = null) = withContext(Dispatchers.IO) {
        if (slot == null) {
            File(context.filesDir, "wallpapers").deleteRecursively()
            draftsDir.listFiles()?.forEach { runCatching { it.delete() } }
            bitmapCache.clear()
        } else {
            slotDir(slot).listFiles()?.forEach { runCatching { it.delete() } }
            bitmapCache.remove(slot)
        }
    }

    private fun decodeWithImageDecoder(file: File, maxEdgePx: Int): Bitmap? {
        return try {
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
        } catch (_: OutOfMemoryError) {
            val halfEdge = (maxEdgePx / 2).coerceAtLeast(720)
            runCatching {
                val source = ImageDecoder.createSource(file)
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val w = info.size.width
                    val h = info.size.height
                    val longest = max(w, h)
                    if (longest > halfEdge) {
                        val ratio = halfEdge.toFloat() / longest.toFloat()
                        decoder.setTargetSize(
                            (w * ratio).toInt().coerceAtLeast(1),
                            (h * ratio).toInt().coerceAtLeast(1),
                        )
                    }
                }
            }.getOrNull()
        } catch (_: Throwable) {
            null
        }
    }

    private fun decodeWithBitmapFactory(file: File, maxEdgePx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching { BitmapFactory.decodeFile(file.absolutePath, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxEdgePx)
        val decoded = try {
            BitmapFactory.decodeFile(
                file.absolutePath,
                BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                },
            )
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
        } ?: return null

        return try {
            val matrix = readExifTransform(file)
            if (matrix != null) {
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                    .also { if (it !== decoded) decoded.recycle() }
            } else {
                decoded
            }
        } catch (_: Throwable) {
            decoded
        }
    }

    private data class ImageFormatSpec(
        val extension: String,
        val label: String,
        val compressFormat: Bitmap.CompressFormat,
        val quality: Int,
    )

    private fun detectImageFormat(uri: Uri): ImageFormatSpec {
        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull()?.lowercase().orEmpty()
        val path = uri.lastPathSegment?.lowercase().orEmpty()
        return when {
            mime.contains("png") || path.endsWith(".png") -> ImageFormatSpec(
                extension = "png",
                label = "PNG",
                compressFormat = Bitmap.CompressFormat.PNG,
                quality = 100,
            )
            mime.contains("webp") || path.endsWith(".webp") -> ImageFormatSpec(
                extension = "webp",
                label = "WebP",
                compressFormat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    Bitmap.CompressFormat.WEBP_LOSSY
                } else {
                    @Suppress("DEPRECATION")
                    Bitmap.CompressFormat.WEBP
                },
                quality = 92,
            )
            else -> ImageFormatSpec(
                extension = "jpg",
                label = "JPEG",
                compressFormat = Bitmap.CompressFormat.JPEG,
                quality = 94,
            )
        }
    }

    private fun readExifTransform(file: File): Matrix? {
        val orientation = runCatching {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        return Matrix().apply {
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> postScale(1f, -1f)
                ExifInterface.ORIENTATION_TRANSPOSE -> {
                    postRotate(90f)
                    postScale(-1f, 1f)
                }
                ExifInterface.ORIENTATION_TRANSVERSE -> {
                    postRotate(270f)
                    postScale(-1f, 1f)
                }
                else -> return null
            }
        }
    }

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
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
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
        const val DEFAULT_MAX_EDGE_PX = 2560
        const val SLOT_HOME = "home"
        const val SLOT_DRAWER = "drawer"
    }
}
