package com.example.sporto_programele.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sporto_programele.AppContainer
import com.example.sporto_programele.R
import com.example.sporto_programele.ui.components.LocalSnackbarHost
import com.example.sporto_programele.ui.components.appViewModel
import com.example.sporto_programele.ui.home.HomeRoute
import com.example.sporto_programele.ui.profile.AboutScreen
import com.example.sporto_programele.ui.profile.BusinessCardScreen
import com.example.sporto_programele.ui.profile.ContactsScreen
import com.example.sporto_programele.ui.profile.PortfolioScreen
import com.example.sporto_programele.ui.profile.ProfileRoute
import com.example.sporto_programele.ui.progress.ProgressRoute
import com.example.sporto_programele.ui.progress.WorkoutDetailRoute
import com.example.sporto_programele.ui.workout.WorkoutRoute
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

object Routes {
    const val HOME = "home"
    const val WORKOUT = "workout"
    const val PROGRESS = "progress"
    const val PROFILE = "profile"
    const val WORKOUT_DETAIL = "history/{id}"
    const val BUSINESS_CARD = "business_card"
    const val CONTACTS = "contacts"
    const val PORTFOLIO = "portfolio"
    const val ABOUT = "about"

    fun workoutDetail(id: Long) = "history/$id"
}

enum class TopLevel(
    val route: String,
    @param:StringRes val label: Int,
    @param:DrawableRes val icon: Int,
    @param:DrawableRes val selectedIcon: Int
) {
    Home(Routes.HOME, R.string.nav_home, R.drawable.ic_home, R.drawable.ic_home_filled),
    Workout(Routes.WORKOUT, R.string.nav_workout, R.drawable.ic_fitness, R.drawable.ic_fitness),
    Progress(Routes.PROGRESS, R.string.nav_progress, R.drawable.ic_bar_chart, R.drawable.ic_bar_chart),
    Profile(Routes.PROFILE, R.string.nav_profile, R.drawable.ic_person, R.drawable.ic_person_filled)
}

/** Only used for the "workout in progress" badge on the Workout tab. */
class RootViewModel(container: AppContainer) : ViewModel() {
    val hasActiveWorkout = container.workouts.activeWorkout
        .map { it != null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)
}

private fun NavHostController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun GymTrackerRoot() {
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val backStack by nav.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route
    val currentTopLevel = TopLevel.entries.firstOrNull { it.route == currentRoute }
    val rootVm = appViewModel { RootViewModel(it) }
    val hasActiveWorkout by rootVm.hasActiveWorkout.collectAsStateWithLifecycle()

    val savedMessage = stringResource(R.string.workout_saved)
    val deletedMessage = stringResource(R.string.workout_deleted)

    CompositionLocalProvider(LocalSnackbarHost provides snackbar) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // Landscape phones and tablets get a side rail, so the content keeps its height.
            val useRail = maxWidth >= 600.dp || (maxWidth > maxHeight && maxWidth >= 480.dp)
            val showNavigation = currentTopLevel != null

            Scaffold(
                snackbarHost = { SnackbarHost(snackbar) },
                contentWindowInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout),
                containerColor = MaterialTheme.colorScheme.background,
                bottomBar = {
                    if (showNavigation && !useRail) {
                        BottomBar(currentTopLevel, hasActiveWorkout) { nav.navigateTopLevel(it.route) }
                    }
                }
            ) { padding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .consumeWindowInsets(padding)
                ) {
                    if (showNavigation && useRail) {
                        SideRail(currentTopLevel, hasActiveWorkout) { nav.navigateTopLevel(it.route) }
                    }
                    NavHost(
                        navController = nav,
                        startDestination = Routes.HOME,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        enterTransition = { fadeIn(tween(220)) },
                        exitTransition = { fadeOut(tween(180)) },
                        popEnterTransition = { fadeIn(tween(220)) },
                        popExitTransition = { fadeOut(tween(180)) }
                    ) {
                        composable(Routes.HOME) {
                            HomeRoute(
                                onOpenWorkoutTab = { nav.navigateTopLevel(Routes.WORKOUT) },
                                onOpenWorkout = { nav.navigate(Routes.workoutDetail(it)) },
                                onOpenProgress = { nav.navigateTopLevel(Routes.PROGRESS) }
                            )
                        }
                        composable(Routes.WORKOUT) {
                            WorkoutRoute(
                                onFinished = {
                                    nav.navigateTopLevel(Routes.HOME)
                                    scope.launch { snackbar.showSnackbar(savedMessage) }
                                }
                            )
                        }
                        composable(Routes.PROGRESS) {
                            ProgressRoute(onOpenWorkout = { nav.navigate(Routes.workoutDetail(it)) })
                        }
                        composable(Routes.PROFILE) {
                            ProfileRoute(
                                onOpenBusinessCard = { nav.navigate(Routes.BUSINESS_CARD) },
                                onOpenPortfolio = { nav.navigate(Routes.PORTFOLIO) },
                                onOpenContacts = { nav.navigate(Routes.CONTACTS) },
                                onOpenAbout = { nav.navigate(Routes.ABOUT) }
                            )
                        }
                        composable(
                            Routes.WORKOUT_DETAIL,
                            arguments = listOf(navArgument("id") { type = NavType.LongType })
                        ) { entry ->
                            val id = entry.arguments?.getLong("id") ?: 0L
                            WorkoutDetailRoute(
                                workoutId = id,
                                onBack = { nav.popBackStack() },
                                onDeleted = {
                                    nav.popBackStack()
                                    scope.launch { snackbar.showSnackbar(deletedMessage) }
                                }
                            )
                        }
                        composable(Routes.BUSINESS_CARD) {
                            BusinessCardScreen(
                                onBack = { nav.popBackStack() },
                                onOpenContacts = { nav.navigate(Routes.CONTACTS) }
                            )
                        }
                        composable(Routes.CONTACTS) { ContactsScreen(onBack = { nav.popBackStack() }) }
                        composable(Routes.PORTFOLIO) { PortfolioScreen(onBack = { nav.popBackStack() }) }
                        composable(Routes.ABOUT) { AboutScreen(onBack = { nav.popBackStack() }) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabIcon(item: TopLevel, selected: Boolean, badge: Boolean) {
    BadgedBox(badge = { if (badge) Badge(containerColor = MaterialTheme.colorScheme.primary) }) {
        Icon(painterResource(if (selected) item.selectedIcon else item.icon), contentDescription = null)
    }
}

@Composable
private fun BottomBar(current: TopLevel?, hasActiveWorkout: Boolean, onSelect: (TopLevel) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 0.dp) {
        TopLevel.entries.forEach { item ->
            val selected = item == current
            NavigationBarItem(
                selected = selected,
                onClick = { if (!selected) onSelect(item) },
                icon = { TabIcon(item, selected, item == TopLevel.Workout && hasActiveWorkout) },
                label = { Text(stringResource(item.label), maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}

@Composable
private fun SideRail(current: TopLevel?, hasActiveWorkout: Boolean, onSelect: (TopLevel) -> Unit) {
    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Spacer(Modifier.height(8.dp))
        TopLevel.entries.forEach { item ->
            val selected = item == current
            NavigationRailItem(
                selected = selected,
                onClick = { if (!selected) onSelect(item) },
                icon = { TabIcon(item, selected, item == TopLevel.Workout && hasActiveWorkout) },
                label = { Text(stringResource(item.label), maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        }
    }
}
