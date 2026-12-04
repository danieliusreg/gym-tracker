package com.example.sporto_programele.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import android.widget.Toast
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.sporto_programele.AppContainer
import com.example.sporto_programele.GymTrackerApp
import com.example.sporto_programele.R
import java.util.Locale

/** Snackbar host shared by all screens. */
val LocalSnackbarHost = staticCompositionLocalOf { SnackbarHostState() }

/** Locale of the current app language (follows the in-app LT/EN choice). */
@Composable
@ReadOnlyComposable
fun currentLocale(): Locale = LocalConfiguration.current.locales.get(0)

/** Creates a ViewModel that gets its dependencies from the app container. */
@Composable
inline fun <reified VM : ViewModel> appViewModel(
    key: String? = null,
    crossinline create: (AppContainer) -> VM
): VM {
    val app = LocalContext.current.applicationContext as GymTrackerApp
    return viewModel(
        key = key,
        factory = viewModelFactory { initializer { create(app.container) } }
    )
}

/** Opens a web link without crashing when no browser is installed. */
fun Context.openUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, url.toUri()))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(this, getString(R.string.link_open_error), Toast.LENGTH_LONG).show()
    }
}

@Composable
fun workoutsText(count: Int) = pluralStringResource(R.plurals.workouts_count, count, count)

@Composable
fun exercisesText(count: Int) = pluralStringResource(R.plurals.exercises_count, count, count)

@Composable
fun setsText(count: Int) = pluralStringResource(R.plurals.sets_count, count, count)

object Links {
    const val PRIVACY_POLICY = "https://danieliusreg.github.io/gymtracker-privacy/"
    const val PORTFOLIO = "https://danieliusregesas.vercel.app"
    const val CV = "https://danieliusregesas.vercel.app/pdf/CV_Danielius_Regesas.pdf"
    const val EMAIL = "danieliusreg@gmail.com"
    const val AUTHOR_NAME = "Danielius Regesas"
}

/** Current time that updates every [intervalMillis]; used for live workout timers. */
@Composable
fun rememberNow(intervalMillis: Long = 1_000L): Long {
    val state = androidx.compose.runtime.produceState(System.currentTimeMillis()) {
        while (true) {
            kotlinx.coroutines.delay(intervalMillis)
            value = System.currentTimeMillis()
        }
    }
    return state.value
}
