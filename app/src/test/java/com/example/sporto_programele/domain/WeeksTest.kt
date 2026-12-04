package com.example.sporto_programele.domain

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class WeeksTest {

    private val zone = TimeZone.getTimeZone("Europe/Vilnius")

    private fun at(year: Int, month: Int, day: Int, hour: Int = 12, minute: Int = 0): Long =
        Calendar.getInstance(zone).apply {
            clear()
            set(year, month - 1, day, hour, minute)
        }.timeInMillis

    private fun finished(start: Long, volume: Double = 100.0) = Workout(
        id = start,
        startedAt = start,
        finishedAt = start + 3_600_000,
        exercises = listOf(
            WorkoutExercise(1, "Squat", 0, listOf(WorkoutSet(1, 0, volume, 1, true)))
        )
    )

    @Test
    fun weekStartsOnMondayAtMidnight() {
        // 2026-12-04 is a Friday.
        assertEquals(at(2026, 11, 30, 0), Weeks.startOfWeek(at(2026, 12, 4, 18), zone))
        // Monday itself.
        assertEquals(at(2026, 11, 30, 0), Weeks.startOfWeek(at(2026, 11, 30, 0, 0), zone))
    }

    @Test
    fun startOfDayIsLocalMidnight() {
        assertEquals(at(2026, 12, 4, 0), Weeks.startOfDay(at(2026, 12, 4, 23, 59), zone))
    }

    @Test
    fun sundayBelongsToThePreviousMondaysWeek() {
        // Sunday 2026-12-06 23:59 is still the week that started on Monday 2026-11-30.
        assertEquals(at(2026, 11, 30, 0), Weeks.startOfWeek(at(2026, 12, 6, 23, 59), zone))
        assertEquals(6, Weeks.dayOfWeekIndex(at(2026, 12, 6), zone))
        assertEquals(0, Weeks.dayOfWeekIndex(at(2026, 12, 7), zone))
    }

    @Test
    fun weekBoundaryAcrossDaylightSavingChange() {
        // Clocks go forward on 2026-03-29 in Lithuania; the next week must still start at 00:00.
        val week = Weeks.startOfWeek(at(2026, 3, 25), zone)
        assertEquals(at(2026, 3, 23, 0), week)
        assertEquals(at(2026, 3, 30, 0), Weeks.shiftWeeks(week, 1, zone))
    }

    @Test
    fun currentWeekCountsOnlyWorkoutsFromThisWeek() {
        val now = at(2026, 12, 4)
        val workouts = listOf(
            finished(at(2026, 11, 29, 20)), // Sunday, previous week
            finished(at(2026, 11, 30, 7)),  // Monday
            finished(at(2026, 12, 2, 18)),  // Wednesday
            finished(at(2026, 12, 2, 19))   // Wednesday again
        )
        val stats = Weeks.currentWeek(workouts, now, zone)
        assertEquals(3, stats.workouts)
        assertEquals(300.0, stats.volume, 0.0)
        assertEquals(setOf(0, 2), stats.activeDays)
    }

    @Test
    fun unfinishedWorkoutsAreIgnored() {
        val now = at(2026, 12, 4)
        val active = finished(at(2026, 12, 3)).copy(finishedAt = null)
        assertEquals(0, Weeks.currentWeek(listOf(active), now, zone).workouts)
    }

    @Test
    fun lastWeeksIsOldestFirstAndEndsWithCurrentWeek() {
        val now = at(2026, 12, 4)
        val weeks = Weeks.lastWeeks(listOf(finished(at(2026, 11, 25))), 8, now, zone)
        assertEquals(8, weeks.size)
        assertEquals(at(2026, 11, 30, 0), weeks.last().weekStart)
        assertEquals(1, weeks[6].workouts)
        assertEquals(0, weeks.last().workouts)
    }

    @Test
    fun streakCountsConsecutiveWeeksAndSurvivesAnEmptyCurrentWeek() {
        val now = at(2026, 12, 4)
        val workouts = listOf(
            finished(at(2026, 11, 26)),
            finished(at(2026, 11, 18)),
            finished(at(2026, 11, 10)),
            finished(at(2026, 10, 20)) // gap before this one
        )
        assertEquals(3, Weeks.streak(workouts, now, zone))
        assertEquals(4, Weeks.streak(workouts + finished(at(2026, 12, 1)), now, zone))
        assertEquals(0, Weeks.streak(emptyList(), now, zone))
    }
}
