package com.quicklauncher.app.core

import android.annotation.SuppressLint
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Process
import android.os.UserManager
import android.util.LruCache
import android.util.Xml
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.quicklauncher.app.data.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.util.concurrent.ConcurrentHashMap

data class IconPackInfo(
    val packageName: String,
    val label: String
)

private data class ParsedIconPack(
    val packageName: String,
    val resources: Resources,
    val byComponent: Map<String, String>,
    val byPackage: Map<String, String>
)

/**
 * Lazy, memory-bounded icon loader with optional ADW/Nova/Lawnchair icon pack support.
 * Icons are never decoded unless enabled in settings or requested by an action sheet.
 */
class IconLoader(private val context: Context) {
    private val pm = context.packageManager
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    private val bitmapCache = LruCache<String, ImageBitmap>(180)
    private val packCache = ConcurrentHashMap<String, ParsedIconPack>()

    fun detectIconPacks(): List<IconPackInfo> {
        val found = LinkedHashMap<String, IconPackInfo>()
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.teslacoilsw.launcher.THEME",
            "com.anddoes.launcher.THEME",
            "ch.deletescape.lawnchair.ICONPACK"
        )
        for (action in actions) {
            val resolved = runCatching {
                pm.queryIntentActivities(Intent(action), PackageManager.MATCH_DEFAULT_ONLY)
            }.getOrDefault(emptyList())
            for (ri in resolved) {
                val pkg = ri.activityInfo?.packageName ?: continue
                if (pkg == context.packageName || found.containsKey(pkg)) continue
                val label = ri.loadLabel(pm)?.toString()?.ifBlank { pkg } ?: pkg
                found[pkg] = IconPackInfo(pkg, label)
            }
        }
        return found.values.sortedBy { it.label.lowercase() }
    }

    fun peek(componentKey: String, packPackage: String): ImageBitmap? =
        bitmapCache.get("$packPackage|$componentKey")

    suspend fun loadIcon(entry: AppEntry, packPackage: String, sizePx: Int = 96): ImageBitmap? {
        val cacheKey = "$packPackage|${entry.componentKey}"
        bitmapCache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val drawable = resolvePackDrawable(entry, packPackage) ?: resolveSystemDrawable(entry)
            val bmp = drawable?.let { drawableToBitmap(it, sizePx).asImageBitmap() }
            if (bmp != null) {
                bitmapCache.put(cacheKey, bmp)
            }
            bmp
        }
    }

    fun clearCache() {
        bitmapCache.evictAll()
    }

    private fun resolveSystemDrawable(entry: AppEntry): Drawable? {
        val user = userManager.getUserForSerialNumber(entry.userSerialNumber) ?: Process.myUserHandle()
        val cn = ComponentName(entry.packageName, entry.activityName)
        return runCatching {
            val info = launcherApps.resolveActivity(Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = cn
            }, user)
            info?.getBadgedIcon(0) ?: pm.getActivityIcon(cn)
        }.getOrNull() ?: runCatching { pm.getApplicationIcon(entry.packageName) }.getOrNull()
    }

    @SuppressLint("DiscouragedApi")
    private fun resolvePackDrawable(entry: AppEntry, packPackage: String): Drawable? {
        if (packPackage.isBlank()) return null
        val pack = packCache.getOrPut(packPackage) { parseIconPack(packPackage) ?: return null }
        val compKey = "${entry.packageName}/${entry.activityName}"
        val drawableName = pack.byComponent[compKey] ?: pack.byPackage[entry.packageName] ?: return null
        val id = pack.resources.getIdentifier(drawableName, "drawable", pack.packageName)
            .takeIf { it != 0 }
            ?: pack.resources.getIdentifier(drawableName, "mipmap", pack.packageName)
        if (id == 0) return null
        return runCatching { pack.resources.getDrawable(id, null) }.getOrNull()
    }

    @SuppressLint("DiscouragedApi")
    private fun parseIconPack(packPackage: String): ParsedIconPack? {
        val res = runCatching { pm.getResourcesForApplication(packPackage) }.getOrNull() ?: return null
        val byComp = HashMap<String, String>()
        val byPkg = HashMap<String, String>()

        val xmlResId = res.getIdentifier("appfilter", "xml", packPackage)
        if (xmlResId != 0) {
            runCatching {
                val parser = res.getXml(xmlResId)
                parseAppFilter(parser, byComp, byPkg)
            }
        } else {
            runCatching {
                res.assets.open("appfilter.xml").use { stream ->
                    val parser = Xml.newPullParser()
                    parser.setInput(stream, "UTF-8")
                    parseAppFilter(parser, byComp, byPkg)
                }
            }
        }
        return ParsedIconPack(packPackage, res, byComp, byPkg)
    }

    private fun parseAppFilter(
        parser: XmlPullParser,
        byComp: MutableMap<String, String>,
        byPkg: MutableMap<String, String>
    ) {
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                val comp = parser.getAttributeValue(null, "component") ?: ""
                val drawable = parser.getAttributeValue(null, "drawable") ?: ""
                if (comp.startsWith("ComponentInfo{") && comp.endsWith("}") && drawable.isNotBlank()) {
                    val inner = comp.removePrefix("ComponentInfo{").removeSuffix("}")
                    byComp[inner] = drawable
                    val pkg = inner.substringBefore('/')
                    if (pkg.isNotBlank()) byPkg.putIfAbsent(pkg, drawable)
                }
            }
            event = parser.next()
        }
    }

    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val target = sizePx.coerceIn(32, 192)
        val bmp = Bitmap.createBitmap(target, target, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        drawable.setBounds(0, 0, target, target)
        drawable.draw(canvas)
        return bmp
    }
}
