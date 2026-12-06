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
