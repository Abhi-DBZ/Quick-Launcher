package com.quicklauncher.app.core

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

/**
 * Drawer-search unit conversion: "5 km in miles", "70kg to lb", "100 f in c", "2 cups to ml".
 * Length, weight, volume, speed and temperature. Returns e.g. "3.107 mi", or null.
 */
object UnitConverter {
    private enum class Kind { LENGTH, WEIGHT, VOLUME, SPEED, TEMP }
    private data class UnitDef(val symbol: String, val kind: Kind, val toBase: Double)

    private val units: Map<String, UnitDef> = buildMap {
        fun add(symbol: String, kind: Kind, factor: Double, vararg names: String) {
            val u = UnitDef(symbol, kind, factor)
            put(symbol.lowercase(Locale.ROOT), u)
            names.forEach { put(it, u) }
        }
        // Length, base metre
        add("mm", Kind.LENGTH, 0.001, "millimeter", "millimeters", "millimetre", "millimetres")
        add("cm", Kind.LENGTH, 0.01, "centimeter", "centimeters", "centimetre", "centimetres")
        add("m", Kind.LENGTH, 1.0, "meter", "meters", "metre", "metres")
        add("km", Kind.LENGTH, 1000.0, "kms", "kilometer", "kilometers", "kilometre", "kilometres")
        add("in", Kind.LENGTH, 0.0254, "inch", "inches", "\"")
        add("ft", Kind.LENGTH, 0.3048, "foot", "feet", "'")
        add("yd", Kind.LENGTH, 0.9144, "yard", "yards", "yds")
        add("mi", Kind.LENGTH, 1609.344, "mile", "miles")
        add("nmi", Kind.LENGTH, 1852.0, "nautical mile", "nautical miles")
        // Weight, base kilogram
        add("mg", Kind.WEIGHT, 1e-6, "milligram", "milligrams")
        add("g", Kind.WEIGHT, 0.001, "gram", "grams", "gm", "gms")
        add("kg", Kind.WEIGHT, 1.0, "kgs", "kilo", "kilos", "kilogram", "kilograms")
        add("t", Kind.WEIGHT, 1000.0, "tonne", "tonnes", "ton", "tons")
        add("oz", Kind.WEIGHT, 0.028349523125, "ounce", "ounces")
        add("lb", Kind.WEIGHT, 0.45359237, "lbs", "pound", "pounds")
        add("st", Kind.WEIGHT, 6.35029318, "stone", "stones")
        // Volume, base litre
        add("ml", Kind.VOLUME, 0.001, "milliliter", "milliliters", "millilitre", "millilitres")
        add("l", Kind.VOLUME, 1.0, "liter", "liters", "litre", "litres", "ltr")
        add("gal", Kind.VOLUME, 3.785411784, "gallon", "gallons")
        add("qt", Kind.VOLUME, 0.946352946, "quart", "quarts")
        add("pt", Kind.VOLUME, 0.473176473, "pint", "pints")
        add("cup", Kind.VOLUME, 0.2365882365, "cups")
        add("fl oz", Kind.VOLUME, 0.0295735295625, "floz", "fluid ounce", "fluid ounces")
        add("tbsp", Kind.VOLUME, 0.01478676478125, "tablespoon", "tablespoons")
        add("tsp", Kind.VOLUME, 0.00492892159375, "teaspoon", "teaspoons")
        // Speed, base metre per second
        add("km/h", Kind.SPEED, 1 / 3.6, "kmh", "kph", "kmph", "kilometers per hour", "kilometres per hour")
        add("mph", Kind.SPEED, 0.44704, "miles per hour")
        add("m/s", Kind.SPEED, 1.0, "mps", "meters per second", "metres per second")
        add("kn", Kind.SPEED, 0.514444, "knot", "knots", "kt")
        // Temperature (converted by formula)
        add("°C", Kind.TEMP, 0.0, "c", "°c", "celsius", "centigrade", "degc")
        add("°F", Kind.TEMP, 0.0, "f", "°f", "fahrenheit", "degf")
        add("K", Kind.TEMP, 0.0, "k", "kelvin", "kelvins")
    }

    private val pattern = Regex(
        """^\s*(-?\d+(?:[.,]\d+)?)\s*([a-z°/"' ]+?)\s+(?:in|to|into|as|=)\s+([a-z°/"' ]+?)\s*$""",
        RegexOption.IGNORE_CASE
    )

    fun convert(query: String): String? {
        val m = pattern.matchEntire(query.trim()) ?: return null
        val value = m.groupValues[1].replace(',', '.').toDoubleOrNull() ?: return null
        val from = lookup(m.groupValues[2]) ?: return null
        val to = lookup(m.groupValues[3]) ?: return null
        if (from.kind != to.kind || from == to) return null
        val result = if (from.kind == Kind.TEMP) {
            val c = when (from.symbol) {
                "°F" -> (value - 32) * 5 / 9
                "K" -> value - 273.15
                else -> value
            }
            when (to.symbol) {
                "°F" -> c * 9 / 5 + 32
                "K" -> c + 273.15
                else -> c
            }
        } else {
            value * from.toBase / to.toBase
        }
        return "${format(result)} ${to.symbol}"
    }

    private fun lookup(raw: String): UnitDef? {
        val key = raw.trim().lowercase(Locale.ROOT).replace(Regex("\\s+"), " ")
        return units[key] ?: units[key.removePrefix("degrees ").removePrefix("degree ")]
    }

    private fun format(v: Double): String {
        val pattern = when {
            abs(v) >= 100 -> "#,##0.##"
            abs(v) >= 1 -> "#,##0.###"
            else -> "#,##0.#####"
        }
        return DecimalFormat(pattern, DecimalFormatSymbols(Locale.getDefault())).format(v)
    }
}
