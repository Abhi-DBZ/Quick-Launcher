package com.quicklauncher.app.core

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.quicklauncher.app.MainActivity
import com.quicklauncher.app.R
import com.quicklauncher.app.launcherApp

/**
 * Battery health reminders while charging: "unplug now" once the level reaches 80% or 90%, and
 * a warning when the battery runs hot. Each fires once per charge and is cleared on unplugging.
 * Fed by [BatteryHistory]'s battery receiver.
 */
object BatteryCare {
    private const val CHANNEL = "battery_care"
    private const val PREFS = "battery_care"
    private const val ID_LIMIT = 4101
    private const val ID_HEAT = 4102
    /** Tenths of a degree: warn at 42 °C, allow another warning once it is back under 39 °C. */
    private const val HOT_TENTHS = 420
    private const val COOL_TENTHS = 390

    fun canNotify(context: Context): Boolean =
        (Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()

    @Synchronized
    fun onBattery(context: Context, level: Int, charging: Boolean, tempTenths: Int) {
        val settings = runCatching { context.launcherApp.settings }.getOrNull() ?: return
        val limit = settings.chargeLimit.value
        val heatOn = settings.chargeHeatWarning.value
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val wasCharging = p.getBoolean("charging", false)

        if (!charging) {
            if (wasCharging) {
                p.edit().putBoolean("charging", false).putBoolean("limit_done", false)
                    .putBoolean("heat_done", false).apply()
                val nm = NotificationManagerCompat.from(context)
                nm.cancel(ID_LIMIT)
                nm.cancel(ID_HEAT)
            }
            return
        }
        if (!wasCharging) {
            // A new charge: remember where it started, so plugging in above the limit stays quiet
            p.edit().putBoolean("charging", true).putInt("start_level", level)
                .putBoolean("limit_done", false).putBoolean("heat_done", false).apply()
        }
        if (limit > 0 && !p.getBoolean("limit_done", false) && level >= limit &&
            p.getInt("start_level", 0) < limit
        ) {
            p.edit().putBoolean("limit_done", true).apply()
            notify(
                context, ID_LIMIT,
                "Battery at $level%",
                "Unplug now to keep the battery healthy. Vega reminds you at $limit%."
            )
        }
        if (heatOn && tempTenths > 0) {
            val heatDone = p.getBoolean("heat_done", false)
            if (!heatDone && tempTenths >= HOT_TENTHS) {
                p.edit().putBoolean("heat_done", true).apply()
                notify(
                    context, ID_HEAT,
                    "Phone is hot while charging (${tempTenths / 10} °C)",
                    "Take off the case, move it out of the sun or unplug for a while. Heat wears the battery."
                )
            } else if (heatDone && tempTenths < COOL_TENTHS) {
                p.edit().putBoolean("heat_done", false).apply()
                NotificationManagerCompat.from(context).cancel(ID_HEAT)
            }
        }
    }

    private fun notify(context: Context, id: Int, title: String, text: String) {
        if (!canNotify(context)) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (nm.getNotificationChannel(CHANNEL) == null) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "Battery care", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Unplug reminder and heat warning while charging"
                }
            )
        }
        val open = PendingIntent.getActivity(
            context, id,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val n = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_battery)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        @Suppress("MissingPermission")
        runCatching { NotificationManagerCompat.from(context).notify(id, n) }
    }
}
