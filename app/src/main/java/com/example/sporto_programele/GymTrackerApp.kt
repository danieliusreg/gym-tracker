package com.example.sporto_programele

import android.app.Application
import android.content.Context
import com.example.sporto_programele.data.PortfolioRepository
import com.example.sporto_programele.data.SettingsRepository
import com.example.sporto_programele.data.WorkoutRepository
import com.example.sporto_programele.data.db.GymDatabase

/** Creates the app's single instances. Kept deliberately small instead of a DI library. */
class AppContainer(context: Context) {
    private val prefs = context.getSharedPreferences(SettingsRepository.PREFS_NAME, Context.MODE_PRIVATE)
    private val database by lazy { GymDatabase.create(context) }

    val settings = SettingsRepository(prefs)
    val portfolio by lazy { PortfolioRepository(prefs) }
    val workouts by lazy { WorkoutRepository(database) }
}

class GymTrackerApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.settings.applySavedThemeMode()
    }
}
