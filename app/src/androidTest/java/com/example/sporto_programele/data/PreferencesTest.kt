package com.example.sporto_programele.data

import android.content.Context
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class PreferencesTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext
    // A separate file, so running the tests on a phone never touches the real app settings.
    private val prefs get() = context.getSharedPreferences("gym_tracker_prefs_test", Context.MODE_PRIVATE)

    @Before
    fun clear() = prefs.edit().clear().commit().let { }

    @Test
    fun settingsArePersisted() {
        SettingsRepository(prefs).apply {
            setWeeklyGoal(5)
            setUserName("  Danielius ")
        }
        val reloaded = SettingsRepository(prefs)
        assertEquals(5, reloaded.weeklyGoal.value)
        assertEquals("Danielius", reloaded.userName.value)
    }

    @Test
    fun weeklyGoalIsClamped() {
        val settings = SettingsRepository(prefs)
        settings.setWeeklyGoal(12)
        assertEquals(7, settings.weeklyGoal.value)
        settings.setWeeklyGoal(0)
        assertEquals(1, settings.weeklyGoal.value)
    }

    @Test
    fun portfolioSavedByTheOriginalVersionIsStillRead() {
        // Exact format written by version 1.1 of the app.
        prefs.edit().putString(
            "portfolio_json",
            """[{"pavadinimas":"NexMatch","aprasymas":"Esports tournaments","nuoroda":"https://example.com","paveikslelioNuoroda":""}]"""
        ).commit()

        val repo = PortfolioRepository(prefs)
        assertEquals(1, repo.projects.value.size)
        assertEquals("NexMatch", repo.projects.value.single().title)

        repo.add(PortfolioProject("Gym Tracker", "Android app", ""))
        val reloaded = PortfolioRepository(prefs)
        assertEquals(listOf("NexMatch", "Gym Tracker"), reloaded.projects.value.map { it.title })
    }
}
