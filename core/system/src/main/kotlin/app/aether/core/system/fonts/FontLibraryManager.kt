package app.aether.core.system.fonts

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import app.aether.core.model.DownloadableFontSpec
import app.aether.core.model.ManagedFontRecord
import app.aether.core.model.ManagedFontSource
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
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Collections
import java.util.LinkedHashMap
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Full multi-font library manager supporting:
 * - On-demand HTTPS downloading of verified SIL OFL fonts with progress & error handling
 * - Multiple custom .TTF / .OTF font imports via native Android document picker
 * - Rename, delete, and persistent JSON metadata index (survives restarts)
 * - Real OpenType `fvar` table detection for variable fonts
 * - Bounded in-memory LRU Typeface cache (zero repeated file parsing)
 */
@Singleton
class FontLibraryManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val libraryDir: File
        get() = File(context.filesDir, "font_library").apply { if (!exists()) mkdirs() }

    private val indexFile: File
        get() = File(libraryDir, "library.json")

    private val mutex = Mutex()

    private val typefaceCache: MutableMap<String, Typeface> = Collections.synchronizedMap(
        object : LinkedHashMap<String, Typeface>(8, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Typeface>?): Boolean =
                size > MAX_CACHED_TYPEFACES
        },
    )

    private val _records = MutableStateFlow<List<ManagedFontRecord>>(emptyList())
    val records: StateFlow<List<ManagedFontRecord>> = _records.asStateFlow()

    @Volatile
    private var loaded = false

    suspend fun ensureLoaded() = withContext(Dispatchers.IO) {
        if (loaded) return@withContext
        mutex.withLock {
            if (loaded) return@withLock
            _records.value = readIndexInternal()
            loaded = true
        }
    }

    suspend fun downloadFont(
        spec: DownloadableFontSpec,
        onProgress: (Float) -> Unit,
    ): Result<ManagedFontRecord> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            ensureLoaded()
            val dir = libraryDir
            val ext = if (spec.downloadUrl.lowercase().contains(".otf")) "otf" else "ttf"
            val target = File(dir, "${spec.id}.$ext")
            val temp = File(dir, "${spec.id}.tmp")

            var conn: HttpURLConnection? = null
            try {
                onProgress(0.05f)
                conn = openFollowingRedirects(spec.downloadUrl)
                val status = conn.responseCode
                check(status in 200..299) { "Server returned HTTP $status. Please try again." }

                val totalLen = conn.contentLengthLong
                val bytes = conn.inputStream.use { input ->
                    val out = ByteArrayOutputStream(if (totalLen > 0) totalLen.toInt().coerceAtMost(MAX_FONT_BYTES) else 128 * 1024)
                    val buffer = ByteArray(16 * 1024)
                    var readTotal = 0L
                    while (true) {
                        val n = input.read(buffer)
                        if (n <= 0) break
                        readTotal += n
                        require(readTotal <= MAX_FONT_BYTES) { "Font file exceeds 15 MB limit." }
                        out.write(buffer, 0, n)
                        if (totalLen > 0) {
                            onProgress((readTotal.toFloat() / totalLen.toFloat()).coerceIn(0.08f, 0.92f))
                        }
                    }
                    out.toByteArray()
                }

                require(bytes.isNotEmpty()) { "Downloaded font file is empty." }
                require(isValidFontHeader(bytes)) { "Downloaded file is not a valid TTF or OTF font." }

                FileOutputStream(temp).use { out ->
                    out.write(bytes)
                    out.flush()
                }
                val parsed = runCatching { Typeface.createFromFile(temp) }.getOrNull()
                require(parsed != null && parsed !== Typeface.DEFAULT) {
                    "Downloaded font could not be verified by Android."
                }
                check(temp.renameTo(target)) { "Failed to store downloaded font." }

                val record = ManagedFontRecord(
                    id = spec.id,
                    displayName = spec.displayName,
                    category = spec.category.label,
                    source = ManagedFontSource.DOWNLOADED,
                    sourceLabel = "${spec.source} · ${spec.license}",
                    filePath = target.absolutePath,
                    sizeBytes = target.length(),
                    isVariable = spec.isVariable || hasVariableAxisTable(bytes),
                    addedAtMs = System.currentTimeMillis(),
                )
                typefaceCache[record.filePath] = parsed
                upsertRecord(record)
                onProgress(1f)
                record
            } finally {
                conn?.disconnect()
                if (temp.exists()) temp.delete()
            }
        }
    }

    suspend fun importFontFromUri(uri: Uri): Result<ManagedFontRecord> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            ensureLoaded()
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

            val dir = libraryDir
            val now = System.currentTimeMillis()
            val id = "imp_$now"
            val target = File(dir, "$id.$ext")
            val temp = File(dir, "$id.tmp")

            try {
                FileOutputStream(temp).use { out ->
                    out.write(bytes)
                    out.flush()
                }
                val parsed = runCatching { Typeface.createFromFile(temp) }.getOrNull()
                require(parsed != null && parsed !== Typeface.DEFAULT) {
                    "Could not parse this font file. It may be corrupted."
                }
                check(temp.renameTo(target)) { "Failed to save imported font file." }

                val cleanName = rawName
                    .substringBeforeLast('.')
                    .replace('_', ' ')
                    .replace('-', ' ')
                    .trim()
                    .ifBlank { "Custom Font" }

                val record = ManagedFontRecord(
                    id = id,
                    displayName = cleanName,
                    category = "Custom",
                    source = ManagedFontSource.IMPORTED,
                    sourceLabel = "Imported ${ext.uppercase()}",
                    filePath = target.absolutePath,
                    sizeBytes = target.length(),
                    isVariable = hasVariableAxisTable(bytes),
                    addedAtMs = now,
                )
                typefaceCache[record.filePath] = parsed
                upsertRecord(record)
                record
            } finally {
                if (temp.exists()) temp.delete()
            }
        }
    }

    suspend fun renameFont(id: String, newName: String): Result<ManagedFontRecord> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            ensureLoaded()
            val clean = newName.trim().take(40)
            require(clean.isNotEmpty()) { "Font name cannot be empty." }
            mutex.withLock {
                val current = _records.value.toMutableList()
                val idx = current.indexOfFirst { it.id == id }
                require(idx >= 0) { "Font not found in library." }
                val updated = current[idx].copy(displayName = clean)
                current[idx] = updated
                writeIndexInternal(current)
                _records.value = current
                updated
            }
        }
    }

    suspend fun deleteFont(id: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatchingCancellable {
            ensureLoaded()
            mutex.withLock {
                val current = _records.value.toMutableList()
                val idx = current.indexOfFirst { it.id == id }
                if (idx >= 0) {
                    val removed = current.removeAt(idx)
                    typefaceCache.remove(removed.filePath)
                    runCatchingCancellable { File(removed.filePath).delete() }
                    writeIndexInternal(current)
                    _records.value = current
                }
            }
        }
    }

    suspend fun loadTypeface(path: String?): Typeface? = withContext(Dispatchers.IO) {
        if (path.isNullOrBlank()) return@withContext null
        typefaceCache[path]?.let { return@withContext it }
        val file = File(path)
        if (!file.exists() || !file.isFile) return@withContext null
        val loadedTf = runCatching { Typeface.createFromFile(file) }.getOrNull() ?: return@withContext null
        if (loadedTf === Typeface.DEFAULT) return@withContext null
        typefaceCache[path] = loadedTf
        loadedTf
    }

    fun onTrimMemory(aggressive: Boolean) {
        if (aggressive) typefaceCache.clear()
    }

    private suspend fun upsertRecord(record: ManagedFontRecord) {
        mutex.withLock {
            val current = _records.value.filterNot { it.id == record.id }.toMutableList()
            current.add(0, record)
            writeIndexInternal(current)
            _records.value = current
        }
    }

    private fun readIndexInternal(): List<ManagedFontRecord> {
        val file = indexFile
        if (!file.exists() || !file.isFile) return emptyList()
        return runCatching {
            val list = json.decodeFromString<List<ManagedFontRecord>>(file.readText())
            list.filter { File(it.filePath).exists() }
        }.getOrDefault(emptyList())
    }

    private fun writeIndexInternal(list: List<ManagedFontRecord>) {
        val tmp = File(libraryDir, "library.json.tmp")
        tmp.writeText(json.encodeToString(list))
        if (!tmp.renameTo(indexFile)) {
            indexFile.writeText(json.encodeToString(list))
            tmp.delete()
        }
    }

    private fun openFollowingRedirects(startUrl: String, maxHops: Int = 5): HttpURLConnection {
        var currentUrl = startUrl
        repeat(maxHops) {
            val parsed = URL(currentUrl)
            require(parsed.protocol.equals("https", ignoreCase = true)) {
                "Only HTTPS font downloads are allowed."
            }
            val conn = (parsed.openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 15_000
                readTimeout = 20_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "AetherLauncher/Android")
            }
            conn.connect()
            val code = conn.responseCode
            if (code in 300..399) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                require(!loc.isNullOrBlank()) { "Invalid redirect from font host." }
                currentUrl = URL(parsed, loc).toString()
            } else {
                return conn
            }
        }
        error("Too many redirects while downloading font.")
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

    /**
     * Scans the SFNT table directory for the OpenType `fvar` tag indicating a variable font.
     */
    private fun hasVariableAxisTable(bytes: ByteArray): Boolean {
        if (bytes.size < 12) return false
        val numTables = ((bytes[4].toInt() and 0xFF) shl 8) or (bytes[5].toInt() and 0xFF)
        if (numTables <= 0 || numTables > 128) return false
        var offset = 12
        for (i in 0 until numTables) {
            if (offset + 4 > bytes.size) return false
            if (bytes[offset] == 'f'.code.toByte() &&
                bytes[offset + 1] == 'v'.code.toByte() &&
                bytes[offset + 2] == 'a'.code.toByte() &&
                bytes[offset + 3] == 'r'.code.toByte()
            ) {
                return true
            }
            offset += 16
        }
        return false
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
        const val MAX_FONT_BYTES = 15 * 1024 * 1024
        private const val MAX_CACHED_TYPEFACES = 8
    }
}
