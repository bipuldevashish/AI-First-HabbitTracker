package com.bipuldevashish.habittracker.feature.stats.presentation

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.bipuldevashish.habittracker.core.domain.habit.FakeHabitDataSource
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModelTest {
    private val monday = LocalDate.of(2026, 4, 6)
    private val wednesday = monday.plusDays(2)
    private val today = MutableStateFlow(wednesday)

    @BeforeEach
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `without habits everything is zero and the heatmap is empty`() = runTest {
        val state = viewModel(FakeHabitDataSource()).state.value
        assertThat(state.isLoaded).isTrue()
        assertThat(state.weekPercent).isEqualTo(0)
        assertThat(state.bestStreak).isEqualTo(0)
        assertThat(state.habits).isEmpty()
        assertThat(state.weeks.flatten().map { it.level }.toSet()).isEqualTo(setOf(CompletionLevel.NONE))
    }

    @Test
    fun `summary and streaks come from all habits`() = runTest {
        val source = FakeHabitDataSource(habit(1), habit(2))
        // Four days in a row long ago, then Monday and Tuesday of this week.
        (10L..13L).forEach { source.setCompleted(1, wednesday.minusDays(it), completed = true) }
        (1L..2L).forEach { source.setCompleted(1, wednesday.minusDays(it), completed = true) }
        source.setCompleted(2, wednesday, completed = true)

        val state = viewModel(source).state.value
        // 3 of the 6 scheduled so far this week.
        assertThat(state.weekPercent).isEqualTo(50)
        assertThat(state.bestStreak).isEqualTo(4)
        assertThat(state.habits).containsExactly(
            HabitStreakUi(1, "Habit 1", HabitIcon.READ, currentStreak = 2, bestStreak = 4),
            HabitStreakUi(2, "Habit 2", HabitIcon.READ, currentStreak = 1, bestStreak = 1)
        )
    }

    @Test
    fun `the heatmap covers four weeks from Monday to Sunday`() = runTest {
        val viewModel = viewModel(FakeHabitDataSource(habit(1)))
        val weeks = viewModel.state.value.weeks
        assertThat(weeks.map { it.size }).containsExactly(7, 7, 7, 7)
        assertThat(weeks.first().first().date).isEqualTo(monday.minusWeeks(3))
        assertThat(weeks.last().last().date).isEqualTo(monday.plusDays(6))
        assertThat(weeks.flatten().filter { it.isToday }.map { it.date }).containsExactly(wednesday)
        assertThat(weeks.flatten().count { it.isFuture }).isEqualTo(4)

        today.value = monday.plusDays(7)
        assertThat(viewModel.state.value.weeks.last().first().isToday).isTrue()
    }

    @Test
    fun `the level grows with the share completed and is highest only when all are`() = runTest {
        val source = FakeHabitDataSource(*(1L..5L).map(::habit).toTypedArray())
        // On day n of an earlier week, n of the 5 habits are completed.
        val firstDay = monday.minusWeeks(2)
        (1L..5L).forEach { day ->
            (1L..day).forEach { source.setCompleted(it, firstDay.plusDays(day), completed = true) }
        }
        val levels = viewModel(source).state.value.weeks[1].map { it.level }
        assertThat(levels).containsExactly(
            CompletionLevel.NONE,
            CompletionLevel.LOW,
            CompletionLevel.MEDIUM,
            CompletionLevel.HIGH,
            CompletionLevel.HIGH,
            CompletionLevel.FULL,
            CompletionLevel.NONE
        )
    }

    @Test
    fun `clicks go back or open the habit`() = runTest {
        val viewModel = viewModel(FakeHabitDataSource(habit(1)))
        viewModel.events.test {
            viewModel.onAction(StatsAction.OnBackClick)
            assertThat(awaitItem()).isEqualTo(StatsEvent.NavigateBack)
            viewModel.onAction(StatsAction.OnHabitClick(1))
            assertThat(awaitItem()).isEqualTo(StatsEvent.NavigateToEditor(1))
        }
    }

    @Test
    fun `nothing is shown until habits are read`() {
        assertThat(StatsViewModel(FakeHabitDataSource()) { today }.state.value.isLoaded).isFalse()
    }

    /** Also collects the state, as the screen does while it is visible. */
    private fun TestScope.viewModel(source: FakeHabitDataSource): StatsViewModel {
        val viewModel = StatsViewModel(source) { today }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        return viewModel
    }

    private fun habit(id: Long) =
        Habit(id, "Habit $id", HabitIcon.READ, DayOfWeek.entries.toSet(), createdOn = monday.minusDays(60))
}
