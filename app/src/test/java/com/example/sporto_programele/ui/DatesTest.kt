package com.example.sporto_programele.ui

import com.example.sporto_programele.ui.components.Dates
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class DatesTest {

    @Test
    fun lithuanianChartLabelsUseDayDotMonth() {
        val previous = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Vilnius"))
        try {
            val time = Calendar.getInstance().apply { clear(); set(2026, Calendar.NOVEMBER, 30, 12, 0) }.timeInMillis
            assertEquals("30.11", Dates.dayMonth(time, Locale.forLanguageTag("lt")))
            val early = Calendar.getInstance().apply { clear(); set(2026, Calendar.MARCH, 2, 12, 0) }.timeInMillis
            assertEquals("02.03", Dates.dayMonth(early, Locale.forLanguageTag("lt-LT")))
        } finally {
            TimeZone.setDefault(previous)
        }
    }
}
