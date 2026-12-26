package app.aether.core.system.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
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
 * custom wallpapers (JPG, JPEG, PNG, WebP) with safe draft staging and per-slot caching.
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
        runCatching {
            val format = detectImageFormat(uri)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: error("Unable to open selected image.")

            require(bounds.outWidth > 0 && bounds.outHeight > 0) {
                "Unsupported image. Please choose a valid JPG, PNG, JPEG, or WebP image."
            }

            val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxEdgePx)
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            val decoded = try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOptions)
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
                val rotationDegrees = readExifRotation(uri)
                if (rotationDegrees != 0f) {
                    val matrix = Matrix().apply { postRotate(rotationDegrees) }
                    Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
                        .also { if (it !== decoded) decoded.recycle() }
                } else {
                    decoded
                }
            } catch (_: Throwable) {
                decoded
            }

            val scaled = scaleDownIfNeeded(rotated, maxEdgePx)
            if (scaled !== rotated) rotated.recycle()

            val dir = draftsDir
            dir.listFiles()?.forEach { it.delete() }

            val ts = System.currentTimeMillis()
            val draftFile = File(dir, "draft_$ts.${format.extension}")
            val tempFile = File(dir, "draft_$ts.tmp")

            try {
                FileOutputStream(tempFile).use { out ->
                    check(scaled.compress(format.compressFormat, format.quality, out)) {
                        "Failed to process ${format.label} wallpaper."
                    }
                    out.flush()
                }
                check(tempFile.renameTo(draftFile)) { "Failed to stage wallpaper preview." }
            } finally {
                if (tempFile.exists()) tempFile.delete()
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
        runCatching {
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
        draftsDir.listFiles()?.forEach { it.delete() }
    }

    suspend fun loadBitmap(
        path: String?,
        version: Long,
        slot: String = SLOT_HOME,
        maxEdgePx: Int = DEFAULT_MAX_EDGE_PX,
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        val file = File(path)
        if (!file.exists() || !file.isFile) return@withContext null

        val key = "${file.absolutePath}|$version|${file.lastModified()}"
        bitmapCache[slot]?.let { (cachedKey, cachedBmp) ->
            if (cachedKey == key && !cachedBmp.isRecycled) return@withContext cachedBmp
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

        val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxEdgePx)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = try {
            BitmapFactory.decodeFile(file.absolutePath, opts)
        } catch (_: OutOfMemoryError) {
            val retryOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize * 2
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            runCatching { BitmapFactory.decodeFile(file.absolutePath, retryOpts) }.getOrNull()
        } catch (_: Throwable) {
            null
        }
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
            draftsDir.listFiles()?.forEach { it.delete() }
            bitmapCache.clear()
        } else {
            slotDir(slot).listFiles()?.forEach { it.delete() }
            bitmapCache.remove(slot)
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

    private fun readExifRotation(uri: Uri): Float {
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            when (
                exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            ) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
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

    companion object {
        const val DEFAULT_MAX_EDGE_PX = 2560
        const val SLOT_HOME = "home"
        const val SLOT_DRAWER = "drawer"
    }
}
