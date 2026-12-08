package com.quicklauncher.app

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import android.content.Context
import com.quicklauncher.app.core.AppRepository
import com.quicklauncher.app.core.AppUpdater
import com.quicklauncher.app.core.CalendarRepository
import com.quicklauncher.app.core.IconLoader
import com.quicklauncher.app.core.MediaControllerHelper
import com.quicklauncher.app.core.WeatherRepository
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.widget.AppWidgetHelper

class QuickLauncherApp : Application() {
    lateinit var settings: SettingsStore
        private set
    lateinit var appRepository: AppRepository
        private set
    lateinit var iconLoader: IconLoader
        private set
    lateinit var weatherRepository: WeatherRepository
        private set
    lateinit var calendarRepository: CalendarRepository
        private set
    lateinit var mediaHelper: MediaControllerHelper
        private set
    lateinit var widgetHelper: AppWidgetHelper
        private set
    lateinit var appUpdater: AppUpdater
        private set

    override fun onCreate() {
        super.onCreate()
        settings = SettingsStore(this)
        appRepository = AppRepository(this, settings)
        iconLoader = IconLoader(this)
        weatherRepository = WeatherRepository(this, settings)
        calendarRepository = CalendarRepository(this)
        mediaHelper = MediaControllerHelper(this)
        widgetHelper = AppWidgetHelper(this)
        appUpdater = AppUpdater(this)

        weatherRepository.schedulePeriodicUpdates()
        com.quicklauncher.app.core.BatteryHistory.register(this)
        com.quicklauncher.app.core.AutoBackup.schedule(this)

        // Save the step count before the screen goes off and before a restart / power-off, so
        // no steps are lost when the phone's step counter starts again from 0
        val stepSaver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                settings.flushSteps(sync = intent.action == Intent.ACTION_SHUTDOWN)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SHUTDOWN)
        }
        runCatching { ContextCompat.registerReceiver(this, stepSaver, filter, ContextCompat.RECEIVER_NOT_EXPORTED) }
    }
}

val Context.launcherApp: QuickLauncherApp
    get() = applicationContext as QuickLauncherApp
