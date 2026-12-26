package app.aether.core.system.fonts

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Offline-first internal storage manager for user-imported TTF and OTF fonts.
 * Validates font magic bytes and verifies Android Typeface decoding before persisting
 * to app-private storage so custom fonts survive launcher restarts safely.
 */
@Singleton
class CustomFontStorageManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    data class ImportedFont(
        val path: String,
        val displayName: String,
        val version: Long,
    )

    private val fontsDir: File
        get() = File(context.filesDir, "fonts").apply { if (!exists()) mkdirs() }

    @Volatile
    private var cachedKey: String? = null

    @Volatile
    private var cachedTypeface: Typeface? = null

    suspend fun importFromUri(uri: Uri): Result<ImportedFont> = withContext(Dispatchers.IO) {
        runCatching {
            val rawName = queryDisplayName(uri) ?: "CustomFont.ttf"
            val lower = rawName.lowercase()
            val ext = when {
                lower.endsWith(".otf") -> "otf"
                lower.endsWith(".ttf") -> "ttf"
                else -> "ttf"
            }

            val bytes = context.contentResolver.openInputStream(uri)?.use { stream ->
                val buffer = ByteArray(16 * 1024)
                val out = ByteArrayOutputStream(64 * 1024)
                var total = 0
                while (true) {
                    val read = stream.read(buffer)
                    if (read <= 0) break
                    total += read
                    require(total <= MAX_FONT_BYTES) { "Font file exceeds 15 MB limit." }
                    out.write(buffer, 0, read)
                }
                val data = out.toByteArray()
                require(data.isNotEmpty()) { "Selected font file is empty." }
                data
            } ?: error("Unable to open selected font file.")

            require(isValidFontHeader(bytes)) {
                "Unsupported file. Please choose a valid .ttf or .otf font file."
            }

            val dir = fontsDir
            val version = System.currentTimeMillis()
            val target = File(dir, "custom_font_$version.$ext")
            val temp = File(dir, "custom_font_$version.tmp")

            try {
                FileOutputStream(temp).use { out ->
                    out.write(bytes)
                    out.flush()
                }
                // Validate that Android can actually parse and render this typeface.
                val parsed = Typeface.createFromFile(temp)
                require(parsed !== Typeface.DEFAULT) {
                    "Could not decode this font file. Try another .ttf or .otf font."
                }
                check(temp.renameTo(target)) { "Failed to persist font file." }
            } finally {
                if (temp.exists()) temp.delete()
            }

            dir.listFiles()?.forEach { file ->
                if (file.absolutePath != target.absolutePath) {
                    file.delete()
                }
            }

            val cleanLabel = rawName
                .substringBeforeLast('.')
                .replace('_', ' ')
                .replace('-', ' ')
                .trim()
                .ifBlank { "Custom Font" }

            invalidateCache()
            ImportedFont(
                path = target.absolutePath,
                displayName = cleanLabel,
                version = version,
            )
        }
    }

    suspend fun loadTypeface(path: String?, version: Long): Typeface? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        val file = File(path)
        if (!file.exists() || !file.isFile) return@withContext null

        val key = "${file.absolutePath}|$version|${file.lastModified()}"
        cachedTypeface?.let { existing ->
            if (key == cachedKey) return@withContext existing
        }

        val loaded = runCatching { Typeface.createFromFile(file) }.getOrNull()
        if (loaded != null) {
            cachedKey = key
            cachedTypeface = loaded
        }
        loaded
    }

    suspend fun clearCustomFont() = withContext(Dispatchers.IO) {
        fontsDir.listFiles()?.forEach { it.delete() }
        invalidateCache()
    }

    fun onTrimMemory(aggressive: Boolean) {
        if (aggressive) invalidateCache()
    }

    fun invalidateCache() {
        cachedKey = null
        cachedTypeface = null
    }

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()

    private fun isValidFontHeader(bytes: ByteArray): Boolean {
        if (bytes.size < 4) return false
        val b0 = bytes[0].toInt() and 0xFF
        val b1 = bytes[1].toInt() and 0xFF
        val b2 = bytes[2].toInt() and 0xFF
        val b3 = bytes[3].toInt() and 0xFF
        val isTrueType = b0 == 0x00 && b1 == 0x01 && b2 == 0x00 && b3 == 0x00
        val isAppleTrue = b0 == 't'.code && b1 == 'r'.code && b2 == 'u'.code && b3 == 'e'.code
        val isOpenType = b0 == 'O'.code && b1 == 'T'.code && b2 == 'T'.code && b3 == 'O'.code
        val isCollection = b0 == 't'.code && b1 == 't'.code && b2 == 'c'.code && b3 == 'f'.code
        return isTrueType || isAppleTrue || isOpenType || isCollection
    }

    companion object {
        const val MAX_FONT_BYTES = 15 * 1024 * 1024
    }
}
