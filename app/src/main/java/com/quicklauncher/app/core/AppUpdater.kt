package com.quicklauncher.app.core

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import com.quicklauncher.app.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.net.Inet4Address
import java.net.InetAddress
import java.util.concurrent.TimeUnit

data class AppReleaseInfo(
    val version: String,
    val notes: String,
    val apkUrl: String,
    val apkSizeBytes: Long,
    val htmlUrl: String
)

/**
 * The update flow, one step at a time:
 * Idle → Checking → UpToDate | Available → Downloading → Downloaded → Installing → (app restarts)
 *
 * Downloading never hands over to Android by itself: it ends in Downloaded, with the bar full and
 * an Install button, so Android's prompt only ever appears after the user taps Install.
 */
sealed interface UpdateState {
    data object Idle : UpdateState
    data object Checking : UpdateState
    data object UpToDate : UpdateState
    data class Available(val release: AppReleaseInfo) : UpdateState

    data class Downloading(
        val release: AppReleaseInfo,
        val bytesDone: Long = 0L,
        val bytesTotal: Long = 0L,
        val startedAtMs: Long = 0L,
        val bytesPerSecond: Long = 0L
    ) : UpdateState {
        /** 0..1; 0 while still connecting or when the size is unknown. */
        val progress: Float
            get() = if (bytesTotal > 0) (bytesDone.toFloat() / bytesTotal).coerceIn(0f, 1f) else 0f
        val connecting: Boolean get() = bytesDone <= 0L
    }

    /** The APK is complete on disk. note = why we are back here (prompt closed, cancelled). */
    data class Downloaded(
        val release: AppReleaseInfo,
        val sizeBytes: Long,
        val note: String? = null
    ) : UpdateState

    /** The APK has been handed to Android; its install prompt is (or is about to be) on screen. */
    data class Installing(val release: AppReleaseInfo) : UpdateState

    data class Error(val message: String, val release: AppReleaseInfo? = null) : UpdateState
}

/** The release a state is about, if any. */
val UpdateState.release: AppReleaseInfo?
    get() = when (this) {
        is UpdateState.Available -> release
        is UpdateState.Downloading -> release
        is UpdateState.Downloaded -> release
        is UpdateState.Installing -> release
        is UpdateState.Error -> release
        else -> null
    }

class AppUpdater(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state

    private var downloadJob: Job? = null
    @Volatile private var activeCall: Call? = null

    /** Set when Android's confirm screen was actually started, so a return to the app means it closed. */
    @Volatile internal var promptShown: Boolean = false

    private val updateDir: File get() = File(context.cacheDir, "update")

    /**
     * OkHttp with IPv4 tried first: GitHub's download host also has IPv6 addresses, and on some
     * mobile networks a poor IPv6 route made the platform client wait minutes before falling back.
     */
    private val http: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .dns(Ipv4FirstDns)
            .build()
    }

    private val updaterPrefs get() = context.getSharedPreferences("app_updater", Context.MODE_PRIVATE)

    /** True when a newer version is waiting (Settings shows a dot). */
    val hasUpdateReady: Boolean
        get() = _state.value.let { it is UpdateState.Available || it is UpdateState.Downloaded }

    /**
     * The daily check: at most once every 20 hours, quietly. A failed quiet check leaves no error
     * behind; a newer version shows up as Available, which puts a dot on Settings.
     */
    fun maybeDailyCheck(enabled: Boolean) {
        if (!enabled) return
        val state = _state.value
        if (state !is UpdateState.Idle && state !is UpdateState.UpToDate && state !is UpdateState.Error) return
        val now = System.currentTimeMillis()
        val last = updaterPrefs.getLong("last_auto_check", 0L)
        if (now - last in 0 until DAILY_CHECK_MS) return
        updaterPrefs.edit().putLong("last_auto_check", now).apply()
        checkForUpdate(silent = true)
    }

    fun checkForUpdate(silent: Boolean = false) {
        val before = _state.value
        when (before) {
            is UpdateState.Checking, is UpdateState.Downloading, is UpdateState.Installing -> return
            else -> Unit
        }
        _state.value = UpdateState.Checking

        scope.launch {
            val result = runCatching { fetchLatestRelease() }
            _state.value = result.fold(
                onSuccess = { release ->
                    when {
                        release == null || !isNewer(release.version, BuildConfig.VERSION_NAME) -> UpdateState.UpToDate
                        else -> completeApk(release)?.let { UpdateState.Downloaded(release, it.length()) }
                            ?: UpdateState.Available(release)
                    }
                },
                onFailure = { err ->
                    if (silent) before
                    else UpdateState.Error("Couldn't check for updates: ${err.message ?: "no connection"}")
                }
            )
        }
    }

    /** Downloads the APK (or reuses a finished one). Ends in Downloaded; never opens the installer. */
    fun download(release: AppReleaseInfo) {
        if (downloadJob?.isActive == true) return
        completeApk(release)?.let {
            _state.value = UpdateState.Downloaded(release, it.length())
            return
        }

        val startedAt = SystemClock.elapsedRealtime()
        _state.value = UpdateState.Downloading(release, startedAtMs = startedAt)
        downloadJob = scope.launch {
            try {
                val file = downloadApk(release) { done, total, bps ->
                    _state.value = UpdateState.Downloading(release, done, total, startedAt, bps)
                }
                _state.value = UpdateState.Downloaded(release, file.length())
            } catch (e: CancellationException) {
                _state.value = UpdateState.Available(release)
                throw e
            } catch (e: Exception) {
                _state.value = if (_state.value is UpdateState.Downloading && activeCall?.isCanceled() == true) {
                    UpdateState.Available(release)
                } else {
                    UpdateState.Error("Download failed: ${e.message ?: "network error"}", release)
                }
            } finally {
                activeCall = null
            }
        }
    }

    fun cancelDownload() {
        val release = (_state.value as? UpdateState.Downloading)?.release ?: return
        activeCall?.cancel()
        downloadJob?.cancel()
        downloadJob = null
        partFile(release).delete()
        _state.value = UpdateState.Available(release)
    }

    /** Hands the finished APK to Android's installer. Called only from the Install button. */
    fun install(release: AppReleaseInfo) {
        val file = completeApk(release)
        if (file == null) {
            download(release)
            return
        }
        if (!context.packageManager.canRequestPackageInstalls()) {
            val intent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
            _state.value = UpdateState.Downloaded(
                release, file.length(),
                note = "Allow Vega Launcher to install apps, then come back and tap Install."
            )
            return
        }
        promptShown = false
        _state.value = UpdateState.Installing(release)
        scope.launch {
            // Copying the APK into the install session takes a moment: never on the main thread
            runCatching { withContext(Dispatchers.IO) { commitInstallSession(file) } }
                .onFailure { err ->
                    _state.value = UpdateState.Error("Couldn't start the installer: ${err.message ?: "unknown error"}", release)
                }
        }
    }

    /**
     * MainActivity came back to the front. If Android's prompt had been shown and the app is still
     * running, the prompt was closed without installing: go back to Downloaded so Install works again.
     */
    fun onAppResumed() {
        val s = _state.value
        if (s !is UpdateState.Installing || !promptShown) return
        // Some installers close their prompt and finish in the background: give a confirmed
        // install a moment to replace the app before offering Install again
        scope.launch {
            kotlinx.coroutines.delay(2500)
            val now = _state.value
            if (now is UpdateState.Installing && now.release == s.release && promptShown) {
                promptShown = false
                backToDownloaded(s.release, "Install not finished? Tap Install to try again.")
            }
        }
    }

    internal fun onInstallFeedback(errorMessage: String?, cancelled: Boolean = false) {
        val release = _state.value.release
        promptShown = false
        when {
            errorMessage == null -> Unit
            cancelled && release != null -> backToDownloaded(release, errorMessage)
            else -> _state.value = UpdateState.Error(errorMessage, release)
        }
    }

    private fun backToDownloaded(release: AppReleaseInfo, note: String) {
        val file = completeApk(release)
        _state.value = if (file != null) {
            UpdateState.Downloaded(release, file.length(), note)
        } else {
            UpdateState.Available(release)
        }
    }

    private suspend fun fetchLatestRelease(): AppReleaseInfo? = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url("https://api.github.com/repos/$REPO/releases/latest")
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", USER_AGENT)
            .build()
        http.newCall(request).execute().use { resp ->
            if (resp.code != 200) error("GitHub returned ${resp.code}")
            val body = resp.body ?: error("empty response")
            val json = JSONObject(body.string())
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
        }
    }

    /**
     * Streams into a .part file and renames it only once every byte has arrived, so a file with
     * the final name is always a complete APK.
     */
    private suspend fun downloadApk(
        release: AppReleaseInfo,
        onProgress: (done: Long, total: Long, bytesPerSecond: Long) -> Unit
    ): File = withContext(Dispatchers.IO) {
        val dir = updateDir
        dir.mkdirs()
        dir.listFiles()?.forEach { it.delete() }
        val part = partFile(release)
        val target = apkFile(release)
        val request = Request.Builder()
            .url(release.apkUrl)
            .header("Accept", "application/octet-stream")
            .header("User-Agent", USER_AGENT)
            .build()
        val call = http.newCall(request)
        activeCall = call
        call.execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            val body = resp.body ?: error("empty response")
            val total = body.contentLength().takeIf { it > 0 } ?: release.apkSizeBytes
            val t0 = SystemClock.uptimeMillis()
            body.byteStream().use { input ->
                part.outputStream().use { out ->
                    val buf = ByteArray(64 * 1024)
                    var written = 0L
                    var lastEmitMs = 0L
                    while (true) {
                        ensureActive()
                        val read = input.read(buf)
                        if (read < 0) break
                        out.write(buf, 0, read)
                        written += read
                        // A few updates a second at most: each one redraws the Settings screen
                        val now = SystemClock.uptimeMillis()
                        if (now - lastEmitMs >= PROGRESS_INTERVAL_MS) {
                            lastEmitMs = now
                            val elapsed = (now - t0).coerceAtLeast(1L)
                            withContext(Dispatchers.Main) { onProgress(written, total, written * 1000L / elapsed) }
                        }
                    }
                    if (total > 0 && written != total) error("incomplete download ($written of $total bytes)")
                    withContext(Dispatchers.Main) { onProgress(written, total, 0L) }
                }
            }
        }
        if (!part.renameTo(target)) error("couldn't save the update file")
        target
    }

    /** The finished APK for this release, if it is on disk and has the expected size. */
    private fun completeApk(release: AppReleaseInfo): File? {
        val f = apkFile(release)
        if (!f.isFile || f.length() <= 0L) return null
        if (release.apkSizeBytes > 0 && f.length() != release.apkSizeBytes) return null
        return f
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

    private fun apkFile(release: AppReleaseInfo) = File(updateDir, "VegaLauncher-${release.version}.apk")
    private fun partFile(release: AppReleaseInfo) = File(updateDir, "VegaLauncher-${release.version}.apk.part")

    /** Deletes APKs for versions that are now installed (or older): left over from the last update. */
    private fun cleanUpOldApks() {
        scope.launch(Dispatchers.IO) {
            updateDir.listFiles()?.forEach { f ->
                val v = f.name.removePrefix("VegaLauncher-").substringBefore(".apk")
                if (f.name.endsWith(".part") || !isNewer(v, BuildConfig.VERSION_NAME)) f.delete()
            }
        }
    }

    /** System DNS, with IPv4 addresses first (IPv6 still used if no IPv4 address works). */
    private object Ipv4FirstDns : Dns {
        override fun lookup(hostname: String): List<InetAddress> =
            Dns.SYSTEM.lookup(hostname).sortedBy { if (it is Inet4Address) 0 else 1 }
    }

    companion object {
        const val REPO = "Abhi-DBZ/Vega-Launcher"
        private const val PROGRESS_INTERVAL_MS = 150L
        private const val DAILY_CHECK_MS = 20L * 60 * 60 * 1000
        private const val USER_AGENT = "VegaLauncher-Android"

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
        cleanUpOldApks()
    }
}

class UpdateInstallReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val updater = AppUpdater.activeInstance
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
                        .onSuccess { updater?.promptShown = true }
                        .onFailure { updater?.onInstallFeedback("Couldn't open Android's installer. Tap Install to try again.", cancelled = true) }
                } else {
                    updater?.onInstallFeedback("Open Settings and tap Install to finish the update.", cancelled = true)
                }
            }
            PackageInstaller.STATUS_SUCCESS -> updater?.onInstallFeedback(null)
            PackageInstaller.STATUS_FAILURE_ABORTED ->
                updater?.onInstallFeedback("Install cancelled. Tap Install to try again.", cancelled = true)
            PackageInstaller.STATUS_FAILURE_CONFLICT -> updater?.onInstallFeedback(
                "Couldn't update over this build (different signing key, pre-v0.8.0). Uninstall the old copy once and install this update; later updates install in place."
            )
            PackageInstaller.STATUS_FAILURE_BLOCKED ->
                updater?.onInstallFeedback("Install blocked. Allow Vega Launcher to install apps in Settings.")
            PackageInstaller.STATUS_FAILURE_STORAGE ->
                updater?.onInstallFeedback("Not enough storage to install the update.")
            else -> {
                val msg = intent.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE) ?: "unknown error"
                updater?.onInstallFeedback("Install failed ($status): $msg")
            }
        }
    }
}
