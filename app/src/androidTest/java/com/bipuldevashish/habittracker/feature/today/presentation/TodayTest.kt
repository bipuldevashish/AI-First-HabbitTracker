package com.bipuldevashish.habittracker.feature.today.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bipuldevashish.habittracker.MainActivity
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.domain.CurrentDateSource
import com.bipuldevashish.habittracker.core.domain.Result
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.domain.habit.HabitLocalDataSource
import java.time.DayOfWeek
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/** Runs the whole app with its real database. */
@RunWith(AndroidJUnit4::class)
class TodayTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val dataSource = GlobalContext.get().get<HabitLocalDataSource>()
    private val today = LocalDate.now()

    @After
    fun deleteHabits() = runBlocking {
        dataSource.observeHabits().first().forEach { dataSource.deleteHabit(it.habit.id) }
    }

    @Test
    fun checkboxCompletesAndUndoesAHabit() {
        val id = insert("Read", DayOfWeek.entries.toSet())
        waitForText("Read")
        checkbox("Read").assertIsOff().performClick()
        waitForText("1 / 1")
        waitForText("1 day streak")
        checkbox("Read").assertIsOn()
        assertEquals(setOf(today), completedDates(id))

        checkbox("Read").performClick()
        waitForText("0 / 1")
        checkbox("Read").assertIsOff()
        assertEquals(emptySet<LocalDate>(), completedDates(id))
    }

    @Test
    fun tappingACardOpensThatHabitForEditing() {
        insert("Read", DayOfWeek.entries.toSet())
        waitForText("Read")
        composeRule.onNodeWithText("Read").performClick()
        waitForText(string(R.string.habit_editor_title_edit))
        composeRule.waitUntil(TIMEOUT_MILLIS) {
            composeRule.onAllNodes(hasSetTextAction() and hasText("Read")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun emptyListExplainsWhy() {
        waitForText(string(R.string.today_no_habits_title))
        insert("Tomorrow only", setOf(today.plusDays(1).dayOfWeek))
        waitForText(string(R.string.today_nothing_scheduled_title))
        composeRule.onNodeWithText(string(R.string.today_title)).assertIsDisplayed()
    }

    @Test
    fun currentDateStartsWithThePhonesDate() = runBlocking {
        assertEquals(LocalDate.now(), GlobalContext.get().get<CurrentDateSource>().observeToday().first())
    }

    private fun insert(name: String, days: Set<DayOfWeek>): Long = runBlocking {
        val habit = Habit(name = name, icon = HabitIcon.READ, days = days, createdOn = today)
        (dataSource.insertHabit(habit) as Result.Success).data
    }

    private fun completedDates(id: Long) = runBlocking {
        dataSource.observeHabits().first().single { it.habit.id == id }.completedDates
    }

    private fun checkbox(name: String) = composeRule.onNode(hasContentDescription(name) and isToggleable())

    private fun waitForText(text: String) = composeRule.waitUntil(TIMEOUT_MILLIS) {
        composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun string(id: Int) = composeRule.activity.getString(id)

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
    }
}
