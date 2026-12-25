package com.bipuldevashish.habittracker.feature.today.presentation

import androidx.compose.runtime.Stable
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import com.bipuldevashish.habittracker.core.domain.habit.Progress
import java.time.LocalDate

/**
 * @property date Null until the habits have been read.
 * @property habits The habits scheduled for [date], oldest first.
 * @property hasAnyHabits Tells "no habits yet" apart from "nothing scheduled today".
 */
@Stable
data class TodayState(
    val date: LocalDate? = null,
    val habits: List<TodayHabitUi> = emptyList(),
    val progress: Progress = Progress(completed = 0, scheduled = 0),
    val hasAnyHabits: Boolean = false
)

data class TodayHabitUi(val id: Long, val name: String, val icon: HabitIcon, val streak: Int, val isCompleted: Boolean)
