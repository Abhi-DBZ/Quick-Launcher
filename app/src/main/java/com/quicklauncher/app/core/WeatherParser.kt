package com.quicklauncher.app.core

import com.quicklauncher.app.data.CityResult
import com.quicklauncher.app.data.WeatherData
import org.json.JSONObject
import kotlin.math.roundToInt

object WeatherParser {
    fun parseForecastJson(json: String, cityName: String, nowMs: Long = System.currentTimeMillis()): WeatherData? =
        runCatching {
            val root = JSONObject(json)
            val current = root.getJSONObject("current")
            val tempC = current.getDouble("temperature_2m")
            val code = current.getInt("weather_code")
            WeatherData(
                temperatureC = tempC,
                weatherCode = code,
                description = describeWeatherCode(code),
                cityName = cityName,
                updatedAtMs = nowMs
            )
        }.getOrNull()

    fun parseGeocodingJson(json: String): List<CityResult> = runCatching {
        val root = JSONObject(json)
        val results = root.optJSONArray("results") ?: return emptyList()
        List(results.length()) { i ->
            val o = results.getJSONObject(i)
            CityResult(
                name = o.optString("name", ""),
                region = o.optString("admin1", ""),
                country = o.optString("country", ""),
                latitude = o.getDouble("latitude"),
                longitude = o.getDouble("longitude")
            )
        }.filter { it.name.isNotBlank() }
    }.getOrDefault(emptyList())

    fun describeWeatherCode(code: Int): String = when (code) {
        0 -> "Clear"
        1 -> "Mostly clear"
        2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Fog"
        51, 53, 55 -> "Drizzle"
        56, 57 -> "Freezing drizzle"
        61, 63, 65 -> "Rain"
        66, 67 -> "Freezing rain"
        71, 73, 75, 77 -> "Snow"
        80, 81, 82 -> "Showers"
        85, 86 -> "Snow showers"
        95 -> "Thunderstorm"
        96, 99 -> "Severe storm"
        else -> "Fair"
    }

    fun formatTemperature(tempC: Double, useFahrenheit: Boolean): String {
        val value = if (useFahrenheit) (tempC * 9.0 / 5.0) + 32.0 else tempC
        val unit = if (useFahrenheit) "°F" else "°C"
        return "${value.roundToInt()}$unit"
    }

    fun formatCompactTemperature(tempC: Double, useFahrenheit: Boolean): String {
        val value = if (useFahrenheit) (tempC * 9.0 / 5.0) + 32.0 else tempC
        return "${value.roundToInt()}°"
    }

    fun formatWeatherLine(data: WeatherData, useFahrenheit: Boolean): String {
        val temp = formatTemperature(data.temperatureC, useFahrenheit)
        val city = data.cityName.takeIf { it.isNotBlank() }
        return if (city != null) {
            "$temp · ${data.description} · $city"
        } else {
            "$temp · ${data.description}"
        }
    }
}
