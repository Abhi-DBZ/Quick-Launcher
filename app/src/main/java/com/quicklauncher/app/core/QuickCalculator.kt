package com.quicklauncher.app.core

import java.text.DecimalFormat
import java.util.Locale
import kotlin.math.abs

/**
 * Lightweight inline calculator & unit converter for the drawer search bar.
 * Returns null if the query doesn't look like a math expression or unit conversion.
 */
object QuickCalculator {
    private val formatter = DecimalFormat("#,##0.####")

    fun evaluate(rawQuery: String): String? {
        val q = rawQuery.trim()
        if (q.length < 3) return null

        evaluatePercentOf(q)?.let { return it }
        evaluateUnitConversion(q)?.let { return it }
        return evaluateArithmetic(q)
    }

    private fun evaluatePercentOf(q: String): String? {
        val match = Regex("""^(\d+(?:\.\d+)?)\s*%\s*of\s*(\d+(?:\.\d+)?)$""", RegexOption.IGNORE_CASE)
            .matchEntire(q) ?: return null
        val pct = match.groupValues[1].toDoubleOrNull() ?: return null
        val base = match.groupValues[2].toDoubleOrNull() ?: return null
        return formatNumber((pct / 100.0) * base)
    }

    private fun evaluateUnitConversion(q: String): String? {
        val match = Regex(
            """^(-?\d+(?:\.\d+)?)\s*([a-zA-Z°]+)\s+(?:to|in)\s+([a-zA-Z°]+)$""",
            RegexOption.IGNORE_CASE
        ).matchEntire(q) ?: return null

        val value = match.groupValues[1].toDoubleOrNull() ?: return null
        val from = normalizeUnit(match.groupValues[2])
        val to = normalizeUnit(match.groupValues[3])
        if (from == to) return null

        // Temperature
        val tempResult = when (from to to) {
            "c" to "f" -> value * 9.0 / 5.0 + 32.0
            "f" to "c" -> (value - 32.0) * 5.0 / 9.0
            "c" to "k" -> value + 273.15
            "k" to "c" -> value - 273.15
            else -> null
        }
        if (tempResult != null) return "${formatNumber(tempResult)} ${to.uppercase(Locale.ROOT)}"

        // Length -> meters
        val lengthMeters = mapOf(
            "mm" to 0.001, "cm" to 0.01, "m" to 1.0, "km" to 1000.0,
            "in" to 0.0254, "ft" to 0.3048, "yd" to 0.9144, "mi" to 1609.344
        )
        if (from in lengthMeters && to in lengthMeters) {
            val meters = value * lengthMeters.getValue(from)
            return "${formatNumber(meters / lengthMeters.getValue(to))} $to"
        }

        // Weight -> grams
        val weightGrams = mapOf(
            "mg" to 0.001, "g" to 1.0, "kg" to 1000.0,
            "oz" to 28.349523125, "lb" to 453.59237
        )
        if (from in weightGrams && to in weightGrams) {
            val grams = value * weightGrams.getValue(from)
            return "${formatNumber(grams / weightGrams.getValue(to))} $to"
        }

        return null
    }

    private fun normalizeUnit(raw: String): String = when (raw.lowercase(Locale.ROOT).trimStart('°')) {
        "celsius" -> "c"
        "fahrenheit" -> "f"
        "kelvin" -> "k"
        "kilometer", "kilometers", "kilometre", "kilometres" -> "km"
        "meter", "meters", "metre", "metres" -> "m"
        "centimeter", "centimeters" -> "cm"
        "millimeter", "millimeters" -> "mm"
        "mile", "miles" -> "mi"
        "foot", "feet" -> "ft"
        "inch", "inches" -> "in"
        "yard", "yards" -> "yd"
        "kilogram", "kilograms", "kgs" -> "kg"
        "gram", "grams" -> "g"
        "pound", "pounds", "lbs" -> "lb"
        "ounce", "ounces" -> "oz"
        else -> raw.lowercase(Locale.ROOT).trimStart('°')
    }

    private fun evaluateArithmetic(q: String): String? {
        // Require at least one operator so plain numbers like "2026" don't pop up calculator.
        if (!q.any { it == '+' || it == '-' || it == '*' || it == '/' || it == '×' || it == '÷' }) {
            return null
        }
        val clean = q.replace('×', '*').replace('÷', '/').replace(" ", "")
        if (clean.any { it !in "0123456789.+-*/()" }) return null
        val result = runCatching { Parser(clean).parse() }.getOrNull() ?: return null
        if (result.isNaN() || result.isInfinite()) return null
        return formatNumber(result)
    }

    private fun formatNumber(value: Double): String {
        val normalized = if (abs(value) < 1e-12) 0.0 else value
        return formatter.format(normalized)
    }

    private class Parser(private val s: String) {
        private var pos = 0

        fun parse(): Double {
            val v = parseExpr()
            if (pos < s.length) error("Unexpected char")
            return v
        }

        private fun parseExpr(): Double {
            var x = parseTerm()
            while (pos < s.length) {
                x = when (s[pos]) {
                    '+' -> { pos++; x + parseTerm() }
                    '-' -> { pos++; x - parseTerm() }
                    else -> return x
                }
            }
            return x
        }

        private fun parseTerm(): Double {
            var x = parseFactor()
            while (pos < s.length) {
                x = when (s[pos]) {
                    '*' -> { pos++; x * parseFactor() }
                    '/' -> {
                        pos++
                        val d = parseFactor()
                        if (d == 0.0) return Double.NaN
                        x / d
                    }
                    else -> return x
                }
            }
            return x
        }

        private fun parseFactor(): Double {
            if (pos >= s.length) error("EOF")
            return when (s[pos]) {
                '+' -> { pos++; parseFactor() }
                '-' -> { pos++; -parseFactor() }
                '(' -> {
                    pos++
                    val v = parseExpr()
                    if (pos >= s.length || s[pos] != ')') error("Missing ')'")
                    pos++
                    v
                }
                else -> {
                    val start = pos
                    while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
                    if (start == pos) error("Expected number")
                    s.substring(start, pos).toDouble()
                }
            }
        }
    }
}
