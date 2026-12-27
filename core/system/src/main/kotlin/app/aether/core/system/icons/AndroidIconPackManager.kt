package app.aether.core.system.icons

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

data class InstalledIconPack(
    val packageName: String,
    val label: String,
    val iconCount: Int,
)

/**
 * Real Android launcher icon-pack engine supporting ADW / Nova / Apex / Lawnchair
 * compatible icon packs via standard theme intents and `appfilter.xml` parsing.
 * Zero extra permissions required (uses existing QUERY_ALL_PACKAGES launcher capability).
 */
@Singleton
class AndroidIconPackManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private data class ParsedPack(
        val resources: Resources,
        val componentMap: Map<String, String>,
        val orderedDrawables: List<String>,
    )

    private val parsedCache = ConcurrentHashMap<String, ParsedPack>()
    private val previewCache = ConcurrentHashMap<String, List<Bitmap>>()

    suspend fun discoverInstalledIconPacks(): List<InstalledIconPack> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val discoveredPackages = linkedSetOf<String>()
        val intents = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME",
            "com.teslacoilsw.launcher.THEME",
        )
        for (action in intents) {
            val matches = runCatching {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(Intent(action), PackageManager.GET_META_DATA)
            }.getOrDefault(emptyList())
            for (ri in matches) {
                val pkg = ri.activityInfo?.packageName
                if (!pkg.isNullOrBlank() && pkg != context.packageName) {
                    discoveredPackages.add(pkg)
                }
            }
        }
        discoveredPackages.mapNotNull { pkg ->
            val appInfo = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull() ?: return@mapNotNull null
            val label = runCatching { pm.getApplicationLabel(appInfo).toString() }.getOrDefault(pkg)
            val parsed = parsePack(pkg)
            InstalledIconPack(
                packageName = pkg,
                label = label,
                iconCount = parsed?.orderedDrawables?.size ?: 0,
            )
        }.sortedBy { it.label.lowercase() }
    }

    fun loadDrawableForComponent(
        packPackage: String,
        targetPackage: String,
        targetActivity: String,
    ): Drawable? {
        val pack = parsePack(packPackage) ?: return null
        val fullComponent = "ComponentInfo{$targetPackage/$targetActivity}"
        val drawableName = pack.componentMap[fullComponent]
            ?: pack.componentMap["$targetPackage/$targetActivity"]
            ?: pack.componentMap[targetPackage]
            ?: return null
        return loadDrawableByNameInternal(pack, packPackage, drawableName)
    }

    fun loadDrawableByOverrideKey(overrideKey: String): Drawable? {
        val sep = overrideKey.indexOf(':')
        if (sep <= 0 || sep >= overrideKey.lastIndex) return null
        val packPackage = overrideKey.substring(0, sep)
        val drawableName = overrideKey.substring(sep + 1)
        val pack = parsePack(packPackage) ?: return null
        return loadDrawableByNameInternal(pack, packPackage, drawableName)
    }

    suspend fun loadPreviewBitmaps(
        packPackage: String,
        maxCount: Int = 5,
        sizePx: Int = 96,
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        previewCache[packPackage]?.takeIf { it.isNotEmpty() && it.none { b -> b.isRecycled } }?.let {
            return@withContext it
        }
        val pack = parsePack(packPackage) ?: return@withContext emptyList()
        val result = ArrayList<Bitmap>(maxCount)
        for (name in pack.orderedDrawables) {
            if (result.size >= maxCount) break
            val d = loadDrawableByNameInternal(pack, packPackage, name) ?: continue
            drawableToBitmap(d, sizePx)?.let { result.add(it) }
        }
        if (result.isNotEmpty()) {
            if (previewCache.size >= MAX_PREVIEW_PACKS) {
                val oldestKey = previewCache.keys().nextElement()
                previewCache.remove(oldestKey)
            }
            previewCache[packPackage] = result
        }
        result
    }

    suspend fun loadSelectableDrawables(
        packPackage: String,
        limit: Int = 60,
        sizePx: Int = 96,
    ): List<Pair<String, Bitmap>> = withContext(Dispatchers.IO) {
        val pack = parsePack(packPackage) ?: return@withContext emptyList()
        val out = ArrayList<Pair<String, Bitmap>>(minOf(limit, pack.orderedDrawables.size))
        for (name in pack.orderedDrawables) {
            if (out.size >= limit) break
            val d = loadDrawableByNameInternal(pack, packPackage, name) ?: continue
            drawableToBitmap(d, sizePx)?.let { out.add(name to it) }
        }
        out
    }

    fun onTrimMemory(aggressive: Boolean) {
        previewCache.clear()
        if (aggressive) parsedCache.clear()
    }

    private fun loadDrawableByNameInternal(
        pack: ParsedPack,
        packPackage: String,
        drawableName: String,
    ): Drawable? = runCatching {
        val resId = pack.resources.getIdentifier(drawableName, "drawable", packPackage)
            .takeIf { it != 0 }
            ?: pack.resources.getIdentifier(drawableName, "mipmap", packPackage)
        if (resId == 0) null
        else pack.resources.getDrawable(resId, null)
    }.getOrNull()

    private fun parsePack(packPackage: String): ParsedPack? {
        parsedCache[packPackage]?.let { return it }
        val res = runCatching {
            context.packageManager.getResourcesForApplication(packPackage)
        }.getOrNull() ?: return null

        val componentMap = LinkedHashMap<String, String>()
        val drawables = LinkedHashSet<String>()

        // 1. Try res/xml/appfilter.xml
        val xmlResId = runCatching { res.getIdentifier("appfilter", "xml", packPackage) }.getOrDefault(0)
        if (xmlResId != 0) {
            runCatching {
                res.getXml(xmlResId).use { parser ->
                    readAppFilter(parser, componentMap, drawables)
                }
            }
        }

        // 2. Fallback to assets/appfilter.xml
        if (componentMap.isEmpty()) {
            runCatching {
                res.assets.open("appfilter.xml").use { stream ->
                    val factory = XmlPullParserFactory.newInstance()
                    val parser = factory.newPullParser()
                    parser.setInput(stream, "UTF-8")
                    readAppFilter(parser, componentMap, drawables)
                }
            }
        }

        val parsed = ParsedPack(res, componentMap, drawables.toList())
        parsedCache[packPackage] = parsed
        return parsed
    }

    private fun readAppFilter(
        parser: XmlPullParser,
        componentMap: MutableMap<String, String>,
        drawables: MutableSet<String>,
    ) {
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                val component = parser.getAttributeValue(null, "component")
                val drawable = parser.getAttributeValue(null, "drawable")
                if (!drawable.isNullOrBlank()) {
                    drawables.add(drawable)
                    if (!component.isNullOrBlank()) {
                        componentMap[component] = drawable
                        if (component.startsWith("ComponentInfo{") && component.endsWith("}")) {
                            val inner = component.removePrefix("ComponentInfo{").removeSuffix("}")
                            componentMap.putIfAbsent(inner, drawable)
                            val pkg = inner.substringBefore('/')
                            if (pkg.isNotBlank()) componentMap.putIfAbsent(pkg, drawable)
                        }
                    }
                }
            }
            event = parser.next()
        }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap? = runCatching {
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        bmp
    }.getOrNull()

    companion object {
        private const val MAX_PREVIEW_PACKS = 6
    }
}
