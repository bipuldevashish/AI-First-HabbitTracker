package com.bipuldevashish.habittracker.feature.today.presentation

import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isNull
import assertk.assertions.isTrue
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.domain.DataError
import com.bipuldevashish.habittracker.core.domain.habit.FakeHabitDataSource
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.domain.habit.Progress
import com.bipuldevashish.habittracker.core.presentation.UiText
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
class TodayViewModelTest {
    private val friday = LocalDate.of(2026, 4, 10)
    private val today = MutableStateFlow(friday)
    private val run = habit(1, "Run", HabitIcon.RUN, DayOfWeek.entries.toSet())
    private val read = habit(2, "Read", HabitIcon.READ, setOf(DayOfWeek.FRIDAY))
    private val clean = habit(3, "Clean", HabitIcon.ORGANIZE, setOf(DayOfWeek.SATURDAY))

    @BeforeEach
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `nothing is shown until habits are read`() {
        assertThat(TodayViewModel(FakeHabitDataSource()) { today }.state.value.date).isNull()
    }

    @Test
    fun `only habits scheduled today are listed`() = runTest {
        val viewModel = viewModel(FakeHabitDataSource(run, read, clean))
        val state = viewModel.state.value
        assertThat(state.date).isEqualTo(friday)
        assertThat(state.habits).containsExactly(
            TodayHabitUi(1, "Run", HabitIcon.RUN, streak = 0, isCompleted = false),
            TodayHabitUi(2, "Read", HabitIcon.READ, streak = 0, isCompleted = false)
        )
        assertThat(state.progress).isEqualTo(Progress(completed = 0, scheduled = 2))
    }

    @Test
    fun `completing and undoing a habit updates its streak and the progress`() = runTest {
        val source = FakeHabitDataSource(run, read)
        source.setCompleted(1, friday.minusDays(1), completed = true)
        val viewModel = viewModel(source)
        assertThat(viewModel.state.value.habits.first().streak).isEqualTo(1)

        viewModel.onAction(TodayAction.OnCompletedChange(1, isCompleted = true))
        assertThat(viewModel.state.value.habits.first().isCompleted).isTrue()
        assertThat(viewModel.state.value.habits.first().streak).isEqualTo(2)
        assertThat(viewModel.state.value.progress).isEqualTo(Progress(completed = 1, scheduled = 2))

        viewModel.onAction(TodayAction.OnCompletedChange(1, isCompleted = false))
        assertThat(viewModel.state.value.habits.first().isCompleted).isFalse()
        assertThat(viewModel.state.value.progress).isEqualTo(Progress(completed = 0, scheduled = 2))
    }

    @Test
    fun `the list follows the date when the day changes`() = runTest {
        val source = FakeHabitDataSource(run, clean)
        val viewModel = viewModel(source)
        viewModel.onAction(TodayAction.OnCompletedChange(1, isCompleted = true))

        today.value = friday.plusDays(1)

        val state = viewModel.state.value
        assertThat(state.date).isEqualTo(friday.plusDays(1))
        assertThat(state.habits).containsExactly(
            TodayHabitUi(1, "Run", HabitIcon.RUN, streak = 1, isCompleted = false),
            TodayHabitUi(3, "Clean", HabitIcon.ORGANIZE, streak = 0, isCompleted = false)
        )
    }

    @Test
    fun `no habits and nothing scheduled are told apart`() = runTest {
        val none = viewModel(FakeHabitDataSource()).state.value
        assertThat(none.habits).isEmpty()
        assertThat(none.hasAnyHabits).isFalse()

        val notToday = viewModel(FakeHabitDataSource(clean)).state.value
        assertThat(notToday.habits).isEmpty()
        assertThat(notToday.hasAnyHabits).isTrue()
    }

    @Test
    fun `a failed change shows a message`() = runTest {
        val source = FakeHabitDataSource(run)
        val viewModel = viewModel(source)
        source.error = DataError.Local.DISK_FULL
        viewModel.events.test {
            viewModel.onAction(TodayAction.OnCompletedChange(1, isCompleted = true))
            assertThat(awaitItem())
                .isEqualTo(TodayEvent.ShowMessage(UiText.StringResource(R.string.error_disk_full)))
        }
        assertThat(viewModel.state.value.habits.single().isCompleted).isFalse()
    }

    @Test
    fun `clicks open the other screens`() = runTest {
        val viewModel = viewModel(FakeHabitDataSource(run))
        viewModel.events.test {
            viewModel.onAction(TodayAction.OnStatsClick)
            assertThat(awaitItem()).isEqualTo(TodayEvent.NavigateToStats)
            viewModel.onAction(TodayAction.OnAddHabitClick)
            assertThat(awaitItem()).isEqualTo(TodayEvent.NavigateToEditor(null))
            viewModel.onAction(TodayAction.OnHabitClick(1))
            assertThat(awaitItem()).isEqualTo(TodayEvent.NavigateToEditor(1))
        }
    }

    /** Also collects the state, as the screen does while it is visible. */
    private fun TestScope.viewModel(source: FakeHabitDataSource): TodayViewModel {
        val viewModel = TodayViewModel(source) { today }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.state.collect {} }
        return viewModel
    }

    private fun habit(id: Long, name: String, icon: HabitIcon, days: Set<DayOfWeek>) =
        Habit(id, name, icon, days, createdOn = friday.minusDays(30))
}
