package com.bipuldevashish.habittracker.core.data

import com.bipuldevashish.habittracker.core.data.database.HabitEntity
import com.bipuldevashish.habittracker.core.data.database.HabitWithCompletions
import com.bipuldevashish.habittracker.core.domain.habit.Habit
import com.bipuldevashish.habittracker.core.domain.habit.HabitHistory
import com.bipuldevashish.habittracker.core.domain.habit.HabitIcon
import java.time.DayOfWeek
import java.time.LocalDate

fun HabitEntity.toHabit(): Habit = Habit(
    id = id,
    name = name,
    // An unknown id can only come from a backup made by a newer version of the app.
    icon = HabitIcon.entries.firstOrNull { it.id == iconId } ?: HabitIcon.entries.first(),
    days = DayOfWeek.entries.filterTo(mutableSetOf()) { days and it.bit != 0 },
    createdOn = LocalDate.ofEpochDay(createdOn)
)

fun Habit.toHabitEntity(): HabitEntity = HabitEntity(
    id = id,
    name = name,
    iconId = icon.id,
    days = days.sumOf { it.bit },
    createdOn = createdOn.toEpochDay()
)

fun HabitWithCompletions.toHabitHistory(): HabitHistory = HabitHistory(
    habit = habit.toHabit(),
    completedDates = completions.mapTo(mutableSetOf()) { LocalDate.ofEpochDay(it.date) }
)

private val DayOfWeek.bit: Int get() = 1 shl ordinal
