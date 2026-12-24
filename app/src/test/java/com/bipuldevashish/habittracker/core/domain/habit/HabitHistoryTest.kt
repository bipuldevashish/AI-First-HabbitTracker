package com.bipuldevashish.habittracker.core.domain.habit

import assertk.assertThat
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.jupiter.api.Test

class HabitHistoryTest {
    // A Friday.
    private val today = LocalDate.of(2026, 4, 10)
    private val weekdays = DayOfWeek.entries.toSet() - DayOfWeek.SATURDAY - DayOfWeek.SUNDAY

    @Test
    fun `no completions means no streak`() {
        val history = history()
        assertThat(history.currentStreak(today)).isEqualTo(0)
        assertThat(history.bestStreak(today)).isEqualTo(0)
    }

    @Test
    fun `completing today extends the streak`() {
        assertThat(history(0, 1, 2).currentStreak(today)).isEqualTo(3)
    }

    @Test
    fun `an open today does not break the streak`() {
        assertThat(history(1, 2).currentStreak(today)).isEqualTo(2)
    }

    @Test
    fun `missing yesterday ends the streak even if today is done`() {
        assertThat(history(0, 2, 3).currentStreak(today)).isEqualTo(1)
        assertThat(history(2, 3).currentStreak(today)).isEqualTo(0)
    }

    @Test
    fun `days that are not scheduled do not break a streak`() {
        val fullWeek = history(0, 1, 2, 3, 4, 7, 8, days = weekdays)
        assertThat(fullWeek.currentStreak(today)).isEqualTo(7)
        assertThat(fullWeek.bestStreak(today)).isEqualTo(7)
    }

    @Test
    fun `streak continues on a day that is not scheduled`() {
        val sunday = today.plusDays(2)
        assertThat(history(0, 1, days = weekdays).currentStreak(sunday)).isEqualTo(2)
    }

    @Test
    fun `completions on days that are no longer scheduled do not count`() {
        val mondaysOnly = history(0, 1, 4, days = setOf(DayOfWeek.MONDAY))
        assertThat(mondaysOnly.currentStreak(today)).isEqualTo(1)
        assertThat(mondaysOnly.bestStreak(today)).isEqualTo(1)
    }

    @Test
    fun `days before creation neither count nor break a streak`() {
        val history = history(0, 1, 2, 3, createdDaysAgo = 1)
        assertThat(history.currentStreak(today)).isEqualTo(2)
        assertThat(history.bestStreak(today)).isEqualTo(2)
    }

    @Test
    fun `best streak remembers a longer run from the past`() {
        val history = history(0, 1, 5, 6, 7, 8)
        assertThat(history.currentStreak(today)).isEqualTo(2)
        assertThat(history.bestStreak(today)).isEqualTo(4)
    }

    @Test
    fun `a habit is scheduled on its days from the creation date`() {
        val habit = history(createdDaysAgo = 1, days = weekdays).habit
        assertThat(habit.isScheduledOn(today)).isTrue()
        assertThat(habit.isScheduledOn(today.minusDays(1))).isTrue()
        assertThat(habit.isScheduledOn(today.minusDays(2))).isFalse()
        assertThat(habit.isScheduledOn(today.plusDays(1))).isFalse()
    }

    private fun history(
        vararg completedDaysAgo: Int,
        days: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
        createdDaysAgo: Long = 30
    ) = HabitHistory(
        habit = Habit(1, "Read", HabitIcon.READ, days, today.minusDays(createdDaysAgo)),
        completedDates = completedDaysAgo.map { today.minusDays(it.toLong()) }.toSet()
    )
}
