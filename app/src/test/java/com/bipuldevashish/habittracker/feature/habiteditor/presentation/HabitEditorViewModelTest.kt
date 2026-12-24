package com.bipuldevashish.habittracker.feature.habiteditor.presentation

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.domain.DataError
import com.bipuldevashish.habittracker.core.domain.habit.FakeHabitDataSource
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.presentation.UiText
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HabitEditorViewModelTest {
    private val today = LocalDate.of(2026, 4, 10)
    private val everyDay = DayOfWeek.entries.toSet()
    private val water = Habit(7, "Drink Water", HabitIcon.WATER, setOf(DayOfWeek.MONDAY), today.minusDays(30))

    @BeforeEach
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterEach
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `a new habit starts empty with every day selected and the picker open`() {
        val state = viewModel(FakeHabitDataSource()).state.value
        assertThat(state.name).isEqualTo("")
        assertThat(state.days).isEqualTo(everyDay)
        assertThat(state.isIconPickerOpen).isTrue()
    }

    @Test
    fun `saving a new habit stores it and closes`() = runTest {
        val source = FakeHabitDataSource()
        val viewModel = viewModel(source)
        viewModel.onAction(HabitEditorAction.OnNameChange("  Read 30min "))
        viewModel.onAction(HabitEditorAction.OnIconSelect(HabitIcon.READ))
        viewModel.onAction(HabitEditorAction.OnDayToggle(DayOfWeek.SUNDAY))
        viewModel.events.test {
            viewModel.onAction(HabitEditorAction.OnSaveClick)
            assertThat(awaitItem()).isEqualTo(HabitEditorEvent.Close)
        }
        assertThat(source.habits)
            .containsExactly(Habit(1, "Read 30min", HabitIcon.READ, everyDay - DayOfWeek.SUNDAY, today))
    }

    @Test
    fun `an invalid form is not saved and shows both errors until they are fixed`() {
        val source = FakeHabitDataSource()
        val viewModel = viewModel(source)
        viewModel.onAction(HabitEditorAction.OnNameChange("   "))
        everyDay.forEach { viewModel.onAction(HabitEditorAction.OnDayToggle(it)) }
        viewModel.onAction(HabitEditorAction.OnSaveClick)
        assertThat(viewModel.state.value.isNameMissing).isTrue()
        assertThat(viewModel.state.value.areDaysMissing).isTrue()
        assertThat(source.habits).isEmpty()

        viewModel.onAction(HabitEditorAction.OnNameChange("Run"))
        viewModel.onAction(HabitEditorAction.OnDayToggle(DayOfWeek.MONDAY))
        assertThat(viewModel.state.value.isNameMissing).isFalse()
        assertThat(viewModel.state.value.areDaysMissing).isFalse()
    }

    @Test
    fun `the name is cut at 50 characters without splitting an emoji`() {
        val viewModel = viewModel(FakeHabitDataSource())
        viewModel.onAction(HabitEditorAction.OnNameChange("a".repeat(60)))
        assertThat(viewModel.state.value.name).isEqualTo("a".repeat(50))
        viewModel.onAction(HabitEditorAction.OnNameChange("a".repeat(49) + "\uD83D\uDCA7"))
        assertThat(viewModel.state.value.name).isEqualTo("a".repeat(49))
    }

    @Test
    fun `editing loads the habit and keeps its id and creation date`() = runTest {
        val source = FakeHabitDataSource(water)
        val viewModel = viewModel(source, habitId = 7)
        assertThat(viewModel.state.value).isEqualTo(
            HabitEditorState(isNewHabit = false, icon = HabitIcon.WATER, name = "Drink Water", days = water.days)
        )
        viewModel.onAction(HabitEditorAction.OnNameChange("Water"))
        viewModel.events.test {
            viewModel.onAction(HabitEditorAction.OnSaveClick)
            assertThat(awaitItem()).isEqualTo(HabitEditorEvent.Close)
        }
        assertThat(source.habits).containsExactly(water.copy(name = "Water"))
    }

    @Test
    fun `unsaved changes survive the app being stopped`() {
        val savedState = SavedStateHandle()
        val source = FakeHabitDataSource(water)
        viewModel(source, habitId = 7, savedState).apply {
            onAction(HabitEditorAction.OnNameChange("Unsaved"))
            onAction(HabitEditorAction.OnIconSelect(HabitIcon.GYM))
            onAction(HabitEditorAction.OnDayToggle(DayOfWeek.FRIDAY))
        }
        val restored = viewModel(source, habitId = 7, savedState).state.value
        assertThat(restored.isLoaded).isTrue()
        assertThat(restored.name).isEqualTo("Unsaved")
        assertThat(restored.icon).isEqualTo(HabitIcon.GYM)
        assertThat(restored.days).isEqualTo(setOf(DayOfWeek.MONDAY, DayOfWeek.FRIDAY))
    }

    @Test
    fun `a missing habit shows a message instead of a form`() = runTest {
        val viewModel = viewModel(FakeHabitDataSource(), habitId = 7)
        viewModel.events.test { assertThat(awaitItem()).isEqualTo(message(R.string.error_habit_not_found)) }
        assertThat(viewModel.state.value.isLoaded).isFalse()
    }

    @Test
    fun `a failed save shows a message and can be retried`() = runTest {
        val source = FakeHabitDataSource()
        val viewModel = viewModel(source)
        viewModel.onAction(HabitEditorAction.OnNameChange("Run"))
        viewModel.events.test {
            source.error = DataError.Local.DISK_FULL
            viewModel.onAction(HabitEditorAction.OnSaveClick)
            assertThat(awaitItem()).isEqualTo(message(R.string.error_disk_full))
            source.error = null
            viewModel.onAction(HabitEditorAction.OnSaveClick)
            assertThat(awaitItem()).isEqualTo(HabitEditorEvent.Close)
        }
        assertThat(source.habits.map { it.name }).containsExactly("Run")
    }

    @Test
    fun `tapping save twice stores one habit`() = runTest {
        val source = FakeHabitDataSource()
        val viewModel = viewModel(source)
        viewModel.onAction(HabitEditorAction.OnNameChange("Run"))
        repeat(2) { viewModel.onAction(HabitEditorAction.OnSaveClick) }
        assertThat(source.habits.size).isEqualTo(1)
    }

    @Test
    fun `delete asks first`() = runTest {
        val source = FakeHabitDataSource(water)
        val viewModel = viewModel(source, habitId = 7)
        viewModel.onAction(HabitEditorAction.OnDeleteClick)
        assertThat(viewModel.state.value.isDeleteDialogOpen).isTrue()
        viewModel.onAction(HabitEditorAction.OnDeleteDismiss)
        assertThat(viewModel.state.value.isDeleteDialogOpen).isFalse()
        assertThat(source.habits).containsExactly(water)

        viewModel.events.test {
            viewModel.onAction(HabitEditorAction.OnDeleteClick)
            viewModel.onAction(HabitEditorAction.OnDeleteConfirm)
            assertThat(awaitItem()).isEqualTo(HabitEditorEvent.Close)
        }
        assertThat(source.habits).isEmpty()
    }

    @Test
    fun `back and discard close without saving`() = runTest {
        val source = FakeHabitDataSource()
        val viewModel = viewModel(source)
        viewModel.onAction(HabitEditorAction.OnNameChange("Run"))
        viewModel.events.test {
            viewModel.onAction(HabitEditorAction.OnBackClick)
            assertThat(awaitItem()).isEqualTo(HabitEditorEvent.Close)
            viewModel.onAction(HabitEditorAction.OnDiscardClick)
            assertThat(awaitItem()).isEqualTo(HabitEditorEvent.Close)
        }
        assertThat(source.habits).isEmpty()
    }

    @Test
    fun `tapping the icon opens and closes the picker`() {
        val viewModel = viewModel(FakeHabitDataSource(water), habitId = 7)
        viewModel.onAction(HabitEditorAction.OnIconPickerToggle)
        assertThat(viewModel.state.value.isIconPickerOpen).isTrue()
        viewModel.onAction(HabitEditorAction.OnIconPickerToggle)
        assertThat(viewModel.state.value.isIconPickerOpen).isFalse()
    }

    private fun message(id: Int) = HabitEditorEvent.ShowMessage(UiText.StringResource(id))

    private fun viewModel(
        source: FakeHabitDataSource,
        habitId: Long? = null,
        savedState: SavedStateHandle = SavedStateHandle()
    ) = HabitEditorViewModel(HabitEditorRoute(habitId), savedState, source, today = { today })
}
