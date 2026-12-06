package com.quicklauncher.app

import com.quicklauncher.app.core.WeatherParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class WeatherParserTest {
    @Test
    fun parsesOpenMeteoCurrentForecast() {
        val json = """
            {
              "latitude": 28.61,
              "longitude": 77.20,
              "current": {
                "temperature_2m": 26.4,
                "weather_code": 2
              }
            }
        """.trimIndent()

        val parsed = WeatherParser.parseForecastJson(json, "Delhi", nowMs = 1000L)
        assertNotNull(parsed)
        assertEquals(26.4, parsed!!.temperatureC, 0.01)
        assertEquals("Partly cloudy", parsed.description)
        assertEquals("26°C · Partly cloudy · Delhi", WeatherParser.formatWeatherLine(parsed, useFahrenheit = false))
        assertEquals("80°F · Partly cloudy · Delhi", WeatherParser.formatWeatherLine(parsed, useFahrenheit = true))
    }

    @Test
    fun parsesGeocodingResults() {
        val json = """
            {
              "results": [
                {
                  "name": "Mumbai",
                  "admin1": "Maharashtra",
                  "country": "India",
                  "latitude": 19.076,
                  "longitude": 72.877
                }
              ]
            }
        """.trimIndent()

        val cities = WeatherParser.parseGeocodingJson(json)
        assertEquals(1, cities.size)
        assertEquals("Mumbai, Maharashtra, India", cities[0].displayName)
    }
}
