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
import android.graphics.CornerPathEffect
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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

data class IconPackInfo(
    val packageName: String,
    val label: String
)

private data class ParsedIconPack(
    val packageName: String,
    val resources: Resources,
    val byComponent: Map<String, String>,
    val byPackage: Map<String, String>,
    val allDrawables: List<String>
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

    // ---- Disk copy of icons drawn from an icon pack or a custom icon ----
    // After Android closes Vega in the background, these load straight from small PNG files instead
    // of parsing the icon pack and drawing every icon again. Plain system icons are not stored (they
    // can change with the phone's own icon theme). The pack's update time is part of each file name,
    // so updating the pack makes fresh files.
    private val diskDir: java.io.File by lazy { java.io.File(context.cacheDir, "icons").apply { mkdirs() } }
    private val packStamps = ConcurrentHashMap<String, Long>()
    @Volatile private var diskWrites = 0

    private fun packStamp(pkg: String): Long {
        if (pkg.isBlank()) return 0L
        return packStamps.getOrPut(pkg) {
            runCatching { pm.getPackageInfo(pkg, 0).lastUpdateTime }.getOrDefault(0L)
        }
    }

    private fun diskFile(memKey: String, sizePx: Int, packPackage: String, customSpec: String): java.io.File? {
        val customPkg = if (customSpec.isBlank()) "" else customSpec.substringBefore(':', "").ifBlank { packPackage }
        if (packPackage.isBlank() && customPkg.isBlank()) return null
        val raw = "$memKey|$sizePx|${packStamp(packPackage)}|${packStamp(customPkg)}|v1"
        val digest = java.security.MessageDigest.getInstance("SHA-1").digest(raw.toByteArray())
        return java.io.File(diskDir, digest.joinToString("") { "%02x".format(it) } + ".png")
    }

    private fun readDisk(file: java.io.File?): ImageBitmap? {
        if (file == null || !file.exists()) return null
        return runCatching { android.graphics.BitmapFactory.decodeFile(file.path)?.asImageBitmap() }.getOrNull()
    }

    private fun writeDisk(file: java.io.File?, bitmap: Bitmap) {
        if (file == null) return
        runCatching {
            val tmp = java.io.File(file.path + ".tmp")
            tmp.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            tmp.renameTo(file)
        }
        if (++diskWrites % 50 == 0) pruneDisk()
    }

    /** Keeps the icon folder to about 600 files, dropping the oldest. */
    private fun pruneDisk() {
        runCatching {
            val files = diskDir.listFiles()?.filter { it.name.endsWith(".png") } ?: return
            if (files.size <= 800) return
            files.sortedBy { it.lastModified() }.take(files.size - 600).forEach { it.delete() }
        }
    }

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

    fun peek(componentKey: String, packPackage: String, customSpec: String = ""): ImageBitmap? =
        bitmapCache.get("$packPackage|$customSpec|$componentKey")

    fun peekStyled(
        componentKey: String,
        packPackage: String,
        shape: IconShape,
        monochrome: Boolean,
        badgeArgb: Int,
        glyphArgb: Int,
        surfaceArgb: Int,
        customSpec: String = ""
    ): ImageBitmap? = bitmapCache.get(
        styledCacheKey(componentKey, packPackage, shape, monochrome, badgeArgb, glyphArgb, surfaceArgb, customSpec)
    )

    suspend fun loadIcon(
        entry: AppEntry,
        packPackage: String,
        sizePx: Int = 96,
        customSpec: String = ""
    ): ImageBitmap? {
        val cacheKey = "$packPackage|$customSpec|${entry.componentKey}"
        bitmapCache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val file = diskFile(cacheKey, sizePx, packPackage, customSpec)
            readDisk(file)?.let {
                bitmapCache.put(cacheKey, it)
                return@withContext it
            }
            val packDrawable = resolveCustomDrawable(customSpec, packPackage)
                ?: resolvePackDrawable(entry, packPackage)
            val drawable = packDrawable ?: resolveSystemDrawable(entry)
            val raw = drawable?.let { drawableToBitmap(it, sizePx) }
            val bmp = raw?.asImageBitmap()
            if (raw != null && bmp != null) {
                bitmapCache.put(cacheKey, bmp)
                if (packDrawable != null) writeDisk(file, raw)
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
        sizePx: Int = 96,
        customSpec: String = ""
    ): ImageBitmap? {
        if (!monochrome && shape == IconShape.DEFAULT) {
            return loadIcon(entry, packPackage, sizePx, customSpec)
        }
        val cacheKey = styledCacheKey(
            entry.componentKey, packPackage, shape, monochrome, badgeArgb, glyphArgb, surfaceArgb, customSpec
        )
        bitmapCache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val file = diskFile(cacheKey, sizePx, packPackage, customSpec)
            readDisk(file)?.let {
                bitmapCache.put(cacheKey, it)
                return@withContext it
            }
            val packDrawable = resolveCustomDrawable(customSpec, packPackage)
                ?: resolvePackDrawable(entry, packPackage)
            val drawable = packDrawable ?: resolveSystemDrawable(entry)
            val raw = drawable?.let {
                if (monochrome) {
                    themedDrawableToBitmap(it, badgeArgb, glyphArgb, shape, sizePx)
                } else {
                    shapedDrawableToBitmap(it, surfaceArgb, shape, sizePx)
                }
            }
            val bmp = raw?.asImageBitmap()
            if (raw != null && bmp != null) {
                bitmapCache.put(cacheKey, bmp)
                if (packDrawable != null) writeDisk(file, raw)
            }
            bmp
        }
    }

    private fun resolveCustomDrawable(customSpec: String, fallbackPack: String): Drawable? {
        if (customSpec.isBlank()) return null
        val sep = customSpec.indexOf(':')
        val pkg = if (sep > 0) customSpec.substring(0, sep) else fallbackPack
        val name = if (sep > 0) customSpec.substring(sep + 1) else customSpec
        if (pkg.isBlank() || name.isBlank()) return null
        val pack = packCache.getOrPut(pkg) { parseIconPack(pkg) ?: return null }
        return loadDrawableFromPack(pack, name)
    }

    fun peekPackDrawable(
        packPackage: String,
        drawableName: String,
        shape: IconShape,
        monochrome: Boolean,
        badgeArgb: Int,
        glyphArgb: Int,
        surfaceArgb: Int
    ): ImageBitmap? {
        val sep = drawableName.indexOf(':')
        val resolvedPkg = if (sep > 0) drawableName.substring(0, sep) else packPackage
        val resolvedName = if (sep > 0) drawableName.substring(sep + 1) else drawableName
        if (resolvedPkg.isBlank() || resolvedName.isBlank()) return null
        return bitmapCache.get(
            packDrawableCacheKey(resolvedPkg, resolvedName, shape, monochrome, badgeArgb, glyphArgb, surfaceArgb)
        )
    }

    suspend fun loadPackDrawable(
        packPackage: String,
        drawableName: String,
        shape: IconShape,
        monochrome: Boolean,
        badgeArgb: Int,
        glyphArgb: Int,
        surfaceArgb: Int,
        sizePx: Int = 96
    ): ImageBitmap? {
        val sep = drawableName.indexOf(':')
        val resolvedPkg = if (sep > 0) drawableName.substring(0, sep) else packPackage
        val resolvedName = if (sep > 0) drawableName.substring(sep + 1) else drawableName
        if (resolvedPkg.isBlank() || resolvedName.isBlank()) return null
        val cacheKey = packDrawableCacheKey(
            resolvedPkg, resolvedName, shape, monochrome, badgeArgb, glyphArgb, surfaceArgb
        )
        bitmapCache.get(cacheKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val pack = packCache.getOrPut(resolvedPkg) { parseIconPack(resolvedPkg) ?: return@withContext null }
            val drawable = loadDrawableFromPack(pack, resolvedName) ?: return@withContext null
            val bmp = when {
                monochrome -> themedDrawableToBitmap(drawable, badgeArgb, glyphArgb, shape, sizePx)
                shape != IconShape.DEFAULT -> shapedDrawableToBitmap(drawable, surfaceArgb, shape, sizePx)
                else -> drawableToBitmap(drawable, sizePx)
            }.asImageBitmap()
            bitmapCache.put(cacheKey, bmp)
            bmp
        }
    }

    suspend fun listPackDrawables(packPackage: String): List<String> {
        if (packPackage.isBlank()) return emptyList()
        return withContext(Dispatchers.IO) {
            val pack = packCache.getOrPut(packPackage) { parseIconPack(packPackage) ?: return@withContext emptyList() }
            pack.allDrawables
        }
    }

    private fun packDrawableCacheKey(
        packPackage: String,
        drawableName: String,
        shape: IconShape,
        monochrome: Boolean,
        badgeArgb: Int,
        glyphArgb: Int,
        surfaceArgb: Int
    ): String = if (monochrome) {
        "pack:mono:${shape.code}|$packPackage|$badgeArgb|$glyphArgb|$drawableName"
    } else {
        "pack:${shape.code}|$packPackage|$surfaceArgb|$drawableName"
    }

    private fun styledCacheKey(
        componentKey: String,
        packPackage: String,
        shape: IconShape,
        monochrome: Boolean,
        badgeArgb: Int,
        glyphArgb: Int,
        surfaceArgb: Int,
        customSpec: String = ""
    ): String = if (monochrome) {
        "styled:mono:${shape.code}|$packPackage|$badgeArgb|$glyphArgb|$customSpec|$componentKey"
    } else {
        "styled:${shape.code}|$packPackage|$surfaceArgb|$customSpec|$componentKey"
    }

    fun clearCache() {
        bitmapCache.evictAll()
        packStamps.clear()
        // Icon pack changed: the stored icons are of no use any more
        Thread { runCatching { diskDir.listFiles()?.forEach { it.delete() } } }.start()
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
    private fun loadDrawableFromPack(pack: ParsedIconPack, drawableName: String): Drawable? {
        val id = pack.resources.getIdentifier(drawableName, "drawable", pack.packageName)
            .takeIf { it != 0 }
            ?: pack.resources.getIdentifier(drawableName, "mipmap", pack.packageName)
        if (id == 0) return null
        return runCatching { pack.resources.getDrawable(id, null) }.getOrNull()
    }

    private fun resolvePackDrawable(entry: AppEntry, packPackage: String): Drawable? {
        if (packPackage.isBlank()) return null
        val pack = packCache.getOrPut(packPackage) { parseIconPack(packPackage) ?: return null }
        val compKey = "${entry.packageName}/${entry.activityName}"
        val drawableName = pack.byComponent[compKey] ?: pack.byPackage[entry.packageName] ?: return null
        return loadDrawableFromPack(pack, drawableName)
    }

    @SuppressLint("DiscouragedApi")
    private fun parseIconPack(packPackage: String): ParsedIconPack? {
        val res = runCatching { pm.getResourcesForApplication(packPackage) }.getOrNull() ?: return null
        val byComp = HashMap<String, String>()
        val byPkg = HashMap<String, String>()
        val allDrawablesSet = LinkedHashSet<String>()

        val drawableXmlId = res.getIdentifier("drawable", "xml", packPackage)
        if (drawableXmlId != 0) {
            runCatching { parseDrawableCatalog(res.getXml(drawableXmlId), allDrawablesSet) }
        } else {
            runCatching {
                res.assets.open("drawable.xml").use { stream ->
                    val parser = Xml.newPullParser()
                    parser.setInput(stream, "UTF-8")
                    parseDrawableCatalog(parser, allDrawablesSet)
                }
            }
        }

        val xmlResId = res.getIdentifier("appfilter", "xml", packPackage)
        if (xmlResId != 0) {
            runCatching {
                val parser = res.getXml(xmlResId)
                parseAppFilter(parser, byComp, byPkg, allDrawablesSet)
            }
        } else {
            runCatching {
                res.assets.open("appfilter.xml").use { stream ->
                    val parser = Xml.newPullParser()
                    parser.setInput(stream, "UTF-8")
                    parseAppFilter(parser, byComp, byPkg, allDrawablesSet)
                }
            }
        }

        val sorted = allDrawablesSet
            .filter { it.isNotBlank() }
            .sortedWith(
                compareByDescending<String> { it.contains("folder", ignoreCase = true) }
                    .thenBy { it.lowercase() }
            )
        return ParsedIconPack(packPackage, res, byComp, byPkg, sorted)
    }

    private fun parseDrawableCatalog(parser: XmlPullParser, out: MutableSet<String>) {
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                val drawable = parser.getAttributeValue(null, "drawable") ?: ""
                if (drawable.isNotBlank()) out.add(drawable)
            }
            event = parser.next()
        }
    }

    private fun parseAppFilter(
        parser: XmlPullParser,
        byComp: MutableMap<String, String>,
        byPkg: MutableMap<String, String>,
        allDrawables: MutableSet<String>
    ) {
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "item") {
                val comp = parser.getAttributeValue(null, "component") ?: ""
                val drawable = parser.getAttributeValue(null, "drawable") ?: ""
                if (drawable.isNotBlank()) {
                    allDrawables.add(drawable)
                }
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
        val cx = f / 2f
        val cy = f / 2f
        return android.graphics.Path().apply {
            when (shape) {
                IconShape.CIRCLE -> addCircle(cx, cy, cx, android.graphics.Path.Direction.CW)
                IconShape.SQUIRCLE, IconShape.DEFAULT -> {
                    val r = f * 0.28f
                    addRoundRect(rect, r, r, android.graphics.Path.Direction.CW)
                }
                IconShape.SQUARE -> addRoundRect(rect, f * 0.14f, f * 0.14f, android.graphics.Path.Direction.CW)
                IconShape.TEARDROP -> {
                    val r = f * 0.50f
                    val sharp = f * 0.14f
                    addRoundRect(
                        rect,
                        floatArrayOf(r, r, r, r, sharp, sharp, r, r),
                        android.graphics.Path.Direction.CW
                    )
                }
                IconShape.PEBBLE -> {
                    val a = f * 0.48f
                    val b = f * 0.34f
                    val c = f * 0.46f
                    val d = f * 0.24f
                    addRoundRect(
                        rect,
                        floatArrayOf(a, a, b, b, c, c, d, d),
                        android.graphics.Path.Direction.CW
                    )
                }
                IconShape.HEXAGON -> {
                    val rad = f * 0.48f
                    for (i in 0 until 6) {
                        val angle = Math.toRadians((60 * i - 30).toDouble())
                        val px = cx + (rad * cos(angle)).toFloat()
                        val py = cy + (rad * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                IconShape.DIAMOND -> {
                    val m = f * 0.04f
                    moveTo(cx, m)
                    lineTo(f - m, cy)
                    lineTo(cx, f - m)
                    lineTo(m, cy)
                    close()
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
        if (surfaceArgb != android.graphics.Color.TRANSPARENT) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = surfaceArgb }
            canvas.drawRect(rect, bgPaint)
        }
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
        if (badgeArgb != android.graphics.Color.TRANSPARENT) {
            canvas.clipPath(buildShapePath(shape, target))
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badgeArgb }
            canvas.drawRect(rect, bgPaint)
        }

        val monochromeLayer = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && drawable is AdaptiveIconDrawable) {
            drawable.monochrome
        } else {
            null
        }

        if (monochromeLayer != null) {
            val pad = -(target * 0.16f).toInt()
            val layer = monochromeLayer.constantState?.newDrawable()?.mutate() ?: monochromeLayer.mutate()
            layer.colorFilter = PorterDuffColorFilter(glyphArgb, PorterDuff.Mode.SRC_IN)
            layer.setBounds(pad, pad, target - pad, target - pad)
            layer.draw(canvas)
        } else {
            // Render foreground (or full legacy icon) onto a transparent buffer for silhouette extraction
            val fgBmp = Bitmap.createBitmap(target, target, Bitmap.Config.ARGB_8888)
            val fgCanvas = Canvas(fgBmp)
            if (drawable is AdaptiveIconDrawable && drawable.foreground != null) {
                val fg = drawable.foreground.constantState?.newDrawable()?.mutate() ?: drawable.foreground.mutate()
                val pad = -(target * 0.15f).toInt()
                fg.setBounds(pad, pad, target - pad, target - pad)
                fg.draw(fgCanvas)
            } else {
                val copy = drawable.constantState?.newDrawable()?.mutate() ?: drawable.mutate()
                val pad = (target * 0.08f).toInt()
                copy.setBounds(pad, pad, target - pad, target - pad)
                copy.draw(fgCanvas)
            }

            val silhouette = extractMonochromeGlyphBitmap(fgBmp, glyphArgb)
            fgBmp.recycle()
            canvas.drawBitmap(silhouette, 0f, 0f, Paint(Paint.ANTI_ALIAS_FLAG))
            silhouette.recycle()
        }

        canvas.restore()
        return bmp
    }

    /**
     * Converts arbitrary colorful/white-dial app foregrounds (e.g., Clock, Calendar, third-party icons)
     * into a crisp silhouette tinted with [glyphArgb] so every icon matches the active theme style.
     */
    private fun extractMonochromeGlyphBitmap(src: Bitmap, glyphArgb: Int): Bitmap {
        val w = src.width
        val h = src.height
        val total = w * h
        val pixels = IntArray(total)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        val gr = android.graphics.Color.red(glyphArgb)
        val gg = android.graphics.Color.green(glyphArgb)
        val gb = android.graphics.Color.blue(glyphArgb)
        val ga = android.graphics.Color.alpha(glyphArgb)

        // Check inner ring + center area to detect an embedded solid dial/card (like Clock's white circle)
        val cx = w / 2f
        val cy = h / 2f
        val rMin = (w * 0.18f)
        val rMax = (w * 0.42f)
        var ringOpaque = 0
        val colorBuckets = HashMap<Int, IntArray>() // bucketKey -> [count, sumR, sumG, sumB]

        for (y in 0 until h step 2) {
            for (x in 0 until w step 2) {
                val dx = x - cx
                val dy = y - cy
                val distSq = dx * dx + dy * dy
                if (distSq < rMin * rMin || distSq > rMax * rMax) continue
                val c = pixels[y * w + x]
                val a = (c ushr 24) and 0xFF
                if (a < 210) continue
                ringOpaque++
                val r = (c ushr 16) and 0xFF
                val g = (c ushr 8) and 0xFF
                val b = c and 0xFF
                val key = ((r shr 5) shl 10) or ((g shr 5) shl 5) or (b shr 5)
                val acc = colorBuckets.getOrPut(key) { IntArray(4) }
                acc[0]++
                acc[1] += r
                acc[2] += g
                acc[3] += b
            }
        }

        // Also check perimeter opacity ratio (legacy icons with opaque edge-to-edge backgrounds)
        var bestBucket: IntArray? = null
        colorBuckets.values.forEach { acc ->
            if (bestBucket == null || acc[0] > bestBucket!![0]) bestBucket = acc
        }

        val hasSolidDialBg = bestBucket != null &&
            ringOpaque > 12 &&
            bestBucket!![0].toFloat() / ringOpaque >= 0.44f

        val bgR = if (hasSolidDialBg) bestBucket!![1] / bestBucket!![0] else 0
        val bgG = if (hasSolidDialBg) bestBucket!![2] / bestBucket!![0] else 0
        val bgB = if (hasSolidDialBg) bestBucket!![3] / bestBucket!![0] else 0

        val out = IntArray(total)
        for (i in 0 until total) {
            val c = pixels[i]
            val a = (c ushr 24) and 0xFF
            if (a < 16) {
                out[i] = 0
                continue
            }
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF

            val outAlpha = if (hasSolidDialBg) {
                val dr = abs(r - bgR)
                val dg = abs(g - bgG)
                val db = abs(b - bgB)
                val maxDiff = max(dr, max(dg, db))
                val contrastFactor = ((maxDiff - 26f) / 48f).coerceIn(0f, 1f)
                (a * contrastFactor * (ga / 255f)).roundToInt().coerceIn(0, 255)
            } else {
                // Transparent cutout logo: keep glyph silhouette while subtly preserving luminance shading
                val lum = (0.299f * r + 0.587f * g + 0.114f * b) / 255f
                val boost = (0.72f + 0.28f * lum).coerceIn(0.65f, 1f)
                (a * boost * (ga / 255f)).roundToInt().coerceIn(0, 255)
            }

            out[i] = (outAlpha shl 24) or (gr shl 16) or (gg shl 8) or gb
        }

        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }
}
