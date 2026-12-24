package com.bipuldevashish.habittracker.core.domain.habit

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

/** How many of the scheduled habits were completed. */
data class Progress(val completed: Int, val scheduled: Int) {
    val ratio: Float get() = if (scheduled == 0) 0f else completed.toFloat() / scheduled

    operator fun plus(other: Progress) = Progress(completed + other.completed, scheduled + other.scheduled)
}

fun List<HabitHistory>.progressOn(date: LocalDate): Progress {
    val scheduled = filter { it.habit.isScheduledOn(date) }
    return Progress(completed = scheduled.count { it.isCompletedOn(date) }, scheduled = scheduled.size)
}

/** Progress from Monday up to and including [today]. */
fun List<HabitHistory>.progressThisWeek(today: LocalDate): Progress {
    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    return generateSequence(monday) { it.plusDays(1) }
        .takeWhile { it <= today }
        .map(::progressOn)
        .reduce(Progress::plus)
}
