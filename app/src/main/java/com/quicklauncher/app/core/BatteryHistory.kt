package com.quicklauncher.app.core

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.core.content.ContextCompat

/**
 * Battery level over the last two days, for the battery sheet's chart and on-battery estimate.
 * A point is stored only when the level or the charging state changes (about 100 a day), in a
 * small prefs file of its own so the big settings file is never rewritten for it.
 */
object BatteryHistory {
    data class Point(val atMs: Long, val level: Int, val charging: Boolean)

    private const val PREFS = "battery_history"
    private const val KEY = "points"
    private const val KEEP_MS = 48L * 60 * 60 * 1000

    @Volatile private var last: Point? = null

    /** Starts listening while Vega runs (the battery broadcast can't be received from the manifest). */
    fun register(context: Context) {
        val app = context.applicationContext
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context, intent: Intent) = onBatteryIntent(app, intent)
        }
        runCatching {
            ContextCompat.registerReceiver(
                app, receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED), ContextCompat.RECEIVER_NOT_EXPORTED
            )?.let { onBatteryIntent(app, it) }
        }
    }

    private fun onBatteryIntent(context: Context, intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100).takeIf { it > 0 } ?: 100
        if (level < 0) return
        val pct = (level * 100 / scale).coerceIn(0, 100)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        record(context, pct, charging)
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
        runCatching {
            BatteryCare.onBattery(context, pct, charging || plugged, intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1))
        }
    }

    @Synchronized
    fun record(context: Context, level: Int, charging: Boolean) {
        val prev = last ?: points(context).lastOrNull()
        if (prev != null && prev.level == level && prev.charging == charging) return
        val now = System.currentTimeMillis()
        val point = Point(now, level, charging)
        last = point
        val kept = (points(context) + point).filter { now - it.atMs <= KEEP_MS }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, kept.joinToString(",") { "${it.atMs}:${it.level}:${if (it.charging) 1 else 0}" })
            .apply()
    }

    fun points(context: Context): List<Point> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split(',').mapNotNull { item ->
            val p = item.split(':')
            if (p.size != 3) return@mapNotNull null
            val at = p[0].toLongOrNull() ?: return@mapNotNull null
            val lvl = p[1].toIntOrNull() ?: return@mapNotNull null
            Point(at, lvl, p[2] == "1")
        }
    }

    /**
     * Hours left on battery, from how fast the level fell since the phone was last unplugged.
     * Null while charging or until there is at least an hour and 3% of drop to go on.
     */
    fun hoursLeft(points: List<Point>, level: Int, charging: Boolean, nowMs: Long = System.currentTimeMillis()): Float? {
        if (charging || points.isEmpty()) return null
        val run = points.takeLastWhile { !it.charging }
        if (run.isEmpty()) return null
        val start = run.first()
        val hours = (nowMs - start.atMs) / 3_600_000f
        val drop = start.level - level
        if (hours < 1f || drop < 3) return null
        val perHour = drop / hours
        return (level / perHour).coerceAtMost(96f)
    }
}
