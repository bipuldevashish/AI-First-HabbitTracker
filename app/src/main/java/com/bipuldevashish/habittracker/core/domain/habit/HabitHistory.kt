package com.bipuldevashish.habittracker.core.domain.habit

import java.time.LocalDate

/**
 * A habit with every day it was completed on.
 *
 * Streaks use the habit's current days for its whole history, so changing the days can change past streaks.
 * Completions on days that are no longer scheduled are kept but do not count.
 */
data class HabitHistory(val habit: Habit, val completedDates: Set<LocalDate>) {
    fun isCompletedOn(date: LocalDate): Boolean = date in completedDates

    /** Scheduled days completed in a row up to [today]. Today only counts once it is completed. */
    fun currentStreak(today: LocalDate): Int = scheduledDatesBackFrom(today)
        .dropWhile { it == today && !isCompletedOn(it) }
        .takeWhile(::isCompletedOn)
        .count()

    fun bestStreak(today: LocalDate): Int {
        var best = 0
        var current = 0
        for (date in scheduledDatesBackFrom(today)) {
            current = if (isCompletedOn(date)) current + 1 else 0
            best = maxOf(best, current)
        }
        return best
    }

    private fun scheduledDatesBackFrom(today: LocalDate): Sequence<LocalDate> =
        generateSequence(today) { it.minusDays(1) }
            .takeWhile { it >= habit.createdOn }
            .filter(habit::isScheduledOn)
}
