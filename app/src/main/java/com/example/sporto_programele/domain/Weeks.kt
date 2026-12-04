package com.example.sporto_programele.domain

import java.util.Calendar
import java.util.TimeZone

/** Weekly figures for one Monday–Sunday week. */
data class WeekStats(
    val weekStart: Long,
    val workouts: Int,
    val volume: Double,
    /** Days with at least one workout, 0 = Monday … 6 = Sunday. */
    val activeDays: Set<Int>
)

/**
 * Week calculations. Weeks start on Monday 00:00 in the given time zone.
 * java.util.Calendar is used because java.time needs desugaring on minSdk 24.
 */
object Weeks {

    fun startOfWeek(time: Long, zone: TimeZone = TimeZone.getDefault()): Long {
        val c = Calendar.getInstance(zone)
        c.timeInMillis = time
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        c.add(Calendar.DAY_OF_MONTH, -dayOfWeekIndex(time, zone))
        return c.timeInMillis
    }

    fun startOfDay(time: Long, zone: TimeZone = TimeZone.getDefault()): Long {
        val c = Calendar.getInstance(zone)
        c.timeInMillis = time
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    /** 0 = Monday … 6 = Sunday. */
    fun dayOfWeekIndex(time: Long, zone: TimeZone = TimeZone.getDefault()): Int {
        val c = Calendar.getInstance(zone)
        c.timeInMillis = time
        return (c.get(Calendar.DAY_OF_WEEK) + 5) % 7
    }

    /** Start of the week [weeks] weeks after [weekStart] (negative = earlier). DST safe. */
    fun shiftWeeks(weekStart: Long, weeks: Int, zone: TimeZone = TimeZone.getDefault()): Long {
        val c = Calendar.getInstance(zone)
        c.timeInMillis = weekStart
        c.add(Calendar.DAY_OF_MONTH, weeks * 7)
        return c.timeInMillis
    }

    /** A workout belongs to the week in which it was started. */
    fun statsForWeek(
        workouts: List<Workout>,
        weekStart: Long,
        zone: TimeZone = TimeZone.getDefault()
    ): WeekStats {
        val weekEnd = shiftWeeks(weekStart, 1, zone)
        val inWeek = workouts.filter { it.isFinished && it.startedAt >= weekStart && it.startedAt < weekEnd }
        return WeekStats(
            weekStart = weekStart,
            workouts = inWeek.size,
            volume = inWeek.sumOf { it.volume },
            activeDays = inWeek.map { dayOfWeekIndex(it.startedAt, zone) }.toSet()
        )
    }

    fun currentWeek(
        workouts: List<Workout>,
        now: Long = System.currentTimeMillis(),
        zone: TimeZone = TimeZone.getDefault()
    ): WeekStats = statsForWeek(workouts, startOfWeek(now, zone), zone)

    /** The last [count] weeks, oldest first, ending with the current week. */
    fun lastWeeks(
        workouts: List<Workout>,
        count: Int,
        now: Long = System.currentTimeMillis(),
        zone: TimeZone = TimeZone.getDefault()
    ): List<WeekStats> {
        val current = startOfWeek(now, zone)
        return (count - 1 downTo 0).map { back ->
            statsForWeek(workouts, shiftWeeks(current, -back, zone), zone)
        }
    }

    /**
     * Consecutive weeks with at least one workout. The current week counts if it already
     * has a workout; otherwise counting starts from last week, so the streak is not lost on Monday.
     */
    fun streak(
        workouts: List<Workout>,
        now: Long = System.currentTimeMillis(),
        zone: TimeZone = TimeZone.getDefault()
    ): Int {
        val finished = workouts.filter { it.isFinished }
        if (finished.isEmpty()) return 0
        val activeWeeks = finished.map { startOfWeek(it.startedAt, zone) }.toSet()
        var week = startOfWeek(now, zone)
        if (week !in activeWeeks) week = shiftWeeks(week, -1, zone)
        var count = 0
        while (week in activeWeeks) {
            count++
            week = shiftWeeks(week, -1, zone)
        }
        return count
    }
}
