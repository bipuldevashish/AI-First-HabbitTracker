package com.bipuldevashish.habittracker.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.bipuldevashish.habittracker.feature.habiteditor.presentation.HabitEditorRoot
import com.bipuldevashish.habittracker.feature.habiteditor.presentation.HabitEditorRoute
import com.bipuldevashish.habittracker.feature.stats.presentation.StatsRoot
import com.bipuldevashish.habittracker.feature.stats.presentation.StatsRoute
import com.bipuldevashish.habittracker.feature.today.presentation.TodayRoot
import com.bipuldevashish.habittracker.feature.today.presentation.TodayRoute

/** Connects the features. Every step checks where the user is first, so a double tap cannot navigate twice. */
@Composable
fun HabitTrackerNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(TodayRoute)

    fun open(route: NavKey, from: NavKey) {
        if (backStack.lastOrNull() == from) backStack.add(route)
    }

    // Saving can finish while the app is in the background, so this must not need a resumed screen.
    fun close(route: NavKey) {
        if (backStack.lastOrNull() == route) backStack.removeLastOrNull()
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
                    onNavigateToStats = { open(StatsRoute, from = TodayRoute) },
                    onNavigateToEditor = { habitId -> open(HabitEditorRoute(habitId), from = TodayRoute) }
                )
            }
            entry<StatsRoute> {
                StatsRoot(
                    onNavigateBack = { close(StatsRoute) },
                    onNavigateToEditor = { habitId -> open(HabitEditorRoute(habitId), from = StatsRoute) }
                )
            }
            entry<HabitEditorRoute> { route ->
                HabitEditorRoot(route = route, onClose = { close(route) })
            }
        }
    )
}
