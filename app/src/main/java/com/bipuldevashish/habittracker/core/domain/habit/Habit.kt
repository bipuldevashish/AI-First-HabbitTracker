package com.bipuldevashish.habittracker.core.domain.habit

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * @property id 0 for a habit that has not been saved yet.
 * @property days The days of the week the habit is scheduled for.
 */
data class Habit(
    val id: Long = 0,
    val name: String,
    val icon: HabitIcon,
    val days: Set<DayOfWeek>,
    val createdOn: LocalDate
) {
    fun isScheduledOn(date: LocalDate): Boolean = date >= createdOn && date.dayOfWeek in days
}
