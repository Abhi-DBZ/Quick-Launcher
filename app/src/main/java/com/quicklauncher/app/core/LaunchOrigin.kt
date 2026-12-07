package com.quicklauncher.app.core

import android.graphics.Rect
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/**
 * Where on screen the last app was opened from (the tapped row, in window pixels), so the opening
 * animation can start there and Home can come back toward it ("Back to app").
 */
object LaunchOrigin {
    private const val TAP_FRESH_MS = 1500L

    private var tapBounds: Rect? = null
    private var tapKey: String? = null
    private var tapAtMs = 0L
    private var pendingReturn = false

    /** Bounds of the row the last launched app came from, or null when it was opened another way. */
    var lastBounds: Rect? = null
        private set

    /** Component key of the last launched app; its Home row glows on return. */
    var glowKey: String? = null
        private set

    /** Bumps each time Vega comes back into view after opening an app. */
    var returnTick by mutableIntStateOf(0)
        private set

    /** Bumps when the opened app's row should light up ("Back to app"). */
    var glowTick by mutableIntStateOf(0)
        private set

    /** An app row was touched: remember where, in case the touch opens the app. */
    fun recordTap(bounds: Rect, appKey: String?) {
        tapBounds = bounds
        tapKey = appKey
        tapAtMs = SystemClock.uptimeMillis()
    }

    /** An app is being opened: the tapped row's bounds if the touch was just now, else null. */
    fun takeLaunchBounds(): Rect? {
        val fresh = tapBounds?.takeIf { SystemClock.uptimeMillis() - tapAtMs < TAP_FRESH_MS }
        lastBounds = fresh
        glowKey = if (fresh != null) tapKey else null
        tapBounds = null
        pendingReturn = true
        return fresh
    }

    /** Vega is visible again after being covered; plays the return animation once per launch. */
    fun onReturnedHome(glow: Boolean) {
        if (!pendingReturn) return
        pendingReturn = false
        returnTick++
        if (glow && glowKey != null) glowTick++
    }
}
