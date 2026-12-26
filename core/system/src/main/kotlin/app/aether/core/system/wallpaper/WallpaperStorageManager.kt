package app.aether.core.system.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

/**
 * Offline-first internal storage manager for user-selected gallery wallpapers.
 * Copies images selected via Android Photo Picker / SAF into app-private storage
 * with safe downsampling and EXIF rotation handling so wallpapers persist reliably
 * across launcher restarts without requiring storage permissions.
 */
@Singleton
class WallpaperStorageManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    data class ImportedWallpaper(
        val path: String,
        val version: Long,
    )

    private val wallpapersDir: File
        get() = File(context.filesDir, "wallpapers").apply { if (!exists()) mkdirs() }

    @Volatile
    private var cachedKey: String? = null

    @Volatile
    private var cachedBitmap: Bitmap? = null

    /**
     * Imports an image [uri] into app-private storage, safely downsampled to [maxEdgePx]
     * and rotated per EXIF orientation. Replaces any previously imported custom wallpaper.
     */
    suspend fun importFromUri(
        uri: Uri,
        maxEdgePx: Int = DEFAULT_MAX_EDGE_PX,
    ): Result<ImportedWallpaper> = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: error("Unable to open selected image.")

            require(bounds.outWidth > 0 && bounds.outHeight > 0) {
                "Selected file is not a valid image."
            }

            val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxEdgePx)
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }

            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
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

            val dir = wallpapersDir
            val version = System.currentTimeMillis()
            val target = File(dir, "custom_wallpaper_$version.jpg")
            val temp = File(dir, "custom_wallpaper_$version.tmp")

            try {
                FileOutputStream(temp).use { out ->
                    check(scaled.compress(Bitmap.CompressFormat.JPEG, 92, out)) {
                        "Failed to compress wallpaper image."
                    }
                    out.flush()
                }
                check(temp.renameTo(target)) { "Failed to persist wallpaper file." }
            } finally {
                if (temp.exists()) temp.delete()
                scaled.recycle()
            }

            // Clean up older custom wallpaper files so storage never grows unbounded.
            dir.listFiles()?.forEach { file ->
                if (file.absolutePath != target.absolutePath) {
                    file.delete()
                }
            }

            invalidateCache()
            ImportedWallpaper(path = target.absolutePath, version = version)
        }
    }

    /**
     * Loads the persisted wallpaper bitmap from internal app storage, reusing a single-slot cache.
     */
    suspend fun loadBitmap(
        path: String?,
        version: Long,
        maxEdgePx: Int = DEFAULT_MAX_EDGE_PX,
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        val file = File(path)
        if (!file.exists() || !file.isFile) return@withContext null

        val key = "${file.absolutePath}|$version|${file.lastModified()}"
        val current = cachedBitmap
        if (key == cachedKey && current != null && !current.isRecycled) {
            return@withContext current
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

        val opts = BitmapFactory.Options().apply {
            inSampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, maxEdgePx)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = runCatching { BitmapFactory.decodeFile(file.absolutePath, opts) }.getOrNull()
        if (decoded != null) {
            cachedKey = key
            cachedBitmap = decoded
        }
        decoded
    }

    /**
     * Removes any imported custom wallpaper from app-private storage.
     */
    suspend fun clearCustomWallpaper() = withContext(Dispatchers.IO) {
        wallpapersDir.listFiles()?.forEach { it.delete() }
        invalidateCache()
    }

    fun invalidateCache() {
        cachedKey = null
        cachedBitmap = null
    }

    private fun readExifRotation(uri: Uri): Float {
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            when (
                exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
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
    }
}
