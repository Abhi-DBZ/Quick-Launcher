package com.quicklauncher.app

import com.quicklauncher.app.core.AppUpdater
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdaterTest {
    @Test
    fun comparesSemanticVersionsCorrectly() {
        assertTrue(AppUpdater.isNewer("0.6.0", "0.5.0"))
        assertTrue(AppUpdater.isNewer("1.0.0", "0.9.9"))
        assertTrue(AppUpdater.isNewer("0.10.0", "0.9.1"))
        assertFalse(AppUpdater.isNewer("0.6.0", "0.6.0"))
        assertFalse(AppUpdater.isNewer("0.5.0", "0.6.0"))
    }
}
