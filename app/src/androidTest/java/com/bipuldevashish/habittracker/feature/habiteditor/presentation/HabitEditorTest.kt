package com.bipuldevashish.habittracker.feature.habiteditor.presentation

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.designsystem.theme.HabitTrackerTheme
import com.bipuldevashish.habittracker.core.domain.Result
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.domain.habit.HabitLocalDataSource
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/** Runs the real screen, ViewModel and database together. */
@RunWith(AndroidJUnit4::class)
class HabitEditorTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private val dataSource = GlobalContext.get().get<HabitLocalDataSource>()
    private val everyDay = DayOfWeek.entries.toSet()
    private var isClosed = false

    @After
    fun deleteHabits() = runBlocking {
        habits().forEach { dataSource.deleteHabit(it.id) }
    }

    @Test
    fun newHabitIsSavedWithTheChosenIconNameAndDays() {
        open(habitId = null)
        iconOption(R.string.habit_icon_run).assertIsSelected()
        iconOption(R.string.habit_icon_read).performScrollTo().performClick().assertIsSelected()
        iconOption(R.string.habit_icon_run).assertIsNotSelected()
        nameField().performScrollTo().performTextInput("Read 30min")
        day(DayOfWeek.SUNDAY).performScrollTo().performClick()
        click(R.string.habit_editor_save_new)

        composeRule.waitUntil(TIMEOUT_MILLIS) { isClosed }
        val saved = habits().single()
        assertEquals(
            Habit(saved.id, "Read 30min", HabitIcon.READ, everyDay - DayOfWeek.SUNDAY, LocalDate.now()),
            saved
        )
    }

    @Test
    fun emptyFormShowsBothErrors() {
        open(habitId = null)
        everyDay.forEach { day(it).performScrollTo().performClick() }
        click(R.string.habit_editor_save_new)
        text(R.string.habit_editor_name_missing).performScrollTo().assertIsDisplayed()
        text(R.string.habit_editor_days_missing).performScrollTo().assertIsDisplayed()
        assertEquals(emptyList<Habit>(), habits())
    }

    @Test
    fun existingHabitCanBeRenamed() {
        val habit = insert()
        open(habit.id)
        nameField().performScrollTo().performTextReplacement("Water")
        click(R.string.habit_editor_save_edit)
        composeRule.waitUntil(TIMEOUT_MILLIS) { isClosed }
        assertEquals(listOf(habit.copy(name = "Water")), habits())
    }

    @Test
    fun habitIsDeletedOnlyAfterConfirming() {
        val habit = insert()
        open(habit.id)
        click(R.string.habit_editor_delete)
        composeRule.onNodeWithText(string(R.string.habit_editor_delete_cancel)).performClick()
        assertEquals(listOf(habit), habits())

        click(R.string.habit_editor_delete)
        composeRule.onNodeWithText(string(R.string.habit_editor_delete_confirm)).performClick()
        composeRule.waitUntil(TIMEOUT_MILLIS) { isClosed }
        assertEquals(emptyList<Habit>(), habits())
    }

    private fun open(habitId: Long?) {
        composeRule.setContent {
            HabitTrackerTheme {
                HabitEditorRoot(route = HabitEditorRoute(habitId), onClose = { isClosed = true })
            }
        }
        composeRule.waitUntil(TIMEOUT_MILLIS) {
            composeRule.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun insert(): Habit = runBlocking {
        val habit = Habit(
            name = "Drink Water",
            icon = HabitIcon.WATER,
            days = everyDay,
            createdOn = LocalDate.now().minusDays(3)
        )
        habit.copy(id = (dataSource.insertHabit(habit) as Result.Success).data)
    }

    private fun habits(): List<Habit> = runBlocking { dataSource.observeHabits().first().map { it.habit } }

    private fun string(id: Int) = composeRule.activity.getString(id)

    private fun text(id: Int) = composeRule.onNodeWithText(string(id))

    private fun click(id: Int) = text(id).performScrollTo().performClick()

    private fun nameField() = composeRule.onNode(hasSetTextAction())

    private fun iconOption(label: Int) = composeRule.onNode(hasContentDescription(string(label)) and isSelectable())

    private fun day(day: DayOfWeek) =
        composeRule.onNodeWithContentDescription(day.getDisplayName(TextStyle.FULL, Locale.getDefault()))

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
    }
}
