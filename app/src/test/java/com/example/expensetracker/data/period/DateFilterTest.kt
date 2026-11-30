package com.example.expensetracker.data.period

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

class DateFilterTest {
    private fun at(y: Int, m: Int, d: Int, h: Int = 12) = Calendar.getInstance().apply { clear(); set(y, m - 1, d, h, 0) }.timeInMillis
    private fun start(y: Int, m: Int, d: Int) = Calendar.getInstance().apply { clear(); set(y, m - 1, d, 0, 0, 0) }.timeInMillis
    private fun end(y: Int, m: Int, d: Int) = Calendar.getInstance().apply { clear(); set(y, m - 1, d, 23, 59, 59); set(Calendar.MILLISECOND, 999) }.timeInMillis

    @Test fun `this month runs from the 1st to the last day`() =
        assertEquals(start(2026, 10, 1) to end(2026, 10, 31), DatePreset.THIS_MONTH.range(at(2026, 10, 16)))

    @Test fun `last month in January is December of the previous year`() =
        assertEquals(start(2025, 12, 1) to end(2025, 12, 31), DatePreset.LAST_MONTH.range(at(2026, 1, 10)))

    @Test fun `this year is the calendar year`() =
        assertEquals(start(2026, 1, 1) to end(2026, 12, 31), DatePreset.THIS_YEAR.range(at(2026, 10, 16)))

    @Test fun `all time has no range`() = assertNull(DatePreset.ALL.range(at(2026, 10, 16)))

    @Test fun `custom returns the chosen range`() =
        assertEquals(start(2026, 10, 1) to end(2026, 10, 13),
            DatePreset.CUSTOM.range(at(2026, 10, 16), custom = start(2026, 10, 1) to end(2026, 10, 13)))

    @Test fun `with a salary cycle, this and last month follow it`() {
        assertEquals(start(2026, 9, 25) to end(2026, 10, 24), DatePreset.THIS_MONTH.range(at(2026, 10, 16), monthStartDay = 25))
        assertEquals(start(2026, 8, 25) to end(2026, 9, 24), DatePreset.LAST_MONTH.range(at(2026, 10, 16), monthStartDay = 25))
    }

    @Test fun `a "this month" filter moves on with the month`() {
        val filter = DateFilter(DatePreset.THIS_MONTH)
        assertEquals(start(2026, 10, 10) to end(2026, 11, 9), filter.range(at(2026, 10, 16), 10))
        assertEquals(start(2026, 11, 10) to end(2026, 12, 9), filter.range(at(2026, 11, 12), 10))
    }
}
