package com.quicklauncher.app.core

import com.quicklauncher.app.data.WeatherForecast
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/** The short lines under the clock: rain coming soon, and a holiday today or tomorrow. */
object HeadsUp {
    private const val HOUR_MS = 3_600_000L
    private const val LOOK_AHEAD_MS = 3 * HOUR_MS

    private fun isRain(code: Int) = code in 51..67 || code in 80..82 || code in 95..99
    private fun isSnow(code: Int) = code in 71..77 || code in 85..86

    /**
     * "Rain in about 40 min · 70%" when the hourly forecast has rain (or a 50%+ chance of it)
     * in the next 3 hours; null otherwise, or when the forecast is too old to trust.
     */
    fun rainText(forecast: WeatherForecast?, nowMs: Long, use24h: Boolean): String? {
        if (forecast == null || nowMs - forecast.updatedAtMs > LOOK_AHEAD_MS) return null
        val parse = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
        for (h in forecast.hourly) {
            val start = runCatching { parse.parse(h.time)?.time }.getOrNull() ?: continue
            if (start + HOUR_MS <= nowMs) continue
            if (start > nowMs + LOOK_AHEAD_MS) break
            val snow = isSnow(h.weatherCode)
            if (!isRain(h.weatherCode) && !snow && h.rainChance < 50) continue
            val kind = when {
                h.weatherCode in 95..99 -> "Storm"
                snow -> "Snow"
                else -> "Rain"
            }
            val chance = if (h.rainChance > 0) " · ${h.rainChance}%" else ""
            val mins = (start - nowMs) / 60_000L
            return when {
                mins <= 0 -> "$kind likely now$chance"
                mins < 90 -> "$kind in about ${((mins + 4) / 5 * 5).coerceAtLeast(5)} min$chance"
                else -> "$kind around ${SimpleDateFormat(if (use24h) "HH:mm" else "h a", Locale.getDefault()).format(Date(start))}$chance"
            }
        }
        return null
    }

    /** "Today: Diwali" or "Tomorrow: Christmas Day" from the holiday calendars; null if neither. */
    fun holidayText(holidays: List<CalendarRepository.Holiday>, nowMs: Long): String? {
        if (holidays.isEmpty()) return null
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val today = fmt.format(Date(nowMs))
        val tomorrow = fmt.format(Calendar.getInstance().apply {
            timeInMillis = nowMs
            add(Calendar.DAY_OF_YEAR, 1)
        }.time)
        fun names(day: String) = holidays.filter { it.day == day }.map { it.title }.distinct().take(2)
        names(today).takeIf { it.isNotEmpty() }?.let { return "Today: ${it.joinToString(" & ")}" }
        names(tomorrow).takeIf { it.isNotEmpty() }?.let { return "Tomorrow: ${it.joinToString(" & ")}" }
        return null
    }
}
