package com.bipuldevashish.habittracker.core.domain.habit

import assertk.assertThat
import assertk.assertions.isEqualTo
import java.time.DayOfWeek
import java.time.LocalDate
import org.junit.jupiter.api.Test

class ProgressTest {
    private val monday = LocalDate.of(2026, 4, 6)
    private val wednesday = monday.plusDays(2)

    @Test
    fun `day progress ignores habits that are not scheduled`() {
        val habits = listOf(
            habit(completed = setOf(wednesday)),
            habit(),
            habit(days = setOf(DayOfWeek.MONDAY), completed = setOf(wednesday))
        )
        assertThat(habits.progressOn(wednesday)).isEqualTo(Progress(completed = 1, scheduled = 2))
    }

    @Test
    fun `week progress runs from Monday to today`() {
        val sundayBefore = monday.minusDays(1)
        val habits = listOf(habit(completed = setOf(sundayBefore, monday, wednesday)))
        assertThat(habits.progressThisWeek(wednesday)).isEqualTo(Progress(completed = 2, scheduled = 3))
        assertThat(habits.progressThisWeek(monday)).isEqualTo(Progress(completed = 1, scheduled = 1))
    }

    @Test
    fun `a habit created mid-week only counts from that day`() {
        val habits = listOf(habit(createdOn = wednesday, completed = setOf(wednesday)))
        assertThat(habits.progressThisWeek(wednesday)).isEqualTo(Progress(completed = 1, scheduled = 1))
    }

    @Test
    fun `ratio is zero when nothing is scheduled`() {
        assertThat(emptyList<HabitHistory>().progressThisWeek(wednesday).ratio).isEqualTo(0f)
        assertThat(Progress(completed = 1, scheduled = 4).ratio).isEqualTo(0.25f)
    }

    private fun habit(
        days: Set<DayOfWeek> = DayOfWeek.entries.toSet(),
        createdOn: LocalDate = monday.minusDays(30),
        completed: Set<LocalDate> = emptySet()
    ) = HabitHistory(Habit(1, "Read", HabitIcon.READ, days, createdOn), completed)
}
