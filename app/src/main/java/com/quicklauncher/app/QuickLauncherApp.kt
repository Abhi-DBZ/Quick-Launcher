package com.quicklauncher.app

import android.app.Application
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
    }
}

val Context.launcherApp: QuickLauncherApp
    get() = applicationContext as QuickLauncherApp
