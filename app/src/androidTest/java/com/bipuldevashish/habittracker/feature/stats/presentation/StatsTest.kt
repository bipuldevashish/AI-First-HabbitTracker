package com.bipuldevashish.habittracker.feature.stats.presentation

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bipuldevashish.habittracker.MainActivity
import com.bipuldevashish.habittracker.R
import com.bipuldevashish.habittracker.core.domain.Result
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.domain.habit.HabitLocalDataSource
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

/** Runs the whole app with its real database. */
@RunWith(AndroidJUnit4::class)
class StatsTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val dataSource = GlobalContext.get().get<HabitLocalDataSource>()

    @After
    fun deleteHabits() = runBlocking {
        dataSource.observeHabits().first().forEach { dataSource.deleteHabit(it.habit.id) }
    }

    @Test
    fun aHabitNotScheduledTodayCanBeOpenedFromStats() {
        val yesterday = LocalDate.now().minusDays(1)
        runBlocking {
            val habit = Habit(
                name = "Yesterday only",
                icon = HabitIcon.READ,
                days = setOf(yesterday.dayOfWeek),
                createdOn = yesterday
            )
            val id = (dataSource.insertHabit(habit) as Result.Success).data
            dataSource.setCompleted(id, yesterday, completed = true)
        }
        waitForText(string(R.string.today_nothing_scheduled_title))

        composeRule.onNodeWithContentDescription(string(R.string.today_open_stats)).performClick()
        waitForText("Best: 1")
        composeRule.onNodeWithText("Yesterday only").performScrollTo().performClick()
        waitForText(string(R.string.habit_editor_title_edit))

        composeRule.onNodeWithContentDescription(string(R.string.navigate_back)).performClick()
        waitForText(string(R.string.stats_streaks))
    }

    @Test
    fun withoutHabitsTheSummaryIsZero() {
        composeRule.onNodeWithContentDescription(string(R.string.today_open_stats)).performClick()
        waitForText("0%")
        waitForText(string(R.string.stats_activity))
    }

    private fun waitForText(text: String) = composeRule.waitUntil(TIMEOUT_MILLIS) {
        composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()
    }

    private fun string(id: Int) = composeRule.activity.getString(id)

    private companion object {
        const val TIMEOUT_MILLIS = 5_000L
    }
}
