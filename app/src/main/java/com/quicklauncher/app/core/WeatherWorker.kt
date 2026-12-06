package com.quicklauncher.app.core

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.quicklauncher.app.QuickLauncherApp

class WeatherWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as? QuickLauncherApp ?: return Result.success()
        app.weatherRepository.refreshNow()
        return Result.success()
    }
}
