package com.quicklauncher.app

import com.quicklauncher.app.core.QuickCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuickCalculatorTest {
    @Test
    fun evaluatesArithmeticWithPrecedence() {
        assertEquals("26", QuickCalculator.evaluate("2 + 4 * 6"))
        assertEquals("36", QuickCalculator.evaluate("(2 + 4) * 6"))
        assertEquals("36", QuickCalculator.evaluate("15% of 240"))
    }

    @Test
    fun evaluatesUnitConversions() {
        assertEquals("6.2137 mi", QuickCalculator.evaluate("10 km to mi"))
        assertEquals("86 F", QuickCalculator.evaluate("30 c to f"))
        assertEquals("2.2046 lb", QuickCalculator.evaluate("1 kg in lb"))
    }

    @Test
    fun ignoresPlainAppQueries() {
        assertNull(QuickCalculator.evaluate("2026"))
        assertNull(QuickCalculator.evaluate("camera"))
    }
}
