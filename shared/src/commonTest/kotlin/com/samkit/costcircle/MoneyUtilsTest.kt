package com.samkit.costcircle

import com.samkit.costcircle.core.utils.parseDateString
import com.samkit.costcircle.core.utils.toFixed
import kotlin.test.Test
import kotlin.test.assertEquals

class MoneyUtilsTest {
    @Test
    fun toFixedMatchesStringFormat() {
        assertEquals("0.00", 0.0.toFixed(2))
        assertEquals("12.50", 12.5.toFixed(2))
        assertEquals("0.13", 0.125.toFixed(2))
        assertEquals("-0.13", (-0.125).toFixed(2))
        assertEquals("1234.57", 1234.5678.toFixed(2))
        assertEquals("0.00", (-0.001).toFixed(2))
        assertEquals("7.0", 7.0.toFixed(1))
        assertEquals("99.9", 99.94.toFixed(1))
    }

    @Test
    fun parseDate() {
        assertEquals("24" to "DEC", parseDateString("2025-12-24T15:30:00Z"))
        assertEquals("--" to "---", parseDateString(null))
        assertEquals("??" to "???", parseDateString("garbage"))
    }
}
