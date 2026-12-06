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
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Process
import android.os.UserManager
import android.util.LruCache
import android.util.Xml
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.quicklauncher.app.data.AppEntry
import com.quicklauncher.app.data.IconShape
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
 * Lazy, memory-bounded icon loader with optional ADW/Nova/Lawnchair icon pack,
 * configurable icon shape masking, and Material You monochrome badge support.
 */
class IconLoader(private val context: Context) {
    private val pm = context.packageManager
    private val launcherApps = context.getSystemService(LauncherApps::class.java)
    private val userManager = context.getSystemService(UserManager::class.java)

    private val bitmapCache = LruCache<String, ImageBitmap>(220)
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

    fun peekStyled(
        componentKey: String,
        packPackage: String,
        shape: IconShape,
        monochrome: Boolean,
        badgeArgb: Int,
        glyphArgb: Int,
        surfaceArgb: Int
    ): ImageBitmap? = bitmapCache.get(
        styledCacheKey(componentKey, packPackage, shape, monochrome, badgeArgb, glyphArgb, surfaceArgb)
    )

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

    suspend fun loadStyledIcon(
        entry: AppEntry,
        packPackage: String,
        shape: IconShape,
        monochrome: Boolean,
        badgeArgb: Int,
        glyphArgb: Int,
        surfaceArgb: Int,
        sizePx: Int = 96
    ): ImageBitmap? {
        if (!monochrome && shape == IconShape.DEFAULT) {
            return loadIcon(entry, packPackage, sizePx)
        }
        val cacheKey = styledCacheKey(
            entry.componentKey, packPackage, shape, monochrome, badgeArgb, glyphArgb, surfaceArgb
        )
        bitmapCache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val drawable = resolvePackDrawable(entry, packPackage) ?: resolveSystemDrawable(entry)
            val bmp = drawable?.let {
                if (monochrome) {
                    themedDrawableToBitmap(it, badgeArgb, glyphArgb, shape, sizePx)
                } else {
                    shapedDrawableToBitmap(it, surfaceArgb, shape, sizePx)
                }.asImageBitmap()
            }
            if (bmp != null) {
                bitmapCache.put(cacheKey, bmp)
            }
            bmp
        }
    }

    private fun styledCacheKey(
        componentKey: String,
        packPackage: String,
        shape: IconShape,
        monochrome: Boolean,
        badgeArgb: Int,
        glyphArgb: Int,
        surfaceArgb: Int
    ): String = if (monochrome) {
        "styled:mono:${shape.code}|$packPackage|$badgeArgb|$glyphArgb|$componentKey"
    } else {
        "styled:${shape.code}|$packPackage|$surfaceArgb|$componentKey"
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

    private fun buildShapePath(shape: IconShape, target: Int): android.graphics.Path {
        val f = target.toFloat()
        val rect = RectF(0f, 0f, f, f)
        return android.graphics.Path().apply {
            when (shape) {
                IconShape.CIRCLE -> addCircle(f / 2f, f / 2f, f / 2f, android.graphics.Path.Direction.CW)
                IconShape.SQUIRCLE, IconShape.DEFAULT -> addRoundRect(rect, f * 0.28f, f * 0.28f, android.graphics.Path.Direction.CW)
                IconShape.SQUARE -> addRoundRect(rect, f * 0.10f, f * 0.10f, android.graphics.Path.Direction.CW)
                IconShape.TEARDROP -> {
                    val r = f * 0.5f
                    val sharp = f * 0.14f
                    addRoundRect(
                        rect,
                        floatArrayOf(r, r, r, r, sharp, sharp, r, r),
                        android.graphics.Path.Direction.CW
                    )
                }
            }
        }
    }

    private fun shapedDrawableToBitmap(
        drawable: Drawable,
        surfaceArgb: Int,
        shape: IconShape,
        sizePx: Int
    ): Bitmap {
        val target = sizePx.coerceIn(32, 192)
        val bmp = Bitmap.createBitmap(target, target, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val rect = RectF(0f, 0f, target.toFloat(), target.toFloat())
        canvas.save()
        canvas.clipPath(buildShapePath(shape, target))
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceArgb }
        canvas.drawRect(rect, bgPaint)
        val pad = if (drawable is AdaptiveIconDrawable) 0 else (target * 0.12f).toInt()
        drawable.setBounds(pad, pad, target - pad, target - pad)
        drawable.draw(canvas)
        canvas.restore()
        return bmp
    }

    private fun themedDrawableToBitmap(
        drawable: Drawable,
        badgeArgb: Int,
        glyphArgb: Int,
        shape: IconShape,
        sizePx: Int
    ): Bitmap {
        val target = sizePx.coerceIn(32, 192)
        val bmp = Bitmap.createBitmap(target, target, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val rect = RectF(0f, 0f, target.toFloat(), target.toFloat())
        canvas.save()
        canvas.clipPath(buildShapePath(shape, target))

        val monochromeLayer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && drawable is AdaptiveIconDrawable) {
            drawable.monochrome
        } else {
            null
        }

        if (monochromeLayer != null) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badgeArgb }
            canvas.drawRect(rect, bgPaint)

            val pad = -(target * 0.16f).toInt()
            val layer = monochromeLayer.constantState?.newDrawable()?.mutate() ?: monochromeLayer.mutate()
            layer.colorFilter = PorterDuffColorFilter(glyphArgb, PorterDuff.Mode.SRC_IN)
            layer.setBounds(pad, pad, target - pad, target - pad)
            layer.draw(canvas)
        } else {
            val fgSource = if (drawable is AdaptiveIconDrawable && drawable.foreground != null) {
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badgeArgb }
                canvas.drawRect(rect, bgPaint)
                drawable.foreground
            } else {
                drawable
            }

            val rTint = android.graphics.Color.red(badgeArgb) / 255f
            val gTint = android.graphics.Color.green(badgeArgb) / 255f
            val bTint = android.graphics.Color.blue(badgeArgb) / 255f
            val rGain = 0.30f + 0.70f * rTint
            val gGain = 0.30f + 0.70f * gTint
            val bGain = 0.30f + 0.70f * bTint
            val matrix = ColorMatrix(
                floatArrayOf(
                    0.213f * rGain, 0.715f * rGain, 0.072f * rGain, 0f, rTint * 24f,
                    0.213f * gGain, 0.715f * gGain, 0.072f * gGain, 0f, gTint * 24f,
                    0.213f * bGain, 0.715f * bGain, 0.072f * bGain, 0f, bTint * 24f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            val fgBmp = Bitmap.createBitmap(target, target, Bitmap.Config.ARGB_8888)
            val fgCanvas = Canvas(fgBmp)
            val pad = if (drawable is AdaptiveIconDrawable && drawable.foreground != null) -(target * 0.14f).toInt() else 0
            fgSource.setBounds(pad, pad, target - pad, target - pad)
            fgSource.draw(fgCanvas)

            val fgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(matrix)
            }
            canvas.drawBitmap(fgBmp, 0f, 0f, fgPaint)
            fgBmp.recycle()
        }

        canvas.restore()
        return bmp
    }
}
