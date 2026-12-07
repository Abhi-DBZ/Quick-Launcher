package com.quicklauncher.app.core

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Barcode / QR scanning for the Home gesture action. Uses Google's code scanner, which runs
 * its own camera screen through Play services, so Vega needs no camera permission.
 * Links open directly; any other result is published for the result dialog.
 */
object BarcodeScanner {
    private val _result = MutableStateFlow<String?>(null)
    val result: StateFlow<String?> = _result

    fun clearResult() {
        _result.value = null
    }

    fun scan(context: Context) {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_ALL_FORMATS)
            .enableAutoZoom()
            .build()
        runCatching {
            GmsBarcodeScanning.getClient(context, options)
                .startScan()
                .addOnSuccessListener { barcode -> handle(context, barcode) }
                .addOnFailureListener {
                    Toast.makeText(context, "Scanner unavailable (needs Google Play services)", Toast.LENGTH_SHORT).show()
                }
        }.onFailure {
            Toast.makeText(context, "Scanner unavailable (needs Google Play services)", Toast.LENGTH_SHORT).show()
        }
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
