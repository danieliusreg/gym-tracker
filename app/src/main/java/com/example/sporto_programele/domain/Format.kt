package com.example.sporto_programele.domain

import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToLong

object Format {

    /** 80 → "80", 22.5 → "22,5" (lt) / "22.5" (en). No grouping, so it can go back into a field. */
    fun weight(kg: Double, locale: Locale = Locale.getDefault()): String {
        val f = NumberFormat.getNumberInstance(locale)
        f.isGroupingUsed = false
        f.minimumFractionDigits = 0
        f.maximumFractionDigits = 2
        return f.format(kg)
    }

    /** Volume rounded to whole kilograms with grouping: 12450 → "12 450" / "12,450". */
    fun volume(kg: Double, locale: Locale = Locale.getDefault()): String {
        val f = NumberFormat.getIntegerInstance(locale)
        f.isGroupingUsed = true
        return f.format(kg.roundToLong())
    }

    /** Compact volume for charts: 950 → "950", 12450 → "12.5k". */
    fun volumeShort(kg: Double, locale: Locale = Locale.getDefault()): String =
        if (kg < 1000) volume(kg, locale)
        else {
            val f = NumberFormat.getNumberInstance(locale)
            f.maximumFractionDigits = 1
            f.format(kg / 1000.0) + "k"
        }

    /** 3725000 ms → "1:02:05", 125000 → "2:05". */
    fun duration(millis: Long): String {
        val total = millis / 1000
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return if (h > 0) "%d:%02d:%02d".format(Locale.ROOT, h, m, s) else "%d:%02d".format(Locale.ROOT, m, s)
    }

    /** Whole minutes, at least 1, for summaries. */
    fun minutes(millis: Long): Int = (millis / 60000).toInt().coerceAtLeast(1)
}
