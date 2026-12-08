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
import com.quicklauncher.app.data.WeatherForecast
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

    private val _forecast = MutableStateFlow<WeatherForecast?>(loadCachedForecast())
    /** Hourly + 7-day forecast for the weather sheet; loaded when the sheet opens. */
    val forecast: StateFlow<WeatherForecast?> = _forecast

    /** True when a place is set (city, or GPS with permission). */
    fun hasLocation(): Boolean = resolveCoordinates() != null

    /** Loads the full forecast unless the cached one is newer than [maxAgeMs]. */
    suspend fun refreshForecast(maxAgeMs: Long = 30L * 60 * 1000): Boolean = withContext(Dispatchers.IO) {
        val cached = _forecast.value
        if (cached != null && System.currentTimeMillis() - cached.updatedAtMs < maxAgeMs) return@withContext true
        val (lat, lon, cityLabel) = resolveCoordinates() ?: return@withContext false
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
            "&current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code,is_day" +
            "&hourly=temperature_2m,weather_code,precipitation_probability,is_day" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max,precipitation_sum,sunrise,sunset,uv_index_max" +
            "&timezone=auto&forecast_days=7"
        val body = httpGet(url) ?: return@withContext false
        val parsed = WeatherParser.parseFullForecast(body, cityLabel) ?: return@withContext false
        _forecast.value = parsed
        prefs.edit().putString("forecast_json", body).putString("forecast_city", cityLabel)
            .putLong("forecast_at", parsed.updatedAtMs).apply()
        // Keep the Home status line in step with the sheet
        val now = WeatherData(parsed.temperatureC, parsed.weatherCode, WeatherParser.describeWeatherCode(parsed.weatherCode), cityLabel, parsed.updatedAtMs)
        _weather.value = now
        saveCached(now)
        true
    }

    /** True when the saved hourly forecast is old (2.5 h+) or shows a chance of rain in the next 6 hours. */
    private fun needsFullForecast(): Boolean {
        val f = _forecast.value ?: return true
        val now = System.currentTimeMillis()
        if (now - f.updatedAtMs > 150L * 60 * 1000) return true
        val parse = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm", java.util.Locale.US)
        return f.hourly.any { h ->
            val start = runCatching { parse.parse(h.time)?.time }.getOrNull() ?: return@any false
            val code = h.weatherCode
            start + 3_600_000L > now && start < now + 6 * 3_600_000L &&
                (h.rainChance >= 30 || code in 51..67 || code in 71..77 || code in 80..86 || code in 95..99)
        }
    }

    private fun loadCachedForecast(): WeatherForecast? {
        val body = prefs.getString("forecast_json", null) ?: return null
        return WeatherParser.parseFullForecast(
            body, prefs.getString("forecast_city", "") ?: "", prefs.getLong("forecast_at", 0L)
        )
    }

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
        // The rain alert needs the hourly forecast. In the background, fetch the full one (it updates
        // the status line too) only when rain may be near or the saved one is getting old; otherwise
        // the small current-weather request is enough. Opening Home refreshes it anyway.
        if (settings.rainAlert.value && needsFullForecast() && refreshForecast(maxAgeMs = 5L * 60 * 1000)) {
            return@withContext true
        }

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
