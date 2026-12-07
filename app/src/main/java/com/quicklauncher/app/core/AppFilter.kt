package com.quicklauncher.app.core

import com.quicklauncher.app.data.AppEntry
import java.util.Locale

object AppFilter {
    val ALPHABET: List<Char> = listOf('#') + ('A'..'Z').toList()

    /**
     * Filters and ranks apps matching [query].
     * Prefix matches rank first, then word-boundary matches, then substring matches, and
     * last the typo-tolerant ones ("whtsap" or "watsapp" still finds WhatsApp).
     */
    fun filterApps(apps: List<AppEntry>, query: String): List<AppEntry> {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) return apps
        val qFlat = flatten(q)

        return apps.mapNotNull { app ->
            val label = app.displayLabel.lowercase(Locale.getDefault())
            val orig = app.originalLabel.lowercase(Locale.getDefault())
            val pkg = app.packageName.lowercase(Locale.getDefault())

            val score = when {
                label.startsWith(q) -> 0
                orig.startsWith(q) -> 1
                label.split(' ', '-', '_').any { it.startsWith(q) } -> 2
                label.contains(q) -> 3
                orig.contains(q) -> 4
                pkg.contains(q) -> 5
                fuzzyScore(qFlat, label) >= 0 -> 6 + fuzzyScore(qFlat, label)
                fuzzyScore(qFlat, orig) >= 0 -> 8 + fuzzyScore(qFlat, orig)
                else -> -1
            }
            if (score >= 0) score to app else null
        }
            .sortedWith(compareBy<Pair<Int, AppEntry>> { it.first }.thenBy { it.second.displayLabel.lowercase(Locale.getDefault()) })
            .map { it.second }
    }

    /** Lowercase letters and digits only, so "WPS Office" and "wps-office" compare alike. */
    private fun flatten(s: String): String = s.filter { it.isLetterOrDigit() }

    /**
     * Typo-tolerant match of an already-flattened query against a label:
     * 0 = the query's letters appear in order in the label, starting at a word's first letter
     *     ("whtsap" in "whatsapp", "gmap" in "google maps");
     * 1 = a word of the label starts with the query give or take one typo (two for long queries):
     *     a wrong, missing, extra or swapped letter ("camrea" for "camera", "spotfy" for "spotify");
     * -1 = no match. Queries shorter than 3 letters never match fuzzily.
     */
    fun fuzzyScore(qFlat: String, labelLower: String): Int {
        if (qFlat.length < 3) return -1
        val words = labelLower.split(' ', '-', '_', '.', '&', '+').map { flatten(it) }.filter { it.isNotEmpty() }
        if (words.isEmpty()) return -1
        val joined = words.joinToString("")
        var start = 0
        for (w in words) {
            if (w[0] == qFlat[0] && isSubsequence(qFlat, joined, start)) return 0
            start += w.length
        }
        if (qFlat.length < 4) return -1
        val allowed = if (qFlat.length <= 6) 1 else 2
        val candidates = words + joined
        for (w in candidates) {
            for (len in (qFlat.length - 1)..(qFlat.length + 1)) {
                if (len < 1 || len > w.length) continue
                if (osaDistance(qFlat, w.substring(0, len), allowed) <= allowed) return 1
            }
        }
        return -1
    }

    private fun isSubsequence(q: String, text: String, from: Int): Boolean {
        var i = 0
        var j = from
        while (i < q.length && j < text.length) {
            if (q[i] == text[j]) i++
            j++
        }
        return i == q.length
    }

    /** Optimal string alignment distance (edits plus adjacent swaps), giving up above [limit]. */
    private fun osaDistance(a: String, b: String, limit: Int): Int {
        if (kotlin.math.abs(a.length - b.length) > limit) return limit + 1
        val d = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 0..a.length) d[i][0] = i
        for (j in 0..b.length) d[0][j] = j
        for (i in 1..a.length) {
            var rowMin = Int.MAX_VALUE
            for (j in 1..b.length) {
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                var v = minOf(d[i - 1][j] + 1, d[i][j - 1] + 1, d[i - 1][j - 1] + cost)
                if (i > 1 && j > 1 && a[i - 1] == b[j - 2] && a[i - 2] == b[j - 1]) {
                    v = minOf(v, d[i - 2][j - 2] + 1)
                }
                d[i][j] = v
                if (v < rowMin) rowMin = v
            }
            if (rowMin > limit) return limit + 1
        }
        return d[a.length][b.length]
    }

    /** Returns the leading bucket character ('#' for digits/symbols, or 'A'..'Z'). */
    fun indexBucketFor(label: String): Char {
        val first = label.trim().firstOrNull()?.uppercaseChar() ?: return '#'
        return if (first in 'A'..'Z') first else '#'
    }

    /**
     * Maps each character in [ALPHABET] to the nearest item index in [sortedApps]
     * so dragging along the A-Z rail always lands cleanly even on sparse letters.
     */
    fun buildSectionIndices(sortedApps: List<AppEntry>): Map<Char, Int> {
        if (sortedApps.isEmpty()) return emptyMap()

        val exact = HashMap<Char, Int>()
        sortedApps.forEachIndexed { idx, app ->
            val bucket = indexBucketFor(app.displayLabel)
            exact.putIfAbsent(bucket, idx)
        }

        val resolved = LinkedHashMap<Char, Int>(ALPHABET.size)
        var lastKnown = 0
        for (letter in ALPHABET) {
            val found = exact[letter]
            if (found != null) {
                lastKnown = found
            }
            resolved[letter] = lastKnown
        }
        return resolved
    }
}
