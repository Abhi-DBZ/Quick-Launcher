package com.quicklauncher.app.core

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.res.Resources
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Barcode / QR scanning for the gesture action.
 *
 * Auto order:
 *  1. The phone's default QR scanner: the app Android's own Quick Settings "Scan QR code"
 *     tile opens (system setting config_defaultQrCodeComponent, Android 13+).
 *  2. A built-in scanner app found on the phone (OnePlus/OPPO/realme Scan, Xiaomi Scanner,
 *     Huawei HiVision, any system app with "scan" or "qr" in its name...).
 *  3. Google's code scanner (Play services), then Google Lens, then the camera.
 * The user can also pick one scanner in Settings > Gestures & animations (target key).
 */
object BarcodeScanner {
    private val _result = MutableStateFlow<String?>(null)
    val result: StateFlow<String?> = _result

    /** Stored scanner choice: "" = Auto, GOOGLE = Google's scanner, else a flattened component or a package. */
    const val TARGET_AUTO = ""
    const val TARGET_GOOGLE = "google"
    const val TARGET_CAMERA = "camera"

    /** A scanner the user can pick. [key] is what gets stored. */
    data class ScannerOption(val key: String, val label: String)

    private val KNOWN_SCANNERS = listOf(
        "com.coloros.ocrscanner",   // OnePlus / OPPO / realme: Scan
        "com.oplus.ocrscanner",
        "com.heytap.scanner",
        "com.xiaomi.scanner",       // Xiaomi / Redmi / POCO
        "com.huawei.scanner",       // Huawei HiVision
        "com.hihonor.scanner",      // Honor
        "com.vivo.scanner",         // vivo / iQOO
        "com.transsion.scanner"     // Tecno / Infinix
    )

    fun clearResult() {
        _result.value = null
    }

    fun scan(context: Context, target: String = TARGET_AUTO) {
        when (target) {
            TARGET_AUTO -> {
                // A phone maker's own scanner beats Google's, which may first ask to download
                val defaultIsGoogle = systemDefaultScanner()?.packageName == "com.google.android.gms"
                if (!defaultIsGoogle && openSystemDefaultScanner(context)) return
                if (openBuiltInScanner(context)) return
                if (defaultIsGoogle && openSystemDefaultScanner(context)) return
                openGoogleScanner(context)
            }
            TARGET_GOOGLE -> openGoogleScanner(context)
            TARGET_CAMERA -> openLastResort(context)
            else -> if (!openKey(context, target)) {
                Toast.makeText(context, "That scanner isn't available any more, using Auto", Toast.LENGTH_SHORT).show()
                scan(context, TARGET_AUTO)
            }
        }
    }

    /** The component Android's QR tile launches, if the phone defines one. */
    @SuppressLint("DiscouragedApi")
    fun systemDefaultScanner(): ComponentName? {
        val flat = runCatching {
            val id = Resources.getSystem().getIdentifier("config_defaultQrCodeComponent", "string", "android")
            if (id == 0) "" else Resources.getSystem().getString(id)
        }.getOrDefault("")
        return if (flat.isBlank()) null else ComponentName.unflattenFromString(flat)
    }

    private fun openSystemDefaultScanner(context: Context): Boolean {
        val cn = systemDefaultScanner() ?: return false
        return start(context, Intent(Intent.ACTION_MAIN).setComponent(cn).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun openBuiltInScanner(context: Context): Boolean {
        val pm = context.packageManager
        for (pkg in scannerPackages(context)) {
            pm.getLaunchIntentForPackage(pkg)?.let {
                if (start(context, it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))) return true
            }
            for (a in scanActivities(pm, pkg)) {
                if (start(context, Intent(Intent.ACTION_MAIN).setComponent(ComponentName(pkg, a.name)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))) return true
            }
        }
        return false
    }

    /** Every scanner this phone has, for the picker in Settings (Auto first). */
    fun availableOptions(context: Context): List<ScannerOption> {
        val pm = context.packageManager
        val out = mutableListOf(ScannerOption(TARGET_AUTO, "Auto"))
        val seen = HashSet<String>()
        systemDefaultScanner()?.let { cn ->
            val label = appLabel(pm, cn.packageName) ?: cn.packageName
            out += ScannerOption(cn.flattenToString(), "$label (phone default)")
            seen += cn.flattenToString()
        }
        for (pkg in scannerPackages(context)) {
            val label = appLabel(pm, pkg) ?: pkg
            val launch = pm.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                if (seen.add(pkg)) out += ScannerOption(pkg, label)
            }
            scanActivities(pm, pkg).forEach { a ->
                val key = ComponentName(pkg, a.name).flattenToString()
                if (seen.add(key)) out += ScannerOption(key, "$label · ${a.name.substringAfterLast('.')}")
            }
        }
        out += ScannerOption(TARGET_GOOGLE, "Google code scanner")
        out += ScannerOption(TARGET_CAMERA, "Camera app")
        return out
    }

    fun labelFor(context: Context, key: String): String = when (key) {
        TARGET_AUTO -> "Auto"
        TARGET_GOOGLE -> "Google code scanner"
        TARGET_CAMERA -> "Camera app"
        else -> {
            val pkg = ComponentName.unflattenFromString(key)?.packageName ?: key
            appLabel(context.packageManager, pkg) ?: pkg
        }
    }

    /** Known scanner packages plus any installed app whose package or name says scan / QR. */
    private fun scannerPackages(context: Context): List<String> {
        val pm = context.packageManager
        val found = LinkedHashSet<String>()
        KNOWN_SCANNERS.forEach { if (isInstalled(pm, it)) found += it }
        val apps = runCatching { installedApps(pm) }.getOrDefault(emptyList())
        val nameHint = Regex("(scanner|ocrscan|qrcode|qrscan|barcode|codescan)", RegexOption.IGNORE_CASE)
        apps.sortedByDescending { it.flags and ApplicationInfo.FLAG_SYSTEM != 0 }.forEach { app ->
            if (app.packageName == context.packageName || !app.enabled) return@forEach
            val label = runCatching { pm.getApplicationLabel(app).toString() }.getOrDefault("")
            val isSystem = app.flags and ApplicationInfo.FLAG_SYSTEM != 0
            if (nameHint.containsMatchIn(app.packageName) ||
                (isSystem && (label.contains("scan", ignoreCase = true) || label.contains("QR", ignoreCase = false)))
            ) found += app.packageName
        }
        return found.toList()
    }

    @Suppress("DEPRECATION")
    private fun installedApps(pm: PackageManager): List<ApplicationInfo> = pm.getInstalledApplications(0)

    private fun isInstalled(pm: PackageManager, pkg: String): Boolean =
        runCatching { pm.getApplicationInfo(pkg, 0).enabled }.getOrDefault(false)

    private fun appLabel(pm: PackageManager, pkg: String): String? =
        runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }.getOrNull()

    /** Exported activities named like a scanner, QR screens first. */
    private fun scanActivities(pm: PackageManager, pkg: String): List<ActivityInfo> =
        runCatching { exportedActivitiesOf(pm, pkg) }.getOrDefault(emptyList())
            .filter { it.exported && it.enabled && it.permission == null }
            .filter { a -> val n = a.name.lowercase(); "qr" in n || "scan" in n }
            .sortedBy { a ->
                val n = a.name.lowercase()
                when {
                    "qrcode" in n || "qr" in n -> 0
                    "scanner" in n -> 1
                    "main" in n -> 2
                    else -> 3
                }
            }
            .take(4)

    @Suppress("DEPRECATION")
    private fun exportedActivitiesOf(pm: PackageManager, pkg: String): List<ActivityInfo> =
        pm.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES).activities?.toList().orEmpty()

    private fun openKey(context: Context, key: String): Boolean {
        val cn = ComponentName.unflattenFromString(key)
        return if (cn != null) {
            start(context, Intent(Intent.ACTION_MAIN).setComponent(cn).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } else {
            val launch = context.packageManager.getLaunchIntentForPackage(key) ?: return false
            start(context, launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    private fun openGoogleScanner(context: Context) {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .enableAutoZoom()
            .build()
        runCatching {
            GmsBarcodeScanning.getClient(context, options)
                .startScan()
                .addOnSuccessListener { barcode -> handle(context, barcode) }
                .addOnFailureListener { openLastResort(context) }
        }.onFailure { openLastResort(context) }
    }

    private fun openLastResort(context: Context) {
        val pm = context.packageManager
        val lens = pm.getLaunchIntentForPackage("com.google.ar.lens")
        if (lens != null && start(context, lens.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))) return
        val camera = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (start(context, camera)) {
            Toast.makeText(context, "Point the camera at the code", Toast.LENGTH_SHORT).show()
            return
        }
        Toast.makeText(context, "No scanner found on this phone", Toast.LENGTH_SHORT).show()
    }

    private fun start(context: Context, intent: Intent): Boolean = try {
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    } catch (_: RuntimeException) {
        false
    }

    private fun handle(context: Context, barcode: Barcode) {
        val raw = barcode.rawValue ?: barcode.displayValue ?: return
        val url = barcode.url?.url ?: raw.takeIf {
            it.startsWith("http://", ignoreCase = true) || it.startsWith("https://", ignoreCase = true)
        }
        if (url != null && openUri(context, url)) return
        _result.value = raw
    }

    fun openUri(context: Context, uri: String): Boolean = try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
