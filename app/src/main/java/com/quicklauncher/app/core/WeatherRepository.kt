package com.quicklauncher.app.core

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.core.content.ContextCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.quicklauncher.app.data.CityResult
import com.quicklauncher.app.data.SettingsStore
import com.quicklauncher.app.data.WeatherData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class WeatherRepository(
    private val context: Context,
    private val settings: SettingsStore
) {
    private val prefs = context.applicationContext.getSharedPreferences("weather_cache", Context.MODE_PRIVATE)

    private val _weather = MutableStateFlow<WeatherData?>(loadCached())
    val weather: StateFlow<WeatherData?> = _weather

    fun schedulePeriodicUpdates() {
        val wm = WorkManager.getInstance(context)
        if (!settings.showWeather.value) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        val minutes = settings.weatherRefreshMinutes.value.toLong().coerceAtLeast(30L)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<WeatherWorker>(minutes, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build()
        wm.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    suspend fun searchCities(query: String): List<CityResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        val encoded = URLEncoder.encode(trimmed, "UTF-8")
        val url = "https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=6&language=en&format=json"
        val body = httpGet(url) ?: return@withContext emptyList()
        WeatherParser.parseGeocodingJson(body)
    }

    suspend fun refreshNow(): Boolean = withContext(Dispatchers.IO) {
        if (!settings.showWeather.value) return@withContext false

        val coords = resolveCoordinates() ?: return@withContext false
        val (lat, lon, cityLabel) = coords
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code&timezone=auto"
        val body = httpGet(url) ?: return@withContext false
        val parsed = WeatherParser.parseForecastJson(body, cityLabel) ?: return@withContext false
        _weather.value = parsed
        saveCached(parsed)
        true
    }

    private fun resolveCoordinates(): Triple<Double, Double, String>? {
        if (settings.weatherUseGps.value && hasLocationPermission()) {
            val lm = context.getSystemService(LocationManager::class.java)
            val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER, LocationManager.GPS_PROVIDER)
            for (provider in providers) {
                @Suppress("MissingPermission")
                val loc = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
                if (loc != null) {
                    val label = settings.weatherCityName.value.ifBlank { "Local" }
                    return Triple(loc.latitude, loc.longitude, label)
                }
            }
        }
        val lat = settings.weatherLat.value
        val lon = settings.weatherLon.value
        if (!lat.isNaN() && !lon.isNaN()) {
            return Triple(lat, lon, settings.weatherCityName.value)
        }
        return null
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun httpGet(urlStr: String): String? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
            requestMethod = "GET"
            setRequestProperty("User-Agent", "VegaLauncher/1.0")
        }
        try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.bufferedReader().use { it.readText() }
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun loadCached(): WeatherData? {
        if (!prefs.contains("tempC")) return null
        return WeatherData(
            temperatureC = Double.fromBits(prefs.getLong("tempC", 0L)),
            weatherCode = prefs.getInt("code", 0),
            description = prefs.getString("desc", "") ?: "",
            cityName = prefs.getString("city", "") ?: "",
            updatedAtMs = prefs.getLong("updated", 0L)
        )
    }

    private fun saveCached(data: WeatherData) {
        prefs.edit()
            .putLong("tempC", data.temperatureC.toBits())
            .putInt("code", data.weatherCode)
            .putString("desc", data.description)
            .putString("city", data.cityName)
            .putLong("updated", data.updatedAtMs)
            .apply()
    }

    companion object {
        private const val WORK_NAME = "quick_launcher_weather"
    }
}
