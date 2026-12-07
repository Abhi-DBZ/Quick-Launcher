package com.quicklauncher.app

import com.quicklauncher.app.core.AppFilter
import com.quicklauncher.app.data.AppEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppFilterTest {
    private fun app(label: String, pkg: String = "com.example.${label.lowercase()}") = AppEntry(
        componentKey = "$pkg/MainActivity",
        packageName = pkg,
        activityName = "MainActivity",
        originalLabel = label,
        displayLabel = label
    )

    @Test
    fun filterRanksPrefixBeforeSubstring() {
        val apps = listOf(
            app("My Camera"),
            app("Camera"),
            app("Open Camera")
        )
        val result = AppFilter.filterApps(apps, "cam")
        assertEquals(listOf("Camera", "My Camera", "Open Camera"), result.map { it.displayLabel })
    }

    @Test
    fun filterMatchesOriginalAndRenamedLabels() {
        val renamed = AppEntry(
            componentKey = "com.whatsapp/Main",
            packageName = "com.whatsapp",
            activityName = "Main",
            originalLabel = "WhatsApp",
            displayLabel = "Chat"
        )
        assertEquals(1, AppFilter.filterApps(listOf(renamed), "chat").size)
        assertEquals(1, AppFilter.filterApps(listOf(renamed), "whats").size)
    }

    @Test
    fun filterReturnsEmptyWhenNoMatch() {
        val apps = listOf(app("Phone"), app("Messages"))
        assertTrue(AppFilter.filterApps(apps, "zzzz").isEmpty())
    }

    @Test
    fun filterToleratesTypos() {
        val apps = listOf(app("WhatsApp"), app("Spotify"), app("Camera"), app("Google Maps"), app("Phone"))
        assertEquals(listOf("WhatsApp"), AppFilter.filterApps(apps, "whtsap").map { it.displayLabel })
        assertEquals(listOf("WhatsApp"), AppFilter.filterApps(apps, "watsapp").map { it.displayLabel })
        assertEquals(listOf("Spotify"), AppFilter.filterApps(apps, "spotfy").map { it.displayLabel })
        assertEquals(listOf("Camera"), AppFilter.filterApps(apps, "camrea").map { it.displayLabel })
        assertEquals(listOf("Google Maps"), AppFilter.filterApps(apps, "gmaps").map { it.displayLabel })
    }

    @Test
    fun exactMatchesRankBeforeTypoMatches() {
        val apps = listOf(app("Camera"), app("Calendar"))
        // "cale" is a prefix of Calendar; Camera only comes in as a typo match, so it ranks after
        val result = AppFilter.filterApps(apps, "cale")
        assertEquals("Calendar", result.first().displayLabel)
    }

    @Test
    fun buildSectionIndicesMapsSymbolsAndLetters() {
        val apps = listOf(
            app("1Password"),
            app("Browser"),
            app("Camera"),
            app("Maps")
        )
        val indices = AppFilter.buildSectionIndices(apps)
        assertEquals(0, indices['#'])
        assertEquals(0, indices['A']) // falls forward/last known from '#'
        assertEquals(1, indices['B'])
        assertEquals(2, indices['C'])
        assertEquals(3, indices['M'])
        assertEquals(3, indices['Z'])
    }
}
