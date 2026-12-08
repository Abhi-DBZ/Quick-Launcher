package com.quicklauncher.app.core

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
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
 * Order: the phone's own scanner (the one behind the Quick Settings "Scan" tile on
 * OnePlus / OPPO / realme, Xiaomi, Huawei, Honor...), then Google's code scanner
 * (runs through Play services, may need a one-time module download), then Google Lens,
 * then the camera app, which reads QR codes on most phones.
 */
object BarcodeScanner {
    private val _result = MutableStateFlow<String?>(null)
    val result: StateFlow<String?> = _result

    /** Built-in scanner apps, best first. Each is also listed in the manifest's <queries>. */
    private val BUILT_IN_SCANNERS = listOf(
        "com.coloros.ocrscanner",   // OnePlus / OPPO / realme: Scan (ColorOS, OxygenOS)
        "com.oplus.ocrscanner",
        "com.heytap.scanner",
        "com.xiaomi.scanner",       // Xiaomi / Redmi / POCO
        "com.huawei.scanner",       // Huawei HiVision
        "com.hihonor.scanner",      // Honor
        "com.vivo.scanner",         // vivo / iQOO
        "com.transsion.scanner"     // Tecno / Infinix
    )

    private const val QS_TILE_ACTION = "android.service.quicksettings.action.QS_TILE"

    fun clearResult() {
        _result.value = null
    }

    fun scan(context: Context) {
        if (openBuiltInScanner(context)) return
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

    /** True if the phone's own scanner opened. */
    private fun openBuiltInScanner(context: Context): Boolean {
        val pm = context.packageManager
        val candidates = LinkedHashSet<String>(BUILT_IN_SCANNERS)
        // Apps that put a "Scan" tile in Quick Settings are the phone's scanner on many brands.
        runCatching {
            pm.queryIntentServices(Intent(QS_TILE_ACTION), 0).forEach { info ->
                val pkg = info.serviceInfo?.packageName ?: return@forEach
                if (pkg == context.packageName || pkg == "com.android.systemui") return@forEach
                val label = info.loadLabel(pm).toString().lowercase()
                if ("scan" in label || "qr" in label) candidates += pkg
            }
        }
        for (pkg in candidates) {
            val intents = scannerIntentsFor(pm, pkg, knownScanner = pkg in BUILT_IN_SCANNERS)
            for (intent in intents) {
                if (start(context, intent)) return true
            }
        }
        return false
    }

    private fun scannerIntentsFor(pm: PackageManager, pkg: String, knownScanner: Boolean): List<Intent> {
        val installed = runCatching { pm.getApplicationInfo(pkg, 0).enabled }.getOrDefault(false)
        if (!installed) return emptyList()
        val out = mutableListOf<Intent>()
        // Exported scan activities first: they open straight on the camera view.
        val activities = runCatching { exportedActivitiesOf(pm, pkg) }.getOrDefault(emptyList())
        activities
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
            .take(3)
            .forEach { a ->
                out += Intent(Intent.ACTION_MAIN).setComponent(ComponentName(pkg, a.name))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        if (knownScanner) {
            pm.getLaunchIntentForPackage(pkg)?.let { out += it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        }
        return out
    }

    @Suppress("DEPRECATION")
    private fun exportedActivitiesOf(pm: PackageManager, pkg: String): List<ActivityInfo> =
        pm.getPackageInfo(pkg, PackageManager.GET_ACTIVITIES).activities?.toList().orEmpty()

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
