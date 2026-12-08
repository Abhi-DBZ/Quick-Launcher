package com.quicklauncher.app.core

import com.quicklauncher.app.data.CityResult
import com.quicklauncher.app.data.DayForecast
import com.quicklauncher.app.data.HourForecast
import com.quicklauncher.app.data.WeatherData
import com.quicklauncher.app.data.WeatherForecast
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

    /** Parses the weather sheet's request (current + hourly + daily); next 12 hours from now. */
    fun parseFullForecast(json: String, cityName: String, nowMs: Long = System.currentTimeMillis()): WeatherForecast? =
        runCatching {
            val root = JSONObject(json)
            val cur = root.getJSONObject("current")
            val nowTime = cur.optString("time")
            val h = root.getJSONObject("hourly")
            val hTimes = h.getJSONArray("time")
            val hTemp = h.getJSONArray("temperature_2m")
            val hCode = h.getJSONArray("weather_code")
            val hDay = h.optJSONArray("is_day")
            val hRain = h.optJSONArray("precipitation_probability")
            // The hour that contains "now" (local times sort as text)
            var start = 0
            val nowHour = nowTime.take(13)
            for (i in 0 until hTimes.length()) {
                if (hTimes.getString(i).take(13) >= nowHour) { start = i; break }
            }
            val hourly = (start until minOf(start + 24, hTimes.length())).map { i ->
                HourForecast(
                    time = hTimes.getString(i),
                    temperatureC = hTemp.optDouble(i, 0.0),
                    weatherCode = hCode.optInt(i, 0),
                    isDay = (hDay?.optInt(i, 1) ?: 1) == 1,
                    rainChance = hRain?.optInt(i, 0) ?: 0
                )
            }
            val d = root.getJSONObject("daily")
            val dTimes = d.getJSONArray("time")
            val daily = (0 until dTimes.length()).map { i ->
                DayForecast(
                    date = dTimes.getString(i),
                    weatherCode = d.getJSONArray("weather_code").optInt(i, 0),
                    maxC = d.getJSONArray("temperature_2m_max").optDouble(i, 0.0),
                    minC = d.getJSONArray("temperature_2m_min").optDouble(i, 0.0),
                    rainChance = d.optJSONArray("precipitation_probability_max")?.optInt(i, 0) ?: 0,
                    rainMm = d.optJSONArray("precipitation_sum")?.optDouble(i, 0.0) ?: 0.0,
                    sunrise = d.optJSONArray("sunrise")?.optString(i).orEmpty(),
                    sunset = d.optJSONArray("sunset")?.optString(i).orEmpty(),
                    uvMax = d.optJSONArray("uv_index_max")?.optDouble(i, 0.0) ?: 0.0
                )
            }
            WeatherForecast(
                cityName = cityName,
                updatedAtMs = nowMs,
                temperatureC = cur.getDouble("temperature_2m"),
                feelsLikeC = cur.optDouble("apparent_temperature", cur.getDouble("temperature_2m")),
                humidity = cur.optInt("relative_humidity_2m", 0),
                windKmh = cur.optDouble("wind_speed_10m", 0.0),
                weatherCode = cur.getInt("weather_code"),
                isDay = cur.optInt("is_day", 1) == 1,
                hourly = hourly,
                daily = daily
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
