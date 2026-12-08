package com.quicklauncher.app.core

import android.content.Context
import android.os.Handler
import android.os.HandlerThread
import android.view.FrameMetrics
import android.view.Window
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Optional slow-frame log (Settings › About › Performance check). While on, Android reports how long
 * every frame took; a frame counts as slow when it takes more than 1.5 refresh periods (12.5 ms at
 * 120 Hz). Counts are kept per screen, so a day of normal use shows where Vega stutters.
 * Off by default; when off nothing is listened to.
 */
object FrameWatch {
    data class Stat(val frames: Long, val slow: Long, val worstMs: Int)

    private const val PREFS = "frame_watch"
    private const val KEY_ON = "on"

    /** The screen being drawn: "Home", "Drawer" or "Settings". */
    @Volatile var screen: String = "Home"

    private val counts = HashMap<String, LongArray>() // frames, slow, worst ms
    private val _stats = MutableStateFlow<Map<String, Stat>>(emptyMap())
    val stats: StateFlow<Map<String, Stat>> = _stats

    private var thread: HandlerThread? = null
    private var listener: Window.OnFrameMetricsAvailableListener? = null
    private var window: Window? = null
    private var lastPublish = 0L

    fun isOn(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ON, false)

    fun setOn(context: Context, on: Boolean, window: Window?) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_ON, on).apply()
        if (on && window != null) attach(window) else detach()
    }

    /** Called from the activity; listens only when the log is switched on. */
    fun attachIfOn(context: Context, window: Window) {
        if (isOn(context)) attach(window)
    }

    @Synchronized
    fun attach(w: Window) {
        if (listener != null && window === w) return
        detach()
        val t = HandlerThread("vega-frames").apply { start() }
        val refreshHz = runCatching { w.windowManager.defaultDisplay.refreshRate }.getOrDefault(60f).coerceAtLeast(30f)
        val budgetNs = (1_000_000_000.0 / refreshHz * 1.5).toLong()
        val l = Window.OnFrameMetricsAvailableListener { _, metrics, _ ->
            val total = metrics.getMetric(FrameMetrics.TOTAL_DURATION)
            if (metrics.getMetric(FrameMetrics.FIRST_DRAW_FRAME) == 1L) return@OnFrameMetricsAvailableListener
            record(total, budgetNs)
        }
        runCatching { w.addOnFrameMetricsAvailableListener(l, Handler(t.looper)) }
            .onFailure { t.quitSafely(); return }
        thread = t
        listener = l
        window = w
    }

    @Synchronized
    fun detach() {
        val l = listener
        val w = window
        if (l != null && w != null) runCatching { w.removeOnFrameMetricsAvailableListener(l) }
        thread?.quitSafely()
        thread = null
        listener = null
        window = null
    }

    fun reset() {
        synchronized(counts) { counts.clear() }
        _stats.value = emptyMap()
    }

    private fun record(totalNs: Long, budgetNs: Long) {
        val now = System.currentTimeMillis()
        synchronized(counts) {
            val c = counts.getOrPut(screen) { LongArray(3) }
            c[0]++
            if (totalNs > budgetNs) c[1]++
            val ms = totalNs / 1_000_000L
            if (ms > c[2]) c[2] = ms
            // Publish at most twice a second so the log itself costs nothing noticeable
            if (now - lastPublish > 500L) {
                lastPublish = now
                _stats.value = counts.mapValues { (_, v) -> Stat(v[0], v[1], v[2].toInt()) }
            }
        }
    }
}
