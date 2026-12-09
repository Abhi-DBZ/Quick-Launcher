package com.quicklauncher.app.core

import android.app.ActivityOptions
import android.app.PendingIntent
import android.os.Build

object PendingIntents {
    /**
     * Sends another app's PendingIntent (a notification's tap action, an alarm's "show" intent)
     * so the screen it opens really appears. From Android 14, Android silently drops the
     * activity start unless the sender (Vega, which is on screen) explicitly allows it; a plain
     * send() then does nothing at all and no error comes back.
     */
    fun sendOpeningActivity(pi: PendingIntent) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            val opts = ActivityOptions.makeBasic()
                .setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
            pi.send(null, 0, null, null, null, null, opts.toBundle())
        } else {
            pi.send()
        }
    }
}
