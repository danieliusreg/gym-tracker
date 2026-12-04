package com.example.sporto_programele.ui.components

import android.text.format.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Localised date formats built from skeletons, so LT and EN each get their natural order. */
object Dates {
    private fun format(skeleton: String, time: Long, locale: Locale): String =
        SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(Date(time))

    /** "penktadienis, gruodžio 4 d." / "Friday, December 4" */
    fun fullDay(time: Long, locale: Locale) = format("EEEEMMMMd", time, locale)

    /** "Pn, gruodžio 4 d." / "Fri, Dec 4" */
    fun shortDay(time: Long, locale: Locale) = format("EEEMMMMd", time, locale)

    /** "14:05" / "2:05 PM" */
    fun time(time: Long, locale: Locale, is24h: Boolean) = format(if (is24h) "Hm" else "hm", time, locale)

    /** "2026 m. gruodis" / "December 2026" */
    fun month(time: Long, locale: Locale) = format("LLLLyyyy", time, locale)

    /**
     * Short day and month for chart labels: "30.11" in Lithuanian, "11/30" in US English,
     * "30/11" in UK English. Lithuanian is fixed because the CLDR pattern ("11-30") is
     * not how dates are usually written in everyday Lithuanian.
     */
    fun dayMonth(time: Long, locale: Locale): String =
        if (locale.language == "lt") SimpleDateFormat("dd.MM", locale).format(Date(time))
        else format("Md", time, locale)
}
