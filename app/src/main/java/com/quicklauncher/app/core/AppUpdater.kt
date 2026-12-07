package com.quicklauncher.app.core

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.quicklauncher.app.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class AppReleaseInfo(
    val version: String,
    val notes: String,
    val apkUrl: String,
    val apkSizeBytes: Long,
    val htmlUrl: String
)

sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val release: AppReleaseInfo) : UpdateState
    /** progress 0..1 (0 = still connecting); installing = handing the APK to Android's installer. */
    data class Downloading(
        val release: AppReleaseInfo,
        val progress: Float,
        val installing: Boolean = false
    ) : UpdateState
    data class Error(val message: String, val release: AppReleaseInfo? = null) : UpdateState
}

class AppUpdater(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state

    fun checkForUpdate() {
        val cur = _state.value
        if (cur is UpdateState.Checking || cur is UpdateState.Downloading) return
        _state.value = UpdateState.Checking

        scope.launch {
            val result = runCatching { fetchLatestRelease() }
            _state.value = result.fold(
                onSuccess = { release ->
                    if (release != null && isNewer(release.version, BuildConfig.VERSION_NAME)) {
                        UpdateState.Available(release)
                    } else {
                        UpdateState.UpToDate
                    }
                },
                onFailure = { err ->
                    UpdateState.Error("Unable to check updates: ${err.message ?: "no connection"}")
                }
            )
        }
    }

    fun downloadAndInstall(release: AppReleaseInfo) {
        if (!context.packageManager.canRequestPackageInstalls()) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
            _state.value = UpdateState.Error(
                "Allow Vega Launcher to install updates in Settings, then tap Update again.",
                release
            )
            return
        }

        _state.value = UpdateState.Downloading(release, 0f)
        scope.launch {
            val apkResult = runCatching {
                downloadApk(release, File(context.cacheDir, "update")) { p ->
                    _state.value = UpdateState.Downloading(release, p)
                }
            }
            apkResult.fold(
                onSuccess = { file ->
                    // Copying the APK into the install session takes seconds: never on the main thread
                    _state.value = UpdateState.Downloading(release, 1f, installing = true)
                    runCatching { withContext(Dispatchers.IO) { commitInstallSession(file) } }
                        .onSuccess { _state.value = UpdateState.Available(release) }
                        .onFailure { err ->
                            _state.value = UpdateState.Error(
                                "Install failed: ${err.message ?: "unknown error"}",
                                release
                            )
                        }
                },
                onFailure = { err ->
                    _state.value = UpdateState.Error(
                        "Download failed: ${err.message ?: "network error"}",
                        release
                    )
                }
            )
        }
    }

    internal fun onInstallFeedback(errorMessage: String?) {
        val currentRelease = when (val s = _state.value) {
            is UpdateState.Available -> s.release
            is UpdateState.Downloading -> s.release
            is UpdateState.Error -> s.release
            else -> null
        }
        if (errorMessage != null) {
            _state.value = UpdateState.Error(errorMessage, currentRelease)
        }
    }

    private suspend fun fetchLatestRelease(): AppReleaseInfo? = withContext(Dispatchers.IO) {
        val conn = openConnection("https://api.github.com/repos/$REPO/releases/latest")
        try {
            if (conn.responseCode != 200) error("GitHub returned ${conn.responseCode}")
            val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
            val assets = json.optJSONArray("assets") ?: return@withContext null
            var apkObj: JSONObject? = null
            for (i in 0 until assets.length()) {
                val item = assets.getJSONObject(i)
                if (item.optString("name").endsWith(".apk")) {
                    apkObj = item
                    break
                }
            }
            apkObj ?: return@withContext null
            AppReleaseInfo(
                version = json.optString("tag_name").removePrefix("v"),
                notes = json.optString("body"),
                apkUrl = apkObj.getString("browser_download_url"),
                apkSizeBytes = apkObj.optLong("size", 0L),
                htmlUrl = json.optString("html_url", "https://github.com/$REPO/releases")
            )
        } finally {
            conn.disconnect()
        }
    }

    private suspend fun downloadApk(
        release: AppReleaseInfo,
        dir: File,
        onProgress: (Float) -> Unit
    ): File = withContext(Dispatchers.IO) {
        dir.mkdirs()
        dir.listFiles()?.forEach { it.delete() }
        val target = File(dir, "VegaLauncher-${release.version}.apk")
        val conn = openConnection(release.apkUrl)
        try {
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            val total = conn.contentLengthLong.takeIf { it > 0 } ?: release.apkSizeBytes
            conn.inputStream.use { input ->
                target.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    var written = 0L
                    var lastPercent = -1
                    var lastEmitMs = 0L
                    while (true) {
                        val read = input.read(buf)
                        if (read < 0) break
                        out.write(buf, 0, read)
                        written += read
                        if (total > 0) {
                            // At most a few updates a second: each one redraws the Settings screen
                            val percent = (written * 100 / total).toInt().coerceIn(0, 100)
                            val now = android.os.SystemClock.uptimeMillis()
                            if (percent != lastPercent && (now - lastEmitMs >= PROGRESS_INTERVAL_MS || percent == 100)) {
                                lastPercent = percent
                                lastEmitMs = now
                                onProgress(percent / 100f)
                            }
                        }
                    }
                }
            }
        } finally {
            conn.disconnect()
        }
        target
    }

    private fun commitInstallSession(apkFile: File) {
        val installer = context.packageManager.packageInstaller
        val params = PackageInstaller.SessionParams(PackageInstaller.SessionParams.MODE_FULL_INSTALL)
        val sessionId = installer.createSession(params)
        installer.openSession(sessionId).use { session ->
            session.openWrite("vega_update.apk", 0, apkFile.length()).use { out ->
                apkFile.inputStream().use { input -> input.copyTo(out) }
                session.fsync(out)
            }
            val callbackIntent = Intent(context, UpdateInstallReceiver::class.java)
            val flags = PendingIntent.FLAG_UPDATE_CURRENT or
                (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0)
            val sender = PendingIntent.getBroadcast(context, sessionId, callbackIntent, flags).intentSender
            session.commit(sender)
        }
    }

    private fun openConnection(url: String): HttpURLConnection =
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "VegaLauncher-Android")
        }

    companion object {
        const val REPO = "Abhi-DBZ/Vega-Launcher"
        private const val PROGRESS_INTERVAL_MS = 150L

        @Volatile
        var isForeground: Boolean = false

        @Volatile
        internal var activeInstance: AppUpdater? = null

        fun isNewer(remote: String, local: String): Boolean {
            fun parts(v: String) = v.split('.', '-').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
            val r = parts(remote)
            val l = parts(local)
            for (i in 0 until maxOf(r.size, l.size)) {
                val a = r.getOrElse(i) { 0 }
                val b = l.getOrElse(i) { 0 }
                if (a != b) return a > b
            }
            return false
        }
    }

    init {
        activeInstance = this
    }
}

class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (val status = intent.getIntExtra(PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE)) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                @Suppress("DEPRECATION")
                val confirm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)
                } else {
                    intent.getParcelableExtra(Intent.EXTRA_INTENT)
                } ?: return
                confirm.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                if (AppUpdater.isForeground) {
                    runCatching { context.startActivity(confirm) }
                }
            }
            PackageInstaller.STATUS_SUCCESS -> {
                AppUpdater.activeInstance?.onInstallFeedback(null)
            }
            PackageInstaller.STATUS_FAILURE_CONFLICT -> {
                AppUpdater.activeInstance?.onInstallFeedback(
                    "Couldn't update over the older build because it used an uncached build key (pre-v0.8.0). Uninstall the old copy once, install this update, and future in-app updates will install automatically."
                )
            }
            PackageInstaller.STATUS_FAILURE_ABORTED -> {
                AppUpdater.activeInstance?.onInstallFeedback("Update cancelled.")
            }
            PackageInstaller.STATUS_FAILURE_BLOCKED -> {
                AppUpdater.activeInstance?.onInstallFeedback("Install blocked. Allow Vega Launcher to install apps in Settings.")
            }
            else -> {
                val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE) ?: "unknown error"
                AppUpdater.activeInstance?.onInstallFeedback("Install failed ($status): $msg")
            }
        }
    }
}
