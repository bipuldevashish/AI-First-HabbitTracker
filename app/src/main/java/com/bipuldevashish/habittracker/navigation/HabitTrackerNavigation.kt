package com.bipuldevashish.habittracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.bipuldevashish.habittracker.feature.habiteditor.presentation.HabitEditorRoot
import com.bipuldevashish.habittracker.feature.habiteditor.presentation.HabitEditorRoute
import com.bipuldevashish.habittracker.feature.stats.presentation.StatsRoute
import com.bipuldevashish.habittracker.feature.stats.presentation.StatsScreen
import com.bipuldevashish.habittracker.feature.today.presentation.TodayRoot
import com.bipuldevashish.habittracker.feature.today.presentation.TodayRoute

/** Connects the features. Every step checks where the user is first, so a double tap cannot navigate twice. */
@Composable
fun HabitTrackerNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(TodayRoute)

    fun openFromToday(route: NavKey) {
        if (backStack.lastOrNull() == TodayRoute) backStack.add(route)
    }
    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            // Gives every screen its own ViewModels.
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<TodayRoute> {
                TodayRoot(
                    onNavigateToStats = { openFromToday(StatsRoute) },
                    onNavigateToEditor = { habitId -> openFromToday(HabitEditorRoute(habitId)) }
                )
            }
            entry<StatsRoute> {
                StatsScreen(onBackClick = dropUnlessResumed { backStack.removeLastOrNull() })
            }
            entry<HabitEditorRoute> { route ->
                HabitEditorRoot(
                    route = route,
                    // Saving can finish while the app is in the background, so this must not need a resumed screen.
                    onClose = { if (backStack.lastOrNull() == route) backStack.removeLastOrNull() }
                )
            }
        }
    )
}
