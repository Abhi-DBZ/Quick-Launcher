package com.quicklauncher.app.core

import com.quicklauncher.app.data.AppEntry
import java.util.Locale

object AppFilter {
    val ALPHABET: List<Char> = listOf('#') + ('A'..'Z').toList()

    /**
     * Filters and ranks apps matching [query].
     * Prefix matches rank first, then word-boundary matches, then substring matches.
     */
    fun filterApps(apps: List<AppEntry>, query: String): List<AppEntry> {
        val q = query.trim().lowercase(Locale.getDefault())
        if (q.isEmpty()) return apps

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
                else -> -1
            }
            if (score >= 0) score to app else null
        }
            .sortedWith(compareBy<Pair<Int, AppEntry>> { it.first }.thenBy { it.second.displayLabel.lowercase(Locale.getDefault()) })
            .map { it.second }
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
