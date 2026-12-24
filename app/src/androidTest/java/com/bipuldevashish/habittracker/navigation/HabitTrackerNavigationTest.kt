package com.bipuldevashish.habittracker.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bipuldevashish.habittracker.MainActivity
import com.bipuldevashish.habittracker.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HabitTrackerNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun statsOpensAndBackButtonReturnsToToday() {
        click(R.string.today_open_stats)
        assertShown(R.string.stats_title)
        click(R.string.navigate_back)
        assertShown(R.string.today_title)
    }

    @Test
    fun newHabitOpensAndSystemBackReturnsToToday() {
        click(R.string.today_add_habit)
        assertShown(R.string.habit_editor_title_new)
        pressBack()
        assertShown(R.string.today_title)
    }

    @Test
    fun openScreenSurvivesActivityRecreation() {
        click(R.string.today_open_stats)
        composeRule.activityRule.scenario.recreate()
        assertShown(R.string.stats_title)
    }

    private fun click(description: Int) =
        composeRule.onNodeWithContentDescription(composeRule.activity.getString(description)).performClick()

    private fun assertShown(title: Int) {
        composeRule.onNodeWithText(composeRule.activity.getString(title)).assertIsDisplayed()
    }
}
